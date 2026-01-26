package com.smart.transfer.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import com.smart.common.BaseEntity;
import com.smart.common.enums.Status;
import com.smart.common.enums.StatusConverter;

@Entity
@Table(name = "wh_Warehouse")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SequenceGenerator(name = "seq_gen", sequenceName = "seq_warehouse", allocationSize = 1)
public class TransferWarehouse extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "WarehouseID")
    private Integer warehouseId;

    @Column(name = "Code", length = 50)
    private String code;

    @Column(name = "Name", length = 200)
    private String name;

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

    @Column(name = "Status")
    @Convert(converter = StatusConverter.class)
    private Status status;

    @Column(name = "GLCode", length = 50)
    private String glCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ParentID", insertable = false, updatable = false)
    private TransferWarehouse parent;
    //CR_008_bg
    @Column(name = "InputCode", length = 255)
    private String inputCode;
    //CR_008_end

    @Transient
    private String nameOrganization;

    @Transient
    private String keyMap;

}