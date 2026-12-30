package uk.ac.uwl.asterion.nexus.knowledgegovernance.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.domain.AssetVersion;
import java.util.List;
import java.util.UUID;

public interface AssetVersionRepo extends JpaRepository<AssetVersion, UUID> {
    List<AssetVersion> findByAssetIdOrderByPublishedAtDesc(UUID assetId);
}
