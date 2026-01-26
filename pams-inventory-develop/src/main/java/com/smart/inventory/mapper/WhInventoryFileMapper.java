package com.smart.inventory.mapper;

import org.mapstruct.Mapper;
import com.smart.inventory.dto.request.UploadInventoryFileRequest;
import com.smart.inventory.dto.response.InventoryFileResponse;
import com.smart.inventory.entity.WhInventoryFiles;

@Mapper(componentModel = "spring")
public interface WhInventoryFileMapper {

    WhInventoryFiles toEntity(UploadInventoryFileRequest uploadInventoryFileRequest);
    
    InventoryFileResponse toResponse(WhInventoryFiles whInventoryFiles);

}
