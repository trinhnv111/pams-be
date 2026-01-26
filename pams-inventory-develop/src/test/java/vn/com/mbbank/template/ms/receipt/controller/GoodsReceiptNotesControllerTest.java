package vn.com.mbbank.template.ms.receipt.controller;

import com.smart.receipt.controller.GoodsReceiptNotesController;
import com.smart.receipt.data.entity.inv.InvAssignmentProduct;
import com.smart.receipt.data.entity.inv.InvGoodsReceiptNote;
import com.smart.receipt.data.repository.inv.InvAssignmentProductRepository;
import com.smart.receipt.data.repository.inv.InvAssignmentRepository;
import com.smart.receipt.data.repository.inv.InvGoodsReceiptNoteRepository;
import com.smart.receipt.service.inv.GoodsReceiptNoteFilterService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;


import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GoodsReceiptNotesControllerTest {

    @InjectMocks
    private GoodsReceiptNotesController goodsReceiptNotesController;

    @Mock
    private GoodsReceiptNoteFilterService goodsReceiptNoteFilterService;

    @Mock
    private InvGoodsReceiptNoteRepository goodsReceiptNoteRepository;

    @Mock
    private InvAssignmentRepository assignmentRepository;

    @Mock
    private InvAssignmentProductRepository assignmentProductRepository;

    @Test
    public void testFindAll_Success() {
        // Given
        Pageable pageable = Pageable.unpaged();
        InvGoodsReceiptNote note = new InvGoodsReceiptNote();
        note.setId(1L);
        Page<InvGoodsReceiptNote> expectedPage = new PageImpl<>(List.of(note));

        when(goodsReceiptNoteRepository.findAll(pageable)).thenReturn(expectedPage);

        // When
        Page<InvGoodsReceiptNote> result = goodsReceiptNotesController.findAll(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getContent().get(0).getId());
        verify(goodsReceiptNoteRepository).findAll(pageable);
    }

    @Test
    public void testFindAll_EmptyResult() {
        // Given
        Pageable pageable = Pageable.unpaged();
        Page<InvGoodsReceiptNote> expectedPage = new PageImpl<>(List.of());

        when(goodsReceiptNoteRepository.findAll(pageable)).thenReturn(expectedPage);

        // When
        Page<InvGoodsReceiptNote> result = goodsReceiptNotesController.findAll(pageable);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());
        verify(goodsReceiptNoteRepository).findAll(pageable);
    }

    @Test
    public void testFindAllAssignmentProduct_Success() {
        // Given
        Long[] inputIds = {1L, 2L};
        Integer contractId = 1;

        InvAssignmentProduct product1 = new InvAssignmentProduct();
        product1.setId(1L);
        product1.setCommodityCodeL2("A");
        product1.setTotalQuantity(BigDecimal.valueOf(10));
        product1.setUnitPrice(BigDecimal.valueOf(100));

        InvAssignmentProduct product2 = new InvAssignmentProduct();
        product2.setId(2L);
        product2.setCommodityCodeL2("B");
        product2.setTotalQuantity(BigDecimal.valueOf(20));
        product2.setUnitPrice(BigDecimal.valueOf(150));

        List<InvAssignmentProduct> expectedProducts = Arrays.asList(product1, product2);

        when(goodsReceiptNoteFilterService.getInvAssignmentProduct(inputIds, contractId))
                .thenReturn(expectedProducts);

        // When
        List<InvAssignmentProduct> result = goodsReceiptNotesController
                .findAllAssignmentProduct(inputIds, contractId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals(2L, result.get(1).getId());
        verify(goodsReceiptNoteFilterService).getInvAssignmentProduct(inputIds, contractId);
    }

    @Test
    public void testFindAllAssignmentProduct_EmptyIds() {
        // Given
        Long[] inputIds = {};
        Integer contractId = 1;

        when(goodsReceiptNoteFilterService.getInvAssignmentProduct(inputIds, contractId))
                .thenReturn(List.of());

        // When
        List<InvAssignmentProduct> result = goodsReceiptNotesController
                .findAllAssignmentProduct(inputIds, contractId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(goodsReceiptNoteFilterService).getInvAssignmentProduct(inputIds, contractId);
    }

    @Test
    public void testFindAllAssignmentProduct_NullIds() {
        // Given
        Integer contractId = 1;

        when(goodsReceiptNoteFilterService.getInvAssignmentProduct(null, contractId))
                .thenReturn(List.of());

        // When
        List<InvAssignmentProduct> result = goodsReceiptNotesController
                .findAllAssignmentProduct(null, contractId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(goodsReceiptNoteFilterService).getInvAssignmentProduct(null, contractId);
    }

    @Test
    public void testFindAllAssignmentProduct_ServiceReturnsEmpty() {
        // Given
        Long[] inputIds = {1L, 2L};
        Integer contractId = 1;

        when(goodsReceiptNoteFilterService.getInvAssignmentProduct(inputIds, contractId))
                .thenReturn(List.of());

        // When
        List<InvAssignmentProduct> result = goodsReceiptNotesController
                .findAllAssignmentProduct(inputIds, contractId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(goodsReceiptNoteFilterService).getInvAssignmentProduct(inputIds, contractId);
    }
}