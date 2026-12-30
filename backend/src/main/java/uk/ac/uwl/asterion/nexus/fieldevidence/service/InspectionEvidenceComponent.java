package uk.ac.uwl.asterion.nexus.fieldevidence.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.uwl.asterion.nexus.common.DomainRuleException;
import uk.ac.uwl.asterion.nexus.common.HashUtil;
import uk.ac.uwl.asterion.nexus.fieldevidence.domain.*;
import uk.ac.uwl.asterion.nexus.fieldevidence.repo.*;
import uk.ac.uwl.asterion.nexus.identityandbarriers.service.IIdentityBarrierMgr;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.domain.AssetVersion;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.domain.IPStatus;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.domain.SectionBlock;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.repo.AssetVersionRepo;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.repo.SectionBlockRepo;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

/** Tier 3 Core Business Component: InspectionEvidenceComponent (UC-04, UC-05, UC-08, UC-10; BR-08, BR-09) */
@Service
public class InspectionEvidenceComponent implements IInspectionEvidenceMgr {

    private final InspectionEvidenceRepo evidenceRepo;
    private final SignedSnapshotRepo snapshotRepo;
    private final ExceptionAuthRepo exceptionRepo;
    private final ConsolidationAmendRepo amendRepo;
    private final AssetVersionRepo versionRepo;
    private final SectionBlockRepo sectionRepo;
    private final IIdentityBarrierMgr identityBarrierMgr;

    public InspectionEvidenceComponent(InspectionEvidenceRepo evidenceRepo,
                                       SignedSnapshotRepo snapshotRepo,
                                       ExceptionAuthRepo exceptionRepo,
                                       ConsolidationAmendRepo amendRepo,
                                       AssetVersionRepo versionRepo,
                                       SectionBlockRepo sectionRepo,
                                       IIdentityBarrierMgr identityBarrierMgr) {
        this.evidenceRepo = evidenceRepo;
        this.snapshotRepo = snapshotRepo;
        this.exceptionRepo = exceptionRepo;
        this.amendRepo = amendRepo;
        this.versionRepo = versionRepo;
        this.sectionRepo = sectionRepo;
        this.identityBarrierMgr = identityBarrierMgr;
    }

    @Override
    public Map<String, Object> buildOfflinePackage(UUID projectId, UUID engineerId) {
        Map<String, Object> auth = identityBarrierMgr.resolveAuthorityPrecedence(engineerId, projectId);
        if ("DENIED".equals(auth.get("decision"))) {
            throw new DomainRuleException(String.valueOf(auth.get("ruleApplied")), HttpStatus.FORBIDDEN,
                    String.valueOf(auth.get("reason")));
        }

        List<AssetVersion> published = versionRepo.findAll().stream()
                .filter(AssetVersion::isImmutable)
                .sorted(Comparator.comparing(AssetVersion::getPublishedAt).reversed())
                .toList();

        AssetVersion pinned = published.isEmpty() ? null : published.get(0);
        List<SectionBlock> sections = pinned != null ? sectionRepo.findByVersionId(pinned.getVersionId()) : List.of();

        return Map.of(
                "packageId", UUID.randomUUID(),
                "downloadedAt", Instant.now(),
                "projectId", projectId,
                "projectDisplayTitle", auth.get("displayTitle"),
                "noDeriv", auth.getOrDefault("noDeriv", false),
                "pinnedAssetVersion", pinned != null ? pinned : Map.of(),
                "sections", sections
        );
    }

    @Override
    @Transactional
    public ExceptionAuth issueTempException(UUID inspectionId, UUID authoriserId, Instant expiresAt, String rationale) {
        if (expiresAt.isAfter(Instant.now().plus(Duration.ofDays(14)))) {
            throw new DomainRuleException("UC-08", HttpStatus.UNPROCESSABLE_ENTITY,
                    "PolicyCapExceeded: Temporary field exception cannot exceed 14-day cap without Regional Lead escalation.");
        }
        ExceptionAuth ex = new ExceptionAuth();
        ex.setInspectionId(inspectionId);
        ex.setAuthoriserId(authoriserId);
        ex.setExpiresAt(expiresAt);
        ex.setRationale(rationale);
        ex.setCreatedAt(Instant.now());
        return exceptionRepo.save(ex);
    }

