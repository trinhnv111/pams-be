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
import com.smart.warehouse.model.request.GoodsReceiptNoteDetailSearchRequest;
import com.smart.warehouse.model.response.GoodsReceiptNoteDetailResponse;
import com.smart.warehouse.repository.custom.GoodsReceiptNoteDetailRepositoryCustom;
import com.smart.warehouse.services.impl.GoodsReceiptNoteDetailServiceImpl;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GoodsReceiptNoteDetailServiceImplTest {

    @Mock
    private GoodsReceiptNoteDetailRepositoryCustom goodsReceiptNoteRepositoryDetailCustom;

    @InjectMocks
    private GoodsReceiptNoteDetailServiceImpl goodsReceiptNoteDetailService;

    private GoodsReceiptNoteDetailSearchRequest searchRequest;
    private GoodsReceiptNoteDetailResponse detailResponse1;
    private GoodsReceiptNoteDetailResponse detailResponse2;
    private GoodsReceiptNoteDetailResponse detailResponseWithNullValues;

    @BeforeEach
    void setUp() {
        searchRequest = new GoodsReceiptNoteDetailSearchRequest();
        searchRequest.setPage(0);
        searchRequest.setSize(10);

        // Tạo mock data với đầy đủ giá trị
        detailResponse1 = GoodsReceiptNoteDetailResponse.builder()
                .handoverQuantity(5)
                .priceBeforeVat(new BigDecimal("1000000"))
                .totalAmountBeforeVat(new BigDecimal("5000000"))
                .vat(new BigDecimal("10"))
                .commodityCodeL1("51000")
                .commodityCodeL2("510001")
                .commodityNameL2("Thẻ ATM")
                .supplierName("Supplier A")
                .build();

        // Tạo mock data với một số giá trị null để test logic fill data
        detailResponseWithNullValues = GoodsReceiptNoteDetailResponse.builder()
                .handoverQuantity(null)
                .priceBeforeVat(new BigDecimal("2000000"))
                .totalAmountBeforeVat(null)
                .vat(null)
                .commodityCodeL1(null)
                .commodityCodeL2(null)
                .commodityNameL2(null)
                .supplierName("Supplier B")
                .build();

        detailResponse2 = GoodsReceiptNoteDetailResponse.builder()
                .handoverQuantity(3)
                .priceBeforeVat(new BigDecimal("1500000"))
                .totalAmountBeforeVat(new BigDecimal("4500000"))
                .vat(new BigDecimal("8"))
                .commodityCodeL1("52000")
                .commodityCodeL2("520001")
                .commodityNameL2("Thẻ tín dụng")
                .supplierName("Supplier C")
                .build();
    }

    @Test
    void testSearch_Success() {
        // Given
        List<GoodsReceiptNoteDetailResponse> content = Arrays.asList(detailResponse1, detailResponse2);
        Page<GoodsReceiptNoteDetailResponse> mockPage = new PageImpl<>(content, PageRequest.of(0, 10), 2);

        when(goodsReceiptNoteRepositoryDetailCustom.search(any(GoodsReceiptNoteDetailSearchRequest.class)))
                .thenReturn(mockPage);

        // When
        Page<GoodsReceiptNoteDetailResponse> result = goodsReceiptNoteDetailService.search(searchRequest);

        // Then
        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
        assertEquals(2, result.getContent().size());

        // Verify data processing logic
        GoodsReceiptNoteDetailResponse firstResult = result.getContent().get(0);
        assertNotNull(firstResult.getHandoverQuantity());
        assertNotNull(firstResult.getTotalAmountBeforeVat());
        assertNotNull(firstResult.getVat());
        assertNotNull(firstResult.getCommodityCodeL1());
        assertNotNull(firstResult.getCommodityCodeL2());
        assertNotNull(firstResult.getCommodityNameL2());

        verify(goodsReceiptNoteRepositoryDetailCustom, times(1)).search(searchRequest);
    }

    @Test
    void testSearch_WithNullValues_FillDefaultData() {
        // Given
        List<GoodsReceiptNoteDetailResponse> content = Collections.singletonList(detailResponseWithNullValues);
        Page<GoodsReceiptNoteDetailResponse> mockPage = new PageImpl<>(content, PageRequest.of(0, 10), 1);

        when(goodsReceiptNoteRepositoryDetailCustom.search(any(GoodsReceiptNoteDetailSearchRequest.class)))
                .thenReturn(mockPage);

        // When
        Page<GoodsReceiptNoteDetailResponse> result = goodsReceiptNoteDetailService.search(searchRequest);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());

        GoodsReceiptNoteDetailResponse processedDetail = result.getContent().get(0);

        // Verify default values are set
        assertEquals(Integer.valueOf(1), processedDetail.getHandoverQuantity());
        assertEquals(new BigDecimal("2000000"), processedDetail.getTotalAmountBeforeVat()); // 2000000 * 1
        assertEquals(BigDecimal.ZERO, processedDetail.getVat());
        assertEquals("51000", processedDetail.getCommodityCodeL1());
        assertEquals("510002", processedDetail.getCommodityCodeL2());
        assertEquals("Data phôi thẻ", processedDetail.getCommodityNameL2());

        verify(goodsReceiptNoteRepositoryDetailCustom, times(1)).search(searchRequest);
    }

    @Test
    void testSearch_EmptyResult() {
        // Given
        Page<GoodsReceiptNoteDetailResponse> emptyPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
        when(goodsReceiptNoteRepositoryDetailCustom.search(any(GoodsReceiptNoteDetailSearchRequest.class)))
                .thenReturn(emptyPage);

        // When
        Page<GoodsReceiptNoteDetailResponse> result = goodsReceiptNoteDetailService.search(searchRequest);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());
        verify(goodsReceiptNoteRepositoryDetailCustom, times(1)).search(searchRequest);
    }

    @Test
    void testSearch_Exception() {
        // Given
        when(goodsReceiptNoteRepositoryDetailCustom.search(any(GoodsReceiptNoteDetailSearchRequest.class)))
                .thenThrow(new RuntimeException("Database error"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> goodsReceiptNoteDetailService.search(searchRequest));

        verify(goodsReceiptNoteRepositoryDetailCustom, times(1)).search(searchRequest);
    }

    @Test
    void testExportExcel_Success() throws Exception {
        // Given
        Integer goodsReceiptNoteId = 1;
        String searchText = "test";

        List<GoodsReceiptNoteDetailResponse> content = Arrays.asList(detailResponse1, detailResponse2);
        Page<GoodsReceiptNoteDetailResponse> mockPage = new PageImpl<>(content, PageRequest.of(0, 1000000), 2);

        when(goodsReceiptNoteRepositoryDetailCustom.search(any(GoodsReceiptNoteDetailSearchRequest.class)))
                .thenReturn(mockPage);

        // When
        byte[] result = goodsReceiptNoteDetailService.exportExcel(goodsReceiptNoteId, searchText);

        // Then
        assertNotNull(result);
        assertTrue(result.length > 0);

        // Verify that search was called with correct parameters
        verify(goodsReceiptNoteRepositoryDetailCustom, times(1)).search(argThat(request ->
                request.getGoodsReceiptNoteId().equals(goodsReceiptNoteId) &&
                        request.getSearchText().equals(searchText) &&
                        request.getSize() == 1000000
        ));
    }

    @Test
    void testExportExcel_WithNullValues() throws Exception {
        // Given
        Integer goodsReceiptNoteId = 2;
        String searchText = null;

        List<GoodsReceiptNoteDetailResponse> content = Collections.singletonList(detailResponseWithNullValues);
        Page<GoodsReceiptNoteDetailResponse> mockPage = new PageImpl<>(content, PageRequest.of(0, 1000000), 1);

        when(goodsReceiptNoteRepositoryDetailCustom.search(any(GoodsReceiptNoteDetailSearchRequest.class)))
                .thenReturn(mockPage);

        // When
        byte[] result = goodsReceiptNoteDetailService.exportExcel(goodsReceiptNoteId, searchText);

        // Then
        assertNotNull(result);
        assertTrue(result.length > 0);

        verify(goodsReceiptNoteRepositoryDetailCustom, times(1)).search(argThat(request ->
                request.getGoodsReceiptNoteId().equals(goodsReceiptNoteId) &&
                        request.getSearchText() == null &&
                        request.getSize() == 1000000
        ));
    }

    @Test
    void testExportExcel_EmptyData() throws Exception {
        // Given
        Integer goodsReceiptNoteId = 3;
        String searchText = "nonexistent";

        Page<GoodsReceiptNoteDetailResponse> emptyPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 1000000), 0);
        when(goodsReceiptNoteRepositoryDetailCustom.search(any(GoodsReceiptNoteDetailSearchRequest.class)))
                .thenReturn(emptyPage);

        // When
        byte[] result = goodsReceiptNoteDetailService.exportExcel(goodsReceiptNoteId, searchText);

        // Then
        assertNotNull(result);
        assertTrue(result.length > 0); // Excel file should still be created even with empty data

        verify(goodsReceiptNoteRepositoryDetailCustom, times(1)).search(argThat(request ->
                request.getGoodsReceiptNoteId().equals(goodsReceiptNoteId) &&
                        request.getSearchText().equals(searchText) &&
                        request.getSize() == 1000000
        ));
    }

    @Test
    void testExportExcel_Exception() {
        // Given
        Integer goodsReceiptNoteId = 4;
        String searchText = "test";

        when(goodsReceiptNoteRepositoryDetailCustom.search(any(GoodsReceiptNoteDetailSearchRequest.class)))
                .thenThrow(new RuntimeException("Database error"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> goodsReceiptNoteDetailService.exportExcel(goodsReceiptNoteId, searchText));

        verify(goodsReceiptNoteRepositoryDetailCustom, times(1)).search(argThat(request ->
                request.getGoodsReceiptNoteId().equals(goodsReceiptNoteId) &&
                        request.getSearchText().equals(searchText) &&
                        request.getSize() == 1000000
        ));
    }

    @Test
    void testExportExcel_WithNullGoodsReceiptNoteId() throws Exception {
        // Given
        String searchText = "test";

        List<GoodsReceiptNoteDetailResponse> content = Collections.singletonList(detailResponse1);
        Page<GoodsReceiptNoteDetailResponse> mockPage = new PageImpl<>(content, PageRequest.of(0, 1000000), 1);

        when(goodsReceiptNoteRepositoryDetailCustom.search(any(GoodsReceiptNoteDetailSearchRequest.class)))
                .thenReturn(mockPage);

        // When
        byte[] result = goodsReceiptNoteDetailService.exportExcel(null, searchText);

        // Then
        assertNotNull(result);
        assertTrue(result.length > 0);

        verify(goodsReceiptNoteRepositoryDetailCustom, times(1)).search(argThat(request ->
                request.getGoodsReceiptNoteId() == null &&
                        request.getSearchText().equals(searchText) &&
                        request.getSize() == 1000000
        ));
    }

    @Test
    void testSearch_WithNullRequest() {
        // Given
        List<GoodsReceiptNoteDetailResponse> content = Collections.singletonList(detailResponse1);
        Page<GoodsReceiptNoteDetailResponse> mockPage = new PageImpl<>(content, PageRequest.of(0, 10), 1);

        when(goodsReceiptNoteRepositoryDetailCustom.search(isNull()))
                .thenReturn(mockPage);

        // When
        Page<GoodsReceiptNoteDetailResponse> result = goodsReceiptNoteDetailService.search(null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(goodsReceiptNoteRepositoryDetailCustom, times(1)).search(null);
    }
}