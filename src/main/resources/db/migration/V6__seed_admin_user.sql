CREATE TABLE IF NOT EXISTS users (
    id                 uuid PRIMARY KEY,
    email              varchar(255) NOT NULL UNIQUE,
    password_hash      varchar(255),
    google_id          varchar(255) UNIQUE,
    first_name         varchar(255),
    last_name          varchar(255),
    status             varchar(255) NOT NULL,
    email_verified_at  timestamptz,
    role               varchar(255) NOT NULL,
    created_at         timestamptz NOT NULL,
    updated_at         timestamptz NOT NULL,
    CONSTRAINT users_status_check CHECK (status IN ('PENDING_VERIFICATION', 'ACTIVE', 'LOCKED', 'DISABLED')),
    CONSTRAINT users_role_check CHECK (role IN ('WAITER', 'ADMIN', 'CHEF'))
);

INSERT INTO users (id, email, password_hash, first_name, status, email_verified_at, role, created_at, updated_at)
VALUES (
    gen_random_uuid(),
    'admin@tetra.com',
    '$2a$10$CFG/8M7.hFXn4P3Epd7DDO1iW65.JFiaRn5VYRbojy0OtZ.5E3Ckm',
    'admin',
    'ACTIVE',
    now(),
    'ADMIN',
    now(),
    now()
)
ON CONFLICT (email) DO UPDATE
SET password_hash     = EXCLUDED.password_hash,
    first_name        = EXCLUDED.first_name,
    status            = 'ACTIVE',
    email_verified_at = COALESCE(users.email_verified_at, now()),
    role              = 'ADMIN',
    updated_at        = now();
