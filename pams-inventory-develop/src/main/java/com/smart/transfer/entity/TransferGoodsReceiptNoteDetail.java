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

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "wh_GoodsReceiptNoteDetail")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SequenceGenerator(name = "seq_gen", sequenceName = "seq_goods_receipt_note_detail", allocationSize = 1)
public class TransferGoodsReceiptNoteDetail extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "GoodsReceiptNoteDetailID")
    private Integer goodsReceiptNoteDetailId;

    @Column(name = "GoodsReceiptNoteID")
    private Integer goodsReceiptNoteId;

    @Column(name = "AssignmentID")
    private Integer assignmentId;

    @Column(name = "Status")
    @Convert(converter = StatusConverter.class)
    private Status status;

    @Column(name = "Type")
    private Integer type;

    @Column(name = "SupplierID")
    private Integer supplierId;

    @Column(name = "SupplierName", length = 300)
    private String supplierName;

    @Column(name = "AssignmentNo", length = 300)
    private String assignmentNo;

    @Column(name = "AssignmentCode", length = 50)
    private String assignmentCode;

    @Column(name = "SignDTG")
    private LocalDateTime signDTG;
    @Column(name = "QuantityReceived")
    private Integer quantityReceived;

    @Column(name = "UnitPriceReceived", precision = 18, scale = 4)
    private BigDecimal unitPriceReceived;

    @Column(name = "TotalAmount", precision = 18, scale = 4)
    private BigDecimal totalAmount;

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "GoodsReceiptNoteID", insertable = false, updatable = false)
//    private WhGoodsReceiptNoteEntity goodsReceiptNote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "AssignmentID", insertable = false, updatable = false)
    private TransferAssignment assignment;

    @Column(name = "AssignmentProductID")
    private Integer assignmentProductId;

}