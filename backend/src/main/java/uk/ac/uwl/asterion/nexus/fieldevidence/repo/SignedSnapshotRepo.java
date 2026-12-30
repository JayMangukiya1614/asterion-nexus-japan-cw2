package uk.ac.uwl.asterion.nexus.fieldevidence.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.fieldevidence.domain.SignedSnapshot;
import java.util.List;
import java.util.UUID;

public interface SignedSnapshotRepo extends JpaRepository<SignedSnapshot, UUID> {
    List<SignedSnapshot> findByInspectionId(UUID inspectionId);
}
