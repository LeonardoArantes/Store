-- Adds product activation state to databases created before the v4 model.
-- Existing products remain active when this column is introduced.
ALTER TABLE products
    ADD COLUMN IF NOT EXISTS is_active BOOLEAN NOT NULL DEFAULT TRUE;
