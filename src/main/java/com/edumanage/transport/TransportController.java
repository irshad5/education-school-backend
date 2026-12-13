package com.edumanage.transport;

import com.edumanage.security.TenantPrincipal;
import com.edumanage.transport.TransportDtos.AssignStudentRequest;
import com.edumanage.transport.TransportDtos.AssignmentResponse;
import com.edumanage.transport.TransportDtos.CreateRouteRequest;
import com.edumanage.transport.TransportDtos.RouteResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transport")
public class TransportController {

    private final TransportService transportService;
    private final TenantPrincipal tenantPrincipal;

    public TransportController(TransportService transportService, TenantPrincipal tenantPrincipal) {
        this.transportService = transportService;
        this.tenantPrincipal = tenantPrincipal;
    }

    @GetMapping("/routes")
    public List<RouteResponse> listRoutes(@AuthenticationPrincipal Jwt jwt) {
        return transportService.listRoutes(tenantPrincipal.tenantId(jwt));
    }

    @PostMapping("/routes")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public RouteResponse createRoute(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateRouteRequest request) {
        return transportService.createRoute(tenantPrincipal.tenantId(jwt), request);
    }

    @GetMapping("/assignments")
    public List<AssignmentResponse> listAssignments(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) UUID routeId) {
        return transportService.listAssignments(tenantPrincipal.tenantId(jwt), routeId);
    }

    @PostMapping("/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public AssignmentResponse assignStudent(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AssignStudentRequest request) {
        return transportService.assignStudent(tenantPrincipal.tenantId(jwt), request);
    }

    @DeleteMapping("/assignments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public void unassign(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        transportService.unassign(tenantPrincipal.tenantId(jwt), id);
    }
}