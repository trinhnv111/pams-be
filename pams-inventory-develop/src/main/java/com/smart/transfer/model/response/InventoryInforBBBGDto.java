package com.smart.transfer.model.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Setter
public class InventoryInforBBBGDto {
    private String contractNo;
    private String BBBG;
    private LocalDateTime createdDTG;


    ///  26/04/2025 Mkhai BEGINNNNNNNN
    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    public static class IStellaPrice {
        public Long stellaPrice;
        public Long notStellaPrice;

    }
    ///  26/04/2025 Mkhai ENDDDDDDD
}

