package com.smart.common.approval_process.enums;

import jakarta.persistence.AttributeConverter;

public class ApprovalStatusConverter implements AttributeConverter<ApprovalStatus, Integer> {
    @Override
    public Integer convertToDatabaseColumn(ApprovalStatus approvalStatus) {
        return approvalStatus == null ? null : approvalStatus.getValue();
    }

    @Override
    public ApprovalStatus convertToEntityAttribute(Integer value) {
        return value == null ? null : ApprovalStatus.fromValue(value);
    }
}
