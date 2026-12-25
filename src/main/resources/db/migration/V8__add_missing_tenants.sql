-- Backfill any school that exists in schools but is missing from tenants
INSERT INTO tenants (id, name, code, status, slug, contact_email, contact_phone)
SELECT
    s.id,
    s.name,
    UPPER(REPLACE(s.slug, '-', '_')),
    COALESCE(NULLIF(TRIM(s.subscription_status), ''), 'ACTIVE'),
    s.slug,
    s.contact_email,
    s.contact_phone
FROM schools s
LEFT JOIN tenants t ON t.id = s.id
WHERE t.id IS NULL;