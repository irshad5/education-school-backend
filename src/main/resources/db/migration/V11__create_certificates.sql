CREATE TABLE IF NOT EXISTS public.certificates (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id           UUID NOT NULL,
    student_id          UUID NOT NULL,
    certificate_type    VARCHAR(40) NOT NULL, -- EXAM_COMPLETION, FEE_CLEARANCE, TRANSFER_TC, BONAFIDE
    certificate_number  VARCHAR(80) NOT NULL,
    academic_year       VARCHAR(30),
    title               VARCHAR(160) NOT NULL,
    purpose             VARCHAR(255),
    remarks             TEXT,
    verification_code   VARCHAR(64) NOT NULL UNIQUE,
    metadata_json       TEXT,
    issued_at           TIMESTAMPTZ NOT NULL DEFAULT now(),
    issued_by           VARCHAR(150),
    revoked_at          TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_certificates_tenant_number UNIQUE (tenant_id, certificate_number)
);

CREATE INDEX IF NOT EXISTS idx_certificates_tenant_student
    ON public.certificates (tenant_id, student_id, issued_at DESC);