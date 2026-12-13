package com.edumanage.fee;

import com.edumanage.fee.FeeDtos.CreateFeeInvoiceRequest;
import com.edumanage.fee.FeeDtos.FeeInvoiceResponse;
import com.edumanage.fee.FeeDtos.FeeReceiptResponse;
import com.edumanage.fee.FeeDtos.RecordPaymentRequest;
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
@RequestMapping("/api/v1/fees")
public class FeeController {

    private final FeeService feeService;
    private final TenantPrincipal tenantPrincipal;

    public FeeController(FeeService feeService, TenantPrincipal tenantPrincipal) {
        this.feeService = feeService;
        this.tenantPrincipal = tenantPrincipal;
    }

    @GetMapping
    public List<FeeInvoiceResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return feeService.list(tenantPrincipal.tenantId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public FeeInvoiceResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateFeeInvoiceRequest request) {
        return feeService.create(tenantPrincipal.tenantId(jwt), request);
    }

    @PostMapping("/{id}/pay")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SUPER_ADMIN')")
    public FeeInvoiceResponse recordPayment(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody RecordPaymentRequest request) {
        return feeService.recordPayment(tenantPrincipal.tenantId(jwt), id, request);
    }

    @GetMapping("/{id}/receipts")
    public List<FeeReceiptResponse> listReceipts(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id) {
        return feeService.listReceiptsForInvoice(tenantPrincipal.tenantId(jwt), id);
    }
}