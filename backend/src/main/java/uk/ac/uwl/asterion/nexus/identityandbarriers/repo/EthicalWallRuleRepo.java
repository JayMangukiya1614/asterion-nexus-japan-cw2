package uk.ac.uwl.asterion.nexus.identityandbarriers.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.identityandbarriers.domain.EthicalWallRule;
import java.util.List;
import java.util.UUID;

public interface EthicalWallRuleRepo extends JpaRepository<EthicalWallRule, UUID> {
    List<EthicalWallRule> findByProjectId(UUID projectId);
}
