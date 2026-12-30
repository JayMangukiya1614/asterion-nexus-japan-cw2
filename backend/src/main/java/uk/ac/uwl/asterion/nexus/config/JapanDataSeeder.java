package uk.ac.uwl.asterion.nexus.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import uk.ac.uwl.asterion.nexus.adapters.AccessTravelGatewayAdapter;
import uk.ac.uwl.asterion.nexus.common.HashUtil;
import uk.ac.uwl.asterion.nexus.fieldevidence.domain.*;
import uk.ac.uwl.asterion.nexus.fieldevidence.repo.*;
import uk.ac.uwl.asterion.nexus.governanceanalytics.domain.*;
import uk.ac.uwl.asterion.nexus.governanceanalytics.repo.*;
import uk.ac.uwl.asterion.nexus.identityandbarriers.domain.*;
import uk.ac.uwl.asterion.nexus.identityandbarriers.repo.*;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.domain.*;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.repo.*;
import uk.ac.uwl.asterion.nexus.specialistallocation.domain.*;
import uk.ac.uwl.asterion.nexus.specialistallocation.repo.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;

/** Seeds deterministic Asterion Nexus — Japan Operations dataset across all 5 packages. */
@Component
public class JapanDataSeeder implements CommandLineRunner {

    public static final UUID ID_STEWARD = UUID.fromString("11111111-1111-1111-1111-111111111101");
    public static final UUID ID_REGIONAL_LEAD = UUID.fromString("11111111-1111-1111-1111-111111111102");
    public static final UUID ID_PM = UUID.fromString("11111111-1111-1111-1111-111111111103");
    public static final UUID ID_FIELD_ENG = UUID.fromString("11111111-1111-1111-1111-111111111104");
    public static final UUID ID_PARTNER_ENG = UUID.fromString("11111111-1111-1111-1111-111111111105");
    public static final UUID ID_SECURITY = UUID.fromString("11111111-1111-1111-1111-111111111106");
    public static final UUID ID_DIRECTOR = UUID.fromString("11111111-1111-1111-1111-111111111107");

    public static final UUID ORG_ASTERION_JP = UUID.fromString("22222222-2222-2222-2222-222222222201");
    public static final UUID ORG_KANSAI_PARTNER = UUID.fromString("22222222-2222-2222-2222-222222222202");

    public static final UUID PROJ_TOKYO_METRO = UUID.fromString("33333333-3333-3333-3333-333333333301");
    public static final UUID PROJ_FUJI_RESTRICTED = UUID.fromString("33333333-3333-3333-3333-333333333302");
    public static final UUID PROJ_OSAKA_WIND = UUID.fromString("33333333-3333-3333-3333-333333333303");

    private final CanonicalIdentityRepo identityRepo;
    private final ExternalIdMapRepo externalIdMapRepo;
    private final ProjectWorkspaceRepo workspaceRepo;
    private final EthicalWallRuleRepo wallRuleRepo;
    private final KnowledgeAssetRepo assetRepo;
    private final AssetVersionRepo versionRepo;
    private final SectionBlockRepo sectionRepo;
    private final ReviewSignOffRepo reviewRepo;
    private final SpecialistProfileRepo specialistRepo;
    private final CertificationRecordRepo certRepo;
    private final AllocationBookingRepo bookingRepo;
    private final ClientApprovalRepo approvalRepo;
    private final InspectionEvidenceRepo evidenceRepo;
    private final SignedSnapshotRepo snapshotRepo;
    private final ExceptionAuthRepo exceptionRepo;
    private final MetricSnapshotRepo metricSnapshotRepo;
    private final LineageMetricRepo lineageRepo;
    private final AccessTravelGatewayAdapter gatewayAdapter;

