package com.school.repository;

import com.school.entity.Book;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("select b from Book b where (:category is null or b.category = :category) and (:q is null "
            + "or lower(b.title) like lower(concat('%', :q, '%')) or lower(b.author) like lower(concat('%', :q, '%')) "
            + "or lower(b.isbn) like lower(concat('%', :q, '%')))")
    Page<Book> search(@Param("q") String q, @Param("category") String category, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id = :id")
    Optional<Book> findByIdForUpdate(@Param("id") Long id);

    @Query("select distinct b.category from Book b where b.category is not null order by b.category")
    List<String> findCategories();

    List<Book> findByAvailableCopiesGreaterThanOrderByTitleAsc(Integer copies);

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    @Query("select coalesce(sum(b.totalCopies), 0) from Book b")
    long totalCopies();

    Optional<Book> findByIsbn(String isbn);
}
