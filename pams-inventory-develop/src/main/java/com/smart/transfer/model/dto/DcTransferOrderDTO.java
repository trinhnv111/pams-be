package com.smart.transfer.model.dto;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.Column;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import com.smart.common.approval_process.model.request.BaseRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
public class DcTransferOrderDTO {

    private Integer dcTransferOrderID;

    private Integer transferOrderID;

    private String code;

    private Integer fromWarehouseID;

    private String fromWarehouseName;

    private String transferType;

    private Integer type; // true (1): tạo mới, false (0): chọn từ đề nghị

    private Boolean error; // true (1): có lỗi hỏng, false (0): không lỗi

    private Boolean personalizedCard = false;

    private Integer status;

    private Integer deleted;

    private Integer version;

    private String createdBy;

    private LocalDateTime createdDTG;

    private String updatedBy;

    private LocalDateTime updatedDTG;

    private String commonName;
    private String creatorId;
    private String errorText; // true (1): có lỗi hỏng, false (0): không lỗi

    private String transferBase;

    // 23/04/2025 BEGINNNNNNNN
    private String costReceivingUnitCode;
    // 23/04/2025 ENDDDDDDDDDDDD
    private Integer errorInteger; /// HoanNNT - MBB - 20/05


    List<DcTransferDetailDTO> transferDetailsError = new ArrayList<>();

    Page<DcTransferDetailDTO> transferDetailPage;

    private String transferorFullNameUser;
    private String transferorPosition;
    private String transfereeFullNameUser;
    private String transfereePosition;
    private String transferorFullNameUser2;
    private String transferorPosition2;
    private String transfereeFullNameUser2;
    private String transfereePosition2;
    private String requestForIssuanceUser;
    private String createTableUser;
    private String controlledByUser;
    private String deptManagerOperationsSupportUser;
    private String issuingPartyUser;
    private String receivingPartyUser;
    private String platformMerchantManagerUser;
    private String executiveBoardDigitalOpsCardCenterUser;
    private Integer internalTransferProposal;
    private String dCTransferOrdersCode; // Dùng đề lưu id điều chuyển đã chọn vào DB
    private List<Integer> transferOrderIds; // Dùng đề lưu id điều chuyển đã chọn
    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Request extends BaseRequest {
        String textSearch;

        String transferCode;

        String fromWarehouse;

        String transferType;

        LocalDate fromDate;

        LocalDate toDate;

        String createdFullName;

        Integer status;

        @SuppressFBWarnings(
                value = "SECSENSITIVEFIELD",
                justification = "isTransfer được kiểm soát và xác thực rõ ràng từ UI"
        )
        Boolean isTransfer;

        @SuppressFBWarnings(
                value = "SECSENSITIVEFIELD",
                justification = "isExportUsing được kiểm soát và xác thực rõ ràng từ UI"
        )
        Boolean isExportUsing;
        Integer toWarehouseId; /// CR_061
        Integer fromWarehouseId;/// CR_061
    }

    // Constructor khớp với query
    public DcTransferOrderDTO(Integer dcTransferOrderID, String code, String createdBy, LocalDateTime createdDTG,
                              Integer status, String transferType, String fromWarehouseName,
                              LocalDateTime updatedDTG, Boolean error, Integer internalTransferProposal) {
        this.dcTransferOrderID = dcTransferOrderID;
        this.code = code;
        this.createdBy = createdBy;
        this.createdDTG = createdDTG;
        this.status = status;
        this.transferType = transferType;
        this.fromWarehouseName = fromWarehouseName;
        this.updatedDTG = updatedDTG;
        this.internalTransferProposal = internalTransferProposal;
        if (Objects.nonNull(error) && error) {
            this.errorText = "Phôi lỗi hỏng";
        }
    }


    // 23/04/2025 Mkhai BEGINNNNNNNN
    public DcTransferOrderDTO(Integer dcTransferOrderID, String code, String createdBy, LocalDateTime createdDTG,
                              Integer status, String transferType, String fromWarehouseName,
                              LocalDateTime updatedDTG, Boolean error, String codeUnit) {
        this.dcTransferOrderID = dcTransferOrderID;
        this.code = code;
        this.createdBy = createdBy;
        this.createdDTG = createdDTG;
        this.status = status;
        this.transferType = transferType;
        this.fromWarehouseName = fromWarehouseName;
        this.updatedDTG = updatedDTG;
        this.costReceivingUnitCode = codeUnit;
        if (Objects.nonNull(error) && error) {
            this.errorText = "Phôi lỗi hỏng";
        }
    }
    // 23/04/2025 Mkhai ENDDDDDDDDDDD

    public DcTransferOrderDTO(String name) {
        this.commonName = name;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class FileRequest extends BaseRequest {
        List<Integer> transferOrderIds = new ArrayList<>();
        Integer dcTransferOrderId;
        Integer page;
        Integer size;
        Integer type; // 1: Cá thể hóa. 0: Không cá thể hóa
        String code;
    }

}

