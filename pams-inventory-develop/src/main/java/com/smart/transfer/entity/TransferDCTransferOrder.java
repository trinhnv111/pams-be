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
import org.hibernate.annotations.Nationalized;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import com.smart.client.utils.DateUtils;
import com.smart.common.BaseEntity;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Table(name = "wh_DCTransferOrders")
public class TransferDCTransferOrder extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DCTransferOrderID")
    private Integer dcTransferOrderID;

    @Column(name = "TransferOrderID", nullable = false)
    private Integer transferOrderID;

    @Column(name = "Code", nullable = false)
    private String code;

    @Column(name = "FromWarehouseID", nullable = false)
    private Integer fromWarehouseID;

    @Size(max = 250)
    @Column(name = "FromWarehouseName", length = 250, nullable = false)
    @Nationalized
    private String fromWarehouseName;

    @Size(max = 50)
    @Column(name = "TransferType", length = 50, nullable = false)
    private String transferType;

    @Column(name = "Type", nullable = false)
    private Integer type; // true (1): tạo mới, false (0): chọn từ đề nghị

    @Column(name = "Error", nullable = false)
    private Boolean error; // true (1): có lỗi hỏng, false (0): không lỗi

    @Column(name = "PersonalizedCard")
    private Boolean personalizedCard;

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

    @Column(name = "CreatorId")
    private String creatorId;


    @Column(name = "transferBase", length = 250, nullable = false)
    private String transferBase;

    @Column(name = "TransferorFullNameUser", length = 250)
    private String transferorFullNameUser;

    @Column(name = "TransferorPosition", length = 250)
    private String transferorPosition;

    @Column(name = "TransfereeFullNameUser", length = 250)
    private String transfereeFullNameUser;

    @Column(name = "TransfereePosition", length = 250)
    private String transfereePosition;

    @Column(name = "TransferorFullNameUser2", length = 250)
    private String transferorFullNameUser2;

    @Column(name = "TransferorPosition2", length = 250)
    private String transferorPosition2;

    @Column(name = "TransfereeFullNameUser2", length = 250)
    private String transfereeFullNameUser2;

    @Column(name = "TransfereePosition2", length = 250)
    private String transfereePosition2;

    @Column(name = "RequestForIssuanceUser", length = 250)
    private String requestForIssuanceUser;

    @Column(name = "CreateTableUser", length = 250)
    private String createTableUser;

    @Column(name = "ControlledByUser", length = 250)
    private String controlledByUser;

    @Column(name = "DeptManagerOperationsSupportUser", length = 250)
    private String deptManagerOperationsSupportUser;

    @Column(name = "IssuingPartyUser", length = 250)
    private String issuingPartyUser;

    @Column(name = "ReceivingPartyUser", length = 250)
    private String receivingPartyUser;

    @Column(name = "PlatformMerchantManagerUser", length = 250)
    private String platformMerchantManagerUser;

    @Column(name = "ExecutiveBoardDigitalOpsCardCenterUser", length = 250)
    private String executiveBoardDigitalOpsCardCenterUser;

    @Column(name = "InternalTransferProposal")
    private Integer internalTransferProposal;

    @Column(name = "DCTransferOrdersCode")
    private String dCTransferOrdersCode; // Dùng đề lưu id điều chuyển đã chọn vào DB

}


