package com.smart.common.rest_client;

import com.smart.client.redis.CacheConst;
import com.smart.common.rest_client.model.response.OrganizationAdminResponse;
import jakarta.ws.rs.core.HttpHeaders;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import com.smart.client.utils.ResponseData;
import com.smart.common.rest_client.model.response.AdmEmpDTO;
import com.smart.common.rest_client.model.response.GetPermissionDTO;
import com.smart.inventory.dto.page_custom.PageResponse;
import com.smart.inventory.dto.response.EmployeeResponse;

import java.util.List;

@HttpExchange(url = "${custom.properties.url-base-pams-admin}")
public interface MsPamsAdminClient{

    @GetExchange(url = "/users/{userName}")
    @Cacheable(cacheNames = CacheConst.MS_ASSET_TRANSACTION_GET_USER_INFO, key = "#userName")
    ResponseData<AdmEmpDTO> getUserByUserName(@RequestHeader(("resourceCode")) String code, @PathVariable String userName);

    @GetExchange(url = "/users/{userName}")
    ResponseData<AdmEmpDTO> getUserByAdminToken(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader, @PathVariable String userName);

    @GetExchange(value = "/global/check-permission")
    @Cacheable(cacheNames = CacheConst.MS_CORE_PAMS_PERMISSION_CACHE)
    void checkPermission(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,
                         @RequestParam(required = false) String resourceId,
                         @RequestParam() String resourceCode,
                         @RequestParam() String uri,
                         @RequestParam() String scope,
                         @RequestParam() String username,
                         @RequestParam(required = false) String appCode);

    @GetExchange(value = "/global/get-permission")
    @Cacheable(cacheNames = CacheConst.MS_CORE_PAMS_GET_PERMISSION_CACHE)
    ResponseData<List<GetPermissionDTO>> getPermission(@RequestParam() String username,
                                                       @RequestParam() String resourceCode,
                                                       @RequestParam() String scope);

    @GetExchange("/adm-employee/search")
    PageResponse<EmployeeResponse> searchEmployees(
            @RequestParam(required = false) String search,
            @RequestParam Integer page,
            @RequestParam Integer size,
            @RequestParam Integer organizationID,
            @RequestParam Integer isLeader
    );
    @GetExchange(url = "/users/{userName}")
    ResponseData<AdmEmpDTO> getInfoUserByUserName(@RequestHeader(("resourceCode")) String code, @PathVariable String userName);
    @GetExchange(url = "/organization/search")
    PageResponse<OrganizationAdminResponse> getOrganization();
}
