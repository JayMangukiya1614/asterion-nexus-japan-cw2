package uk.ac.uwl.asterion.nexus.identityandbarriers.api;

import org.springframework.web.bind.annotation.*;
import uk.ac.uwl.asterion.nexus.adapters.CorporateFeedAdapter;
import uk.ac.uwl.asterion.nexus.fieldevidence.service.IInspectionEvidenceMgr;
import uk.ac.uwl.asterion.nexus.identityandbarriers.domain.ExternalIdMap;
import uk.ac.uwl.asterion.nexus.identityandbarriers.domain.SourceSys;
import uk.ac.uwl.asterion.nexus.identityandbarriers.service.IIdentityBarrierMgr;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Tier 2 System Interface Facade: IIdentityAccessSys (UC-09, UC-10) */
@RestController
@RequestMapping("/api/auth-audit")
public class IdentityAccessController {

    private final IIdentityBarrierMgr identityMgr;
    private final CorporateFeedAdapter feedAdapter;
    private final IInspectionEvidenceMgr evidenceMgr;

    public IdentityAccessController(IIdentityBarrierMgr identityMgr,
                                    CorporateFeedAdapter feedAdapter,
                                    IInspectionEvidenceMgr evidenceMgr) {
        this.identityMgr = identityMgr;
        this.feedAdapter = feedAdapter;
        this.evidenceMgr = evidenceMgr;
    }

    public record EvaluateRequest(UUID identityId, UUID projectId) {}
    public record FeedToggleRequest(UUID identityId, SourceSys source, boolean activeFlag) {}
    public record OutageToggleRequest(boolean outageActive) {}

    @GetMapping("/identities")
    public List<Map<String, Object>> getIdentities() {
        return identityMgr.listAllIdentitiesWithFeeds();
    }

    @GetMapping("/workspaces")
    public List<Map<String, Object>> getWorkspaces(@RequestParam(required = false) UUID viewerId) {
        return identityMgr.listWorkspacesForViewer(viewerId);
    }

    @PostMapping("/evaluate")
    public Map<String, Object> evaluateAccess(@RequestBody EvaluateRequest req) {
        return identityMgr.resolveAuthorityPrecedence(req.identityId(), req.projectId());
    }

    @PostMapping("/feeds/simulate")
    public ExternalIdMap simulateFeedChange(@RequestBody FeedToggleRequest req) {
        return feedAdapter.updateFeedStatus(req.identityId(), req.source(), req.activeFlag());
    }

    @GetMapping("/feeds/outage")
    public Map<String, Object> getOutageStatus() {
        return Map.of("outageActive", feedAdapter.isFeedOutageSimulated(), "lastFeedSync", feedAdapter.getLastFeedSync());
    }

    @PostMapping("/feeds/outage")
    public Map<String, Object> setOutageStatus(@RequestBody OutageToggleRequest req) {
        feedAdapter.setFeedOutageSimulated(req.outageActive());
        return Map.of("outageActive", feedAdapter.isFeedOutageSimulated(), "lastFeedSync", feedAdapter.getLastFeedSync());
    }

    @GetMapping("/evidence/{inspectionId}")
    public Map<String, Object> retrieveEvidenceBundle(@PathVariable UUID inspectionId, @RequestParam UUID requesterId) {
        return evidenceMgr.assembleEvidenceBundle(inspectionId, requesterId);
    }
}
