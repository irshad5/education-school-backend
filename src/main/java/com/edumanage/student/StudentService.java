package com.edumanage.student;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentService {

    private final StudentRepository students;

    public StudentService(StudentRepository students) {
        this.students = students;
    }

    @Transactional(readOnly = true)
    public List<StudentController.StudentResponse> listActive(UUID tenantId) {
        return students.findAllByTenantIdAndStatusOrderByFirstNameAsc(tenantId, "ACTIVE")
                .stream()
                .map(StudentController.StudentResponse::from)
                .toList();
    }

    @Transactional
    public StudentController.StudentResponse create(UUID tenantId, StudentRequest request) {
        Student saved = students.save(Student.create(tenantId, request));
        return StudentController.StudentResponse.from(saved);
    }

    @Transactional
    public StudentController.StudentResponse update(UUID tenantId, UUID id, StudentRequest request) {
        Student student = students.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        student.update(request);
        return StudentController.StudentResponse.from(students.save(student));
    }

    @Transactional
    public void deactivate(UUID tenantId, UUID id) {
        Student student = students.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        student.deactivate();
        students.save(student);
    }
}