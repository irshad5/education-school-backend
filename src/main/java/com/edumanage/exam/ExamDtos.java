package com.edumanage.exam;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public final class ExamDtos {
    private ExamDtos() {}

    public record CreateExamRequest(
            @NotBlank @Size(max = 150) String name,
            @Size(max = 80) String term,
            @NotBlank @Size(max = 100) String className,
            @NotNull LocalDate examDate,
            @NotNull @DecimalMin("1.00") BigDecimal maxMarks,
            @NotNull @DecimalMin("0.00") BigDecimal passingMarks
    ) {}

    public record ExamResponse(
            UUID id,
            String name,
            String term,
            String className,
            LocalDate examDate,
            BigDecimal maxMarks,
            BigDecimal passingMarks
    ) {
        static ExamResponse from(Exam e) {
            return new ExamResponse(
                    e.getId(), e.getName(), e.getTerm(), e.getClassName(),
                    e.getExamDate(), e.getMaxMarks(), e.getPassingMarks()
            );
        }
    }

    public record RecordResultRequest(
            @NotNull UUID studentId,
            @NotBlank @Size(max = 100) String subject,
            @NotNull @DecimalMin("0.00") BigDecimal marksObtained,
            @Size(max = 255) String remarks
    ) {}

    public record ExamResultResponse(
            UUID id,
            UUID examId,
            UUID studentId,
            String studentName,
            String admissionNumber,
            String subject,
            BigDecimal marksObtained,
            BigDecimal maxMarks,
            String grade,
            boolean passed,
            String remarks
    ) {}
}