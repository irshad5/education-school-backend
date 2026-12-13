
-- backend/src/main/resources/db/migration/V2__tenant_onboarding.sql

ALTER TABLE tenants
    ADD COLUMN IF NOT EXISTS slug VARCHAR(100) UNIQUE,
    ADD COLUMN IF NOT EXISTS contact_email VARCHAR(254),
    ADD COLUMN IF NOT EXISTS contact_phone VARCHAR(50),
    ADD COLUMN IF NOT EXISTS subscription_plan VARCHAR(50) NOT NULL DEFAULT 'TRIAL',
    ADD COLUMN IF NOT EXISTS subscription_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN IF NOT EXISTS onboarding_completed BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT now();

-- Backfill existing demo tenant (matches code or default first tenant if present)
UPDATE tenants
SET slug = COALESCE(slug, lower(code)),
    contact_email = COALESCE(contact_email, 'admin@demo-school.test'),
    onboarding_completed = TRUE
WHERE slug IS NULL;

-- Ensure any remaining rows get a unique slug
UPDATE tenants
SET slug = 'school-' || substring(id::text, 1, 8)
WHERE slug IS NULL;

ALTER TABLE tenants
    ALTER COLUMN slug SET NOT NULL;

CREATE INDEX IF NOT EXISTS idx_tenants_slug ON tenants(slug);

ALTER TABLE app_users
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT now();

CREATE INDEX IF NOT EXISTS idx_app_users_tenant_id ON app_users(tenant_id);
-- backend/src/main/resources/db/migration/V3__academic_structure.sql

CREATE TABLE IF NOT EXISTS academic_years (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    name VARCHAR(50) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_academic_year_dates CHECK (end_date > start_date),
    CONSTRAINT uq_academic_year_tenant_name UNIQUE (tenant_id, name),
    CONSTRAINT uq_academic_years_id_tenant UNIQUE (id, tenant_id)
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_academic_years_one_current_per_tenant
    ON academic_years (tenant_id)
    WHERE is_current = TRUE;

CREATE INDEX IF NOT EXISTS idx_academic_years_tenant_id ON academic_years(tenant_id);

CREATE TABLE IF NOT EXISTS school_classes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    academic_year_id UUID NOT NULL,
    name VARCHAR(80) NOT NULL,
    code VARCHAR(30),
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_class_academic_year_same_tenant
        FOREIGN KEY (academic_year_id, tenant_id)
        REFERENCES academic_years(id, tenant_id) ON DELETE CASCADE,
    CONSTRAINT uq_class_tenant_year_name UNIQUE (tenant_id, academic_year_id, name),
    CONSTRAINT uq_school_classes_id_tenant UNIQUE (id, tenant_id)
);

CREATE INDEX IF NOT EXISTS idx_school_classes_tenant_id ON school_classes(tenant_id);
CREATE INDEX IF NOT EXISTS idx_school_classes_tenant_year ON school_classes(tenant_id, academic_year_id);

CREATE TABLE IF NOT EXISTS class_sections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    class_id UUID NOT NULL,
    name VARCHAR(40) NOT NULL,
    room_number VARCHAR(30),
    capacity INT NOT NULL DEFAULT 40,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_section_class_same_tenant
        FOREIGN KEY (class_id, tenant_id)
        REFERENCES school_classes(id, tenant_id) ON DELETE CASCADE,
    CONSTRAINT uq_section_tenant_class_name UNIQUE (tenant_id, class_id, name),
    CONSTRAINT uq_class_sections_id_tenant UNIQUE (id, tenant_id)
);

CREATE INDEX IF NOT EXISTS idx_class_sections_tenant_id ON class_sections(tenant_id);
CREATE INDEX IF NOT EXISTS idx_class_sections_tenant_class ON class_sections(tenant_id, class_id);