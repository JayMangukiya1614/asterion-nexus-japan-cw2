package uk.ac.uwl.asterion.nexus.specialistallocation.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.uwl.asterion.nexus.adapters.AccessTravelGatewayAdapter;
import uk.ac.uwl.asterion.nexus.common.DomainRuleException;
import uk.ac.uwl.asterion.nexus.identityandbarriers.domain.ProjectWorkspace;
import uk.ac.uwl.asterion.nexus.identityandbarriers.repo.ProjectWorkspaceRepo;
import uk.ac.uwl.asterion.nexus.identityandbarriers.service.IIdentityBarrierMgr;
import uk.ac.uwl.asterion.nexus.specialistallocation.domain.*;
import uk.ac.uwl.asterion.nexus.specialistallocation.repo.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;

/** Tier 3 Core Business Component: SpecialistBookingComponent (BR-04, BR-05, BR-06) */
@Service
public class SpecialistBookingComponent implements ISpecialistBookingMgr {

    private final SpecialistProfileRepo specialistRepo;
    private final CertificationRecordRepo certRepo;
    private final AllocationBookingRepo bookingRepo;
    private final ClientApprovalRepo approvalRepo;
    private final ProjectWorkspaceRepo workspaceRepo;
    private final IIdentityBarrierMgr identityBarrierMgr;
    private final AccessTravelGatewayAdapter accessTravelGateway;

    public SpecialistBookingComponent(SpecialistProfileRepo specialistRepo,
                                      CertificationRecordRepo certRepo,
                                      AllocationBookingRepo bookingRepo,
                                      ClientApprovalRepo approvalRepo,
                                      ProjectWorkspaceRepo workspaceRepo,
                                      IIdentityBarrierMgr identityBarrierMgr,
                                      AccessTravelGatewayAdapter accessTravelGateway) {
        this.specialistRepo = specialistRepo;
        this.certRepo = certRepo;
        this.bookingRepo = bookingRepo;
        this.approvalRepo = approvalRepo;
        this.workspaceRepo = workspaceRepo;
        this.identityBarrierMgr = identityBarrierMgr;
        this.accessTravelGateway = accessTravelGateway;
    }

    private void validateCertCoverage(UUID specialistId, Instant slotStart, Instant slotEnd, Set<String> requiredCerts) {
        LocalDate startDate = slotStart.atZone(ZoneOffset.UTC).toLocalDate();
        LocalDate endDate = slotEnd.atZone(ZoneOffset.UTC).toLocalDate();
        List<CertificationRecord> certs = certRepo.findBySpecialistId(specialistId);

        for (String reqCode : requiredCerts) {
            boolean covered = certs.stream().anyMatch(c ->
                    c.getCertCode().equalsIgnoreCase(reqCode)
                            && !c.getValidFrom().isAfter(startDate)
                            && !c.getValidTo().isBefore(endDate));
            if (!covered) {
                throw new DomainRuleException("BR-05", HttpStatus.UNPROCESSABLE_ENTITY,
                        "CertExpiryException: Required certification '" + reqCode + "' is missing or expires before slotEnd (" + endDate + ").");
            }
        }
    }

    private void checkNoOverlap(UUID specialistId, Instant slotStart, Instant slotEnd, UUID excludeBookingId) {
        List<AllocationBooking> existing = bookingRepo.findBySpecialistIdAndActiveTrue(specialistId);
        for (AllocationBooking b : existing) {
            if (excludeBookingId != null && b.getBookingId().equals(excludeBookingId)) continue;
            boolean overlaps = !(b.getSlotEnd().compareTo(slotStart) <= 0 || slotEnd.compareTo(b.getSlotStart()) <= 0);
            if (overlaps) {
                throw new DomainRuleException("BR-04", HttpStatus.CONFLICT,
                        "BookingConflictException: Cross-office double-booking prevented for UTC slot " + slotStart + " to " + slotEnd + ".");
            }
        }
    }

