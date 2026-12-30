package uk.ac.uwl.asterion.nexus.knowledgegovernance.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** <<type>> SectionBlock — Compositional IP block & regional adaptation (BR-03). */
@Entity
@Table(name = "section_block")
public class SectionBlock {
    @Id
    private UUID sectionId = UUID.randomUUID();

    @Column(nullable = false)
    private UUID versionId;

    @Column(nullable = false)
    private String sectionTitle;

    @Column(nullable = false, length = 2000)
    private String bodyContent;

    @Column(nullable = false)
    private UUID ipOwnerId;

    @Column(nullable = false)
    private String ipOwnerName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IPStatus ipStatus = IPStatus.ACTIVE;

    private String variantScope = "CANONICAL";

    private Instant withdrawnAt;

    public SectionBlock() {}

    public UUID getSectionId() { return sectionId; }
    public void setSectionId(UUID sectionId) { this.sectionId = sectionId; }
    public UUID getVersionId() { return versionId; }
    public void setVersionId(UUID versionId) { this.versionId = versionId; }
    public String getSectionTitle() { return sectionTitle; }
    public void setSectionTitle(String sectionTitle) { this.sectionTitle = sectionTitle; }
    public String getBodyContent() { return bodyContent; }
    public void setBodyContent(String bodyContent) { this.bodyContent = bodyContent; }
    public UUID getIpOwnerId() { return ipOwnerId; }
    public void setIpOwnerId(UUID ipOwnerId) { this.ipOwnerId = ipOwnerId; }
    public String getIpOwnerName() { return ipOwnerName; }
    public void setIpOwnerName(String ipOwnerName) { this.ipOwnerName = ipOwnerName; }
    public IPStatus getIpStatus() { return ipStatus; }
    public void setIpStatus(IPStatus ipStatus) { this.ipStatus = ipStatus; }
    public String getVariantScope() { return variantScope; }
    public void setVariantScope(String variantScope) { this.variantScope = variantScope; }
    public Instant getWithdrawnAt() { return withdrawnAt; }
    public void setWithdrawnAt(Instant withdrawnAt) { this.withdrawnAt = withdrawnAt; }
}
