package com.smart.warehouse.model.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.smart.common.enums.Status;
import com.smart.warehouse.entity.WhHistory;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class HistoryDTO {
    private Integer historyId;
    private String recordId;
    private LocalDateTime changeDate;
    private String changeType;
    private String changeBy;
    private String description;
    private String status;

    public HistoryDTO(WhHistory whHistory) {
        this.historyId = whHistory.getHistoryId();
        this.recordId = whHistory.getRecordId();
        this.changeDate = whHistory.getChangeDate();
        this.changeType = whHistory.getChangeType();
        this.changeBy = whHistory.getChangeBy();
        this.description = whHistory.getDescription();

        try {
            this.status = Status.fromValue(whHistory.getStatus()).getDescription();
        } catch (IllegalArgumentException e) {
            this.status = "Không xác định";
        }
    }

}

