-- PostgreSQL migration for Flow 5 attachments.
-- New uploads store only object keys in PostgreSQL; old bytea data is moved
-- to the configured Google Drive for desktop sync folder on first authorized
-- download, then nulled.
ALTER TABLE flow5_media
    ADD COLUMN IF NOT EXISTS storage_key TEXT;

ALTER TABLE flow5_invoice
    ADD COLUMN IF NOT EXISTS storage_key TEXT;

CREATE INDEX IF NOT EXISTS idx_flow5_media_storage_key
    ON flow5_media (storage_key)
    WHERE storage_key IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_flow5_invoice_storage_key
    ON flow5_invoice (storage_key)
    WHERE storage_key IS NOT NULL;
