package vn.com.mbbank.template.ms.manage_warehouse.controller;

import com.smart.manage_warehouse.controller.CatWarehouseController;
import com.smart.manage_warehouse.entity.CatWarehouse;
import com.smart.manage_warehouse.model.dto.CatInventoryDTO;
import com.smart.manage_warehouse.model.dto.CatWarehouseDTO;
import com.smart.manage_warehouse.model.request.WarehouseSearchRequest;
import com.smart.manage_warehouse.service.CatInventoryService;
import com.smart.manage_warehouse.service.CatWarehouseService;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatWarehouseControllerTest {

    @InjectMocks
    CatWarehouseController catWarehouseController;

    @Mock
    CatWarehouseService catWarehouseService;

    @Mock
    CatInventoryService catInventoryService;

    @Test
    void search_Success() {
        catWarehouseController.search(new WarehouseSearchRequest(), PageRequest.of(0, 10));
    }

    @Test
    void findCommonInfo_Success() {
        catWarehouseController.findCommonInfo();
    }

    @Test
    void exportExcel_Success() {
        catWarehouseController.exportExcel(new WarehouseSearchRequest());
    }

    @Test
    void findById_Success() {
        catWarehouseController.findById(1);
    }

    @Test
    void delete_Success() {
        catWarehouseController.delete(1);
    }

    @Test
    void create_Success() {
        catWarehouseController.create(new CatWarehouseDTO());
    }

    @Test
    void getInventoriesByWarehouseName_Success() {
        catWarehouseController.getInventoriesByWarehouseName("warehouseName", 0, 10);
    }

    @Test
    void getInventoriesByWarehouseID_Success() {
        catWarehouseController.getInventoriesByWarehouseID(1, 0, 10);
    }

    @Test
    void testSearchInventory_Success_NotEmpty() {
        Integer warehouseId = 1;
        String keyword = "keyword";
        int page = 0;
        int size = 10;
        Pageable pageable = PageRequest.of(page, size);
        Page<CatInventoryDTO> mockPage = new PageImpl<>(List.of(new CatInventoryDTO()));
        when(catInventoryService.searchInventory(warehouseId, keyword, pageable)).thenReturn(mockPage);
        ResponseEntity<Page<CatInventoryDTO>> response = catWarehouseController.searchInventory(warehouseId, keyword, page, size);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockPage, response.getBody());
        verify(catInventoryService).searchInventory(warehouseId, keyword, pageable);
    }

    @Test
    void testSearchInventory_Success_Empty() {
        Integer warehouseId = 1;
        String keyword = "keyword";
        int page = 0;
        int size = 10;
        Pageable pageable = PageRequest.of(page, size);
        Page<CatInventoryDTO> mockPage = Page.empty(pageable);
        when(catInventoryService.searchInventory(warehouseId, keyword, pageable)).thenReturn(mockPage);
        ResponseEntity<Page<CatInventoryDTO>> response = catWarehouseController.searchInventory(warehouseId, keyword, page, size);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(catInventoryService).searchInventory(warehouseId, keyword, pageable);
    }

    @Test
    void updateStatus_Success() {
        CatWarehouseDTO dto = new CatWarehouseDTO();
        CatWarehouse expectedWarehouse = new CatWarehouse();
        when(catWarehouseService.updateStatus(dto)).thenReturn(expectedWarehouse);

        ResponseEntity<?> response = catWarehouseController.updateStatus(dto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(catWarehouseService).updateStatus(dto);
    }

    @Test
    void searchInventoryDetailImport_Success_WithData() {
        Integer warehouseId = 1;
        String commodityCodeL2 = "CODE123";
        String keyword = "test";
        int page = 0;
        int size = 10;
        Pageable pageable = PageRequest.of(page, size);
        Page<CatInventoryDTO> mockPage = new PageImpl<>(List.of(new CatInventoryDTO()));

        when(catInventoryService.searchInventoryDetailImport(warehouseId, commodityCodeL2, keyword, pageable))
                .thenReturn(mockPage);

        ResponseEntity<Page<CatInventoryDTO>> response = catWarehouseController
                .searchInventoryDetailImport(warehouseId, commodityCodeL2, keyword, page, size);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockPage, response.getBody());
        verify(catInventoryService).searchInventoryDetailImport(warehouseId, commodityCodeL2, keyword, pageable);
    }

    @Test
    void getInventoriesByWarehouseName_Success_WithData() {
        String warehouseName = "TestWarehouse";
        int page = 0;
        int size = 10;
        Pageable pageable = PageRequest.of(page, size);
        Page<CatInventoryDTO> mockPage = new PageImpl<>(List.of(new CatInventoryDTO()));

        when(catInventoryService.getInventoriesByWarehouseName(warehouseName, pageable)).thenReturn(mockPage);

        ResponseEntity<Page<CatInventoryDTO>> response = catWarehouseController
                .getInventoriesByWarehouseName(warehouseName, page, size);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockPage, response.getBody());
        verify(catInventoryService).getInventoriesByWarehouseName(warehouseName, pageable);
    }

    @Test
    void getInventoriesByWarehouseID_Success_WithData() {
        Integer warehouseId = 1;
        int page = 0;
        int size = 10;
        Pageable pageable = PageRequest.of(page, size);
        Page<CatInventoryDTO> mockPage = new PageImpl<>(List.of(new CatInventoryDTO()));

        when(catInventoryService.getInventoriesByWarehouseID(warehouseId, pageable)).thenReturn(mockPage);

        ResponseEntity<Page<CatInventoryDTO>> response = catWarehouseController
                .getInventoriesByWarehouseID(warehouseId, page, size);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockPage, response.getBody());
        verify(catInventoryService).getInventoriesByWarehouseID(warehouseId, pageable);
    }
}