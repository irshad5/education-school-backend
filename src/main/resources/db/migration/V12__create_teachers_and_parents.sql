CREATE TABLE IF NOT EXISTS public.teachers (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id       UUID NOT NULL,
    employee_code   VARCHAR(50) NOT NULL,
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100),
    email           VARCHAR(150),
    phone           VARCHAR(40),
    qualification   VARCHAR(120),
    subjects        VARCHAR(255),
    assigned_class  VARCHAR(80),
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_teachers_tenant_emp_code UNIQUE (tenant_id, employee_code)
);

CREATE INDEX IF NOT EXISTS idx_teachers_tenant_status
    ON public.teachers (tenant_id, status);

CREATE TABLE IF NOT EXISTS public.parents (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id       UUID NOT NULL,
    full_name       VARCHAR(150) NOT NULL,
    relationship    VARCHAR(40) NOT NULL DEFAULT 'GUARDIAN', -- FATHER, MOTHER, GUARDIAN
    email           VARCHAR(150),
    phone           VARCHAR(40) NOT NULL,
    occupation      VARCHAR(120),
    address         TEXT,
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_parents_tenant_phone
    ON public.parents (tenant_id, phone);

CREATE TABLE IF NOT EXISTS public.parent_students (
    parent_id   UUID NOT NULL REFERENCES public.parents(id) ON DELETE CASCADE,
    student_id  UUID NOT NULL,
    tenant_id   UUID NOT NULL,
    PRIMARY KEY (parent_id, student_id)
);