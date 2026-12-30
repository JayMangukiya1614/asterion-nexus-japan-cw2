package uk.ac.uwl.asterion.nexus.governanceanalytics.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.governanceanalytics.domain.MetricSnapshot;
import java.util.UUID;

public interface MetricSnapshotRepo extends JpaRepository<MetricSnapshot, UUID> {}
