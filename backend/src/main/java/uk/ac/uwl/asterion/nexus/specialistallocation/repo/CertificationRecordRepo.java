package uk.ac.uwl.asterion.nexus.specialistallocation.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.specialistallocation.domain.CertificationRecord;
import java.util.List;
import java.util.UUID;

public interface CertificationRecordRepo extends JpaRepository<CertificationRecord, UUID> {
    List<CertificationRecord> findBySpecialistId(UUID specialistId);
}
