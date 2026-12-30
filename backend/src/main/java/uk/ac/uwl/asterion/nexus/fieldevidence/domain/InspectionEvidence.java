package uk.ac.uwl.asterion.nexus.fieldevidence.domain;

import jakarta.persistence.*;
import java.util.UUID;

/** <<core>> InspectionEvidence — Tracks offline idempotencyKey uniqueness (BR-09). */
@Entity
@Table(name = "inspection_evidence")
public class InspectionEvidence {
    @Id
    private UUID inspectionId = UUID.randomUUID();

    @Column(nullable = false)
    private UUID projectId;

    @Column(nullable = false)
    private UUID engineerId;

    @Column(nullable = false, unique = true)
    private UUID idempotencyKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SyncState syncState = SyncState.SEALED_CLEAN;

    public InspectionEvidence() {}

    public UUID getInspectionId() { return inspectionId; }
    public void setInspectionId(UUID inspectionId) { this.inspectionId = inspectionId; }
    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }
    public UUID getEngineerId() { return engineerId; }
    public void setEngineerId(UUID engineerId) { this.engineerId = engineerId; }
    public UUID getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(UUID idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public SyncState getSyncState() { return syncState; }
    public void setSyncState(SyncState syncState) { this.syncState = syncState; }
}
