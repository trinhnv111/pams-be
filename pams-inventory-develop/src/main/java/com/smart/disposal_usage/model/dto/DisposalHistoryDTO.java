package com.smart.disposal_usage.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.smart.disposal_usage.model.entity.DisposalHistory;

import java.time.LocalDateTime;
import java.util.Arrays;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DisposalHistoryDTO {
    private Integer historyId;
    private String recordId;
    private LocalDateTime changeDate;
    private String changeType;
    private String changeBy;
    private String description;
    private String status;

    public DisposalHistoryDTO(DisposalHistory disposalHistory) {
        this.historyId = disposalHistory.getHistoryId();
        this.recordId = disposalHistory.getRecordId();
        this.changeDate = disposalHistory.getChangeDate();
        this.changeType = disposalHistory.getChangeType();
        this.changeBy = disposalHistory.getChangeBy();
        this.description = disposalHistory.getDescription();
        this.status = StatusHistory.getDescription(disposalHistory.getStatus());
    }

    private enum StatusHistory {
        CREATED(1, "1","Tạo mới"),
        SEND_APPROVAL(2, "2","Trình ký/Trình phê duyệt"),
        REJECTED(3,  "3","Từ chối Trình ký/Trình phê duyệt"),
        APPROVAL(4, "4", "Phê duyệt Trình ký/Trình phê duyệt"),
        ADDITIONAL_DOCUMENTS(5, "5","Bổ sung hồ sơ"),
        WAITING_ACCOUNTING(6, "6", "Chờ hạch toán"),
        DOCUMENT_REJECTED(7, "7","Từ chối hồ sơ"),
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

        ;
        final int value;
        final String valueStr;
        final String description;

        StatusHistory(int value, String valueStr, String description) {
            this.value = value;
            this.valueStr = valueStr;
            this.description = description;
        }
        public static String getDescription(int value) {
            return Arrays.stream(values())
                    .filter(s -> s.value == value)
                    .map(s -> s.description)
                    .findFirst()
                    .orElse("Không xác định");
        }
    }

}

