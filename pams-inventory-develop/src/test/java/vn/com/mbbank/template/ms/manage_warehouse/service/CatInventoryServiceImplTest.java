package vn.com.mbbank.template.ms.manage_warehouse.service;

import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.manage_warehouse.entity.CatWarehouse;
import com.smart.manage_warehouse.model.dto.CatInventoryDTO;
import com.smart.manage_warehouse.repository.CatInventoryRepository;
import com.smart.manage_warehouse.repository.CatWarehouseRepository;
import com.smart.manage_warehouse.service.impl.CatInventoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CatInventoryServiceImplTest {

    @Mock
    private CatWarehouseRepository catWarehouseRepository;

    @Mock
    private CatInventoryRepository catInventoryRepository;

    @InjectMocks
    private CatInventoryServiceImpl catInventoryService;

    private Pageable pageable;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        pageable = PageRequest.of(0, 10);
    }

    // ------------------------------------------------------------
    // getInventoriesByWarehouseName
    // ------------------------------------------------------------
    @Test
    void testGetInventoriesByWarehouseName_Success() {
        String warehouseName = "Kho A";
        CatWarehouse warehouse = new CatWarehouse();
        warehouse.setWarehouseId(1);

        Page<CatInventoryDTO> expectedPage = new PageImpl<>(Collections.singletonList(new CatInventoryDTO()));

        when(catWarehouseRepository.findByWarehouseName(warehouseName.trim())).thenReturn(warehouse);
        when(catInventoryRepository.findByWarehouseId(1, pageable)).thenReturn(expectedPage);

        Page<CatInventoryDTO> result = catInventoryService.getInventoriesByWarehouseName(warehouseName, pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(catWarehouseRepository, times(1)).findByWarehouseName(warehouseName.trim());
        verify(catInventoryRepository, times(1)).findByWarehouseId(1, pageable);
    }

    @Test
    void testGetInventoriesByWarehouseName_NotFound() {
        when(catWarehouseRepository.findByWarehouseName("Kho X")).thenReturn(null);
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> catInventoryService.getInventoriesByWarehouseName("Kho X", pageable));
        assertTrue(ex.getMessage().contains("Không tìm thấy kho"));
        verify(catWarehouseRepository, times(1)).findByWarehouseName("Kho X");
    }

    // ------------------------------------------------------------
    // getInventoriesByWarehouseID
    // ------------------------------------------------------------
    @Test
    void testGetInventoriesByWarehouseID_Success() {
        Integer warehouseId = 2;
        CatWarehouse warehouse = new CatWarehouse();
        warehouse.setWarehouseId(2);

        Page<CatInventoryDTO> expectedPage = new PageImpl<>(Collections.singletonList(new CatInventoryDTO()));

        when(catWarehouseRepository.findByWarehouseId(warehouseId)).thenReturn(warehouse);
        when(catInventoryRepository.findByWarehouseId(2, pageable)).thenReturn(expectedPage);

        Page<CatInventoryDTO> result = catInventoryService.getInventoriesByWarehouseID(warehouseId, pageable);

        assertNotNull(result);
        verify(catWarehouseRepository).findByWarehouseId(warehouseId);
        verify(catInventoryRepository).findByWarehouseId(2, pageable);
    }

    @Test
    void testGetInventoriesByWarehouseID_NotFound() {
        when(catWarehouseRepository.findByWarehouseId(99)).thenReturn(null);
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> catInventoryService.getInventoriesByWarehouseID(99, pageable));
        assertTrue(ex.getMessage().contains("Không tìm thấy kho"));
        verify(catWarehouseRepository, times(1)).findByWarehouseId(99);
    }

    // ------------------------------------------------------------
    // searchInventory
    // ------------------------------------------------------------
    @Test
    void testSearchInventory_Success() {
        Integer warehouseId = 5;
        String keyword = "abc";
        Page<CatInventoryDTO> expectedPage = new PageImpl<>(Collections.singletonList(new CatInventoryDTO()));

        when(catInventoryRepository.searchByWarehouseNameAndKeyword(warehouseId, keyword, pageable))
                .thenReturn(expectedPage);

        Page<CatInventoryDTO> result = catInventoryService.searchInventory(warehouseId, keyword, pageable);

        assertNotNull(result);
        verify(catInventoryRepository, times(1))
                .searchByWarehouseNameAndKeyword(warehouseId, keyword, pageable);
    }

    @Test
    void testSearchInventory_NullKeyword() {
        Integer warehouseId = 10;
        Page<CatInventoryDTO> expectedPage = new PageImpl<>(Collections.emptyList());

        when(catInventoryRepository.searchByWarehouseNameAndKeyword(warehouseId, "", pageable))
                .thenReturn(expectedPage);

        Page<CatInventoryDTO> result = catInventoryService.searchInventory(warehouseId, null, pageable);

        assertTrue(result.getContent().isEmpty());
        verify(catInventoryRepository).searchByWarehouseNameAndKeyword(warehouseId, "", pageable);
    }

    @Test
    void testSearchInventory_WarehouseIdNull_ThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> catInventoryService.searchInventory(null, "abc", pageable));
        assertEquals("Warehouse ID cannot be null", ex.getMessage());
    }

    // ------------------------------------------------------------
    // searchInventoryDetailImport
    // ------------------------------------------------------------
    @Test
    void testSearchInventoryDetailImport_ValidDateKeyword() {
        Integer warehouseId = 1;
        String keyword = "21/10/2025";
        String commodityCodeL2 = "CMD01";

        Page<CatInventoryDTO> expectedPage = new PageImpl<>(Collections.singletonList(new CatInventoryDTO()));

        when(catInventoryRepository.searchByDate(eq(warehouseId), eq(commodityCodeL2), any(LocalDateTime.class),
                any(LocalDateTime.class), eq(GlobalConstant.NHAP_KHO_PREFIX), eq(pageable)))
                .thenReturn(expectedPage);

        Page<CatInventoryDTO> result = catInventoryService.searchInventoryDetailImport(
                warehouseId, commodityCodeL2, keyword, pageable);

        assertNotNull(result);
        verify(catInventoryRepository).searchByDate(eq(warehouseId), eq(commodityCodeL2),
                any(LocalDateTime.class), any(LocalDateTime.class),
                eq(GlobalConstant.NHAP_KHO_PREFIX), eq(pageable));
    }

    @Test
    void testSearchInventoryDetailImport_InvalidDateKeyword() {
        Integer warehouseId = 1;
        String keyword = "NotADate";
        String commodityCodeL2 = "CMD02";

        Page<CatInventoryDTO> expectedPage = new PageImpl<>(Collections.singletonList(new CatInventoryDTO()));

        when(catInventoryRepository.searchByWarehouseNameAndCommodityCodeL2(
                warehouseId, commodityCodeL2, keyword, GlobalConstant.NHAP_KHO_PREFIX, pageable))
                .thenReturn(expectedPage);

        Page<CatInventoryDTO> result = catInventoryService.searchInventoryDetailImport(
                warehouseId, commodityCodeL2, keyword, pageable);

        assertNotNull(result);
        verify(catInventoryRepository).searchByWarehouseNameAndCommodityCodeL2(
                warehouseId, commodityCodeL2, keyword, GlobalConstant.NHAP_KHO_PREFIX, pageable);
    }

    @Test
    void testSearchInventoryDetailImport_EmptyKeyword() {
        Integer warehouseId = 1;
        String keyword = " ";
        String commodityCodeL2 = "CMD03";

        Page<CatInventoryDTO> expectedPage = new PageImpl<>(Collections.emptyList());

        when(catInventoryRepository.searchByWarehouseNameAndCommodityCodeL2(
                warehouseId, commodityCodeL2, "", GlobalConstant.NHAP_KHO_PREFIX, pageable))
                .thenReturn(expectedPage);

        Page<CatInventoryDTO> result = catInventoryService.searchInventoryDetailImport(
                warehouseId, commodityCodeL2, keyword, pageable);

        assertTrue(result.isEmpty());
        verify(catInventoryRepository).searchByWarehouseNameAndCommodityCodeL2(
                warehouseId, commodityCodeL2, "", GlobalConstant.NHAP_KHO_PREFIX, pageable);
    }

    @Test
    void testSearchInventoryDetailImport_NullWarehouseId() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> catInventoryService.searchInventoryDetailImport(null, "CMD01", "abc", pageable));
        assertEquals("Warehouse ID cannot be null", ex.getMessage());
    }
}