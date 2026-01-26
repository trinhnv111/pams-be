package vn.com.mbbank.template.ms.warehouse.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.warehouse.model.dto.InvoiceDTO;
import com.smart.warehouse.repository.custom.InvoiceRepositoryCustom;
import com.smart.warehouse.services.impl.InvoiceServiceImpl;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceImplTest {

    @Mock
    private InvoiceRepositoryCustom invoiceRepositoryCustom;

    @InjectMocks
    private InvoiceServiceImpl invoiceService;

    @Test
    void searchInvoices_Success() {
        // Given
        Long goodsReceiptNoteId = 1L;
        Integer page = 0;
        Integer size = 10;

        InvoiceDTO invoiceDTO = new InvoiceDTO();
        invoiceDTO.setInvoiceId(1);
        invoiceDTO.setInvoiceNo("INV001");

        Page<InvoiceDTO> mockPage = new PageImpl<>(Collections.singletonList(invoiceDTO));

        when(invoiceRepositoryCustom.searchInvoices(eq(goodsReceiptNoteId), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        Page<InvoiceDTO> result = invoiceService.searchInvoices(goodsReceiptNoteId, page, size);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("INV001", result.getContent().get(0).getInvoiceNo());

        verify(invoiceRepositoryCustom).searchInvoices(eq(goodsReceiptNoteId), any(PageRequest.class));
    }

    @Test
    void searchInvoices_Success_WithDifferentPagination() {
        // Given
        Long goodsReceiptNoteId = 1L;
        Integer page = 2;
        Integer size = 50;

        Page<InvoiceDTO> mockPage = new PageImpl<>(Collections.emptyList());

        when(invoiceRepositoryCustom.searchInvoices(eq(goodsReceiptNoteId), eq(PageRequest.of(page, size))))
                .thenReturn(mockPage);

        // When
        Page<InvoiceDTO> result = invoiceService.searchInvoices(goodsReceiptNoteId, page, size);

        // Then
        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());

        verify(invoiceRepositoryCustom).searchInvoices(eq(goodsReceiptNoteId), eq(PageRequest.of(page, size)));
    }

    @Test
    void searchInvoices_Success_EmptyResult() {
        // Given
        Long goodsReceiptNoteId = 999L;
        Integer page = 0;
        Integer size = 10;

        Page<InvoiceDTO> mockPage = new PageImpl<>(Collections.emptyList());

        when(invoiceRepositoryCustom.searchInvoices(eq(goodsReceiptNoteId), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        Page<InvoiceDTO> result = invoiceService.searchInvoices(goodsReceiptNoteId, page, size);

        // Then
        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());

        verify(invoiceRepositoryCustom).searchInvoices(eq(goodsReceiptNoteId), any(PageRequest.class));
    }

    @Test
    void searchInvoices_Exception_ShouldThrowApplicationException() {
        // Given
        Long goodsReceiptNoteId = 1L;
        Integer page = 0;
        Integer size = 10;

        when(invoiceRepositoryCustom.searchInvoices(eq(goodsReceiptNoteId), any(PageRequest.class)))
                .thenThrow(new RuntimeException("Database connection failed"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> invoiceService.searchInvoices(goodsReceiptNoteId, page, size));

        assertEquals(I18n.COMMON_ERROR_SERVER_ERROR, exception.getMessage());

        verify(invoiceRepositoryCustom).searchInvoices(eq(goodsReceiptNoteId), any(PageRequest.class));
    }

    @Test
    void searchInvoices_Exception_WithDifferentErrorMessage() {
        // Given
        Long goodsReceiptNoteId = 1L;
        Integer page = 0;
        Integer size = 10;

        when(invoiceRepositoryCustom.searchInvoices(eq(goodsReceiptNoteId), any(PageRequest.class)))
                .thenThrow(new IllegalArgumentException("Invalid parameter"));

        // When & Then
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> invoiceService.searchInvoices(goodsReceiptNoteId, page, size));

        assertEquals(I18n.COMMON_ERROR_SERVER_ERROR, exception.getMessage());

        verify(invoiceRepositoryCustom).searchInvoices(eq(goodsReceiptNoteId), any(PageRequest.class));
    }

    @Test
    void searchInvoices_WithZeroGoodsReceiptNoteId() {
        // Given
        Long goodsReceiptNoteId = 0L;
        Integer page = 0;
        Integer size = 10;

        Page<InvoiceDTO> mockPage = new PageImpl<>(Collections.emptyList());

        when(invoiceRepositoryCustom.searchInvoices(eq(goodsReceiptNoteId), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        Page<InvoiceDTO> result = invoiceService.searchInvoices(goodsReceiptNoteId, page, size);

        // Then
        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());

        verify(invoiceRepositoryCustom).searchInvoices(eq(goodsReceiptNoteId), any(PageRequest.class));
    }

    @Test
    void searchInvoices_WithNegativeGoodsReceiptNoteId() {
        // Given
        Long goodsReceiptNoteId = -1L;
        Integer page = 0;
        Integer size = 10;

        Page<InvoiceDTO> mockPage = new PageImpl<>(Collections.emptyList());

        when(invoiceRepositoryCustom.searchInvoices(eq(goodsReceiptNoteId), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        Page<InvoiceDTO> result = invoiceService.searchInvoices(goodsReceiptNoteId, page, size);

        // Then
        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());

        verify(invoiceRepositoryCustom).searchInvoices(eq(goodsReceiptNoteId), any(PageRequest.class));
    }

    @Test
    void searchInvoices_WithNullGoodsReceiptNoteId() {
        // Given
        Long goodsReceiptNoteId = null;
        Integer page = 0;
        Integer size = 10;

        Page<InvoiceDTO> mockPage = new PageImpl<>(Collections.emptyList());

        when(invoiceRepositoryCustom.searchInvoices(isNull(), any(PageRequest.class)))
                .thenReturn(mockPage);

        // When
        Page<InvoiceDTO> result = invoiceService.searchInvoices(goodsReceiptNoteId, page, size);

        // Then
        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());

        verify(invoiceRepositoryCustom).searchInvoices(isNull(), any(PageRequest.class));
    }

    @Test
    void searchInvoices_WithLargePagination() {
        // Given
        Long goodsReceiptNoteId = 1L;
        Integer page = 100;
        Integer size = 1000;

        InvoiceDTO invoiceDTO = new InvoiceDTO();
        invoiceDTO.setInvoiceId(1);

        Page<InvoiceDTO> mockPage = new PageImpl<>(Collections.singletonList(invoiceDTO));

        when(invoiceRepositoryCustom.searchInvoices(eq(goodsReceiptNoteId), eq(PageRequest.of(page, size))))
                .thenReturn(mockPage);

        // When
        Page<InvoiceDTO> result = invoiceService.searchInvoices(goodsReceiptNoteId, page, size);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());

        verify(invoiceRepositoryCustom).searchInvoices(eq(goodsReceiptNoteId), eq(PageRequest.of(page, size)));
    }
}