    public JapanDataSeeder(CanonicalIdentityRepo identityRepo, ExternalIdMapRepo externalIdMapRepo,
                           ProjectWorkspaceRepo workspaceRepo, EthicalWallRuleRepo wallRuleRepo,
                           KnowledgeAssetRepo assetRepo, AssetVersionRepo versionRepo,
                           SectionBlockRepo sectionRepo, ReviewSignOffRepo reviewRepo,
                           SpecialistProfileRepo specialistRepo, CertificationRecordRepo certRepo,
                           AllocationBookingRepo bookingRepo, ClientApprovalRepo approvalRepo,
                           InspectionEvidenceRepo evidenceRepo, SignedSnapshotRepo snapshotRepo,
                           ExceptionAuthRepo exceptionRepo, MetricSnapshotRepo metricSnapshotRepo,
                           LineageMetricRepo lineageRepo, AccessTravelGatewayAdapter gatewayAdapter) {
        this.identityRepo = identityRepo;
        this.externalIdMapRepo = externalIdMapRepo;
        this.workspaceRepo = workspaceRepo;
        this.wallRuleRepo = wallRuleRepo;
        this.assetRepo = assetRepo;
        this.versionRepo = versionRepo;
        this.sectionRepo = sectionRepo;
        this.reviewRepo = reviewRepo;
        this.specialistRepo = specialistRepo;
        this.certRepo = certRepo;
        this.bookingRepo = bookingRepo;
        this.approvalRepo = approvalRepo;
        this.evidenceRepo = evidenceRepo;
        this.snapshotRepo = snapshotRepo;
        this.exceptionRepo = exceptionRepo;
        this.metricSnapshotRepo = metricSnapshotRepo;
        this.lineageRepo = lineageRepo;
        this.gatewayAdapter = gatewayAdapter;
    }

