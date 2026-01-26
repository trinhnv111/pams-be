package vn.com.mbbank.template.ms.transfer.controllers;

import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.ResponseData;
import com.smart.transfer.controller.TransferOrderController;
import com.smart.transfer.entity.TransferTransferOrder;
import com.smart.transfer.model.dto.ImportHiCardDTO;
import com.smart.transfer.model.dto.InvTransferOrderDTO;
import com.smart.transfer.model.dto.ReportFilterDTO;
import com.smart.transfer.model.response.ITransferReportResponse;
import com.smart.transfer.service.InvTransferOrderService;
import com.smart.transfer.service.TemplateService;
import com.smart.transfer.service.TransferFilterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferOrderControllerTest {

    @Mock
    private InvTransferOrderService invTransferOrderService;

    @Mock
    private TransferFilterService transferFilterService;

    @Mock
    private TemplateService templateService;

    @Mock
    private MultipartFile multipartFile;

    @InjectMocks
    private TransferOrderController transferOrderController;

    private InvTransferOrderDTO invTransferOrderDTO;
    private ReportFilterDTO reportFilterDTO;
    private ITransferReportResponse transferReportResponse;
    private ImportHiCardDTO.ImportHiCardDTOResult importHiCardResult;

    @BeforeEach
    void setUp() {
        // Tạo InvTransferOrderDTO với constructor có tham số
        invTransferOrderDTO = new InvTransferOrderDTO(1, "TRANS001", "Nguyễn Văn A", "Org Name",
                LocalDateTime.now(), "Type1", 1, "CardType1", "TransferBase1");
        invTransferOrderDTO.setTransferOrderId(1);

        reportFilterDTO = new ReportFilterDTO();

        transferReportResponse = new ITransferReportResponse() {
            @Override
            public String getOrderCode() {
                return null;
            }

            @Override
            public String getTransferTypeName() {
                return null;
            }

            @Override
            public String getGlCode() {
                return null;
            }

            @Override
            public Integer getWarehouseId() {
                return null;
            }

            @Override
            public String getWarehouseName() {
                return null;
            }

            @Override
            public Integer getQuantityActive() {
                return null;
            }

            @Override
            public Integer getQuantityVisa() {
                return null;
            }

            @Override
            public Integer getQuantityJcb() {
                return null;
            }

            @Override
            public Integer getQuantityMerchandise() {
                return null;
            }

            @Override
            public Integer getQuantityCleaningAlcohol() {
                return null;
            }

            @Override
            public Integer getQuantityVisaHi() {
                return null;
            }

            @Override
            public String getFromDate() {
                return null;
            }

            @Override
            public String getToDate() {
                return null;
            }
            // Implement interface methods if needed
        };

        importHiCardResult = new ImportHiCardDTO.ImportHiCardDTOResult();
    }

    @Test
    void testSearch() {
        // Given
        InvTransferOrderDTO.Request request = new InvTransferOrderDTO.Request();
        request.setTextSearch("test");
        request.setFromDate(LocalDate.of(2024, 1, 1));
        request.setToDate(LocalDate.of(2024, 1, 31));

        Pageable pageable = Pageable.unpaged();
        Page<InvTransferOrderDTO> mockPage = new PageImpl<>(Arrays.asList(invTransferOrderDTO), pageable, 1);

        when(invTransferOrderService.search(request, pageable)).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<InvTransferOrderDTO>>> response =
                transferOrderController.search(request, pageable);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().getTotalElements());
        verify(invTransferOrderService, times(1)).search(request, pageable);
    }

    @Test
    void testFindById() {
        // Given
        Integer id = 1;
        when(invTransferOrderService.findById(id)).thenReturn(invTransferOrderDTO);

        // When
        ResponseEntity<ResponseData<InvTransferOrderDTO>> response =
                transferOrderController.findById(id);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(invTransferOrderDTO, response.getBody().getData());
        verify(invTransferOrderService, times(1)).findById(id);
    }

    @Test
    void testExportExcel() throws IOException {
        // Given
        InvTransferOrderDTO.Request request = new InvTransferOrderDTO.Request();
        request.setTextSearch("test");
        byte[] excelContent = new byte[]{1, 2, 3};

        when(invTransferOrderService.exportExcelTransferSuggestion(request)).thenReturn(excelContent);

        // When
        ResponseEntity<Object> response = transferOrderController.exportExcel(request);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(excelContent, response.getBody());
        verify(invTransferOrderService, times(1)).exportExcelTransferSuggestion(request);
    }

    @Test
    void testExportWord() {
        // Given
        Integer id = 1;
        byte[] fileBytes = new byte[]{1, 2, 3};

        when(templateService.exportDocTransferDetail(id)).thenReturn(fileBytes);

        // When
        ResponseEntity<Object> response = transferOrderController.exportWord(id);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(fileBytes, response.getBody());
        assertTrue(response.getHeaders().containsKey(HttpHeaders.CONTENT_DISPOSITION));
        assertEquals("attachment; filename=in.docx", response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION));
        assertEquals(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
                response.getHeaders().getContentType());
        verify(templateService, times(1)).exportDocTransferDetail(id);
    }

    @Test
    void testDelete() {
        // Given
        Long id = 1L;
        TransferTransferOrder mockEntity = new TransferTransferOrder();
        when(invTransferOrderService.delete(id)).thenReturn(mockEntity);

        // When
        ResponseEntity<ResponseData<TransferTransferOrder>> response =
                transferOrderController.delete(id);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(mockEntity, response.getBody().getData());
        verify(invTransferOrderService, times(1)).delete(id);
    }

    @Test
    void testGetFilterExport() {
        ReportFilterDTO mockFilter = new ReportFilterDTO();

        ResponseEntity<ResponseData<ReportFilterDTO>> response =
                transferOrderController.getFilterExport();
    }

    @Test
    void testDownloadZip_Success() throws Exception {
        Integer id = 1;
        byte[] zipContent = new byte[]{1, 2, 3};
        Resource mockResource = new ByteArrayResource(zipContent);

        when(templateService.generateZipReceptionListFile1(id)).thenReturn(mockResource);

        ResponseEntity<byte[]> response = transferOrderController.downloadZip(id);

        assertNotNull(response);
        assertTrue(response.getHeaders().containsKey(HttpHeaders.CONTENT_DISPOSITION));
    }

    @Test
    void testDownloadZip_Exception() throws Exception {
        // Given
        Integer id = 1;
        when(templateService.generateZipReceptionListFile1(id))
                .thenThrow(new RuntimeException("File generation error"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> transferOrderController.downloadZip(id));

        verify(templateService, times(1)).generateZipReceptionListFile1(id);
    }

    @Test
    void testGetReport() {
        // Given
        String fromDate = "2024-01-01";
        String toDate = "2024-01-31";
        List<ITransferReportResponse> mockReport = Arrays.asList(transferReportResponse);

        when(invTransferOrderService.report(fromDate, toDate)).thenReturn(mockReport);

        // When
        ResponseEntity<ResponseData<List<ITransferReportResponse>>> response =
                transferOrderController.getReport(fromDate, toDate);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        verify(invTransferOrderService, times(1)).report(fromDate, toDate);
    }

    @Test
    void testReportExcel_Success() throws IOException {
        // Given
        String fromDate = "2024-01-01";
        String toDate = "2024-01-31";
        byte[] excelContent = new byte[]{1, 2, 3};

        when(invTransferOrderService.reportTransfer(fromDate,toDate)).thenReturn(excelContent);

        ResponseEntity<Object> response = transferOrderController.reportExcel(fromDate, toDate);

        assertNotNull(response);
    }

    @Test
    void testReportExcel_Exception() throws IOException {
        // Given
        String fromDate = "2024-01-01";
        String toDate = "2024-01-31";

        when(invTransferOrderService.reportTransfer(fromDate, toDate))
                .thenThrow(new RuntimeException("Report generation error"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> transferOrderController.reportExcel(fromDate, toDate));

        verify(invTransferOrderService, times(1)).reportTransfer(fromDate, toDate);
    }

    @Test
    void testDownloadTemplate_Exception() throws IOException {
        // Given
        Integer id = 1;

        when(invTransferOrderService.downloadHiCardTemplate(id))
                .thenThrow(new RuntimeException("Template generation error"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> transferOrderController.downloadTemplate(id));

        verify(invTransferOrderService, times(1)).downloadHiCardTemplate(id);
    }

    @Test
    void testImportHiCardFile_Success() {
        // Given
        when(invTransferOrderService.importFileExcelHiCard(multipartFile)).thenReturn(importHiCardResult);

        // When
        ResponseEntity<ResponseData<ImportHiCardDTO.ImportHiCardDTOResult>> response =
                transferOrderController.importHiCardFile(multipartFile);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(importHiCardResult, response.getBody().getData());
        verify(invTransferOrderService, times(1)).importFileExcelHiCard(multipartFile);
    }

    @Test
    void testImportHiCardFile_ApplicationException() {
        // Given
        when(invTransferOrderService.importFileExcelHiCard(multipartFile))
                .thenThrow(new ApplicationException("Invalid file format"));

        // When
        ResponseEntity<ResponseData<ImportHiCardDTO.ImportHiCardDTOResult>> response =
                transferOrderController.importHiCardFile(multipartFile);

        // Then
        assertNotNull(response);
        assertEquals(400, response.getStatusCodeValue());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Invalid file format", response.getBody().getMessage());
        verify(invTransferOrderService, times(1)).importFileExcelHiCard(multipartFile);
    }

    @Test
    void testSearch_EmptyResult() {
        // Given
        InvTransferOrderDTO.Request request = new InvTransferOrderDTO.Request();
        request.setStatus(1);
        Pageable pageable = Pageable.unpaged();
        Page<InvTransferOrderDTO> mockPage = new PageImpl<>(Collections.emptyList(), pageable, 0);

        when(invTransferOrderService.search(request, pageable)).thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<InvTransferOrderDTO>>> response =
                transferOrderController.search(request, pageable);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(0, response.getBody().getData().getTotalElements());
        verify(invTransferOrderService, times(1)).search(request, pageable);
    }

    @Test
    void testGetReport_EmptyResult() {
        // Given
        String fromDate = "2024-01-01";
        String toDate = "2024-01-31";
        List<ITransferReportResponse> mockReport = Collections.emptyList();

        when(invTransferOrderService.report(fromDate, toDate)).thenReturn(mockReport);

        // When
        ResponseEntity<ResponseData<List<ITransferReportResponse>>> response =
                transferOrderController.getReport(fromDate, toDate);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getData().isEmpty());
        verify(invTransferOrderService, times(1)).report(fromDate, toDate);
    }

    @Test
    void testExportExcel_IOException() throws IOException {
        // Given
        InvTransferOrderDTO.Request request = new InvTransferOrderDTO.Request();
        request.setTransferCode("TRANS001");

        when(invTransferOrderService.exportExcelTransferSuggestion(request))
                .thenThrow(new IOException("File generation error"));

        // When & Then
        assertThrows(IOException.class, () -> transferOrderController.exportExcel(request));
        verify(invTransferOrderService, times(1)).exportExcelTransferSuggestion(request);
    }

    @Test
    void testInvTransferOrderDTO_Constructors() {
        // Test các constructor khác nhau
        InvTransferOrderDTO dto1 = new InvTransferOrderDTO(1, "CODE1", "Creator1", "Org1",
                LocalDateTime.now(), "Type1", 1);
        assertNotNull(dto1);
        assertEquals(1, dto1.getTransferOrderId());
        assertEquals("CODE1", dto1.getCode());

        InvTransferOrderDTO dto2 = new InvTransferOrderDTO(2, "CODE2", "Creator2", "ToOrg",
                "Base1", LocalDateTime.now(), 2);
        assertNotNull(dto2);
        assertEquals(2, dto2.getTransferOrderId());

        InvTransferOrderDTO dto3 = new InvTransferOrderDTO(3, "CODE3", "Creator3", "ToOrg",
                "Base2", LocalDateTime.now(), 3, "FromWarehouse");
        assertNotNull(dto3);
        assertEquals(3, dto3.getTransferOrderId());

        InvTransferOrderDTO dto4 = new InvTransferOrderDTO("Test Name");
        assertNotNull(dto4);
        assertEquals("Test Name", dto4.getCommonName());

        InvTransferOrderDTO dto5 = new InvTransferOrderDTO(5, "CODE5", "Object5");
        assertNotNull(dto5);
        assertEquals(5, dto5.getTransferOrderId());
    }

    @Test
    void testRequestClass() {
        // Test Request inner class
        InvTransferOrderDTO.Request request = new InvTransferOrderDTO.Request();
        request.setTextSearch("search");
        request.setTransferCode("TRANS001");
        request.setFromWarehouse("Warehouse1");
        request.setTransferBase("Base1");
        request.setFromDate(LocalDate.of(2024, 1, 1));
        request.setToDate(LocalDate.of(2024, 1, 31));
        request.setCreatedFullName("Creator");
        request.setStatus(1);
        request.setIsTransfer(true);
        request.setPersonalizedCard(100L);
        request.setFromWarehouseId(1);
        request.setScreen(1);

        assertEquals("search", request.getTextSearch());
        assertEquals("TRANS001", request.getTransferCode());
        assertEquals("Warehouse1", request.getFromWarehouse());
        assertEquals("Base1", request.getTransferBase());
        assertEquals(LocalDate.of(2024, 1, 1), request.getFromDate());
        assertEquals(LocalDate.of(2024, 1, 31), request.getToDate());
        assertEquals("Creator", request.getCreatedFullName());
        assertEquals(1, request.getStatus());
        assertTrue(request.getIsTransfer());
        assertEquals(100L, request.getPersonalizedCard());
        assertEquals(1, request.getFromWarehouseId());
        assertEquals(1, request.getScreen());
    }

    @Test
    void testResponseDataMethods() {
        // Test ResponseData methods
        ResponseData<String> responseData = new ResponseData<>("client1", "trans1", "/path");
        responseData.success("Success Data");

        assertNotNull(responseData);
        assertEquals("client1", responseData.getClientMessageId());
        assertEquals("trans1", responseData.getTransactionId());
        assertEquals("/path", responseData.getPath());
        assertEquals("Success Data", responseData.getData());
        assertEquals(0, responseData.getCode());
        assertEquals("Successful!", responseData.getMessage());
        assertEquals(200, responseData.getStatus());

        // Test error methods
        ResponseData<String> errorResponse = new ResponseData<>("client2", "trans2", "/error");
        errorResponse.error(400, "Error occurred", 400);

        assertEquals(400, errorResponse.getCode());
        assertEquals("Error occurred", errorResponse.getMessage());
        assertEquals(400, errorResponse.getStatus());
    }
}