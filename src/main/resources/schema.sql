CREATE TABLE IF NOT EXISTS payroll (
                                       id            UUID           PRIMARY KEY,
                                       employee_id   UUID           NOT NULL,
                                       employee_name VARCHAR(150)   NOT NULL,   -- copia histórica del nombre
    period        VARCHAR(7)     NOT NULL,   -- año-mes: 2026-11
    gross         NUMERIC(14, 2) NOT NULL,
    bonuses       NUMERIC(14, 2) NOT NULL,
    benefits      NUMERIC(14, 2) NOT NULL,
    deductions    NUMERIC(14, 2) NOT NULL,
    net           NUMERIC(14, 2) NOT NULL,
    created_at    TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT uq_payroll_employee_period UNIQUE (employee_id, period),
    CONSTRAINT ck_payroll_net_non_negative CHECK (net >= 0)
    );