    @Override
    public void run(String... args) {
        if (identityRepo.count() > 0) return;

        // 1. Seed 7 CW1 Primary Actors as CanonicalIdentities (Japan Operations)
        seedIdentity(ID_STEWARD, "Haruka Sato (佐藤 遥)", "KNOWLEDGE_STEWARD", "Tokyo HQ (Minato-ku)", "EMP-JP-1001");
        seedIdentity(ID_REGIONAL_LEAD, "Kenji Takahashi (高橋 健二)", "REGIONAL_LEAD", "Tokyo HQ (JP-East)", "EMP-JP-1002");
        seedIdentity(ID_PM, "Yuki Watanabe (渡辺 由紀)", "PROJECT_MANAGER", "Osaka Kansai Hub", "EMP-JP-1003");
        seedIdentity(ID_FIELD_ENG, "Daiki Nakamura (中村 大樹)", "FIELD_ENGINEER", "Yokohama Maritime Yard", "EMP-JP-1004");
        seedIdentity(ID_PARTNER_ENG, "Ren Kobayashi (小林 蓮)", "PARTNER_ENGINEER", "Kansai NDT Partners KK", "PTR-KN-8801");
        seedIdentity(ID_SECURITY, "Aoi Yamamoto (山本 葵)", "SECURITY_OFFICER", "Tokyo HQ (SecOps)", "EMP-JP-1006");
        seedIdentity(ID_DIRECTOR, "Hiroshi Tanaka (田中 博)", "DIRECTOR", "Tokyo / Global Board", "EMP-JP-1007");

        // 2. Seed Japan Project Workspaces + Ethical Walls (BR-07)
        ProjectWorkspace w1 = new ProjectWorkspace();
        w1.setProjectId(PROJ_TOKYO_METRO);
        w1.setProjectTitle("Tokyo Metro Shinkansen Viaduct NDT Inspection");
        w1.setSiteLocation("Tokyo — Shinagawa Sector 4");
        w1.setTier(ConfidTier.STANDARD);
        w1.setMaskedTitle("[Standard Rail Engagement]");
        w1.setClientId(UUID.fromString("44444444-4444-4444-4444-444444444401"));
        w1.setClientName("East Japan Rail Infrastructure Corp");
        workspaceRepo.save(w1);

        ProjectWorkspace w2 = new ProjectWorkspace();
        w2.setProjectId(PROJ_FUJI_RESTRICTED);
        w2.setProjectTitle("Fuji Heavy High-Voltage Substation Shielding Audit");
        w2.setSiteLocation("Shizuoka — Mt. Fuji Corridor");
        w2.setTier(ConfidTier.RESTRICTED);
        w2.setMaskedTitle("[Restricted Engagement]");
        w2.setClientId(UUID.fromString("44444444-4444-4444-4444-444444444402"));
        w2.setClientName("Fuji Heavy Defence Grid KK");
        workspaceRepo.save(w2);

        ProjectWorkspace w3 = new ProjectWorkspace();
        w3.setProjectId(PROJ_OSAKA_WIND);
        w3.setProjectTitle("Osaka Bay Offshore Wind Turbine Foundation Check");
        w3.setSiteLocation("Osaka Bay — Berth 9");
        w3.setTier(ConfidTier.STANDARD);
        w3.setMaskedTitle("[Standard Offshore Engagement]");
        w3.setClientId(UUID.fromString("44444444-4444-4444-4444-444444444403"));
        w3.setClientName("Kansai Offshore Energy KK");
        workspaceRepo.save(w3);

        EthicalWallRule wall = new EthicalWallRule();
        wall.setProjectId(PROJ_FUJI_RESTRICTED);
        wall.setBlockedProjId(PROJ_OSAKA_WIND);
        wall.setMaskMeta(true);
        wall.setNoDeriv(true);
        wallRuleRepo.save(wall);

        // 3. Seed Knowledge Assets, Immutable Version, Section Blocks (Asterion + Partner IP) & ReviewSignOff
        UUID assetId1 = UUID.fromString("55555555-5555-5555-5555-555555555501");
        assetRepo.save(new KnowledgeAsset(assetId1,
                "Seismic Structural & Ultrasonic NDT Procedure (JIS-Z-3060)",
                "AST-JP-NDT-001", AssetStatus.PUBLISHED, "JP-EAST / JP-WEST"));

        UUID ver1Id = UUID.fromString("66666666-6666-6666-6666-666666666601");
        String hash1 = HashUtil.sha256("AST-JP-NDT-001-v1.0-IMMUTABLE");
        AssetVersion v1 = new AssetVersion();
        v1.setVersionId(ver1Id);
        v1.setAssetId(assetId1);
        v1.setVersionLabel("v1.0-JP-Canonical");
        v1.setContentHash(hash1);
        v1.setPublishedAt(Instant.now().minus(10, ChronoUnit.DAYS));
        v1.setImmutable(true);
        v1.setLocale("ja-JP / en-JP");
        v1.getContributors().add(ID_STEWARD);
        versionRepo.save(v1);

        SectionBlock sb1 = new SectionBlock();
        sb1.setVersionId(ver1Id);
        sb1.setSectionTitle("1. Seismic Anchor Bolt Torque & JIS Compliance");
        sb1.setBodyContent("Verify M24 anchor torque to 420 Nm per JIS B 1083 before ultrasonic weld scan.");
        sb1.setIpOwnerId(ORG_ASTERION_JP);
        sb1.setIpOwnerName("Asterion Global (Japan)");
        sb1.setIpStatus(IPStatus.ACTIVE);
        sb1.setVariantScope("CANONICAL");
        sectionRepo.save(sb1);

        SectionBlock sb2 = new SectionBlock();
        sb2.setVersionId(ver1Id);
        sb2.setSectionTitle("2. Phased-Array Ultrasonic Calibration Curve (Partner IP)");
        sb2.setBodyContent("Apply Kansai NDT dual-probe 5MHz calibration curve across welded viaduct flanges.");
        sb2.setIpOwnerId(ORG_KANSAI_PARTNER);
        sb2.setIpOwnerName("Kansai NDT Partners KK");
        sb2.setIpStatus(IPStatus.ACTIVE);
        sb2.setVariantScope("JP-KANSAI-PARTNER");
        sectionRepo.save(sb2);

        ReviewSignOff rev1 = new ReviewSignOff();
        rev1.setVersionId(ver1Id);
        rev1.setReviewerId(ID_REGIONAL_LEAD);
        rev1.setTargetHash(hash1);
        rev1.setOutcome(ReviewState.APPROVED);
        rev1.setComments("Verified against MLIT Japan seismic standard and single-copy hash.");
        reviewRepo.save(rev1);

        // Seed a Draft v1.1 ready to demonstrate SoD & Peer Review (UC-07)
        UUID verDraftId = UUID.fromString("66666666-6666-6666-6666-666666666602");
        String hashDraft = HashUtil.sha256("AST-JP-NDT-001-v1.1-TOKYO-VARIANT");
        AssetVersion vDraft = new AssetVersion();
        vDraft.setVersionId(verDraftId);
        vDraft.setAssetId(assetId1);
        vDraft.setVersionLabel("v1.1-Tokyo-ColdWeather-Draft");
        vDraft.setContentHash(hashDraft);
        vDraft.setImmutable(false);
        vDraft.setParentVersionId(ver1Id);
        vDraft.setLocale("ja-JP");
        vDraft.getContributors().add(ID_STEWARD);
        versionRepo.save(vDraft);

        SectionBlock sbDraft = new SectionBlock();
        sbDraft.setVersionId(verDraftId);
        sbDraft.setSectionTitle("1. Cold-Weather Couplant Adjustment (Hokkaido / Tohoku)");
        sbDraft.setBodyContent("Switch to glycol-stabilized ultrasonic couplant when ambient steel temperature drops below 2C.");
        sbDraft.setIpOwnerId(ORG_ASTERION_JP);
        sbDraft.setIpOwnerName("Asterion Global (Japan)");
        sbDraft.setIpStatus(IPStatus.ACTIVE);
        sbDraft.setVariantScope("JP-NORTH-VARIANT");
        sectionRepo.save(sbDraft);

        // 4. Seed Specialists & Windowed Certifications (BR-04, BR-05)
        UUID spec1Id = UUID.fromString("77777777-7777-7777-7777-777777777701");
        SpecialistProfile sp1 = new SpecialistProfile();
        sp1.setSpecialistId(spec1Id);
        sp1.setIdentityId(ID_FIELD_ENG);
        sp1.setFullName("Daiki Nakamura (Yokohama)");
        sp1.setHomeOffice("Yokohama Maritime Yard");
        sp1.setSkills(Set.of("JIS-NDT-L3", "SEISMIC-INSPECT", "HV-SAFETY"));
        specialistRepo.save(sp1);

        seedCert(spec1Id, "JIS-NDT-L3", "JSNDI Japan", LocalDate.now().minusMonths(12), LocalDate.now().plusMonths(18));
        seedCert(spec1Id, "HV-SAFETY", "METI Japan", LocalDate.now().minusMonths(6), LocalDate.now().plusDays(120));

        UUID spec2Id = UUID.fromString("77777777-7777-7777-7777-777777777702");
        SpecialistProfile sp2 = new SpecialistProfile();
        sp2.setSpecialistId(spec2Id);
        sp2.setIdentityId(ID_PARTNER_ENG);
        sp2.setFullName("Ren Kobayashi (Kansai Partner)");
        sp2.setHomeOffice("Osaka Kansai Hub");
        sp2.setSkills(Set.of("JIS-NDT-L3", "OFFSHORE-WIND"));
        specialistRepo.save(sp2);

        seedCert(spec2Id, "JIS-NDT-L3", "JSNDI Japan", LocalDate.now().minusMonths(12), LocalDate.now().plusDays(2)); // Expiring soon for BR-05 demo!
        seedCert(spec2Id, "OFFSHORE-WIND", "ClassNK Japan", LocalDate.now().minusMonths(6), LocalDate.now().plusMonths(10));

        UUID spec3Id = UUID.fromString("77777777-7777-7777-7777-777777777703");
        SpecialistProfile sp3 = new SpecialistProfile();
        sp3.setSpecialistId(spec3Id);
        sp3.setIdentityId(ID_REGIONAL_LEAD);
        sp3.setFullName("Kenji Takahashi (Tokyo HQ)");
        sp3.setHomeOffice("Tokyo HQ");
        sp3.setSkills(Set.of("JIS-NDT-L3", "SEISMIC-INSPECT", "HV-SAFETY", "OFFSHORE-WIND"));
        specialistRepo.save(sp3);

        seedCert(spec3Id, "JIS-NDT-L3", "JSNDI Japan", LocalDate.now().minusMonths(10), LocalDate.now().plusMonths(24));
        seedCert(spec3Id, "HV-SAFETY", "METI Japan", LocalDate.now().minusMonths(4), LocalDate.now().plusMonths(24));

        // Seed 1 Initial Confirmed Booking
        AllocationBooking b1 = new AllocationBooking();
        b1.setBookingId(UUID.fromString("88888888-8888-8888-8888-888888888801"));
        b1.setProjectId(PROJ_TOKYO_METRO);
        b1.setSpecialistId(spec1Id);
        b1.setSlotStart(Instant.now().plus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.HOURS));
        b1.setSlotEnd(Instant.now().plus(1, ChronoUnit.DAYS).plus(4, ChronoUnit.HOURS).truncatedTo(ChronoUnit.HOURS));
        b1.setRequiredCertCodes(Set.of("JIS-NDT-L3"));
        b1.setBookingStatus("CONFIRMED");
        b1.setActive(true);
        bookingRepo.save(b1);

