package com.smart.common.enums;

import java.util.HashMap;
import java.util.Map;

public enum Status {
    DRAFT(0, "0","Tạo nháp"),
    CREATED(1, "1","Tạo mới"),
    WAITING_APPROVAL(2, "2","Chờ phê duyệt"),
    UNIT_REJECTED(3,  "3","Đơn vị từ chối"),
    WAITING_HO_TECHNICIAN(4, "4", "Chờ KTV HO xử lý"),
    ADDITIONAL_DOCUMENTS(5, "5","Bổ sung hồ sơ"),
    WAITING_ACCOUNTING(6, "6", "Chờ hạch toán"),
    DOCUMENT_REJECTED(7, "7","KTV từ chối"),
    ENTRY_CREATED(8,  "8","Đã tạo bút toán"),
    WAITING_SUPERVISOR(9, "9", "Chờ KSV phê duyệt"),
    SUPERVISOR_REVIEWING(10, "10", "KSV đang phê duyệt"),
    SUPERVISOR_REJECTED(11, "11", "KSV từ chối"),
    CLOSED(12, "12","Đóng hồ sơ"),
    CANCELLED(13, "13","Hủy hồ sơ"),
    TRANSFERRING(14, "14","Đang điều chuyển"),
    RECEIVED(15,  "14","Tiếp nhận điều chuyển"),
    WAITING_TRANSFER_APPROVAL(16,  "14","Chờ phê duyệt"),
    WAREHOUSE_UNIT_REJECTED(17,  "14","Đơn vị từ chối"),
    REQUEST_ADDITIONAL_DOCS(18, "14", "Yêu cầu bổ sung hồ sơ"),
    TRANSFER_REJECTED(19,  "14","Từ chối điều chuyển"),
    SUBMITTED_GL(20,  "14","Đã gửi GL"),
    IS_ACTIVE(21,  "21","Đang hoạt động"),
    IN_ACTIVE(22,  "22","Ngừng hoạt động"),
    SYSTEM_FILE(99,  "99","File hệ thống sinh "),
    TAO_DIEU_CHUYEN_NGAM(2107,  "2107","Khởi tạo lênh điều chuyển ngầm từ điều chuyển trong đơn vị");

    private final int value;
    private final String glValue;
    private final String description;

    Status(int value, String glValue ,String description) {
        this.value = value;
        this.glValue = glValue;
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



    private static final Map<Integer, String> valueToDescriptionMap = new HashMap<>();

    static {
        for (Status status : Status.values()) {
            valueToDescriptionMap.put(status.value, status.description);
        }
    }

    public static String getDescriptionByValue(int value) {
        String description = valueToDescriptionMap.get(value);
        if (description == null) {
            throw new IllegalArgumentException("Invalid status value: " + value);
        }
        return description;
    }
}
