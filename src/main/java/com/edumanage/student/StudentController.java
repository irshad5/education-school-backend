package com.edumanage.student;

import com.edumanage.common.exception.ResourceNotFoundException;
import com.edumanage.security.TenantPrincipal;
import com.edumanage.student.dto.BulkImportResult;
import com.edumanage.student.dto.PromoteStudentsRequest;
import com.edumanage.student.dto.Student360Response;
import com.edumanage.student.dto.StudentIdCardResponse;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/students")
public class StudentController {

    private final StudentService studentService;
    private final TenantPrincipal tenantPrincipal;

    public StudentController(StudentService studentService, TenantPrincipal tenantPrincipal) {
        this.studentService = studentService;
        this.tenantPrincipal = tenantPrincipal;
    }

    public record StudentResponse(
            UUID id,
            String admissionNumber,
            String firstName,
            String lastName,
            LocalDate dateOfBirth,
            String gender,
            String className,
            String sectionName,
            String guardianName,
            String guardianPhone,
            String address,
            String status
    ) {
        static StudentResponse from(Student s) {
            return new StudentResponse(
                    s.getId(),
                    s.getAdmissionNumber(),
                    s.getFirstName(),
                    s.getLastName(),
                    s.getDateOfBirth(),
                    s.getGender(),
                    s.getClassName(),
                    s.getSectionName(),
                    s.getGuardianName(),
                    s.getGuardianPhone(),
                    s.getAddress(),
                    s.getStatus()
            );
        }
    }

    @GetMapping
    public List<StudentResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return studentService.listActive(tenantPrincipal.tenantId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody StudentRequest request
    ) {
        return studentService.create(tenantPrincipal.tenantId(jwt), request);
    }

    @PutMapping("/{id}")
    public StudentResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody StudentRequest request
    ) {
        return studentService.update(tenantPrincipal.tenantId(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        studentService.deactivate(tenantPrincipal.tenantId(jwt), id);
    }

    @PostMapping("/promote")
    public ResponseEntity promoteStudents(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PromoteStudentsRequest request,
            Authentication auth
    ) {
        int promoted = studentService.promoteStudents(
                tenantPrincipal.tenantId(jwt),
                request,
                currentActor(auth),
                currentRole(auth)
        );
        return ResponseEntity.ok(Map.of("promotedCount", promoted));
    }

    @PostMapping(value = "/import-csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BulkImportResult> importCsv(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam("file") MultipartFile file,
            Authentication auth
    ) {
        return ResponseEntity.ok(studentService.importStudentsCsv(
                tenantPrincipal.tenantId(jwt),
                file,
                currentActor(auth),
                currentRole(auth)
        ));
    }

    @GetMapping("/{id}/360")
    public ResponseEntity<Student360Response> getStudent360(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(studentService.getStudent360(tenantPrincipal.tenantId(jwt), id));
    }

    private String currentActor(Authentication auth) {
        if (auth == null) return "system";
        if (auth.getPrincipal() instanceof Jwt jwt) {
            String email = jwt.getClaimAsString("email");
            if (email != null && !email.isBlank()) return email;
        }
        return auth.getName();
    }

    private String currentRole(Authentication auth) {
        if (auth == null) return "UNKNOWN";
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("UNKNOWN");
    }
    @GetMapping("/{id}/id-card")
    public ResponseEntity<StudentIdCardResponse> getIdCard(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id
    ) {
        String schoolName = jwt.getClaimAsString("school_name");
        return ResponseEntity.ok(studentService.getIdCard(tenantPrincipal.tenantId(jwt), id, schoolName));
    }

    @GetMapping(value = "/{id}/id-card.svg", produces = "image/svg+xml")
    public ResponseEntity<String> getIdCardSvg(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id
    ) {
        UUID tenantId = tenantPrincipal.tenantId(jwt);
        String schoolName = jwt.getClaimAsString("school_name");
        StudentIdCardResponse card = studentService.getIdCard(tenantId, id, schoolName);

        StudentService.StudentPhoto photo = null;
        try {
            photo = studentService.getPhoto(tenantId, id);
        } catch (ResourceNotFoundException ignored) {
            // Card still renders with initials fallback if no photo was uploaded.
        }

        return ResponseEntity.ok()
                .header("Content-Disposition", "inline; filename=\"id-card-" + card.admissionNumber() + ".svg\"")
                .body(studentService.renderIdCardSvg(card, photo));
    }

    @PostMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> uploadPhoto(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file
    ) {
        studentService.uploadPhoto(tenantPrincipal.tenantId(jwt), id, file);
        return ResponseEntity.noContent().build();
    }
// added photo
    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> getPhoto(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id
    ) {
        StudentService.StudentPhoto photo = studentService.getPhoto(tenantPrincipal.tenantId(jwt), id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(photo.contentType()))
                .cacheControl(CacheControl.noStore())
                .body(photo.data());
    }
}