        ClientApproval app1 = new ClientApproval();
        app1.setBookingId(b1.getBookingId());
        app1.setClientId(w1.getClientId());
        app1.setSpecId(spec1Id);
        approvalRepo.save(app1);
        gatewayAdapter.issueTravelAndSiteAccess(spec1Id, b1.getBookingId());

        // 5. Seed 1 Completed Sealed Field Inspection + Temp Exception (UC-04, UC-05, UC-08, UC-10)
        UUID insp1Id = UUID.fromString("99999999-9999-9999-9999-999999999901");
        InspectionEvidence ev1 = new InspectionEvidence();
        ev1.setInspectionId(insp1Id);
        ev1.setProjectId(PROJ_TOKYO_METRO);
        ev1.setEngineerId(ID_FIELD_ENG);
        ev1.setIdempotencyKey(UUID.fromString("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1"));
        ev1.setSyncState(SyncState.SEALED_CLEAN);
        evidenceRepo.save(ev1);

        SignedSnapshot snap1 = new SignedSnapshot();
        snap1.setInspectionId(insp1Id);
        snap1.setAssetVersionId(ver1Id);
        snap1.setUsedContentHash(hash1);
        snap1.setSiteLocation("Shinagawa Pier 14B, Tokyo");
        snap1.setObservations("All 16 seismic anchor bolts passed 420 Nm torque verification. Ultrasonic weld scan clean (0.0mm crack propagation).");
        snap1.setClientSignerName("Takeshi Mori (East Japan Rail Site Rep)");
        snap1.setClientSigHash(HashUtil.sha256("Takeshi Mori|Shinagawa Pier 14B|" + hash1));
        snap1.setSignedAt(Instant.now().minus(2, ChronoUnit.DAYS));
        snap1.setSealedAt(Instant.now().minus(2, ChronoUnit.DAYS).plus(15, ChronoUnit.MINUTES));
        snapshotRepo.save(snap1);

