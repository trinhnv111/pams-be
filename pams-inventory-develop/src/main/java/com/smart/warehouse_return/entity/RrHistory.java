package com.smart.warehouse_return.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "wh_History")
public class RrHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "HistoryID", nullable = false)
    private Integer historyId;

    @Column(name = "recordId")
    private String recordId;

    @Column(name = "ChangeDate")
    private LocalDateTime changeDate;

    @Column(name = "ChangeType")
    private String changeType;

    @Column(name = "ChangeBy")
    private String changeBy;

    @Column(name = "Description")
    private String description;

    @Column(name = "Status")
    private Integer status;

}
