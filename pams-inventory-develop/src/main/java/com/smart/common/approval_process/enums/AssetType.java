package com.smart.common.approval_process.enums;

public enum AssetType {
    FIXED_ASSET(1, "Tài sản cố định"),
    TOOL(2, "Công cụ dụng cụ"),
    CONSUMABLE(3, "Vật tư tiêu hao");

    private final int value;
    private final String description;

    AssetType(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public static AssetType fromValue(int value) {
        for (AssetType type : AssetType.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid asset type value: " + value);
    }
}
