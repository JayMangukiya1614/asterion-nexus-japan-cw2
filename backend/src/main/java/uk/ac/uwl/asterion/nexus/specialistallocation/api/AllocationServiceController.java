package uk.ac.uwl.asterion.nexus.specialistallocation.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.ac.uwl.asterion.nexus.adapters.AccessTravelGatewayAdapter;
import uk.ac.uwl.asterion.nexus.specialistallocation.service.ISpecialistBookingMgr;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Tier 2 System Interface Facade: IAllocationSys (UC-03) */
@RestController
@RequestMapping("/api/allocations")
public class AllocationServiceController {

    private final ISpecialistBookingMgr bookingMgr;
    private final AccessTravelGatewayAdapter gatewayAdapter;

    public AllocationServiceController(ISpecialistBookingMgr bookingMgr, AccessTravelGatewayAdapter gatewayAdapter) {
        this.bookingMgr = bookingMgr;
        this.gatewayAdapter = gatewayAdapter;
    }

    public record AllocationRequest(UUID projectId, UUID specialistId, Instant slotStart, Instant slotEnd, Set<String> requiredCertCodes) {}
    public record SubstitutionRequest(UUID newSpecialistId) {}

    @GetMapping("/specialists")
    public List<Map<String, Object>> getSpecialists() {
        return bookingMgr.listSpecialistsWithCerts();
    }

    @GetMapping("/bookings")
    public List<Map<String, Object>> getBookings() {
        return bookingMgr.listBookingsWithApprovals();
    }

    @GetMapping("/gateway-log")
    public List<AccessTravelGatewayAdapter.GatewayEvent> getGatewayLog() {
        return gatewayAdapter.getAuditLog();
    }

    @PostMapping("/bookings")
    public ResponseEntity<Map<String, Object>> requestAllocation(@RequestBody AllocationRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                bookingMgr.requestAllocation(req.projectId(), req.specialistId(), req.slotStart(), req.slotEnd(), req.requiredCertCodes())
        );
    }

    @PutMapping("/bookings/{bookingId}/substitute")
    public ResponseEntity<Map<String, Object>> substituteSpecialist(@PathVariable UUID bookingId, @RequestBody SubstitutionRequest req) {
        return ResponseEntity.ok(bookingMgr.substituteSpecialist(bookingId, req.newSpecialistId()));
    }
}