    @Override
    @Transactional
    public Map<String, Object> submitSignedInspection(UUID projectId, UUID engineerId, UUID assetVersionId,
                                                      String observations, String siteLocation, String clientSignerName,
                                                      String clientSignatureData, Instant signedAt, UUID idempotencyKey) {
        // BR-09: Idempotency check upfront — safe mobile retries return original 200 OK receipt
        Optional<InspectionEvidence> existing = evidenceRepo.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            InspectionEvidence ev = existing.get();
            List<SignedSnapshot> snaps = snapshotRepo.findByInspectionId(ev.getInspectionId());
            return Map.of(
                    "httpStatus", 200,
                    "idempotentReplay", true,
                    "message", "200 OK (Idempotent Ack — No Duplicate Created)",
                    "inspectionId", ev.getInspectionId(),
                    "snapshotId", snaps.isEmpty() ? null : snaps.get(0).getSnapshotId(),
                    "syncState", ev.getSyncState()
            );
        }

        AssetVersion usedVersion = versionRepo.findById(assetVersionId)
                .orElseThrow(() -> new DomainRuleException("BR-08", HttpStatus.NOT_FOUND, "Pinned AssetVersion not found."));

        // Check UC-09 authority & check whether guidance drifted after offline download
        Map<String, Object> authAudit = identityBarrierMgr.resolveAuthorityPrecedence(engineerId, projectId);
        List<AssetVersion> allForAsset = versionRepo.findByAssetIdOrderByPublishedAtDesc(usedVersion.getAssetId());
        boolean guidanceDrifted = !allForAsset.isEmpty() && !allForAsset.get(0).getVersionId().equals(assetVersionId);
        boolean suspendedNow = "DENIED".equals(authAudit.get("decision"));

        InspectionEvidence ev = new InspectionEvidence();
        ev.setProjectId(projectId);
        ev.setEngineerId(engineerId);
        ev.setIdempotencyKey(idempotencyKey);
        ev.setSyncState((guidanceDrifted || suspendedNow) ? SyncState.SEALED_RECONCILIATION_QUEUED : SyncState.SEALED_CLEAN);
        InspectionEvidence savedEv = evidenceRepo.save(ev);

        // BR-08: Seal verbatim immutable SignedSnapshot
        String sigMaterial = clientSignerName + "|" + observations + "|" + usedVersion.getContentHash() + "|" + clientSignatureData;
        SignedSnapshot snapshot = new SignedSnapshot();
        snapshot.setInspectionId(savedEv.getInspectionId());
        snapshot.setAssetVersionId(assetVersionId);
        snapshot.setUsedContentHash(usedVersion.getContentHash());
        snapshot.setObservations(observations);
        snapshot.setSiteLocation(siteLocation);
        snapshot.setClientSignerName(clientSignerName);
        snapshot.setClientSigHash(HashUtil.sha256(sigMaterial));
        snapshot.setSignedAt(signedAt != null ? signedAt : Instant.now());
        snapshot.setSealedAt(Instant.now());
        SignedSnapshot savedSnap = snapshotRepo.save(snapshot);

        ConsolidationAmend autoAmend = null;
        if (guidanceDrifted || suspendedNow) {
            ConsolidationAmend amend = new ConsolidationAmend();
            amend.setBaseSnapshotId(savedSnap.getSnapshotId());
            amend.setConflictFlag(guidanceDrifted ? "STALE_GUIDANCE_DRIFT" : "POST_SIGN_AUTHORITY_CHANGE");
            amend.setReconciliationNote("Auto-flagged during offline sync; verbatim SignedSnapshot preserved untouched for PM audit.");
            autoAmend = amendRepo.save(amend);
        }

