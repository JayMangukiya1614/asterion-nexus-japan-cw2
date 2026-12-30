package uk.ac.uwl.asterion.nexus.identityandbarriers.domain;

import jakarta.persistence.*;
import java.util.UUID;

/** <<type>> ExternalIdMap — Maps legacy acquired-office & partner IDs onto CanonicalIdentity. */
@Entity
@Table(name = "external_id_map")
public class ExternalIdMap {
    @Id
    private UUID mapId = UUID.randomUUID();

    @Column(nullable = false)
    private UUID identityId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SourceSys source;

    @Column(nullable = false)
    private String externalId;

    @Column(nullable = false)
    private String orgName;

    @Column(nullable = false)
    private boolean activeFlag = true;

    public ExternalIdMap() {}

    public UUID getMapId() { return mapId; }
    public void setMapId(UUID mapId) { this.mapId = mapId; }
    public UUID getIdentityId() { return identityId; }
    public void setIdentityId(UUID identityId) { this.identityId = identityId; }
    public SourceSys getSource() { return source; }
    public void setSource(SourceSys source) { this.source = source; }
    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }
    public String getOrgName() { return orgName; }
    public void setOrgName(String orgName) { this.orgName = orgName; }
    public boolean isActiveFlag() { return activeFlag; }
    public void setActiveFlag(boolean activeFlag) { this.activeFlag = activeFlag; }
}
