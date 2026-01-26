package com.smart.disposal_usage.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;


@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)

public class DisposalUsageOrdersDto {


    private Long orderId;
    private String code;
    private String requestingUnit;
    private String explanation;
    private String warehouseType;
    private String recommendationSource;
    private Integer createdByID;
    private String createdBy;
    private String createdFullName;
    private Instant createdDTG;
    private String updatedBy;
    private Instant updatedDTG;
    private String approverBy;
    private String approverFullName;
    private Instant approverDTG;
    private Integer status;
    private Integer saveDraft;
    private Integer deleted;
    private Integer version;
    private Instant orderDTG;
    private Integer warehouseId;
    private String warehouseName;
    private String dcTransferOrdersCode; ///CR_022
    private String dcTransferOrderID; ///CR_022
    private Integer importFileStatus;
    private String logError;

    private String createTableUser;
    private String deptManagerUser;
    private String leaderUser;
    private String unitInChargeUser;
    private String requesterUser;

    private String controlledByUser;

    private String synthesizeInformationUser;

    private String directorDigitalOpsCardCenterUser;
    private String formCreatorUser;
    private String digitalOperationCardServiceCenterUser;
    private String directorOperationsDivisionUser;
}
