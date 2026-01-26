package com.smart.transfer.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HiCardImportDTO {
    private Integer transferDetailId; // ID chi tiết (tương tự TransferTransferDetail.TransferDetailsID)
    private String cardId; // ID thẻ -> wh_TransferDetails.TempTag
    private String orderCode; // Mã đơn hàng -> wh_TransferInfo.orderCode
    private String salesChannel; // Kênh bán -> wh_TransferInfo.salesChannel
    private String blankType; // Loại phôi thẻ -> wh_TransferDetails.blankType
    private String cardRank; // Hạng thẻ -> wh_TransferDetails.cardRank
    private String currentUnits; // CN hiện tại -> wh_TransferDetails.currentUnits
    private String codeCurrentUnits; // Code CN hiện tại -> wh_TransferDetails.codeCurrentUnits
    private String receivingBranch; // CN yêu cầu -> wh_TransferDetails.receivingUnits
    private String codeReceivingUnits; // Code CN yêu cầu -> wh_TransferDetails.codeReceivingUnits
    private String oldStatus; // Trạng thái cũ -> wh_TransferInfo.oldStatus
    private String newStatus; // Trạng thái mới -> wh_TransferInfo.newStatus
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdDate; // Ngày tạo -> wh_TransferInfo.createdDate
    private String reason; // Lý do -> wh_TransferInfo.reason
    private String processingStatus; // Trạng thái xử lý -> wh_TransferInfo.processingStatus
    private String description; // Mô tả -> wh_TransferInfo.description
    private String executor; // Người thực hiện -> wh_TransferInfo.executor
    private String printLocation; // Nơi in -> wh_TransferDetails.location
    private String sheetName; // Tên sheet (Mẫu 1 hoặc Mẫu 2)
    private Integer index; // Chỉ số dòng (bắt đầu từ 0)
    private boolean transfer;
    private String nameCardPortal;
    public HiCardImportDTO(Integer transferDetailId, String cardId, String orderCode, String salesChannel,
                           String blankType, String cardRank, String codeCurrentUnits, String receivingBranch,
                           String codeReceivingUnits, String oldStatus, String newStatus, LocalDateTime createdDate,
                           String reason, String processingStatus, String description, String executor,
                           String printLocation, String sheetName, Integer index, boolean transfer, String nameCardPortal) {
        this.transferDetailId = transferDetailId;
        this.cardId = cardId;
        this.orderCode = orderCode;
        this.salesChannel = salesChannel;
        this.blankType = blankType;
        this.cardRank = cardRank;
        this.codeCurrentUnits = codeCurrentUnits;
        this.receivingBranch = receivingBranch;
        this.codeReceivingUnits = codeReceivingUnits;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.createdDate = createdDate;
        this.reason = reason;
        this.processingStatus = processingStatus;
        this.description = description;
        this.executor = executor;
        this.printLocation = printLocation;
        this.sheetName = sheetName;
        this.index = index;
        this.currentUnits = null; // Không có trong truy vấn, đặt null hoặc giá trị mặc định
        this.transfer = transfer;
        this.nameCardPortal = nameCardPortal;
    }
}
