package com.smart.warehouse.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import com.smart.common.BaseEntity;
import com.smart.common.enums.Status;
import com.smart.common.enums.StatusConverter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "wh_GoodsReceiptNote")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SequenceGenerator(name = "seq_gen", sequenceName = "seq_goods_receipt_note", allocationSize = 1)
public class WhGoodsReceiptNoteEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "GoodsReceiptNoteID")
    private Integer goodsReceiptNoteId;

    @Column(name = "Code", length = 50)
    private String code;

    @Column(name = "ContractID")
    private Integer contractId;

    @Column(name = "ContractNo", length = 50)
    private String contractNo;

    @Column(name = "SupplierID")
    private Integer supplierId;

    @Column(name = "SupplierName", length = 350)
    private String supplierName;

    @Column(name = "WarehouseID")
    private Integer warehouseId;

    @Column(name = "Status")
    @Convert(converter = StatusConverter.class)
    private Status status;

    @Column(name = "CreatedByID")
    private Integer createdById;

    @Column(name = "GoodsReceiptDTG")
    private LocalDateTime goodsReceiptDTG;

    @Column(name = "SaveDraft")
    private Integer saveDraft;
    @Column(name = "ApproverDTG")
    private LocalDateTime approverDTG;

    @Column(name = "ApproverBy", length = 256)
    private String approverBy;

    @Column(name = "ApproverFullName", length = 256)
    private String approverFullName;

    @Column(name = "CreatedFullName", length = 256)
    private String createdFullName;

    @ToString.Exclude
    @OneToMany(mappedBy = "goodsReceiptNoteId", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<WhInvoiceEntity> invoices = new ArrayList<>();

    @OneToMany(mappedBy = "goodsReceiptNote", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<WhGoodsReceiptNoteDetailEntity> goodsReceiptNoteDetails = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "WarehouseID", insertable = false, updatable = false)
    private WhWarehouseEntity warehouse;

    @Column(name = "CreatorID")
    private String creatorId;

    @Column(name = "CreateTableUser")
    private String createTableUser;

    @Column(name = "DigitalOperationCardServiceCenterUser")
    private String digitalOperationCardServiceCenterUser;

}