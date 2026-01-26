package com.smart.transfer.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Table(name = "wh_TransferInfo")
public class TransferInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transferInfoID")
    private Integer transferInfoID;

    @Column(name = "transferDetailsID")
    private Integer transferDetailsID;

    @Size(max = 250)
    @Column(name = "orderCode", length = 250)
    private String orderCode;

    @Size(max = 250)
    @Column(name = "salesChannel", length = 250)
    private String salesChannel;

    @Size(max = 250)
    @Column(name = "oldStatus", length = 250)
    private String oldStatus;

    @Size(max = 250)
    @Column(name = "newStatus", length = 250)
    private String newStatus;

    @Column(name = "createdDate", nullable = false)
    private LocalDateTime createdDate = LocalDateTime.now();

    @Size(max = 250)
    @Column(name = "reason", length = 250)
    private String reason;

    @Size(max = 250)
    @Column(name = "processingStatus", length = 250)
    private String processingStatus;

    @Size(max = 250)
    @Column(name = "description", length = 250)
    private String description;

    @Size(max = 250)
    @Column(name = "executor", length = 250)
    private String executor;

    @Size(max = 250)
    @Column(name = "customerName", length = 250)
    private String customerName;

    @Size(max = 250)
    @Column(name = "levelPID", length = 250)
    private String levelPID;

    @Size(max = 250)
    @Column(name = "customerCode", length = 250)
    private String customerCode;

    @Size(max = 250)
    @Column(name = "embossedName", length = 250)
    private String embossedName;

    @Size(max = 250)
    @Column(name = "cardNumber", length = 250)
    private String cardNumber;

    @Column(name = "limitAmount")
    private BigDecimal limitAmount;

    @Size(max = 250)
    @Column(name = "issuanceMethod", length = 250)
    private String issuanceMethod;

    @Column(name = "issuanceFee", length = 250)
    private String  issuanceFee;  //huydq - SSV - 12/05 - bug mantis 0004409

    @Column(name = "annualFee", length = 250)
    private String annualFee; //huydq - SSV - 12/05 - bug mantis 0004409

    @Column(name = "issuanceDate")
    private LocalDateTime issuanceDate;

    @Column(name = "encryptionDate")
    private LocalDateTime encryptionDate;

    @Size(max = 250)
    @Column(name = "cardDeliveryAddress", length = 250)
    private String cardDeliveryAddress;

    @Size(max = 250)
    @Column(name = "status", length = 250)
    private String status;

    @Size(max = 250)
    @Column(name = "issuanceChannel", length = 250)
    private String issuanceChannel;

    @Size(max = 250)
    @Column(name = "businessProgram", length = 250)
    private String businessProgram;

    @Size(max = 250)
    @Column(name = "profileStatus", length = 250)
    private String profileStatus;

    @Size(max = 250)
    @Column(name = "cardType", length = 250)
    private String cardType;

    @Size(max = 250)
    @Column(name = "linkedCardMHV", length = 250)
    private String linkedCardMHV;

    @Size(max = 250)
    @Column(name = "linkedCardNHL", length = 250)
    private String linkedCardNHL;

    @Size(max = 250)
    @Column(name = "caseID", length = 250)
    private String caseID;

    @Column(name = "originalCardPrice", length = 250)
    private BigDecimal  originalCardPrice;

    @Column(name = "newCardPrice", length = 250)
    private BigDecimal  newCardPrice;

    @Size(max = 250)
    @Column(name = "cardSerial", length = 250)
    private String cardSerial;

    @Column(name = "Deleted")
    private Integer deleted;

    @Transient
    private String keyMapping;

}
