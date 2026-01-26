package com.smart.disposal_usage.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.Date;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendAccounting {
    // Data excel File đề nghị hạch toán
    private String code;
    private BigDecimal xuatDung;
    private Double huyThe;
    private Date createdDTG;

}
