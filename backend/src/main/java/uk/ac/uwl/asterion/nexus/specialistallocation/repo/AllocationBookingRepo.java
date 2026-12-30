package uk.ac.uwl.asterion.nexus.specialistallocation.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.uwl.asterion.nexus.specialistallocation.domain.AllocationBooking;
import java.util.List;
import java.util.UUID;

public interface AllocationBookingRepo extends JpaRepository<AllocationBooking, UUID> {
    List<AllocationBooking> findBySpecialistIdAndActiveTrue(UUID specialistId);
}
