package com.edumanage.teacher;

import com.edumanage.security.TenantPrincipal;
import com.edumanage.teacher.TeacherDtos.TeacherRequest;
import com.edumanage.teacher.TeacherDtos.TeacherResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/teachers")
public class TeacherController {
    private final TeacherService teacherService;
    private final TenantPrincipal tenantPrincipal;

    public TeacherController(TeacherService teacherService, TenantPrincipal tenantPrincipal) {
        this.teacherService = teacherService;
        this.tenantPrincipal = tenantPrincipal;
    }

    @GetMapping
    public List<TeacherResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return teacherService.list(tenantPrincipal.tenantId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public TeacherResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody TeacherRequest request
    ) {
        return teacherService.create(tenantPrincipal.tenantId(jwt), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public TeacherResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody TeacherRequest request
    ) {
        return teacherService.update(tenantPrincipal.tenantId(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public void deactivate(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        teacherService.deactivate(tenantPrincipal.tenantId(jwt), id);
    }
}