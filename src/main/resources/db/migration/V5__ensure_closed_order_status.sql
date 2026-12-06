INSERT INTO order_status (id, name, color_hex)
VALUES (gen_random_uuid(), 'CLOSED', '#6B7280')
ON CONFLICT (name) DO UPDATE
SET deleted = false;
