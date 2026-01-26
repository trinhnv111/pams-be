package com.smart.warehouse_return.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "wh_GoodsReceiptNoteDetail")
public class RrGoodsReceiptNoteDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "GoodsReceiptNoteDetailID", nullable = false)
    private Integer id;

    @Column(name = "GoodsReceiptNoteID")
    private Integer goodsReceiptNoteID;

    @Column(name = "AssignmentID")
    private Integer assignmentID;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "Type")
    private Integer type;

    @Column(name = "Deleted")
    private Integer deleted;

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

    @Column(name = "Version")
    private Integer version;

    @Column(name = "QuantityReceived")
    private Integer quantityReceived;

    @Column(name = "UnitPriceReceived", precision = 18, scale = 4)
    private BigDecimal unitPriceReceived;

    @Column(name = "TotalAmount", precision = 18, scale = 4)
    private BigDecimal totalAmount;

    @Column(name = "AssignmentProductID")
    private Integer assignmentProductID;

}