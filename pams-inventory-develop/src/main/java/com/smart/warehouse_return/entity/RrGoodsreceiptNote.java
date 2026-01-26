package com.smart.warehouse_return.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "wh_GoodsReceiptNote")
public class RrGoodsreceiptNote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "GoodsReceiptNoteID", nullable = false)
    private Integer id;

    @Size(max = 50)
    @Nationalized
    @Column(name = "Code", length = 50)
    private String code;

    @Column(name = "ContractID")
    private Integer contractID;

    @Size(max = 50)
    @Nationalized
    @Column(name = "ContractNo", length = 50)
    private String contractNo;

    @Column(name = "SupplierID")
    private Integer supplierID;

    @Size(max = 350)
    @Nationalized
    @Column(name = "SupplierName", length = 350)
    private String supplierName;

    @Column(name = "WarehouseID")
    private Integer warehouseID;

    @Column(name = "Deleted")
    private Integer deleted;

    @Column(name = "Status")
    private Integer status;

    @Size(max = 250)
    @Nationalized
    @Column(name = "CreatedBy", length = 250)
    private String createdBy;

    @Column(name = "CreatedDTG")
    private Instant createdDTG;

    @Size(max = 250)
    @Nationalized
    @Column(name = "UpdatedBy", length = 250)
    private String updatedBy;

    @Column(name = "UpdatedDTG")
    private Instant updatedDTG;

    @Column(name = "CreatedByID")
    private Integer createdByID;

    @Column(name = "GoodsReceiptDTG")
    private Instant goodsReceiptDTG;

    @Column(name = "Version")
    private Integer version;

    @Column(name = "SaveDraft")
    private Integer saveDraft;

    @Column(name = "ApproverDTG")
    private Instant approverDTG;

    @Size(max = 256)
    @Nationalized
    @Column(name = "ApproverBy", length = 256)
    private String approverBy;

    @Size(max = 256)
    @Nationalized
    @Column(name = "ApproverFullName", length = 256)
    private String approverFullName;

    @Size(max = 256)
    @Nationalized
    @Column(name = "CreatedFullName", length = 256)
    private String createdFullName;

    @Column(name = "SyncDate")
    private Instant syncDate;

}