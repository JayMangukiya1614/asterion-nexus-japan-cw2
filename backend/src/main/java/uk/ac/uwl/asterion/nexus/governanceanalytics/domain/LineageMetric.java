package uk.ac.uwl.asterion.nexus.governanceanalytics.domain;

import jakarta.persistence.*;
import java.util.UUID;

/** <<type>> LineageMetric — Deterministic >=40% canonical block reuse classification (A12). */
@Entity
@Table(name = "lineage_metric")
public class LineageMetric {
    @Id
    private UUID lineageId = UUID.randomUUID();

    @Column(nullable = false)
    private UUID reportId;

    @Column(nullable = false)
    private UUID sourceAssetId;

    @Column(nullable = false)
    private String assetTitle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReuseClass reuseClass;

    private double canonicalOverlapPct;

    @Column(nullable = false)
    private String regionCode;

    public LineageMetric() {}

    public UUID getLineageId() { return lineageId; }
    public void setLineageId(UUID lineageId) { this.lineageId = lineageId; }
    public UUID getReportId() { return reportId; }
    public void setReportId(UUID reportId) { this.reportId = reportId; }
    public UUID getSourceAssetId() { return sourceAssetId; }
    public void setSourceAssetId(UUID sourceAssetId) { this.sourceAssetId = sourceAssetId; }
    public String getAssetTitle() { return assetTitle; }
    public void setAssetTitle(String assetTitle) { this.assetTitle = assetTitle; }
    public ReuseClass getReuseClass() { return reuseClass; }
    public void setReuseClass(ReuseClass reuseClass) { this.reuseClass = reuseClass; }
    public double getCanonicalOverlapPct() { return canonicalOverlapPct; }
    public void setCanonicalOverlapPct(double canonicalOverlapPct) { this.canonicalOverlapPct = canonicalOverlapPct; }
    public String getRegionCode() { return regionCode; }
    public void setRegionCode(String regionCode) { this.regionCode = regionCode; }
}
