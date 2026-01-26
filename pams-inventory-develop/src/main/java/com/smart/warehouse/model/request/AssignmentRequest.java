package com.smart.warehouse.model.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import com.smart.common.enums.Status;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AssignmentRequest {
    String assignmentCode;
    Integer contractId;
    String contractNo;
    Integer contractForm;
    Integer supplierId;
    String supplierName;
    String supplierCode;
    Integer supplierType;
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
    List<AssignmentProductRequest> products;
}