package vn.com.mbbank.template.ms.receipt.services;

import com.smart.client.exceptions.ApplicationException;
import com.smart.client.security.KeycloakSecurity;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.Utils;
import com.smart.common.rest_client.PamsContractClient;
import com.smart.common.rest_client.PamsInventoryCommonClient;
import com.smart.receipt.data.dto.InvGoodsReceiptNoteDetailCustom;
import com.smart.receipt.data.dto.ReportFilterDTO;
import com.smart.receipt.data.entity.inv.*;
import com.smart.receipt.data.model.request.inv.GoodsReceiptNoteCreateRequest;
import com.smart.receipt.data.model.request.inv.GoodsReceiptNoteRequest;
import com.smart.receipt.data.model.response.inv.ContractResponse;
import com.smart.receipt.data.model.response.inv.PageResponse;
import com.smart.receipt.data.repository.inv.*;
import com.smart.receipt.service.inv.GoodsReceiptNoteFilterService;
import com.smart.receipt.service.inv.GoodsReceiptNoteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GoodsReceiptNoteFilterServiceTest {

    @InjectMocks
    private GoodsReceiptNoteFilterService goodsReceiptNoteFilterService;

    @Mock
    private InvCommonRepository commonRepository;

    @Mock
    private InvCommodityTypeCategoryRepository invCommodityTypeCategoryRepository;

    @Mock
    private InvWarehouseRepository invWarehouseRepository;

    @Mock
    private PamsContractClient pamsContractClient;

    @Mock
    private PamsInventoryCommonClient pamsInventoryCommonClient;

    @Mock
    private KeycloakSecurity keycloakSecurity;

    @Mock
    private InvNativeQueryRepository invNativeQueryRepository;

    @Mock
    private InvGoodsReceiptNoteRepository invGoodsReceiptNoteRepository;

    @Mock
    private InvAssignmentProductRepository assignmentProductRepository;

    @InjectMocks
    private GoodsReceiptNoteService goodsReceiptNoteService;

    @Test
    public void testGetContracts_Success() {
        // Given
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest();
        String keyword = "test";
        Pageable pageable = PageRequest.of(0, 10);

        ContractResponse contractResponse = new ContractResponse();
        contractResponse.setContractId(1L);
        contractResponse.setId(1L);

        PageResponse<ContractResponse> pageResponse = new PageResponse<>();
        pageResponse.setContent(List.of(contractResponse));
        pageResponse.setTotalElements(1);

        ResponseData<PageResponse<ContractResponse>> responseData = new ResponseData<>();
        responseData.setData(pageResponse);

        when(pamsContractClient.getContract(
                eq(0),
                eq(10),
                eq(keyword),
                anyInt()
        )).thenReturn(responseData);

        // When
        ResponseEntity<ResponseData<Page<ContractResponse>>> response =
                goodsReceiptNoteFilterService.getContracts(req, keyword, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertEquals(1, response.getBody().getData().getTotalElements());
        assertEquals(1, response.getBody().getData().getContent().size());
    }

    @Test
    public void testGetContracts_EmptyResult() {
        // Given
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest();
        String keyword = "test";
        Pageable pageable = PageRequest.of(0, 10);

        PageResponse<ContractResponse> pageResponse = new PageResponse<>();
        pageResponse.setContent(new ArrayList<>());
        pageResponse.setTotalElements(0);

        ResponseData<PageResponse<ContractResponse>> responseData = new ResponseData<>();
        responseData.setData(pageResponse);

        when(pamsContractClient.getContract(
                eq(0),
                eq(10),
                eq(keyword),
                anyInt()
        )).thenReturn(responseData);

        // When
        ResponseEntity<ResponseData<Page<ContractResponse>>> response =
                goodsReceiptNoteFilterService.getContracts(req, keyword, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(0, response.getBody().getData().getTotalElements());
        assertTrue(response.getBody().getData().getContent().isEmpty());
    }

    @Test
    public void testGetContracts_Exception() {
        // Given
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest();
        String keyword = "test";
        Pageable pageable = PageRequest.of(0, 10);

        when(pamsContractClient.getContract(
                eq(0),
                eq(10),
                eq(keyword),
                anyInt()
        )).thenThrow(new RuntimeException("Connection error"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                goodsReceiptNoteFilterService.getContracts(req, keyword, pageable)
        );

        assertTrue(exception.getMessage().contains("Lỗi khi gọi đến hệ thống PAMS Hợp Đồng"));
        assertTrue(exception.getMessage().contains("Connection error"));
    }

    // ========== TEST GET BY ID CONTRACTS ==========

    @Test
    public void testGetByIdContracts_Success() {
        // Given
        Long contractId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        InvAssignment assignment = new InvAssignment();
        assignment.setId(1L);
        assignment.setSignDtg(LocalDate.now());

        List<InvAssignment> assignmentList = List.of(assignment);

        ResponseData<List<InvAssignment>> responseData = new ResponseData<>();
        responseData.setData(assignmentList);

//        when(pamsInventoryCommonClient.getInvAssignment(eq("CHI-TIET-PHIEU-NHAP-KHO"))).thenReturn(responseData);

        // When
        ResponseEntity<ResponseData<Page<InvAssignment>>> response =
                goodsReceiptNoteFilterService.getByIdContracts(contractId, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertEquals(1, response.getBody().getData().getTotalElements());
        assertEquals(1, response.getBody().getData().getContent().size());
//        verify(pamsInventoryCommonClient).getInvAssignment("CHI-TIET-PHIEU-NHAP-KHO");
    }

    @Test
    public void testGetByIdContracts_EmptyResult() {
        // Given
        Long contractId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        ResponseData<List<InvAssignment>> responseData = new ResponseData<>();
        responseData.setData(new ArrayList<>());

//        when(pamsInventoryCommonClient.getInvAssignment(
//                eq("CHI-TIET-PHIEU-NHAP-KHO")
//        )).thenReturn(responseData);

        // When
        ResponseEntity<ResponseData<Page<InvAssignment>>> response =
                goodsReceiptNoteFilterService.getByIdContracts(contractId, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(0, response.getBody().getData().getTotalElements());
        assertTrue(response.getBody().getData().getContent().isEmpty());
    }

    @Test
    public void testGetByIdContracts_Exception() {
        // Given
        Long contractId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

//        when(pamsInventoryCommonClient.getInvAssignment(
//                eq("CHI-TIET-PHIEU-NHAP-KHO")
//        )).thenThrow(new RuntimeException("Service unavailable"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                goodsReceiptNoteFilterService.getByIdContracts(contractId, pageable)
        );

        assertTrue(exception.getMessage().contains("Lỗi khi gọi đến hệ thống PAMS Kho"));
        assertTrue(exception.getMessage().contains("Service unavailable"));
    }

    // ========== TEST GET FILTER EXPORT ==========

    @Test
    public void testGetFilterExport_Success() {
        // Given
        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setId(1L);
        category.setCode("CODE001");
        category.setName("Category Name");
        category.setLevel(3);

        InvWarehouse warehouse = new InvWarehouse();
        warehouse.setId(1L);
        warehouse.setName("Warehouse Name");
        warehouse.setGlCode("GL001");

        InvCommon common = new InvCommon();
        common.setCommonCode("CM001");
        common.setCommonName("Common Name");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));
        when(invWarehouseRepository.findAll())
                .thenReturn(List.of(warehouse));
        when(commonRepository.findAllByCommonType("CM003"))
                .thenReturn(List.of(common));
        when(commonRepository.findAllByCommonType("CM007"))
                .thenReturn(List.of(common));
        when(commonRepository.findAllByCommonType("CM004"))
                .thenReturn(List.of(common));
        when(commonRepository.findAllByCommonType("CM010"))
                .thenReturn(List.of(common));

        // When
        ResponseEntity<ResponseData<ReportFilterDTO>> response =
                goodsReceiptNoteFilterService.getFilterExport();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());

        ReportFilterDTO filterData = response.getBody().getData();
        assertNotNull(filterData.getCardName());
        assertNotNull(filterData.getWarehouse());
        assertNotNull(filterData.getTypeCard());
        assertNotNull(filterData.getMaterial());
        assertNotNull(filterData.getTypeProduct());
        assertNotNull(filterData.getTypeInputForm());

        assertEquals(1, filterData.getCardName().size());
        assertEquals(1, filterData.getWarehouse().size());

        verify(invCommodityTypeCategoryRepository).findAllByLevel(3);
        verify(invWarehouseRepository).findAll();
        verify(commonRepository, times(4)).findAllByCommonType(anyString());
    }

    // ========== TEST GET INV ASSIGNMENT PRODUCT - VALIDATION ==========

    @Test
    public void testGetInvAssignmentProduct_ValidationError_NullContractId() {
        // Given
        Long[] ids = {1L, 2L};
        Integer contractId = null;

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId)
        );

        assertEquals("Vui lòng chọn hợp đồng và BBBG", exception.getMessage());
    }

    @Test
    public void testGetInvAssignmentProduct_ValidationError_NullIds() {
        // Given
        Long[] ids = null;
        Integer contractId = 123;

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId)
        );

        assertEquals("Vui lòng chọn hợp đồng và BBBG", exception.getMessage());
    }

    @Test
    public void testGetInvAssignmentProduct_ValidationError_EmptyIds() {
        // Given
        Long[] ids = {};
        Integer contractId = 123;

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId)
        );

        assertEquals("Vui lòng chọn hợp đồng và BBBG", exception.getMessage());
    }

    // ========== TEST GET INV ASSIGNMENT PRODUCT - SUCCESS CASES ==========

    @Test
    public void testGetInvAssignmentProduct_Success() {
        // Given
        Long[] ids = {1L, 2L};
        Integer contractId = 123;

        // Mock empty list from native query (no duplicate check)
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product1 = new InvAssignmentProduct();
        product1.setCommodityTypeCategoryCode("PHOI_THE_001");
        product1.setAssetName("Asset 1");
        product1.setQuantityImported(10L);
        product1.setUnitPrice(BigDecimal.valueOf(100));
        dataList.add(product1);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1,2"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("PHOI_THE_001");
        category.setBreadcrumbCode("L1|L2|PHOI_THE_001");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());

        verify(invNativeQueryRepository).getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                Arrays.asList(1L, 2L), contractId);
        verify(keycloakSecurity).getAccessToken(true);
        verify(pamsInventoryCommonClient).getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1,2"),
                eq(contractId),
                anyInt()
        );
    }

    @Test
    public void testGetInvAssignmentProduct_EmptyData() {
        // Given
        Long[] ids = {1L, 2L};
        Integer contractId = 123;

        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(new ArrayList<>());

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1,2"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== TEST GET INV ASSIGNMENT PRODUCT - EXCEPTION CASES ==========

    @Test
    public void testGetInvAssignmentProduct_Exception() {
        // Given
        Long[] ids = {1L, 2L};
        Integer contractId = 123;

        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1,2"),
                eq(contractId),
                anyInt()
        )).thenThrow(new RuntimeException("Service error"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId)
        );

        assertTrue(exception.getMessage().contains("Lỗi khi gọi đến hệ thống PAMS Kho"));
        assertTrue(exception.getMessage().contains("Service error"));
    }

    @Test
    public void testGetInvAssignmentProduct_WithNullResponseData() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        // Return null ResponseData instead of throwing exception
        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(null);

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId)
        );

        assertTrue(exception.getMessage().contains("Lỗi khi gọi đến hệ thống PAMS Kho"));
    }

    @Test
    public void testGetInvAssignmentProduct_WithNullDataInResponse() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(null); // Data is null

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId)
        );

        assertTrue(exception.getMessage().contains("Lỗi khi gọi đến hệ thống PAMS Kho"));
    }

    // ========== TEST GET INV ASSIGNMENT PRODUCT - DATA PROCESSING ==========

    @Test
    public void testGetInvAssignmentProduct_WithDataProcessing() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product1 = new InvAssignmentProduct();
        product1.setCommodityTypeCategoryCode("PHOI_THE_001");
        product1.setAssetName("Test Asset 1");
        product1.setQuantityImported(10L);
        product1.setUnitPrice(BigDecimal.valueOf(100));
        dataList.add(product1);

        InvAssignmentProduct product2 = new InvAssignmentProduct();
        product2.setCommodityTypeCategoryCode("PHOI_THE_001");
        product2.setAssetName("Test Asset 2");
        product2.setQuantityImported(20L);
        product2.setUnitPrice(BigDecimal.valueOf(200));
        dataList.add(product2);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("PHOI_THE_001");
        category.setBreadcrumbCode("CAT1|CAT2|PHOI_THE_001");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        InvAssignmentProduct groupedProduct = result.get(0);
        assertNotNull(groupedProduct);
        assertEquals("Test Asset 1", groupedProduct.getCommodityNameL2());
        assertEquals("Test Asset 1", groupedProduct.getCommodityNameL1());
        assertEquals(BigDecimal.valueOf(30), groupedProduct.getTotalQuantity());
        assertEquals(30L, groupedProduct.getQuantityImported());
        assertTrue(groupedProduct.getTotalAmount() > 0);
        assertNotNull(groupedProduct.getUnitPrice());
    }

    @Test
    public void testGetInvAssignmentProduct_WithNullElementsInIds() {
        // Given
        Long[] ids = {1L, null, 2L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product = new InvAssignmentProduct();
        product.setCommodityTypeCategoryCode("PHOI_THE_001");
        product.setAssetName("Asset 1");
        product.setQuantityImported(10L);
        product.setUnitPrice(BigDecimal.valueOf(100));
        dataList.add(product);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1,2"), // null should be filtered out
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        // Mock categories - return empty list to test the case where no categories found
        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(new ArrayList<>());

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    // ========== TEST GET INV ASSIGNMENT PRODUCT - BREADCRUMB PROCESSING ==========

    @Test
    public void testGetInvAssignmentProduct_WithCategoryBreadcrumbProcessing() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product = new InvAssignmentProduct();
        product.setCommodityTypeCategoryCode("PHOI_THE_001"); // Valid code
        product.setAssetName("Test Asset");
        product.setQuantityImported(10L);
        product.setUnitPrice(BigDecimal.valueOf(100));
        dataList.add(product);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("PHOI_THE_001");
        category.setBreadcrumbCode("LEVEL1|LEVEL2|LEVEL3|PHOI_THE_001");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        InvAssignmentProduct processedProduct = result.get(0);
        assertEquals("PHOI_THE_001", processedProduct.getCommodityCodeL2());
        assertEquals("LEVEL3", processedProduct.getCommodityCodeL1());
    }

    @Test
    public void testGetInvAssignmentProduct_WithBreadcrumbContainingSpaces() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product = new InvAssignmentProduct();
        product.setCommodityTypeCategoryCode("AN_PHAM_001"); // Valid code
        product.setAssetName("Test Asset");
        product.setQuantityImported(10L);
        product.setUnitPrice(BigDecimal.valueOf(100));
        dataList.add(product);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("AN_PHAM_001");
        category.setBreadcrumbCode("  LEVEL1  |  LEVEL2  |  LEVEL3  ");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("LEVEL3", result.get(0).getCommodityCodeL2());
        assertEquals("LEVEL2", result.get(0).getCommodityCodeL1());
    }

    @Test
    public void testGetInvAssignmentProduct_WithSingleLevelBreadcrumb() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product = new InvAssignmentProduct();
        product.setCommodityTypeCategoryCode("AN_PHAM_53_001"); // Valid code
        product.setAssetName("Test Asset");
        product.setQuantityImported(10L);
        product.setUnitPrice(BigDecimal.valueOf(100));
        dataList.add(product);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("AN_PHAM_53_001");
        category.setBreadcrumbCode("SINGLE_LEVEL");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("SINGLE_LEVEL", result.get(0).getCommodityCodeL2());
        assertNull(result.get(0).getCommodityCodeL1());
    }

    @Test
    public void testGetInvAssignmentProduct_WithEmptyBreadcrumbCode() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product = new InvAssignmentProduct();
        product.setCommodityTypeCategoryCode("PHOI_THE_001"); // Valid code
        product.setAssetName("Test Asset");
        product.setQuantityImported(10L);
        product.setUnitPrice(BigDecimal.valueOf(100));
        dataList.add(product);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("PHOI_THE_001");
        category.setBreadcrumbCode(""); // Empty breadcrumb

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertNull(result.get(0).getCommodityCodeL1());
        assertNull(result.get(0).getCommodityCodeL2());
    }

    @Test
    public void testGetInvAssignmentProduct_WithNullAssetName() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product = new InvAssignmentProduct();
        product.setCommodityTypeCategoryCode("AN_PHAM_001"); // Valid code
        product.setAssetName(null);
        product.setQuantityImported(10L);
        product.setUnitPrice(BigDecimal.valueOf(100));
        dataList.add(product);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("AN_PHAM_001");
        category.setBreadcrumbCode("LEVEL1|LEVEL2|AN_PHAM_001");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertNull(result.get(0).getCommodityNameL2());
        assertNull(result.get(0).getCommodityNameL1());
    }

    @Test
    public void testGetInvAssignmentProduct_WithEmptyAssetName() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product = new InvAssignmentProduct();
        product.setCommodityTypeCategoryCode("PHOI_THE_001"); // Valid code
        product.setAssetName("   ");
        product.setQuantityImported(10L);
        product.setUnitPrice(BigDecimal.valueOf(100));
        dataList.add(product);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("PHOI_THE_001");
        category.setBreadcrumbCode("LEVEL1|LEVEL2|PHOI_THE_001");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("   ", result.get(0).getCommodityNameL2());
        assertEquals("   ", result.get(0).getCommodityNameL1());
    }

    @Test
    public void testGetInvAssignmentProduct_WithNullCategoryInMap() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product = new InvAssignmentProduct();
        product.setCommodityTypeCategoryCode("PHOI_THE_001"); // Valid code but no category in map
        product.setAssetName("Test Asset");
        product.setQuantityImported(10L);
        product.setUnitPrice(BigDecimal.valueOf(100));
        dataList.add(product);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(new ArrayList<>()); // No categories found

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size()); // Should still be included because code is valid
        assertNull(result.get(0).getCommodityCodeL1());
        assertNull(result.get(0).getCommodityCodeL2());
    }

    @Test
    public void testGetInvAssignmentProduct_WithEmptyCategoryCode() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product = new InvAssignmentProduct();
        product.setCommodityTypeCategoryCode("");
        product.setAssetName("Test Asset");
        product.setQuantityImported(10L);
        dataList.add(product);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(new ArrayList<>());

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(0, result.size()); // Should be filtered out due to empty category code
    }

    @Test
    public void testGetInvAssignmentProduct_WithInvalidCategoryCode() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product = new InvAssignmentProduct();
        product.setCommodityTypeCategoryCode("INVALID_CODE");
        product.setAssetName("Test Asset");
        product.setQuantityImported(10L);
        dataList.add(product);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(new ArrayList<>());

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(0, result.size()); // Should be filtered out due to invalid category code
    }

    @Test
    public void testGetInvAssignmentProduct_WithDifferentCategoryCodes() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product1 = new InvAssignmentProduct();
        product1.setCommodityTypeCategoryCode("PHOI_THE_001");
        product1.setAssetName("Asset 1");
        product1.setQuantityImported(10L);
        product1.setUnitPrice(BigDecimal.valueOf(100));
        dataList.add(product1);

        InvAssignmentProduct product2 = new InvAssignmentProduct();
        product2.setCommodityTypeCategoryCode("AN_PHAM_002");
        product2.setAssetName("Asset 2");
        product2.setQuantityImported(20L);
        product2.setUnitPrice(BigDecimal.valueOf(200));
        dataList.add(product2);

        InvAssignmentProduct product3 = new InvAssignmentProduct();
        product3.setCommodityTypeCategoryCode("AN_PHAM_53_003");
        product3.setAssetName("Asset 3");
        product3.setQuantityImported(30L);
        product3.setUnitPrice(BigDecimal.valueOf(300));
        dataList.add(product3);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category1 = new InvCommodityTypeCategory();
        category1.setCode("PHOI_THE_001");
        category1.setBreadcrumbCode("CAT1|PHOI_THE_001");

        InvCommodityTypeCategory category2 = new InvCommodityTypeCategory();
        category2.setCode("AN_PHAM_002");
        category2.setBreadcrumbCode("CAT1|CAT2|AN_PHAM_002");

        InvCommodityTypeCategory category3 = new InvCommodityTypeCategory();
        category3.setCode("AN_PHAM_53_003");
        category3.setBreadcrumbCode("CAT1|CAT2|CAT3|AN_PHAM_53_003");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(Arrays.asList(category1, category2, category3));

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size()); // Should have 3 different groups
    }

    // ========== TEST GET INV ASSIGNMENT PRODUCT - CALCULATION CASES ==========

    @Test
    public void testGetInvAssignmentProduct_WithNullQuantityImported() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product = new InvAssignmentProduct();
        product.setCommodityTypeCategoryCode("AN_PHAM_001");
        product.setAssetName("Test Asset");
        product.setQuantityImported(null);
        product.setUnitPrice(BigDecimal.valueOf(100));
        dataList.add(product);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("AN_PHAM_001");
        category.setBreadcrumbCode("CAT1|CAT2|AN_PHAM_001");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(BigDecimal.ZERO, result.get(0).getTotalQuantity());
        assertEquals(0L, result.get(0).getQuantityImported());
    }

    @Test
    public void testGetInvAssignmentProduct_WithNullUnitPrice() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product1 = new InvAssignmentProduct();
        product1.setCommodityTypeCategoryCode("PHOI_THE_001");
        product1.setAssetName("Asset 1");
        product1.setQuantityImported(10L);
        product1.setUnitPrice(null); // Null unit price
        dataList.add(product1);

        InvAssignmentProduct product2 = new InvAssignmentProduct();
        product2.setCommodityTypeCategoryCode("PHOI_THE_001"); // Same category code for grouping
        product2.setAssetName("Asset 2");
        product2.setQuantityImported(20L);
        product2.setUnitPrice(BigDecimal.valueOf(200));
        dataList.add(product2);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("PHOI_THE_001");
        category.setBreadcrumbCode("CAT1|CAT2|PHOI_THE_001");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        InvAssignmentProduct groupedProduct = result.get(0);
        assertEquals(BigDecimal.valueOf(30), groupedProduct.getTotalQuantity());
        assertNotNull(groupedProduct.getUnitPrice());
        // Unit price should be calculated as: (0 + 4000) / 30 = 133.3333
        assertTrue(groupedProduct.getUnitPrice().compareTo(BigDecimal.valueOf(133.3333)) == 0);
    }


    @Test
    public void testGetInvAssignmentProduct_WithZeroTotalQuantity() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product1 = new InvAssignmentProduct();
        product1.setCommodityTypeCategoryCode("PHOI_THE_001");
        product1.setAssetName("Asset 1");
        product1.setQuantityImported(0L);
        product1.setUnitPrice(BigDecimal.valueOf(100));
        dataList.add(product1);

        InvAssignmentProduct product2 = new InvAssignmentProduct();
        product2.setCommodityTypeCategoryCode("PHOI_THE_001");
        product2.setAssetName("Asset 2");
        product2.setQuantityImported(0L);
        product2.setUnitPrice(BigDecimal.valueOf(200));
        dataList.add(product2);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("PHOI_THE_001");
        category.setBreadcrumbCode("LEVEL1|LEVEL2|PHOI_THE_001");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(BigDecimal.ZERO, result.get(0).getTotalQuantity());
        assertEquals(0L, result.get(0).getQuantityImported());
        assertEquals(0L, result.get(0).getTotalAmount());
        // When totalQuantity is 0, unitPrice should be 0 to avoid division by zero
        assertEquals(BigDecimal.ZERO, result.get(0).getUnitPrice());
    }

    @Test
    public void testGetInvAssignmentProduct_WithEmptyDataAfterFilter() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product1 = new InvAssignmentProduct();
        product1.setCommodityTypeCategoryCode("INVALID_CODE_1");
        product1.setAssetName("Test Asset 1");
        product1.setQuantityImported(10L);
        dataList.add(product1);

        InvAssignmentProduct product2 = new InvAssignmentProduct();
        product2.setCommodityTypeCategoryCode("");
        product2.setAssetName("Test Asset 2");
        product2.setQuantityImported(20L);
        dataList.add(product2);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(new ArrayList<>());

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty()); // Should be empty after filtering
    }

    // ========== TEST GET INV ASSIGNMENT PRODUCT - DUPLICATE ERROR ==========

    @Test
    public void testGetInvAssignmentProduct_DuplicateError() {
        // Given
        Long[] ids = {1L, 2L};
        Integer contractId = 123;

        List<InvGoodsReceiptNote> lstCheck = new ArrayList<>();
        InvGoodsReceiptNote note = new InvGoodsReceiptNote();
        note.setCode("EXISTING_CODE");
        lstCheck.add(note);

        // Mock duplicate check returning existing note
//        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
//                anyList(), eq(contractId)
//        )).thenReturn(lstCheck);

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId)
        );

        assertTrue(exception.getMessage().contains("BBBG đang thuộc phiếu nhập kho EXISTING_CODE"));
    }

    // ========== ADDITIONAL TEST FOR COMPLETE COVERAGE ==========

    @Test
    public void testGetInvAssignmentProduct_WithMixedValidAndInvalidCodes() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        // Mock empty duplicate check
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(
                anyList(), eq(contractId)
        )).thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        // Valid codes
        InvAssignmentProduct product1 = new InvAssignmentProduct();
        product1.setCommodityTypeCategoryCode("PHOI_THE_001");
        product1.setAssetName("Valid Asset 1");
        product1.setQuantityImported(10L);
        product1.setUnitPrice(BigDecimal.valueOf(100));
        dataList.add(product1);

        InvAssignmentProduct product2 = new InvAssignmentProduct();
        product2.setCommodityTypeCategoryCode("AN_PHAM_002");
        product2.setAssetName("Valid Asset 2");
        product2.setQuantityImported(20L);
        product2.setUnitPrice(BigDecimal.valueOf(200));
        dataList.add(product2);

        // Invalid codes
        InvAssignmentProduct product3 = new InvAssignmentProduct();
        product3.setCommodityTypeCategoryCode("INVALID_CODE");
        product3.setAssetName("Invalid Asset");
        product3.setQuantityImported(30L);
        product3.setUnitPrice(BigDecimal.valueOf(300));
        dataList.add(product3);

        InvAssignmentProduct product4 = new InvAssignmentProduct();
        product4.setCommodityTypeCategoryCode("");
        product4.setAssetName("Empty Code Asset");
        product4.setQuantityImported(40L);
        product4.setUnitPrice(BigDecimal.valueOf(400));
        dataList.add(product4);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category1 = new InvCommodityTypeCategory();
        category1.setCode("PHOI_THE_001");
        category1.setBreadcrumbCode("CAT1|PHOI_THE_001");

        InvCommodityTypeCategory category2 = new InvCommodityTypeCategory();
        category2.setCode("AN_PHAM_002");
        category2.setBreadcrumbCode("CAT1|CAT2|AN_PHAM_002");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(Arrays.asList(category1, category2));

        // When
        List<InvAssignmentProduct> result =
                goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size()); // Only valid codes should be processed
    }

    @Test
    public void testGetByIdContracts_WithNullSignDtg() {
        // Given
        Long contractId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        InvAssignment assignment = new InvAssignment();
        assignment.setId(1L);
        assignment.setAssignmentId(1L);
        assignment.setSignDtg(null); // Null signDtg

        List<InvAssignment> assignmentList = List.of(assignment);

        ResponseData<List<InvAssignment>> responseData = new ResponseData<>();
        responseData.setData(assignmentList);

        when(pamsInventoryCommonClient.getInvAssignment( eq(contractId)))
                .thenReturn(responseData);

        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailActiveByContractId(contractId.intValue()))
                .thenReturn(new ArrayList<>());

        // When
        ResponseEntity<ResponseData<Page<InvAssignment>>> response =
                goodsReceiptNoteFilterService.getByIdContracts(contractId, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().getTotalElements());
        assertNull(response.getBody().getData().getContent().get(0).getSignDTGInstant());
    }

    @Test
    public void testGetByIdContracts_WithNullAssignmentInCheckList() {
        // Given
        Long contractId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        InvAssignment assignment = new InvAssignment();
        assignment.setId(1L);
        assignment.setAssignmentId(1L);
        assignment.setSignDtg(LocalDate.now());

        List<InvAssignment> assignmentList = List.of(assignment);

        ResponseData<List<InvAssignment>> responseData = new ResponseData<>();
        responseData.setData(assignmentList);

        when(pamsInventoryCommonClient.getInvAssignment( eq(contractId)))
                .thenReturn(responseData);

        // Mock check list with null element
        List<InvGoodsReceiptNote> checkList = new ArrayList<>();
        checkList.add(null);

        // When
        ResponseEntity<ResponseData<Page<InvAssignment>>> response =
                goodsReceiptNoteFilterService.getByIdContracts(contractId, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().getTotalElements());
        assertNull(response.getBody().getData().getContent().get(0).getNote());
    }

    @Test
    public void testGetFilterExport_EmptyData() {
        // Given
        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(new ArrayList<>());
        when(invWarehouseRepository.findAll())
                .thenReturn(new ArrayList<>());
        when(commonRepository.findAllByCommonType("CM003"))
                .thenReturn(new ArrayList<>());
        when(commonRepository.findAllByCommonType("CM007"))
                .thenReturn(new ArrayList<>());
        when(commonRepository.findAllByCommonType("CM004"))
                .thenReturn(new ArrayList<>());
        when(commonRepository.findAllByCommonType("CM010"))
                .thenReturn(new ArrayList<>());

        // When
        ResponseEntity<ResponseData<ReportFilterDTO>> response =
                goodsReceiptNoteFilterService.getFilterExport();

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());

        ReportFilterDTO filterData = response.getBody().getData();
        assertTrue(filterData.getCardName().isEmpty());
        assertTrue(filterData.getWarehouse().isEmpty());
        assertTrue(filterData.getTypeCard().isEmpty());
        assertTrue(filterData.getMaterial().isEmpty());
        assertTrue(filterData.getTypeProduct().isEmpty());
        assertTrue(filterData.getTypeInputForm().isEmpty());
    }

    @Test
    public void testGetInvAssignmentProduct_WithNullQuantityInDataProcessing() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(anyList(), eq(contractId)))
                .thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product = new InvAssignmentProduct();
        product.setCommodityTypeCategoryCode("PHOI_THE_001");
        product.setAssetName("Test Asset");
        product.setQuantityImported(null); // Null quantity
        product.setUnitPrice(BigDecimal.valueOf(100));
        dataList.add(product);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("PHOI_THE_001");
        category.setBreadcrumbCode("LEVEL1|LEVEL2|PHOI_THE_001");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result = goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(BigDecimal.ZERO, result.get(0).getTotalQuantity());
    }

    @Test
    public void testGetInvAssignmentProduct_WithZeroTotalQuantityInCalculation() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(anyList(), eq(contractId)))
                .thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        InvAssignmentProduct product1 = new InvAssignmentProduct();
        product1.setCommodityTypeCategoryCode("PHOI_THE_001");
        product1.setAssetName("Asset 1");
        product1.setQuantityImported(0L);
        product1.setUnitPrice(BigDecimal.valueOf(100));
        dataList.add(product1);

        InvAssignmentProduct product2 = new InvAssignmentProduct();
        product2.setCommodityTypeCategoryCode("PHOI_THE_001");
        product2.setAssetName("Asset 2");
        product2.setQuantityImported(0L);
        product2.setUnitPrice(BigDecimal.valueOf(200));
        dataList.add(product2);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("PHOI_THE_001");
        category.setBreadcrumbCode("LEVEL1|LEVEL2|PHOI_THE_001");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result = goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(BigDecimal.ZERO, result.get(0).getTotalQuantity());
        assertEquals(BigDecimal.ZERO, result.get(0).getUnitPrice());
    }

    @Test
    public void testGetInvAssignmentProduct_WithEmptyDataAfterCategoryFilter() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(anyList(), eq(contractId)))
                .thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();
        // Only invalid category codes
        InvAssignmentProduct product1 = new InvAssignmentProduct();
        product1.setCommodityTypeCategoryCode("INVALID_CODE_1");
        product1.setAssetName("Invalid Asset 1");
        product1.setQuantityImported(10L);
        dataList.add(product1);

        InvAssignmentProduct product2 = new InvAssignmentProduct();
        product2.setCommodityTypeCategoryCode("");
        product2.setAssetName("Invalid Asset 2");
        product2.setQuantityImported(20L);
        dataList.add(product2);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(new ArrayList<>());

        // When
        List<InvAssignmentProduct> result = goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetContracts_WithNullKeyword() {
        // Given
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest();
        String keyword = null;
        Pageable pageable = PageRequest.of(0, 10);

        PageResponse<ContractResponse> pageResponse = new PageResponse<>();
        pageResponse.setContent(new ArrayList<>());
        pageResponse.setTotalElements(0);

        ResponseData<PageResponse<ContractResponse>> responseData = new ResponseData<>();
        responseData.setData(pageResponse);

        when(pamsContractClient.getContract(
                
                eq(0),
                eq(10),
                isNull(),
                anyInt()
        )).thenReturn(responseData);

        // When
        ResponseEntity<ResponseData<Page<ContractResponse>>> response =
                goodsReceiptNoteFilterService.getContracts(req, keyword, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetContracts_WithNullRequest() {
        // Given
        GoodsReceiptNoteRequest req = null;
        String keyword = "test";
        Pageable pageable = PageRequest.of(0, 10);

        PageResponse<ContractResponse> pageResponse = new PageResponse<>();
        pageResponse.setContent(new ArrayList<>());
        pageResponse.setTotalElements(0);

        ResponseData<PageResponse<ContractResponse>> responseData = new ResponseData<>();
        responseData.setData(pageResponse);

        when(pamsContractClient.getContract(
                
                eq(0),
                eq(10),
                eq(keyword),
                anyInt()
        )).thenReturn(responseData);

        // When
        ResponseEntity<ResponseData<Page<ContractResponse>>> response =
                goodsReceiptNoteFilterService.getContracts(req, keyword, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetByIdContracts_WithMatchingAssignmentId() {
        // Given
        Long contractId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        InvAssignment assignment = new InvAssignment();
        assignment.setId(1L);
        assignment.setAssignmentId(100L); // Matching assignmentId
        assignment.setSignDtg(LocalDate.now());

        List<InvAssignment> assignmentList = List.of(assignment);

        ResponseData<List<InvAssignment>> responseData = new ResponseData<>();
        responseData.setData(assignmentList);

        when(pamsInventoryCommonClient.getInvAssignment( eq(contractId)))
                .thenReturn(responseData);

        // Mock check list with matching assignmentId - sử dụng InvGoodsReceiptNoteDetailCustom với đầy đủ tham số
        InvGoodsReceiptNoteDetailCustom note = new InvGoodsReceiptNoteDetailCustom(
                100L, // assignmentID
                "ASSIGNMENT_CODE", // assignmentCode
                1L, // goodsReceiptNoteID
                "MATCHING_NOTE", // code
                1, // contractID
                "CONTRACT_NO", // contractNo
                0, // deleted
                1 // status
        );
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailActiveByContractId(contractId.intValue()))
                .thenReturn(List.of(note));

        // When
        ResponseEntity<ResponseData<Page<InvAssignment>>> response =
                goodsReceiptNoteFilterService.getByIdContracts(contractId, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        InvAssignment resultAssignment = response.getBody().getData().getContent().get(0);
        assertNotNull(resultAssignment.getNote());
        assertEquals("BBBG đang thuộc phiếu nhập kho MATCHING_NOTE", resultAssignment.getNote());
    }

    @Test
    public void testGetByIdContracts_WithNonMatchingAssignmentId() {
        // Given
        Long contractId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        InvAssignment assignment = new InvAssignment();
        assignment.setId(1L);
        assignment.setAssignmentId(100L); // Different assignmentId
        assignment.setSignDtg(LocalDate.now());

        List<InvAssignment> assignmentList = List.of(assignment);

        ResponseData<List<InvAssignment>> responseData = new ResponseData<>();
        responseData.setData(assignmentList);

        when(pamsInventoryCommonClient.getInvAssignment( eq(contractId)))
                .thenReturn(responseData);

        // Mock check list with non-matching assignmentId - sử dụng InvGoodsReceiptNoteDetailCustom
        InvGoodsReceiptNoteDetailCustom note = new InvGoodsReceiptNoteDetailCustom(
                999L, // assignmentID - Different from assignment's assignmentId
                "ASSIGNMENT_CODE",
                1L,
                "OTHER_NOTE", // code
                1,
                "CONTRACT_NO",
                0,
                1
        );
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailActiveByContractId(contractId.intValue()))
                .thenReturn(List.of(note));

        // When
        ResponseEntity<ResponseData<Page<InvAssignment>>> response =
                goodsReceiptNoteFilterService.getByIdContracts(contractId, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        InvAssignment resultAssignment = response.getBody().getData().getContent().get(0);
        assertNull(resultAssignment.getNote()); // Should be null since no match
    }

    @Test
    public void testGetByIdContracts_WithMultipleAssignmentsAndMixedMatches() {
        // Given
        Long contractId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        InvAssignment assignment1 = new InvAssignment();
        assignment1.setId(1L);
        assignment1.setAssignmentId(100L);
        assignment1.setSignDtg(LocalDate.now());

        InvAssignment assignment2 = new InvAssignment();
        assignment2.setId(2L);
        assignment2.setAssignmentId(200L);
        assignment2.setSignDtg(LocalDate.now());

        InvAssignment assignment3 = new InvAssignment();
        assignment3.setId(3L);
        assignment3.setAssignmentId(300L);
        assignment3.setSignDtg(LocalDate.now());

        List<InvAssignment> assignmentList = List.of(assignment1, assignment2, assignment3);

        ResponseData<List<InvAssignment>> responseData = new ResponseData<>();
        responseData.setData(assignmentList);

        when(pamsInventoryCommonClient.getInvAssignment( eq(contractId)))
                .thenReturn(responseData);

        // Mock check list with some matching assignmentIds - sử dụng InvGoodsReceiptNoteDetailCustom
        InvGoodsReceiptNoteDetailCustom note1 = new InvGoodsReceiptNoteDetailCustom(
                100L, // assignmentID - Matches assignment1
                "ASSIGNMENT_CODE_100",
                1L,
                "NOTE_100", // code
                1,
                "CONTRACT_NO",
                0,
                1
        );

        InvGoodsReceiptNoteDetailCustom note2 = new InvGoodsReceiptNoteDetailCustom(
                300L, // assignmentID - Matches assignment3
                "ASSIGNMENT_CODE_300",
                2L,
                "NOTE_300", // code
                1,
                "CONTRACT_NO",
                0,
                1
        );

        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailActiveByContractId(contractId.intValue()))
                .thenReturn(List.of(note1, note2));

        // When
        ResponseEntity<ResponseData<Page<InvAssignment>>> response =
                goodsReceiptNoteFilterService.getByIdContracts(contractId, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(3, response.getBody().getData().getContent().size());

        // Check assignment1 has note
        assertEquals("BBBG đang thuộc phiếu nhập kho NOTE_100",
                response.getBody().getData().getContent().get(0).getNote());

        // Check assignment2 has no note (no match)
        assertNull(response.getBody().getData().getContent().get(1).getNote());

        // Check assignment3 has note
        assertEquals("BBBG đang thuộc phiếu nhập kho NOTE_300",
                response.getBody().getData().getContent().get(2).getNote());
    }

    @Test
    public void testGetByIdContracts_WithNullAssignmentIdInAssignment() {
        // Given
        Long contractId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        InvAssignment assignment = new InvAssignment();
        assignment.setId(1L);
        assignment.setAssignmentId(null); // Null assignmentId
        assignment.setSignDtg(LocalDate.now());

        List<InvAssignment> assignmentList = List.of(assignment);

        ResponseData<List<InvAssignment>> responseData = new ResponseData<>();
        responseData.setData(assignmentList);

        when(pamsInventoryCommonClient.getInvAssignment( eq(contractId)))
                .thenReturn(responseData);

        // Mock check list - sử dụng InvGoodsReceiptNoteDetailCustom
        InvGoodsReceiptNoteDetailCustom note = new InvGoodsReceiptNoteDetailCustom(
                100L, // assignmentID
                "ASSIGNMENT_CODE",
                1L,
                "SOME_NOTE", // code
                1,
                "CONTRACT_NO",
                0,
                1
        );
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailActiveByContractId(contractId.intValue()))
                .thenReturn(List.of(note));

        // When
        ResponseEntity<ResponseData<Page<InvAssignment>>> response =
                goodsReceiptNoteFilterService.getByIdContracts(contractId, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        InvAssignment resultAssignment = response.getBody().getData().getContent().get(0);
        assertNull(resultAssignment.getNote()); // Should be null since assignmentId is null
    }

    @Test
    public void testGetByIdContracts_WithNullCodeInCheckNote() {
        // Given
        Long contractId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        InvAssignment assignment = new InvAssignment();
        assignment.setId(1L);
        assignment.setAssignmentId(100L);
        assignment.setSignDtg(LocalDate.now());

        List<InvAssignment> assignmentList = List.of(assignment);

        ResponseData<List<InvAssignment>> responseData = new ResponseData<>();
        responseData.setData(assignmentList);

        when(pamsInventoryCommonClient.getInvAssignment( eq(contractId)))
                .thenReturn(responseData);

        // Mock check list with null code - sử dụng InvGoodsReceiptNoteDetailCustom
        InvGoodsReceiptNoteDetailCustom note = new InvGoodsReceiptNoteDetailCustom(
                100L, // assignmentID - Matching assignmentId
                "ASSIGNMENT_CODE",
                1L,
                null, // Null code
                1,
                "CONTRACT_NO",
                0,
                1
        );
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailActiveByContractId(contractId.intValue()))
                .thenReturn(List.of(note));

        // When
        ResponseEntity<ResponseData<Page<InvAssignment>>> response =
                goodsReceiptNoteFilterService.getByIdContracts(contractId, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        InvAssignment resultAssignment = response.getBody().getData().getContent().get(0);
        assertNotNull(resultAssignment.getNote());
        assertEquals("BBBG đang thuộc phiếu nhập kho null", resultAssignment.getNote()); // Should handle null code
    }

    @Test
    public void testGetByIdContracts_WithEmptyCheckList() {
        // Given
        Long contractId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        InvAssignment assignment = new InvAssignment();
        assignment.setId(1L);
        assignment.setAssignmentId(100L);
        assignment.setSignDtg(LocalDate.now());

        List<InvAssignment> assignmentList = List.of(assignment);

        ResponseData<List<InvAssignment>> responseData = new ResponseData<>();
        responseData.setData(assignmentList);

        when(pamsInventoryCommonClient.getInvAssignment( eq(contractId)))
                .thenReturn(responseData);

        // Mock empty check list
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailActiveByContractId(contractId.intValue()))
                .thenReturn(new ArrayList<>());

        // When
        ResponseEntity<ResponseData<Page<InvAssignment>>> response =
                goodsReceiptNoteFilterService.getByIdContracts(contractId, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        InvAssignment resultAssignment = response.getBody().getData().getContent().get(0);
        assertNull(resultAssignment.getNote()); // Should be null since check list is empty
    }

    @Test
    public void testGetByIdContracts_WithNullElementsInCheckList() {
        // Given
        Long contractId = 1L;
        Pageable pageable = PageRequest.of(0, 10);

        InvAssignment assignment = new InvAssignment();
        assignment.setId(1L);
        assignment.setAssignmentId(100L);
        assignment.setSignDtg(LocalDate.now());

        List<InvAssignment> assignmentList = List.of(assignment);

        ResponseData<List<InvAssignment>> responseData = new ResponseData<>();
        responseData.setData(assignmentList);

        when(pamsInventoryCommonClient.getInvAssignment( eq(contractId)))
                .thenReturn(responseData);

        // Mock check list with null elements
        List<InvGoodsReceiptNoteDetailCustom> checkList = new ArrayList<>();
        checkList.add(null);
        checkList.add(new InvGoodsReceiptNoteDetailCustom(
                200L, // assignmentID - Not matching
                "ASSIGNMENT_CODE",
                1L,
                "SOME_NOTE",
                1,
                "CONTRACT_NO",
                0,
                1
        ));
        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailActiveByContractId(contractId.intValue()))
                .thenReturn(checkList);

        // When
        ResponseEntity<ResponseData<Page<InvAssignment>>> response =
                goodsReceiptNoteFilterService.getByIdContracts(contractId, pageable);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        InvAssignment resultAssignment = response.getBody().getData().getContent().get(0);
        assertNull(resultAssignment.getNote()); // Should be null since no valid match
    }

    @Test
    public void testGetInvAssignmentProduct_WithMultipleProductsInGroup_Calculation() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(anyList(), eq(contractId)))
                .thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        // Tạo danh sách sản phẩm với cùng category code để test grouping và tính toán
        List<InvAssignmentProduct> dataList = new ArrayList<>();

        InvAssignmentProduct product1 = new InvAssignmentProduct();
        product1.setCommodityTypeCategoryCode("PHOI_THE_001");
        product1.setAssetName("Asset 1");
        product1.setQuantityImported(10L);
        product1.setUnitPrice(BigDecimal.valueOf(100));
        product1.setTotalQuantity(BigDecimal.valueOf(10));
        dataList.add(product1);

        InvAssignmentProduct product2 = new InvAssignmentProduct();
        product2.setCommodityTypeCategoryCode("PHOI_THE_001");
        product2.setAssetName("Asset 2");
        product2.setQuantityImported(20L);
        product2.setUnitPrice(BigDecimal.valueOf(200));
        product2.setTotalQuantity(BigDecimal.valueOf(20));
        dataList.add(product2);

        InvAssignmentProduct product3 = new InvAssignmentProduct();
        product3.setCommodityTypeCategoryCode("PHOI_THE_001");
        product3.setAssetName("Asset 3");
        product3.setQuantityImported(30L);
        product3.setUnitPrice(BigDecimal.valueOf(300));
        product3.setTotalQuantity(BigDecimal.valueOf(30));
        dataList.add(product3);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("PHOI_THE_001");
        category.setBreadcrumbCode("LEVEL1|LEVEL2|PHOI_THE_001");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result = goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size()); // Should be grouped into one product

        InvAssignmentProduct groupedProduct = result.get(0);

        // Verify calculations
        assertEquals(BigDecimal.valueOf(60), groupedProduct.getTotalQuantity()); // 10 + 20 + 30
        assertEquals(60L, groupedProduct.getQuantityImported());

        // Total amount: (10*100) + (20*200) + (30*300) = 1000 + 4000 + 9000 = 14000
        assertEquals(14000L, groupedProduct.getTotalAmount());

        // Unit price: 14000 / 60 = 233.3333
        assertEquals(0, BigDecimal.valueOf(233.3333).compareTo(groupedProduct.getUnitPrice()));
    }

    @Test
    public void testGetInvAssignmentProduct_WithNullUnitPriceInSomeProducts() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(anyList(), eq(contractId)))
                .thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();

        InvAssignmentProduct product1 = new InvAssignmentProduct();
        product1.setCommodityTypeCategoryCode("PHOI_THE_001");
        product1.setAssetName("Asset 1");
        product1.setQuantityImported(10L);
        product1.setUnitPrice(null); // Null unit price
        product1.setTotalQuantity(BigDecimal.valueOf(10));
        dataList.add(product1);

        InvAssignmentProduct product2 = new InvAssignmentProduct();
        product2.setCommodityTypeCategoryCode("PHOI_THE_001");
        product2.setAssetName("Asset 2");
        product2.setQuantityImported(20L);
        product2.setUnitPrice(BigDecimal.valueOf(200));
        product2.setTotalQuantity(BigDecimal.valueOf(20));
        dataList.add(product2);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("PHOI_THE_001");
        category.setBreadcrumbCode("LEVEL1|LEVEL2|PHOI_THE_001");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result = goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        InvAssignmentProduct groupedProduct = result.get(0);

        // Total quantity: 10 + 20 = 30
        assertEquals(BigDecimal.valueOf(30), groupedProduct.getTotalQuantity());

        // Total amount: (10*0) + (20*200) = 4000
        assertEquals(4000L, groupedProduct.getTotalAmount());

        // Unit price: 4000 / 30 = 133.3333
        assertEquals(0, BigDecimal.valueOf(133.3333).compareTo(groupedProduct.getUnitPrice()));
    }

    @Test
    public void testGetInvAssignmentProduct_WithAllNullUnitPrices() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(anyList(), eq(contractId)))
                .thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();

        InvAssignmentProduct product1 = new InvAssignmentProduct();
        product1.setCommodityTypeCategoryCode("PHOI_THE_001");
        product1.setAssetName("Asset 1");
        product1.setQuantityImported(10L);
        product1.setUnitPrice(null);
        product1.setTotalQuantity(BigDecimal.valueOf(10));
        dataList.add(product1);

        InvAssignmentProduct product2 = new InvAssignmentProduct();
        product2.setCommodityTypeCategoryCode("PHOI_THE_001");
        product2.setAssetName("Asset 2");
        product2.setQuantityImported(20L);
        product2.setUnitPrice(null);
        product2.setTotalQuantity(BigDecimal.valueOf(20));
        dataList.add(product2);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("PHOI_THE_001");
        category.setBreadcrumbCode("LEVEL1|LEVEL2|PHOI_THE_001");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result = goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        InvAssignmentProduct groupedProduct = result.get(0);

        // Total quantity: 10 + 20 = 30
        assertEquals(BigDecimal.valueOf(30), groupedProduct.getTotalQuantity());

        // Total amount should be 0 when all unit prices are null
        assertEquals(0L, groupedProduct.getTotalAmount());

        // Unit price should be 0 when total amount is 0
        assertEquals(BigDecimal.ZERO, groupedProduct.getUnitPrice());
    }

    @Test
    public void testGetInvAssignmentProduct_WithDecimalPrecisionAndRounding() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(anyList(), eq(contractId)))
                .thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();

        InvAssignmentProduct product1 = new InvAssignmentProduct();
        product1.setCommodityTypeCategoryCode("PHOI_THE_001");
        product1.setAssetName("Asset 1");
        product1.setQuantityImported(3L);
        product1.setUnitPrice(BigDecimal.valueOf(33.3333));
        product1.setTotalQuantity(BigDecimal.valueOf(3));
        dataList.add(product1);

        InvAssignmentProduct product2 = new InvAssignmentProduct();
        product2.setCommodityTypeCategoryCode("PHOI_THE_001");
        product2.setAssetName("Asset 2");
        product2.setQuantityImported(7L);
        product2.setUnitPrice(BigDecimal.valueOf(66.6667));
        product2.setTotalQuantity(BigDecimal.valueOf(7));
        dataList.add(product2);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("PHOI_THE_001");
        category.setBreadcrumbCode("LEVEL1|LEVEL2|PHOI_THE_001");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result = goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        InvAssignmentProduct groupedProduct = result.get(0);

        // Total quantity: 3 + 7 = 10
        assertEquals(BigDecimal.valueOf(10), groupedProduct.getTotalQuantity());

        // Total amount: (3*33.3333) + (7*66.6667) = 99.9999 + 466.6669 = 566.6668 -> rounded to 567
        assertEquals(567L, groupedProduct.getTotalAmount());

        // Unit price: 566.6668 / 10 = 56.66668 -> rounded to 4 decimal places: 56.6667
        assertEquals(0, BigDecimal.valueOf(56.6667).compareTo(groupedProduct.getUnitPrice()));
    }

    @Test
    public void testGetInvAssignmentProduct_WithSingleProductInGroup() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(anyList(), eq(contractId)))
                .thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();

        InvAssignmentProduct product = new InvAssignmentProduct();
        product.setCommodityTypeCategoryCode("PHOI_THE_001");
        product.setAssetName("Single Asset");
        product.setQuantityImported(25L);
        product.setUnitPrice(BigDecimal.valueOf(150.75));
        product.setTotalQuantity(BigDecimal.valueOf(25));
        dataList.add(product);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category = new InvCommodityTypeCategory();
        category.setCode("PHOI_THE_001");
        category.setBreadcrumbCode("LEVEL1|LEVEL2|PHOI_THE_001");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(List.of(category));

        // When
        List<InvAssignmentProduct> result = goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());

        InvAssignmentProduct groupedProduct = result.get(0);

        // Values should be the same as the single product
        assertEquals(BigDecimal.valueOf(25), groupedProduct.getTotalQuantity());
        assertEquals(25L, groupedProduct.getQuantityImported());

        // Total amount: 25 * 150.75 = 3768.75 -> rounded to 3769
        assertEquals(3769L, groupedProduct.getTotalAmount());

        // Unit price should remain the same
        assertEquals(BigDecimal.valueOf(150.75), groupedProduct.getUnitPrice());
    }

    @Test
    public void testGetInvAssignmentProduct_WithMixedValidAndInvalidCategoryCodes() {
        // Given
        Long[] ids = {1L};
        Integer contractId = 123;

        when(invNativeQueryRepository.getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(anyList(), eq(contractId)))
                .thenReturn(new ArrayList<>());

        when(keycloakSecurity.getAccessToken(true)).thenReturn("test-token");

        List<InvAssignmentProduct> dataList = new ArrayList<>();

        // Valid category code
        InvAssignmentProduct product1 = new InvAssignmentProduct();
        product1.setCommodityTypeCategoryCode("PHOI_THE_001");
        product1.setAssetName("Valid Asset 1");
        product1.setQuantityImported(10L);
        product1.setUnitPrice(BigDecimal.valueOf(100));
        product1.setTotalQuantity(BigDecimal.valueOf(10));
        dataList.add(product1);

        // Invalid category code
        InvAssignmentProduct product2 = new InvAssignmentProduct();
        product2.setCommodityTypeCategoryCode("INVALID_CODE");
        product2.setAssetName("Invalid Asset");
        product2.setQuantityImported(20L);
        product2.setUnitPrice(BigDecimal.valueOf(200));
        product2.setTotalQuantity(BigDecimal.valueOf(20));
        dataList.add(product2);

        // Valid category code
        InvAssignmentProduct product3 = new InvAssignmentProduct();
        product3.setCommodityTypeCategoryCode("AN_PHAM_002");
        product3.setAssetName("Valid Asset 2");
        product3.setQuantityImported(30L);
        product3.setUnitPrice(BigDecimal.valueOf(300));
        product3.setTotalQuantity(BigDecimal.valueOf(30));
        dataList.add(product3);

        ResponseData<List<InvAssignmentProduct>> responseData = new ResponseData<>();
        responseData.setData(dataList);

        when(pamsInventoryCommonClient.getListCommodity(
                isNull(),
                isNull(),
                isNull(),
                isNull(),
                eq("1"),
                eq(contractId),
                anyInt()
        )).thenReturn(responseData);

        InvCommodityTypeCategory category1 = new InvCommodityTypeCategory();
        category1.setCode("PHOI_THE_001");
        category1.setBreadcrumbCode("LEVEL1|LEVEL2|PHOI_THE_001");

        InvCommodityTypeCategory category2 = new InvCommodityTypeCategory();
        category2.setCode("AN_PHAM_002");
        category2.setBreadcrumbCode("LEVEL1|LEVEL2|AN_PHAM_002");

        when(invCommodityTypeCategoryRepository.findAllByLevel(3))
                .thenReturn(Arrays.asList(category1, category2));

        // When
        List<InvAssignmentProduct> result = goodsReceiptNoteFilterService.getInvAssignmentProduct(ids, contractId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size()); // Only valid category codes should be processed

        // Find products by category code
        InvAssignmentProduct phoiTheProduct = result.stream()
                .filter(p -> "PHOI_THE_001".equals(p.getCommodityTypeCategoryCode()))
                .findFirst().orElse(null);
        InvAssignmentProduct anPhamProduct = result.stream()
                .filter(p -> "AN_PHAM_002".equals(p.getCommodityTypeCategoryCode()))
                .findFirst().orElse(null);

        assertNotNull(phoiTheProduct);
        assertNotNull(anPhamProduct);

        // Verify calculations for PHOI_THE_001
        assertEquals(BigDecimal.valueOf(10), phoiTheProduct.getTotalQuantity());
        assertEquals(1000L, phoiTheProduct.getTotalAmount());
        assertEquals(BigDecimal.valueOf(100), phoiTheProduct.getUnitPrice());

        // Verify calculations for AN_PHAM_002
        assertEquals(BigDecimal.valueOf(30), anPhamProduct.getTotalQuantity());
        assertEquals(9000L, anPhamProduct.getTotalAmount());
        assertEquals(BigDecimal.valueOf(300), anPhamProduct.getUnitPrice());
    }


    @Test
    void create_marksOldAssignmentsDeleted_andSaves() {
        // given
        GoodsReceiptNoteCreateRequest req = new GoodsReceiptNoteCreateRequest();
        req.setAssignmentId(801L);
        req.setCreatorId("creator-old-ass");
        req.setContractId(990L);
        req.setWarehouseId(20L);

        // warehouse
        InvWarehouse wh = new InvWarehouse();
        wh.setId(20L);
        wh.setGlCode("GL20");
        when(invWarehouseRepository.findById(20L)).thenReturn(Optional.of(wh));

        // assignment từ PAMS Inventory
        InvAssignment ass = new InvAssignment();
        ass.setAssignmentId(801L);
        ass.setAssignmentCode("ASS-801");
        ass.setContractID(990L);
        ResponseData<InvAssignment> rdAss = new ResponseData<>();
        rdAss.setData(ass);
        when(pamsInventoryCommonClient.getInvAssignmentByAssignmentId(eq(801L)))
                .thenReturn(rdAss);

        // PAMS Contract (cho qua)
        com.smart.warehouse.model.dto.ContractProductDTO cp = new com.smart.warehouse.model.dto.ContractProductDTO();
        ResponseData<com.smart.warehouse.model.dto.ContractProductDTO> rdCp = new ResponseData<>();
        rdCp.setData(cp);
        when(pamsContractClient.getContractProduct( anyLong()))
                .thenReturn(rdCp);

        // Lần save đầu set id để generateCode; lần sau trả về như cũ
        when(invGoodsReceiptNoteRepository.save(any())).thenAnswer(inv -> {
            InvGoodsReceiptNote saved = inv.getArgument(0);
            if (saved.getId() == null) saved.setId(6000L);
            return saved;
        });

        // Dữ liệu "old assignment" để nhánh xóa chạy
        InvAssignment old1 = new InvAssignment();
        old1.setId(1L);
        old1.setDeleted(com.smart.receipt.data.model.contanst.GlobalConstant.NOT_DELETE);
        old1.setCreatedDTGInstant(null);
        old1.setUpdatedDTG(null);

        // Không có old assignmentProduct để đơn giản
        when(assignmentProductRepository.findAllByGoodsReceiptNoteCodeAndDeleted(
                anyString(), eq(com.smart.receipt.data.model.contanst.GlobalConstant.NOT_DELETE)))
                .thenReturn(java.util.Collections.emptyList());

        // commodity cho qua
        when(keycloakSecurity.getAccessToken(true)).thenReturn("Bearer token");
        ResponseData<java.util.List<InvAssignmentProduct>> rdCommodity = new ResponseData<>();
        rdCommodity.setData(java.util.Collections.emptyList());
        when(pamsInventoryCommonClient.getListCommodity( any(), any(), any(), any(),
                anyString(), anyInt(), anyInt())).thenReturn(rdCommodity);

        try (MockedStatic<Utils> mocked = org.mockito.Mockito.mockStatic(Utils.class)) {
            mocked.when(Utils::currentUserId).thenReturn("u-id");
            mocked.when(Utils::getCurrentUserName).thenReturn("tester");

            // when
            var res = goodsReceiptNoteService.create(req, Optional.empty());

            // then
            assertNotNull(res);

            // Bắt tham số saveAll của assignmentOldData
            ArgumentCaptor<List<InvAssignment>> assCaptor = ArgumentCaptor.forClass(java.util.List.class);
            java.util.List<InvAssignment> savedOld = assCaptor.getValue();
            assertEquals(1, savedOld.size());

            InvAssignment updated = savedOld.getFirst();
            // Đã chuyển sang trạng thái xóa
            assertEquals(com.smart.receipt.data.model.contanst.GlobalConstant.IS_DELETE, updated.getDeleted());
            // Đã set thời gian
            assertNotNull(updated.getCreatedDTGInstant(), "createdDTGInstant phải được set");
            assertNotNull(updated.getUpdatedDTG(), "updatedDTG phải được set");
        }
    }

}