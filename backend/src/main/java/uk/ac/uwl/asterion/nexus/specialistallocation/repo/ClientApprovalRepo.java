package uk.ac.uwl.asterion.nexus.specialistallocation.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.specialistallocation.domain.ClientApproval;
import java.util.List;
import java.util.UUID;

public interface ClientApprovalRepo extends JpaRepository<ClientApproval, UUID> {
    List<ClientApproval> findByBookingId(UUID bookingId);
}
