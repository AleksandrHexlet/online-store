-- V2__insert_initial_data.sql
-- Insert sample data for testing
-- This migration populates the items table with sample products

INSERT INTO items (title, price, description, created_at, updated_at) VALUES
('Laptop', 99999, 'High-performance laptop for professionals', NOW(), NOW()),
('Mouse', 2999, 'Wireless ergonomic mouse', NOW(), NOW()),
('Keyboard', 7999, 'Mechanical RGB keyboard', NOW(), NOW()),
('Monitor', 29999, '27-inch 4K display monitor', NOW(), NOW()),
('USB-C Cable', 1499, '2-meter USB-C charging cable', NOW(), NOW()),
('Headphones', 14999, 'Noise-cancelling wireless headphones', NOW(), NOW()),
('Webcam', 8999, '1080p HD webcam with microphone', NOW(), NOW()),
('Phone Stand', 1999, 'Adjustable desktop phone stand', NOW(), NOW());