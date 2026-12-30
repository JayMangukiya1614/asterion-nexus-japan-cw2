package uk.ac.uwl.asterion.nexus.specialistallocation.domain;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** <<core>> SpecialistProfile — Skills & regional office linked by UUID to CanonicalIdentity. */
@Entity
@Table(name = "specialist_profile")
public class SpecialistProfile {
    @Id
    private UUID specialistId = UUID.randomUUID();

    @Column(nullable = false)
    private UUID identityId;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String homeOffice;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "specialist_skills", joinColumns = @JoinColumn(name = "specialist_id"))
    @Column(name = "skill")
    private Set<String> skills = new HashSet<>();

    public SpecialistProfile() {}

    public UUID getSpecialistId() { return specialistId; }
    public void setSpecialistId(UUID specialistId) { this.specialistId = specialistId; }
    public UUID getIdentityId() { return identityId; }
    public void setIdentityId(UUID identityId) { this.identityId = identityId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getHomeOffice() { return homeOffice; }
    public void setHomeOffice(String homeOffice) { this.homeOffice = homeOffice; }
    public Set<String> getSkills() { return skills; }
    public void setSkills(Set<String> skills) { this.skills = skills; }
}
