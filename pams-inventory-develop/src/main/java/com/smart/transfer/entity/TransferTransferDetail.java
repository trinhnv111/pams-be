package com.smart.transfer.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Nationalized;
import com.smart.common.BaseEntity;

import java.time.Instant;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Table(name = "wh_TransferDetails")
public class TransferTransferDetail extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TransferDetailsID")
    private Integer transferDetailsId;

    @Column(name = "TransferOrderID")
    private Integer transferOrderId;

    @Column(name = "InventoryId")
    private Integer inventoryId;

    @Size(max = 32)
    @Column(name = "Code", length = 32)
    private String code;

    @Size(max = 256)
    @Column(name = "Name", length = 256)
    @Nationalized
    private String name;

    @Size(max = 256)
    @Column(name = "NameCardPortal", length = 256)
    @Nationalized
    private String nameCardPortal;

    @Column(name = "commodityTypeCategoryId")
    private Integer commodityTypeCategoryId;

    @Column(name = "QuantityOrder")
    private Integer quantityOrder;

    @Column(name = "QuantityTransfer")
    private Integer quantityTransfer;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "ReceivingUnits")
    private String receivingUnits;

    @Column(name = "CodeReceivingUnits")
    private String codeReceivingUnits;

    @Column(name = "IssueDate")
    private Instant issueDate;


    @Column(name = "TempTag")
    private String tempTag;

    @Size(max = 250)
    @Column(name = "CurrentUnits", length = 250)
    @Nationalized
    private String currentUnits;

    @Size(max = 250)
    @Column(name = "CodeCurrentUnits", length = 250)
    @Nationalized
    private String codeCurrentUnits;

    @Size(max = 250)
    @Column(name = "IssuingUnits", length = 250)
    @Nationalized
    private String issuingUnits;

    @Size(max = 250)
    @Column(name = "CodeIssuingUnits", length = 250)
    @Nationalized
    private String codeIssuingUnits;

    @Size(max = 250)
    @Column(name = "Location", length = 250)
    @Nationalized
    private String location;

    @Column(name = "Transfer")
    private Boolean transfer;

    @Column(name = "KeyMapping", length = 100)
    private String keyMapping;


}

