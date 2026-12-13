package com.edumanage.transport;

import com.edumanage.student.Student;
import com.edumanage.student.StudentRepository;
import com.edumanage.transport.TransportDtos.AssignStudentRequest;
import com.edumanage.transport.TransportDtos.AssignmentResponse;
import com.edumanage.transport.TransportDtos.CreateRouteRequest;
import com.edumanage.transport.TransportDtos.RouteResponse;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransportService {

    private final TransportRouteRepository routes;
    private final TransportAssignmentRepository assignments;
    private final StudentRepository students;

    public TransportService(
            TransportRouteRepository routes,
            TransportAssignmentRepository assignments,
            StudentRepository students) {
        this.routes = routes;
        this.assignments = assignments;
        this.students = students;
    }

    @Transactional(readOnly = true)
    public List<RouteResponse> listRoutes(UUID tenantId) {
        return routes.findAllByTenantIdOrderByRouteNameAsc(tenantId)
                .stream()
                .map(r -> toRouteResponse(tenantId, r))
                .toList();
    }

    @Transactional
    public RouteResponse createRoute(UUID tenantId, CreateRouteRequest req) {
        TransportRoute route = new TransportRoute();
        route.setTenantId(tenantId);
        route.setRouteName(req.routeName().trim());
        route.setVehicleNumber(req.vehicleNumber().trim().toUpperCase());
        route.setDriverName(req.driverName().trim());
        route.setDriverPhone(req.driverPhone().trim());
        route.setMonthlyFee(req.monthlyFee());
        route.setCapacity(req.capacity());

        return toRouteResponse(tenantId, routes.save(route));
    }

    @Transactional(readOnly = true)
    public List<AssignmentResponse> listAssignments(UUID tenantId, UUID routeId) {
        List<TransportAssignment> list = (routeId != null)
                ? assignments.findAllByTenantIdAndRouteIdOrderByCreatedAtDesc(tenantId, routeId)
                : assignments.findAllByTenantIdOrderByCreatedAtDesc(tenantId);

        Map<UUID, TransportRoute> routeMap = routes.findAllByTenantIdOrderByRouteNameAsc(tenantId)
                .stream()
                .collect(Collectors.toMap(TransportRoute::getId, Function.identity()));

        Map<UUID, Student> studentMap = students.findAllById(
                        list.stream().map(TransportAssignment::getStudentId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(Student::getId, Function.identity()));

        return list.stream()
                .map(a -> toAssignmentResponse(a, routeMap.get(a.getRouteId()), studentMap.get(a.getStudentId())))
                .toList();
    }

    @Transactional
    public AssignmentResponse assignStudent(UUID tenantId, AssignStudentRequest req) {
        TransportRoute route = routes.findByIdAndTenantId(req.routeId(), tenantId)
                .orElseThrow(() -> new NoSuchElementException("Transport route not found"));

        Student student = students.findByIdAndTenantId(req.studentId(), tenantId)
                .orElseThrow(() -> new NoSuchElementException("Student not found"));

        long occupied = assignments.countByTenantIdAndRouteIdAndStatus(tenantId, route.getId(), "ACTIVE");
        if (occupied >= route.getCapacity()) {
            throw new IllegalArgumentException("Selected route has reached full vehicle capacity");
        }

        TransportAssignment assignment = assignments
                .findByTenantIdAndStudentId(tenantId, student.getId())
                .orElseGet(() -> {
                    TransportAssignment created = new TransportAssignment();
                    created.setTenantId(tenantId);
                    created.setStudentId(student.getId());
                    return created;
                });

        assignment.setRouteId(route.getId());
        assignment.setPickupStop(req.pickupStop().trim());
        assignment.setStatus("ACTIVE");

        return toAssignmentResponse(assignments.save(assignment), route, student);
    }

    @Transactional
    public void unassign(UUID tenantId, UUID assignmentId) {
        TransportAssignment assignment = assignments.findByIdAndTenantId(assignmentId, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Transport assignment not found"));
        assignments.delete(assignment);
    }

    private RouteResponse toRouteResponse(UUID tenantId, TransportRoute r) {
        long count = assignments.countByTenantIdAndRouteIdAndStatus(tenantId, r.getId(), "ACTIVE");
        return new RouteResponse(
                r.getId(),
                r.getRouteName(),
                r.getVehicleNumber(),
                r.getDriverName(),
                r.getDriverPhone(),
                r.getMonthlyFee(),
                r.getCapacity(),
                count
        );
    }

    private AssignmentResponse toAssignmentResponse(TransportAssignment a, TransportRoute route, Student student) {
        String fullName = student != null
                ? (student.getFirstName() + (student.getLastName() != null ? " " + student.getLastName() : "")).trim()
                : "Unknown Student";
        String admNo = student != null ? student.getAdmissionNumber() : "—";
        String className = student != null
                ? (student.getClassName() + (student.getSectionName() != null ? " " + student.getSectionName() : "")).trim()
                : "—";

        return new AssignmentResponse(
                a.getId(),
                a.getRouteId(),
                route != null ? route.getRouteName() : "—",
                route != null ? route.getVehicleNumber() : "—",
                a.getStudentId(),
                fullName,
                admNo,
                className,
                a.getPickupStop(),
                a.getStatus()
        );
    }
}