        Map<String, Object> receipt = new LinkedHashMap<>();
        receipt.put("httpStatus", (guidanceDrifted || suspendedNow) ? 202 : 201);
        receipt.put("idempotentReplay", false);
        receipt.put("message", (guidanceDrifted || suspendedNow)
                ? "202 Accepted (SignedSnapshot Sealed Verbatim + PM Reconciliation Queued)"
                : "201 Created (EvidenceBundle Sealed Clean)");
        receipt.put("inspectionId", savedEv.getInspectionId());
        receipt.put("snapshotId", savedSnap.getSnapshotId());
        receipt.put("clientSigHash", savedSnap.getClientSigHash());
        receipt.put("syncState", savedEv.getSyncState());
        if (autoAmend != null) receipt.put("consolidationAmend", autoAmend);
        return receipt;
    }

    @Override
    @Transactional
    public ConsolidationAmend appendConsolidation(UUID snapshotId, UUID pmId, String reconciliationNote) {
        SignedSnapshot snap = snapshotRepo.findById(snapshotId)
                .orElseThrow(() -> new DomainRuleException("BR-08", HttpStatus.NOT_FOUND, "SignedSnapshot not found."));
        // BR-08: Never modifies SignedSnapshot — appends a linked ConsolidationAmend
        ConsolidationAmend amend = new ConsolidationAmend();
        amend.setBaseSnapshotId(snap.getSnapshotId());
        amend.setConflictFlag("PM_CONSOLIDATED_REVIEW");
        amend.setReconciliationNote(reconciliationNote);
        amend.setApprovedBy(pmId);
        amend.setCreatedAt(Instant.now());
        ConsolidationAmend saved = amendRepo.save(amend);

        InspectionEvidence ev = evidenceRepo.findById(snap.getInspectionId()).orElseThrow();
        ev.setSyncState(SyncState.RECONCILED);
        evidenceRepo.save(ev);
        return saved;
    }

    @Override
    public Map<String, Object> assembleEvidenceBundle(UUID inspectionId, UUID requesterId) {
        InspectionEvidence ev = evidenceRepo.findById(inspectionId)
                .orElseThrow(() -> new DomainRuleException("UC-10", HttpStatus.NOT_FOUND, "InspectionEvidence not found."));
        Map<String, Object> auth = identityBarrierMgr.resolveAuthorityPrecedence(requesterId, ev.getProjectId());
        if ("DENIED".equals(auth.get("decision"))) {
            throw new DomainRuleException("UC-10", HttpStatus.FORBIDDEN, "Requester fails workspace clearance for EvidenceBundle export.");
        }

        List<SignedSnapshot> snapshots = snapshotRepo.findByInspectionId(inspectionId);
        SignedSnapshot primary = snapshots.isEmpty() ? null : snapshots.get(0);
        AssetVersion usedVersion = primary != null ? versionRepo.findById(primary.getAssetVersionId()).orElse(null) : null;
        List<Map<String, Object>> historicalSections = new ArrayList<>();
        if (usedVersion != null) {
            for (SectionBlock b : sectionRepo.findByVersionId(usedVersion.getVersionId())) {
                Map<String, Object> sec = new LinkedHashMap<>();
                sec.put("sectionTitle", b.getSectionTitle());
                sec.put("bodyContent", b.getBodyContent());
                sec.put("ipOwnerName", b.getIpOwnerName());
                sec.put("ipStatusLabel", b.getIpStatus() == IPStatus.WITHDRAWN ? "Withdrawn for Future Reuse (Historical Text Preserved)" : "ACTIVE");
                historicalSections.add(sec);
            }
        }

        List<ConsolidationAmend> amends = primary != null ? amendRepo.findByBaseSnapshotId(primary.getSnapshotId()) : List.of();
        List<ExceptionAuth> exceptions = exceptionRepo.findByInspectionId(inspectionId);

        boolean hashIntegrityVerified = primary != null && usedVersion != null
                && primary.getUsedContentHash().equals(usedVersion.getContentHash());

        Map<String, Object> bundle = new LinkedHashMap<>();
        bundle.put("bundleGeneratedAt", Instant.now());
        bundle.put("inspectionId", ev.getInspectionId());
        bundle.put("projectDisplayTitle", auth.get("displayTitle"));
        bundle.put("syncState", ev.getSyncState());
        bundle.put("hashIntegrityVerified", hashIntegrityVerified);
        bundle.put("signedSnapshot", primary);
        bundle.put("pinnedProcedureVersion", usedVersion);
        bundle.put("historicalProcedureSections", historicalSections);
        bundle.put("exceptions", exceptions);
        bundle.put("consolidationAmendments", amends);
        return bundle;
    }

    @Override
    public List<Map<String, Object>> listAllInspections() {
        return evidenceRepo.findAll().stream().map(ev -> {
            List<SignedSnapshot> snaps = snapshotRepo.findByInspectionId(ev.getInspectionId());
            SignedSnapshot snap = snaps.isEmpty() ? null : snaps.get(0);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("evidence", ev);
            m.put("signedSnapshot", snap);
            m.put("exceptions", exceptionRepo.findByInspectionId(ev.getInspectionId()));
            m.put("amendments", snap != null ? amendRepo.findByBaseSnapshotId(snap.getSnapshotId()) : List.of());
            return m;
        }).toList();
    }
}
