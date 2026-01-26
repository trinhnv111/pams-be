package com.smart.transfer.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.smart.client.utils.DateUtils;
import com.smart.client.validate.annotation.ExcludeField;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class TransferInventoryDTO {
    private Integer inventoryId;

    private Integer commodityTypeCategoryID;

    private Integer wareHouseID;

    private Integer goodsReceiptNoteDetailID;

    private String commodityTypeCategoryIDL1;

    private String commodityNameL1;

    private String commodityCodeL1;

    private String commodityTypeCategoryIDL2;

    private String commodityNameL2;

    private String commodityCodeL2;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal totalAmount;

    private String inventoryParentId;

    private Integer exportQuantity;

    private Integer active;

    private String nameCardPortal;

    private String inputCode;

    private Integer dcTransferDetailsID;

    private Integer deleted;

    private Integer version;

    private String createdBy;

    private LocalDateTime createdDTG;

    private String updatedBy;

    private LocalDateTime updatedDTG;

    private String transferBaseError;

}
