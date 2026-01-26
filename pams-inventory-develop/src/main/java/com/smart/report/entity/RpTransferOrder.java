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
@Table(name = "wh_TransferOrders")
public class RpTransferOrder extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TransferOrderID", nullable = false)
    private Integer id;

    @Size(max = 50)
    @Nationalized
    @Column(name = "Code", length = 50)
    private String code;

    @Column(name = "FromWarehouseID")
    private Integer fromWarehouseID;

    @Column(name = "ToWarehouseID")
    private Integer toWarehouseID;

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

    @Column(name = "TransferOrderDTG")
    private Instant transferOrderDTG;

    @Size(max = 256)
    @Nationalized
    @Column(name = "OrganizationName", length = 256)
    private String organizationName;

    @Size(max = 50)
    @Nationalized
    @Column(name = "TransferType", length = 50)
    private String transferType;

    @Size(max = 256)
    @Nationalized
    @Column(name = "TransferBase", length = 256)
    private String transferBase;

    @Size(max = 500)
    @Nationalized
    @Column(name = "TransferReason", length = 500)
    private String transferReason;

    @Size(max = 50)
    @Nationalized
    @Column(name = "TransferCardType", length = 50)
    private String transferCardType;

}