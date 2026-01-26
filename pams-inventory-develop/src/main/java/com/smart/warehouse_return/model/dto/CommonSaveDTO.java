package com.smart.warehouse_return.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CommonSaveDTO {
    private Integer id;
    private String commonName;
    private String commonCode;
    private String commonType;
}
