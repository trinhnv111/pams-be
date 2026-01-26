package com.smart.warehouse.model.request;

import lombok.*;
import lombok.experimental.FieldDefaults;
import com.smart.common.enums.ProductType;
import com.smart.common.enums.Status;
import com.smart.common.enums.WarrantyForm;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AssignmentProductRequest {
    Integer assignmentId;
    Integer contractProductId;
    ProductType productType;
    Integer commodityTypeCategoryIdL1;
    Integer commodityTypeCategoryIdL2;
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
}