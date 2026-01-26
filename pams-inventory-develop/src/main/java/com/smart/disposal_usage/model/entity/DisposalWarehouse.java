package com.smart.disposal_usage.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Nationalized;

import java.time.Instant;

@Data
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "wh_Warehouse")
public class DisposalWarehouse {
    @Id
    @Column(name = "WarehouseID", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(max = 50)
    @Nationalized
    @Column(name = "Code", length = 50)
    private String code;

    @Size(max = 200)
    @Nationalized
    @Column(name = "Name", length = 200)
    private String name;

    @Column(name = "OrganizationID")
    private Integer organizationID;

    @Column(name = "ParentID")
    private Integer parentID;

    @Size(max = 500)
    @Nationalized
    @Column(name = "Location", length = 500)
    private String location;

    @Size(max = 20)
    @Nationalized
    @Column(name = "WarehouseType", length = 20)
    private String warehouseType;

    @Column(name = "WarehouseManagerID")
    private Integer warehouseManagerID;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "Deleted")
    private Integer deleted;

    @Column(name = "Version")
    private Integer version;

    @Size(max = 256)
    @Column(name = "CreatedBy", length = 256)
    private String createdBy;

    @Column(name = "CreatedDTG")
    private Instant createdDTG;

    @Size(max = 256)
    @Column(name = "UpdatedBy", length = 256)
    private String updatedBy;

    @Column(name = "UpdatedDTG")
    private Instant updatedDTG;

    @Size(max = 50)
    @Column(name = "GLCode", length = 50)
    private String glCode;
}
