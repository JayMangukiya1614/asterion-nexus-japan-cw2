package uk.ac.uwl.asterion.nexus.knowledgegovernance.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** <<type>> ReviewSignOff — Hash-bound independent peer review record (BR-02). */
@Entity
@Table(name = "review_sign_off")
public class ReviewSignOff {
    @Id
    private UUID reviewId = UUID.randomUUID();

    @Column(nullable = false)
    private UUID versionId;

    @Column(nullable = false)
    private UUID reviewerId;

    @Column(nullable = false, length = 64)
    private String targetHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReviewState outcome;

    private String comments;

    @Column(nullable = false)
    private Instant reviewedAt = Instant.now();

    public ReviewSignOff() {}

    public UUID getReviewId() { return reviewId; }
    public void setReviewId(UUID reviewId) { this.reviewId = reviewId; }
    public UUID getVersionId() { return versionId; }
    public void setVersionId(UUID versionId) { this.versionId = versionId; }
    public UUID getReviewerId() { return reviewerId; }
    public void setReviewerId(UUID reviewerId) { this.reviewerId = reviewerId; }
    public String getTargetHash() { return targetHash; }
    public void setTargetHash(String targetHash) { this.targetHash = targetHash; }
    public ReviewState getOutcome() { return outcome; }
    public void setOutcome(ReviewState outcome) { this.outcome = outcome; }
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
    public Instant getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(Instant reviewedAt) { this.reviewedAt = reviewedAt; }
}
