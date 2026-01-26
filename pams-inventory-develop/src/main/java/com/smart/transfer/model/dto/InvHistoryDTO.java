package com.smart.transfer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.smart.common.enums.Status;
import com.smart.transfer.entity.TransferHistory;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InvHistoryDTO {
    private Integer historyId;
    private String recordId;
    private LocalDateTime changeDate;
    private String changeType;
    private String changeBy;
    private String description;
    private String status;

    public InvHistoryDTO(TransferHistory transferHistory) {
        this.historyId = transferHistory.getHistoryId();
        this.recordId = transferHistory.getRecordId();
        this.changeDate = transferHistory.getChangeDate();
        this.changeType = transferHistory.getChangeType();
        this.changeBy = transferHistory.getChangeBy();
        this.description = transferHistory.getDescription();
        try {
            this.status = Status.fromValue(transferHistory.getStatus()).getDescription();
        } catch (IllegalArgumentException e) {
            this.status = "Không xác định";
        }
    }
}
