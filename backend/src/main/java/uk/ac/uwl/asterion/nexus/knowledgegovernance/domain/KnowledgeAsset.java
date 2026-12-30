package uk.ac.uwl.asterion.nexus.knowledgegovernance.domain;

import jakarta.persistence.*;
import java.util.UUID;

/** <<core>> KnowledgeAsset — Stable logical identity for versioned guidance. */
@Entity
@Table(name = "knowledge_asset")
public class KnowledgeAsset {
    @Id
    private UUID assetId = UUID.randomUUID();

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, unique = true)
    private String canonicalRef;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssetStatus status = AssetStatus.DRAFT;

    private String regionScope = "JP-ALL";

    public KnowledgeAsset() {}

    public KnowledgeAsset(UUID assetId, String title, String canonicalRef, AssetStatus status, String regionScope) {
        this.assetId = assetId;
        this.title = title;
        this.canonicalRef = canonicalRef;
        this.status = status;
        this.regionScope = regionScope;
    }

    public UUID getAssetId() { return assetId; }
    public void setAssetId(UUID assetId) { this.assetId = assetId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCanonicalRef() { return canonicalRef; }
    public void setCanonicalRef(String canonicalRef) { this.canonicalRef = canonicalRef; }
    public AssetStatus getStatus() { return status; }
    public void setStatus(AssetStatus status) { this.status = status; }
    public String getRegionScope() { return regionScope; }
    public void setRegionScope(String regionScope) { this.regionScope = regionScope; }
}
