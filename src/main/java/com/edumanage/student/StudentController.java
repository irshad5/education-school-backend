package com.edumanage.student;

import com.edumanage.security.TenantPrincipal;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/students")
public class StudentController {

    private final StudentService studentService;
    private final TenantPrincipal tenantPrincipal;

    public StudentController(StudentService studentService, TenantPrincipal tenantPrincipal) {
        this.studentService = studentService;
        this.tenantPrincipal = tenantPrincipal;
    }

    public record StudentResponse(UUID id, String admissionNumber, String firstName, String lastName,
                                  java.time.LocalDate dateOfBirth, String gender, String className, String sectionName,
                                  String guardianName, String guardianPhone, String address, String status) {
        static StudentResponse from(Student s) {
            return new StudentResponse(s.getId(), s.getAdmissionNumber(), s.getFirstName(), s.getLastName(),
                    s.getDateOfBirth(), s.getGender(), s.getClassName(), s.getSectionName(),
                    s.getGuardianName(), s.getGuardianPhone(), s.getAddress(), s.getStatus());
        }
    }

    @GetMapping
    public List<StudentResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return studentService.listActive(tenantPrincipal.tenantId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody StudentRequest request) {
        return studentService.create(tenantPrincipal.tenantId(jwt), request);
    }

    @PutMapping("/{id}")
    public StudentResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                  @Valid @RequestBody StudentRequest request) {
        return studentService.update(tenantPrincipal.tenantId(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        studentService.deactivate(tenantPrincipal.tenantId(jwt), id);
    }
}