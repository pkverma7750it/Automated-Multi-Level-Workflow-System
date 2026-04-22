-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    full_name VARCHAR(255),
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

-- Insert default users
INSERT INTO users (username, email, password, role, full_name, created_at, updated_at)
SELECT 'admin', 'admin@company.com', '$2a$10$N.Zu9xGjVXhqVqXqVqXqVqXqVqXqVqXqVqXqVqXqVqXqVqXqVq', 'ADMIN', 'Administrator', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO users (username, email, password, role, full_name, created_at, updated_at)
SELECT 'manager', 'manager@company.com', '$2a$10$N.Zu9xGjVXhqVqXqVqXqVqXqVqXqVqXqVqXqVqXqVqXqVqXqVq', 'APPROVER', 'Manager', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'manager');

INSERT INTO users (username, email, password, role, full_name, created_at, updated_at)
SELECT 'user', 'user@company.com', '$2a$10$N.Zu9xGjVXhqVqXqVqXqVqXqVqXqVqXqVqXqVqXqVqXqVqXqVq', 'USER', 'Regular User', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'user');
