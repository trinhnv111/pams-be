package com.smart.disposal_usage.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageDetails;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageOrders;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class LiquidationDto {

    private Long orderId;
    private String code;
    private Integer commodityTypeCategoryId;
    private Integer warehouseId;
    private Integer quantity;
    private Integer quantityUsed;
    private Integer unitPrice;
    private Integer totalAmount;
    private String costReceivingUnitCode;
    private String receivingUnit;
    private String content;
    private String disposalType;
    private Integer totalUsedQuantity;
    private String tag;
    private Integer disposalQuantity;


    private List<GoodsInventoryDTO> inventoryList = new ArrayList<>();

    private DisposalWhDisposalUsageOrders whDisposalUsageOrders = new DisposalWhDisposalUsageOrders();

    private DisposalWhDisposalUsageDetails whDisposalUsageDetails = new DisposalWhDisposalUsageDetails();

    public LiquidationDto(DisposalWhDisposalUsageOrders whDisposalUsageOrders, DisposalWhDisposalUsageDetails whDisposalUsageDetails) {
        this.whDisposalUsageOrders = whDisposalUsageOrders;
        this.whDisposalUsageDetails = whDisposalUsageDetails;
    }
}
