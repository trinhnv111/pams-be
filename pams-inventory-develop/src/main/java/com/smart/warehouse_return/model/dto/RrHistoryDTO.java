package com.smart.warehouse_return.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.smart.common.enums.Status;
import com.smart.warehouse_return.entity.RrHistory;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RrHistoryDTO {
    private Integer historyId;
    private String recordId;
    private LocalDateTime changeDate;
    private String changeType;
    private String changeBy;
    private String description;
    private String status;

    public RrHistoryDTO(RrHistory rrHistory) {
        this.historyId = rrHistory.getHistoryId();
        this.recordId = rrHistory.getRecordId();
        this.changeDate = rrHistory.getChangeDate();
        this.changeType = rrHistory.getChangeType();
        this.changeBy = rrHistory.getChangeBy();
        this.description = rrHistory.getDescription();
        try {
            this.status = Status.fromValue(rrHistory.getStatus()).getDescription();
        } catch (IllegalArgumentException e) {
            this.status = "Không xác định";
        }
    }
}
