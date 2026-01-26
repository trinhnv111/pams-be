package com.smart.warehouse.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import com.smart.common.enums.BaseDTO;
import com.smart.common.enums.ProductType;
import com.smart.common.enums.Status;
import com.smart.common.enums.WarrantyForm;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AssignmentProductDTO extends BaseDTO implements Serializable {
    Integer assignmentProductId;
    Integer assignmentId;
    Integer contractProductId;
    ProductType productType;
    Integer commodityTypeCategoryIdL1;
    String commodityNameL1;
    String commodityCodeL1;
    Integer commodityTypeCategoryIdL2;
    String commodityNameL2;
    String commodityCodeL2;
    String assetCode;
    String assetName;
    Integer totalQuantity;
    BigDecimal unitPrice;
    BigDecimal vat;
    String agencyName;
    Integer yearOfManufacturer;
    String manufacturer;
    LocalDateTime warrantyStartDTG;
    LocalDateTime warrantyEndDTG;
    Integer warrantyTime;
    String address;
    String phoneNumber;
    String systemCode;
    WarrantyForm warrantyForm;
    Integer quantity;
    String serialNumber;
    Status status;
    Boolean isEnough;
}
