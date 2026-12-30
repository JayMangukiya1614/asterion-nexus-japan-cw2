package uk.ac.uwl.asterion.nexus.knowledgegovernance.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.domain.*;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.service.IKnowledgeAssetMgr;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Tier 2 System Interface Facade: IKnowledgeWorkflowSys (UC-01, UC-02, UC-07) */
@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeWorkflowController {

    private final IKnowledgeAssetMgr knowledgeMgr;

    public KnowledgeWorkflowController(IKnowledgeAssetMgr knowledgeMgr) {
        this.knowledgeMgr = knowledgeMgr;
    }

    @GetMapping("/assets")
    public List<Map<String, Object>> getAssets() {
        return knowledgeMgr.listAllAssetsWithVersions();
    }

    public record SectionInput(String sectionTitle, String bodyContent, UUID ipOwnerId, String ipOwnerName, String variantScope) {}
    public record CreateVersionRequest(UUID assetId, String versionLabel, String locale, UUID authorId, UUID parentVersionId, List<SectionInput> sections) {}
    public record ReviewRequest(UUID versionId, UUID reviewerId, String targetHash, ReviewState outcome, String comments) {}
    public record WithdrawRequest(UUID requesterOrgId, String reason) {}

    @PostMapping("/versions")
    public ResponseEntity<AssetVersion> createDraft(@RequestBody CreateVersionRequest req) {
        List<SectionBlock> blocks = req.sections().stream().map(s -> {
            SectionBlock b = new SectionBlock();
            b.setSectionTitle(s.sectionTitle());
            b.setBodyContent(s.bodyContent());
            b.setIpOwnerId(s.ipOwnerId());
            b.setIpOwnerName(s.ipOwnerName());
            b.setVariantScope(s.variantScope() != null ? s.variantScope() : "JP-REGIONAL");
            b.setIpStatus(IPStatus.ACTIVE);
            return b;
        }).toList();
        AssetVersion created = knowledgeMgr.createDraftVersion(
                req.assetId(), req.versionLabel(), req.locale(), req.authorId(), blocks, req.parentVersionId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/reviews")
    public ResponseEntity<ReviewSignOff> submitReview(@RequestBody ReviewRequest req) {
        ReviewSignOff review = knowledgeMgr.submitIndependentReview(
                req.versionId(), req.reviewerId(), req.targetHash(), req.outcome(), req.comments());
        return ResponseEntity.status(HttpStatus.CREATED).body(review);
    }

    @PostMapping("/versions/{versionId}/publish")
    public ResponseEntity<AssetVersion> publishVersion(@PathVariable UUID versionId) {
        return ResponseEntity.ok(knowledgeMgr.publishImmutableVersion(versionId));
    }

    @PostMapping("/sections/{sectionId}/withdraw")
    public ResponseEntity<SectionBlock> withdrawIpBlock(@PathVariable UUID sectionId, @RequestBody WithdrawRequest req) {
        return ResponseEntity.ok(knowledgeMgr.markSectionWithdrawn(sectionId, req.requesterOrgId(), req.reason()));
    }
}
