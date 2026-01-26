package com.smart.receipt.data.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvGoodsReceiptNoteDetailCustom {

    private Long assignmentID;
    private String assignmentCode;
    private Long goodsReceiptNoteID;
    private String code;
    private Integer contractID;
    private String contractNo;
    private Integer deleted;
    private Integer status;


}
