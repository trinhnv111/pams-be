package com.smart.common.rest_client;

import com.smart.client.utils.ResponseData;
import com.smart.common.approval_process.model.dto.CheckFileUploadExistsDTO;
import com.smart.common.approval_process.model.dto.ExternalApprovalRequestDTO;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import com.smart.common.rest_client.model.moffice.ItgMofficeApprovalRequest;
import com.smart.common.rest_client.model.moffice.MOFileCommonUploadDTO;
import com.smart.common.rest_client.model.response.MOfficeResponse;

import java.util.List;

@HttpExchange(url = "${custom.properties.url-base-pams-moffice}")
public interface PamsMOfficeClient {

    @PostExchange(value = "/v1.0/mo/request-signing")
    ResponseData<MOfficeResponse> requestSigning(@RequestBody ItgMofficeApprovalRequest body);

    @PostExchange(value = "/v1.0/external-approval/approve")
    ResponseData<Object> requestSigningEx(@RequestBody ExternalApprovalRequestDTO body);

    @PostExchange(value = "/v1.0/mo/download-file")
    byte[] downloadFile(@RequestBody CheckFileUploadExistsDTO body);

    @PostExchange(value = "/v1.0/mo/upload-files", contentType = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseData<List<MOFileCommonUploadDTO>> uploadFile(@RequestPart("files") List<MultipartFile> files);
}
