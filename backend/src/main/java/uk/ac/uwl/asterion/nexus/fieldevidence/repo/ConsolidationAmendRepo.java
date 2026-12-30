package uk.ac.uwl.asterion.nexus.fieldevidence.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.fieldevidence.domain.ConsolidationAmend;
import java.util.List;
import java.util.UUID;

public interface ConsolidationAmendRepo extends JpaRepository<ConsolidationAmend, UUID> {
    List<ConsolidationAmend> findByBaseSnapshotId(UUID baseSnapshotId);
}
