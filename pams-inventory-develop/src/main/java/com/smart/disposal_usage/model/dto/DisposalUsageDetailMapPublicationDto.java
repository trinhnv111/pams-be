package com.smart.disposal_usage.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DisposalUsageDetailMapPublicationDto {
    private Long detailId;
    private String codeThe;
    private String tenThe;
    private String noiIn;
    private Integer idKho;
    private Integer slXuat;
    private String commondityConfigCode;
    private String codeAnPham;
    private BigDecimal tyLe;
    private Long idAnPham;
    private String tenAnPham;
    private LocalDateTime ngayTao;
    private Integer rn;
    private Integer sLAnPhamNhapKho ;
    private Integer sLAnPhamDaXuat ;
}
