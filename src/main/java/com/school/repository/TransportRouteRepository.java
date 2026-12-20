package com.school.repository;

import com.school.entity.TransportRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TransportRouteRepository extends JpaRepository<TransportRoute, Long> {

    @Query("select r from TransportRoute r left join fetch r.vehicle order by r.routeCode")
    List<TransportRoute> findAllWithVehicle();

    @Query("select r from TransportRoute r left join fetch r.vehicle where r.id = :id")
    Optional<TransportRoute> findWithVehicleById(@Param("id") Long id);

    boolean existsByRouteCodeIgnoreCase(String routeCode);

    boolean existsByRouteCodeIgnoreCaseAndIdNot(String routeCode, Long id);

    boolean existsByVehicleId(Long vehicleId);
}
