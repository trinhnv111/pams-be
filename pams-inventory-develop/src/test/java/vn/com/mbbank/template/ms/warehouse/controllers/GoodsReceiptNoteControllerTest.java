package vn.com.mbbank.template.ms.warehouse.controllers;

import com.smart.client.utils.ResponseData;
import com.smart.warehouse.controllers.GoodsReceiptNoteController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import com.smart.warehouse.model.dto.GoodsReceiptNoteDTO;
import com.smart.warehouse.model.dto.HistoryDTO;
import com.smart.warehouse.model.dto.InvoiceDTO;
import com.smart.warehouse.model.request.GoodsReceiptNoteDetailSearchRequest;
import com.smart.warehouse.model.response.GoodsReceiptNoteDetailResponse;
import com.smart.warehouse.model.response.InvoiceComparisonResponse;
import com.smart.warehouse.services.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GoodsReceiptNoteControllerTest {

    @Mock
    private GoodsReceiptNoteService goodsReceiptNoteService;

    @Mock
    private GoodsReceiptNoteDetailService goodsReceiptNoteDetailService;

    @Mock
    private InvoiceService invoiceService;

    @Mock
    private InvoiceComparisonService invoiceComparisonService;

    @Mock
    private HistoryService historyService;

    @InjectMocks
    private GoodsReceiptNoteController goodsReceiptNoteController;

    private GoodsReceiptNoteDetailSearchRequest mockSearchRequest;
    private GoodsReceiptNoteDetailResponse mockDetailResponse;
    private GoodsReceiptNoteDTO mockGoodsReceiptNoteDTO;
    private InvoiceDTO mockInvoiceDTO;
    private HistoryDTO mockHistoryDTO;
    private InvoiceComparisonResponse mockComparisonResponse;
    private Page<GoodsReceiptNoteDetailResponse> mockDetailPage;
    private Page<InvoiceDTO> mockInvoicePage;
    private Page<HistoryDTO> mockHistoryPage;

    @BeforeEach
    void setUp() {
        mockSearchRequest = new GoodsReceiptNoteDetailSearchRequest();
        mockSearchRequest.setPage(0);
        mockSearchRequest.setSize(10);

        // Setup GoodsReceiptNoteDetailResponse
        mockDetailResponse = new GoodsReceiptNoteDetailResponse();
        mockDetailResponse.setGoodsReceiptNoteDetailId(1);
        mockDetailResponse.setGoodsReceiptNoteId(1);
        mockDetailResponse.setAssignmentId(1);
        mockDetailResponse.setSupplierId(1);
        mockDetailResponse.setSupplierName("Supplier Test");
        mockDetailResponse.setAssignmentNo("AS001");
        mockDetailResponse.setAssignmentCode("AS_CODE_001");
        mockDetailResponse.setSignDTG(LocalDateTime.now());
        mockDetailResponse.setCommodityTypeCategoryIdL1(1);
        mockDetailResponse.setCommodityCodeL1("COM001");
        mockDetailResponse.setCommodityNameL1("Commodity Level 1");
        mockDetailResponse.setCommodityTypeCategoryIdL2(2);
        mockDetailResponse.setCommodityCodeL2("COM002");
        mockDetailResponse.setCommodityNameL2("Commodity Level 2");
        mockDetailResponse.setHandoverQuantity(100);
        mockDetailResponse.setPriceBeforeVat(new BigDecimal("1000000"));
        mockDetailResponse.setTotalAmountBeforeVat(new BigDecimal("100000000"));
        mockDetailResponse.setVat(new BigDecimal("10"));
        mockDetailResponse.setActualReceivedQuantity(95);
        mockDetailResponse.setActualTotalBeforeVat(new BigDecimal("95000000"));
        mockDetailResponse.setAssignmentProductId(1);

        // Setup GoodsReceiptNoteDTO
        mockGoodsReceiptNoteDTO = new GoodsReceiptNoteDTO();
        mockGoodsReceiptNoteDTO.setGoodsReceiptNoteId(1);
        mockGoodsReceiptNoteDTO.setCode("GRN001");
        mockGoodsReceiptNoteDTO.setContractId(1);
        mockGoodsReceiptNoteDTO.setContractNo("CONTRACT001");
        mockGoodsReceiptNoteDTO.setSupplierId(1);
        mockGoodsReceiptNoteDTO.setSupplierName("Supplier Test");
        mockGoodsReceiptNoteDTO.setWarehouseId(1);
        mockGoodsReceiptNoteDTO.setWarehouseName("Warehouse Test");
        mockGoodsReceiptNoteDTO.setWarehouseCode("WH001");
        mockGoodsReceiptNoteDTO.setTotalContractQuantity(1000);
        mockGoodsReceiptNoteDTO.setTotalImportedQuantity(800);
        mockGoodsReceiptNoteDTO.setRemainingQuantity(200);
        mockGoodsReceiptNoteDTO.setSaveDraft(0);
        mockGoodsReceiptNoteDTO.setGoodsReceiptDTG(LocalDateTime.now());
        mockGoodsReceiptNoteDTO.setCreatedById(1);
        mockGoodsReceiptNoteDTO.setCreatedByCode("USER001");
        mockGoodsReceiptNoteDTO.setCreatedFullName("User Test");

        // Setup InvoiceDTO với các trường mới
        mockInvoiceDTO = new InvoiceDTO();
        mockInvoiceDTO.setInvoiceId(1);
        mockInvoiceDTO.setGoodsReceiptNoteId(1);
        mockInvoiceDTO.setBranchCode("HN");
        mockInvoiceDTO.setInvoiceType("VAT");
        mockInvoiceDTO.setInvoiceNo("INV001");
        mockInvoiceDTO.setInvoiceDTG(LocalDateTime.now());
        mockInvoiceDTO.setInvoiceForm("01GTKT");
        mockInvoiceDTO.setInvoiceSerial("AA/21E");
        mockInvoiceDTO.setSupplierTaxCode("0100109106");
        mockInvoiceDTO.setSupplierName("Supplier Test");
        mockInvoiceDTO.setSubtotalAmount(new BigDecimal("100000000"));
        mockInvoiceDTO.setVatRate(new BigDecimal("10"));
        mockInvoiceDTO.setVatAmount(new BigDecimal("10000000"));
        mockInvoiceDTO.setAdditionalFee(new BigDecimal("500000"));
        mockInvoiceDTO.setTotalAmount(new BigDecimal("110500000"));
        mockInvoiceDTO.setIsCommitment(false);
        mockInvoiceDTO.setCreatedFullName("User Test");

        // Setup HistoryDTO
        mockHistoryDTO = new HistoryDTO();
        mockHistoryDTO.setHistoryId(1);
        mockHistoryDTO.setStatus("CREATE");

        // Setup InvoiceComparisonResponse
        mockComparisonResponse = new InvoiceComparisonResponse();
        mockComparisonResponse.setGoodsReceiptNoteId(1L);
        mockComparisonResponse.setTotalGRNAmountBeforeVat(new BigDecimal("100000000"));
        mockComparisonResponse.setTotalInvoiceAmount(new BigDecimal("95000000"));
        mockComparisonResponse.setDifference(new BigDecimal("5000000"));

        mockDetailPage = new PageImpl<>(Collections.singletonList(mockDetailResponse));
        mockInvoicePage = new PageImpl<>(Collections.singletonList(mockInvoiceDTO));
        mockHistoryPage = new PageImpl<>(Collections.singletonList(mockHistoryDTO));
    }

    @Test
    void search_Success() {
        // Given
        when(goodsReceiptNoteDetailService.search(any(GoodsReceiptNoteDetailSearchRequest.class)))
                .thenReturn(mockDetailPage);

        // When
        ResponseEntity<ResponseData<Page<GoodsReceiptNoteDetailResponse>>> response =
                goodsReceiptNoteController.search(mockSearchRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertEquals(1, response.getBody().getData().getContent().size());

        GoodsReceiptNoteDetailResponse responseData = response.getBody().getData().getContent().get(0);
        assertEquals(1, responseData.getGoodsReceiptNoteDetailId());
        assertEquals("Supplier Test", responseData.getSupplierName());
        assertEquals(new BigDecimal("100000000"), responseData.getTotalAmountBeforeVat());

        verify(goodsReceiptNoteDetailService).search(mockSearchRequest);
    }

    @Test
    void search_EmptyResult() {
        // Given
        Page<GoodsReceiptNoteDetailResponse> emptyPage = new PageImpl<>(Collections.emptyList());
        when(goodsReceiptNoteDetailService.search(any(GoodsReceiptNoteDetailSearchRequest.class)))
                .thenReturn(emptyPage);

        // When
        ResponseEntity<ResponseData<Page<GoodsReceiptNoteDetailResponse>>> response =
                goodsReceiptNoteController.search(mockSearchRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertTrue(response.getBody().getData().getContent().isEmpty());

        verify(goodsReceiptNoteDetailService).search(mockSearchRequest);
    }

    @Test
    void getDetail_Success() {
        // Given
        Integer id = 1;
        when(goodsReceiptNoteService.getDetail(id)).thenReturn(mockGoodsReceiptNoteDTO);

        // When
        ResponseEntity<ResponseData<GoodsReceiptNoteDTO>> response =
                goodsReceiptNoteController.getDetail(id);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertEquals(mockGoodsReceiptNoteDTO, response.getBody().getData());

        GoodsReceiptNoteDTO responseData = response.getBody().getData();
        assertEquals(1, responseData.getGoodsReceiptNoteId());
        assertEquals("GRN001", responseData.getCode());
        assertEquals("Supplier Test", responseData.getSupplierName());

        verify(goodsReceiptNoteService).getDetail(id);
    }

    @Test
    void exportExcel_Success() {
        // Given
        Integer id = 1;
        String searchText = "test";
        byte[] excelContent = "excel content".getBytes();

        when(goodsReceiptNoteDetailService.exportExcel(id, searchText)).thenReturn(excelContent);

        // When
        ResponseEntity<Object> response =
                goodsReceiptNoteController.exportExcel(id, searchText);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        verify(goodsReceiptNoteDetailService).exportExcel(id, searchText);
    }

    @Test
    void exportExcel_WithoutSearchText() {
        // Given
        Integer id = 1;
        byte[] excelContent = "excel content".getBytes();

        when(goodsReceiptNoteDetailService.exportExcel(eq(id), isNull())).thenReturn(excelContent);

        // When
        ResponseEntity<Object> response =
                goodsReceiptNoteController.exportExcel(id, null);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        verify(goodsReceiptNoteDetailService).exportExcel(id, null);
    }

    @Test
    void searchInvoices_Success() {
        // Given
        Long goodsReceiptNoteId = 1L;
        Integer page = 0;
        Integer size = 10;

        when(invoiceService.searchInvoices(goodsReceiptNoteId, page, size)).thenReturn(mockInvoicePage);

        // When
        ResponseEntity<ResponseData<Page<InvoiceDTO>>> response =
                goodsReceiptNoteController.searchInvoices(goodsReceiptNoteId, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertEquals(1, response.getBody().getData().getContent().size());

        InvoiceDTO invoiceData = response.getBody().getData().getContent().get(0);
        assertEquals(1, invoiceData.getInvoiceId());
        assertEquals("INV001", invoiceData.getInvoiceNo());
        assertEquals("VAT", invoiceData.getInvoiceType());
        assertEquals(new BigDecimal("100000000"), invoiceData.getSubtotalAmount());
        assertEquals(new BigDecimal("110500000"), invoiceData.getTotalAmount());

        verify(invoiceService).searchInvoices(goodsReceiptNoteId, page, size);
    }


    @Test
    void deleteGoodsReceiptNote_Success() {
        // Given
        Integer id = 1;
        doNothing().when(goodsReceiptNoteService).delete(id);

        // When
        ResponseEntity<ResponseData<Void>> response =
                goodsReceiptNoteController.deleteGoodsReceiptNote(id);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());

        verify(goodsReceiptNoteService).delete(id);
    }

    @Test
    void compareAmounts_Success() {
        // Given
        Long goodsReceiptNoteId = 1L;
        when(invoiceComparisonService.compareAmounts(goodsReceiptNoteId)).thenReturn(mockComparisonResponse);

        // When
        ResponseEntity<ResponseData<InvoiceComparisonResponse>> response =
                goodsReceiptNoteController.compareAmounts(goodsReceiptNoteId);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertEquals(mockComparisonResponse, response.getBody().getData());

        InvoiceComparisonResponse responseData = response.getBody().getData();
        assertEquals(1L, responseData.getGoodsReceiptNoteId());
        assertEquals(new BigDecimal("100000000"), responseData.getTotalGRNAmountBeforeVat());
        assertEquals(new BigDecimal("95000000"), responseData.getTotalInvoiceAmount());
        assertEquals(new BigDecimal("5000000"), responseData.getDifference());

        verify(invoiceComparisonService).compareAmounts(goodsReceiptNoteId);
    }

    @Test
    void updateStatus_Success() {
        // Given
        Long id = 1L;
        Integer status = 2;
        doNothing().when(goodsReceiptNoteService).handleUpdateStatus(id, status);

        // When
        ResponseEntity<ResponseData<Void>> response =
                goodsReceiptNoteController.updateStatus(id, status);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());

        verify(goodsReceiptNoteService).handleUpdateStatus(id, status);
    }

    @Test
    void getListHistory_Success() {
        // Given
        Integer id = 1;
        int page = 0;
        int size = 10;

        when(historyService.getListHistory(eq(id), any(Pageable.class))).thenReturn(mockHistoryPage);

        // When
        ResponseEntity<ResponseData<Page<HistoryDTO>>> response =
                goodsReceiptNoteController.getListHistory(id, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertEquals(1, response.getBody().getData().getContent().size());

        verify(historyService).getListHistory(eq(id), any(Pageable.class));
    }

    @Test
    void getListHistory_WithDefaultParameters() {
        // Given
        Integer id = 1;

        when(historyService.getListHistory(eq(id), any(Pageable.class))).thenReturn(mockHistoryPage);

        // When - call with default parameters
        ResponseEntity<ResponseData<Page<HistoryDTO>>> response =
                goodsReceiptNoteController.getListHistory(id, 0, 10);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        verify(historyService).getListHistory(eq(id), any(Pageable.class));
    }

    @Test
    void getListHistory_WithCustomPageable() {
        // Given
        Integer id = 1;
        int page = 2;
        int size = 20;

        when(historyService.getListHistory(eq(id), any(Pageable.class))).thenReturn(mockHistoryPage);

        // When
        ResponseEntity<ResponseData<Page<HistoryDTO>>> response =
                goodsReceiptNoteController.getListHistory(id, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        verify(historyService).getListHistory(eq(id), argThat(pageable ->
                pageable.getPageNumber() == page && pageable.getPageSize() == size
        ));
    }

    @Test
    void searchInvoices_WithCustomParameters() {
        // Given
        Long goodsReceiptNoteId = 1L;
        Integer page = 2;
        Integer size = 20;

        when(invoiceService.searchInvoices(goodsReceiptNoteId, page, size)).thenReturn(mockInvoicePage);

        // When
        ResponseEntity<ResponseData<Page<InvoiceDTO>>> response =
                goodsReceiptNoteController.searchInvoices(goodsReceiptNoteId, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        verify(invoiceService).searchInvoices(goodsReceiptNoteId, page, size);
    }

    @Test
    void searchInvoices_VerifyInvoiceDataStructure() {
        // Given
        Long goodsReceiptNoteId = 1L;
        Integer page = 0;
        Integer size = 10;

        when(invoiceService.searchInvoices(goodsReceiptNoteId, page, size)).thenReturn(mockInvoicePage);

        // When
        ResponseEntity<ResponseData<Page<InvoiceDTO>>> response =
                goodsReceiptNoteController.searchInvoices(goodsReceiptNoteId, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        ResponseData<Page<InvoiceDTO>> responseData = response.getBody();
        assertNotNull(responseData);
        assertNotNull(responseData.getData());

        Page<InvoiceDTO> pageData = responseData.getData();
        assertEquals(1, pageData.getContent().size());

        InvoiceDTO invoice = pageData.getContent().get(0);
        assertEquals(1, invoice.getInvoiceId());
        assertEquals(1, invoice.getGoodsReceiptNoteId());
        assertEquals("HN", invoice.getBranchCode());
        assertEquals("VAT", invoice.getInvoiceType());
        assertEquals("INV001", invoice.getInvoiceNo());
        assertEquals("01GTKT", invoice.getInvoiceForm());
        assertEquals("AA/21E", invoice.getInvoiceSerial());
        assertEquals("0100109106", invoice.getSupplierTaxCode());
        assertEquals("Supplier Test", invoice.getSupplierName());
        assertEquals(new BigDecimal("100000000"), invoice.getSubtotalAmount());
        assertEquals(new BigDecimal("10"), invoice.getVatRate());
        assertEquals(new BigDecimal("10000000"), invoice.getVatAmount());
        assertEquals(new BigDecimal("500000"), invoice.getAdditionalFee());
        assertEquals(new BigDecimal("110500000"), invoice.getTotalAmount());
        assertFalse(invoice.getIsCommitment());
        assertEquals("User Test", invoice.getCreatedFullName());

        verify(invoiceService).searchInvoices(goodsReceiptNoteId, page, size);
    }

    @Test
    void searchInvoices_WithMultipleInvoices() {
        // Given
        Long goodsReceiptNoteId = 1L;
        Integer page = 0;
        Integer size = 10;

        // Create multiple invoices
        InvoiceDTO invoice2 = new InvoiceDTO();
        invoice2.setInvoiceId(2);
        invoice2.setGoodsReceiptNoteId(1);
        invoice2.setInvoiceNo("INV002");
        invoice2.setInvoiceType("VAT");
        invoice2.setSubtotalAmount(new BigDecimal("50000000"));
        invoice2.setTotalAmount(new BigDecimal("55000000"));
        invoice2.setIsCommitment(true);

        Page<InvoiceDTO> multipleInvoicePage = new PageImpl<>(java.util.Arrays.asList(mockInvoiceDTO, invoice2));
        when(invoiceService.searchInvoices(goodsReceiptNoteId, page, size)).thenReturn(multipleInvoicePage);

        // When
        ResponseEntity<ResponseData<Page<InvoiceDTO>>> response =
                goodsReceiptNoteController.searchInvoices(goodsReceiptNoteId, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertEquals(2, response.getBody().getData().getContent().size());

        verify(invoiceService).searchInvoices(goodsReceiptNoteId, page, size);
    }

    @Test
    void searchInvoices_WithCommitmentInvoice() {
        // Given
        Long goodsReceiptNoteId = 1L;
        Integer page = 0;
        Integer size = 10;

        // Create commitment invoice
        InvoiceDTO commitmentInvoice = new InvoiceDTO();
        commitmentInvoice.setInvoiceId(3);
        commitmentInvoice.setGoodsReceiptNoteId(1);
        commitmentInvoice.setInvoiceNo("INV003");
        commitmentInvoice.setInvoiceType("COMMITMENT");
        commitmentInvoice.setSubtotalAmount(new BigDecimal("30000000"));
        commitmentInvoice.setTotalAmount(new BigDecimal("30000000"));
        commitmentInvoice.setIsCommitment(true);

        Page<InvoiceDTO> commitmentPage = new PageImpl<>(Collections.singletonList(commitmentInvoice));
        when(invoiceService.searchInvoices(goodsReceiptNoteId, page, size)).thenReturn(commitmentPage);

        // When
        ResponseEntity<ResponseData<Page<InvoiceDTO>>> response =
                goodsReceiptNoteController.searchInvoices(goodsReceiptNoteId, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());

        InvoiceDTO invoice = response.getBody().getData().getContent().get(0);
        assertEquals(3, invoice.getInvoiceId());
        assertEquals("INV003", invoice.getInvoiceNo());
        assertEquals("COMMITMENT", invoice.getInvoiceType());
        assertTrue(invoice.getIsCommitment());

        verify(invoiceService).searchInvoices(goodsReceiptNoteId, page, size);
    }

    @Test
    void compareAmounts_WithDifferentAmounts() {
        // Given
        Long goodsReceiptNoteId = 1L;
        InvoiceComparisonResponse comparisonWithDifference = new InvoiceComparisonResponse();
        comparisonWithDifference.setGoodsReceiptNoteId(1L);
        comparisonWithDifference.setTotalGRNAmountBeforeVat(new BigDecimal("150000000"));
        comparisonWithDifference.setTotalInvoiceAmount(new BigDecimal("120000000"));
        comparisonWithDifference.setDifference(new BigDecimal("30000000"));

        when(invoiceComparisonService.compareAmounts(goodsReceiptNoteId)).thenReturn(comparisonWithDifference);

        // When
        ResponseEntity<ResponseData<InvoiceComparisonResponse>> response =
                goodsReceiptNoteController.compareAmounts(goodsReceiptNoteId);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());

        InvoiceComparisonResponse responseData = response.getBody().getData();
        assertEquals(1L, responseData.getGoodsReceiptNoteId());
        assertEquals(new BigDecimal("150000000"), responseData.getTotalGRNAmountBeforeVat());
        assertEquals(new BigDecimal("120000000"), responseData.getTotalInvoiceAmount());
        assertEquals(new BigDecimal("30000000"), responseData.getDifference());

        verify(invoiceComparisonService).compareAmounts(goodsReceiptNoteId);
    }

    @Test
    void updateStatus_WithDifferentStatusValues() {
        // Given
        Long id = 1L;
        Integer status = 3;
        doNothing().when(goodsReceiptNoteService).handleUpdateStatus(id, status);

        // When
        ResponseEntity<ResponseData<Void>> response =
                goodsReceiptNoteController.updateStatus(id, status);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());

        verify(goodsReceiptNoteService).handleUpdateStatus(id, status);
    }

    @Test
    void deleteGoodsReceiptNote_WithDifferentIds() {
        // Given
        Integer id = 2;
        doNothing().when(goodsReceiptNoteService).delete(id);

        // When
        ResponseEntity<ResponseData<Void>> response =
                goodsReceiptNoteController.deleteGoodsReceiptNote(id);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());

        verify(goodsReceiptNoteService).delete(id);
    }

    @Test
    void exportExcel_WithDifferentSearchTexts() {
        // Given
        Integer id = 1;
        String searchText = "product";
        byte[] excelContent = "excel content".getBytes();

        when(goodsReceiptNoteDetailService.exportExcel(id, searchText)).thenReturn(excelContent);

        // When
        ResponseEntity<Object> response =
                goodsReceiptNoteController.exportExcel(id, searchText);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        verify(goodsReceiptNoteDetailService).exportExcel(id, searchText);
    }

    @Test
    void getListHistory_WithDifferentPageSizes() {
        // Given
        Integer id = 1;
        int page = 1;
        int size = 20;

        when(historyService.getListHistory(eq(id), any(Pageable.class))).thenReturn(mockHistoryPage);

        // When
        ResponseEntity<ResponseData<Page<HistoryDTO>>> response =
                goodsReceiptNoteController.getListHistory(id, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        verify(historyService).getListHistory(eq(id), argThat(pageable ->
                pageable.getPageNumber() == page && pageable.getPageSize() == size
        ));
    }

    @Test
    void search_VerifyResponseDataStructure() {
        // Given
        when(goodsReceiptNoteDetailService.search(any(GoodsReceiptNoteDetailSearchRequest.class)))
                .thenReturn(mockDetailPage);

        // When
        ResponseEntity<ResponseData<Page<GoodsReceiptNoteDetailResponse>>> response =
                goodsReceiptNoteController.search(mockSearchRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        ResponseData<Page<GoodsReceiptNoteDetailResponse>> responseData = response.getBody();
        assertNotNull(responseData);
        assertNotNull(responseData.getData());

        Page<GoodsReceiptNoteDetailResponse> pageData = responseData.getData();
        assertEquals(1, pageData.getContent().size());

        GoodsReceiptNoteDetailResponse detail = pageData.getContent().get(0);
        assertEquals(1, detail.getGoodsReceiptNoteDetailId());
        assertEquals(1, detail.getGoodsReceiptNoteId());
        assertEquals("Supplier Test", detail.getSupplierName());
        assertEquals(new BigDecimal("1000000"), detail.getPriceBeforeVat());
        assertEquals(new BigDecimal("100000000"), detail.getTotalAmountBeforeVat());
        assertEquals(95, detail.getActualReceivedQuantity());

        verify(goodsReceiptNoteDetailService).search(mockSearchRequest);
    }

    @Test
    void getDetail_VerifyResponseDataStructure() {
        // Given
        Integer id = 1;
        when(goodsReceiptNoteService.getDetail(id)).thenReturn(mockGoodsReceiptNoteDTO);

        // When
        ResponseEntity<ResponseData<GoodsReceiptNoteDTO>> response =
                goodsReceiptNoteController.getDetail(id);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        ResponseData<GoodsReceiptNoteDTO> responseData = response.getBody();
        assertNotNull(responseData);
        assertNotNull(responseData.getData());

        GoodsReceiptNoteDTO detail = responseData.getData();
        assertEquals(1, detail.getGoodsReceiptNoteId());
        assertEquals("GRN001", detail.getCode());
        assertEquals("Supplier Test", detail.getSupplierName());
        assertEquals("Warehouse Test", detail.getWarehouseName());
        assertEquals(1000, detail.getTotalContractQuantity());
        assertEquals(800, detail.getTotalImportedQuantity());
        assertEquals(200, detail.getRemainingQuantity());

        verify(goodsReceiptNoteService).getDetail(id);
    }

    @Test
    void updateStatus_VerifyServiceCall() {
        // Given
        Long id = 1L;
        Integer status = 3;
        doNothing().when(goodsReceiptNoteService).handleUpdateStatus(id, status);

        // When
        goodsReceiptNoteController.updateStatus(id, status);

        // Then
        verify(goodsReceiptNoteService, times(1)).handleUpdateStatus(id, status);
        verifyNoMoreInteractions(goodsReceiptNoteService);
    }

    @Test
    void deleteGoodsReceiptNote_VerifyServiceCall() {
        // Given
        Integer id = 1;
        doNothing().when(goodsReceiptNoteService).delete(id);

        // When
        goodsReceiptNoteController.deleteGoodsReceiptNote(id);

        // Then
        verify(goodsReceiptNoteService, times(1)).delete(id);
        verifyNoMoreInteractions(goodsReceiptNoteService);
    }

    @Test
    void exportExcel_WithEmptySearchText() {
        // Given
        Integer id = 1;
        String searchText = "";
        byte[] excelContent = "excel content".getBytes();

        when(goodsReceiptNoteDetailService.exportExcel(id, searchText)).thenReturn(excelContent);

        // When
        ResponseEntity<Object> response =
                goodsReceiptNoteController.exportExcel(id, searchText);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        verify(goodsReceiptNoteDetailService).exportExcel(id, searchText);
    }

    @Test
    void searchInvoices_WithZeroResults() {
        // Given
        Long goodsReceiptNoteId = 1L;
        Integer page = 0;
        Integer size = 10;

        Page<InvoiceDTO> emptyPage = new PageImpl<>(Collections.emptyList());
        when(invoiceService.searchInvoices(goodsReceiptNoteId, page, size)).thenReturn(emptyPage);

        // When
        ResponseEntity<ResponseData<Page<InvoiceDTO>>> response =
                goodsReceiptNoteController.searchInvoices(goodsReceiptNoteId, page, size);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertTrue(response.getBody().getData().getContent().isEmpty());

        verify(invoiceService).searchInvoices(goodsReceiptNoteId, page, size);
    }
}