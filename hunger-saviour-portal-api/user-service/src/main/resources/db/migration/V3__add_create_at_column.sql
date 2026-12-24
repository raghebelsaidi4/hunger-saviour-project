-- Add column to users table
ALTER TABLE users.users
ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;