ALTER TABLE products ADD COLUMN active BOOLEAN DEFAULT TRUE;
-- Если нужно обновить старые записи, где может быть NULL:
UPDATE products SET active = TRUE WHERE active IS NULL;
