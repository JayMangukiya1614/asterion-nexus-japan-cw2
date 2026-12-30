package uk.ac.uwl.asterion.nexus.adapters;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/** Tier 4 Hexagonal Adapter: Deterministic Access & Travel Gateway Simulator (UC-03, BR-06) */
@Component
public class AccessTravelGatewayAdapter {

    public record GatewayEvent(UUID eventId, String action, UUID specialistId, UUID bookingId, String sitePermitCode, Instant timestamp) {}

    private final List<GatewayEvent> auditLog = new CopyOnWriteArrayList<>();

    public GatewayEvent issueTravelAndSiteAccess(UUID specialistId, UUID bookingId) {
        GatewayEvent ev = new GatewayEvent(
                UUID.randomUUID(),
                "SITE_PERMIT_ISSUED",
                specialistId,
                bookingId,
                "JP-PERMIT-" + bookingId.toString().substring(0, 6).toUpperCase(),
                Instant.now()
        );
        auditLog.add(0, ev);
        return ev;
    }

    public GatewayEvent revokeTravelAndSiteAccess(UUID oldSpecialistId, UUID bookingId) {
        GatewayEvent ev = new GatewayEvent(
                UUID.randomUUID(),
                "REVOKED_ON_SUBSTITUTION",
                oldSpecialistId,
                bookingId,
                "JP-REVOKED-" + bookingId.toString().substring(0, 6).toUpperCase(),
                Instant.now()
        );
        auditLog.add(0, ev);
        return ev;
    }

    public List<GatewayEvent> getAuditLog() {
        return List.copyOf(auditLog);
    }
}
