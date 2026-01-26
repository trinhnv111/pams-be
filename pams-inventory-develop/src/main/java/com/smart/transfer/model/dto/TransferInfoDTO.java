package com.smart.transfer.model.dto;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class TransferInfoDTO {

    private Integer transferInfoID;
    private Integer transferDetailsID;
    private String orderCode;
    private String salesChannel;
    private String oldStatus;
    private String newStatus;
    private LocalDateTime createdDate ;
    private String reason;
    private String processingStatus;
    private String description;
    private String executor;
    private String customerName;
    private String levelPID;
    private String customerCode;
    private String embossedName;
    private String cardNumber;
    private BigDecimal limitAmount;
    private String issuanceMethod;
    private String  issuanceFee; //huydq - SSV - 12/05 - bug mantis 0004409
    private String annualFee; //huydq - SSV - 12/05 - bug mantis 0004409
    private LocalDateTime issuanceDate;
    private LocalDateTime encryptionDate;
    private String cardDeliveryAddress;
    private String status;
    private String issuanceChannel;
    private String businessProgram;
    private String profileStatus;
    private String cardType;
    private String linkedCardMHV;
    private String linkedCardNHL;
    private String caseID;
    private BigDecimal  originalCardPrice;
    private BigDecimal  newCardPrice;
    private String cardSerial;
    private Integer deleted;
}
