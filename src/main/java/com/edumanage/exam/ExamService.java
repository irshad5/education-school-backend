package com.edumanage.exam;

import com.edumanage.exam.ExamDtos.CreateExamRequest;
import com.edumanage.exam.ExamDtos.ExamResponse;
import com.edumanage.exam.ExamDtos.ExamResultResponse;
import com.edumanage.exam.ExamDtos.RecordResultRequest;
import com.edumanage.student.Student;
import com.edumanage.student.StudentRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExamService {

    private final ExamRepository exams;
    private final ExamResultRepository results;
    private final StudentRepository students;

    public ExamService(ExamRepository exams, ExamResultRepository results, StudentRepository students) {
        this.exams = exams;
        this.results = results;
        this.students = students;
    }

    @Transactional(readOnly = true)
    public List<ExamResponse> listExams(UUID tenantId) {
        return exams.findAllByTenantIdOrderByExamDateDescCreatedAtDesc(tenantId)
                .stream()
                .map(ExamResponse::from)
                .toList();
    }

    @Transactional
    public ExamResponse createExam(UUID tenantId, CreateExamRequest req) {
        if (req.passingMarks().compareTo(req.maxMarks()) > 0) {
            throw new IllegalArgumentException("Passing marks cannot exceed max marks");
        }

        Exam exam = new Exam();
        exam.setTenantId(tenantId);
        exam.setName(req.name().trim());
        exam.setTerm(req.term() != null && !req.term().isBlank() ? req.term().trim() : null);
        exam.setClassName(req.className().trim());
        exam.setExamDate(req.examDate());
        exam.setMaxMarks(req.maxMarks());
        exam.setPassingMarks(req.passingMarks());

        return ExamResponse.from(exams.save(exam));
    }

    @Transactional(readOnly = true)
    public List<ExamResultResponse> listResults(UUID tenantId, UUID examId) {
        Exam exam = exams.findByIdAndTenantId(examId, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Exam not found"));

        List<ExamResult> list = results.findAllByTenantIdAndExamIdOrderBySubjectAsc(tenantId, examId);
        Map<UUID, Student> studentMap = students.findAllById(
                        list.stream().map(ExamResult::getStudentId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(Student::getId, Function.identity()));

        return list.stream()
                .map(r -> toResultResponse(r, exam, studentMap.get(r.getStudentId())))
                .toList();
    }

    @Transactional
    public ExamResultResponse recordResult(UUID tenantId, UUID examId, RecordResultRequest req) {
        Exam exam = exams.findByIdAndTenantId(examId, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Exam not found"));

        if (req.marksObtained().compareTo(exam.getMaxMarks()) > 0) {
            throw new IllegalArgumentException("Marks obtained cannot exceed max marks (" + exam.getMaxMarks() + ")");
        }

        Student student = students.findByIdAndTenantId(req.studentId(), tenantId)
                .orElseThrow(() -> new NoSuchElementException("Student not found"));

        String cleanSubject = req.subject().trim();
        ExamResult result = results
                .findByTenantIdAndExamIdAndStudentIdAndSubjectIgnoreCase(tenantId, examId, student.getId(), cleanSubject)
                .orElseGet(() -> {
                    ExamResult created = new ExamResult();
                    created.setTenantId(tenantId);
                    created.setExamId(examId);
                    created.setStudentId(student.getId());
                    created.setSubject(cleanSubject);
                    return created;
                });

        result.setMarksObtained(req.marksObtained());
        result.setRemarks(req.remarks() != null && !req.remarks().isBlank() ? req.remarks().trim() : null);

        return toResultResponse(results.save(result), exam, student);
    }

    private ExamResultResponse toResultResponse(ExamResult r, Exam exam, Student student) {
        String fullName = student != null
                ? (student.getFirstName() + (student.getLastName() != null ? " " + student.getLastName() : "")).trim()
                : "Unknown Student";
        String admNo = student != null ? student.getAdmissionNumber() : "—";

        double pct = (r.getMarksObtained().doubleValue() * 100.0) / exam.getMaxMarks().doubleValue();
        String grade = computeGrade(pct);
        boolean passed = r.getMarksObtained().compareTo(exam.getPassingMarks()) >= 0;

        return new ExamResultResponse(
                r.getId(),
                r.getExamId(),
                r.getStudentId(),
                fullName,
                admNo,
                r.getSubject(),
                r.getMarksObtained(),
                exam.getMaxMarks(),
                grade,
                passed,
                r.getRemarks()
        );
    }

    private String computeGrade(double p) {
        if (p >= 90) return "A+";
        if (p >= 80) return "A";
        if (p >= 70) return "B+";
        if (p >= 60) return "B";
        if (p >= 50) return "C";
        if (p >= 33) return "D";
        return "F";
    }
}