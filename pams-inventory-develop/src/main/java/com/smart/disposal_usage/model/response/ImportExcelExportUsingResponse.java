package com.smart.disposal_usage.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import com.smart.disposal_usage.model.dto.InventoryDto;
import com.smart.disposal_usage.model.dto.WhPublicationDetailDto;

import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ImportExcelExportUsingResponse {
    private String warehouseId;
    private List<InventoryDto> listInventory;
    private List<WhPublicationDetailDto> listWhPublicationDetail;
    private byte[] errorFile;
    private String warehouseName;
    private String code;
}
