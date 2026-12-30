package uk.ac.uwl.asterion.nexus.governanceanalytics.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import uk.ac.uwl.asterion.nexus.common.DomainRuleException;
import uk.ac.uwl.asterion.nexus.governanceanalytics.domain.*;
import uk.ac.uwl.asterion.nexus.governanceanalytics.repo.*;

import java.util.*;

/** Tier 3 Core Business Component: MetricsLedgerComponent (UC-06; BR-12) */
@Service
public class MetricsLedgerComponent implements IMetricsLedgerMgr {

    private final MetricSnapshotRepo snapshotRepo;
    private final LineageMetricRepo lineageRepo;

    public MetricsLedgerComponent(MetricSnapshotRepo snapshotRepo, LineageMetricRepo lineageRepo) {
        this.snapshotRepo = snapshotRepo;
        this.lineageRepo = lineageRepo;
    }

    @Override
    public Map<String, Object> generateGovernanceReport(String regionFilter, int requestedMinK, boolean adHocClientSlice) {
        // BR-12: Differencing attack & disclosure protection
        if (adHocClientSlice) {
            throw new DomainRuleException("BR-12", HttpStatus.FORBIDDEN,
                    "DisclosureRiskError: Ad-hoc date/client slicing isolates an individual client cohort and is blocked.");
        }
        if (requestedMinK < 5) {
            throw new DomainRuleException("BR-12", HttpStatus.UNPROCESSABLE_ENTITY,
                    "DisclosureThresholdException: k-Anonymity threshold must be >= 5 (requested k=" + requestedMinK + ").");
        }

        List<MetricSnapshot> all = snapshotRepo.findAll();
        List<Map<String, Object>> cohorts = new ArrayList<>();
        for (MetricSnapshot snap : all) {
            if (regionFilter != null && !regionFilter.isBlank() && !"ALL".equalsIgnoreCase(regionFilter)
                    && !snap.getRegionCode().equalsIgnoreCase(regionFilter)) {
                continue;
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("reportId", snap.getReportId());
            row.put("regionCode", snap.getRegionCode());
            row.put("periodEnd", snap.getPeriodEnd());
            row.put("frozenHash", snap.getFrozenHash());
            row.put("minCohortK", requestedMinK);

            if (snap.getCohortSize() < requestedMinK) {
                row.put("suppressed", true);
                row.put("suppressionNote", "SUPPRESSED (cohort n=" + snap.getCohortSize() + " < k=" + requestedMinK + ") to prevent differencing attacks.");
                row.put("derivedReuseRatePct", null);
                row.put("avgAllocationHours", null);
                row.put("lineageMetrics", List.of());
            } else {
                row.put("suppressed", false);
                row.put("cohortSize", snap.getCohortSize());
                row.put("derivedReuseRatePct", snap.getDerivedReuseRatePct());
                row.put("avgAllocationHours", snap.getAvgAllocationHours());
                row.put("lineageMetrics", lineageRepo.findByReportId(snap.getReportId()));
            }
            cohorts.add(row);
        }

        return Map.of(
                "privacyPolicy", "Frozen Periodic Snapshots | k-Anonymity (k >= " + requestedMinK + ") | >=40% Canonical Block DerivedReuse Rule",
                "snapshots", cohorts
        );
    }
}
