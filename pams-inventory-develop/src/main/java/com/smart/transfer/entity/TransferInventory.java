package com.smart.transfer.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.smart.client.utils.DateUtils;
import com.smart.client.validate.annotation.ExcludeField;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import com.smart.common.BaseEntity;
import org.hibernate.annotations.Nationalized;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Table(name = "wh_Inventory")
public class TransferInventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inventoryId")
    private Integer inventoryId;

    @Column(name = "commodityTypeCategoryID")
    private Integer commodityTypeCategoryID;

    @Column(name = "wareHouseID")
    private Integer wareHouseID;

    @Column(name = "GoodsReceiptNoteDetailID")
    private Integer goodsReceiptNoteDetailID;

    @Column(name = "CommodityTypeCategoryIDL1")
    private String commodityTypeCategoryIDL1;

    @Column(name = "CommodityNameL1", length = 1024)
    @Nationalized
    private String commodityNameL1;

    @Column(name = "CommodityCodeL1", length = 256)
    private String commodityCodeL1;

    @Column(name = "CommodityTypeCategoryIDL2")
    private String commodityTypeCategoryIDL2;

    @Column(name = "CommodityNameL2", length = 1024)
    @Nationalized
    private String commodityNameL2;

    @Column(name = "CommodityCodeL2", length = 256)
    private String commodityCodeL2;

    @Column(name = "Quantity")
    private Integer quantity;

    @Column(name = "UnitPrice", precision = 18)
    private BigDecimal unitPrice;

    @Column(name = "TotalAmount", precision = 18)
    private BigDecimal totalAmount;

    @Column(name = "InventoryParentId")
    private String inventoryParentId;

    @Column(name = "exportquantity")
    private Integer exportQuantity;

    @Column(name = "active")
    private Integer active;

    @Column(name = "NameCardPortal", length = 256)
    @Nationalized
    private String nameCardPortal;

    @Column(name = "InputCode", length = 256)
    private String inputCode;

    @Column(name = "Deleted")
    private Integer deleted;

    @Column(name = "Version")
    @Version
    @ExcludeField
    private Integer version;

    @Column(name = "CreatedBy", length = 50, updatable = false)
    @CreatedBy
    @Nationalized
    private String createdBy;

    @Column(name = "CreatedDTG", updatable = false)
    @CreatedDate
    @JsonFormat(pattern = DateUtils.FORMAT_DATE_YYYY_MM_DD_HH_MM_SS_Z)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime createdDTG;

    @Column(name = "UpdatedBy", length = 50, insertable = false)
    @LastModifiedBy
    @Nationalized
    private String updatedBy;

    @Column(name = "UpdatedDTG", insertable = false)
    @LastModifiedDate
    @JsonFormat(pattern = DateUtils.FORMAT_DATE_YYYY_MM_DD_HH_MM_SS_Z)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime updatedDTG;

    @Column(name = "DCTransferDetailsID")
    private Integer dcTransferDetailsID;

    @Transient
    private Integer dcFromToInventory;

    @Column(name = "KeyMapping", length = 100)
    private String keyMapping;

    @Transient
    private BigDecimal exportQuantityDecimal;


    @Transient
    private BigDecimal exportQuantityTheoLenh;

    @Column(name = "TransferBaseError", length = 50)
    private String transferBaseError;

}
