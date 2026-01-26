package com.smart.common.rest_client;

import com.smart.client.utils.ResponseData;
import com.smart.common.approval_process.model.dto.AdmAttachment;
import com.smart.common.approval_process.model.dto.AdmAttachmentDTO;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.List;

@HttpExchange(url = "${custom.properties.url-base-pams-ecm}")
public interface ECMClient {
    @PostExchange(value = "/v1.0/ecm/upload-file", contentType = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseData<List<AdmAttachment>> uploadFile(@RequestPart("files") List<MultipartFile> files, @RequestParam("data") String dataRequest);

    @PostExchange(value = "/v1.0/ecm/upload-file", contentType = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseData<List<AdmAttachment>> uploadFileWithHeader(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader, @RequestPart("files") List<MultipartFile> files, @RequestParam("data") String dataRequest);

    @PostExchange(value = "/v1.0/ecm/attachment/search", contentType = MediaType.APPLICATION_JSON_VALUE)
    ResponseData<Page<AdmAttachmentDTO>> search(@RequestParam Long refId, @RequestParam Long refType, @RequestParam Long page, @RequestParam Long size);

    @PostExchange(url = "/v1.0/ecm/delete-files", contentType = MediaType.APPLICATION_JSON_VALUE)
    void deleteFile(@RequestBody List<Long> id);

    @GetExchange(url = "/v1.0/ecm/download-file/{id}")
    byte[] downloadFile(@PathVariable Integer id);

    @PostExchange(value = "/v1.0/ecm/upload-file", contentType = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseData<List<AdmAttachment>> uploadFileLogError(@RequestPart("files") List<MultipartFile> files,
                                                         @RequestParam("data") String dataRequest,
                                                         @RequestHeader("Authorization") String token,
                                                         @RequestHeader("resourceCode") String resourceCode,
                                                         @RequestHeader("resourceId") String resourceId,
                                                         @RequestHeader("clientMessageId") String clientMessageId);

}