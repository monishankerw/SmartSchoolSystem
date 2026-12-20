package com.school.service;

import com.school.config.AppProperties;
import com.school.dto.BookForm;
import com.school.dto.BookIssueForm;
import com.school.entity.Book;
import com.school.entity.BookIssue;
import com.school.entity.Employee;
import com.school.entity.Student;
import com.school.entity.enums.BookIssueStatus;
import com.school.entity.enums.EmployeeStatus;
import com.school.entity.enums.StudentStatus;
import com.school.exception.BusinessException;
import com.school.exception.DuplicateResourceException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.BookIssueRepository;
import com.school.repository.BookRepository;
import com.school.repository.EmployeeRepository;
import com.school.repository.StudentRepository;
import com.school.security.CurrentUserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Library catalogue, circulation (issue / return / lost) and fines. */
@Service
public class LibraryService {

    private final BookRepository bookRepository;
    private final BookIssueRepository issueRepository;
    private final StudentRepository studentRepository;
    private final EmployeeRepository employeeRepository;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;
    private final AppProperties appProperties;

    public LibraryService(BookRepository bookRepository, BookIssueRepository issueRepository,
                          StudentRepository studentRepository, EmployeeRepository employeeRepository,
                          CurrentUserService currentUserService, AuditService auditService,
                          AppProperties appProperties) {
        this.bookRepository = bookRepository;
        this.issueRepository = issueRepository;
        this.studentRepository = studentRepository;
        this.employeeRepository = employeeRepository;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
        this.appProperties = appProperties;
    }

    // ---------------------------------------------------------------- catalogue

    @Transactional(readOnly = true)
    public Page<Book> searchBooks(String q, String category, Pageable pageable) {
        return bookRepository.search(q, category, pageable);
    }

    @Transactional(readOnly = true)
    public List<String> categories() {
        return bookRepository.findCategories();
    }

    @Transactional(readOnly = true)
    public Book getBook(Long id) {
        return bookRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Book", id));
    }

    @Transactional(readOnly = true)
    public List<Book> availableBooks() {
        return bookRepository.findByAvailableCopiesGreaterThanOrderByTitleAsc(0);
    }

    @Transactional(readOnly = true)
    public BookForm bookFormFor(Long id) {
        Book b = getBook(id);
        BookForm f = new BookForm();
        f.setId(b.getId());
        f.setIsbn(b.getIsbn());
        f.setTitle(b.getTitle());
        f.setAuthor(b.getAuthor());
        f.setPublisher(b.getPublisher());
        f.setCategory(b.getCategory());
        f.setEdition(b.getEdition());
        f.setPublishedYear(b.getPublishedYear());
        f.setTotalCopies(b.getTotalCopies());
        f.setRackNumber(b.getRackNumber());
        f.setPrice(b.getPrice());
        return f;
    }

    @Transactional
    public Book createBook(BookForm form) {
        String isbn = form.getIsbn().trim();
        if (bookRepository.existsByIsbn(isbn)) {
            throw new DuplicateResourceException("A book with ISBN " + isbn + " already exists.");
        }
        Book book = new Book();
        apply(form, book);
        book.setIsbn(isbn);
        book.setTotalCopies(form.getTotalCopies());
        book.setAvailableCopies(form.getTotalCopies());
        Book saved = bookRepository.save(book);
        auditService.log("CREATE", "Book", saved.getId(), "Added " + saved.getTitle() + " (" + isbn + "), "
                + saved.getTotalCopies() + " copies");
        return saved;
    }

