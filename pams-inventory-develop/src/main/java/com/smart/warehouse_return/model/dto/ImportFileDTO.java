package com.smart.warehouse_return.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ImportFileDTO {
    private Integer stt;
    private String code;
    private Integer idCard;
}
