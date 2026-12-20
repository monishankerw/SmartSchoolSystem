package com.school.service;

import com.school.dto.StudentTransportForm;
import com.school.dto.VehicleForm;
import com.school.entity.Student;
import com.school.entity.StudentTransport;
import com.school.entity.TransportRoute;
import com.school.entity.Vehicle;
import com.school.entity.enums.StudentStatus;
import com.school.entity.enums.VehicleType;
import com.school.exception.BusinessException;
import com.school.exception.DuplicateResourceException;
import com.school.repository.StudentRepository;
import com.school.repository.StudentTransportRepository;
import com.school.repository.TransportRouteRepository;
import com.school.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransportServiceTest {

    @Mock VehicleRepository vehicleRepository;
    @Mock TransportRouteRepository routeRepository;
    @Mock StudentTransportRepository assignmentRepository;
    @Mock StudentRepository studentRepository;
    @Mock AuditService auditService;

    TransportService service;

    @BeforeEach
    void setUp() {
        service = new TransportService(vehicleRepository, routeRepository, assignmentRepository, studentRepository,
                auditService);
        lenient().when(assignmentRepository.save(any(StudentTransport.class))).thenAnswer(inv -> {
            StudentTransport st = inv.getArgument(0);
            st.setId(50L);
            return st;
        });
    }

    private static Vehicle vehicle(long id, int capacity) {
        Vehicle v = new Vehicle();
        v.setId(id);
        v.setRegistrationNumber("DL1PC1234");
        v.setCapacity(capacity);
        return v;
    }

    private static TransportRoute route(long id, Vehicle v) {
        TransportRoute r = new TransportRoute();
        r.setId(id);
        r.setRouteCode("R-01");
        r.setName("Dwarka");
        r.setVehicle(v);
        return r;
    }

    private static Student student(long id) {
        Student s = new Student();
        s.setId(id);
        s.setFirstName("Riya");
        s.setAdmissionNo("ADM2");
        s.setStatus(StudentStatus.ACTIVE);
        return s;
    }

    private static StudentTransportForm form(long studentId, long routeId) {
        StudentTransportForm f = new StudentTransportForm();
        f.setStudentId(studentId);
        f.setRouteId(routeId);
        f.setPickupPoint("Sec 7");
        f.setStartDate(LocalDate.now());
        return f;
    }

    @Test
    void assignSucceedsWhenSeatsAvailable() {
        when(assignmentRepository.findByStudentId(5L)).thenReturn(Optional.empty());
        when(studentRepository.findById(5L)).thenReturn(Optional.of(student(5)));
        when(routeRepository.findWithVehicleById(1L)).thenReturn(Optional.of(route(1, vehicle(9, 40))));
        when(assignmentRepository.countByRouteIdAndActiveTrue(1L)).thenReturn(39L);

        StudentTransport st = service.assign(form(5, 1));

        assertThat(st.isActive()).isTrue();
        assertThat(st.getPickupPoint()).isEqualTo("Sec 7");
        verify(auditService).log(any(), any(), any(), any());
    }

    @Test
    void assignRejectedWhenVehicleFull() {
        when(assignmentRepository.findByStudentId(5L)).thenReturn(Optional.empty());
        when(studentRepository.findById(5L)).thenReturn(Optional.of(student(5)));
        when(routeRepository.findWithVehicleById(1L)).thenReturn(Optional.of(route(1, vehicle(9, 16))));
        when(assignmentRepository.countByRouteIdAndActiveTrue(1L)).thenReturn(16L);

        assertThatThrownBy(() -> service.assign(form(5, 1)))
                .isInstanceOf(BusinessException.class).hasMessageContaining("full");
        verify(assignmentRepository, never()).save(any());
    }

    @Test
    void assignRejectedWhenStudentAlreadyAssigned() {
        StudentTransport existing = new StudentTransport();
        existing.setId(3L);
        existing.setActive(true);
        existing.setRoute(route(2, vehicle(9, 40)));
        when(assignmentRepository.findByStudentId(5L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.assign(form(5, 1))).isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void reassigningInactiveStudentReusesRecord() {
        StudentTransport existing = new StudentTransport();
        existing.setId(3L);
        existing.setActive(false);
        existing.setRoute(route(2, vehicle(8, 40)));
        when(assignmentRepository.findByStudentId(5L)).thenReturn(Optional.of(existing));
        when(studentRepository.findById(5L)).thenReturn(Optional.of(student(5)));
        when(routeRepository.findWithVehicleById(1L)).thenReturn(Optional.of(route(1, vehicle(9, 40))));
        when(assignmentRepository.countByRouteIdAndActiveTrue(1L)).thenReturn(2L);

        StudentTransport st = service.assign(form(5, 1));

        assertThat(st).isSameAs(existing);
        assertThat(st.isActive()).isTrue();
        assertThat(st.getRoute().getId()).isEqualTo(1L);
    }

    @Test
    void cannotDeleteVehicleAssignedToRoute() {
        when(vehicleRepository.findById(9L)).thenReturn(Optional.of(vehicle(9, 40)));
        when(routeRepository.existsByVehicleId(9L)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteVehicle(9L)).isInstanceOf(BusinessException.class);
        verify(vehicleRepository, never()).delete(any());
    }

    @Test
    void cannotDeleteRouteWithActiveStudents() {
        when(routeRepository.findWithVehicleById(1L)).thenReturn(Optional.of(route(1, null)));
        when(assignmentRepository.countByRouteIdAndActiveTrue(1L)).thenReturn(2L);

        assertThatThrownBy(() -> service.deleteRoute(1L)).isInstanceOf(BusinessException.class)
                .hasMessageContaining("active students");
        verify(routeRepository, never()).delete(any());
    }

    @Test
    void deleteRouteWithoutActiveStudentsSucceeds() {
        TransportRoute r = route(1, null);
        when(routeRepository.findWithVehicleById(1L)).thenReturn(Optional.of(r));
        when(assignmentRepository.countByRouteIdAndActiveTrue(1L)).thenReturn(0L);

        service.deleteRoute(1L);

        verify(assignmentRepository).deleteByRouteIdAndActiveFalse(1L);
        verify(routeRepository).delete(r);
    }

    @Test
    void duplicateRegistrationRejected() {
        when(vehicleRepository.existsByRegistrationNumberIgnoreCase("DL1PC1234")).thenReturn(true);
        VehicleForm f = new VehicleForm();
        f.setRegistrationNumber("dl 1pc-1234");
        f.setVehicleType(VehicleType.BUS);
        f.setCapacity(40);
        f.setDriverName("Ram");
        f.setDriverPhone("9811100001");

        assertThatThrownBy(() -> service.saveVehicle(f)).isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void flagsVehiclesWithExpiringDocuments() {
        Vehicle ok = vehicle(1, 40);
        ok.setInsuranceExpiry(LocalDate.now().plusDays(200));
        ok.setFitnessExpiry(LocalDate.now().plusDays(90));
        Vehicle soon = vehicle(2, 40);
        soon.setInsuranceExpiry(LocalDate.now().plusDays(10));
        Vehicle expired = vehicle(3, 40);
        expired.setFitnessExpiry(LocalDate.now().minusDays(1));

        Set<Long> ids = service.expiringVehicleIds(List.of(ok, soon, expired));

        assertThat(ids).containsExactlyInAnyOrder(2L, 3L);
    }
}
