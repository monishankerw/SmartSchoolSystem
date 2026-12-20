package com.school.utility;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.school.entity.School;

import java.awt.Color;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Shared look and helpers for PDF documents (receipts, salary slips, report cards). */
public final class PdfSupport {

    public static final Color BRAND = new Color(37, 99, 235);
    public static final Color LIGHT = new Color(239, 246, 255);
    public static final Font TITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BRAND);
    public static final Font SUBTITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.DARK_GRAY);
    public static final Font NORMAL = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
    public static final Font BOLD = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
    public static final Font SMALL = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY);
    public static final Font HEADER_CELL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private PdfSupport() {
    }

    /** School name, address and a document title. */
    public static void addLetterhead(Document doc, School school, String documentTitle) {
        Paragraph name = new Paragraph(school != null ? school.getName() : "School", TITLE);
        name.setAlignment(Element.ALIGN_CENTER);
        doc.add(name);
        if (school != null) {
            StringBuilder line = new StringBuilder();
            append(line, school.getAddress());
            append(line, school.getCity());
            append(line, school.getState());
            append(line, school.getPincode());
            Paragraph address = new Paragraph(line.toString(), SMALL);
            address.setAlignment(Element.ALIGN_CENTER);
            doc.add(address);
            StringBuilder contact = new StringBuilder();
            if (school.getPhone() != null) {
                contact.append("Phone: ").append(school.getPhone()).append("   ");
            }
            if (school.getEmail() != null) {
                contact.append("Email: ").append(school.getEmail()).append("   ");
            }
            if (school.getBoard() != null) {
                contact.append("Board: ").append(school.getBoard());
                if (school.getAffiliationNo() != null) {
                    contact.append(" (").append(school.getAffiliationNo()).append(")");
                }
            }
            Paragraph c = new Paragraph(contact.toString().trim(), SMALL);
            c.setAlignment(Element.ALIGN_CENTER);
            doc.add(c);
        }
        Paragraph title = new Paragraph(documentTitle, SUBTITLE);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingBefore(10);
        title.setSpacingAfter(10);
        doc.add(title);
    }

    private static void append(StringBuilder sb, String part) {
        if (part != null && !part.isBlank()) {
            if (!sb.isEmpty()) {
                sb.append(", ");
            }
            sb.append(part);
        }
    }

    /** Two-column label/value table for document details. */
    public static PdfPTable detailsTable(String[][] rows) {
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setSpacingAfter(10);
        for (String[] pair : rows) {
            for (int i = 0; i < pair.length; i += 2) {
                table.addCell(borderless(new Phrase(pair[i], BOLD)));
                table.addCell(borderless(new Phrase(pair[i + 1] == null ? "-" : pair[i + 1], NORMAL)));
            }
            if (pair.length == 2) {
                table.addCell(borderless(new Phrase("")));
                table.addCell(borderless(new Phrase("")));
            }
        }
        return table;
    }

    public static PdfPTable dataTable(float[] widths, String... headers) {
        PdfPTable table = new PdfPTable(widths);
        table.setWidthPercentage(100);
        table.setHeaderRows(1);
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, HEADER_CELL));
            cell.setBackgroundColor(BRAND);
            cell.setPadding(5);
            table.addCell(cell);
        }
        return table;
    }

    public static PdfPCell cell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text == null ? "" : text, NORMAL));
        cell.setPadding(5);
        return cell;
    }

    public static PdfPCell rightCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text == null ? "" : text, font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        return cell;
    }

    public static PdfPCell borderless(Phrase phrase) {
        PdfPCell cell = new PdfPCell(phrase);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(3);
        return cell;
    }

    public static void addSignatureLine(Document doc, String left, String right) {
        doc.add(Chunk.NEWLINE);
        doc.add(Chunk.NEWLINE);
        PdfPTable sign = new PdfPTable(2);
        sign.setWidthPercentage(100);
        sign.addCell(borderless(new Phrase("______________________\n" + left, NORMAL)));
        PdfPCell r = borderless(new Phrase("______________________\n" + right, NORMAL));
        r.setHorizontalAlignment(Element.ALIGN_RIGHT);
        sign.addCell(r);
        doc.add(sign);
    }

    public static String money(BigDecimal amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"));
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return "Rs. " + nf.format(amount == null ? BigDecimal.ZERO : amount.setScale(2, RoundingMode.HALF_UP));
    }

    public static String date(LocalDate d) {
        return d == null ? "-" : d.format(DATE);
    }
}
