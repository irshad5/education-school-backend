package com.edumanage.certificate;

import com.edumanage.certificate.CertificateDtos.CertificateVerificationResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/certificates/verify")
public class CertificateVerificationController {

    private final CertificateService certificateService;

    public CertificateVerificationController(CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @GetMapping("/{verificationCode}")
    public CertificateVerificationResponse verify(@PathVariable String verificationCode) {
        return certificateService.verifyByCode(verificationCode);
    }
}