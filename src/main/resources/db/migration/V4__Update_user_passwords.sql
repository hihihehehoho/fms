-- Update password for sample users
UPDATE users 
SET password = '$2a$10$1bV8eJX4Pgllrz70PmRGk.oplej/p75voWvSYz0RqveOjs0dBI1sK'
WHERE username IN ('admin', 'user');
-- Password cho cả hai user là: 12345678
