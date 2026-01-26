package com.smart.warehouse.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import com.smart.common.enums.BaseDTO;
import com.smart.common.enums.Status;
import com.smart.common.enums.SupplierType;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AssignmentDTO extends BaseDTO implements Serializable {
    Integer assignmentId;
    String assignmentCode;
    Integer contractId;
    String contractNo;
    Integer contractForm;
    Integer supplierId;
    String supplierName;
    String supplierCode;
    SupplierType supplierType;
    String reportNumber;
    LocalDateTime signDTG;
    String receiver;
    String approver;
    Integer type;
    Integer eligibleGenCode;
    Status status;
    String roleList;
    Integer organizationId;
    Integer donViId;
    Integer khoiId;
    Integer representativeOrganizationId;
    String parentList;
    String createdFullName;
    String receiverFullName;
    String approverFullName;
    String sendApproveBy;
    String approveBy;
    String sendApproveDTG;
    LocalDateTime approveDTG;
    Integer isAutoGenerateRN;

    List<AssignmentProductDTO> assignmentProducts = new ArrayList<>();
    List<AttachmentDTO> attachments = new ArrayList<>();
}
