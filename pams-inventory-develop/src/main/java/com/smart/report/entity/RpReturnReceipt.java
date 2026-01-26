package com.smart.report.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;
import com.smart.common.BaseEntity;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "wh_ReturnReceipt")
public class RpReturnReceipt extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ReturnReceiptID", nullable = false)
    private Integer id;

    @Size(max = 50)
    @Nationalized
    @Column(name = "Code", length = 50)
    private String code;

    @Column(name = "WarehouseID")
    private Integer warehouseID;

    @Column(name = "CreatedByID")
    private Integer createdByID;

    @Size(max = 250)
    @Nationalized
    @Column(name = "CreatedFullName", length = 250)
    private String createdFullName;

    @Size(max = 256)
    @Nationalized
    @Column(name = "ApproverBy", length = 256)
    private String approverBy;

    @Size(max = 256)
    @Nationalized
    @Column(name = "ApproverFullName", length = 256)
    private String approverFullName;

    @Column(name = "ApproverDTG")
    private Instant approverDTG;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "SaveDraft")
    private Integer saveDraft;

    @Size(max = 50)
    @Column(name = "ReturnBase", length = 50)
    private String returnBase;

    @Nationalized
    @Lob
    @Column(name = "ReturnReason")
    private String returnReason;

    @Size(max = 50)
    @Column(name = "TypeID", length = 50)
    private String typeID;

}