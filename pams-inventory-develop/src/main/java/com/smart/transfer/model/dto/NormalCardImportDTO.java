package com.smart.transfer.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NormalCardImportDTO {
    private Integer transferDetailId;
    private Integer index;
    private String customerName;       // Tên KH -> wh_TransferInfor.TenKH
    private String docId;              // ID mức P -> wh_TransferInfor.IDMucP
    private String customerCode;         // Mã KH -> wh_TransferInfor.MaKH
    private String embossedName;       // Tên dập nổi -> wh_TransferInfor.TenDapNoi
    private String cardNumber;         // Số thẻ -> wh_TransferInfor.SoThe

    private String productType;        // Loại sản phẩm
    private String cardRank;           // Hạng thẻ
    private BigDecimal limitAmount;        // Hạn mức -> wh_TransferInfor.HanMuc

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "issuanceMethod được kiểm soát và xác thực rõ ràng từ UI"
    )
    private String issuanceMethod;     // Hình thức phát hành -> wh_TransferInfor.HinhThucPhathanh

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "issuanceFee được kiểm soát và xác thực rõ ràng từ UI"
    )
    private String  issuanceFee;        // Phí phát hành -> wh_TransferInfor.PhiPhatHanh //huydq - SSV - 12/05 - bug mantis 0004409
    private String  annualFee;          // Phí thường niên -> wh_TransferInfor.PhiThuongNien  //huydq - SSV - 12/05 - bug mantis 0004409

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "issuingBranch được kiểm soát và xác thực rõ ràng từ UI"
    )
    private String issuingBranch;      // Code CNPH

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "issuingBranchCode được kiểm soát và xác thực rõ ràng từ UI"
    )
    private String issuingBranchCode;  // Code

    private String receivingBranch;    //  CNYC
    private String receivingBranchCode;// -> Code

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "issuanceDate được kiểm soát và xác thực rõ ràng từ UI"
    )
    private LocalDateTime issuanceDate;    // Ngày phát hành -> wh_TransferInfor.NgayPhatHanh (dd/MM/yyyy)

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime encryptionDate;  // Ngày mã hóa -> wh_TransferInfor.NgayMaHoa (dd/MM/yyyy HH:mm:ss)

    private String cardId;             // ID thẻ -> wh_InventoryTags.Tag
    private String cardDeliveryAddress;// Địa chỉ nhận thẻ -> wh_TransferInfor.DiaChiNhanThe
    private String status;             // Status -> wh_TransferInfor.Status

    @SuppressFBWarnings(
            value = "SECSENSITIVEFIELD",
            justification = "issuanceChannel được kiểm soát và xác thực rõ ràng từ UI"
    )
    private String issuanceChannel;    // Kênh phát hành -> wh_TransferInfor.KenhPhatHanh
    private String businessProgram;    // Chương trình kinh doanh -> wh_TransferInfor.ChuongTrinhKinhDoanh
    private String profileStatus;      // Trạng thái hồ sơ -> wh_TransferInfor.TrangThaiHoSo

    private String cardType;           // Loại thẻ -> wh_TransferInfor.LoaiThe
    private String linkedCardMHV;      // MHV thẻ liên kết -> wh_TransferInfor.MHVTheLienKet
    private String linkedCardNHL;      // NHL thẻ liên kết -> wh_TransferInfor.NHLTheLienKet
    private String caseId;             // CASE ID -> wh_TransferInfor.CASEID

    private String cardBlank;          // Phôi thẻ
    private BigDecimal originalCardPrice;  // Giá bán thẻ gốc -> wh_TransferInfor.GiaBanTheGoc
    private BigDecimal  newCardPrice;       // Giá bán thẻ mới -> wh_TransferInfor.GiaBanTheMoi
    private String serialNumber;       // Serial thẻ -> wh_TransferInfor.SerialThe

    private String printLocation;      // Nơi in
    private String blankType;          // Loại chất liệu
    private boolean transfer;
    private String nameCardPortal;
    private String logError;
    private Integer transferOrderId;
    private String code;
    public NormalCardImportDTO(
            Integer transferDetailId, String customerName, String docId, String customerCode,
            String embossedName, String cardNumber, String productType, String cardRank,
            String cardBlank, String blankType, BigDecimal limitAmount, String issuanceMethod,
            String issuanceFee, String annualFee, String issuingBranch, //huydq - SSV - 12/05 - bug mantis 0004409
            String issuingBranchCode, String receivingBranch, String receivingBranchCode,
            LocalDateTime issuanceDate, LocalDateTime encryptionDate, String cardId,
            String cardDeliveryAddress, String status, String issuanceChannel,
            String businessProgram, String profileStatus, String cardType,
            String linkedCardMHV, String linkedCardNHL, String caseId,
            BigDecimal originalCardPrice, BigDecimal newCardPrice, String serialNumber,
            String printLocation, boolean transfer, String nameCardPortal) {
        this.transferDetailId = transferDetailId;
        this.customerName = customerName;
        this.docId = docId;
        this.customerCode = customerCode;
        this.embossedName = embossedName;
        this.cardNumber = cardNumber;
        this.productType = productType;
        this.cardRank = cardRank;
        this.cardBlank = cardBlank;
        this.blankType = blankType;
        this.limitAmount = limitAmount;
        this.issuanceMethod = issuanceMethod;
        this.issuanceFee = issuanceFee;
        this.annualFee = annualFee;
        this.issuingBranch = issuingBranch;
        this.issuingBranchCode = issuingBranchCode;
        this.receivingBranch = receivingBranch;
        this.receivingBranchCode = receivingBranchCode;
        this.issuanceDate = issuanceDate;
        this.encryptionDate = encryptionDate;
        this.cardId = cardId;
        this.cardDeliveryAddress = cardDeliveryAddress;
        this.status = status;
        this.issuanceChannel = issuanceChannel;
        this.businessProgram = businessProgram;
        this.profileStatus = profileStatus;
        this.cardType = cardType;
        this.linkedCardMHV = linkedCardMHV;
        this.linkedCardNHL = linkedCardNHL;
        this.caseId = caseId;
        this.originalCardPrice = originalCardPrice;
        this.newCardPrice = newCardPrice;
        this.serialNumber = serialNumber;
        this.printLocation = printLocation;
        this.transfer = transfer;
        this.nameCardPortal = nameCardPortal;
    }


}
