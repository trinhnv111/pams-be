package vn.com.mbbank.template.ms.warehouse.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.smart.client.exceptions.ApplicationException;
import com.smart.warehouse.model.request.CommodityTypeCategorySearchRequest;
import com.smart.warehouse.model.response.CommodityTypeCategoryResponse;
import com.smart.warehouse.repository.custom.CommodityTypeCategoryRepositoryCustom;
import com.smart.warehouse.services.impl.CommodityTypeCategoryServiceImpl;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommodityTypeCategoryServiceImplTest {

    @Mock
    private CommodityTypeCategoryRepositoryCustom commodityTypeCategoryRepositoryCustom;

    @InjectMocks
    private CommodityTypeCategoryServiceImpl commodityTypeCategoryService;

    private CommodityTypeCategorySearchRequest request;
    private Page<CommodityTypeCategoryResponse> mockPage;

    @BeforeEach
    void setUp() {
        request = new CommodityTypeCategorySearchRequest();
        request.setPage(0);
        request.setSize(10);

        CommodityTypeCategoryResponse response = new CommodityTypeCategoryResponse();
        mockPage = new PageImpl<>(Collections.singletonList(response), PageRequest.of(0, 10), 1);
    }

    @Test
    void testFindAllCommodityTypeCategoryWithLevel2_Success() {
        // Given
        when(commodityTypeCategoryRepositoryCustom.findAllCommodityTypeCategoryWithLevel2(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(mockPage);

        // When
        Page<CommodityTypeCategoryResponse> result = commodityTypeCategoryService
                .findAllCommodityTypeCategoryWithLevel2(request);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(commodityTypeCategoryRepositoryCustom, times(1))
                .findAllCommodityTypeCategoryWithLevel2(request);
    }

    @Test
    void testFindAllCommodityTypeCategoryWithLevel2_Exception() {
        // Given
        when(commodityTypeCategoryRepositoryCustom.findAllCommodityTypeCategoryWithLevel2(any(CommodityTypeCategorySearchRequest.class)))
                .thenThrow(new RuntimeException("Database error"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel2(request)
        );

        verify(commodityTypeCategoryRepositoryCustom, times(1))
                .findAllCommodityTypeCategoryWithLevel2(request);
    }

    @Test
    void testFindAllCommodityTypeCategoryWithLevel3ByParentId_Success() {
        // Given
        when(commodityTypeCategoryRepositoryCustom.findAllCommodityTypeCategoryWithLevel3ByParentId(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(mockPage);

        // When
        Page<CommodityTypeCategoryResponse> result = commodityTypeCategoryService
                .findAllCommodityTypeCategoryWithLevel3ByParentId(request);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(commodityTypeCategoryRepositoryCustom, times(1))
                .findAllCommodityTypeCategoryWithLevel3ByParentId(request);
    }

    @Test
    void testFindAllCommodityTypeCategoryWithLevel3ByParentId_Exception() {
        // Given
        when(commodityTypeCategoryRepositoryCustom.findAllCommodityTypeCategoryWithLevel3ByParentId(any(CommodityTypeCategorySearchRequest.class)))
                .thenThrow(new RuntimeException("Database error"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class, () ->
                commodityTypeCategoryService.findAllCommodityTypeCategoryWithLevel3ByParentId(request)
        );

        verify(commodityTypeCategoryRepositoryCustom, times(1))
                .findAllCommodityTypeCategoryWithLevel3ByParentId(request);
    }

    @Test
    void testFindAllCommodityTypeCategoryWithLevel2_WithNullRequest() {
        // Given
        when(commodityTypeCategoryRepositoryCustom.findAllCommodityTypeCategoryWithLevel2(isNull()))
                .thenReturn(mockPage);

        // When
        Page<CommodityTypeCategoryResponse> result = commodityTypeCategoryService
                .findAllCommodityTypeCategoryWithLevel2(null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(commodityTypeCategoryRepositoryCustom, times(1))
                .findAllCommodityTypeCategoryWithLevel2(null);
    }

    @Test
    void testFindAllCommodityTypeCategoryWithLevel3ByParentId_WithNullRequest() {
        // Given
        when(commodityTypeCategoryRepositoryCustom.findAllCommodityTypeCategoryWithLevel3ByParentId(isNull()))
                .thenReturn(mockPage);

        // When
        Page<CommodityTypeCategoryResponse> result = commodityTypeCategoryService
                .findAllCommodityTypeCategoryWithLevel3ByParentId(null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(commodityTypeCategoryRepositoryCustom, times(1))
                .findAllCommodityTypeCategoryWithLevel3ByParentId(null);
    }

    @Test
    void testFindAllCommodityTypeCategoryWithLevel2_EmptyResult() {
        // Given
        Page<CommodityTypeCategoryResponse> emptyPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
        when(commodityTypeCategoryRepositoryCustom.findAllCommodityTypeCategoryWithLevel2(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(emptyPage);

        // When
        Page<CommodityTypeCategoryResponse> result = commodityTypeCategoryService
                .findAllCommodityTypeCategoryWithLevel2(request);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());
        verify(commodityTypeCategoryRepositoryCustom, times(1))
                .findAllCommodityTypeCategoryWithLevel2(request);
    }

    @Test
    void testFindAllCommodityTypeCategoryWithLevel3ByParentId_EmptyResult() {
        // Given
        Page<CommodityTypeCategoryResponse> emptyPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
        when(commodityTypeCategoryRepositoryCustom.findAllCommodityTypeCategoryWithLevel3ByParentId(any(CommodityTypeCategorySearchRequest.class)))
                .thenReturn(emptyPage);

        // When
        Page<CommodityTypeCategoryResponse> result = commodityTypeCategoryService
                .findAllCommodityTypeCategoryWithLevel3ByParentId(request);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());
        verify(commodityTypeCategoryRepositoryCustom, times(1))
                .findAllCommodityTypeCategoryWithLevel3ByParentId(request);
    }
}