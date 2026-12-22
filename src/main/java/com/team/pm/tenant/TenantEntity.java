package com.team.pm.tenant;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import com.team.pm.security.SecurityUtils;

@MappedSuperclass
@FilterDef(name = "tenantFilter",
        parameters = @ParamDef(name = "orgId", type = Long.class))
@Filter(name = "tenantFilter", condition = "organization_id = :orgId")
@Getter
@Setter
public abstract class TenantEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private Long organizationId;

    @PrePersist
    void assignTenant() {
        if (organizationId == null) {
            organizationId = SecurityUtils.getCurrentOrgId();
        }
    }
}