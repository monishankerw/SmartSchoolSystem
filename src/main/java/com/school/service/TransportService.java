package com.school.service;

import com.school.dto.RouteForm;
import com.school.dto.StudentTransportForm;
import com.school.dto.VehicleForm;
import com.school.entity.Student;
import com.school.entity.StudentTransport;
import com.school.entity.TransportRoute;
import com.school.entity.Vehicle;
import com.school.entity.enums.StudentStatus;
import com.school.exception.BusinessException;
import com.school.exception.DuplicateResourceException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.StudentRepository;
import com.school.repository.StudentTransportRepository;
import com.school.repository.TransportRouteRepository;
import com.school.repository.VehicleRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** School transport: vehicles, routes and student route assignments. */
@Service
public class TransportService {

    /** Vehicles whose insurance or fitness certificate expires within this many days are flagged. */
    public static final int EXPIRY_WARNING_DAYS = 30;

    private final VehicleRepository vehicleRepository;
    private final TransportRouteRepository routeRepository;
    private final StudentTransportRepository assignmentRepository;
    private final StudentRepository studentRepository;
    private final AuditService auditService;

    public TransportService(VehicleRepository vehicleRepository, TransportRouteRepository routeRepository,
                            StudentTransportRepository assignmentRepository, StudentRepository studentRepository,
                            AuditService auditService) {
        this.vehicleRepository = vehicleRepository;
        this.routeRepository = routeRepository;
        this.assignmentRepository = assignmentRepository;
        this.studentRepository = studentRepository;
        this.auditService = auditService;
    }

    // ---------------------------------------------------------------- vehicles

    @Transactional(readOnly = true)
    public List<Vehicle> vehicles() {
        return vehicleRepository.findAllByOrderByRegistrationNumberAsc();
    }

    @Transactional(readOnly = true)
    public List<Vehicle> activeVehicles() {
        return vehicleRepository.findByActiveTrueOrderByRegistrationNumberAsc();
    }

    @Transactional(readOnly = true)
    public Vehicle getVehicle(Long id) {
        return vehicleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
    }

    /** Ids of vehicles whose insurance or fitness expires (or has expired) within {@link #EXPIRY_WARNING_DAYS}. */
    public Set<Long> expiringVehicleIds(List<Vehicle> vehicles) {
        LocalDate limit = LocalDate.now().plusDays(EXPIRY_WARNING_DAYS);
        Set<Long> ids = new HashSet<>();
        for (Vehicle v : vehicles) {
            if (v == null) {
                continue;
            }
            if (expiresBy(v.getInsuranceExpiry(), limit) || expiresBy(v.getFitnessExpiry(), limit)) {
                ids.add(v.getId());
            }
        }
        return ids;
    }

    private static boolean expiresBy(LocalDate date, LocalDate limit) {
        return date != null && !date.isAfter(limit);
    }

    @Transactional(readOnly = true)
    public VehicleForm vehicleFormFor(Long id) {
        Vehicle v = getVehicle(id);
        VehicleForm f = new VehicleForm();
        f.setId(v.getId());
        f.setRegistrationNumber(v.getRegistrationNumber());
        f.setVehicleType(v.getVehicleType());
        f.setModel(v.getModel());
        f.setCapacity(v.getCapacity());
        f.setDriverName(v.getDriverName());
        f.setDriverPhone(v.getDriverPhone());
        f.setDriverLicenseNo(v.getDriverLicenseNo());
        f.setInsuranceExpiry(v.getInsuranceExpiry());
        f.setFitnessExpiry(v.getFitnessExpiry());
        f.setActive(v.isActive());
        return f;
    }

    @Transactional
    public Vehicle saveVehicle(VehicleForm form) {
        boolean creating = form.getId() == null;
        String reg = form.getRegistrationNumber().trim().toUpperCase();
        boolean duplicate = creating ? vehicleRepository.existsByRegistrationNumberIgnoreCase(reg)
                : vehicleRepository.existsByRegistrationNumberIgnoreCaseAndIdNot(reg, form.getId());
        if (duplicate) {
            throw new DuplicateResourceException("Vehicle " + reg + " is already registered.");
        }
        Vehicle v = creating ? new Vehicle() : getVehicle(form.getId());
        if (!creating && form.getCapacity() < v.getCapacity()) {
            for (TransportRoute r : routeRepository.findAllWithVehicle()) {
                if (r.getVehicle() != null && Objects.equals(r.getVehicle().getId(), v.getId())) {
                    long riders = assignmentRepository.countByRouteIdAndActiveTrue(r.getId());
                    if (riders > form.getCapacity()) {
                        throw new BusinessException("Route " + r.getRouteCode() + " has " + riders
                                + " active students; capacity cannot be reduced to " + form.getCapacity() + ".");
                    }
                }
            }
        }
        v.setRegistrationNumber(reg);
        v.setVehicleType(form.getVehicleType());
        v.setModel(blankToNull(form.getModel()));
        v.setCapacity(form.getCapacity());
        v.setDriverName(form.getDriverName().trim());
        v.setDriverPhone(form.getDriverPhone().trim());
        v.setDriverLicenseNo(blankToNull(form.getDriverLicenseNo()));
        v.setInsuranceExpiry(form.getInsuranceExpiry());
        v.setFitnessExpiry(form.getFitnessExpiry());
        v.setActive(form.isActive());
        Vehicle saved = vehicleRepository.save(v);
        auditService.log(creating ? "CREATE" : "UPDATE", "Vehicle", saved.getId(),
                (creating ? "Added vehicle " : "Updated vehicle ") + reg);
        return saved;
    }

