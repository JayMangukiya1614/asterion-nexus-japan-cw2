package uk.ac.uwl.asterion.nexus.identityandbarriers.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.identityandbarriers.domain.CanonicalIdentity;
import java.util.UUID;

public interface CanonicalIdentityRepo extends JpaRepository<CanonicalIdentity, UUID> {}