        ExceptionAuth ex1 = new ExceptionAuth();
        ex1.setInspectionId(insp1Id);
        ex1.setAuthoriserId(ID_PM);
        ex1.setExpiresAt(Instant.now().plus(5, ChronoUnit.DAYS));
        ex1.setRationale("Typhoon wind-gust window shifted scan sequence from Pier 12 to Pier 14B under Supervisor approval.");
        exceptionRepo.save(ex1);

        // 6. Seed Frozen Governance Analytics Snapshots (UC-06; BR-12 k >= 5 & small cohort suppression)
        MetricSnapshot msJpEast = new MetricSnapshot();
        msJpEast.setRegionCode("JP-EAST (Tokyo / Yokohama)");
        msJpEast.setPeriodEnd(LocalDate.of(2026, 12, 31));
        msJpEast.setMinCohortK(5);
        msJpEast.setCohortSize(14);
        msJpEast.setDerivedReuseRatePct(68.4);
        msJpEast.setAvgAllocationHours(3.2);
        msJpEast.setFrozenHash(HashUtil.sha256("JP-EAST-2026Q4-K14"));
        metricSnapshotRepo.save(msJpEast);

        LineageMetric lm1 = new LineageMetric();
        lm1.setReportId(msJpEast.getReportId());
        lm1.setSourceAssetId(assetId1);
        lm1.setAssetTitle("Seismic Structural & Ultrasonic NDT (JIS-Z-3060)");
        lm1.setCanonicalOverlapPct(72.5);
        lm1.setReuseClass(ReuseClass.DERIVED_REUSE);
        lm1.setRegionCode("JP-EAST");
        lineageRepo.save(lm1);

