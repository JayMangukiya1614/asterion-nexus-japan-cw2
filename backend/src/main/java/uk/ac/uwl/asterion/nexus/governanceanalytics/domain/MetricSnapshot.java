package uk.ac.uwl.asterion.nexus.governanceanalytics.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

/** <<core>> MetricSnapshot — Frozen periodic governance report with k-anonymity (BR-12). */
@Entity
@Table(name = "metric_snapshot")
public class MetricSnapshot {
    @Id
    private UUID reportId = UUID.randomUUID();

    @Column(nullable = false)
    private String regionCode;

    @Column(nullable = false)
    private LocalDate periodEnd;

    @Column(nullable = false)
    private int minCohortK = 5;

    private int cohortSize;

    private double derivedReuseRatePct;

    private double avgAllocationHours;

    @Column(nullable = false, length = 64)
    private String frozenHash;

    public MetricSnapshot() {}

    public UUID getReportId() { return reportId; }
    public void setReportId(UUID reportId) { this.reportId = reportId; }
    public String getRegionCode() { return regionCode; }
    public void setRegionCode(String regionCode) { this.regionCode = regionCode; }
    public LocalDate getPeriodEnd() { return periodEnd; }
    public void setPeriodEnd(LocalDate periodEnd) { this.periodEnd = periodEnd; }
    public int getMinCohortK() { return minCohortK; }
    public void setMinCohortK(int minCohortK) { this.minCohortK = minCohortK; }
    public int getCohortSize() { return cohortSize; }
    public void setCohortSize(int cohortSize) { this.cohortSize = cohortSize; }
    public double getDerivedReuseRatePct() { return derivedReuseRatePct; }
    public void setDerivedReuseRatePct(double derivedReuseRatePct) { this.derivedReuseRatePct = derivedReuseRatePct; }
    public double getAvgAllocationHours() { return avgAllocationHours; }
    public void setAvgAllocationHours(double avgAllocationHours) { this.avgAllocationHours = avgAllocationHours; }
    public String getFrozenHash() { return frozenHash; }
    public void setFrozenHash(String frozenHash) { this.frozenHash = frozenHash; }
}
