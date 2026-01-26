package com.smart.disposal_usage.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "wh_TransferOrders")
public class DisposalTransferOrdersEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TransferOrderID")
    private Integer transferOrderId;

    @Size(max = 50)
    @Column(name = "Code", length = 50)
    private String code;

    @Column(name = "FromWarehouseID")
    private Integer fromWarehouseId;

    @Column(name = "ToWarehouseID")
    private Integer toWarehouseId;

    @Size(max = 250)
    @Column(name = "CreatedFullName", length = 250)
    @Nationalized
    private String createdFullName;

    @Size(max = 256)
    @Column(name = "ApproverBy", length = 256)
    @Nationalized
    private String approverBy;

    @Size(max = 256)
    @Column(name = "ApproverFullName", length = 256)
    @Nationalized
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
    @Column(name = "OrganizationName", length = 256)
    @Nationalized
    private String organizationName;

    @Column(name = "TransferType")
    @Nationalized
    private String transferType;

    @Size(max = 256)
    @Column(name = "TransferBase")
    @Nationalized
    private String transferBase;

    @Size(max = 500)
    @Column(name = "TransferReason", length = 500)
    @Nationalized
    private String transferReason;

    @Size(max = 500)
    @Column(name = "TransferCardType", length = 500)
    @Nationalized
    private String transferCardType;
}
