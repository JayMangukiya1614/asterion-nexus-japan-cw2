package uk.ac.uwl.asterion.nexus.fieldevidence.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.ac.uwl.asterion.nexus.fieldevidence.domain.ConsolidationAmend;
import uk.ac.uwl.asterion.nexus.fieldevidence.domain.ExceptionAuth;
import uk.ac.uwl.asterion.nexus.fieldevidence.service.IInspectionEvidenceMgr;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Tier 2 System Interface Facade: IFieldInspectionSys (UC-04, UC-05, UC-08) */
@RestController
@RequestMapping("/api/inspections")
public class FieldInspectionController {

    private final IInspectionEvidenceMgr evidenceMgr;

    public FieldInspectionController(IInspectionEvidenceMgr evidenceMgr) {
        this.evidenceMgr = evidenceMgr;
    }

    public record TempExceptionRequest(UUID inspectionId, UUID authoriserId, Instant expiresAt, String rationale) {}
    public record SyncInspectionRequest(UUID projectId, UUID engineerId, UUID assetVersionId,
                                        String observations, String siteLocation, String clientSignerName,
                                        String clientSignatureData, Instant signedAt, UUID idempotencyKey) {}
    public record ReconcileRequest(UUID snapshotId, UUID pmId, String reconciliationNote) {}

    @GetMapping("/all")
    public List<Map<String, Object>> listAll() {
        return evidenceMgr.listAllInspections();
    }

    @GetMapping("/offline-package/{projectId}")
    public Map<String, Object> downloadOfflinePackage(@PathVariable UUID projectId, @RequestParam UUID engineerId) {
        return evidenceMgr.buildOfflinePackage(projectId, engineerId);
    }

    @PostMapping("/exceptions")
    public ExceptionAuth issueException(@RequestBody TempExceptionRequest req) {
        return evidenceMgr.issueTempException(req.inspectionId(), req.authoriserId(), req.expiresAt(), req.rationale());
    }

    @PostMapping("/sync")
    public ResponseEntity<Map<String, Object>> submitSignedInspection(@RequestBody SyncInspectionRequest req) {
        Map<String, Object> receipt = evidenceMgr.submitSignedInspection(
                req.projectId(), req.engineerId(), req.assetVersionId(), req.observations(),
                req.siteLocation(), req.clientSignerName(), req.clientSignatureData(),
                req.signedAt(), req.idempotencyKey()
        );
        int code = (int) receipt.getOrDefault("httpStatus", 201);
        return ResponseEntity.status(code).body(receipt);
    }

    @PostMapping("/reconcile")
    public ConsolidationAmend reconcile(@RequestBody ReconcileRequest req) {
        return evidenceMgr.appendConsolidation(req.snapshotId(), req.pmId(), req.reconciliationNote());
    }
}
