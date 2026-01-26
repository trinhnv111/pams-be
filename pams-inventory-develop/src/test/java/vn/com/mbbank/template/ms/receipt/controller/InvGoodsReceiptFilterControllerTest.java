package vn.com.mbbank.template.ms.receipt.controller;

import com.smart.client.utils.ResponseData;
import com.smart.receipt.controller.inv.InvGoodsReceiptFilterController;
import com.smart.receipt.data.dto.ReportFilterDTO;
import com.smart.receipt.data.entity.inv.InvAssignment;
import com.smart.receipt.data.model.response.inv.ContractResponse;
import com.smart.receipt.data.model.request.inv.GoodsReceiptNoteRequest;
import com.smart.receipt.data.repository.inv.InvAssignmentRepository;
import com.smart.receipt.service.inv.GoodsReceiptNoteFilterService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InvGoodsReceiptFilterControllerTest {

    @InjectMocks
    private InvGoodsReceiptFilterController invGoodsReceiptFilterController;

    @Mock
    private GoodsReceiptNoteFilterService goodsReceiptNoteFilterService;

    @Mock
    private InvAssignmentRepository assignmentRepository;

    @Test
    public void testGetContracts_Success() {
        // Arrange
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest();
        String keyword = "test";
        Pageable pageable = PageRequest.of(0, 10);

        Page<ContractResponse> contractResponsePage = new PageImpl<>(Collections.emptyList());
        ResponseData<Page<ContractResponse>> responseData = new ResponseData<>();
        responseData.setData(contractResponsePage);

        ResponseEntity<ResponseData<Page<ContractResponse>>> expectedResponse =
                new ResponseEntity<>(responseData, HttpStatus.OK);

        when(goodsReceiptNoteFilterService.getContracts(req, keyword, pageable))
                .thenReturn(expectedResponse);

        // Act
        ResponseEntity<ResponseData<Page<ContractResponse>>> response =
                invGoodsReceiptFilterController.getContracts(req, keyword, pageable);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        verify(goodsReceiptNoteFilterService).getContracts(req, keyword, pageable);
    }

    @Test
    public void testGetContracts_WithNullParameters() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        Page<ContractResponse> contractResponsePage = new PageImpl<>(Collections.emptyList());
        ResponseData<Page<ContractResponse>> responseData = new ResponseData<>();
        responseData.setData(contractResponsePage);

        ResponseEntity<ResponseData<Page<ContractResponse>>> expectedResponse =
                new ResponseEntity<>(responseData, HttpStatus.OK);

        when(goodsReceiptNoteFilterService.getContracts(null, null, pageable))
                .thenReturn(expectedResponse);

        // Act
        ResponseEntity<ResponseData<Page<ContractResponse>>> response =
                invGoodsReceiptFilterController.getContracts(null, null, pageable);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        verify(goodsReceiptNoteFilterService).getContracts(null, null, pageable);
    }

    @Test
    public void testGetContracts_WithNullKeyword() {
        // Arrange
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest();
        Pageable pageable = PageRequest.of(0, 10);

        Page<ContractResponse> contractResponsePage = new PageImpl<>(Collections.emptyList());
        ResponseData<Page<ContractResponse>> responseData = new ResponseData<>();
        responseData.setData(contractResponsePage);

        ResponseEntity<ResponseData<Page<ContractResponse>>> expectedResponse =
                new ResponseEntity<>(responseData, HttpStatus.OK);

        when(goodsReceiptNoteFilterService.getContracts(req, null, pageable))
                .thenReturn(expectedResponse);

        // Act
        ResponseEntity<ResponseData<Page<ContractResponse>>> response =
                invGoodsReceiptFilterController.getContracts(req, null, pageable);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        verify(goodsReceiptNoteFilterService).getContracts(req, null, pageable);
    }

    @Test
    public void testFindByContractID_Success() {
        // Arrange
        Long contractNo = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        Page<InvAssignment> assignmentPage = new PageImpl<>(Collections.emptyList());
        ResponseData<Page<InvAssignment>> responseData = new ResponseData<>();
        responseData.setData(assignmentPage);

        ResponseEntity<ResponseData<Page<InvAssignment>>> expectedResponse =
                new ResponseEntity<>(responseData, HttpStatus.OK);

        when(goodsReceiptNoteFilterService.getByIdContracts(contractNo, pageable))
                .thenReturn(expectedResponse);

        // Act
        ResponseEntity<ResponseData<Page<InvAssignment>>> response =
                invGoodsReceiptFilterController.findByContractID(contractNo, pageable);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        verify(goodsReceiptNoteFilterService).getByIdContracts(contractNo, pageable);
    }

    @Test
    public void testFindByContractID_WithNullContractNo() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        Page<InvAssignment> assignmentPage = new PageImpl<>(Collections.emptyList());
        ResponseData<Page<InvAssignment>> responseData = new ResponseData<>();
        responseData.setData(assignmentPage);

        ResponseEntity<ResponseData<Page<InvAssignment>>> expectedResponse =
                new ResponseEntity<>(responseData, HttpStatus.OK);

        when(goodsReceiptNoteFilterService.getByIdContracts(null, pageable))
                .thenReturn(expectedResponse);

        // Act
        ResponseEntity<ResponseData<Page<InvAssignment>>> response =
                invGoodsReceiptFilterController.findByContractID(null, pageable);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        verify(goodsReceiptNoteFilterService).getByIdContracts(null, pageable);
    }

    @Test
    public void testGetFilterExport_Success() {
        // Arrange
        ReportFilterDTO reportFilterDTO = new ReportFilterDTO();
        ResponseData<ReportFilterDTO> responseData = new ResponseData<>();
        responseData.setData(reportFilterDTO);

        ResponseEntity<ResponseData<ReportFilterDTO>> expectedResponse =
                new ResponseEntity<>(responseData, HttpStatus.OK);

        when(goodsReceiptNoteFilterService.getFilterExport()).thenReturn(expectedResponse);

        // Act
        ResponseEntity<ResponseData<ReportFilterDTO>> response =
                invGoodsReceiptFilterController.getFilterExport();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        verify(goodsReceiptNoteFilterService).getFilterExport();
    }

    @Test
    public void testGetContracts_ServiceReturnsError() {
        // Arrange
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest();
        String keyword = "test";
        Pageable pageable = PageRequest.of(0, 10);

        ResponseData<Page<ContractResponse>> responseData = new ResponseData<>();
        responseData.error(500, "Internal Server Error", 500);

        ResponseEntity<ResponseData<Page<ContractResponse>>> expectedResponse =
                new ResponseEntity<>(responseData, HttpStatus.INTERNAL_SERVER_ERROR);

        when(goodsReceiptNoteFilterService.getContracts(req, keyword, pageable))
                .thenReturn(expectedResponse);

        // Act
        ResponseEntity<ResponseData<Page<ContractResponse>>> response =
                invGoodsReceiptFilterController.getContracts(req, keyword, pageable);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getCode());
        assertEquals("Internal Server Error", response.getBody().getMessage());
        verify(goodsReceiptNoteFilterService).getContracts(req, keyword, pageable);
    }

    @Test
    public void testFindByContractID_ServiceReturnsError() {
        // Arrange
        Long contractNo = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        ResponseData<Page<InvAssignment>> responseData = new ResponseData<>();
        responseData.error(404, "Not Found", 404);

        ResponseEntity<ResponseData<Page<InvAssignment>>> expectedResponse =
                new ResponseEntity<>(responseData, HttpStatus.NOT_FOUND);

        when(goodsReceiptNoteFilterService.getByIdContracts(contractNo, pageable))
                .thenReturn(expectedResponse);

        // Act
        ResponseEntity<ResponseData<Page<InvAssignment>>> response =
                invGoodsReceiptFilterController.findByContractID(contractNo, pageable);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getCode());
        assertEquals("Not Found", response.getBody().getMessage());
        verify(goodsReceiptNoteFilterService).getByIdContracts(contractNo, pageable);
    }

    @Test
    public void testGetFilterExport_ServiceReturnsError() {
        // Arrange
        ResponseData<ReportFilterDTO> responseData = new ResponseData<>();
        responseData.error(503, "Service Unavailable", 503);

        ResponseEntity<ResponseData<ReportFilterDTO>> expectedResponse =
                new ResponseEntity<>(responseData, HttpStatus.SERVICE_UNAVAILABLE);

        when(goodsReceiptNoteFilterService.getFilterExport()).thenReturn(expectedResponse);

        // Act
        ResponseEntity<ResponseData<ReportFilterDTO>> response =
                invGoodsReceiptFilterController.getFilterExport();

        // Assert
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(503, response.getBody().getCode());
        assertEquals("Service Unavailable", response.getBody().getMessage());
        verify(goodsReceiptNoteFilterService).getFilterExport();
    }

    @Test
    public void testGetContracts_WithEmptyPage() {
        // Arrange
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest();
        String keyword = "test";
        Pageable pageable = PageRequest.of(0, 10);

        Page<ContractResponse> emptyPage = Page.empty();
        ResponseData<Page<ContractResponse>> responseData = new ResponseData<>();
        responseData.setData(emptyPage);

        ResponseEntity<ResponseData<Page<ContractResponse>>> expectedResponse =
                new ResponseEntity<>(responseData, HttpStatus.OK);

        when(goodsReceiptNoteFilterService.getContracts(req, keyword, pageable))
                .thenReturn(expectedResponse);

        // Act
        ResponseEntity<ResponseData<Page<ContractResponse>>> response =
                invGoodsReceiptFilterController.getContracts(req, keyword, pageable);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertTrue(response.getBody().getData().isEmpty());
        verify(goodsReceiptNoteFilterService).getContracts(req, keyword, pageable);
    }
}