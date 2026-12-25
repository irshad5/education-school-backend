package com.edumanage.fee;

import com.edumanage.fee.FeeDtos.CreateFeeInvoiceRequest;
import com.edumanage.fee.FeeDtos.FeeInvoiceResponse;
import com.edumanage.fee.FeeDtos.FeeReceiptResponse;
import com.edumanage.fee.FeeDtos.RecordPaymentRequest;
import com.edumanage.student.Student;
import com.edumanage.student.StudentRepository;
import com.edumanage.tenant.entity.School;
import com.edumanage.tenant.repository.SchoolRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeeService {

    private final FeeInvoiceRepository invoices;
    private final StudentRepository students;
    private final FeePaymentRepository pay_ments;
    private final SchoolRepository schoolRepository;

    public FeeService(
            FeeInvoiceRepository invoices,
            StudentRepository students,
            FeePaymentRepository pay_ments,
            SchoolRepository schoolRepository
    ) {
        this.invoices = invoices;
        this.students = students;
        this.pay_ments = pay_ments;
        this.schoolRepository = schoolRepository;
    }

    @Transactional(readOnly = true)
    public List<FeeInvoiceResponse> list(UUID tenantId) {
        List<FeeInvoice> allInvoices = invoices.findAllByTenantIdOrderByDueDateDescCreatedAtDesc(tenantId);
        Map<UUID, Student> studentMap = students.findAllById(
                        allInvoices.stream().map(FeeInvoice::getStudentId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(Student::getId, Function.identity()));

        return allInvoices.stream()
                .map(inv -> toResponse(inv, studentMap.get(inv.getStudentId())))
                .toList();
    }

    @Transactional
    public FeeInvoiceResponse create(UUID tenantId, CreateFeeInvoiceRequest req) {
        Student student = students.findByIdAndTenantId(req.studentId(), tenantId)
                .orElseThrow(() -> new NoSuchElementException("Student not found"));

        FeeInvoice inv = new FeeInvoice();
        inv.setTenantId(tenantId);
        inv.setStudentId(student.getId());
        inv.setInvoiceNumber(req.invoiceNumber().trim());
        inv.setFeeTitle(req.feeTitle().trim());
        inv.setAmount(req.amount());
        inv.setPaidAmount(BigDecimal.ZERO);
        inv.setDueDate(req.dueDate());
        inv.setStatus("PENDING");
        inv.setNotes(req.notes() != null && !req.notes().isBlank() ? req.notes().trim() : null);

        return toResponse(invoices.save(inv), student);
    }

    @Transactional
    public FeeInvoiceResponse recordPayment(UUID tenantId, UUID id, RecordPaymentRequest req) {
        FeeInvoice inv = invoices.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Fee invoice not found"));

        BigDecimal currentPaid = inv.getPaidAmount() != null ? inv.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal invoiceAmount = inv.getAmount() != null ? inv.getAmount() : BigDecimal.ZERO;
        BigDecimal paymentAmount = req.amount() != null ? req.amount() : BigDecimal.ZERO;

        BigDecimal newPaid = currentPaid.add(paymentAmount);
        if (newPaid.compareTo(invoiceAmount) > 0) {
            throw new IllegalArgumentException("Payment exceeds remaining invoice balance");
        }

        Instant now = Instant.now();
        String method = req.paymentMethod() != null && !req.paymentMethod().isBlank()
                ? req.paymentMethod().trim()
                : "CASH";
        String cleanedNotes = (req.notes() != null && !req.notes().isBlank()) ? req.notes().trim() : null;

        inv.setPaidAmount(newPaid);
        inv.setPaymentMethod(method);
        inv.setPaidAt(now);
        inv.setStatus(newPaid.compareTo(invoiceAmount) >= 0 ? "PAID" : "PARTIAL");
        if (cleanedNotes != null) {
            inv.setNotes(cleanedNotes);
        }

        FeePayment payment = new FeePayment();
        payment.setTenantId(tenantId);
        payment.setInvoiceId(inv.getId());
        payment.setStudentId(inv.getStudentId());
        payment.setReceiptNumber("RCPT-" + inv.getInvoiceNumber() + "-" + now.toEpochMilli());
        payment.setAmount(paymentAmount);
        payment.setPaymentMethod(method);
        payment.setNotes(cleanedNotes);
        payment.setPaidAt(now);
        pay_ments.save(payment);

        Student student = students.findByIdAndTenantId(inv.getStudentId(), tenantId).orElse(null);
        return toResponse(invoices.save(inv), student);
    }

    private FeeInvoiceResponse toResponse(FeeInvoice inv, Student student) {
        String fullName = student != null
                ? (student.getFirstName() + (student.getLastName() != null ? " " + student.getLastName() : "")).trim()
                : "Unknown Student";
        String admNo = student != null ? student.getAdmissionNumber() : "—";
        String className = student != null
                ? (student.getClassName() + (student.getSectionName() != null ? " " + student.getSectionName() : "")).trim()
                : "—";

        return new FeeInvoiceResponse(
                inv.getId(),
                inv.getStudentId(),
                fullName,
                admNo,
                className,
                inv.getInvoiceNumber(),
                inv.getFeeTitle(),
                inv.getAmount(),
                inv.getPaidAmount(),
                inv.getDueDate(),
                inv.getStatus(),
                inv.getPaymentMethod(),
                inv.getPaidAt(),
                inv.getNotes()
        );
    }

    @Transactional(readOnly = true)
    public List<FeeDtos.FeeReceiptResponse> listReceiptsForInvoice(UUID tenantId, UUID id) {
        FeeInvoice inv = invoices.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Fee invoice not found"));
        Student student = students.findByIdAndTenantId(inv.getStudentId(), tenantId).orElse(null);
        String schoolName = resolveSchoolName(tenantId);

        List<FeePayment> list = pay_ments.findAllByTenantIdAndInvoiceIdOrderByPaidAtDesc(tenantId, id);
        if (!list.isEmpty()) {
            return list.stream()
                    .map(p -> toReceiptResponse(p, inv, student, schoolName))
                    .toList();
        }

        // Fallback for older PAID/PARTIAL invoices recorded before fee_payments existed
        if (inv.getPaidAmount() != null && inv.getPaidAmount().compareTo(BigDecimal.ZERO) > 0) {
            FeePayment legacy = new FeePayment();
            legacy.setTenantId(tenantId);
            legacy.setInvoiceId(inv.getId());
            legacy.setStudentId(inv.getStudentId());
            legacy.setReceiptNumber("RCPT-LEGACY-" + inv.getInvoiceNumber());
            legacy.setAmount(inv.getPaidAmount());
            legacy.setPaymentMethod(inv.getPaymentMethod() != null ? inv.getPaymentMethod() : "CASH");
            legacy.setNotes(inv.getNotes());
            legacy.setPaidAt(inv.getPaidAt() != null ? inv.getPaidAt() : Instant.now());
            return List.of(toReceiptResponse(legacy, inv, student, schoolName));
        }

        return List.of();
    }

    private String resolveSchoolName(UUID tenantId) {
        if (tenantId == null) {
            return "School";
        }
        return schoolRepository.findById(tenantId)
                .map(School::getName)
                .filter(name -> name != null && !name.isBlank())
                .orElse("School");
    }

    private FeeDtos.FeeReceiptResponse toReceiptResponse(
            FeePayment p,
            FeeInvoice inv,
            Student student,
            String schoolName
    ) {
        String fullName = student != null
                ? (student.getFirstName() + (student.getLastName() != null ? " " + student.getLastName() : "")).trim()
                : "Unknown Student";
        String admNo = student != null ? student.getAdmissionNumber() : "—";
        String className = student != null
                ? (student.getClassName() + (student.getSectionName() != null ? " " + student.getSectionName() : "")).trim()
                : "—";

        BigDecimal totalInvoice = inv.getAmount() != null ? inv.getAmount() : BigDecimal.ZERO;
        BigDecimal totalPaid = inv.getPaidAmount() != null ? inv.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal paidNow = p.getAmount() != null ? p.getAmount() : BigDecimal.ZERO;
        BigDecimal balanceRemaining = totalInvoice.subtract(totalPaid);

        return new FeeDtos.FeeReceiptResponse(
                p.getId(),
                p.getReceiptNumber(),
                p.getPaidAt(),
                p.getPaymentMethod(),
                paidNow,
                p.getNotes(),
                inv.getId(),
                inv.getInvoiceNumber(),
                inv.getFeeTitle(),
                totalInvoice,
                totalPaid,
                balanceRemaining,
                inv.getStatus(),
                fullName,
                admNo,
                className,
                student != null && student.getGuardianName() != null ? student.getGuardianName() : "—",
                student != null && student.getGuardianPhone() != null ? student.getGuardianPhone() : "—",
                schoolName
        );
    }
}