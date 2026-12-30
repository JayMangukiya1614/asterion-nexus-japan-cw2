package uk.ac.uwl.asterion.nexus;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import uk.ac.uwl.asterion.nexus.adapters.CorporateFeedAdapter;
import uk.ac.uwl.asterion.nexus.common.DomainRuleException;
import uk.ac.uwl.asterion.nexus.config.JapanDataSeeder;
import uk.ac.uwl.asterion.nexus.fieldevidence.service.IInspectionEvidenceMgr;
import uk.ac.uwl.asterion.nexus.governanceanalytics.service.IMetricsLedgerMgr;
import uk.ac.uwl.asterion.nexus.identityandbarriers.domain.SourceSys;
import uk.ac.uwl.asterion.nexus.identityandbarriers.service.IIdentityBarrierMgr;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.domain.ReviewState;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.repo.AssetVersionRepo;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.service.IKnowledgeAssetMgr;
import uk.ac.uwl.asterion.nexus.specialistallocation.service.ISpecialistBookingMgr;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BusinessRulesIntegrationTest {

    @Autowired IKnowledgeAssetMgr knowledgeMgr;
    @Autowired ISpecialistBookingMgr bookingMgr;
    @Autowired IInspectionEvidenceMgr evidenceMgr;
    @Autowired IIdentityBarrierMgr identityMgr;
    @Autowired IMetricsLedgerMgr metricsMgr;
    @Autowired CorporateFeedAdapter feedAdapter;
    @Autowired AssetVersionRepo versionRepo;

    @Test
    void br02_selfReviewBlockedBySeparationOfDuties() {
        UUID draftId = UUID.fromString("66666666-6666-6666-6666-666666666602");
        String hash = versionRepo.findById(draftId).orElseThrow().getContentHash();
        DomainRuleException ex = assertThrows(DomainRuleException.class, () ->
                knowledgeMgr.submitIndependentReview(draftId, JapanDataSeeder.ID_STEWARD, hash, ReviewState.APPROVED, "Self approval attempt")
        );
        assertEquals("BR-02", ex.getRuleCode());
    }

    @Test
    void br05_certExpiringBeforeSlotEndRejectedWith422() {
        UUID partnerSpecId = UUID.fromString("77777777-7777-7777-7777-777777777702");
        Instant start = Instant.now().plus(5, ChronoUnit.DAYS);
        Instant end = Instant.now().plus(6, ChronoUnit.DAYS);
        DomainRuleException ex = assertThrows(DomainRuleException.class, () ->
                bookingMgr.requestAllocation(JapanDataSeeder.PROJ_TOKYO_METRO, partnerSpecId, start, end, Set.of("JIS-NDT-L3"))
        );
        assertEquals("BR-05", ex.getRuleCode());
        assertEquals(422, ex.getStatus().value());
    }

    @Test
    void br09_idempotentOfflineSyncReturnsCached200WithoutDuplicate() {
        UUID idempKey = UUID.randomUUID();
        UUID ver1 = UUID.fromString("66666666-6666-6666-6666-666666666601");

        Map<String, Object> first = evidenceMgr.submitSignedInspection(
                JapanDataSeeder.PROJ_TOKYO_METRO, JapanDataSeeder.ID_FIELD_ENG, ver1,
                "Pier 18 ultrasonic pass", "Tokyo Pier 18", "K. Sato", "sig-base64", Instant.now(), idempKey);
        Map<String, Object> retry = evidenceMgr.submitSignedInspection(
                JapanDataSeeder.PROJ_TOKYO_METRO, JapanDataSeeder.ID_FIELD_ENG, ver1,
                "Pier 18 ultrasonic pass", "Tokyo Pier 18", "K. Sato", "sig-base64", Instant.now(), idempKey);

        assertFalse((Boolean) first.get("idempotentReplay"));
        assertTrue((Boolean) retry.get("idempotentReplay"));
        assertEquals(200, retry.get("httpStatus"));
        assertEquals(first.get("inspectionId"), retry.get("inspectionId"));
    }

    @Test
    void br10_and_br11_authorityPrecedenceAndRestrictedOutageFailClosed() {
        // BR-11 Outage fail-closed on RESTRICTED workspace
        feedAdapter.setFeedOutageSimulated(true);
        Map<String, Object> outageDecision = identityMgr.resolveAuthorityPrecedence(
                JapanDataSeeder.ID_FIELD_ENG, JapanDataSeeder.PROJ_FUJI_RESTRICTED);
        assertEquals("DENIED", outageDecision.get("decision"));
        assertEquals("BR-11", outageDecision.get("ruleApplied"));
        feedAdapter.setFeedOutageSimulated(false);

        // BR-10 Client revocation overrides active HR & Project feeds
        feedAdapter.updateFeedStatus(JapanDataSeeder.ID_FIELD_ENG, SourceSys.CLIENT_AUTH, false);
        Map<String, Object> revoked = identityMgr.resolveAuthorityPrecedence(
                JapanDataSeeder.ID_FIELD_ENG, JapanDataSeeder.PROJ_TOKYO_METRO);
        assertEquals("DENIED", revoked.get("decision"));
        assertEquals("BR-10", revoked.get("ruleApplied"));
        // Restore active state
        feedAdapter.updateFeedStatus(JapanDataSeeder.ID_FIELD_ENG, SourceSys.CLIENT_AUTH, true);
    }

    @Test
    @SuppressWarnings("unchecked")
    void br12_kAnonymitySuppressesSmallCohortAndBlocksSingleClientSlice() {
        assertThrows(DomainRuleException.class, () ->
                metricsMgr.generateGovernanceReport("ALL", 5, true));

        Map<String, Object> report = metricsMgr.generateGovernanceReport("ALL", 5, false);
        List<Map<String, Object>> snapshots = (List<Map<String, Object>>) report.get("snapshots");
        boolean northSuppressed = snapshots.stream()
                .filter(s -> String.valueOf(s.get("regionCode")).contains("JP-NORTH"))
                .findFirst().map(s -> (Boolean) s.get("suppressed")).orElse(false);
        assertTrue(northSuppressed);
    }
}
