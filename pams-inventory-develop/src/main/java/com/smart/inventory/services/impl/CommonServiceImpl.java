package com.smart.inventory.services.impl;


import com.smart.client.utils.Const;
import com.smart.client.utils.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import com.smart.client.exceptions.ApplicationException;
import com.smart.constants.Constant;
import com.smart.common.approval_process.model.request.BaseRequest;
import com.smart.common.rest_client.MsPamsAdminClient;
import com.smart.common.rest_client.PamsCommonClient;
import com.smart.common.rest_client.model.response.OrganizationResponse;
import com.smart.inventory.dto.EmployeeRequest;
import com.smart.inventory.dto.page_custom.Data;
import com.smart.inventory.dto.page_custom.PageResponse;
import com.smart.inventory.dto.response.CommodityCategoryResponse;
import com.smart.inventory.dto.response.EmployeeResponse;
import com.smart.inventory.repositories.CommonRepository;
import com.smart.inventory.services.CommonService;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommonServiceImpl implements CommonService {

    private final CommonRepository commonRepository;
    private final MsPamsAdminClient pamsAdminClient;
    private final PamsCommonClient pamsCommonClient;

    @Value("${env.call-api}")
    private String envCallApi;

    @Override
    public Object searchWarehouse(BaseRequest request) {
        return commonRepository.findAllPageWarehouse(request);
    }

    @Override
    public Page<EmployeeResponse> searchEmployees(EmployeeRequest request) {
        PageResponse<EmployeeResponse> response;
        try {
            response = pamsAdminClient.searchEmployees(
                    request.getSearch(), request.getPage(), request.getSize(),
                    7668, 0 /// Bổ sung sau 24
            );
        } catch (Exception ex) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Admin Error");
            log.error("Pams_Admin Error: {}", ex.getMessage());
            throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS ADMIN: " +  ex.getMessage());
        }
        Data<EmployeeResponse> data = response.getData();

        return new PageImpl<>(
                data.getContent(),
                PageRequest.of(data.getNumber(), data.getSize()),
                data.getTotalElements()
        );
    }

    @Override
    public Page<CommodityCategoryResponse> searchCommodityCategories(BaseRequest request) {
        return commonRepository.findAllPageCommodityCategory(request);
    }

    @Override
    public Page<OrganizationResponse> searchOrganizations(BaseRequest request) {
        PageResponse<OrganizationResponse> data;
        if (Constant.EnvCallApi.MB.getEnv().equals(envCallApi)) {
            try {
                data = pamsCommonClient.searchOrganization(request.getSearch(), request.getPage(), request.getSize());
                if (data == null) {
                    return null;
                }
            } catch (Exception e) {
                MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Common Error");
                log.error("Pams_Common Error : " + e.getMessage());
                throw new ApplicationException(e.getMessage());
            }
        } else {
            data = JsonUtil.fromJson(fakeJsoOrganization(), PageResponse.class);
        }
        return new PageImpl<>(data.getData().getContent(), PageRequest.of(request.getPage(),
                request.getSize()), data.getData().getTotalElements());
    }

    private String fakeJsonEmployee() {
        return """
                { "timestamp": "25-03-2025 17:05:56","clientMessageId": "40d3c484-f402-46f9-b7e8-ed35bb618e46","transactionId": "f3b751c1-bf15-4515-a9f9-2600d8a48acb","code": 200,"message": "Thành công!","data": {"content": [{"userName": "huydv.dbp","name": "Dương Văn Huy","employeeCode": "MB00003362","employeeId": 2049,"organizationID": 8631,"breadCrumb": "CN. Tây Hồ > PGD. Xuân Diệu > Ban giám đốc","organizationName": "Ban giám đốc","positionCode": "032.02.2W.00.TX1438","positionName": "CN. Tây Hồ-Phòng giao dịch Xuân Diệu-Ban giám đốc","codeGl": "032.02.2W.00","accountNo": "0510600063004","gender": 1,"status": 1,"email": "huydv.dbp@dev.mbbank.com","mobile": "0983663110","phone": ""},{"userName": "anhvt2","name": "Vũ Tuấn Anh","employeeCode": "MB00000608","employeeId": 2631,"organizationID": 9101,"breadCrumb": "CN. Tây Hồ > PGD. Lạc Long Quân > BP. Khách hàng Doanh nghiệp","organizationName": "BP. Khách hàng Doanh nghiệp","positionCode": "065.44.E6.EU.TX1637","positionName": "CN. Lào Cai-Phòng Khách hàng Doanh nghiệp","codeGl": "737.44.E6.ET","accountNo": "0650600031001","gender": 1,"status": 1,"email": "anhvt2@mbbank.com.vn","mobile": "0983384183","phone": ""},{"userName": "lienltk","name": "Lê Thị Kim Liên","employeeCode": "MB00000275","employeeId": 6077,"organizationID": 7754,"breadCrumb": "CN. Tây Hồ > Ban giám đốc","organizationName": "Ban giám đốc","positionCode": "TX1613","positionName": "CN. Tây Hồ-Khối Vận hành-Giám đốc Dịch vụ","codeGl": "...","accountNo": "0010600171009","gender": 2,"status": 1,"email": "lienltk@dev.mbbank.com","mobile": "0983358182","phone": ""}],"pageable": {"sort": {"empty": true,"sorted": false,"unsorted": true},"offset": 0,"pageNumber": 0,"pageSize": 3,"paged": true,"unpaged": false},"totalPages": 64,"last": false,"totalElements": 191,"size": 3,"number": 0,"sort": {"empty": true,"sorted": false,"unsorted": true},"first": true,"numberOfElements": 3,"empty": false} }
                """;
    }

    private String fakeJsoOrganization() {
        return """
                { "timestamp": "25-03-2025 16:37:22","clientMessageId": "b8ada926-7ee5-4f41-92dc-249035995722","transactionId": "a962ac41-2b1c-4ba3-bb2c-e66e36e39787","code": 200,"message": "Thành công!","data": {"content": [{"organizationId": 7547,"code": "M016006","name": "Phòng test 123","createdDtg": "2019-12-19T10:12:28.477+00:00","createdBy": "SYNC_HRIS","updatedDtg": "2023-04-20T10:25:55.767+00:00","updatedBy": "SYNC_HRIS","deleted": 0,"version": 8,"active": 1,"displayOrder": 2,"breadCrumb": "Phòng test 123","parentList": ",7547,","level": 1,"parentActive": 1,"codeGl": "112.00.00.00","hrisOrganizationId": "163241","hrisOrgLevelManage": 3,"codeGlKeToanNoiBo": "112.00.00.00"},{"organizationId": 7548,"code": "55","name": "CN. An Giang","description": "","createdDtg": "2019-12-19T10:12:28.483+00:00","createdBy": "SYNC_HRIS","updatedDtg": "2024-04-23T07:13:39.710+00:00","updatedBy": "nhungdth2","deleted": 0,"version": 8,"officeId": "","type": 2,"automationType": 0,"address": "","branchEmail": "","representative": "","active": 1,"displayOrder": 52,"effectiveStartDtg": "2012-12-24T17:00:00.000+00:00","fax": "","phone": "","mobile": "","breadCrumb": "CN. An Giang","parentList": ",7548,","level": 1,"parentActive": 1,"codeGl": "461.00.00.00","hrisOrganizationId": "55","donViId": 7548,"donViQltsId": 7548,"hrisOrgLevelManage": 0,"codeGlKeToanNoiBo": "461.00.00.00","codeGlAccount1": "461","codeGlAccount2": "00","codeGlAccount3": "00","codeGlAccount4": "00"}],"pageable": {"sort": {"empty": true,"sorted": false,"unsorted": true},"offset": 0,"pageNumber": 0,"pageSize": 2,"paged": true,"unpaged": false},"totalPages": 1045,"last": false,"totalElements": 2090,"size": 2,"number": 0,"sort": {"empty": true,"sorted": false,"unsorted": true},"first": true,"numberOfElements": 2,"empty": false} }
                """;
    }
}

