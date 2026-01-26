package com.smart.transfer.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "wh_History")
public class TransferHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "HistoryID")
    private Integer historyId;

    @Column(name = "RecordID", nullable = false, length = 256)
    private String recordId;

    @Column(name = "ChangeDate", nullable = false)
    private LocalDateTime changeDate;

    @Column(name = "ChangeType", length = 50)
    private String changeType;

    @Column(name = "ChangeBy", length = 256)
    private String changeBy;

    @Column(name = "Description", length = 500)
    private String description;

    @Column(name = "Status")
    private Integer status;
}
