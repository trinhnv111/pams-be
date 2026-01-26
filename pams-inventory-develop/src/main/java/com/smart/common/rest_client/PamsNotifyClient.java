package com.smart.common.rest_client;

import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;
import com.smart.client.utils.ResponseData;
import com.smart.common.approval_process.model.dto.MailRequestDTO;
import com.smart.common.approval_process.model.dto.UploadFileResponseDTO;

@HttpExchange(url = "${custom.properties.url-base-pams-notify}")
public interface PamsNotifyClient{

    @GetExchange(value = "/v1.0/mail/upload-multiple-files-to-centralized-email")
    ResponseData<UploadFileResponseDTO> uploadFile(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader);

    @PostExchange(value = "/v1.0/mail/send")
    ResponseData<Boolean> sendMailWithHeader(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,@RequestBody MailRequestDTO request);
}
