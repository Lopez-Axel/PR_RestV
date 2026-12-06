CREATE TABLE IF NOT EXISTS order_status (
    id          uuid PRIMARY KEY,
    name        varchar(255) NOT NULL UNIQUE,
    color_hex   varchar(7)   NOT NULL,
    created_at  timestamptz,
    updated_at  timestamptz,
    created_by  uuid,
    updated_by  uuid,
    deleted     boolean NOT NULL DEFAULT false,
    CONSTRAINT order_status_name_check CHECK (name IN ('PENDING', 'IN_PROGRESS', 'SERVED', 'CLOSED', 'CANCELLED'))
);

INSERT INTO order_status (id, name, color_hex)
VALUES
    ('00000000-0000-0000-0000-000000000001', 'PENDING',     '#F59E0B'),
    ('00000000-0000-0000-0000-000000000002', 'IN_PROGRESS', '#3B82F6'),
    ('00000000-0000-0000-0000-000000000003', 'SERVED',      '#10B981'),
    ('00000000-0000-0000-0000-000000000004', 'CLOSED',      '#6B7280'),
    ('00000000-0000-0000-0000-000000000005', 'CANCELLED',   '#EF4444')
ON CONFLICT (name) DO NOTHING;

CREATE TABLE IF NOT EXISTS payment_status (
    id          uuid PRIMARY KEY,
    name        varchar(255) NOT NULL UNIQUE,
    created_at  timestamptz,
    updated_at  timestamptz,
    created_by  uuid,
    updated_by  uuid,
    deleted     boolean NOT NULL DEFAULT false,
    CONSTRAINT payment_status_name_check CHECK (name IN ('PENDING', 'CLOSED', 'CONFIRMED', 'FAILED', 'EXPIRED'))
);

INSERT INTO payment_status (id, name)
VALUES
    ('00000000-0000-0000-0000-000000000011', 'PENDING'),
    ('00000000-0000-0000-0000-000000000012', 'CLOSED'),
    ('00000000-0000-0000-0000-000000000013', 'CONFIRMED'),
    ('00000000-0000-0000-0000-000000000014', 'FAILED'),
    ('00000000-0000-0000-0000-000000000015', 'EXPIRED')
ON CONFLICT (name) DO NOTHING;

CREATE TABLE IF NOT EXISTS table_status (
    id          uuid PRIMARY KEY,
    name        varchar(255) NOT NULL UNIQUE,
    created_at  timestamptz,
    updated_at  timestamptz,
    created_by  uuid,
    updated_by  uuid,
    CONSTRAINT table_status_name_check CHECK (name IN ('AVAILABLE', 'OCCUPIED', 'RESERVED', 'CLEANING'))
);

INSERT INTO table_status (id, name)
VALUES
    ('00000000-0000-0000-0000-000000000021', 'AVAILABLE'),
    ('00000000-0000-0000-0000-000000000022', 'OCCUPIED'),
    ('00000000-0000-0000-0000-000000000023', 'RESERVED'),
    ('00000000-0000-0000-0000-000000000024', 'CLEANING')
ON CONFLICT (name) DO NOTHING;
