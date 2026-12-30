package uk.ac.uwl.asterion.nexus.identityandbarriers.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import uk.ac.uwl.asterion.nexus.adapters.CorporateFeedAdapter;
import uk.ac.uwl.asterion.nexus.common.DomainRuleException;
import uk.ac.uwl.asterion.nexus.identityandbarriers.domain.*;
import uk.ac.uwl.asterion.nexus.identityandbarriers.repo.*;

import java.time.Instant;
import java.util.*;

/** Tier 3 Core Business Component: IdentityBarrierComponent (BR-07, BR-10, BR-11) */
@Service
public class IdentityBarrierComponent implements IIdentityBarrierMgr {

    private final CanonicalIdentityRepo identityRepo;
    private final ExternalIdMapRepo externalIdMapRepo;
    private final ProjectWorkspaceRepo workspaceRepo;
    private final EthicalWallRuleRepo wallRuleRepo;
    private final CorporateFeedAdapter feedAdapter;

    public IdentityBarrierComponent(CanonicalIdentityRepo identityRepo,
                                    ExternalIdMapRepo externalIdMapRepo,
                                    ProjectWorkspaceRepo workspaceRepo,
                                    EthicalWallRuleRepo wallRuleRepo,
                                    CorporateFeedAdapter feedAdapter) {
        this.identityRepo = identityRepo;
        this.externalIdMapRepo = externalIdMapRepo;
        this.workspaceRepo = workspaceRepo;
        this.wallRuleRepo = wallRuleRepo;
        this.feedAdapter = feedAdapter;
    }

    @Override
    public CanonicalIdentity resolveCanonicalIdentity(SourceSys source, String externalId) {
        ExternalIdMap mapping = externalIdMapRepo.findBySourceAndExternalId(source, externalId)
                .orElseThrow(() -> new DomainRuleException("BR-10", HttpStatus.NOT_FOUND, "IdentityUnmappedException: External ID not mapped."));
        return identityRepo.findById(mapping.getIdentityId())
                .orElseThrow(() -> new DomainRuleException("BR-10", HttpStatus.NOT_FOUND, "CanonicalIdentity not found."));
    }