    @Override
    @Transactional
    public synchronized Map<String, Object> requestAllocation(UUID projectId, UUID specialistId,
                                                              Instant slotStart, Instant slotEnd,
                                                              Set<String> requiredCertCodes) {
        if (!slotStart.isBefore(slotEnd)) {
            throw new DomainRuleException("BR-04", HttpStatus.BAD_REQUEST, "slotStart must precede slotEnd.");
        }

        SpecialistProfile spec = specialistRepo.findById(specialistId)
                .orElseThrow(() -> new DomainRuleException("BR-04", HttpStatus.NOT_FOUND, "SpecialistProfile not found."));
        ProjectWorkspace workspace = workspaceRepo.findById(projectId)
                .orElseThrow(() -> new DomainRuleException("BR-07", HttpStatus.NOT_FOUND, "ProjectWorkspace not found."));

        // Cross-cutting UC-09 Authority Precedence & Ethical Wall check
        Map<String, Object> auth = identityBarrierMgr.resolveAuthorityPrecedence(spec.getIdentityId(), projectId);
        if ("DENIED".equals(auth.get("decision"))) {
            throw new DomainRuleException(String.valueOf(auth.get("ruleApplied")), HttpStatus.FORBIDDEN,
                    String.valueOf(auth.get("reason")));
        }

        // BR-05: Full-window certification validity
        Set<String> reqCerts = requiredCertCodes != null ? requiredCertCodes : Set.of();
        validateCertCoverage(specialistId, slotStart, slotEnd, reqCerts);

        // BR-04: Atomic cross-office slot lock
        checkNoOverlap(specialistId, slotStart, slotEnd, null);

        AllocationBooking booking = new AllocationBooking();
        booking.setProjectId(projectId);
        booking.setSpecialistId(specialistId);
        booking.setSlotStart(slotStart);
        booking.setSlotEnd(slotEnd);
        booking.setRequiredCertCodes(new HashSet<>(reqCerts));
        booking.setBookingStatus("CONFIRMED");
        booking.setActive(true);
        AllocationBooking saved = bookingRepo.save(booking);

        ClientApproval approval = new ClientApproval();
        approval.setBookingId(saved.getBookingId());
        approval.setClientId(workspace.getClientId());
        approval.setSpecId(specialistId);
        approval.setApprovedAt(Instant.now());
        ClientApproval savedApproval = approvalRepo.save(approval);

        AccessTravelGatewayAdapter.GatewayEvent permit = accessTravelGateway.issueTravelAndSiteAccess(specialistId, saved.getBookingId());

        return Map.of(
                "booking", saved,
                "clientApproval", savedApproval,
                "gatewayEvent", permit
        );
    }

    @Override
    @Transactional
    public synchronized Map<String, Object> substituteSpecialist(UUID bookingId, UUID newSpecialistId) {
        AllocationBooking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new DomainRuleException("BR-06", HttpStatus.NOT_FOUND, "BookingNotFoundException."));
        SpecialistProfile newSpec = specialistRepo.findById(newSpecialistId)
                .orElseThrow(() -> new DomainRuleException("BR-06", HttpStatus.NOT_FOUND, "Replacement SpecialistProfile not found."));

        // Check UC-09, BR-05, BR-04 for the replacement specialist
        Map<String, Object> auth = identityBarrierMgr.resolveAuthorityPrecedence(newSpec.getIdentityId(), booking.getProjectId());
        if ("DENIED".equals(auth.get("decision"))) {
            throw new DomainRuleException(String.valueOf(auth.get("ruleApplied")), HttpStatus.FORBIDDEN,
                    String.valueOf(auth.get("reason")));
        }
        validateCertCoverage(newSpecialistId, booking.getSlotStart(), booking.getSlotEnd(), booking.getRequiredCertCodes());
        checkNoOverlap(newSpecialistId, booking.getSlotStart(), booking.getSlotEnd(), bookingId);

        UUID oldSpecId = booking.getSpecialistId();

        // BR-06: Invalidate all prior ClientApprovals for this booking
        List<ClientApproval> approvals = approvalRepo.findByBookingId(bookingId);
        Instant revokedNow = Instant.now();
        for (ClientApproval a : approvals) {
            if (a.getRevokedAt() == null) {
                a.setRevokedAt(revokedNow);
                approvalRepo.save(a);
            }
        }

        // Update booking status to PendingClientApproval
        booking.setSpecialistId(newSpecialistId);
        booking.setBookingStatus("PENDING_CLIENT_APPROVAL");
        AllocationBooking updated = bookingRepo.save(booking);

        // Cascading revocation to external Access & Travel Gateway
        AccessTravelGatewayAdapter.GatewayEvent revocationReceipt =
                accessTravelGateway.revokeTravelAndSiteAccess(oldSpecId, bookingId);

        return Map.of(
                "booking", updated,
                "previousSpecialistId", oldSpecId,
                "requiresNewClientSignOff", true,
                "revocationReceipt", revocationReceipt
        );
    }

    @Override
    public List<Map<String, Object>> listSpecialistsWithCerts() {
        return specialistRepo.findAll().stream().map(s -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("specialistId", s.getSpecialistId());
            m.put("identityId", s.getIdentityId());
            m.put("fullName", s.getFullName());
            m.put("homeOffice", s.getHomeOffice());
            m.put("skills", s.getSkills());
            m.put("certifications", certRepo.findBySpecialistId(s.getSpecialistId()));
            return m;
        }).toList();
    }

    @Override
    public List<Map<String, Object>> listBookingsWithApprovals() {
        return bookingRepo.findAll().stream().map(b -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("booking", b);
            m.put("approvals", approvalRepo.findByBookingId(b.getBookingId()));
            return m;
        }).toList();
    }
}
