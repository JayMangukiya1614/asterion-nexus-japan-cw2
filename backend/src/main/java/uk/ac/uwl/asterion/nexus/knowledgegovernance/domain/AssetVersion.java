package uk.ac.uwl.asterion.nexus.knowledgegovernance.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** <<type>> AssetVersion — Append-only SHA-256 hashed snapshot (BR-01). */
@Entity
@Table(name = "asset_version")
public class AssetVersion {
    @Id
    private UUID versionId = UUID.randomUUID();

    @Column(nullable = false)
    private UUID assetId;

    @Column(nullable = false)
    private String versionLabel;

    @Column(nullable = false, length = 64)
    private String contentHash;

    private Instant publishedAt;

    @Column(nullable = false)
    private boolean isImmutable = false;

    private UUID parentVersionId;

    private String locale = "en-JP";

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "asset_version_contributors", joinColumns = @JoinColumn(name = "version_id"))
    @Column(name = "contributor_id")
    private Set<UUID> contributors = new HashSet<>();

    public AssetVersion() {}

    public UUID getVersionId() { return versionId; }
    public void setVersionId(UUID versionId) { this.versionId = versionId; }
    public UUID getAssetId() { return assetId; }
    public void setAssetId(UUID assetId) { this.assetId = assetId; }
    public String getVersionLabel() { return versionLabel; }
    public void setVersionLabel(String versionLabel) { this.versionLabel = versionLabel; }
    public String getContentHash() { return contentHash; }
    public void setContentHash(String contentHash) { this.contentHash = contentHash; }
    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }
    public boolean isImmutable() { return isImmutable; }
    public void setImmutable(boolean immutable) { isImmutable = immutable; }
    public UUID getParentVersionId() { return parentVersionId; }
    public void setParentVersionId(UUID parentVersionId) { this.parentVersionId = parentVersionId; }
    public String getLocale() { return locale; }
    public void setLocale(String locale) { this.locale = locale; }
    public Set<UUID> getContributors() { return contributors; }
    public void setContributors(Set<UUID> contributors) { this.contributors = contributors; }
}
