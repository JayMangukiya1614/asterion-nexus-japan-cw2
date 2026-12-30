package uk.ac.uwl.asterion.nexus.identityandbarriers.service;

import uk.ac.uwl.asterion.nexus.identityandbarriers.domain.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Business Interface: IIdentityBarrierMgr (CW1 Fig. 5) */
public interface IIdentityBarrierMgr {
    CanonicalIdentity resolveCanonicalIdentity(SourceSys source, String externalId);
    Map<String, Object> resolveAuthorityPrecedence(UUID identityId, UUID projectId);
    List<Map<String, Object>> listWorkspacesForViewer(UUID viewerIdentityId);
    List<Map<String, Object>> listAllIdentitiesWithFeeds();
}
