package uk.ac.uwl.asterion.nexus.knowledgegovernance.service;

import uk.ac.uwl.asterion.nexus.knowledgegovernance.domain.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Business Interface: IKnowledgeAssetMgr (CW1 Fig. 5) */
public interface IKnowledgeAssetMgr {
    AssetVersion createDraftVersion(UUID assetId, String versionLabel, String locale, UUID authorId, List<SectionBlock> sections, UUID parentVersionId);
    ReviewSignOff submitIndependentReview(UUID versionId, UUID reviewerId, String targetHash, ReviewState outcome, String comments);
    AssetVersion publishImmutableVersion(UUID versionId);
    SectionBlock markSectionWithdrawn(UUID sectionId, UUID requesterOrgId, String reason);
    AssetVersion getVersionAtTimestamp(UUID assetId, Instant timestamp);
    List<Map<String, Object>> listAllAssetsWithVersions();
}
