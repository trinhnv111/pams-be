package com.smart.inventory.controllers;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.ws.rs.core.MediaType;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.smart.constants.Role;
import com.smart.common.approval_process.model.request.BaseRequest;
import com.smart.client.utils.ResponseUtils;
import com.smart.inventory.dto.EmployeeRequest;
import com.smart.inventory.services.CommonService;

@RestController
@RequiredArgsConstructor
@RequestMapping(Role.V1_WH_INVENTORY_FILE + "/common")
public class CommonController {

    private final CommonService commonService;

    @GetMapping(value = "/search-warehouse")
//    @CheckPermission(uri = Role.V1_WH_INVENTORY_FILE + "/common/search-warehouse", scope = Role.Scope.SCOPE_VIEW)
    public Object searchWarehouse(@Validated BaseRequest request) {
        return ResponseUtils.success(commonService.searchWarehouse(request));
    }

    @GetMapping(value = "/search-employee", produces = MediaType.APPLICATION_JSON)
    @SuppressFBWarnings(
            value = "OBL_UNSATISFIED_OBLIGATION_EXCEPTION_EDGE",
            justification = "Body được kiểm soát và xác thực rõ ràng từ UI"
    )
//    @CheckPermission(uri = Role.V1_WH_INVENTORY_FILE + "/common/search-employee", scope = Role.Scope.SCOPE_VIEW)
    public Object searchEmployee(@Validated EmployeeRequest request) {
        return ResponseUtils.success(commonService.searchEmployees(request));
    }

    @GetMapping(value = "/search-commodity-category", produces = MediaType.APPLICATION_JSON)
//    @CheckPermission(uri = Role.V1_WH_INVENTORY_FILE + "/common/search-commodity-category", scope = Role.Scope.SCOPE_VIEW)
    public Object searchCommodityCategory(@Validated BaseRequest request) {
        return ResponseUtils.success(commonService.searchCommodityCategories(request));
    }

    @GetMapping(value = "/search-organization", produces = MediaType.APPLICATION_JSON)
//    @CheckPermission(uri = Role.V1_WH_INVENTORY_FILE + "/common/search-organization", scope = Role.Scope.SCOPE_VIEW)
    public Object searchOrganization(@Validated BaseRequest request) {
        return ResponseUtils.success(commonService.searchOrganizations(request));
    }
}



