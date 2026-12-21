package com.school.repository;

import com.school.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @Query("select u from User u where (:q is null or lower(u.username) like lower(concat('%', :q, '%')) "
            + "or lower(u.fullName) like lower(concat('%', :q, '%')) or lower(u.email) like lower(concat('%', :q, '%')))")
    Page<User> search(@Param("q") String q, Pageable pageable);

    @Query("select distinct u from User u join u.roles r where r.name in :roles and u.enabled = true")
    List<User> findActiveByRoleNames(@Param("roles") List<String> roles);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update User u set u.lastLoginAt = :at where u.id = :id")
    int updateLastLogin(@Param("id") Long id, @Param("at") LocalDateTime at);
}
