package com.smart.transfer.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Formula;
import org.hibernate.annotations.Nationalized;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import com.smart.client.utils.DateUtils;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Table(name = "wh_DCTransferDetails")
public class TransferDCTransferDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DCTransferDetailsID")
    private Integer dcTransferDetailsID;

    @Column(name = "DCTransferOrderID", nullable = false)
    private Integer dcTransferOrderID;

    @Column(name = "InventoryID", nullable = false, length = 50)
    private Integer inventoryID;

    @Column(name = "toWarehouseID")
    private Integer toWarehouseID;

    @Column(name = "toWarehouseName")
    private String toWarehouseName ;

    @Column(name = "TransferDetailsID")
    private Integer transferDetailsID;

    @Column(name = "CommodityTypeCategoryID")
    private Integer commodityTypeCategoryID;

    @Column(name = "commodityNameL2")
    private String commodityNameL2;

    @Column(name = "commodityCodeL2")
    private String commodityCodeL2;

    @Column(name = "DCQuantityTransfer", nullable = false)
    private Integer dcQuantityTransfer;

    @Size(max = 250)
    @Column(name = "ContractNo", length = 250)
    private String contractNo;

    @Size(max = 250)
    @Column(name = "AssignmentCode", length = 250)
    private String assignmentCode;

    @Column(name = "QuantityAssignment")
    private Integer quantityAssignment;

    @Size(max = 250)
    @Column(name = "Location", length = 250)
    @Nationalized
    private String location;

    @Column(name = "CardPrintingCost")
    private BigInteger cardPrintingCost;

    @Column(name = "UserManual")
    private Boolean userManual;

    @Column(name = "Envelope")
    private Boolean envelope;

    @Column(name = "ThermalAndEmbossingRibbons")
    private Boolean thermalAndEmbossingRibbons;

    @Column(name = "EmbossedCVVCardRibbon")
    private Boolean embossedCVVCardRibbon;

    @Column(name = "CVVNumberSecurityStamp")
    private Boolean cvvNumberSecurityStamp;

    @Column(name = "Seal")
    private Boolean seal;

    @Column(name = "PackingBox")
    private Boolean packingBox;

    @Column(name = "TotalFee")
    private BigDecimal totalFee;

    @Column(name = "Status", nullable = false)
    private Integer status;

    @Column(name = "Deleted")
    private Integer deleted;

    @Column(name = "CreatedBy", length = 50, updatable = false)
    @CreatedBy
    private String createdBy;

    @Column(name = "CreatedDTG", updatable = false)
    @CreatedDate
    @JsonFormat(pattern = DateUtils.FORMAT_DATE_YYYY_MM_DD_HH_MM_SS_Z)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime createdDTG;

    @Column(name = "UpdatedBy", length = 50, insertable = false)
    @LastModifiedBy
    private String updatedBy;

    @Column(name = "UpdatedDTG", insertable = false)
    @LastModifiedDate
    @JsonFormat(pattern = DateUtils.FORMAT_DATE_YYYY_MM_DD_HH_MM_SS_Z)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime updatedDTG;

    @Column(name = "Tag")
    private String tag;

    @Column(name = "ToInventoryID")
    private Integer toInventoryID;

    @Column(name = "CodeIssuingUnits", length = 128)
    private String codeIssuingUnits;

    @Column(name = "isExportTransfer")
    private Integer isExportTransfer;

    @Column(name = "TransferOrderID")
    private Integer transferOrderId;


    /// 05/05/2025 Mkhai BEGINNNNNNNNNNNN
    /// Thêm vào để lưu thông tin các bản ghi chọn từ đề nghị khi type = chọn từ đề nghị và thẻ có cá thể hóa
    @Column(name = "ListMergeTransferOrderId", length = 250)
    private String listMergeTransferOrderId = "";
    /// 05/05/2025 Mkhai ENDDDDDDDDDD


    /// 21/05/2025 Mkhai BEGINNNNNNNNNNNN
    /// Thêm vào để lưu thông tin cấu hình ấn phẩm cho XD
    @Column(name = "ListCommondityConfigDetail", length = 250)
    private String listCommondityConfigDetail = "";
    /// 21/05/2025 Mkhai ENDDDDDDDDDD

    /// Thêm nhà cung cấp
    @Column(name = "SupplierName", length = 250)
    private String supplierName;


    /// Thêm số lượng quantity inventory
    @Column(name = "InventoryQuantity")
    private Integer inventoryQuantity;

    @Transient
    private List<DcTransferDetailsPublicationEntity> listPublications;

    @Column(name = "InventoryIDStr") ///inventoryIDStr lưu dưới dạng id1:exportQuantity1;id2:exportQuantity2;
    private String inventoryIDStr;

    @Column(name = "ToInventoryIDStr")
    private String toInventoryIDStr; ///inventoryIDStr lưu dưới dạng toId1;toId2;

    @Column(name = "TransferBaseError")
    private String transferBaseError;

    @Column(name = "SupplierID")
    private Integer supplierID;

    @Column(name = "KeyMapping", length = 100)
    private String keyMapping;

    @Transient
    private String locationCommon;

    @Transient
    private BigDecimal unitPrice;

}

