package uk.ac.uwl.asterion.nexus.identityandbarriers.domain;

import jakarta.persistence.*;
import java.util.UUID;

/** <<core>> ProjectWorkspace — Confidentiality-tiered workspace with masked title (BR-07). */
@Entity
@Table(name = "project_workspace")
public class ProjectWorkspace {
    @Id
    private UUID projectId = UUID.randomUUID();

    @Column(nullable = false)
    private String projectTitle;

    @Column(nullable = false)
    private String siteLocation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConfidTier tier = ConfidTier.STANDARD;

    @Column(nullable = false)
    private String maskedTitle = "[Restricted Engagement]";

    @Column(nullable = false)
    private UUID clientId;

    @Column(nullable = false)
    private String clientName;

    public ProjectWorkspace() {}

    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }
    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }
    public String getSiteLocation() { return siteLocation; }
    public void setSiteLocation(String siteLocation) { this.siteLocation = siteLocation; }
    public ConfidTier getTier() { return tier; }
    public void setTier(ConfidTier tier) { this.tier = tier; }
    public String getMaskedTitle() { return maskedTitle; }
    public void setMaskedTitle(String maskedTitle) { this.maskedTitle = maskedTitle; }
    public UUID getClientId() { return clientId; }
    public void setClientId(UUID clientId) { this.clientId = clientId; }
    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }
}
