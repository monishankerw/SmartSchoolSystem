package com.school.service;

import com.school.config.AppProperties;
import com.school.dto.BookForm;
import com.school.dto.BookIssueForm;
import com.school.entity.Book;
import com.school.entity.BookIssue;
import com.school.entity.Student;
import com.school.entity.enums.BookIssueStatus;
import com.school.entity.enums.StudentStatus;
import com.school.exception.BusinessException;
import com.school.exception.DuplicateResourceException;
import com.school.repository.BookIssueRepository;
import com.school.repository.BookRepository;
import com.school.repository.EmployeeRepository;
import com.school.repository.StudentRepository;
import com.school.security.CurrentUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LibraryServiceTest {

    @Mock BookRepository bookRepository;
    @Mock BookIssueRepository issueRepository;
    @Mock StudentRepository studentRepository;
    @Mock EmployeeRepository employeeRepository;
    @Mock CurrentUserService currentUserService;
    @Mock AuditService auditService;

    AppProperties props;
    LibraryService service;

    @BeforeEach
    void setUp() {
        props = new AppProperties();
        props.getLibrary().setLoanDays(14);
        props.getLibrary().setFinePerDay(new BigDecimal("2.00"));
        props.getLibrary().setMaxBooksPerBorrower(3);
        service = new LibraryService(bookRepository, issueRepository, studentRepository, employeeRepository,
                currentUserService, auditService, props);
        lenient().when(issueRepository.save(any(BookIssue.class))).thenAnswer(inv -> {
            BookIssue i = inv.getArgument(0);
            i.setId(99L);
            return i;
        });
    }

    private static Book book(long id, int total, int available) {
        Book b = new Book();
        b.setId(id);
        b.setTitle("Wings of Fire");
        b.setIsbn("9788174504937");
        b.setTotalCopies(total);
        b.setAvailableCopies(available);
        b.setPrice(new BigDecimal("350.00"));
        return b;
    }

    private static Student student(long id, StudentStatus status) {
        Student s = new Student();
        s.setId(id);
        s.setFirstName("Aarav");
        s.setLastName("Sharma");
        s.setAdmissionNo("ADM1");
        s.setStatus(status);
        return s;
    }

    private static BookIssueForm studentIssue(long bookId, long studentId) {
        BookIssueForm f = new BookIssueForm();
        f.setBookId(bookId);
        f.setBorrowerType(BookIssueForm.STUDENT);
        f.setStudentId(studentId);
        f.setIssueDate(LocalDate.now());
        return f;
    }

    @Test
    void issueSucceedsAndDefaultsDueDateAndDecrementsCopies() {
        Book b = book(1, 5, 2);
        when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(b));
        when(studentRepository.findById(7L)).thenReturn(Optional.of(student(7, StudentStatus.ACTIVE)));
        when(issueRepository.countByStudentIdAndStatus(7L, BookIssueStatus.ISSUED)).thenReturn(1L);

        BookIssue issue = service.issue(studentIssue(1, 7));

        assertThat(issue.getDueDate()).isEqualTo(LocalDate.now().plusDays(14));
        assertThat(issue.getStatus()).isEqualTo(BookIssueStatus.ISSUED);
        assertThat(b.getAvailableCopies()).isEqualTo(1);
        verify(auditService).log(any(), any(), any(), any());
    }

    @Test
    void issueRejectedWhenNoCopiesAvailable() {
        when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book(1, 3, 0)));

        assertThatThrownBy(() -> service.issue(studentIssue(1, 7)))
                .isInstanceOf(BusinessException.class).hasMessageContaining("No copies");
        verify(issueRepository, never()).save(any());
    }

    @Test
    void issueRejectedWhenBorrowerLimitReached() {
        when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book(1, 5, 5)));
        when(studentRepository.findById(7L)).thenReturn(Optional.of(student(7, StudentStatus.ACTIVE)));
        when(issueRepository.countByStudentIdAndStatus(7L, BookIssueStatus.ISSUED)).thenReturn(3L);

        assertThatThrownBy(() -> service.issue(studentIssue(1, 7)))
                .isInstanceOf(BusinessException.class).hasMessageContaining("maximum of 3");
    }

    @Test
    void issueRejectedWhenAlreadyHoldingSameBook() {
        when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book(1, 5, 4)));
        when(studentRepository.findById(7L)).thenReturn(Optional.of(student(7, StudentStatus.ACTIVE)));
        when(issueRepository.existsByBookIdAndStudentIdAndStatus(1L, 7L, BookIssueStatus.ISSUED)).thenReturn(true);

        assertThatThrownBy(() -> service.issue(studentIssue(1, 7)))
                .isInstanceOf(BusinessException.class).hasMessageContaining("already holds");
    }

    @Test
    void issueRejectedForInactiveStudent() {
        when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(book(1, 5, 4)));
        when(studentRepository.findById(7L)).thenReturn(Optional.of(student(7, StudentStatus.TRANSFERRED)));

        assertThatThrownBy(() -> service.issue(studentIssue(1, 7)))
                .isInstanceOf(BusinessException.class).hasMessageContaining("not an active student");
    }

    @Test
    void issueRequiresExactlyOneBorrower() {
        BookIssueForm f = studentIssue(1, 7);
        f.setBorrowerType(null);
        f.setEmployeeId(3L);
        assertThatThrownBy(() -> service.issue(f))
                .isInstanceOf(BusinessException.class).hasMessageContaining("exactly one");
    }

    @Test
    void fineIsDaysLateTimesFinePerDay() {
        LocalDate due = LocalDate.of(2026, 1, 10);
        assertThat(service.calculateFine(due, LocalDate.of(2026, 1, 15))).isEqualByComparingTo("10.00");
        assertThat(service.calculateFine(due, due)).isEqualByComparingTo("0");
        assertThat(service.calculateFine(due, LocalDate.of(2026, 1, 5))).isEqualByComparingTo("0");
    }

    @Test
    void lateReturnChargesFineAndRestoresCopy() {
        Book b = book(1, 5, 3);
        BookIssue issue = new BookIssue();
        issue.setId(10L);
        issue.setBook(b);
        issue.setStudent(student(7, StudentStatus.ACTIVE));
        issue.setIssueDate(LocalDate.now().minusDays(20));
        issue.setDueDate(LocalDate.now().minusDays(6));
        when(issueRepository.findWithDetailsById(10L)).thenReturn(Optional.of(issue));
        when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(b));

        service.returnBook(10L);

        assertThat(issue.getStatus()).isEqualTo(BookIssueStatus.RETURNED);
        assertThat(issue.getFineAmount()).isEqualByComparingTo("12.00");
        assertThat(issue.isFinePaid()).isFalse();
        assertThat(issue.getReturnDate()).isEqualTo(LocalDate.now());
        assertThat(b.getAvailableCopies()).isEqualTo(4);
    }

    @Test
    void lostBookChargesPriceAndShrinksCollection() {
        Book b = book(1, 5, 3);
        BookIssue issue = new BookIssue();
        issue.setId(10L);
        issue.setBook(b);
        issue.setStudent(student(7, StudentStatus.ACTIVE));
        issue.setDueDate(LocalDate.now().plusDays(3));
        when(issueRepository.findWithDetailsById(10L)).thenReturn(Optional.of(issue));
        when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(b));

        service.markLost(10L);

        assertThat(issue.getStatus()).isEqualTo(BookIssueStatus.LOST);
        assertThat(issue.getFineAmount()).isEqualByComparingTo("350.00");
        assertThat(b.getTotalCopies()).isEqualTo(4);
        assertThat(b.getAvailableCopies()).isEqualTo(3);
    }

    @Test
    void cannotReturnAlreadyReturnedIssue() {
        BookIssue issue = new BookIssue();
        issue.setId(10L);
        issue.setBook(book(1, 5, 5));
        issue.setStatus(BookIssueStatus.RETURNED);
        when(issueRepository.findWithDetailsById(10L)).thenReturn(Optional.of(issue));

        assertThatThrownBy(() -> service.returnBook(10L)).isInstanceOf(BusinessException.class);
    }

    @Test
    void updateKeepsAvailableEqualToTotalMinusIssuedAndRejectsTooFewCopies() {
        Book b = book(1, 5, 3);
        when(bookRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(b));
        when(issueRepository.countByBookIdAndStatus(1L, BookIssueStatus.ISSUED)).thenReturn(2L);
        BookForm f = new BookForm();
        f.setIsbn("978-8174504937");
        f.setTitle("Wings of Fire");
        f.setAuthor("Kalam");
        f.setTotalCopies(8);

        service.updateBook(1L, f);
        assertThat(b.getAvailableCopies()).isEqualTo(6);

        f.setTotalCopies(1);
        assertThatThrownBy(() -> service.updateBook(1L, f))
                .isInstanceOf(BusinessException.class).hasMessageContaining("currently issued");
    }

    @Test
    void createRejectsDuplicateIsbn() {
        when(bookRepository.existsByIsbn("9788174504937")).thenReturn(true);
        BookForm f = new BookForm();
        f.setIsbn("9788174504937");
        f.setTitle("x");
        f.setAuthor("y");
        f.setTotalCopies(1);
        assertThatThrownBy(() -> service.createBook(f)).isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void cannotDeleteBookWithIssuedCopies() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book(1, 5, 4)));
        when(issueRepository.countByBookIdAndStatus(1L, BookIssueStatus.ISSUED)).thenReturn(1L);
        assertThatThrownBy(() -> service.deleteBook(1L)).isInstanceOf(BusinessException.class);
        verify(bookRepository, never()).delete(any());
    }
}
