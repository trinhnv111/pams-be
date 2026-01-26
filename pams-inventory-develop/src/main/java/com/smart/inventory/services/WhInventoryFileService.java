package com.smart.inventory.services;

import com.smart.client.utils.BaseResponseFile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import com.smart.inventory.dto.request.ConditionExportInventory;
import com.smart.inventory.dto.request.SearchWhInventoryFileRequest;
import com.smart.inventory.dto.request.UploadInventoryFileRequest;

import java.io.IOException;

public interface WhInventoryFileService {

    Object save(UploadInventoryFileRequest request, MultipartFile multipartFile);

    Object search(SearchWhInventoryFileRequest request);

    ResponseEntity<byte[]> export(ConditionExportInventory conditionExportInventory) throws IOException;

    Object details(Integer id, Integer type);

    void uploadFile(MultipartFile file, Integer id);

    ResponseEntity<byte[]> exportInventoryInCNOrPGD(ConditionExportInventory conditionExportInventory);

    BaseResponseFile downloadAttachment(Long attachmentId);
}


