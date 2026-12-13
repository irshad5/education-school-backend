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