package uk.ac.uwl.asterion.nexus.fieldevidence.service;

import uk.ac.uwl.asterion.nexus.fieldevidence.domain.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Business Interface: IInspectionEvidenceMgr (CW1 Fig. 5) */
public interface IInspectionEvidenceMgr {
    Map<String, Object> buildOfflinePackage(UUID projectId, UUID engineerId);
    ExceptionAuth issueTempException(UUID inspectionId, UUID authoriserId, Instant expiresAt, String rationale);
    Map<String, Object> submitSignedInspection(UUID projectId, UUID engineerId, UUID assetVersionId,
                                               String observations, String siteLocation, String clientSignerName,
                                               String clientSignatureData, Instant signedAt, UUID idempotencyKey);
    ConsolidationAmend appendConsolidation(UUID snapshotId, UUID pmId, String reconciliationNote);
    Map<String, Object> assembleEvidenceBundle(UUID inspectionId, UUID requesterId);
    List<Map<String, Object>> listAllInspections();
}
