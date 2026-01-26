package vn.com.mbbank.template.ms.manage_warehouse.service;

import com.smart.client.exceptions.ApplicationException;
import com.smart.common.enums.ApprovalStatus;
import com.smart.common.enums.Status;
import com.smart.common.rest_client.MsPamsAdminClient;
import com.smart.common.rest_client.model.response.OrganizationAdminResponse;
import com.smart.constants.Constant;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.manage_warehouse.entity.CatWarehouse;
import com.smart.manage_warehouse.model.dto.CatWarehouseDTO;
import com.smart.manage_warehouse.model.request.WarehouseSearchRequest;
import com.smart.manage_warehouse.repository.CatWarehouseRepository;
import com.smart.manage_warehouse.service.impl.CatWarehouseServiceImpl;
import com.smart.receipt.data.model.response.inv.PageResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CatWarehouseServiceImplTest {

    @Mock
    private CatWarehouseRepository repository;

    @Mock
    private MsPamsAdminClient msPamsAdminClient;

    @InjectMocks
    private CatWarehouseServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ==================== SEARCH ====================
    @Test
    void testSearch_withPageAdjust() {
        WarehouseSearchRequest req = new WarehouseSearchRequest();
        Pageable pageable = PageRequest.of(2, 10);
        Page<CatWarehouseDTO> page = new PageImpl<>(List.of(new CatWarehouseDTO()));
        when(repository.search(any(), any())).thenReturn(page);

        Page<CatWarehouseDTO> result = service.search(req, pageable);

        assertEquals(1, result.getContent().size());
        verify(repository).search(eq(req), any());
    }

    // ==================== FIND GENERAL INFO ====================
    @Test
    void testFindGeneralInfo_success() {
        CatWarehouse entity = new CatWarehouse();
        entity.setWarehouseId(1);
        entity.setWarehouseCode("W1");
        entity.setWarehouseName("Kho A");
        entity.setWarehouseType("Type1");
        entity.setCreatedBy("user");
        when(repository.findAllByDeleted(GlobalConstant.FALSE)).thenReturn(List.of(entity));

        List<CatWarehouseDTO> result = service.findGeneralInfo();

        assertEquals(1, result.size());
        assertEquals("W1", result.get(0).getWarehouseCode());
    }

    // ==================== EXPORT EXCEL ====================
    @Test
    void testExportExcel_success() throws IOException {
        WarehouseSearchRequest req = new WarehouseSearchRequest();
        req.setTextSearch("abc");

        CatWarehouseDTO dto = new CatWarehouseDTO();
        dto.setWarehouseCode("W01");
        dto.setWarehouseName("Kho 01");
        dto.setLocation("HN");
        dto.setCreatedDTG(LocalDateTime.now());
        dto.setApprovalStatus(ApprovalStatus.APPROVED);
        dto.setCreatedBy("Admin");

        Page<CatWarehouseDTO> page = new PageImpl<>(List.of(dto));
        when(repository.search(any(), any())).thenReturn(page);

        byte[] result = service.exportExcel(req);

        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    void testExportExcel_throwException() {
        WarehouseSearchRequest req = new WarehouseSearchRequest();
        when(repository.search(any(), any())).thenThrow(new RuntimeException("DB error"));

        assertThrows(ApplicationException.class, () -> service.exportExcel(req));
    }

    // ==================== FIND BY ID ====================
    @Test
    void testFindById_withOrganization() {
        CatWarehouse warehouse = new CatWarehouse();
        warehouse.setWarehouseId(1);
        warehouse.setOrganizationId(100);

        OrganizationAdminResponse org = new OrganizationAdminResponse();
        org.setOrganizationId(100);
        org.setName("MB");

        // PageResponse giả lập dữ liệu trả về từ client - SỬA Ở ĐÂY
        PageResponse<OrganizationAdminResponse> pageResponse = new PageResponse<>();
        pageResponse.setContent(List.of(org)); // Thay setData bằng setContent

//        when(msPamsAdminClient.getOrganization()).thenReturn(pageResponse);
        when(repository.findById(1)).thenReturn(Optional.of(warehouse));

        CatWarehouse result = service.findById(1);

        assertEquals("MB", result.getOrganizationName());
    }


    @Test
    void testFindById_noOrganization() {
        CatWarehouse warehouse = new CatWarehouse();
        when(repository.findById(1)).thenReturn(Optional.of(warehouse));
        when(msPamsAdminClient.getOrganization()).thenThrow(new RuntimeException("error"));

        CatWarehouse result = service.findById(1);

        assertNotNull(result);
    }


    @Test
    void testFindById_notFound() {
        when(repository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ApplicationException.class, () -> service.findById(1));
    }

    // ==================== DELETE ====================
    @Test
    void testDelete_success() {
        CatWarehouse wh = new CatWarehouse();
        wh.setWarehouseId(1);
        wh.setDeleted(Constant.NO_DELETE);
        wh.setApprovalStatus(ApprovalStatus.PENDING);
        wh.setStatus(Status.WAITING_APPROVAL);
        when(repository.findById(1)).thenReturn(Optional.of(wh));
        when(repository.save(any())).thenReturn(wh);

        CatWarehouse result = service.delete(1);

        assertEquals(1, result.getDeleted());
        verify(repository).save(any());
    }

    @Test
    void testDelete_alreadyDeleted() {
        CatWarehouse wh = new CatWarehouse();
        wh.setDeleted(1);
        when(repository.findById(any())).thenReturn(Optional.of(wh));
        assertThrows(ApplicationException.class, () -> service.delete(1));
    }

    @Test
    void testDelete_invalidStatus() {
        CatWarehouse wh = new CatWarehouse();
        wh.setDeleted(0);
        wh.setApprovalStatus(ApprovalStatus.APPROVED);
        wh.setStatus(Status.IS_ACTIVE);
        when(repository.findById(any())).thenReturn(Optional.of(wh));

        assertThrows(ApplicationException.class, () -> service.delete(1));
    }

    // ==================== CREATE ====================
    @Test
    void testCreate_newWarehouse_success() {
        CatWarehouseDTO dto = new CatWarehouseDTO();
        dto.setWarehouseCode("C1");
        dto.setGlCode("ABC123");
        dto.setApprovalStatus(null);
        CatWarehouse entity = new CatWarehouse();
        entity.setGlCode("ABC123");

        when(repository.existsByWarehouseCode("C1")).thenReturn(false);
        when(repository.findByInputCodeAndDeleted(anyString(), anyInt())).thenReturn(null);
        when(repository.save(any())).thenReturn(entity);

        CatWarehouse result = service.create(dto);

        assertNotNull(result);
        verify(repository).save(any());
    }

    @Test
    void testCreate_updateExisting_approvedThrows() {
        CatWarehouseDTO dto = new CatWarehouseDTO();
        dto.setWarehouseId(1);
        dto.setWarehouseCode("W1");
        dto.setInputCode("A1");
        CatWarehouse entity = new CatWarehouse();
        entity.setApprovalStatus(ApprovalStatus.APPROVED);

        when(repository.findById(1)).thenReturn(Optional.of(entity));

        assertThrows(ApplicationException.class, () -> service.create(dto));
    }

    @Test
    void testCreate_updateExisting_inputCodeTooLong() {
        CatWarehouseDTO dto = new CatWarehouseDTO();
        dto.setWarehouseId(1);
        dto.setWarehouseCode("W1");
        dto.setInputCode("LONGCODE");
        CatWarehouse entity = new CatWarehouse();
        when(repository.findById(1)).thenReturn(Optional.of(entity));
        when(repository.existsByWarehouseCode("W1", 1)).thenReturn(false);
        when(repository.findByInputCodeAndDeleted(any(), anyInt())).thenReturn(null);

        assertThrows(ApplicationException.class, () -> service.create(dto));
    }

    @Test
    void testCreate_saveThrowsException() {
        CatWarehouseDTO dto = new CatWarehouseDTO();
        dto.setWarehouseCode("W1");
        dto.setGlCode("G01");

        when(repository.existsByWarehouseCode("W1")).thenReturn(false);
        when(repository.findByInputCodeAndDeleted(anyString(), anyInt())).thenReturn(null);
        when(repository.save(any())).thenThrow(new RuntimeException("db error"));

        assertThrows(ApplicationException.class, () -> service.create(dto));
    }

    // ==================== UPDATE STATUS ====================
    @Test
    void testUpdateStatus_activeAndInactive() {
        CatWarehouseDTO dto = new CatWarehouseDTO();
        dto.setWarehouseId(1);
        dto.setIsSuspend(true);

        CatWarehouse entity = new CatWarehouse();
        when(repository.findById(1)).thenReturn(Optional.of(entity));
        when(repository.save(any())).thenReturn(entity);

        CatWarehouse result = service.updateStatus(dto);
        assertEquals(Status.IN_ACTIVE, result.getStatus());

        dto.setIsSuspend(false);
        service.updateStatus(dto);
        verify(repository, times(2)).save(any());
    }

    // ==================== VALIDATE MAX LENGTH ====================
    @Test
    void testValidateMaxLength_allViolations() throws Exception {
        CatWarehouseDTO dto = new CatWarehouseDTO();
        dto.setWarehouseCode("x".repeat(46));
        assertThrows(ApplicationException.class, () -> invokeValidate(dto));

        dto.setWarehouseCode("ok");
        dto.setWarehouseName("x".repeat(196));
        assertThrows(ApplicationException.class, () -> invokeValidate(dto));

        dto.setWarehouseName("ok");
        dto.setGlCode("x".repeat(46));
        assertThrows(ApplicationException.class, () -> invokeValidate(dto));

        dto.setGlCode("ok");
        dto.setLocation("x".repeat(496));
        assertThrows(ApplicationException.class, () -> invokeValidate(dto));
    }

    // ==== private helper to access private validateMaxLength ====
    private void invokeValidate(CatWarehouseDTO dto) throws Exception {
        var method = CatWarehouseServiceImpl.class.getDeclaredMethod("validateMaxLength", CatWarehouseDTO.class);
        method.setAccessible(true);
        method.invoke(service, dto);
    }
}