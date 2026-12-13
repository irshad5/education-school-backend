package com.edumanage.exam;

import com.edumanage.exam.ExamDtos.CreateExamRequest;
import com.edumanage.exam.ExamDtos.ExamResponse;
import com.edumanage.exam.ExamDtos.ExamResultResponse;
import com.edumanage.exam.ExamDtos.RecordResultRequest;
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
@RequestMapping("/api/v1/exams")
public class ExamController {

    private final ExamService examService;
    private final TenantPrincipal tenantPrincipal;

    public ExamController(ExamService examService, TenantPrincipal tenantPrincipal) {
        this.examService = examService;
        this.tenantPrincipal = tenantPrincipal;
    }

    @GetMapping
    public List<ExamResponse> listExams(@AuthenticationPrincipal Jwt jwt) {
        return examService.listExams(tenantPrincipal.tenantId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN', 'TEACHER')")
    public ExamResponse createExam(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateExamRequest request) {
        return examService.createExam(tenantPrincipal.tenantId(jwt), request);
    }

    @GetMapping("/{examId}/results")
    public List<ExamResultResponse> listResults(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID examId) {
        return examService.listResults(tenantPrincipal.tenantId(jwt), examId);
    }

    @PostMapping("/{examId}/results")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN', 'TEACHER')")
    public ExamResultResponse recordResult(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID examId,
            @Valid @RequestBody RecordResultRequest request) {
        return examService.recordResult(tenantPrincipal.tenantId(jwt), examId, request);
    }
}