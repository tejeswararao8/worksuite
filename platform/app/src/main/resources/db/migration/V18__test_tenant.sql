-- V18: Second test tenant for multi-tenant isolation testing
-- Idempotent: INSERT ... ON CONFLICT DO NOTHING (PostgreSQL)

INSERT INTO tenants (id, name, slug, email, status, is_active, created_at)
VALUES ('00000000-0000-0000-0000-000000000002', 'Acme Corp', 'acme-corp', 'admin@acme-corp.test', 'ACTIVE', TRUE, NOW())
ON CONFLICT (id) DO NOTHING;
