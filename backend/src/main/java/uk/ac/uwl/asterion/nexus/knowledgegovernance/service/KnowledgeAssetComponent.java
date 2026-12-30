package uk.ac.uwl.asterion.nexus.knowledgegovernance.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.uwl.asterion.nexus.common.DomainRuleException;
import uk.ac.uwl.asterion.nexus.common.HashUtil;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.domain.*;
import uk.ac.uwl.asterion.nexus.knowledgegovernance.repo.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/** Tier 3 Core Business Component: KnowledgeAssetComponent (BR-01, BR-02, BR-03) */
@Service
public class KnowledgeAssetComponent implements IKnowledgeAssetMgr {

    private final KnowledgeAssetRepo assetRepo;
    private final AssetVersionRepo versionRepo;
    private final SectionBlockRepo sectionRepo;
    private final ReviewSignOffRepo reviewRepo;

    public KnowledgeAssetComponent(KnowledgeAssetRepo assetRepo,
                                   AssetVersionRepo versionRepo,
                                   SectionBlockRepo sectionRepo,
                                   ReviewSignOffRepo reviewRepo) {
        this.assetRepo = assetRepo;
        this.versionRepo = versionRepo;
        this.sectionRepo = sectionRepo;
        this.reviewRepo = reviewRepo;
    }

    @Override
    @Transactional
    public AssetVersion createDraftVersion(UUID assetId, String versionLabel, String locale, UUID authorId,
                                           List<SectionBlock> sections, UUID parentVersionId) {
        KnowledgeAsset asset = assetRepo.findById(assetId)
                .orElseThrow(() -> new DomainRuleException("BR-01", HttpStatus.NOT_FOUND, "KnowledgeAsset not found."));

        // BR-03: Block withdrawn IP blocks from entering new versions
        for (SectionBlock block : sections) {
            if (block.getIpStatus() == IPStatus.WITHDRAWN) {
                throw new DomainRuleException("BR-03", HttpStatus.UNPROCESSABLE_ENTITY,
                        "WithdrawnIPException: Block '" + block.getSectionTitle() + "' has WITHDRAWN IP status and cannot enter a new version.");
            }
        }

        String canonicalPayload = sections.stream()
                .map(s -> s.getSectionTitle() + "|" + s.getBodyContent() + "|" + s.getIpOwnerId() + "|" + s.getVariantScope())
                .collect(Collectors.joining("||"));

        AssetVersion version = new AssetVersion();
        version.setAssetId(asset.getAssetId());
        version.setVersionLabel(versionLabel);
        version.setLocale(locale != null ? locale : "en-JP");
        version.setParentVersionId(parentVersionId);
        version.setContentHash(HashUtil.sha256(canonicalPayload));
        version.setImmutable(false);
        version.getContributors().add(authorId);

        AssetVersion saved = versionRepo.save(version);
        for (SectionBlock block : sections) {
            block.setSectionId(UUID.randomUUID());
            block.setVersionId(saved.getVersionId());
            sectionRepo.save(block);
        }
        asset.setStatus(AssetStatus.IN_REVIEW);
        assetRepo.save(asset);
        return saved;
    }

    @Override
    @Transactional
    public ReviewSignOff submitIndependentReview(UUID versionId, UUID reviewerId, String targetHash,
                                                 ReviewState outcome, String comments) {
        AssetVersion version = versionRepo.findById(versionId)
                .orElseThrow(() -> new DomainRuleException("BR-02", HttpStatus.NOT_FOUND, "AssetVersion not found."));

        // BR-02: Separation of Duties
        if (version.getContributors().contains(reviewerId)) {
            throw new DomainRuleException("BR-02", HttpStatus.FORBIDDEN,
                    "SoDViolationException: Draft contributor cannot review or approve their own submission.");
        }

        // BR-02: Single-Copy Lock (exact SHA-256 contentHash match)
        if (!version.getContentHash().equals(targetHash)) {
            throw new DomainRuleException("BR-02", HttpStatus.CONFLICT,
                    "HashMismatchException: Reviewer targetHash does not match locked draft contentHash.");
        }

        ReviewSignOff review = new ReviewSignOff();
        review.setVersionId(versionId);
        review.setReviewerId(reviewerId);
        review.setTargetHash(targetHash);
        review.setOutcome(outcome);
        review.setComments(comments);
        review.setReviewedAt(Instant.now());
        return reviewRepo.save(review);
    }

