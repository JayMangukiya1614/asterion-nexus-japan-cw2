package uk.ac.uwl.asterion.nexus.knowledgegovernance.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.domain.ReviewSignOff;
import java.util.List;
import java.util.UUID;

public interface ReviewSignOffRepo extends JpaRepository<ReviewSignOff, UUID> {
    List<ReviewSignOff> findByVersionId(UUID versionId);
}