        MetricSnapshot msJpWest = new MetricSnapshot();
        msJpWest.setRegionCode("JP-WEST (Osaka / Nagoya)");
        msJpWest.setPeriodEnd(LocalDate.of(2026, 12, 31));
        msJpWest.setMinCohortK(5);
        msJpWest.setCohortSize(9);
        msJpWest.setDerivedReuseRatePct(54.0);
        msJpWest.setAvgAllocationHours(4.1);
        msJpWest.setFrozenHash(HashUtil.sha256("JP-WEST-2026Q4-K9"));
        metricSnapshotRepo.save(msJpWest);

        // Small cohort (n = 3 < 5) to demonstrate BR-12 k-anonymity suppression!
        MetricSnapshot msJpNorth = new MetricSnapshot();
        msJpNorth.setRegionCode("JP-NORTH (Hokkaido Defence Pilot)");
        msJpNorth.setPeriodEnd(LocalDate.of(2026, 12, 31));
        msJpNorth.setMinCohortK(5);
        msJpNorth.setCohortSize(3);
        msJpNorth.setDerivedReuseRatePct(81.0);
        msJpNorth.setAvgAllocationHours(2.5);
        msJpNorth.setFrozenHash(HashUtil.sha256("JP-NORTH-2026Q4-K3"));
        metricSnapshotRepo.save(msJpNorth);
    }

    private void seedIdentity(UUID id, String name, String role, String office, String extId) {
        CanonicalIdentity ci = new CanonicalIdentity();
        ci.setIdentityId(id);
        ci.setFullName(name);
        ci.setPrimaryRole(role);
        ci.setHomeOffice(office);
        ci.setStatus(AuthState.AUTHORIZED);
        ci.setLastSyncedAt(Instant.now());
        ci.setTtlExpires(Instant.now().plus(24, ChronoUnit.HOURS));
        identityRepo.save(ci);

        for (SourceSys sys : new SourceSys[]{SourceSys.HR, SourceSys.CORP_PROJECT, SourceSys.CLIENT_AUTH, SourceSys.SECURITY}) {
            ExternalIdMap map = new ExternalIdMap();
            map.setIdentityId(id);
            map.setSource(sys);
            map.setExternalId(sys.name() + "-" + extId);
            map.setOrgName(office);
            map.setActiveFlag(true);
            externalIdMapRepo.save(map);
        }
    }

    private void seedCert(UUID specId, String code, String body, LocalDate from, LocalDate to) {
        CertificationRecord c = new CertificationRecord();
        c.setSpecialistId(specId);
        c.setCertCode(code);
        c.setIssuingBody(body);
        c.setValidFrom(from);
        c.setValidTo(to);
        certRepo.save(c);
    }
}
