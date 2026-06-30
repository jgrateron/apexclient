-- Flyway V2: Rename app_setting columns to avoid H2 reserved words
ALTER TABLE app_setting RENAME COLUMN key TO setting_key;
ALTER TABLE app_setting RENAME COLUMN value TO setting_value;
