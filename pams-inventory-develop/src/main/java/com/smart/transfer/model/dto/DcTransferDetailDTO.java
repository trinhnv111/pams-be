package com.smart.transfer.model.dto;

import com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.smart.transfer.entity.DcTransferDetailsPublicationEntity;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.List;


@Getter
@Setter
@NoArgsConstructor
public class DcTransferDetailDTO {

    private Integer dcTransferDetailsID;

    private Integer dcTransferOrderID;

    private Integer inventoryID;

    private Integer transferDetailsID;

    private Integer toWarehouseID;

    private String toWarehouseName ;

    private Integer dcQuantityTransfer;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "contractNo được kiểm soát và xác thực rõ ràng từ UI"
    )
    private String contractNo;

    private String assignmentCode;

    private Integer quantityAssignment;

    private String location;

    private BigInteger cardPrintingCost;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "userManual được kiểm soát và xác thực rõ ràng từ UI"
    )
    private Boolean userManual;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "envelope được kiểm soát và xác thực rõ ràng từ UI"
    )
    private Boolean envelope;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "thermalAndEmbossingRibbons được kiểm soát và xác thực rõ ràng từ UI"
    )
    private Boolean thermalAndEmbossingRibbons;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "embossedCVVCardRibbon được kiểm soát và xác thực rõ ràng từ UI"
    )
    private Boolean embossedCVVCardRibbon;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "cvvNumberSecurityStamp được kiểm soát và xác thực rõ ràng từ UI"
    )
    private Boolean cvvNumberSecurityStamp;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "seal được kiểm soát và xác thực rõ ràng từ UI"
    )
    private Boolean seal;

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "packingBox được kiểm soát và xác thực rõ ràng từ UI"
    )
    private Boolean packingBox;

    private BigDecimal totalFee;

    private String commodityNameL2;

    private String commodityCodeL2;

    private String tag;

    private Integer status;

    private LocalDateTime createdDTG;

    private String msgErrorSuggestion;

    // Mkhai
    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "isExportTransfer được kiểm soát và xác thực rõ ràng từ UI"
    )
    private Integer isExportTransfer;
    private Integer transferOrderId;
    private Integer screen; // 1: Thêm mới, 2: cập nhật
    private Integer exportQuantity; //exportQuantity của tất cả ấn phẩm có trong bản ghi

    /// 05/05/2025 Mkhai BEGINNNNNNNNNNNN
    /// Thêm vào để lưu thông tin các bản ghi chọn từ đề nghị khi type = chọn từ đề nghị và thẻ có cá thể hóa
    private List<String> listMergeTransferOrderId;
    /// 05/05/2025 Mkhai ENDDDDDDDDDD



    /// 21/05/2025 Mkhai BEGINNNNNNNNNNNN
    /// Thêm vào để lưu thông tin cấu hình ấn phẩm cho XD
    private String listCommondityConfigDetail;
    /// 21/05/2025 Mkhai ENDDDDDDDDDD

    /// 22/05/2025 Mkhai BEGINNNNNNNNNNNN
    /// Thêm listPublication
    private List<DcTransferDetailsPublicationEntity> listPublications;
    /// 22/05/2025 Mkhai ENDDDDDDDDDD

    private String codeIssuingUnits;
    private Integer ignore; // là trường isDelete - hiện ở detail
    private String supplierName;
    private String supplierNameView;
    private Integer quantity; //

    private Integer supplierID;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private String inventoryIDStr;
    private String toInventoryIDStr; ///inventoryIDStr lưu dưới dạng toId1;toId2;
    private List<DCSupplierResponse> listNcc;
    private String nameCardPortal;
    private String keyMapping;
    private List<PMCommodityConfigDetailDto> listPublicationsConfig; // Chỉ dành cho luồng chạy ngầm
    private String transferBaseError;
    private List<DCInventoryBySupplierResponse> listcommodityNameL2;

    public DcTransferDetailDTO(LocalDateTime createdDTG, Integer status, String tag,
                               String commodityCodeL2, String commodityNameL2,
                               BigDecimal totalFee, Boolean packingBox, Boolean seal,
                               Boolean cvvNumberSecurityStamp, Boolean embossedCVVCardRibbon,
                               Boolean thermalAndEmbossingRibbons, Boolean envelope,
                               Boolean userManual, BigInteger cardPrintingCost, String location,
                               Integer quantityAssignment, String assignmentCode, String contractNo,
                               Integer dcQuantityTransfer, String toWarehouseName, Integer toWarehouseID,
                               Integer transferDetailsID, Integer inventoryID, Integer dcTransferOrderID,
                               Integer dcTransferDetailsID, String codeIssuingUnits) {
        this.createdDTG = createdDTG;
        this.status = status;
        this.tag = tag;
        this.commodityCodeL2 = commodityCodeL2;
        this.commodityNameL2 = commodityNameL2;
        this.totalFee = totalFee;
        this.packingBox = packingBox;
        this.seal = seal;
        this.cvvNumberSecurityStamp = cvvNumberSecurityStamp;
        this.embossedCVVCardRibbon = embossedCVVCardRibbon;
        this.thermalAndEmbossingRibbons = thermalAndEmbossingRibbons;
        this.envelope = envelope;
        this.userManual = userManual;
        this.cardPrintingCost = cardPrintingCost;
        this.location = location;
        this.quantityAssignment = quantityAssignment;
        this.assignmentCode = assignmentCode;
        this.contractNo = contractNo;
        this.dcQuantityTransfer = dcQuantityTransfer;
        this.toWarehouseName = toWarehouseName;
        this.toWarehouseID = toWarehouseID;
        this.transferDetailsID = transferDetailsID;
        this.inventoryID = inventoryID;
        this.dcTransferOrderID = dcTransferOrderID;
        this.dcTransferDetailsID = dcTransferDetailsID;
        this.codeIssuingUnits = codeIssuingUnits;
    }
}


