package uk.ac.uwl.asterion.nexus.identityandbarriers.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.identityandbarriers.domain.ExternalIdMap;
import uk.ac.uwl.asterion.nexus.identityandbarriers.domain.SourceSys;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExternalIdMapRepo extends JpaRepository<ExternalIdMap, UUID> {
    List<ExternalIdMap> findByIdentityId(UUID identityId);
    Optional<ExternalIdMap> findBySourceAndExternalId(SourceSys source, String externalId);
}
