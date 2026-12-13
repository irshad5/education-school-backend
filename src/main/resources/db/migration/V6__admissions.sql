CREATE TABLE IF NOT EXISTS admissions (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    application_number VARCHAR(50) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    date_of_birth DATE,
    gender VARCHAR(20),
    target_class VARCHAR(100) NOT NULL,
    target_section VARCHAR(100),
    guardian_name VARCHAR(150) NOT NULL,
    guardian_phone VARCHAR(40) NOT NULL,
    address TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED, ENROLLED
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_admissions_tenant_status
    ON admissions (tenant_id, status);
CREATE TABLE IF NOT EXISTS fee_invoices (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    student_id UUID NOT NULL,
    invoice_number VARCHAR(50) NOT NULL,
    fee_title VARCHAR(150) NOT NULL,
    amount NUMERIC(12, 2) NOT NULL,
    paid_amount NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    due_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING, PARTIAL, PAID, OVERDUE
    payment_method VARCHAR(40),
    paid_at TIMESTAMP,
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_fee_invoices_tenant_status
    ON fee_invoices (tenant_id, status);

CREATE INDEX IF NOT EXISTS idx_fee_invoices_tenant_student
    ON fee_invoices (tenant_id, student_id);
CREATE TABLE IF NOT EXISTS attendance_records (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    student_id UUID NOT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PRESENT', -- PRESENT, ABSENT, LATE, EXCUSED
    remarks VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_attendance_tenant_student_date UNIQUE (tenant_id, student_id, attendance_date)
);

CREATE INDEX IF NOT EXISTS idx_attendance_tenant_date
    ON attendance_records (tenant_id, attendance_date);
CREATE TABLE IF NOT EXISTS exams (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    name VARCHAR(150) NOT NULL,
    term VARCHAR(80),
    class_name VARCHAR(100) NOT NULL,
    exam_date DATE NOT NULL,
    max_marks NUMERIC(6, 2) NOT NULL DEFAULT 100.00,
    passing_marks NUMERIC(6, 2) NOT NULL DEFAULT 33.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_exams_tenant_date
    ON exams (tenant_id, exam_date DESC);

CREATE TABLE IF NOT EXISTS exam_results (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    exam_id UUID NOT NULL REFERENCES exams(id) ON DELETE CASCADE,
    student_id UUID NOT NULL,
    subject VARCHAR(100) NOT NULL,
    marks_obtained NUMERIC(6, 2) NOT NULL,
    remarks VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_exam_result_student_subject UNIQUE (tenant_id, exam_id, student_id, subject)
);

CREATE INDEX IF NOT EXISTS idx_exam_results_tenant_exam
    ON exam_results (tenant_id, exam_id);
CREATE TABLE IF NOT EXISTS transport_routes (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    route_name VARCHAR(150) NOT NULL,
    vehicle_number VARCHAR(50) NOT NULL,
    driver_name VARCHAR(120) NOT NULL,
    driver_phone VARCHAR(40) NOT NULL,
    monthly_fee NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    capacity INT NOT NULL DEFAULT 40,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_transport_routes_tenant
    ON transport_routes (tenant_id);

CREATE TABLE IF NOT EXISTS transport_assignments (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL,
    route_id UUID NOT NULL REFERENCES transport_routes(id) ON DELETE CASCADE,
    student_id UUID NOT NULL,
    pickup_stop VARCHAR(150) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_transport_assignment_tenant_student UNIQUE (tenant_id, student_id)
);

CREATE INDEX IF NOT EXISTS idx_transport_assignments_tenant_route
    ON transport_assignments (tenant_id, route_id);