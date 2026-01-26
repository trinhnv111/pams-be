package com.smart.common.approval_process.enums;

public enum SupplierType {
    DOMESTIC(1, "Trong nước"),
    FOREIGN(2, "Nước ngoài"),
    INDIVIDUAL(3, "Cá nhân");

    private final int value;
    private final String description;

    SupplierType(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public static SupplierType fromValue(int value) {
        for (SupplierType type : SupplierType.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid supplier type value: " + value);
    }
}
