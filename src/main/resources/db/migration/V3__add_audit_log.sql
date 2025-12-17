-- V3__add_audit_log.sql
-- Add updated_at column to order_items table (if not exists)
-- This ensures audit trail consistency

ALTER TABLE order_items ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;