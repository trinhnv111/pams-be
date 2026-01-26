package com.smart.common.approval_process.enums;

public enum ProductType {
    GOODS(1, "Hàng hóa"),
    SERVICE(2, "Dịch vụ");

    private final int value;
    private final String description;

    ProductType(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public static ProductType fromValue(int value) {
        for (ProductType type : ProductType.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid product type value: " + value);
    }
}