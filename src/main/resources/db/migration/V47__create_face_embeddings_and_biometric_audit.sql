-- =============================================================================
-- V47: On-Device Facial Recognition (MobileFaceNet + Face Anti-Spoofing)
-- Replaces QR code scanning for both Plant GMP Attendance and Premises Gate.
-- Single shared face enrollment per employee syncs to both Android apps.
-- =============================================================================

CREATE TABLE IF NOT EXISTS employee_face_embeddings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    pose_label VARCHAR(30) NOT NULL DEFAULT 'FRONT',
    embedding_model VARCHAR(60) NOT NULL DEFAULT 'MOBILEFACENET_192',
    embedding_dim INTEGER NOT NULL DEFAULT 192,
    embedding_vector TEXT NOT NULL,
    quality_score NUMERIC(5, 4),
    enrolled_by UUID REFERENCES users(id) ON DELETE SET NULL,
    enrolled_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_face_emb_employee_active
    ON employee_face_embeddings (employee_id, is_active);
CREATE INDEX IF NOT EXISTS idx_face_emb_updated_at
    ON employee_face_embeddings (updated_at DESC);

-- Add biometric verification & anti-spoofing audit columns to Plant GMP attendance logs
ALTER TABLE attendance_scan_logs
    ADD COLUMN IF NOT EXISTS verification_method VARCHAR(20) NOT NULL DEFAULT 'FACE',
    ADD COLUMN IF NOT EXISTS match_confidence NUMERIC(5, 4),
    ADD COLUMN IF NOT EXISTS liveness_score NUMERIC(5, 4);

-- Add biometric verification & anti-spoofing audit columns to Premises Security Gate logs
ALTER TABLE gate_logs
    ADD COLUMN IF NOT EXISTS verification_method VARCHAR(20) NOT NULL DEFAULT 'FACE',
    ADD COLUMN IF NOT EXISTS match_confidence NUMERIC(5, 4),
    ADD COLUMN IF NOT EXISTS liveness_score NUMERIC(5, 4);
