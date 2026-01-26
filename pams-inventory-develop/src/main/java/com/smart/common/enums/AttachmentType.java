package com.smart.common.enums;

public enum AttachmentType {
    FROM_DE_NGHI(99, "Tài liệu từ đề nghị"), // để phân biệt file từ đâu
    HANDOVER_RECORD(0, "Biên bản ban giao"),
    SUPPLEMENTARY_DOCUMENT(1, "Tài liệu bổ sung"),
    APPROVAL_DOCUMENT(2, "Tài liệu trình kí"),
    APPROVAL_REQUIRED_DOCUMENT(3, "Tài liệu trình kí bắt buộc"),
    FROM_MO(98, "Tài liệu nhận từ MO"),
    FILE_ATTACHMENT_SUPPORT(6, "Tài liệu đính kèm");

    private final int value;
    private final String description;

    AttachmentType(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public static Status fromValue(int value) {
        for (Status status : Status.values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid status value: " + value);
    }

    public static AttachmentType fromValueV2(int value) {
        for (AttachmentType type : AttachmentType.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid attachment type value: " + value);
    }

}