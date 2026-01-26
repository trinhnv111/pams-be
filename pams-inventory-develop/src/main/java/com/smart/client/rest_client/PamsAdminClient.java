package com.smart.client.rest_client;

import com.smart.client.rest_client.response.GetPermissionDTO;
import com.smart.client.utils.ResponseData;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.List;

@HttpExchange(url = "${custom.properties.url-base-pams-admin}")
public interface PamsAdminClient {

    @GetExchange(value = "/global/check-permission")
    void checkPermission(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader, @RequestParam() String resourceId, @RequestParam() String resourceCode, @RequestParam() String uri, @RequestParam() String scope, @RequestParam() String username, @RequestParam(required = false) String appCode);

    @GetExchange(value = "/global/get-permission")
    ResponseData<List<GetPermissionDTO>> getPermission(@RequestParam() String username,
                                                       @RequestParam() String resourceCode,
                                                       @RequestParam() String scope);

}
