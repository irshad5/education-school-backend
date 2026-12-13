package com.edumanage.fee;

import com.edumanage.fee.FeeDtos.CreateFeeInvoiceRequest;
import com.edumanage.fee.FeeDtos.FeeInvoiceResponse;
import com.edumanage.fee.FeeDtos.RecordPaymentRequest;
import com.edumanage.student.Student;
import com.edumanage.student.StudentRepository;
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

    public FeeService(FeeInvoiceRepository invoices, StudentRepository students, FeePaymentRepository pay_ments) {
        this.invoices = invoices;
        this.students = students;
        this.pay_ments = pay_ments;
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

        BigDecimal newPaid = inv.getPaidAmount().add(req.amount());
        if (newPaid.compareTo(inv.getAmount()) > 0) {
            throw new IllegalArgumentException("Payment exceeds remaining invoice balance");
        }

        inv.setPaidAmount(newPaid);
        inv.setPaymentMethod(req.paymentMethod().trim());
        inv.setPaidAt(Instant.now());
        inv.setStatus(newPaid.compareTo(inv.getAmount()) >= 0 ? "PAID" : "PARTIAL");
        if (req.notes() != null && !req.notes().isBlank()) {
            inv.setNotes(req.notes().trim());
        }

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

        List<FeePayment> list = pay_ments.findAllByTenantIdAndInvoiceIdOrderByPaidAtDesc(tenantId, id);
        if (!list.isEmpty()) {
            return list.stream()
                    .map(p -> toReceiptResponse(p, inv, student))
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
            return List.of(toReceiptResponse(legacy, inv, student));
        }

        return List.of();
    }

    private FeeDtos.FeeReceiptResponse toReceiptResponse(FeePayment p, FeeInvoice inv, Student student) {
        String fullName = student != null
                ? (student.getFirstName() + (student.getLastName() != null ? " " + student.getLastName() : "")).trim()
                : "Unknown Student";
        String admNo = student != null ? student.getAdmissionNumber() : "—";
        String className = student != null
                ? (student.getClassName() + (student.getSectionName() != null ? " " + student.getSectionName() : "")).trim()
                : "—";

        return new FeeDtos.FeeReceiptResponse(
                p.getId(),
                p.getReceiptNumber(),
                p.getPaidAt(),
                p.getPaymentMethod(),
                p.getAmount(),
                p.getNotes(),
                inv.getId(),
                inv.getInvoiceNumber(),
                inv.getFeeTitle(),
                inv.getAmount(),
                inv.getPaidAmount(),
                inv.getAmount().subtract(inv.getPaidAmount()),
                inv.getStatus(),
                fullName,
                admNo,
                className,
                student != null && student.getGuardianName() != null ? student.getGuardianName() : "—",
                student != null && student.getGuardianPhone() != null ? student.getGuardianPhone() : "—"
        );
    }
}