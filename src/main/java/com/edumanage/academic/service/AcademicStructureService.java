package com.edumanage.academic.service;

import com.edumanage.academic.dto.*;
import com.edumanage.academic.entity.AcademicYear;
import com.edumanage.academic.entity.ClassSection;
import com.edumanage.academic.entity.SchoolClass;
import com.edumanage.academic.repository.AcademicYearRepository;
import com.edumanage.academic.repository.ClassSectionRepository;
import com.edumanage.academic.repository.SchoolClassRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AcademicStructureService {

    private final AcademicYearRepository academicYearRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final ClassSectionRepository classSectionRepository;

    @Transactional(readOnly = true)
    public List<AcademicYearResponse> listAcademicYears(UUID tenantId) {
        return academicYearRepository.findAllByTenantIdOrderByStartDateDesc(tenantId)
                .stream()
                .map(this::toYearResponse)
                .toList();
    }

    @Transactional
    public AcademicYearResponse createAcademicYear(UUID tenantId, CreateAcademicYearRequest req) {
        if (!req.endDate().isAfter(req.startDate())) {
            throw new IllegalArgumentException("End date must be after start date");
        }
        if (academicYearRepository.existsByTenantIdAndNameIgnoreCase(tenantId, req.name().trim())) {
            throw new IllegalArgumentException("Academic year already exists for this tenant");
        }

        if (req.setAsCurrent()) {
            academicYearRepository.clearCurrentForTenant(tenantId);
        }

        AcademicYear year = new AcademicYear();
        year.setTenantId(tenantId);
        year.setName(req.name().trim());
        year.setStartDate(req.startDate());
        year.setEndDate(req.endDate());
        year.setCurrent(req.setAsCurrent());

        return toYearResponse(academicYearRepository.save(year));
    }

    @Transactional
    public AcademicYearResponse markCurrentYear(UUID tenantId, UUID yearId) {
        AcademicYear year = academicYearRepository.findByIdAndTenantId(yearId, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Academic year not found"));

        academicYearRepository.clearCurrentForTenant(tenantId);
        year.setCurrent(true);
        return toYearResponse(academicYearRepository.save(year));
    }

    @Transactional(readOnly = true)
    public List<ClassResponse> listClasses(UUID tenantId, UUID academicYearId) {
        academicYearRepository.findByIdAndTenantId(academicYearId, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Academic year not found"));

        return schoolClassRepository
                .findAllByTenantIdAndAcademicYearIdOrderBySortOrderAscNameAsc(tenantId, academicYearId)
                .stream()
                .map(this::toClassResponse)
                .toList();
    }

    @Transactional
    public ClassResponse createClass(UUID tenantId, CreateClassRequest req) {
        // Verify referenced academic year belongs to the same tenant
        academicYearRepository.findByIdAndTenantId(req.academicYearId(), tenantId)
                .orElseThrow(() -> new NoSuchElementException("Academic year not found in this tenant"));

        String cleanName = req.name().trim();
        if (schoolClassRepository.existsByTenantIdAndAcademicYearIdAndNameIgnoreCase(
                tenantId, req.academicYearId(), cleanName)) {
            throw new IllegalArgumentException("Class already exists in this academic year");
        }

        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setTenantId(tenantId);
        schoolClass.setAcademicYearId(req.academicYearId());
        schoolClass.setName(cleanName);
        schoolClass.setCode(req.code() != null ? req.code().trim().toUpperCase() : null);
        schoolClass.setSortOrder(req.sortOrder());

        return toClassResponse(schoolClassRepository.save(schoolClass));
    }

    @Transactional(readOnly = true)
    public List<SectionResponse> listSections(UUID tenantId, UUID classId) {
        schoolClassRepository.findByIdAndTenantId(classId, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Class not found"));

        return classSectionRepository.findAllByTenantIdAndClassIdOrderByNameAsc(tenantId, classId)
                .stream()
                .map(this::toSectionResponse)
                .toList();
    }

    @Transactional
    public SectionResponse createSection(UUID tenantId, CreateSectionRequest req) {
        // Verify referenced class belongs to the same tenant
        schoolClassRepository.findByIdAndTenantId(req.classId(), tenantId)
                .orElseThrow(() -> new NoSuchElementException("Class not found in this tenant"));

        String cleanName = req.name().trim();
        if (classSectionRepository.existsByTenantIdAndClassIdAndNameIgnoreCase(
                tenantId, req.classId(), cleanName)) {
            throw new IllegalArgumentException("Section already exists in this class");
        }

        ClassSection section = new ClassSection();
        section.setTenantId(tenantId);
        section.setClassId(req.classId());
        section.setName(cleanName);
        section.setRoomNumber(req.roomNumber() != null ? req.roomNumber().trim() : null);
        section.setCapacity(req.capacity());

        return toSectionResponse(classSectionRepository.save(section));
    }

    private AcademicYearResponse toYearResponse(AcademicYear ay) {
        return new AcademicYearResponse(ay.getId(), ay.getName(), ay.getStartDate(), ay.getEndDate(), ay.isCurrent());
    }

    private ClassResponse toClassResponse(SchoolClass sc) {
        return new ClassResponse(sc.getId(), sc.getAcademicYearId(), sc.getName(), sc.getCode(), sc.getSortOrder());
    }

    private SectionResponse toSectionResponse(ClassSection cs) {
        return new SectionResponse(cs.getId(), cs.getClassId(), cs.getName(), cs.getRoomNumber(), cs.getCapacity());
    }
}