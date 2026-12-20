package com.school.repository;

import com.school.entity.StudentTransport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentTransportRepository extends JpaRepository<StudentTransport, Long> {

    @Query("select st from StudentTransport st join fetch st.student s join fetch s.section sec join fetch sec.schoolClass "
            + "join fetch st.route r where (:routeId is null or r.id = :routeId) order by r.routeCode, s.firstName")
    List<StudentTransport> search(@Param("routeId") Long routeId);

    @Query("select st from StudentTransport st join fetch st.route r left join fetch r.vehicle where st.student.id = :studentId")
    Optional<StudentTransport> findByStudentId(@Param("studentId") Long studentId);

    boolean existsByStudentId(Long studentId);

    long countByRouteIdAndActiveTrue(Long routeId);

    long countByActiveTrue();

    @Query("select st from StudentTransport st join fetch st.student s join fetch s.section sec join fetch sec.schoolClass "
            + "join fetch st.route r left join fetch r.vehicle where st.id = :id")
    Optional<StudentTransport> findWithDetailsById(@Param("id") Long id);

    /** Rows of [routeId, active student count]. */
    @Query("select st.route.id, count(st) from StudentTransport st where st.active = true group by st.route.id")
    List<Object[]> countActiveByRoute();

    boolean existsByRouteId(Long routeId);

    long deleteByRouteIdAndActiveFalse(Long routeId);
}
