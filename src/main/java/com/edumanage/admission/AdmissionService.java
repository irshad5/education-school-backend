package com.edumanage.admission;

import com.edumanage.student.StudentController.StudentResponse;
import com.edumanage.student.StudentRequest;
import com.edumanage.student.StudentService;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdmissionService {

    private final AdmissionRepository admissions;
    private final StudentService studentService;

    public AdmissionService(AdmissionRepository admissions, StudentService studentService) {
        this.admissions = admissions;
        this.studentService = studentService;
    }

    @Transactional(readOnly = true)
    public List<AdmissionResponse> list(UUID tenantId) {
        return admissions.findAllByTenantIdOrderByCreatedAtDesc(tenantId)
                .stream()
                .map(AdmissionResponse::from)
                .toList();
    }

    @Transactional
    public AdmissionResponse create(UUID tenantId, AdmissionRequest req) {
        Admission admission = new Admission();
        admission.setTenantId(tenantId);
        admission.setApplicationNumber(req.applicationNumber().trim());
        admission.setFirstName(req.firstName().trim());
        admission.setLastName(blankToNull(req.lastName()));
        admission.setDateOfBirth(req.dateOfBirth());
        admission.setGender(blankToNull(req.gender()));
        admission.setTargetClass(req.targetClass().trim());
        admission.setTargetSection(blankToNull(req.targetSection()));
        admission.setGuardianName(req.guardianName().trim());
        admission.setGuardianPhone(req.guardianPhone().trim());
        admission.setAddress(blankToNull(req.address()));
        admission.setNotes(blankToNull(req.notes()));
        admission.setStatus("PENDING");
        return AdmissionResponse.from(admissions.save(admission));
    }

    @Transactional
    public AdmissionResponse reject(UUID tenantId, UUID id, String notes) {
        Admission admission = findOwned(tenantId, id);
        admission.setStatus("REJECTED");
        if (notes != null && !notes.isBlank()) {
            admission.setNotes(notes.trim());
        }
        return AdmissionResponse.from(admissions.save(admission));
    }

    @Transactional
    public StudentResponse enroll(UUID tenantId, UUID id, String admissionNumberOverride) {
        Admission admission = findOwned(tenantId, id);
        if ("ENROLLED".equals(admission.getStatus())) {
            throw new IllegalStateException("Admission application is already enrolled");
        }

        String admNo = (admissionNumberOverride != null && !admissionNumberOverride.isBlank())
                ? admissionNumberOverride.trim()
                : admission.getApplicationNumber();

        StudentRequest studentReq = new StudentRequest(
                admNo,
                admission.getFirstName(),
                admission.getLastName(),
                admission.getDateOfBirth(),
                admission.getGender(),
                admission.getTargetClass(),
                admission.getTargetSection(),
                admission.getGuardianName(),
                admission.getGuardianPhone(),
                admission.getAddress()
        );

        StudentResponse created = studentService.create(tenantId, studentReq);
        admission.setStatus("ENROLLED");
        admissions.save(admission);
        return created;
    }

    private Admission findOwned(UUID tenantId, UUID id) {
        return admissions.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Admission application not found"));
    }

    private String blankToNull(String val) {
        return (val == null || val.isBlank()) ? null : val.trim();
    }
}