package uk.ac.uwl.asterion.nexus.specialistallocation.service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Business Interface: ISpecialistBookingMgr (CW1 Fig. 5) */
public interface ISpecialistBookingMgr {
    Map<String, Object> requestAllocation(UUID projectId, UUID specialistId, Instant slotStart, Instant slotEnd, Set<String> requiredCertCodes);
    Map<String, Object> substituteSpecialist(UUID bookingId, UUID newSpecialistId);
    List<Map<String, Object>> listSpecialistsWithCerts();
    List<Map<String, Object>> listBookingsWithApprovals();
}
