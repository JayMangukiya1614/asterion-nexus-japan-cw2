package uk.ac.uwl.asterion.nexus.adapters;

import org.springframework.stereotype.Component;
import uk.ac.uwl.asterion.nexus.identityandbarriers.domain.ExternalIdMap;
import uk.ac.uwl.asterion.nexus.identityandbarriers.domain.SourceSys;
import uk.ac.uwl.asterion.nexus.identityandbarriers.repo.ExternalIdMapRepo;

import java.time.Instant;
import java.util.*;

/** Tier 4 Hexagonal Adapter: Deterministic Enterprise Feed Simulator (HR, Corp Project, Client Auth) */
@Component
public class CorporateFeedAdapter {
    private final ExternalIdMapRepo externalIdMapRepo;
    private volatile boolean feedOutageSimulated = false;
    private volatile Instant lastFeedSync = Instant.now();

    public CorporateFeedAdapter(ExternalIdMapRepo externalIdMapRepo) {
        this.externalIdMapRepo = externalIdMapRepo;
    }

    public boolean isFeedOutageSimulated() { return feedOutageSimulated; }
    public void setFeedOutageSimulated(boolean outage) {
        this.feedOutageSimulated = outage;
        if (!outage) this.lastFeedSync = Instant.now();
    }
    public Instant getLastFeedSync() { return lastFeedSync; }

    public ExternalIdMap updateFeedStatus(UUID identityId, SourceSys source, boolean activeFlag) {
        List<ExternalIdMap> maps = externalIdMapRepo.findByIdentityId(identityId);
        ExternalIdMap target = maps.stream()
                .filter(m -> m.getSource() == source)
                .findFirst()
                .orElseGet(() -> {
                    ExternalIdMap m = new ExternalIdMap();
                    m.setIdentityId(identityId);
                    m.setSource(source);
                    m.setExternalId(source.name() + "-JP-" + identityId.toString().substring(0, 6).toUpperCase());
                    m.setOrgName("Asterion Japan Feed");
                    return m;
                });
        target.setActiveFlag(activeFlag);
        this.lastFeedSync = Instant.now();
        return externalIdMapRepo.save(target);
    }
}
