package com.smart.disposal_usage.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;


@Entity
@Table(name = "wh_DisposalUsageOrders")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class DisposalWhDisposalUsageOrders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "OrderID")
    private Integer orderId;

    @Column(name = "Code", length = 50)
    private String code;

    @Column(name = "RequestingUnit", length = 256)
    private String requestingUnit;

    @Column(name = "Explanation", length = 500)
    private String explanation;

    @Column(name = "WarehouseType", length = 20)
    private String warehouseType;


    @Column(name = "RecommendationSource")
    private String recommendationSource;

    @Column(name = "CreatedByID")
    private Integer createdByID;

    @Column(name = "CreatedBy", length = 256)
    private String createdBy;

    @Column(name = "CreatedFullName", length = 250)
    private String createdFullName;

    @Column(name = "CreatedDTG")
    private Instant createdDTG;

    @Column(name = "UpdatedBy", length = 50)
    private String updatedBy;

    @Column(name = "UpdatedDTG")
    private Instant updatedDTG;

    @Column(name = "ApproverBy", length = 256)
    private String approverBy;

    @Column(name = "ApproverFullName", length = 256)
    private String approverFullName;

    @Column(name = "ApproverDTG")
    private Instant approverDTG;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "SaveDraft")
    private Integer saveDraft;

    @Column(name = "Deleted")
    private Integer deleted;

    @Column(name = "Version")
    private Integer version;

    @Column(name = "OrderDTG")
    private Instant orderDTG;

    @Column(name = "CreatorId")
    private String creatorId;

    @Column(name = "dcTransferOrderID", length = 512)
    private String dcTransferOrderID;

    @Column(name = "importFileStatus")
    private Integer importFileStatus;

    @Column(name = "LogError")
    private String logError;

    @Column(name = "CreateTableUser")
    private String createTableUser;

    @Column(name = "DeptManagerUser")
    private String deptManagerUser;

    @Column(name = "LeaderUser")
    private String leaderUser;

    @Column(name = "UnitInChargeUser")
    private String unitInChargeUser;

    @Column(name = "RequesterUser")
    private String requesterUser;

    @Column(name = "DirectorDigitalOpsCardCenterUser")
    private String directorDigitalOpsCardCenterUser;

    @Column(name = "FormCreatorUser")
    private String formCreatorUser;

    @Column(name = "DigitalOperationCardServiceCenterUser")
    private String digitalOperationCardServiceCenterUser;

    @Column(name = "DirectorOperationsDivisionUser")
    private String directorOperationsDivisionUser;

    @Column(name = "ControlledByUser")
    private String controlledByUser;

    @Column(name = "SynthesizeInformationUser")
    private String synthesizeInformationUser;

}
