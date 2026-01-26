package com.smart.inventory.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class InventoryFileResponse {

    private Integer id;
    private String warehouseName;
    private String checkLead;
    private LocalDateTime checkDate;
    private LocalDateTime closeDate;
    private Integer status;

}

