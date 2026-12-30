package uk.ac.uwl.asterion.nexus.identityandbarriers.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.identityandbarriers.domain.ProjectWorkspace;
import java.util.UUID;

public interface ProjectWorkspaceRepo extends JpaRepository<ProjectWorkspace, UUID> {}
