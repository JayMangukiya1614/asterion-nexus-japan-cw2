package uk.ac.uwl.asterion.nexus.specialistallocation.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** <<core>> AllocationBooking — Partial-day UTC slot with JPA @Version optimistic lock (BR-04). */
@Entity
@Table(name = "allocation_booking")
public class AllocationBooking {
    @Id
    private UUID bookingId = UUID.randomUUID();

    @Column(nullable = false)
    private UUID projectId;

    @Column(nullable = false)
    private UUID specialistId;

    @Column(nullable = false)
    private Instant slotStart;

    @Column(nullable = false)
    private Instant slotEnd;

    @Column(nullable = false)
    private String bookingStatus = "CONFIRMED";

    @Column(nullable = false)
    private boolean active = true;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "booking_required_certs", joinColumns = @JoinColumn(name = "booking_id"))
    @Column(name = "cert_code")
    private Set<String> requiredCertCodes = new HashSet<>();

    @Version
    private Integer lockVersion = 1;

    public AllocationBooking() {}

    public UUID getBookingId() { return bookingId; }
    public void setBookingId(UUID bookingId) { this.bookingId = bookingId; }
    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }
    public UUID getSpecialistId() { return specialistId; }
    public void setSpecialistId(UUID specialistId) { this.specialistId = specialistId; }
    public Instant getSlotStart() { return slotStart; }
    public void setSlotStart(Instant slotStart) { this.slotStart = slotStart; }
    public Instant getSlotEnd() { return slotEnd; }
    public void setSlotEnd(Instant slotEnd) { this.slotEnd = slotEnd; }
    public String getBookingStatus() { return bookingStatus; }
    public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Set<String> getRequiredCertCodes() { return requiredCertCodes; }
    public void setRequiredCertCodes(Set<String> requiredCertCodes) { this.requiredCertCodes = requiredCertCodes; }
    public Integer getLockVersion() { return lockVersion; }
    public void setLockVersion(Integer lockVersion) { this.lockVersion = lockVersion; }
}
