package com.smart.transfer.model.response;
import com.smart.transfer.model.dto.TransferInventoryDTO;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.smart.transfer.entity.TransferInventory;

public class InventoryDto {


    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class InventoryResponse {
        private TransferInventory transferInventory;
        private TransferInventoryDTO transferInventoryDTO;
        private String SupplierName;
        private Integer supplierID;

    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class InventoryResponseFinal extends TransferInventory {
        private String SupplierName;
        private Integer supplierID;
    }


}

