package com.smart.common.print_material.model.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PMCommonDto {
    private String commonType;
    private String commonCode;
    private String commonName;
}
