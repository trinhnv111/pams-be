package com.smart.transfer.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Nationalized;
import com.smart.common.BaseEntity;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Table(name = "wh_TransferOrders")
public class TransferTransferOrder extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TransferOrderID")
    private Integer transferOrderId;

    @Size(max = 50)
    @Column(name = "Code", length = 50)
    private String code;

    @Column(name = "FromWarehouseID")
    private Integer fromWarehouseId;

    @Column(name = "ToWarehouseID")
    private Integer toWarehouseId;

    @Column(name = "CreatedByID")
    private Integer createdByID;
    @Size(max = 250)
    @Column(name = "CreatedFullName", length = 250)
    @Nationalized
    private String createdFullName;

    @Size(max = 256)
    @Column(name = "ApproverBy", length = 256)
    @Nationalized
    private String approverBy;

    @Size(max = 256)
    @Column(name = "ApproverFullName", length = 256)
    @Nationalized
    private String approverFullName;

    @Column(name = "ApproverDTG")
    private LocalDateTime approverDTG;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "SaveDraft")
    private Integer saveDraft;

    @Column(name = "TransferOrderDTG")
    private LocalDateTime transferOrderDTG;

    @Size(max = 256)
    @Column(name = "OrganizationName", length = 256)
    @Nationalized
    private String organizationName;

    @Column(name = "TransferType")
    @Nationalized
    private String transferType;

    @Size(max = 256)
    @Column(name = "TransferBase")
    @Nationalized
    private String transferBase;

    @Size(max = 500)
    @Column(name = "TransferReason", length = 500)
    @Nationalized
    private String transferReason;

    @Size(max = 500)
    @Column(name = "TransferCardType", length = 500)
    @Nationalized
    private String transferCardType;

    @Size(max = 256)
    @Column(name = "FromOrganization")
    @Nationalized
    private String fromOrganization;

    @Size(max = 256)
    @Column(name = "ToOrganization")
    @Nationalized
    private String toOrganization;

    @Size(max = 256)
    @Column(name = "RequestForIssuanceUser", length = 256)
    @Nationalized
    private String requestForIssuanceUser;

    @Size(max = 256)
    @Column(name = "ControlledByUser", length = 256)
    @Nationalized
    private String controlledByUser;

    @Size(max = 256)
    @Column(name = "DeptManagerOperationsSupportUser", length = 256)
    @Nationalized
    private String deptManagerOperationsSupportUser;

    @Size(max = 256)
    @Column(name = "IssuingPartyUser", length = 256)
    @Nationalized
    private String issuingPartyUser;

    @Size(max = 256)
    @Column(name = "ReceivingPartyUser", length = 256)
    @Nationalized
    private String receivingPartyUser;

    @Size(max = 256)
    @Column(name = "PlatformMerchantManagerUser", length = 256)
    @Nationalized
    private String platformMerchantManagerUser;

    @Size(max = 256)
    @Column(name = "ExecutiveBoardDigitalOpsCardCenterUser", length = 256)
    @Nationalized
    private String executiveBoardDigitalOpsCardCenterUser;

    // 0/null => Đã xử lý xong file/không xử lý file
    // 1 => Đang xử lý file
    // 2 => Lỗi khi đang
    @Column(name = "ImportFileStatus")
    private Integer importFileStatus;

    // Log file lỗi
    @Column(name = "LogError")
    private String logError;

    // Log tạo dc ngầm lỗi
    @Column(name = "LogErrorCreateDcTransfer")
    private String logErrorCreateDcTransfer;

    // Status tạo dc ngầm lỗi
    @Column(name = "StatusSendApproval")
    private Integer statusSendApproval;
}




