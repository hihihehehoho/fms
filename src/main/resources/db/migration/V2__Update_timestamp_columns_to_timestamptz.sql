-- Update timestamp columns to timestamptz for better timezone handling
ALTER TABLE users 
    ALTER COLUMN created_date TYPE TIMESTAMPTZ,
    ALTER COLUMN last_modified_date TYPE TIMESTAMPTZ;
