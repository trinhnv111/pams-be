package vn.com.mbbank.template.ms.warehouse_return.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.client.exceptions.ApplicationException;
import com.smart.warehouse_return.controllers.RrReturnReceiptDetailControllers;
import com.smart.warehouse_return.model.dto.CommodityInfoDTO;
import com.smart.warehouse_return.model.dto.ContractOrderDTO;
import com.smart.warehouse_return.model.dto.ReturnReceiptDetailsDTO;
import com.smart.warehouse_return.model.request.ReturnReceiptDetailSearchRequest;
import com.smart.warehouse_return.services.RrReturnReceiptDetailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class RrReturnReceiptDetailControllersTest {

    @Mock
    private RrReturnReceiptDetailService rrReturnReceiptDetailService;

    @InjectMocks
    private RrReturnReceiptDetailControllers controller;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void testGetGlCode_Success() throws Exception {
        List<String> glCodes = Arrays.asList("GL1", "GL2");
        when(rrReturnReceiptDetailService.findAllByDistinctGlCode()).thenReturn(glCodes);

        mockMvc.perform(get("/v1.0/return-receipt-detail/get-gl-code"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0]").value("GL1"))
                .andExpect(jsonPath("$.data[1]").value("GL2"));
    }

    @Test
    void testGetNameCardPortal_Success() throws Exception {
        List<String> nameCardPortals = Arrays.asList("Portal1", "Portal2");
        when(rrReturnReceiptDetailService.findAllByDistinctNameCardPortal()).thenReturn(nameCardPortals);

        mockMvc.perform(get("/v1.0/return-receipt-detail/get-name-card-portal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0]").value("Portal1"))
                .andExpect(jsonPath("$.data[1]").value("Portal2"));
    }

    @Test
    void testGetWarehouseId_Success() throws Exception {
        when(rrReturnReceiptDetailService.findWarehouseIdByGlCode("GL1")).thenReturn(123);

        mockMvc.perform(get("/v1.0/return-receipt-detail/get-warehouse-id")
                        .param("glCode", "GL1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(123));
    }

    @Test
    void testFindInfoById_Success() throws Exception {
        CommodityInfoDTO commodityInfo = new CommodityInfoDTO("CODE1", "Name1", "Portal1");
        when(rrReturnReceiptDetailService.findInfoById(1)).thenReturn(commodityInfo);

        mockMvc.perform(get("/v1.0/return-receipt-detail/find-info-by-id")
                        .param("commodityTypeCategoryId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.code").value("CODE1"))
                .andExpect(jsonPath("$.data.name").value("Name1"))
                .andExpect(jsonPath("$.data.nameCardPortal").value("Portal1"));
    }

    @Test
    void testSaveOrUpdate_Success() throws Exception {
        List<ReturnReceiptDetailsDTO> dtoList = Collections.singletonList(new ReturnReceiptDetailsDTO());
        when(rrReturnReceiptDetailService.saveOrUpdate(any())).thenReturn("Success");

        mockMvc.perform(post("/v1.0/return-receipt-detail/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoList)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("Success"));
    }

    @Test
    void testSaveOrUpdate_ApplicationExceptionWithoutErrors() throws Exception {
        List<ReturnReceiptDetailsDTO> dtoList = Collections.singletonList(new ReturnReceiptDetailsDTO());
        ApplicationException ex = new ApplicationException("Error");
        when(rrReturnReceiptDetailService.saveOrUpdate(any())).thenThrow(ex);

        mockMvc.perform(post("/v1.0/return-receipt-detail/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoList)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Error"));
    }

    @Test
    void testSaveOrUpdate_GeneralException() throws Exception {
        List<ReturnReceiptDetailsDTO> dtoList = Collections.singletonList(new ReturnReceiptDetailsDTO());
        when(rrReturnReceiptDetailService.saveOrUpdate(any())).thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(post("/v1.0/return-receipt-detail/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoList)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Unexpected error"));
    }

    @Test
    void testImportHasTagFromExcel_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "test".getBytes());
        when(rrReturnReceiptDetailService.importHasTagFromExcel(any(), anyInt())).thenReturn("Success");

        mockMvc.perform(multipart("/v1.0/return-receipt-detail/save-details-has-tag/import/1")
                        .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("Success"));
    }

    @Test
    void testImportHasTagFromExcel_ApplicationExceptionWithErrorFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "test".getBytes());
        ApplicationException ex = new ApplicationException("Error", "error_file.xlsx".getBytes());
        when(rrReturnReceiptDetailService.importHasTagFromExcel(any(), anyInt())).thenThrow(ex);

        mockMvc.perform(multipart("/v1.0/return-receipt-detail/save-details-has-tag/import/1")
                        .file(file))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Content-Disposition", "form-data; name=\"attachment\"; filename=\"error_file.xlsx\""));
    }

    @Test
    void testImportHasTagFromExcel_ApplicationExceptionWithoutErrorFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "test".getBytes());
        ApplicationException ex = new ApplicationException("Error");
        when(rrReturnReceiptDetailService.importHasTagFromExcel(any(), anyInt())).thenThrow(ex);

        mockMvc.perform(multipart("/v1.0/return-receipt-detail/save-details-has-tag/import/1")
                        .file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Error"));
    }

    @Test
    void testImportHasTagFromExcel_GeneralException() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "test".getBytes());
        when(rrReturnReceiptDetailService.importHasTagFromExcel(any(), anyInt())).thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(multipart("/v1.0/return-receipt-detail/save-details-has-tag/import/1")
                        .file(file))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Unexpected error"));
    }

    @Test
    void testDownloadTemplateForCard_HasTagTrue() throws Exception {
        mockMvc.perform(get("/v1.0/return-receipt-detail/download-template")
                        .param("hasTag", "true"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=template_tai_nhap_co_id_the.xlsx"))
                .andExpect(header().string("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }

    @Test
    void testDownloadTemplateForCard_HasTagFalse() throws Exception {
        mockMvc.perform(get("/v1.0/return-receipt-detail/download-template")
                        .param("hasTag", "false"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=template_tai_nhap_khong_co_id_the.xlsx"))
                .andExpect(header().string("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }

    @Test
    void testGetReturnReceiptDetails_Success() throws Exception {
        ReturnReceiptDetailSearchRequest request = new ReturnReceiptDetailSearchRequest();
        request.setPage(0);
        request.setSize(10);
        Page<ReturnReceiptDetailsDTO> page = new PageImpl<>(Collections.singletonList(new ReturnReceiptDetailsDTO()));
        when(rrReturnReceiptDetailService.getReturnReceiptDetails(any(), any())).thenReturn(page);

        mockMvc.perform(post("/v1.0/return-receipt-detail/get-details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isArray());
    }

    @Test
    void testGetReturnReceiptDetails_ApplicationException() throws Exception {
        ReturnReceiptDetailSearchRequest request = new ReturnReceiptDetailSearchRequest();
        request.setPage(0);
        request.setSize(10);
        when(rrReturnReceiptDetailService.getReturnReceiptDetails(any(), any())).thenThrow(new ApplicationException("Error"));

        mockMvc.perform(post("/v1.0/return-receipt-detail/get-details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Error"));
    }

    @Test
    void testDeleteReturnReceiptDetail_Success() throws Exception {
        mockMvc.perform(delete("/v1.0/return-receipt-detail/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("Đã xóa chi tiết phiếu tái nhập thành công"));
    }

    @Test
    void testDeleteReturnReceiptDetail_ApplicationException() throws Exception {
        doThrow(new ApplicationException("Error")).when(rrReturnReceiptDetailService).deleteReturnReceiptDetail(anyInt());

        mockMvc.perform(delete("/v1.0/return-receipt-detail/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Error"));
    }

    @Test
    void testDeleteAllReturnReceiptDetails_Success() throws Exception {
        mockMvc.perform(delete("/v1.0/return-receipt-detail/receipt/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("Đã xóa tất cả chi tiết phiếu tái nhập thành công"));
    }

    @Test
    void testDeleteAllReturnReceiptDetails_ApplicationException() throws Exception {
        doThrow(new ApplicationException("Error")).when(rrReturnReceiptDetailService).deleteAllReturnReceiptDetails(anyInt());

        mockMvc.perform(delete("/v1.0/return-receipt-detail/receipt/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Error"));
    }

    @Test
    void testCheckTagExist_Success() throws Exception {
        Map<String, Object> result = new HashMap<>();
        result.put("exists", true);
        when(rrReturnReceiptDetailService.checkTagExist("TAG1")).thenReturn(result);

        mockMvc.perform(get("/v1.0/return-receipt-detail/check-tag-exist")
                        .param("tagId", "TAG1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.exists").value(true));
    }

    @Test
    void testGetCommodityInfoByName_Success() throws Exception {
        CommodityInfoDTO commodityInfo = new CommodityInfoDTO("CODE1", "Name1", "Portal1");
        when(rrReturnReceiptDetailService.getCommodityInfoByName("Portal1")).thenReturn(commodityInfo);

        mockMvc.perform(get("/v1.0/return-receipt-detail/get-commodity-info-by-name")
                        .param("nameCardPortal", "Portal1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.code").value("CODE1"))
                .andExpect(jsonPath("$.data.name").value("Name1"))
                .andExpect(jsonPath("$.data.nameCardPortal").value("Portal1"));
    }

    @Test
    void testGetLatestUnitPrice_Success() throws Exception {
        when(rrReturnReceiptDetailService.getLatestUnitPrice("CODE1")).thenReturn(BigDecimal.valueOf(100.0));

        mockMvc.perform(get("/v1.0/return-receipt-detail/get-latest-unit-price")
                        .param("commodityCode", "CODE1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(100.0));
    }

    @Test
    void testGetContractNosByNameCardPortal_Success() throws Exception {
        List<ContractOrderDTO> contracts = Collections.singletonList(new ContractOrderDTO("CONTRACT1", 1));
        when(rrReturnReceiptDetailService.findContractNosByNameCardPortal("Portal1", 1)).thenReturn(contracts);

        mockMvc.perform(get("/v1.0/return-receipt-detail/get-contract-nos-by-name")
                        .param("nameCardPortal", "Portal1")
                        .param("warehouseId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].contractNo").value("CONTRACT1"))
                .andExpect(jsonPath("$.data[0].orderId").value(1));
    }

    @Test
    void testGetExportInfo_Success() throws Exception {
        Map<String, Object> exportInfo = new HashMap<>();
        exportInfo.put("quantity", 100);
        when(rrReturnReceiptDetailService.getExportInfo(1)).thenReturn(exportInfo);

        mockMvc.perform(get("/v1.0/return-receipt-detail/get-export-info")
                        .param("orderId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.quantity").value(100));
    }

    @Test
    void testExportToExcelForAccountingRequest_Success() throws Exception {
        byte[] excelContent = "test".getBytes();
        when(rrReturnReceiptDetailService.exportToExcelForAccountingRequest(1)).thenReturn(excelContent);

        mockMvc.perform(post("/v1.0/return-receipt-detail/export-accounting-request/1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "form-data; name=\"attachment\"; filename=\"Accounting_Request_For_Re_Import_1.xlsx\""));
    }

    @Test
    void testExportToExcelForAccountingRequest_ApplicationException() throws Exception {
        doThrow(new ApplicationException("Error")).when(rrReturnReceiptDetailService).exportToExcelForAccountingRequest(1);

        mockMvc.perform(post("/v1.0/return-receipt-detail/export-accounting-request/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Error"));
    }

    @Test
    void testExportToExcelForAccountingRequest_GeneralException() throws Exception {
        doThrow(new RuntimeException("Unexpected error")).when(rrReturnReceiptDetailService).exportToExcelForAccountingRequest(1);

        mockMvc.perform(post("/v1.0/return-receipt-detail/export-accounting-request/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Lỗi khi xuất Excel: Unexpected error"));
    }

    @Test
    void testExportToExcelForReturnReport_Success() throws Exception {
        byte[] excelContent = "test".getBytes();
        when(rrReturnReceiptDetailService.exportToExcelForReturnReport(1)).thenReturn(excelContent);

        mockMvc.perform(post("/v1.0/return-receipt-detail/export-return-report/1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "form-data; name=\"attachment\"; filename=\"Return_Report_1.xlsx\""));
    }

    @Test
    void testExportToExcelForReturnReport_ApplicationException() throws Exception {
        doThrow(new ApplicationException("Error")).when(rrReturnReceiptDetailService).exportToExcelForReturnReport(1);

        mockMvc.perform(post("/v1.0/return-receipt-detail/export-return-report/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Error"));
    }

    @Test
    void testExportToExcelForReturnReport_GeneralException() throws Exception {
        doThrow(new RuntimeException("Unexpected error")).when(rrReturnReceiptDetailService).exportToExcelForReturnReport(1);

        mockMvc.perform(post("/v1.0/return-receipt-detail/export-return-report/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Lỗi khi xuất Excel báo cáo: Unexpected error"));
    }

    @Test
    void testExportToExcelForWarehouseReport_Success() throws Exception {
        byte[] excelContent = "test".getBytes();
        when(rrReturnReceiptDetailService.exportToExcelForWarehouseReport(1)).thenReturn(excelContent);

        mockMvc.perform(post("/v1.0/return-receipt-detail/export-warehouse-report/1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "form-data; name=\"attachment\"; filename=\"Warehouse_Return_Report_1.xlsx\""));
    }

    @Test
    void testExportToExcelForWarehouseReport_ApplicationException() throws Exception {
        doThrow(new ApplicationException("Error")).when(rrReturnReceiptDetailService).exportToExcelForWarehouseReport(1);

        mockMvc.perform(post("/v1.0/return-receipt-detail/export-warehouse-report/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Error"));
    }

    @Test
    void testExportToExcelForWarehouseReport_GeneralException() throws Exception {
        doThrow(new RuntimeException("Unexpected error")).when(rrReturnReceiptDetailService).exportToExcelForWarehouseReport(1);

        mockMvc.perform(post("/v1.0/return-receipt-detail/export-warehouse-report/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Lỗi khi xuất Excel báo cáo: Unexpected error"));
    }

    @Test
    void testExportToExcelForFeeReport_Success() throws Exception {
        byte[] excelContent = "test".getBytes();
        when(rrReturnReceiptDetailService.exportToExcelForFeeReport(1)).thenReturn(excelContent);

        mockMvc.perform(post("/v1.0/return-receipt-detail/export-fee-report/1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "form-data; name=\"attachment\"; filename=\"Refund_Fee_Statement1.xlsx\""));
    }

    @Test
    void testExportToExcelForFeeReport_ApplicationException() throws Exception {
        doThrow(new ApplicationException("Error")).when(rrReturnReceiptDetailService).exportToExcelForFeeReport(1);

        mockMvc.perform(post("/v1.0/return-receipt-detail/export-fee-report/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Error"));
    }

    @Test
    void testExportToExcelForFeeReport_GeneralException() throws Exception {
        doThrow(new RuntimeException("Unexpected error")).when(rrReturnReceiptDetailService).exportToExcelForFeeReport(1);

        mockMvc.perform(post("/v1.0/return-receipt-detail/export-fee-report/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Lỗi khi xuất Excel báo cáo: Unexpected error"));
    }

    @Test
    void testGetLatestUnitPublicationPrice_Success() throws Exception {
        when(rrReturnReceiptDetailService.getLatestUnitPublicationPrice("CODE1", "Location1")).thenReturn(BigDecimal.valueOf(200.0));

        mockMvc.perform(post("/v1.0/return-receipt-detail/get-latest-unit-publication-price")
                        .param("commodityCode", "CODE1")
                        .param("printLocation", "Location1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(200.0));
    }

    @Test
    void testGetLatestPersonalizedPrice_Success() throws Exception {
        when(rrReturnReceiptDetailService.getLatestPersonalizedPrice("CODE1")).thenReturn(BigDecimal.valueOf(300.0));

        mockMvc.perform(post("/v1.0/return-receipt-detail/get-latest-personalized-price")
                        .param("commodityCode", "CODE1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(300.0));
    }

    @Test
    void testExportDetailToExcel_Success() throws Exception {
        byte[] excelContent = "test".getBytes();
        when(rrReturnReceiptDetailService.exportDetailToExcel(1)).thenReturn(excelContent);

        mockMvc.perform(post("/v1.0/return-receipt-detail/export-detail-to-excel/1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "form-data; name=\"attachment\"; filename=\"Refund_Fee_Statement1.xlsx\""));
    }

    @Test
    void testExportDetailToExcel_ApplicationException() throws Exception {
        doThrow(new ApplicationException("Error")).when(rrReturnReceiptDetailService).exportDetailToExcel(1);

        mockMvc.perform(post("/v1.0/return-receipt-detail/export-detail-to-excel/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Error"));
    }

    @Test
    void testExportDetailToExcel_GeneralException() throws Exception {
        doThrow(new RuntimeException("Unexpected error")).when(rrReturnReceiptDetailService).exportDetailToExcel(1);

        mockMvc.perform(post("/v1.0/return-receipt-detail/export-detail-to-excel/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(13))
                .andExpect(jsonPath("$.message").value("Lỗi khi xuất Excel báo cáo: Unexpected error"));
    }
}