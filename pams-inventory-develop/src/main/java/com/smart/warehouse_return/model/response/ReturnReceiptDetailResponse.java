package com.smart.warehouse_return.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReturnReceiptDetailResponse {
    Integer id;
    String tagReturn;
    String commodityTypeCategoryCode;
    Integer commodityTypeCategoryId;
    String assignmentCode;
    BigDecimal unitPrice;
    Integer transferQuantity;
}