    @Override
    public Map<String, Object> resolveAuthorityPrecedence(UUID identityId, UUID projectId) {
        CanonicalIdentity identity = identityRepo.findById(identityId)
                .orElseThrow(() -> new DomainRuleException("BR-10", HttpStatus.NOT_FOUND, "CanonicalIdentity not found."));
        ProjectWorkspace workspace = workspaceRepo.findById(projectId)
                .orElseThrow(() -> new DomainRuleException("BR-07", HttpStatus.NOT_FOUND, "ProjectWorkspace not found."));

        // BR-11: Risk-Tiered Degraded Operation during External Feed Outage
        if (feedAdapter.isFeedOutageSimulated()) {
            if (workspace.getTier() == ConfidTier.RESTRICTED) {
                return Map.of(
                        "decision", "DENIED",
                        "authState", AuthState.DENIED_FAIL_CLOSED,
                        "ruleApplied", "BR-11",
                        "reason", "OutageFailClosedException: External feeds unreachable; RESTRICTED workspaces fail closed.",
                        "displayTitle", workspace.getMaskedTitle()
                );
            }
            boolean withinTtl = identity.getTtlExpires() != null && Instant.now().isBefore(identity.getTtlExpires());
            if (!withinTtl) {
                return Map.of(
                        "decision", "DENIED",
                        "authState", AuthState.DENIED_FAIL_CLOSED,
                        "ruleApplied", "BR-11",
                        "reason", "Cached 24h TTL expired during external corporate feed outage.",
                        "displayTitle", workspace.getProjectTitle()
                );
            }
        }

        // BR-10: Strict Authority Precedence: Security/Client Revocation > HR Termination > Project Membership
        List<ExternalIdMap> feeds = externalIdMapRepo.findByIdentityId(identityId);
        boolean securityOrClientRevoked = feeds.stream().anyMatch(f ->
                (f.getSource() == SourceSys.SECURITY || f.getSource() == SourceSys.CLIENT_AUTH) && !f.isActiveFlag());
        if (securityOrClientRevoked) {
            identity.setStatus(AuthState.REVOKED);
            identity.setPrecedence(1);
            identityRepo.save(identity);
            return Map.of(
                    "decision", "DENIED",
                    "authState", AuthState.REVOKED,
                    "ruleApplied", "BR-10",
                    "reason", "Security/Client Revocation overrides active HR and Project feeds (Precedence Level 1).",
                    "displayTitle", workspace.getTier() == ConfidTier.RESTRICTED ? workspace.getMaskedTitle() : workspace.getProjectTitle()
            );
        }

        boolean hrTerminated = feeds.stream().anyMatch(f -> f.getSource() == SourceSys.HR && !f.isActiveFlag());
        if (hrTerminated) {
            identity.setStatus(AuthState.SUSPENDED);
            identity.setPrecedence(2);
            identityRepo.save(identity);
            return Map.of(
                    "decision", "DENIED",
                    "authState", AuthState.SUSPENDED,
                    "ruleApplied", "BR-10",
                    "reason", "HR Termination overrides active Project Membership (Precedence Level 2).",
                    "displayTitle", workspace.getMaskedTitle()
            );
        }

        // BR-07: Ethical Wall & Metadata Masking for Partner Engineers on RESTRICTED workspaces
        List<EthicalWallRule> walls = wallRuleRepo.findByProjectId(projectId);
        boolean isPartner = "PARTNER_ENGINEER".equalsIgnoreCase(identity.getPrimaryRole());
        if (workspace.getTier() == ConfidTier.RESTRICTED && isPartner && !walls.isEmpty()) {
            return Map.of(
                    "decision", "ALLOWED_MASKED",
                    "authState", AuthState.ALLOWED_MASKED,
                    "ruleApplied", "BR-07",
                    "reason", "EthicalWallRule active: Restricted metadata masked as '[Restricted Engagement]' and derivative exports blocked (noDeriv=true).",
                    "displayTitle", workspace.getMaskedTitle(),
                    "noDeriv", true
            );
        }

        identity.setStatus(AuthState.AUTHORIZED);
        identity.setPrecedence(3);
        identityRepo.save(identity);
        return Map.of(
                "decision", "ALLOWED",
                "authState", AuthState.AUTHORIZED,
                "ruleApplied", feedAdapter.isFeedOutageSimulated() ? "BR-11 (24h TTL Cached Read)" : "BR-10",
                "reason", "Identity verified across HR, Client Authority, and Ethical Walls.",
                "displayTitle", workspace.getProjectTitle(),
                "noDeriv", workspace.getTier() == ConfidTier.RESTRICTED
        );
    }

    @Override
    public List<Map<String, Object>> listWorkspacesForViewer(UUID viewerIdentityId) {
        CanonicalIdentity viewer = viewerIdentityId != null ? identityRepo.findById(viewerIdentityId).orElse(null) : null;
        boolean isPartner = viewer != null && "PARTNER_ENGINEER".equalsIgnoreCase(viewer.getPrimaryRole());

        return workspaceRepo.findAll().stream().map(w -> {
            Map<String, Object> dto = new LinkedHashMap<>();
            boolean mask = isPartner && w.getTier() == ConfidTier.RESTRICTED;
            dto.put("projectId", w.getProjectId());
            dto.put("displayTitle", mask ? w.getMaskedTitle() : w.getProjectTitle());
            dto.put("siteLocation", mask ? "Japan (Location Masked)" : w.getSiteLocation());
            dto.put("tier", w.getTier());
            dto.put("clientName", mask ? "[Restricted Client]" : w.getClientName());
            dto.put("masked", mask);
            dto.put("ethicalWalls", wallRuleRepo.findByProjectId(w.getProjectId()));
            return dto;
        }).toList();
    }

    @Override
    public List<Map<String, Object>> listAllIdentitiesWithFeeds() {
        return identityRepo.findAll().stream().map(id -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("identityId", id.getIdentityId());
            m.put("fullName", id.getFullName());
            m.put("primaryRole", id.getPrimaryRole());
            m.put("homeOffice", id.getHomeOffice());
            m.put("status", id.getStatus());
            m.put("precedence", id.getPrecedence());
            m.put("ttlExpires", id.getTtlExpires());
            m.put("externalFeeds", externalIdMapRepo.findByIdentityId(id.getIdentityId()));
            return m;
        }).toList();
    }
}
