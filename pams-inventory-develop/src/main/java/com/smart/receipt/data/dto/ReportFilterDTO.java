package com.smart.receipt.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.smart.receipt.data.entity.inv.InvCommon;
import com.smart.receipt.data.entity.inv.InvWarehouse;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportFilterDTO {
    private List<InvCommon> typeCard;
    private List<InvCommon> typeProduct;
    private List<InvCommon> typeInputForm;
    private List<InvCommon> material;
    private List<InvCommon> cardName;
    private List<InvWarehouse> warehouse;
}
