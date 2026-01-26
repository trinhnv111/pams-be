package com.smart.common.approval_process.enums;

public enum ApprovalStatus {
    PENDING(0, "Chờ phê duyệt"),
    APPROVED(1, "Đã phê duyệt"),
    REJECTED(2, "Từ chối"),
    CANCELLED(3, "Đã hủy");

    private final int value;
    private final String description;

    ApprovalStatus(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public static ApprovalStatus fromValue(int value) {
        for (ApprovalStatus status : ApprovalStatus.values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid approval status value: " + value);
    }
}
