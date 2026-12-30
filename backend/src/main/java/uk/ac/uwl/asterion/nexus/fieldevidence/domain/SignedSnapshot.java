package uk.ac.uwl.asterion.nexus.fieldevidence.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** <<type>> SignedSnapshot — Verbatim append-only client-signed inspection baseline (BR-08). */
@Entity
@Table(name = "signed_snapshot")
public class SignedSnapshot {
    @Id
    private UUID snapshotId = UUID.randomUUID();

    @Column(nullable = false)
    private UUID inspectionId;

    @Column(nullable = false)
    private UUID assetVersionId;

    @Column(nullable = false, length = 64)
    private String usedContentHash;

    @Column(nullable = false, length = 3000)
    private String observations;

    private String siteLocation;

    private String clientSignerName;

    @Column(nullable = false, length = 64)
    private String clientSigHash;

    @Column(nullable = false)
    private Instant signedAt;

    @Column(nullable = false)
    private Instant sealedAt = Instant.now();

    public SignedSnapshot() {}

    public UUID getSnapshotId() { return snapshotId; }
    public void setSnapshotId(UUID snapshotId) { this.snapshotId = snapshotId; }
    public UUID getInspectionId() { return inspectionId; }
    public void setInspectionId(UUID inspectionId) { this.inspectionId = inspectionId; }
    public UUID getAssetVersionId() { return assetVersionId; }
    public void setAssetVersionId(UUID assetVersionId) { this.assetVersionId = assetVersionId; }
    public String getUsedContentHash() { return usedContentHash; }
    public void setUsedContentHash(String usedContentHash) { this.usedContentHash = usedContentHash; }
    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }
    public String getSiteLocation() { return siteLocation; }
    public void setSiteLocation(String siteLocation) { this.siteLocation = siteLocation; }
    public String getClientSignerName() { return clientSignerName; }
    public void setClientSignerName(String clientSignerName) { this.clientSignerName = clientSignerName; }
    public String getClientSigHash() { return clientSigHash; }
    public void setClientSigHash(String clientSigHash) { this.clientSigHash = clientSigHash; }
    public Instant getSignedAt() { return signedAt; }
    public void setSignedAt(Instant signedAt) { this.signedAt = signedAt; }
    public Instant getSealedAt() { return sealedAt; }
    public void setSealedAt(Instant sealedAt) { this.sealedAt = sealedAt; }
}
