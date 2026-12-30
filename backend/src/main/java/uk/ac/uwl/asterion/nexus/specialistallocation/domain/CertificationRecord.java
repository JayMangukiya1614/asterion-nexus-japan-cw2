package uk.ac.uwl.asterion.nexus.specialistallocation.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

/** <<type>> CertificationRecord — Date-windowed engineering qualification (BR-05). */
@Entity
@Table(name = "certification_record")
public class CertificationRecord {
    @Id
    private UUID certId = UUID.randomUUID();

    @Column(nullable = false)
    private UUID specialistId;

    @Column(nullable = false)
    private String certCode;

    @Column(nullable = false)
    private String issuingBody;

    @Column(nullable = false)
    private LocalDate validFrom;

    @Column(nullable = false)
    private LocalDate validTo;

    public CertificationRecord() {}

    public UUID getCertId() { return certId; }
    public void setCertId(UUID certId) { this.certId = certId; }
    public UUID getSpecialistId() { return specialistId; }
    public void setSpecialistId(UUID specialistId) { this.specialistId = specialistId; }
    public String getCertCode() { return certCode; }
    public void setCertCode(String certCode) { this.certCode = certCode; }
    public String getIssuingBody() { return issuingBody; }
    public void setIssuingBody(String issuingBody) { this.issuingBody = issuingBody; }
    public LocalDate getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDate validFrom) { this.validFrom = validFrom; }
    public LocalDate getValidTo() { return validTo; }
    public void setValidTo(LocalDate validTo) { this.validTo = validTo; }
}
