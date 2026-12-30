package uk.ac.uwl.asterion.nexus.specialistallocation.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** <<type>> ClientApproval — Revoked automatically when assigned specialist is substituted (BR-06). */
@Entity
@Table(name = "client_approval")
public class ClientApproval {
    @Id
    private UUID approvalId = UUID.randomUUID();

    @Column(nullable = false)
    private UUID bookingId;

    @Column(nullable = false)
    private UUID clientId;

    @Column(nullable = false)
    private UUID specId;

    private Instant approvedAt = Instant.now();

    private Instant revokedAt;

    public ClientApproval() {}

    public UUID getApprovalId() { return approvalId; }
    public void setApprovalId(UUID approvalId) { this.approvalId = approvalId; }
    public UUID getBookingId() { return bookingId; }
    public void setBookingId(UUID bookingId) { this.bookingId = bookingId; }
    public UUID getClientId() { return clientId; }
    public void setClientId(UUID clientId) { this.clientId = clientId; }
    public UUID getSpecId() { return specId; }
    public void setSpecId(UUID specId) { this.specId = specId; }
    public Instant getApprovedAt() { return approvedAt; }
    public void setApprovedAt(Instant approvedAt) { this.approvedAt = approvedAt; }
    public Instant getRevokedAt() { return revokedAt; }
    public void setRevokedAt(Instant revokedAt) { this.revokedAt = revokedAt; }
}
