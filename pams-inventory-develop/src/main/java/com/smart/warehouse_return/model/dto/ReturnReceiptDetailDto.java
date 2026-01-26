package com.smart.warehouse_return.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;


@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReturnReceiptDetailDto{
    Integer id;
    Integer tagReturn;
    String breadCrumbCode;
    String name;
    String code;
    String contractNo;
    String assignmentCode;
    BigDecimal price;
    Integer quantityReturn;
    Integer quantity;
    Integer status;
}
