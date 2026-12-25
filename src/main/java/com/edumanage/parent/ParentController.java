package com.edumanage.parent;

import com.edumanage.parent.ParentDtos.ParentRequest;
import com.edumanage.parent.ParentDtos.ParentResponse;
import com.edumanage.security.TenantPrincipal;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/parents")
public class ParentController {
    private final ParentService parentService;
    private final TenantPrincipal tenantPrincipal;

    public ParentController(ParentService parentService, TenantPrincipal tenantPrincipal) {
        this.parentService = parentService;
        this.tenantPrincipal = tenantPrincipal;
    }

    @GetMapping
    public List<ParentResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return parentService.list(tenantPrincipal.tenantId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public ParentResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ParentRequest request
    ) {
        return parentService.create(tenantPrincipal.tenantId(jwt), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public ParentResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody ParentRequest request
    ) {
        return parentService.update(tenantPrincipal.tenantId(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public void deactivate(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        parentService.deactivate(tenantPrincipal.tenantId(jwt), id);
    }
    // syn students to parents
    @GetMapping("/{parentId}/students")
    public List<ParentDtos.LinkedStudentResponse> listLinkedStudents(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID parentId
    ) {
        return parentService.listLinkedStudents(tenantPrincipal.tenantId(jwt), parentId);
    }

    @PostMapping("/{parentId}/students")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public void linkStudent(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID parentId,
            @Valid @RequestBody ParentDtos.LinkStudentRequest request
    ) {
        parentService.linkStudent(tenantPrincipal.tenantId(jwt), parentId, request.studentId());
    }

    @DeleteMapping("/{parentId}/students/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public void unlinkStudent(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID parentId,
            @PathVariable UUID studentId
    ) {
        parentService.unlinkStudent(tenantPrincipal.tenantId(jwt), parentId, studentId);
    }
}