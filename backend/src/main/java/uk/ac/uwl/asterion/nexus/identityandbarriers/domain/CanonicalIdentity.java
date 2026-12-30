package uk.ac.uwl.asterion.nexus.identityandbarriers.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** <<core>> CanonicalIdentity — Single persistent identity across acquired offices (BR-10, BR-11). */
@Entity
@Table(name = "canonical_identity")
public class CanonicalIdentity {
    @Id
    private UUID identityId = UUID.randomUUID();

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String primaryRole;

    @Column(nullable = false)
    private String homeOffice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuthState status = AuthState.AUTHORIZED;

    private Instant lastSyncedAt = Instant.now();

    private Instant ttlExpires = Instant.now().plusSeconds(24 * 3600);

    private int precedence = 3;

    public CanonicalIdentity() {}

    public UUID getIdentityId() { return identityId; }
    public void setIdentityId(UUID identityId) { this.identityId = identityId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPrimaryRole() { return primaryRole; }
    public void setPrimaryRole(String primaryRole) { this.primaryRole = primaryRole; }
    public String getHomeOffice() { return homeOffice; }
    public void setHomeOffice(String homeOffice) { this.homeOffice = homeOffice; }
    public AuthState getStatus() { return status; }
    public void setStatus(AuthState status) { this.status = status; }
    public Instant getLastSyncedAt() { return lastSyncedAt; }
    public void setLastSyncedAt(Instant lastSyncedAt) { this.lastSyncedAt = lastSyncedAt; }
    public Instant getTtlExpires() { return ttlExpires; }
    public void setTtlExpires(Instant ttlExpires) { this.ttlExpires = ttlExpires; }
    public int getPrecedence() { return precedence; }
    public void setPrecedence(int precedence) { this.precedence = precedence; }
}
