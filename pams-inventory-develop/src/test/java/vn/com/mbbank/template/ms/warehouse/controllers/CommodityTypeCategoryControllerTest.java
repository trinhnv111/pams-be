package vn.com.mbbank.template.ms.warehouse.controllers;

import com.smart.client.utils.ResponseData;
import com.smart.warehouse.controllers.CommodityTypeCategoryController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import com.smart.warehouse.model.request.CommodityTypeCategorySearchRequest;
import com.smart.warehouse.model.response.CommodityTypeCategoryResponse;
import com.smart.warehouse.services.CommodityTypeCategoryService;
import org.springframework.http.ResponseEntity;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommodityTypeCategoryControllerTest {

    @Mock
    private CommodityTypeCategoryService commodityTypeCategoryService;

    @InjectMocks
    private CommodityTypeCategoryController commodityTypeCategoryController;

    private CommodityTypeCategorySearchRequest mockRequest;
    private CommodityTypeCategoryResponse mockResponse;
    private Page<CommodityTypeCategoryResponse> mockPage;

    @BeforeEach
    void setUp() {
        mockRequest = new CommodityTypeCategorySearchRequest();
        mockRequest.setPage(0);
        mockRequest.setSize(10);

        mockResponse = new CommodityTypeCategoryResponse();
        mockResponse.setCommodityTypeCategoryId(1);
        mockResponse.setName("Test Category");
        mockResponse.setCode("CAT001");
        mockResponse.setParentId(0L);

        mockPage = new PageImpl<>(Collections.singletonList(mockResponse));
    }

    @Test
    void findAllCommodityTypeCategoryWithLevel2_Success() {
        // Given
        when(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel2(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<CommodityTypeCategoryResponse>>> response =
                commodityTypeCategoryController.findAllCommodityTypeCategoryWithLevel2(mockRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertEquals(1, response.getBody().getData().getContent().size());
        assertEquals(mockResponse, response.getBody().getData().getContent().get(0));

        verify(commodityTypeCategoryService).findAllCommodityTypeCategoryWithLevel2(mockRequest);
    }

    @Test
    void findAllCommodityTypeCategoryWithLevel2_EmptyResult() {
        // Given
        Page<CommodityTypeCategoryResponse> emptyPage = new PageImpl<>(Collections.emptyList());
        when(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel2(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(emptyPage);

        // When
        ResponseEntity<ResponseData<Page<CommodityTypeCategoryResponse>>> response =
                commodityTypeCategoryController.findAllCommodityTypeCategoryWithLevel2(mockRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertTrue(response.getBody().getData().getContent().isEmpty());

        verify(commodityTypeCategoryService).findAllCommodityTypeCategoryWithLevel2(mockRequest);
    }

    @Test
    void findAllCommodityTypeCategoryWithLevel2_MultipleResults() {
        // Given
        CommodityTypeCategoryResponse response2 = new CommodityTypeCategoryResponse();
        response2.setCommodityTypeCategoryId(2);
        response2.setName("Test Category 2");
        response2.setCode("CAT002");
        response2.setParentId(0L);

        Page<CommodityTypeCategoryResponse> multiplePage = new PageImpl<>(
                java.util.Arrays.asList(mockResponse, response2)
        );

        when(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel2(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(multiplePage);

        // When
        ResponseEntity<ResponseData<Page<CommodityTypeCategoryResponse>>> response =
                commodityTypeCategoryController.findAllCommodityTypeCategoryWithLevel2(mockRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertEquals(2, response.getBody().getData().getContent().size());

        verify(commodityTypeCategoryService).findAllCommodityTypeCategoryWithLevel2(mockRequest);
    }

    @Test
    void findAllCommodityTypeCategoryWithLevel2_WithSearchText() {
        // Given
        mockRequest.setSearchText("Test");
        when(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel2(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<CommodityTypeCategoryResponse>>> response =
                commodityTypeCategoryController.findAllCommodityTypeCategoryWithLevel2(mockRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());

        verify(commodityTypeCategoryService).findAllCommodityTypeCategoryWithLevel2(mockRequest);
    }

    @Test
    void findAllCommodityTypeCategoryWithLevel2_WithCommodityTypeCategoryId() {
        // Given
        mockRequest.setCommodityTypeCategoryId(1);
        when(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel2(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<CommodityTypeCategoryResponse>>> response =
                commodityTypeCategoryController.findAllCommodityTypeCategoryWithLevel2(mockRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());

        verify(commodityTypeCategoryService).findAllCommodityTypeCategoryWithLevel2(mockRequest);
    }

    @Test
    void findAllCommodityTypeCategoryWithLevel3ByParentId_Success() {
        // Given
        mockResponse.setParentId(1L);
        when(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel3ByParentId(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<CommodityTypeCategoryResponse>>> response =
                commodityTypeCategoryController.findAllCommodityTypeCategoryWithLevel3ByParentId(mockRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertEquals(1, response.getBody().getData().getContent().size());
        assertEquals(mockResponse, response.getBody().getData().getContent().get(0));

        verify(commodityTypeCategoryService).findAllCommodityTypeCategoryWithLevel3ByParentId(mockRequest);
    }

    @Test
    void findAllCommodityTypeCategoryWithLevel3ByParentId_EmptyResult() {
        // Given
        Page<CommodityTypeCategoryResponse> emptyPage = new PageImpl<>(Collections.emptyList());
        when(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel3ByParentId(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(emptyPage);

        // When
        ResponseEntity<ResponseData<Page<CommodityTypeCategoryResponse>>> response =
                commodityTypeCategoryController.findAllCommodityTypeCategoryWithLevel3ByParentId(mockRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertTrue(response.getBody().getData().getContent().isEmpty());

        verify(commodityTypeCategoryService).findAllCommodityTypeCategoryWithLevel3ByParentId(mockRequest);
    }

    @Test
    void findAllCommodityTypeCategoryWithLevel3ByParentId_WithParentIdSet() {
        // Given
        mockRequest.setParentId(1);
        mockResponse.setParentId(1L);

        when(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel3ByParentId(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<CommodityTypeCategoryResponse>>> response =
                commodityTypeCategoryController.findAllCommodityTypeCategoryWithLevel3ByParentId(mockRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());
        assertEquals(1, response.getBody().getData().getContent().size());

        verify(commodityTypeCategoryService).findAllCommodityTypeCategoryWithLevel3ByParentId(mockRequest);
    }

    @Test
    void findAllCommodityTypeCategoryWithLevel3ByParentId_WithSearchText() {
        // Given
        mockRequest.setSearchText("Level3");
        mockResponse.setParentId(1L);

        when(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel3ByParentId(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<CommodityTypeCategoryResponse>>> response =
                commodityTypeCategoryController.findAllCommodityTypeCategoryWithLevel3ByParentId(mockRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());

        verify(commodityTypeCategoryService).findAllCommodityTypeCategoryWithLevel3ByParentId(mockRequest);
    }

    @Test
    void findAllCommodityTypeCategoryWithLevel3ByParentId_WithCommodityTypeCategoryId() {
        // Given
        mockRequest.setCommodityTypeCategoryId(5);
        mockResponse.setParentId(1L);

        when(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel3ByParentId(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<CommodityTypeCategoryResponse>>> response =
                commodityTypeCategoryController.findAllCommodityTypeCategoryWithLevel3ByParentId(mockRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getData());

        verify(commodityTypeCategoryService).findAllCommodityTypeCategoryWithLevel3ByParentId(mockRequest);
    }

    @Test
    void findAllCommodityTypeCategoryWithLevel2_VerifyServiceCall() {
        // Given
        when(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel2(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(mockPage);

        // When
        commodityTypeCategoryController.findAllCommodityTypeCategoryWithLevel2(mockRequest);

        // Then
        verify(commodityTypeCategoryService, times(1)).findAllCommodityTypeCategoryWithLevel2(mockRequest);
        verifyNoMoreInteractions(commodityTypeCategoryService);
    }

    @Test
    void findAllCommodityTypeCategoryWithLevel3ByParentId_VerifyServiceCall() {
        // Given
        when(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel3ByParentId(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(mockPage);

        // When
        commodityTypeCategoryController.findAllCommodityTypeCategoryWithLevel3ByParentId(mockRequest);

        // Then
        verify(commodityTypeCategoryService, times(1)).findAllCommodityTypeCategoryWithLevel3ByParentId(mockRequest);
        verifyNoMoreInteractions(commodityTypeCategoryService);
    }

    @Test
    void findAllCommodityTypeCategoryWithLevel2_NullRequest() {
        // Given
        when(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel2(isNull()))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<CommodityTypeCategoryResponse>>> response =
                commodityTypeCategoryController.findAllCommodityTypeCategoryWithLevel2(null);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        verify(commodityTypeCategoryService).findAllCommodityTypeCategoryWithLevel2(null);
    }

    @Test
    void findAllCommodityTypeCategoryWithLevel3ByParentId_NullRequest() {
        // Given
        when(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel3ByParentId(isNull()))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<CommodityTypeCategoryResponse>>> response =
                commodityTypeCategoryController.findAllCommodityTypeCategoryWithLevel3ByParentId(null);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        verify(commodityTypeCategoryService).findAllCommodityTypeCategoryWithLevel3ByParentId(null);
    }

    @Test
    void findAllCommodityTypeCategoryWithLevel2_CheckResponseDataStructure() {
        // Given
        when(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel2(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<CommodityTypeCategoryResponse>>> response =
                commodityTypeCategoryController.findAllCommodityTypeCategoryWithLevel2(mockRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        ResponseData<Page<CommodityTypeCategoryResponse>> responseData = response.getBody();
        assertNotNull(responseData);
        assertNotNull(responseData.getData());

        Page<CommodityTypeCategoryResponse> pageData = responseData.getData();
        assertEquals(1, pageData.getContent().size());

        CommodityTypeCategoryResponse firstItem = pageData.getContent().get(0);
        assertEquals(1, firstItem.getCommodityTypeCategoryId());
        assertEquals("Test Category", firstItem.getName());
        assertEquals("CAT001", firstItem.getCode());
        assertEquals(0L, firstItem.getParentId());
    }

    @Test
    void findAllCommodityTypeCategoryWithLevel3ByParentId_CheckResponseDataStructure() {
        // Given
        mockResponse.setCommodityTypeCategoryId(3);
        mockResponse.setName("Level 3 Category");
        mockResponse.setCode("CAT003");
        mockResponse.setParentId(2L);

        when(commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel3ByParentId(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(mockPage);

        // When
        ResponseEntity<ResponseData<Page<CommodityTypeCategoryResponse>>> response =
                commodityTypeCategoryController.findAllCommodityTypeCategoryWithLevel3ByParentId(mockRequest);

        // Then
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());

        ResponseData<Page<CommodityTypeCategoryResponse>> responseData = response.getBody();
        assertNotNull(responseData);
        assertNotNull(responseData.getData());

        Page<CommodityTypeCategoryResponse> pageData = responseData.getData();
        assertEquals(1, pageData.getContent().size());

        CommodityTypeCategoryResponse firstItem = pageData.getContent().get(0);
        assertEquals(3, firstItem.getCommodityTypeCategoryId());
        assertEquals("Level 3 Category", firstItem.getName());
        assertEquals("CAT003", firstItem.getCode());
        assertEquals(2L, firstItem.getParentId());
    }
}