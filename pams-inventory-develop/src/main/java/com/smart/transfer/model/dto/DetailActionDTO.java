package com.smart.transfer.model.dto;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DetailActionDTO {
    private Integer oldId;
    private Integer newId;
    private String action;
}
