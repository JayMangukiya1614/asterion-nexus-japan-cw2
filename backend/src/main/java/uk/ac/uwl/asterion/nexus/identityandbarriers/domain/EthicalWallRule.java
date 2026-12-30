package uk.ac.uwl.asterion.nexus.identityandbarriers.domain;

import jakarta.persistence.*;
import java.util.UUID;

/** <<type>> EthicalWallRule — Cross-client barrier & derivative prevention (BR-07). */
@Entity
@Table(name = "ethical_wall_rule")
public class EthicalWallRule {
    @Id
    private UUID ruleId = UUID.randomUUID();

    @Column(nullable = false)
    private UUID projectId;

    @Column(nullable = false)
    private UUID blockedProjId;

    @Column(nullable = false)
    private boolean maskMeta = true;

    @Column(nullable = false)
    private boolean noDeriv = true;

    public EthicalWallRule() {}

    public UUID getRuleId() { return ruleId; }
    public void setRuleId(UUID ruleId) { this.ruleId = ruleId; }
    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }
    public UUID getBlockedProjId() { return blockedProjId; }
    public void setBlockedProjId(UUID blockedProjId) { this.blockedProjId = blockedProjId; }
    public boolean isMaskMeta() { return maskMeta; }
    public void setMaskMeta(boolean maskMeta) { this.maskMeta = maskMeta; }
    public boolean isNoDeriv() { return noDeriv; }
    public void setNoDeriv(boolean noDeriv) { this.noDeriv = noDeriv; }
}
