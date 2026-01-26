package com.smart.inventory.services;

import org.springframework.data.domain.Page;
import com.smart.common.approval_process.model.request.BaseRequest;
import com.smart.common.rest_client.model.response.OrganizationResponse;
import com.smart.inventory.dto.EmployeeRequest;
import com.smart.inventory.dto.response.CommodityCategoryResponse;
import com.smart.inventory.dto.response.EmployeeResponse;

public interface CommonService {

    Object searchWarehouse(BaseRequest request);

    Page<EmployeeResponse> searchEmployees(EmployeeRequest request);

    Page<CommodityCategoryResponse> searchCommodityCategories(BaseRequest request);

    Page<OrganizationResponse> searchOrganizations(BaseRequest request);
}

