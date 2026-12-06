ALTER TABLE business_settings
    ADD COLUMN IF NOT EXISTS receipt_counter bigint NOT NULL DEFAULT 0;
