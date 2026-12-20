package com.school.service;

import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.school.dto.SalaryComputation;
import com.school.entity.Employee;
import com.school.entity.SalaryPayment;
import com.school.entity.SalaryStructure;
import com.school.entity.enums.PaymentStatus;
import com.school.utility.AmountInWords;
import com.school.utility.PdfSupport;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Generates the printable salary slip (payslip) PDF. */
@Service
public class SalarySlipPdfService {

    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);

    private final SalaryService salaryService;
    private final SchoolService schoolService;

    public SalarySlipPdfService(SalaryService salaryService, SchoolService schoolService) {
        this.salaryService = salaryService;
        this.schoolService = schoolService;
    }

    @Transactional(readOnly = true)
    public byte[] generate(Long paymentId) {
        SalaryPayment p = salaryService.getPayment(paymentId);
        Employee e = p.getEmployee();
        SalaryStructure s = salaryService.structureOf(e.getId());
        String monthLabel = YearMonth.parse(p.getSalaryMonth()).format(MONTH);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 36, 36, 30, 30);
        PdfWriter.getInstance(doc, out);
        doc.open();
        PdfSupport.addLetterhead(doc, schoolService.getSchool(), "SALARY SLIP - " + monthLabel.toUpperCase()
                + (p.getStatus() == PaymentStatus.CANCELLED ? " (CANCELLED)" : ""));

        doc.add(PdfSupport.detailsTable(new String[][]{
                {"Employee:", e.getFullName(), "Employee code:", e.getEmployeeCode()},
                {"Designation:", e.getDesignation(), "Department:", e.getDepartment()},
                {"Date of joining:", PdfSupport.date(e.getJoiningDate()), "Pay period:", monthLabel},
                {"Working days:", String.valueOf(p.getWorkingDays()), "Paid days:", String.valueOf(p.getPaidDays())},
                {"Payment date:", PdfSupport.date(p.getPaymentDate()), "Payment mode:", p.getPaymentMode().name()}
        }));

        PdfPTable table = PdfSupport.dataTable(new float[]{3, 2, 3, 2}, "Earnings (monthly rate)", "Amount",
                "Deductions", "Amount");
        SalaryComputation c = s == null ? null : salaryService.compute(s, p.getWorkingDays(), p.getPaidDays());
        String[][] earnings = s == null ? new String[0][] : new String[][]{
                {"Basic pay", PdfSupport.money(s.getBasicPay())},
                {"House rent allowance", PdfSupport.money(s.getHra())},
                {"Dearness allowance", PdfSupport.money(s.getDa())},
                {"Conveyance", PdfSupport.money(s.getConveyance())},
                {"Other allowances", PdfSupport.money(s.getOtherAllowances())},
                {"Gross (full month)", PdfSupport.money(s.getGrossSalary())}};
        String[][] deductions = c == null ? new String[0][] : new String[][]{
                {"Provident fund (prorated)", PdfSupport.money(c.getPf())},
                {"Professional tax", PdfSupport.money(c.getProfessionalTax())},
                {"TDS", PdfSupport.money(c.getTds())},
                {"Other deductions", PdfSupport.money(c.getOtherDeductions())}};
        int lines = Math.max(earnings.length, deductions.length);
        for (int i = 0; i < lines; i++) {
            addPair(table, i < earnings.length ? earnings[i] : null);
            addPair(table, i < deductions.length ? deductions[i] : null);
        }
        table.addCell(PdfSupport.cell("Gross earned (" + p.getPaidDays() + "/" + p.getWorkingDays() + " days)"));
        table.addCell(PdfSupport.rightCell(PdfSupport.money(p.getGrossAmount()), PdfSupport.BOLD));
        table.addCell(PdfSupport.cell("Total deductions"));
        table.addCell(PdfSupport.rightCell(PdfSupport.money(p.getDeductions()), PdfSupport.BOLD));
        doc.add(table);

        Paragraph net = new Paragraph("Net pay: " + PdfSupport.money(p.getNetAmount()), PdfSupport.SUBTITLE);
        net.setSpacingBefore(10);
        doc.add(net);
        doc.add(new Paragraph("Amount in words: " + AmountInWords.convert(p.getNetAmount()), PdfSupport.NORMAL));
        if (p.getRemarks() != null) {
            doc.add(new Paragraph("Remarks: " + p.getRemarks(), PdfSupport.SMALL));
        }
        doc.add(new Paragraph("Payment reference: " + p.getPaymentReference(), PdfSupport.SMALL));
        if (p.getPaidBy() != null) {
            doc.add(new Paragraph("Processed by " + p.getPaidBy().getFullName(), PdfSupport.SMALL));
        }
        PdfSupport.addSignatureLine(doc, "Employee", "Authorised Signatory");
        doc.add(new Paragraph("This is a computer generated salary slip.", PdfSupport.SMALL));
        doc.close();
        return out.toByteArray();
    }

    private static void addPair(PdfPTable table, String[] pair) {
        table.addCell(PdfSupport.cell(pair == null ? "" : pair[0]));
        table.addCell(PdfSupport.rightCell(pair == null ? "" : pair[1], PdfSupport.NORMAL));
    }
}
