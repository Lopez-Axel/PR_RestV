INSERT INTO users (id, email, password_hash, first_name, last_name, status, email_verified_at, role, created_at, updated_at)
VALUES
    (gen_random_uuid(), 'juan.perez@tetra.com', '$2a$10$OG/96vGzJ2OfMl9W3zJQT.KlLZ4G.mAOh99XRSn.2NktG6nJ3rpGm',
     'Juan', 'Perez', 'ACTIVE', now(), 'WAITER', now(), now()),
    (gen_random_uuid(), 'maria.gomez@tetra.com', '$2a$10$ipEnAMp7GUWcJr8CqKB25uudQKqUPPK3CU6WejzEB0A70hm3zlZ3i',
     'Maria', 'Gomez', 'ACTIVE', now(), 'WAITER', now(), now()),
    (gen_random_uuid(), 'carlos.ruiz@tetra.com', '$2a$10$xFa3/ZQ2CJPAFdGq33WE.OH78RIQWoekA4zgbnEb52C/SWTqXJRMq',
     'Carlos', 'Ruiz', 'ACTIVE', now(), 'WAITER', now(), now()),
    (gen_random_uuid(), 'ana.torres@tetra.com', '$2a$10$RmoYXcsnDVkFn4ac6brJMu8YVYHVQFb5SFJJ1/JUiGLsLSIOb/lVq',
     'Ana', 'Torres', 'ACTIVE', now(), 'CHEF', now(), now()),
    (gen_random_uuid(), 'luis.fernandez@tetra.com', '$2a$10$pWlkQ9P.nfQH65Aj1pQFOeHts5289syEENiM20lSuVsmJVB9rTYuS',
     'Luis', 'Fernandez', 'ACTIVE', now(), 'CHEF', now(), now()),
    (gen_random_uuid(), 'sofia.ramirez@tetra.com', '$2a$10$WXJfFlRNeHkz3GEDaK/AQOPHQBPiGLiV5JkwJLNxrAp0axE/0v5RO',
     'Sofia', 'Ramirez', 'ACTIVE', now(), 'CAJA', now(), now()),
    (gen_random_uuid(), 'diego.herrera@tetra.com', '$2a$10$g2s83m/u823S/jgXz2zBMeRx9F/tbD3pV1AQUbu24.EdQbyKBm2ny',
     'Diego', 'Herrera', 'ACTIVE', now(), 'CAJA', now(), now())
ON CONFLICT (email) DO NOTHING;
