package com.smart.common.approval_process.model.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
public class TransferOrderEmailDTO {
    private String code;
    private String transferBase;
    private Long dcQuantityTransfer;
    public TransferOrderEmailDTO(String code, String transferBase, Long dcQuantityTransfer){
        this.code = code;
        this.transferBase = transferBase;
        this.dcQuantityTransfer = dcQuantityTransfer;
    }
}
