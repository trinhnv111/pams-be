package com.smart.transfer.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import com.smart.common.BaseEntity;

import java.math.BigDecimal;
import java.math.BigInteger;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Table(name = "wh_InventoryTags")
public class TransferInventoryTag extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TagID")
    private Integer tagId;

    @Column(name = "InventoryID", nullable = true)
    private Integer inventoryId;


    @Column(name = "transferDetailsId")
    private Integer dcTransferDetailsId;

    @Column(name = "Tag", length = 256)
    private String tag;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "PrintLocation", length = 128)
    private String printLocation;

    // phí ấn phẩm
    @Column(name = "UnitPricePublication", precision = 18, scale = 4)
    private BigDecimal unitPricePublication;

    @Column(name = "PersonalizedPrice")
    private BigInteger personalizedPrice;

    @Size(max = 250)
    @Column(name = "customerName", length = 250)
    private String customerName;

    @Size(max = 250)
    @Column(name = "customerCode", length = 250)
    private String customerCode;

    @Transient
    private String keyMapping;
}
