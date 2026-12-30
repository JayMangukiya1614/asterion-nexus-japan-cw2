package uk.ac.uwl.asterion.nexus.governanceanalytics.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.governanceanalytics.domain.LineageMetric;
import java.util.List;
import java.util.UUID;

public interface LineageMetricRepo extends JpaRepository<LineageMetric, UUID> {
    List<LineageMetric> findByReportId(UUID reportId);
}
