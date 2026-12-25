-- 1. Student lifecycle history (promotions, transfers, status changes)
CREATE TABLE IF NOT EXISTS student_lifecycle_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(id),
    student_id UUID NOT NULL REFERENCES students(id),
    event_type VARCHAR(40) NOT NULL, -- PROMOTED, SECTION_CHANGED, GRADUATED, TRANSFERRED
    from_class VARCHAR(80),
    from_section VARCHAR(40),
    to_class VARCHAR(80),
    to_section VARCHAR(40),
    academic_year_label VARCHAR(40),
    remarks VARCHAR(500),
    performed_by VARCHAR(150),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_lifecycle_tenant_student
    ON student_lifecycle_events (tenant_id, student_id, created_at DESC);

-- 2. Immutable audit log for compliance & troubleshooting
CREATE TABLE IF NOT EXISTS audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(id),
    actor_email VARCHAR(180) NOT NULL,
    actor_role VARCHAR(40) NOT NULL,
    action VARCHAR(60) NOT NULL, -- STUDENT_CREATED, STUDENT_PROMOTED, STUDENTS_IMPORTED, FEE_PAID
    entity_type VARCHAR(60) NOT NULL,
    entity_id VARCHAR(100),
    summary VARCHAR(500) NOT NULL,
    metadata_json TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_audit_tenant_created
    ON audit_logs (tenant_id, created_at DESC);