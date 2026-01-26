package com.smart.manage_warehouse.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import com.smart.common.BaseEntity;
import com.smart.common.enums.ApprovalStatus;
import com.smart.common.enums.ApprovalStatusConverter;
import com.smart.common.enums.Status;
import com.smart.common.enums.StatusConverter;

import java.time.LocalDateTime;

@Entity
@Table(name = "wh_Warehouse")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@SequenceGenerator(name = "seq_gen", sequenceName = "seq_warehouse", allocationSize = 1)
public class CatWarehouse extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "WarehouseID")
    private Integer warehouseId;

    @Column(name = "Code", length = 50)
    private String warehouseCode;

    @Column(name = "Name", length = 200)
    private String warehouseName;

    @Column(name = "OrganizationID")
    private Integer organizationId;

    @Column(name = "ParentID")
    private Integer parentId;

    @Column(name = "Location", length = 500)
    private String location;

    @Column(name = "WarehouseType", length = 20)
    private String warehouseType;

    @Column(name = "WarehouseManagerID")
    private Integer warehouseManagerId;

    @Column(name = "WarehouseManagerName")
    private String warehouseManagerName;

    @Column(name = "Status")
    @Convert(converter = StatusConverter.class)
    private Status status;

    @Column(name = "GLCode", length = 50)
    private String glCode;

    @Column(name = "InputCode", length = 255)
    private String inputCode;

    @Column(name = "Approval_status")
    @Convert(converter = ApprovalStatusConverter.class)
    private ApprovalStatus approvalStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ParentID", insertable = false, updatable = false)
    private CatWarehouse parent;

    @Column(name = "WarehouseManagerCode")
    private String warehouseManagerCode;

    @Column(name = "CreatedDTG")
    private LocalDateTime createdDTG;

    @Transient
    private String organizationName;
}
