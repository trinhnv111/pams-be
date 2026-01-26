package com.smart.warehouse.model.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import com.smart.common.approval_process.model.request.BaseRequest;
import com.smart.common.enums.Status;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AssignmentSearchRequest  extends BaseRequest {
    String assignmentCode;
    String contractNo;
    String supplierName;
    Status status;
}
