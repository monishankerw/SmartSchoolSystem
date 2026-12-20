package com.school.repository;

import com.school.entity.Parent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ParentRepository extends JpaRepository<Parent, Long> {

    Optional<Parent> findByUserId(Long userId);

    Optional<Parent> findFirstByPrimaryPhone(String primaryPhone);
}
