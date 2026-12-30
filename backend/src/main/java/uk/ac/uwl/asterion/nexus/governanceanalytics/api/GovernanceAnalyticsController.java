package uk.ac.uwl.asterion.nexus.governanceanalytics.api;

import org.springframework.web.bind.annotation.*;
import uk.ac.uwl.asterion.nexus.governanceanalytics.service.IMetricsLedgerMgr;

import java.util.Map;

/** Tier 2 System Interface Facade: IGovernanceAnalyticsSys (UC-06) */
@RestController
@RequestMapping("/api/metrics")
public class GovernanceAnalyticsController {

    private final IMetricsLedgerMgr metricsMgr;

    public GovernanceAnalyticsController(IMetricsLedgerMgr metricsMgr) {
        this.metricsMgr = metricsMgr;
    }

    @GetMapping("/governance")
    public Map<String, Object> getGovernanceMetrics(
            @RequestParam(defaultValue = "ALL") String region,
            @RequestParam(defaultValue = "5") int minK,
            @RequestParam(defaultValue = "false") boolean adHocClientSlice) {
        return metricsMgr.generateGovernanceReport(region, minK, adHocClientSlice);
    }
}
