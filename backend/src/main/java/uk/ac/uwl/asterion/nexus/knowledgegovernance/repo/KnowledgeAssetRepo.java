package uk.ac.uwl.asterion.nexus.knowledgegovernance.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.domain.KnowledgeAsset;
import java.util.UUID;

public interface KnowledgeAssetRepo extends JpaRepository<KnowledgeAsset, UUID> {}
