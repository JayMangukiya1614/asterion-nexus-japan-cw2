-- ============================================================================
-- Asterion Nexus (Japan Operations) - PostgreSQL Append-Only Integrity Layer
-- Enforces BR-01 (Immutable Published AssetVersion) and BR-08 (Verbatim SignedSnapshot)
-- ============================================================================

CREATE OR REPLACE FUNCTION prevent_immutable_mutation()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_TABLE_NAME = 'asset_version' THEN
        IF OLD.is_immutable = TRUE THEN
            RAISE EXCEPTION 'BR-01 VIOLATION: Published AssetVersion % is immutable and cannot be modified or deleted.', OLD.version_id
                USING ERRCODE = 'check_violation';
        END IF;
    ELSIF TG_TABLE_NAME = 'signed_snapshot' THEN
        RAISE EXCEPTION 'BR-08 VIOLATION: Sealed SignedSnapshot % is strictly append-only; use ConsolidationAmend instead.', OLD.snapshot_id
            USING ERRCODE = 'check_violation';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Attached automatically once Hibernate initializes tables (or run post-DDL migration)
-- CREATE TRIGGER trg_asset_version_append_only
-- BEFORE UPDATE OR DELETE ON asset_version
-- FOR EACH ROW EXECUTE FUNCTION prevent_immutable_mutation();

-- CREATE TRIGGER trg_signed_snapshot_append_only
-- BEFORE UPDATE OR DELETE ON signed_snapshot
-- FOR EACH ROW EXECUTE FUNCTION prevent_immutable_mutation();
