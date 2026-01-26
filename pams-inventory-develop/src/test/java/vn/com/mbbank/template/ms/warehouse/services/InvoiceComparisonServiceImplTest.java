package vn.com.mbbank.template.ms.warehouse.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.smart.warehouse.model.response.InvoiceComparisonResponse;
import com.smart.warehouse.repository.GoodsReceiptNoteDetailRepository;
import com.smart.warehouse.repository.InvoiceRepository;
import com.smart.warehouse.services.impl.InvoiceComparisonServiceImpl;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceComparisonServiceImplTest {

    @Mock
    private GoodsReceiptNoteDetailRepository goodsReceiptNoteDetailRepository;

    @Mock
    private InvoiceRepository invoiceRepository;

    @InjectMocks
    private InvoiceComparisonServiceImpl invoiceComparisonService;

    @Test
    void testCompareAmounts_BothAmountsPresent() {
        // Given
        Long goodsReceiptNoteId = 1L;
        BigDecimal grnTotal = new BigDecimal("1000000.50");
        BigDecimal invoiceTotal = new BigDecimal("950000.75");
        BigDecimal expectedDifference = new BigDecimal("49999.75");

        when(goodsReceiptNoteDetailRepository.calculateTotalAmountBeforeVat(goodsReceiptNoteId))
                .thenReturn(grnTotal);
        when(invoiceRepository.calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(invoiceTotal);

        // When
        InvoiceComparisonResponse result = invoiceComparisonService.compareAmounts(goodsReceiptNoteId);

        // Then
        assertNotNull(result);
        assertEquals(goodsReceiptNoteId, result.getGoodsReceiptNoteId());
        assertEquals(grnTotal, result.getTotalGRNAmountBeforeVat());
        assertEquals(invoiceTotal, result.getTotalInvoiceAmount());
        assertEquals(expectedDifference, result.getDifference());

        verify(goodsReceiptNoteDetailRepository, times(1)).calculateTotalAmountBeforeVat(goodsReceiptNoteId);
        verify(invoiceRepository, times(1)).calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId);
    }

    @Test
    void testCompareAmounts_GrnTotalNull() {
        // Given
        Long goodsReceiptNoteId = 2L;
        BigDecimal invoiceTotal = new BigDecimal("500000.25");
        BigDecimal expectedGrnTotal = BigDecimal.ZERO;
        BigDecimal expectedDifference = new BigDecimal("500000.25");

        when(goodsReceiptNoteDetailRepository.calculateTotalAmountBeforeVat(goodsReceiptNoteId))
                .thenReturn(null);
        when(invoiceRepository.calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(invoiceTotal);

        // When
        InvoiceComparisonResponse result = invoiceComparisonService.compareAmounts(goodsReceiptNoteId);

        // Then
        assertNotNull(result);
        assertEquals(goodsReceiptNoteId, result.getGoodsReceiptNoteId());
        assertEquals(expectedGrnTotal, result.getTotalGRNAmountBeforeVat());
        assertEquals(invoiceTotal, result.getTotalInvoiceAmount());
        assertEquals(expectedDifference, result.getDifference());

        verify(goodsReceiptNoteDetailRepository, times(1)).calculateTotalAmountBeforeVat(goodsReceiptNoteId);
        verify(invoiceRepository, times(1)).calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId);
    }

    @Test
    void testCompareAmounts_InvoiceTotalNull() {
        // Given
        Long goodsReceiptNoteId = 3L;
        BigDecimal grnTotal = new BigDecimal("750000.80");
        BigDecimal expectedInvoiceTotal = BigDecimal.ZERO;
        BigDecimal expectedDifference = new BigDecimal("750000.80");

        when(goodsReceiptNoteDetailRepository.calculateTotalAmountBeforeVat(goodsReceiptNoteId))
                .thenReturn(grnTotal);
        when(invoiceRepository.calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(null);

        // When
        InvoiceComparisonResponse result = invoiceComparisonService.compareAmounts(goodsReceiptNoteId);

        // Then
        assertNotNull(result);
        assertEquals(goodsReceiptNoteId, result.getGoodsReceiptNoteId());
        assertEquals(grnTotal, result.getTotalGRNAmountBeforeVat());
        assertEquals(expectedInvoiceTotal, result.getTotalInvoiceAmount());
        assertEquals(expectedDifference, result.getDifference());

        verify(goodsReceiptNoteDetailRepository, times(1)).calculateTotalAmountBeforeVat(goodsReceiptNoteId);
        verify(invoiceRepository, times(1)).calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId);
    }

    @Test
    void testCompareAmounts_BothAmountsNull() {
        // Given
        Long goodsReceiptNoteId = 4L;
        BigDecimal expectedGrnTotal = BigDecimal.ZERO;
        BigDecimal expectedInvoiceTotal = BigDecimal.ZERO;
        BigDecimal expectedDifference = BigDecimal.ZERO;

        when(goodsReceiptNoteDetailRepository.calculateTotalAmountBeforeVat(goodsReceiptNoteId))
                .thenReturn(null);
        when(invoiceRepository.calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(null);

        // When
        InvoiceComparisonResponse result = invoiceComparisonService.compareAmounts(goodsReceiptNoteId);

        // Then
        assertNotNull(result);
        assertEquals(goodsReceiptNoteId, result.getGoodsReceiptNoteId());
        assertEquals(expectedGrnTotal, result.getTotalGRNAmountBeforeVat());
        assertEquals(expectedInvoiceTotal, result.getTotalInvoiceAmount());
        assertEquals(expectedDifference, result.getDifference());

        verify(goodsReceiptNoteDetailRepository, times(1)).calculateTotalAmountBeforeVat(goodsReceiptNoteId);
        verify(invoiceRepository, times(1)).calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId);
    }

    @Test
    void testCompareAmounts_EqualAmounts() {
        // Given
        Long goodsReceiptNoteId = 5L;
        BigDecimal grnTotal = new BigDecimal("1000000.00");
        BigDecimal invoiceTotal = new BigDecimal("1000000.00");
        BigDecimal expectedDifference = BigDecimal.ZERO;

        when(goodsReceiptNoteDetailRepository.calculateTotalAmountBeforeVat(goodsReceiptNoteId))
                .thenReturn(grnTotal);
        when(invoiceRepository.calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(invoiceTotal);

        // When
        InvoiceComparisonResponse result = invoiceComparisonService.compareAmounts(goodsReceiptNoteId);

        // Then
        assertNotNull(result);
        assertEquals(goodsReceiptNoteId, result.getGoodsReceiptNoteId());
        assertEquals(grnTotal, result.getTotalGRNAmountBeforeVat());
        assertEquals(invoiceTotal, result.getTotalInvoiceAmount());

        verify(goodsReceiptNoteDetailRepository, times(1)).calculateTotalAmountBeforeVat(goodsReceiptNoteId);
        verify(invoiceRepository, times(1)).calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId);
    }

    @Test
    void testCompareAmounts_GrnTotalGreater() {
        // Given
        Long goodsReceiptNoteId = 6L;
        BigDecimal grnTotal = new BigDecimal("1500000.00");
        BigDecimal invoiceTotal = new BigDecimal("1200000.00");
        BigDecimal expectedDifference = new BigDecimal("300000.00");

        when(goodsReceiptNoteDetailRepository.calculateTotalAmountBeforeVat(goodsReceiptNoteId))
                .thenReturn(grnTotal);
        when(invoiceRepository.calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(invoiceTotal);

        // When
        InvoiceComparisonResponse result = invoiceComparisonService.compareAmounts(goodsReceiptNoteId);

        // Then
        assertNotNull(result);
        assertEquals(goodsReceiptNoteId, result.getGoodsReceiptNoteId());
        assertEquals(grnTotal, result.getTotalGRNAmountBeforeVat());
        assertEquals(invoiceTotal, result.getTotalInvoiceAmount());
        assertEquals(expectedDifference, result.getDifference());

        verify(goodsReceiptNoteDetailRepository, times(1)).calculateTotalAmountBeforeVat(goodsReceiptNoteId);
        verify(invoiceRepository, times(1)).calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId);
    }

    @Test
    void testCompareAmounts_InvoiceTotalGreater() {
        // Given
        Long goodsReceiptNoteId = 7L;
        BigDecimal grnTotal = new BigDecimal("800000.00");
        BigDecimal invoiceTotal = new BigDecimal("950000.00");
        BigDecimal expectedDifference = new BigDecimal("150000.00");

        when(goodsReceiptNoteDetailRepository.calculateTotalAmountBeforeVat(goodsReceiptNoteId))
                .thenReturn(grnTotal);
        when(invoiceRepository.calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(invoiceTotal);

        // When
        InvoiceComparisonResponse result = invoiceComparisonService.compareAmounts(goodsReceiptNoteId);

        // Then
        assertNotNull(result);
        assertEquals(goodsReceiptNoteId, result.getGoodsReceiptNoteId());
        assertEquals(grnTotal, result.getTotalGRNAmountBeforeVat());
        assertEquals(invoiceTotal, result.getTotalInvoiceAmount());
        assertEquals(expectedDifference, result.getDifference());

        verify(goodsReceiptNoteDetailRepository, times(1)).calculateTotalAmountBeforeVat(goodsReceiptNoteId);
        verify(invoiceRepository, times(1)).calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId);
    }

    @Test
    void testCompareAmounts_WithZeroValues() {
        // Given
        Long goodsReceiptNoteId = 8L;
        BigDecimal grnTotal = BigDecimal.ZERO;
        BigDecimal invoiceTotal = BigDecimal.ZERO;
        BigDecimal expectedDifference = BigDecimal.ZERO;

        when(goodsReceiptNoteDetailRepository.calculateTotalAmountBeforeVat(goodsReceiptNoteId))
                .thenReturn(grnTotal);
        when(invoiceRepository.calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(invoiceTotal);

        // When
        InvoiceComparisonResponse result = invoiceComparisonService.compareAmounts(goodsReceiptNoteId);

        // Then
        assertNotNull(result);
        assertEquals(goodsReceiptNoteId, result.getGoodsReceiptNoteId());
        assertEquals(grnTotal, result.getTotalGRNAmountBeforeVat());
        assertEquals(invoiceTotal, result.getTotalInvoiceAmount());
        assertEquals(expectedDifference, result.getDifference());

        verify(goodsReceiptNoteDetailRepository, times(1)).calculateTotalAmountBeforeVat(goodsReceiptNoteId);
        verify(invoiceRepository, times(1)).calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId);
    }

    @Test
    void testCompareAmounts_WithDecimalValues() {
        // Given
        Long goodsReceiptNoteId = 9L;
        BigDecimal grnTotal = new BigDecimal("1234567.89");
        BigDecimal invoiceTotal = new BigDecimal("987654.32");
        BigDecimal expectedDifference = new BigDecimal("246913.57");

        when(goodsReceiptNoteDetailRepository.calculateTotalAmountBeforeVat(goodsReceiptNoteId))
                .thenReturn(grnTotal);
        when(invoiceRepository.calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId))
                .thenReturn(invoiceTotal);

        // When
        InvoiceComparisonResponse result = invoiceComparisonService.compareAmounts(goodsReceiptNoteId);

        // Then
        assertNotNull(result);
        assertEquals(goodsReceiptNoteId, result.getGoodsReceiptNoteId());
        assertEquals(grnTotal, result.getTotalGRNAmountBeforeVat());
        assertEquals(invoiceTotal, result.getTotalInvoiceAmount());
        assertEquals(expectedDifference, result.getDifference());

        verify(goodsReceiptNoteDetailRepository, times(1)).calculateTotalAmountBeforeVat(goodsReceiptNoteId);
        verify(invoiceRepository, times(1)).calculateTotalAmountByGoodsReceiptNoteId(goodsReceiptNoteId);
    }
}