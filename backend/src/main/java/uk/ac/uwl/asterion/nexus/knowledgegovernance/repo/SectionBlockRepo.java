package uk.ac.uwl.asterion.nexus.knowledgegovernance.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.domain.SectionBlock;
import java.util.List;
import java.util.UUID;

public interface SectionBlockRepo extends JpaRepository<SectionBlock, UUID> {
    List<SectionBlock> findByVersionId(UUID versionId);
}
