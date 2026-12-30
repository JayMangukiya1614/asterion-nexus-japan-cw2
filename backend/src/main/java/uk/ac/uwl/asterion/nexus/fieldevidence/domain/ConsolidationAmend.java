package uk.ac.uwl.asterion.nexus.fieldevidence.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** <<type>> ConsolidationAmend — Non-destructive PM reconciliation attached to SignedSnapshot (BR-08). */
@Entity
@Table(name = "consolidation_amend")
public class ConsolidationAmend {
    @Id
    private UUID amendId = UUID.randomUUID();

    @Column(nullable = false)
    private UUID baseSnapshotId;

    @Column(nullable = false)
    private String conflictFlag;

    @Column(length = 1500)
    private String reconciliationNote;

    private UUID approvedBy;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public ConsolidationAmend() {}

    public UUID getAmendId() { return amendId; }
    public void setAmendId(UUID amendId) { this.amendId = amendId; }
    public UUID getBaseSnapshotId() { return baseSnapshotId; }
    public void setBaseSnapshotId(UUID baseSnapshotId) { this.baseSnapshotId = baseSnapshotId; }
    public String getConflictFlag() { return conflictFlag; }
    public void setConflictFlag(String conflictFlag) { this.conflictFlag = conflictFlag; }
    public String getReconciliationNote() { return reconciliationNote; }
    public void setReconciliationNote(String reconciliationNote) { this.reconciliationNote = reconciliationNote; }
    public UUID getApprovedBy() { return approvedBy; }
    public void setApprovedBy(UUID approvedBy) { this.approvedBy = approvedBy; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
