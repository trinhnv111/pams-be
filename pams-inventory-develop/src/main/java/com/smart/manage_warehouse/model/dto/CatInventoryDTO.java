package com.smart.manage_warehouse.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CatInventoryDTO {
     String commodityCodeL2;
     String commodityNameL2;
     Integer inventoryQuantity;
     LocalDateTime warehouseCreated;
     BigDecimal unitPrice;
     String warehouseCode;
     Integer warehouseId;

     public CatInventoryDTO(Integer warehouseId, String commodityCodeL2, String commodityNameL2, Long inventoryQuantity) {
          this.warehouseId = warehouseId;
          this.commodityCodeL2 = commodityCodeL2;
          this.commodityNameL2 = commodityNameL2;
          this.inventoryQuantity = inventoryQuantity.intValue();
     }

     public CatInventoryDTO(String commodityCodeL2, String commodityNameL2, Integer inventoryQuantity) {
          this.commodityCodeL2 = commodityCodeL2;
          this.commodityNameL2 = commodityNameL2;
          this.inventoryQuantity = inventoryQuantity;
     }

     public CatInventoryDTO(String warehouseCode, LocalDateTime warehouseCreated, Integer inventoryQuantity, BigDecimal unitPrice) {
          this.warehouseCode = warehouseCode;
          this.warehouseCreated = warehouseCreated;
          this.inventoryQuantity = inventoryQuantity;
          this.unitPrice = unitPrice;
     }
}

