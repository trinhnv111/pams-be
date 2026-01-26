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
@Table(name = "CardImportExcelTransferOrder")
public class CardImportExcelTransferOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "customerName", length = 255)
    private String customerName;

    @Column(name = "docId", length = 255)
    private String docId;

    @Column(name = "customerCode", length = 255)
    private String customerCode;

    @Column(name = "embossedName", length = 255)
    private String embossedName;

    @Column(name = "cardNumber", length = 255)
    private String cardNumber;

    @Column(name = "productType", length = 255)
    private String productType;

    @Column(name = "cardRank", length = 255)
    private String cardRank;

    @Column(name = "limitAmount", precision = 18, scale = 2)
    private BigDecimal limitAmount;

    @Column(name = "issuanceMethod", length = 100)
    private String issuanceMethod;

    @Column(name = "issuanceFee", length = 255)
    private String issuanceFee;

    @Column(name = "annualFee", length = 255)
    private String annualFee;

    @Column(name = "issuingBranchCode", length = 255)
    private String issuingBranchCode;

    @Column(name = "receivingBranchCode", length = 255)
    private String receivingBranchCode;

    @Column(name = "issuanceDate")
    private LocalDateTime issuanceDate;

    @Column(name = "encryptionDate")
    private LocalDateTime encryptionDate;

    @Column(name = "cardId", length = 255)
    private String cardId;

    @Column(name = "cardDeliveryAddress", length = 500)
    private String cardDeliveryAddress;

    @Column(name = "status", length = 255)
    private String status;

    @Column(name = "issuanceChannel", length = 255)
    private String issuanceChannel;

    @Column(name = "businessProgram", length = 255)
    private String businessProgram;

    @Column(name = "profileStatus", length = 255)
    private String profileStatus;

    @Column(name = "cardType", length = 255)
    private String cardType;

    @Column(name = "linkedCardMHV", length = 255)
    private String linkedCardMHV;

    @Column(name = "linkedCardNHL", length = 255)
    private String linkedCardNHL;

    @Column(name = "caseId", length = 255)
    private String caseId;

    @Column(name = "cardBlank", length = 255)
    private String cardBlank;

    @Column(name = "originalCardPrice", precision = 18, scale = 2)
    private BigDecimal originalCardPrice;

    @Column(name = "newCardPrice", precision = 18, scale = 2)
    private BigDecimal newCardPrice;

    @Column(name = "serialNumber", length = 255)
    private String serialNumber;

    @Column(name = "blankType", length = 255)
    private String blankType;

    @Column(name = "printLocation", length = 255)
    private String printLocation;

    @Column(name = "TransferOrderID")
    private Integer transferOrderID;

    @Column(name = "rowNum")
    private Integer rowNum;

    @Column(name = "logError", length = 1000)
    private String logError;

    @Column(name = "Code", length = 1000)
    private String code;

}
