package com.smart.inventory.repositories.custom;

import org.springframework.data.domain.Page;
import com.smart.inventory.dto.request.ConditionExportInventory;
import com.smart.inventory.dto.request.SearchWhInventoryFileRequest;
import com.smart.inventory.dto.response.ExportWarehouseInventoryResponse;
import com.smart.inventory.dto.response.InventoryAttachmentFileDto;
import com.smart.inventory.dto.response.InventoryFileResponse;

import java.util.List;

public interface WhInventoryFilesRepositoryCustom {
    String getSeqGenerateCode(String dataKey);

    Page<InventoryFileResponse> search(SearchWhInventoryFileRequest request);

    List<ExportWarehouseInventoryResponse> exportWarehouseInventory(ConditionExportInventory conditionExportInventory);
    List<ExportWarehouseInventoryResponse> exportWarehouseInventory1(ConditionExportInventory conditionExportInventory);

    List<InventoryAttachmentFileDto> findAttachmentById(Integer id, Integer type);
}