    @Transactional
    public Book updateBook(Long id, BookForm form) {
        Book book = bookRepository.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException("Book", id));
        String isbn = form.getIsbn().trim();
        if (bookRepository.existsByIsbnAndIdNot(isbn, id)) {
            throw new DuplicateResourceException("A book with ISBN " + isbn + " already exists.");
        }
        long issued = issueRepository.countByBookIdAndStatus(id, BookIssueStatus.ISSUED);
        if (form.getTotalCopies() < issued) {
            throw new BusinessException("Total copies cannot be less than the " + issued + " copies currently issued.");
        }
        apply(form, book);
        book.setIsbn(isbn);
        book.setTotalCopies(form.getTotalCopies());
        book.setAvailableCopies((int) (form.getTotalCopies() - issued));
        auditService.log("UPDATE", "Book", id, "Updated " + book.getTitle() + " (" + book.getTotalCopies()
                + " copies, " + book.getAvailableCopies() + " available)");
        return book;
    }

    @Transactional
    public void deleteBook(Long id) {
        Book book = getBook(id);
        if (issueRepository.countByBookIdAndStatus(id, BookIssueStatus.ISSUED) > 0) {
            throw new BusinessException("\"" + book.getTitle() + "\" has copies issued and cannot be deleted.");
        }
        if (issueRepository.existsByBookId(id)) {
            throw new BusinessException("\"" + book.getTitle() + "\" has circulation history and cannot be deleted.");
        }
        bookRepository.delete(book);
        bookRepository.flush();
        auditService.log("DELETE", "Book", id, "Deleted " + book.getTitle() + " (" + book.getIsbn() + ")");
    }

    private void apply(BookForm form, Book book) {
        book.setTitle(form.getTitle().trim());
        book.setAuthor(form.getAuthor().trim());
        book.setPublisher(blankToNull(form.getPublisher()));
        book.setCategory(blankToNull(form.getCategory()));
        book.setEdition(blankToNull(form.getEdition()));
        book.setPublishedYear(form.getPublishedYear());
        book.setRackNumber(blankToNull(form.getRackNumber()));
        book.setPrice(form.getPrice());
    }

    // ---------------------------------------------------------------- borrowers

    /** Active students (with class) for the issue form. */
    @Transactional(readOnly = true)
    public List<Student> activeStudents() {
        return studentRepository.search(null, null, null, StudentStatus.ACTIVE,
                PageRequest.of(0, 2000, Sort.by("firstName").and(Sort.by("lastName")))).getContent();
    }

    @Transactional(readOnly = true)
    public List<Employee> activeEmployees() {
        return employeeRepository.findByStatusOrderByFirstNameAsc(EmployeeStatus.ACTIVE);
    }

    public int loanDays() {
        return appProperties.getLibrary().getLoanDays();
    }

    // ---------------------------------------------------------------- circulation

    @Transactional
    public BookIssue issue(BookIssueForm form) {
        AppProperties.Library rules = appProperties.getLibrary();
        Long studentId = form.getStudentId();
        Long employeeId = form.getEmployeeId();
        if (BookIssueForm.STUDENT.equals(form.getBorrowerType())) {
            employeeId = null;
        } else if (BookIssueForm.EMPLOYEE.equals(form.getBorrowerType())) {
            studentId = null;
        }
        if ((studentId == null) == (employeeId == null)) {
            throw new BusinessException("Select exactly one borrower: a student or an employee.");
        }

        Book book = bookRepository.findByIdForUpdate(form.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book", form.getBookId()));
        if (book.getAvailableCopies() == null || book.getAvailableCopies() <= 0) {
            throw new BusinessException("No copies of \"" + book.getTitle() + "\" are available.");
        }

        BookIssue issue = new BookIssue();
        String borrower;
        if (studentId != null) {
            Long sid = studentId;
            Student student = studentRepository.findById(sid).orElseThrow(() -> new ResourceNotFoundException("Student", sid));
            if (student.getStatus() != StudentStatus.ACTIVE) {
                throw new BusinessException(student.getFullName() + " is not an active student.");
            }
            if (issueRepository.countByStudentIdAndStatus(sid, BookIssueStatus.ISSUED) >= rules.getMaxBooksPerBorrower()) {
                throw new BusinessException(student.getFullName() + " already has the maximum of "
                        + rules.getMaxBooksPerBorrower() + " books issued.");
            }
            if (issueRepository.existsByBookIdAndStudentIdAndStatus(book.getId(), sid, BookIssueStatus.ISSUED)) {
                throw new BusinessException(student.getFullName() + " already holds a copy of this book.");
            }
            issue.setStudent(student);
            borrower = student.getFullName() + " (" + student.getAdmissionNo() + ")";
        } else {
            Long eid = employeeId;
            Employee employee = employeeRepository.findById(eid).orElseThrow(() -> new ResourceNotFoundException("Employee", eid));
            if (employee.getStatus() != EmployeeStatus.ACTIVE) {
                throw new BusinessException(employee.getFullName() + " is not an active employee.");
            }
            if (issueRepository.countByEmployeeIdAndStatus(eid, BookIssueStatus.ISSUED) >= rules.getMaxBooksPerBorrower()) {
                throw new BusinessException(employee.getFullName() + " already has the maximum of "
                        + rules.getMaxBooksPerBorrower() + " books issued.");
            }
            if (issueRepository.existsByBookIdAndEmployeeIdAndStatus(book.getId(), eid, BookIssueStatus.ISSUED)) {
                throw new BusinessException(employee.getFullName() + " already holds a copy of this book.");
            }
            issue.setEmployee(employee);
            borrower = employee.getFullName() + " (" + employee.getEmployeeCode() + ")";
        }

        LocalDate issueDate = form.getIssueDate() != null ? form.getIssueDate() : LocalDate.now();
        LocalDate dueDate = form.getDueDate() != null ? form.getDueDate() : issueDate.plusDays(rules.getLoanDays());
        if (dueDate.isBefore(issueDate)) {
            throw new BusinessException("Due date must be on or after the issue date.");
        }
        issue.setBook(book);
        issue.setIssueDate(issueDate);
        issue.setDueDate(dueDate);
        issue.setStatus(BookIssueStatus.ISSUED);
        issue.setFineAmount(BigDecimal.ZERO);
        issue.setIssuedBy(currentUserService.currentUserReference());
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        BookIssue saved = issueRepository.save(issue);
        auditService.log("ISSUE", "BookIssue", saved.getId(), "Issued \"" + book.getTitle() + "\" to " + borrower
                + ", due " + dueDate);
        return saved;
    }

    @Transactional
    public BookIssue returnBook(Long issueId) {
        BookIssue issue = loadOpenIssue(issueId);
        Book book = lockBook(issue.getBook().getId());
        LocalDate today = LocalDate.now();
        BigDecimal fine = calculateFine(issue.getDueDate(), today);
        issue.setReturnDate(today);
        issue.setFineAmount(fine);
        issue.setFinePaid(fine.signum() == 0);
        issue.setStatus(BookIssueStatus.RETURNED);
        book.setAvailableCopies(Math.min(book.getAvailableCopies() + 1, book.getTotalCopies()));
        auditService.log("RETURN", "BookIssue", issueId, "Returned \"" + book.getTitle() + "\" by "
                + issue.getBorrowerName() + (fine.signum() > 0 ? ", fine " + fine : ""));
        return issue;
    }

    @Transactional
    public BookIssue markLost(Long issueId) {
        BookIssue issue = loadOpenIssue(issueId);
        Book book = lockBook(issue.getBook().getId());
        BigDecimal fine = book.getPrice() != null ? book.getPrice() : BigDecimal.ZERO;
        issue.setStatus(BookIssueStatus.LOST);
        issue.setFineAmount(fine);
        issue.setFinePaid(fine.signum() == 0);
        // The lost copy was already out of the available pool; it now leaves the collection.
        book.setTotalCopies(Math.max(book.getTotalCopies() - 1, 0));
        book.setAvailableCopies(Math.min(book.getAvailableCopies(), book.getTotalCopies()));
        auditService.log("LOST", "BookIssue", issueId, "\"" + book.getTitle() + "\" reported lost by "
                + issue.getBorrowerName() + ", fine " + fine);
        return issue;
    }

    @Transactional
    public BookIssue markFinePaid(Long issueId) {
        BookIssue issue = getIssue(issueId);
        if (issue.getStatus() == BookIssueStatus.ISSUED) {
            throw new BusinessException("The book has not been returned yet.");
        }
        if (issue.getFineAmount() == null || issue.getFineAmount().signum() == 0) {
            throw new BusinessException("There is no fine on this issue.");
        }
        if (issue.isFinePaid()) {
            throw new BusinessException("The fine has already been paid.");
        }
        issue.setFinePaid(true);
        auditService.log("PAYMENT", "BookIssue", issueId, "Library fine " + issue.getFineAmount() + " paid by "
                + issue.getBorrowerName());
        return issue;
    }

    /** Fine for returning on {@code returnDate}: days late times the configured fine per day. */
    public BigDecimal calculateFine(LocalDate dueDate, LocalDate returnDate) {
        long late = Math.max(0, ChronoUnit.DAYS.between(dueDate, returnDate));
        return appProperties.getLibrary().getFinePerDay().multiply(BigDecimal.valueOf(late));
    }

    @Transactional(readOnly = true)
    public BookIssue getIssue(Long id) {
        return issueRepository.findWithDetailsById(id).orElseThrow(() -> new ResourceNotFoundException("Book issue", id));
    }

    @Transactional(readOnly = true)
    public Page<BookIssue> searchIssues(String q, BookIssueStatus status, boolean overdueOnly, Pageable pageable) {
        return issueRepository.searchRegister(q, status, overdueOnly, LocalDate.now(), pageable);
    }

    @Transactional(readOnly = true)
    public List<BookIssue> overdue() {
        return issueRepository.findOverdue(LocalDate.now());
    }

    /** Circulation history of a student (book loaded), newest first. Used by the student/parent portal. */
    @Transactional(readOnly = true)
    public List<BookIssue> issuesOfStudent(Long studentId) {
        return issueRepository.findByStudentId(studentId);
    }

    private BookIssue loadOpenIssue(Long issueId) {
        BookIssue issue = getIssue(issueId);
        if (issue.getStatus() != BookIssueStatus.ISSUED) {
            throw new BusinessException("This book is not currently issued (status " + issue.getStatus() + ").");
        }
        return issue;
    }

    private Book lockBook(Long bookId) {
        return bookRepository.findByIdForUpdate(bookId).orElseThrow(() -> new ResourceNotFoundException("Book", bookId));
    }

    private static String blankToNull(String s) {
        return StringUtils.hasText(s) ? s.trim() : null;
    }
}
