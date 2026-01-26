package com.smart.common.approval_process.enums;

import lombok.Getter;

@Getter
public enum ApprovalType {
    WAREHOUSE(310),
    TRANSFER_TRANSFER(311),
    TRANSFER_RECEIPT(312),
    RETURN(313),
    DISPOSAL_USAGE_ORDER(314),
    LIQUIDATION(315),
    COMMODITYTYPECATEGORY(316),
    INVENTORY(317)
    ;

    private final int refType;

    ApprovalType(int refType) {
        this.refType = refType;
    }

    public static ApprovalType fromRefType(int refType) {
        for (ApprovalType type : ApprovalType.values()) {
            if (type.getRefType() == refType) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid approval type refType: " + refType);
    }
}