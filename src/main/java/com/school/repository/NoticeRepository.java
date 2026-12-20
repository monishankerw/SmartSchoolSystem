package com.school.repository;

import com.school.entity.Notice;
import com.school.entity.enums.NoticeAudience;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface NoticeRepository extends JpaRepository<Notice, Long> {

    @EntityGraph(attributePaths = "postedBy")
    @Query("select n from Notice n where (:q is null or lower(n.title) like lower(concat('%', :q, '%')))")
    Page<Notice> search(@Param("q") String q, Pageable pageable);

    /** Active notices visible to the given audiences, pinned first. */
    @EntityGraph(attributePaths = "postedBy")
    @Query("select n from Notice n where n.audience in :audiences and n.publishDate <= :today "
            + "and (n.expiryDate is null or n.expiryDate >= :today) order by n.pinned desc, n.publishDate desc")
    List<Notice> findActiveForAudiences(@Param("audiences") Collection<NoticeAudience> audiences,
                                        @Param("today") LocalDate today, Pageable pageable);

    @EntityGraph(attributePaths = "postedBy")
    @Query("select n from Notice n where n.id = :id")
    Optional<Notice> findWithPostedById(@Param("id") Long id);

    /** Paged active notices for the given audiences with an optional title search. */
    @EntityGraph(attributePaths = "postedBy")
    @Query(value = "select n from Notice n where n.audience in :audiences and n.publishDate <= :today "
            + "and (n.expiryDate is null or n.expiryDate >= :today) "
            + "and (:q is null or lower(n.title) like lower(concat('%', :q, '%')))",
            countQuery = "select count(n) from Notice n where n.audience in :audiences and n.publishDate <= :today "
            + "and (n.expiryDate is null or n.expiryDate >= :today) "
            + "and (:q is null or lower(n.title) like lower(concat('%', :q, '%')))")
    Page<Notice> searchActiveForAudiences(@Param("q") String q, @Param("audiences") Collection<NoticeAudience> audiences,
                                          @Param("today") LocalDate today, Pageable pageable);
}
