package uk.ac.uwl.asterion.nexus.specialistallocation.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.specialistallocation.domain.SpecialistProfile;
import java.util.UUID;

public interface SpecialistProfileRepo extends JpaRepository<SpecialistProfile, UUID> {}