    @Override
    @Transactional
    public AssetVersion publishImmutableVersion(UUID versionId) {
        AssetVersion version = versionRepo.findById(versionId)
                .orElseThrow(() -> new DomainRuleException("BR-01", HttpStatus.NOT_FOUND, "AssetVersion not found."));

        if (version.isImmutable()) {
            throw new DomainRuleException("BR-01", HttpStatus.CONFLICT,
                    "ImmutableVersionException: Published AssetVersion cannot be edited or re-published in place.");
        }

        // BR-03: Re-verify no section was withdrawn before publication
        List<SectionBlock> sections = sectionRepo.findByVersionId(versionId);
        boolean hasWithdrawn = sections.stream().anyMatch(s -> s.getIpStatus() == IPStatus.WITHDRAWN);
        if (hasWithdrawn) {
            throw new DomainRuleException("BR-03", HttpStatus.UNPROCESSABLE_ENTITY,
                    "WithdrawnIPException: Cannot publish version containing a WITHDRAWN IP section block.");
        }

        // BR-02: Require at least one independent APPROVED sign-off matching exact contentHash
        List<ReviewSignOff> reviews = reviewRepo.findByVersionId(versionId);
        boolean hasValidApproval = reviews.stream().anyMatch(r ->
                r.getOutcome() == ReviewState.APPROVED
                        && version.getContentHash().equals(r.getTargetHash())
                        && !version.getContributors().contains(r.getReviewerId()));

        if (!hasValidApproval) {
            throw new DomainRuleException("BR-02", HttpStatus.PRECONDITION_FAILED,
                    "IndependentReviewRequired: At least one independent APPROVED review matching exact contentHash is required before publication.");
        }

        version.setImmutable(true);
        version.setPublishedAt(Instant.now());
        AssetVersion published = versionRepo.save(version);

        KnowledgeAsset asset = assetRepo.findById(version.getAssetId()).orElseThrow();
        asset.setStatus(AssetStatus.PUBLISHED);
        assetRepo.save(asset);
        return published;
    }

    @Override
    @Transactional
    public SectionBlock markSectionWithdrawn(UUID sectionId, UUID requesterOrgId, String reason) {
        SectionBlock block = sectionRepo.findById(sectionId)
                .orElseThrow(() -> new DomainRuleException("BR-03", HttpStatus.NOT_FOUND, "SectionBlock not found."));

        if (!block.getIpOwnerId().equals(requesterOrgId)) {
            throw new DomainRuleException("BR-03", HttpStatus.FORBIDDEN,
                    "NonOwnerWithdrawalDenied: Only the declared IP owner may withdraw this partner SectionBlock.");
        }

        // Non-destructive withdrawal: preserves historical wording for sealed inspections
        block.setIpStatus(IPStatus.WITHDRAWN);
        block.setWithdrawnAt(Instant.now());
        return sectionRepo.save(block);
    }

    @Override
    public AssetVersion getVersionAtTimestamp(UUID assetId, Instant timestamp) {
        return versionRepo.findByAssetIdOrderByPublishedAtDesc(assetId).stream()
                .filter(v -> v.isImmutable() && v.getPublishedAt() != null && !v.getPublishedAt().isAfter(timestamp))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Map<String, Object>> listAllAssetsWithVersions() {
        List<KnowledgeAsset> assets = assetRepo.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (KnowledgeAsset asset : assets) {
            List<AssetVersion> versions = versionRepo.findByAssetIdOrderByPublishedAtDesc(asset.getAssetId());
            List<Map<String, Object>> verDtos = new ArrayList<>();
            for (AssetVersion v : versions) {
                Map<String, Object> vm = new LinkedHashMap<>();
                vm.put("versionId", v.getVersionId());
                vm.put("versionLabel", v.getVersionLabel());
                vm.put("contentHash", v.getContentHash());
                vm.put("publishedAt", v.getPublishedAt());
                vm.put("isImmutable", v.isImmutable());
                vm.put("locale", v.getLocale());
                vm.put("parentVersionId", v.getParentVersionId());
                vm.put("contributors", v.getContributors());
                vm.put("sections", sectionRepo.findByVersionId(v.getVersionId()));
                vm.put("reviews", reviewRepo.findByVersionId(v.getVersionId()));
                verDtos.add(vm);
            }
            Map<String, Object> am = new LinkedHashMap<>();
            am.put("assetId", asset.getAssetId());
            am.put("title", asset.getTitle());
            am.put("canonicalRef", asset.getCanonicalRef());
            am.put("status", asset.getStatus());
            am.put("regionScope", asset.getRegionScope());
            am.put("versions", verDtos);
            result.add(am);
        }
        return result;
    }
}
