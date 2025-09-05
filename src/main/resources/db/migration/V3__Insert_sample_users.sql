-- Insert sample users for testing authentication
INSERT INTO users (username, password, email, first_name, last_name, status, created_by)
VALUES
  ('admin', '$2a$10$Dow1QwQwQwQwQwQwQwQwOeQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQw', 'admin@example.com', 'Admin', 'User', 'ACTIVE', 'SYSTEM'),
  ('user', '$2a$10$Dow1QwQwQwQwQwQwQwQwOeQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQwQw', 'user@example.com', 'Normal', 'User', 'ACTIVE', 'SYSTEM');
-- Password cho cả hai user là: 12345678
