package com.smart.report.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import com.smart.common.BaseEntity;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "wh_GoodsReceiptNoteDetail")
public class RpGoodsReceiptNoteDetail extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "GoodsReceiptNoteDetailID", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "GoodsReceiptNoteID")
    private RpGoodsReceiptNote goodsReceiptNoteID;

    @Column(name = "AssignmentID")
    private Integer assignmentID;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "Type")
    private Integer type;

    @Column(name = "SupplierID")
    private Integer supplierID;

    @Size(max = 300)
    @Nationalized
    @Column(name = "SupplierName", length = 300)
    private String supplierName;

    @Size(max = 300)
    @Nationalized
    @Column(name = "AssignmentNo", length = 300)
    private String assignmentNo;

    @Size(max = 50)
    @Nationalized
    @Column(name = "AssignmentCode", length = 50)
    private String assignmentCode;

    @Column(name = "SignDTG")
    private Instant signDTG;

    @Column(name = "QuantityReceived")
    private Integer quantityReceived;

    @Column(name = "UnitPriceReceived", precision = 18, scale = 4)
    private BigDecimal unitPriceReceived;

    @Column(name = "TotalAmount", precision = 18, scale = 4)
    private BigDecimal totalAmount;

    @Column(name = "AssignmentProductID")
    private Integer assignmentProductID;

}