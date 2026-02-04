-- Run this on your existing PostgreSQL database to fix:
--   Schema validation: missing column [city] in table [branch]
--
-- Usage: psql -U <user> -d <database> -f scripts/migration_branch_city_state.sql
-- Or run the two ALTER lines in your DB client.

ALTER TABLE branch ADD COLUMN IF NOT EXISTS city VARCHAR(100);
ALTER TABLE branch ADD COLUMN IF NOT EXISTS state VARCHAR(100);
