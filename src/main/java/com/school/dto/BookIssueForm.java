package com.school.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class BookIssueForm {

    public static final String STUDENT = "STUDENT";
    public static final String EMPLOYEE = "EMPLOYEE";

    @NotNull(message = "Select a book")
    private Long bookId;

    @NotBlank(message = "Select the borrower type")
    @Pattern(regexp = "^(STUDENT|EMPLOYEE)$", message = "Borrower must be a student or an employee")
    private String borrowerType = STUDENT;

    private Long studentId;

    private Long employeeId;

    @NotNull(message = "Issue date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate issueDate;

    /** Defaults to issue date + configured loan days when blank. */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dueDate;

    @AssertTrue(message = "Select the borrower")
    public boolean isBorrowerSelected() {
        if (STUDENT.equals(borrowerType)) {
            return studentId != null;
        }
        if (EMPLOYEE.equals(borrowerType)) {
            return employeeId != null;
        }
        return true;
    }

    @AssertTrue(message = "Due date must be on or after the issue date")
    public boolean isDueDateValid() {
        return dueDate == null || issueDate == null || !dueDate.isBefore(issueDate);
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getBorrowerType() {
        return borrowerType;
    }

    public void setBorrowerType(String borrowerType) {
        this.borrowerType = borrowerType;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
}
