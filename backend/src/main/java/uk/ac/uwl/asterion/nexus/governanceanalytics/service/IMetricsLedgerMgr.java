package uk.ac.uwl.asterion.nexus.governanceanalytics.service;

import java.util.Map;

/** Business Interface: IMetricsLedgerMgr (CW1 Fig. 5) */
public interface IMetricsLedgerMgr {
    Map<String, Object> generateGovernanceReport(String regionFilter, int requestedMinK, boolean adHocClientSlice);
}
