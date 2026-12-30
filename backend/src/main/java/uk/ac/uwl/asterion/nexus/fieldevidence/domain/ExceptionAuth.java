package uk.ac.uwl.asterion.nexus.fieldevidence.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** <<type>> ExceptionAuth — Time-bounded (<=14 days) immutable supervisor exception (UC-08). */
@Entity
@Table(name = "exception_auth")
public class ExceptionAuth {
    @Id
    private UUID exceptionId = UUID.randomUUID();

    @Column(nullable = false)
    private UUID inspectionId;

    @Column(nullable = false)
    private UUID authoriserId;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false, length = 1000)
    private String rationale;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public ExceptionAuth() {}

    public UUID getExceptionId() { return exceptionId; }
    public void setExceptionId(UUID exceptionId) { this.exceptionId = exceptionId; }
    public UUID getInspectionId() { return inspectionId; }
    public void setInspectionId(UUID inspectionId) { this.inspectionId = inspectionId; }
    public UUID getAuthoriserId() { return authoriserId; }
    public void setAuthoriserId(UUID authoriserId) { this.authoriserId = authoriserId; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
    public String getRationale() { return rationale; }
    public void setRationale(String rationale) { this.rationale = rationale; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
