package com.smart.common.approval_process.enums;

public enum WarrantyForm {
    ON_SITE(1, "Tại chỗ"),
    BRING_IN(2, "Mang đến"),
    REMOTE(3, "Từ xa");

    private final int value;
    private final String description;

    WarrantyForm(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public static WarrantyForm fromValue(int value) {
        for (WarrantyForm form : WarrantyForm.values()) {
            if (form.getValue() == value) {
                return form;
            }
        }
        throw new IllegalArgumentException("Invalid warranty form value: " + value);
    }
}
