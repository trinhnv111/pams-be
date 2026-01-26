package com.smart.common.rest_client;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;
import com.smart.client.redis.CacheConst;
import com.smart.client.utils.ResponseData;
import com.smart.common.rest_client.model.response.OrganizationResponse;
import com.smart.inventory.dto.EmployeeRequest;
import com.smart.inventory.dto.page_custom.PageResponse;
import com.smart.inventory.dto.request.EmployeeDTO;
import com.smart.inventory.dto.response.EmployeeResponse;

import java.util.List;

@HttpExchange(url = "${custom.properties.url-base-pams-common}")
public interface PamsCommonClient{

    @GetExchange(value = "/v1.0/organization/{id}")
    @Cacheable(cacheNames = CacheConst.MS_ASSET_TRANSACTION_GET_ORG_INFO)
    ResponseData<OrganizationResponse> getOrgById(@RequestHeader(("resourceCode")) String code, @PathVariable Integer id);

    @PostExchange(value = "/v1.0/asm-employee-common/details")
    ResponseData<EmployeeResponse> getEmployeeByUsername(@RequestBody EmployeeDTO employeeDTO);

    @PostExchange(value = "/v1.0/asm-employee-common/get-employees")
    ResponseData<List<EmployeeResponse>> getEmployees(@RequestBody EmployeeRequest request);

    @GetExchange(value = "/v1.0/organization/get-all-level")
    PageResponse<OrganizationResponse> searchOrganization(@RequestParam(required = false) String search,
                                                                        @RequestParam Integer page,
                                                                        @RequestParam Integer size);
}
