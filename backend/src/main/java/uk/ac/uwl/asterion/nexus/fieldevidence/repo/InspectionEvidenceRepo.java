package uk.ac.uwl.asterion.nexus.fieldevidence.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.fieldevidence.domain.InspectionEvidence;
import java.util.Optional;
import java.util.UUID;

public interface InspectionEvidenceRepo extends JpaRepository<InspectionEvidence, UUID> {
    Optional<InspectionEvidence> findByIdempotencyKey(UUID idempotencyKey);
}