    @Transactional
    public void deleteVehicle(Long id) {
        Vehicle v = getVehicle(id);
        if (routeRepository.existsByVehicleId(id)) {
            throw new BusinessException("Vehicle " + v.getRegistrationNumber()
                    + " is assigned to a route. Assign another vehicle to the route first.");
        }
        vehicleRepository.delete(v);
        vehicleRepository.flush();
        auditService.log("DELETE", "Vehicle", id, "Deleted vehicle " + v.getRegistrationNumber());
    }

    // ---------------------------------------------------------------- routes

    @Transactional(readOnly = true)
    public List<TransportRoute> routes() {
        return routeRepository.findAllWithVehicle();
    }

    @Transactional(readOnly = true)
    public TransportRoute getRoute(Long id) {
        return routeRepository.findWithVehicleById(id).orElseThrow(() -> new ResourceNotFoundException("Route", id));
    }

    /** Route id to number of active students. Routes without students are absent. */
    @Transactional(readOnly = true)
    public Map<Long, Long> activeStudentCounts() {
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : assignmentRepository.countActiveByRoute()) {
            counts.put((Long) row[0], ((Number) row[1]).longValue());
        }
        return counts;
    }

    @Transactional(readOnly = true)
    public RouteForm routeFormFor(Long id) {
        TransportRoute r = getRoute(id);
        RouteForm f = new RouteForm();
        f.setId(r.getId());
        f.setRouteCode(r.getRouteCode());
        f.setName(r.getName());
        f.setStartPoint(r.getStartPoint());
        f.setEndPoint(r.getEndPoint());
        f.setStops(r.getStops());
        f.setDistanceKm(r.getDistanceKm());
        f.setMonthlyFee(r.getMonthlyFee());
        f.setVehicleId(r.getVehicle() != null ? r.getVehicle().getId() : null);
        return f;
    }

    @Transactional
    public TransportRoute saveRoute(RouteForm form) {
        boolean creating = form.getId() == null;
        String code = form.getRouteCode().trim().toUpperCase();
        boolean duplicate = creating ? routeRepository.existsByRouteCodeIgnoreCase(code)
                : routeRepository.existsByRouteCodeIgnoreCaseAndIdNot(code, form.getId());
        if (duplicate) {
            throw new DuplicateResourceException("Route code " + code + " already exists.");
        }
        TransportRoute r = creating ? new TransportRoute() : getRoute(form.getId());
        Vehicle vehicle = null;
        if (form.getVehicleId() != null) {
            vehicle = getVehicle(form.getVehicleId());
            if (!creating) {
                long riders = assignmentRepository.countByRouteIdAndActiveTrue(r.getId());
                if (riders > vehicle.getCapacity()) {
                    throw new BusinessException("Vehicle " + vehicle.getRegistrationNumber() + " seats "
                            + vehicle.getCapacity() + " but the route has " + riders + " active students.");
                }
            }
        }
        r.setRouteCode(code);
        r.setName(form.getName().trim());
        r.setStartPoint(form.getStartPoint().trim());
        r.setEndPoint(form.getEndPoint().trim());
        r.setStops(blankToNull(form.getStops()));
        r.setDistanceKm(form.getDistanceKm());
        r.setMonthlyFee(form.getMonthlyFee());
        r.setVehicle(vehicle);
        TransportRoute saved = routeRepository.save(r);
        auditService.log(creating ? "CREATE" : "UPDATE", "Route", saved.getId(),
                (creating ? "Added route " : "Updated route ") + code + " - " + saved.getName());
        return saved;
    }

    @Transactional
    public void deleteRoute(Long id) {
        TransportRoute r = getRoute(id);
        long riders = assignmentRepository.countByRouteIdAndActiveTrue(id);
        if (riders > 0) {
            throw new BusinessException("Route " + r.getRouteCode() + " has " + riders
                    + " active students and cannot be deleted.");
        }
        long removed = assignmentRepository.deleteByRouteIdAndActiveFalse(id);
        routeRepository.delete(r);
        routeRepository.flush();
        auditService.log("DELETE", "Route", id, "Deleted route " + r.getRouteCode()
                + (removed > 0 ? " and " + removed + " inactive assignment(s)" : ""));
    }

    // ---------------------------------------------------------------- student assignments

    @Transactional(readOnly = true)
    public List<StudentTransport> assignments(Long routeId) {
        return assignmentRepository.search(routeId);
    }

    @Transactional(readOnly = true)
    public StudentTransport getAssignment(Long id) {
        return assignmentRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transport assignment", id));
    }

    /** Transport assignment of a student (route and vehicle loaded). Used by the student/parent portal. */
    @Transactional(readOnly = true)
    public Optional<StudentTransport> forStudent(Long studentId) {
        return assignmentRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public List<Student> activeStudents() {
        return studentRepository.search(null, null, null, StudentStatus.ACTIVE,
                PageRequest.of(0, 2000, Sort.by("firstName").and(Sort.by("lastName")))).getContent();
    }

    @Transactional(readOnly = true)
    public StudentTransportForm assignmentFormFor(Long id) {
        StudentTransport st = getAssignment(id);
        StudentTransportForm f = new StudentTransportForm();
        f.setId(st.getId());
        f.setStudentId(st.getStudent().getId());
        f.setRouteId(st.getRoute().getId());
        f.setPickupPoint(st.getPickupPoint());
        f.setStartDate(st.getStartDate());
        f.setEndDate(st.getEndDate());
        f.setActive(st.isActive());
        return f;
    }

    /**
     * Creates or updates a student's assignment. A student has at most one assignment record: assigning a student
     * whose previous assignment is inactive re-uses that record.
     */
    @Transactional
    public StudentTransport assign(StudentTransportForm form) {
        StudentTransport st;
        boolean creating;
        if (form.getId() != null) {
            st = getAssignment(form.getId());
            if (!Objects.equals(st.getStudent().getId(), form.getStudentId())) {
                throw new BusinessException("The student of an existing assignment cannot be changed.");
            }
            creating = false;
        } else {
            Optional<StudentTransport> existing = assignmentRepository.findByStudentId(form.getStudentId());
            if (existing.isPresent() && existing.get().isActive()) {
                throw new DuplicateResourceException("This student is already assigned to route "
                        + existing.get().getRoute().getRouteCode() + ".");
            }
            st = existing.orElseGet(StudentTransport::new);
            creating = existing.isEmpty();
        }

        Student student = studentRepository.findById(form.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", form.getStudentId()));
        TransportRoute route = getRoute(form.getRouteId());
        if (form.isActive()) {
            if (student.getStatus() != StudentStatus.ACTIVE) {
                throw new BusinessException(student.getFullName() + " is not an active student.");
            }
            boolean alreadyCounted = st.getId() != null && st.isActive()
                    && Objects.equals(st.getRoute().getId(), route.getId());
            if (!alreadyCounted) {
                ensureSeatAvailable(route);
            }
        }
        st.setStudent(student);
        st.setRoute(route);
        st.setPickupPoint(form.getPickupPoint().trim());
        st.setStartDate(form.getStartDate());
        st.setEndDate(form.isActive() ? form.getEndDate()
                : (form.getEndDate() != null ? form.getEndDate() : LocalDate.now()));
        st.setActive(form.isActive());
        StudentTransport saved = assignmentRepository.save(st);
        auditService.log(creating ? "CREATE" : "UPDATE", "StudentTransport", saved.getId(),
                student.getFullName() + " (" + student.getAdmissionNo() + ") on route " + route.getRouteCode()
                        + ", pickup " + saved.getPickupPoint() + (saved.isActive() ? "" : " [inactive]"));
        return saved;
    }

    @Transactional
    public StudentTransport deactivate(Long id) {
        StudentTransport st = getAssignment(id);
        if (!st.isActive()) {
            throw new BusinessException("This assignment is already inactive.");
        }
        st.setActive(false);
        LocalDate today = LocalDate.now();
        st.setEndDate(today.isBefore(st.getStartDate()) ? st.getStartDate() : today);
        auditService.log("UPDATE", "StudentTransport", id, "Stopped transport for " + st.getStudent().getFullName()
                + " on route " + st.getRoute().getRouteCode());
        return st;
    }

    private void ensureSeatAvailable(TransportRoute route) {
        Vehicle vehicle = route.getVehicle();
        if (vehicle == null) {
            throw new BusinessException("Route " + route.getRouteCode() + " has no vehicle assigned.");
        }
        long riders = assignmentRepository.countByRouteIdAndActiveTrue(route.getId());
        if (riders >= vehicle.getCapacity()) {
            throw new BusinessException("Route " + route.getRouteCode() + " is full: vehicle "
                    + vehicle.getRegistrationNumber() + " seats " + vehicle.getCapacity() + ".");
        }
    }

    private static String blankToNull(String s) {
        return StringUtils.hasText(s) ? s.trim() : null;
    }
}
