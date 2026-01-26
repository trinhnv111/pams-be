package vn.com.mbbank.template.ms.receipt.services;

import com.smart.client.exceptions.ApplicationException;
import com.smart.client.security.KeycloakSecurity;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.Utils;
import com.smart.common.enums.StatusInvGoodsReceiptNoteEnum;
import com.smart.common.rest_client.PamsContractClient;
import com.smart.common.rest_client.PamsInventoryCommonClient;
import com.smart.receipt.data.entity.inv.*;
import com.smart.receipt.data.model.request.inv.GoodsReceiptNoteCreateRequest;
import com.smart.receipt.data.model.request.inv.GoodsReceiptNoteRequest;
import com.smart.receipt.data.repository.inv.*;
import com.smart.receipt.service.inv.GoodsReceiptNoteService;
import com.smart.warehouse.model.dto.ContractProductDTO;
import com.smart.warehouse.model.dto.ListContractProductsDTO;
import com.smart.warehouse_return.repository.RrHistoryRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.util.Streamable;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.mockito.ArgumentMatchers;

@ExtendWith(MockitoExtension.class)
public class GoodsReceiptNoteServiceTest {

    @InjectMocks
    private GoodsReceiptNoteService goodsReceiptNoteService;

    @Mock
    private InvGoodsReceiptNoteRepository invGoodsReceiptNoteRepository;

    @Mock
    private InvAssignmentRepository invAssignmentRepository;

    @Mock
    private InvInvoiceRepository invInvoiceRepository;

    @Mock
    private RrHistoryRepository rrHistoryRepository;

    @Mock
    private InvGoodsReceiptNoteDetailRepository invGoodsReceiptNoteDetailRepository;

    @Mock
    private InvWarehouseRepository invWarehouseRepository;

    @Mock
    private PamsInventoryCommonClient pamsInventoryCommonClient;

    @Mock
    private InvAssignmentProductRepository assignmentProductRepository;

    @Mock
    private KeycloakSecurity keycloakSecurity;

    @Mock
    private InvCommodityTypeCategoryRepository invCommodityTypeCategoryRepository;

    @Mock
    private PamsContractClient pamsContractClient;


    @Test
    public void testSearch_Success() {
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest();
        Pageable pageable = PageRequest.of(0, 10);
        Page<InvGoodsReceiptNote> page = new PageImpl<>(Collections.emptyList());
        when(invGoodsReceiptNoteRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        var response = goodsReceiptNoteService.search(req, pageable);

        assertNotNull(response);
        assertTrue(response.getBody().getData().getContent().isEmpty());
        verify(invGoodsReceiptNoteRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    public void testDetailById_Success() {
        Long id = 1L;
        InvGoodsReceiptNote note = new InvGoodsReceiptNote();
        note.setId(id);
        note.setCode("GR001");
        when(invGoodsReceiptNoteRepository.findById(id)).thenReturn(Optional.of(note));
        List<InvGoodsReceiptNoteDetail> details = List.of(new InvGoodsReceiptNoteDetail());
//        when(invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteID(id)).thenReturn(details);
//        when(invAssignmentRepository.findAllByAssignmentIdAndDeletedAndGoodsReceiptNoteCode(anyLong(), eq(GlobalConstant.NOT_DELETE), eq("GR001")))
//                .thenReturn(Collections.emptyList());
//        when(invInvoiceRepository.findByGoodsReceiptNoteID(any())).thenReturn(Collections.emptyList());

        var response = goodsReceiptNoteService.detailById(id);

        assertNotNull(response);
        assertNotNull(response.getBody().getData());
        verify(invGoodsReceiptNoteRepository).findById(id);
        verify(invGoodsReceiptNoteDetailRepository).findByGoodsReceiptNoteID(id);
    }

    @Test
    public void testDetailById_NotFound() {
        Long id = 1L;
        when(invGoodsReceiptNoteRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> goodsReceiptNoteService.detailById(id));
    }

    @Test
    public void testCreate_Success() {
        GoodsReceiptNoteCreateRequest req = new GoodsReceiptNoteCreateRequest();
        req.setWarehouseId(1L);
        req.setAssignmentId(1L);
        req.setContractId(1L);
        req.setCreatorId("user1");
        InvWarehouse warehouse = new InvWarehouse();
        warehouse.setId(1L);
        warehouse.setGlCode("GL001");
        when(invWarehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));
        InvAssignment assignment = new InvAssignment();
        assignment.setAssignmentId(1L);
        assignment.setAssignmentCode("ASS001");
        ResponseData<InvAssignment> assignmentResponse = new ResponseData<>();
        assignmentResponse.setData(assignment);
//        when(pamsInventoryCommonClient.getInvAssignmentByAssignmentId(anyString())).thenReturn(assignmentResponse);
        InvGoodsReceiptNote note = new InvGoodsReceiptNote();
        note.setId(1L);
        when(invGoodsReceiptNoteRepository.save(any())).thenReturn(note);
        when(keycloakSecurity.getAccessToken(true)).thenReturn("Bearer token");
        ResponseData<List<InvAssignmentProduct>> commodityResponse = new ResponseData<>();
        commodityResponse.setData(Collections.emptyList());
        when(pamsInventoryCommonClient.getListCommodity(anyString(), anyString(), anyString(), anyString(), anyString(), anyInt(), anyInt()))
                .thenReturn(commodityResponse);

        var response = goodsReceiptNoteService.create(req, Optional.of("true"));

        assertNotNull(response);
        assertEquals(note, response.getBody().getData());
        verify(invGoodsReceiptNoteRepository, times(2)).save(any());
        verify(rrHistoryRepository).save(any());
    }

    @Test
    public void testCreate_WithInvalidStatus() {
        GoodsReceiptNoteCreateRequest req = new GoodsReceiptNoteCreateRequest();
        req.setId(1L);
        req.setWarehouseId(1L);
        req.setCreatorId("user1");
        InvGoodsReceiptNote note = new InvGoodsReceiptNote();
//        note.setStatus(Status.APPROVED.getValue());
        when(invGoodsReceiptNoteRepository.findById(1L)).thenReturn(Optional.of(note));

        assertThrows(ApplicationException.class, () -> goodsReceiptNoteService.create(req, Optional.empty()));
    }

    @Test
    public void testCreate_WithNegativeUnitPrice() {
        GoodsReceiptNoteCreateRequest req = new GoodsReceiptNoteCreateRequest();
        req.setWarehouseId(1L);
        req.setCreatorId("user1");
        InvGoodsReceiptNoteDetail detail = new InvGoodsReceiptNoteDetail();
        detail.setUnitPriceReceived(BigDecimal.valueOf(-1));
        req.setInvGoodsReceiptNoteDetails(List.of(detail));

        assertThrows(ApplicationException.class, () -> goodsReceiptNoteService.create(req, Optional.empty()));
    }

    @Test
    public void testCreate_WithInvalidInvoice() {
        GoodsReceiptNoteCreateRequest req = new GoodsReceiptNoteCreateRequest();
        req.setWarehouseId(1L);
        req.setCreatorId("user1");
        InvInvoice invoice = new InvInvoice();
        invoice.setBranchCode("");
        req.setInvoices(List.of(invoice));

        assertThrows(ApplicationException.class, () -> goodsReceiptNoteService.create(req, Optional.empty()));
    }

    @Test
    public void testExportExcel_Success() throws Exception {
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest();
        InvGoodsReceiptNote note = new InvGoodsReceiptNote();
        note.setCode("GR001");
        note.setContractNo("C001");
        note.setSupplierName("Supplier A");
        note.setCreatedDTG(Instant.now());
        note.setCreatedBy("User A");
        note.setWarehouse(new InvWarehouse());
        note.setStatus(StatusInvGoodsReceiptNoteEnum.P4_YC_BO_SUNG_HO_SO.getStatus());
        when(invGoodsReceiptNoteRepository.findAll(any(Specification.class))).thenReturn(List.of(note));

        byte[] result = goodsReceiptNoteService.exportExcel(req);

        assertNotNull(result);
        assertTrue(result.length > 0);
        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(result))) {
            assertEquals("Danh sách Nhập kho", workbook.getSheetAt(0).getSheetName());
            assertEquals("GR001", workbook.getSheetAt(0).getRow(1).getCell(1).getStringCellValue());
        }
        verify(invGoodsReceiptNoteRepository).findAll(any(Specification.class));
    }

    @Test
    public void testCreateSpec_Success() throws Exception {
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest();
        req.setCode("code");
        req.setContractNo("contract");
        req.setSupplierId(1);
        req.setSupplier("supplier");
        req.setCreatedBy("user");
        req.setStatus(1);
        req.setWarehouseId(2L);
        req.setFromDate(LocalDate.of(2023, 1, 1));
        req.setToDate(LocalDate.of(2023, 12, 31));
        req.setKeyword("keyword");

        Method method = GoodsReceiptNoteService.class.getDeclaredMethod("createSpec", GoodsReceiptNoteRequest.class);
        method.setAccessible(true);
        Specification<InvGoodsReceiptNote> spec = (Specification<InvGoodsReceiptNote>) method.invoke(goodsReceiptNoteService, req);

        assertNotNull(spec);
    }

    @Test
    public void testGenerateCode() throws Exception {
        Long id = 1L;
        Long warehouseId = 1L;
        InvWarehouse warehouse = new InvWarehouse();
        warehouse.setGlCode("WH001");
        when(invWarehouseRepository.findById(warehouseId)).thenReturn(Optional.of(warehouse));

        Method method = GoodsReceiptNoteService.class.getDeclaredMethod("generateCode", Long.class, Long.class);
        method.setAccessible(true);
        String code = (String) method.invoke(goodsReceiptNoteService, id, warehouseId);

        assertTrue(code.startsWith("NK." + LocalDate.now().getYear() + ".WH001."));
    }

    @Test
    public void testPreSetInput() throws Exception {
        GoodsReceiptNoteCreateRequest input = new GoodsReceiptNoteCreateRequest();
        InvInvoice invoice = new InvInvoice();
        input.setInvoices(List.of(invoice));
        when(Utils.currentUserId()).thenReturn(String.valueOf(1L));

        Method method = GoodsReceiptNoteService.class.getDeclaredMethod("preSetInput", GoodsReceiptNoteCreateRequest.class);
        method.setAccessible(true);
        GoodsReceiptNoteCreateRequest result = (GoodsReceiptNoteCreateRequest) method.invoke(goodsReceiptNoteService, input);

        assertEquals(0, ((List<InvInvoice>) result.getInvoices()).get(0).getDeleted());
        assertNotNull(((List<InvInvoice>) result.getInvoices()).get(0).getCreatedDTG());
        assertEquals(1L, ((List<InvInvoice>) result.getInvoices()).get(0).getCreatedBy());
    }

    @Test
    public void testParseGoodsReceiptInput_Create() throws Exception {
        GoodsReceiptNoteCreateRequest input = new GoodsReceiptNoteCreateRequest();
        input.setStatus(1);
        input.setCreatorId("user1");
        InvAssignment ass = new InvAssignment();
        ass.setAssignmentCode("ASS001");
        when(Utils.currentUserId()).thenReturn(String.valueOf(1L));

        Method method = GoodsReceiptNoteService.class.getDeclaredMethod("parseGoodsReceiptInput", GoodsReceiptNoteCreateRequest.class, InvAssignment.class);
        method.setAccessible(true);
        InvGoodsReceiptNote result = (InvGoodsReceiptNote) method.invoke(goodsReceiptNoteService, input, ass);

        assertEquals(0, result.getDeleted());
        assertEquals("ASS001", result.getCode());
        assertEquals(1, result.getStatus());
        assertEquals(1L, result.getCreatedBy());
    }

    @Test
    public void testParseGoodsReceiptInput_Update() throws Exception {
        GoodsReceiptNoteCreateRequest input = new GoodsReceiptNoteCreateRequest();
        input.setId(1L);
        input.setCreatorId("user1");
        InvGoodsReceiptNote note = new InvGoodsReceiptNote();
        when(invGoodsReceiptNoteRepository.findById(1L)).thenReturn(Optional.of(note));

        Method method = GoodsReceiptNoteService.class.getDeclaredMethod("parseGoodsReceiptInput", GoodsReceiptNoteCreateRequest.class, InvAssignment.class);
        method.setAccessible(true);
        InvGoodsReceiptNote result = (InvGoodsReceiptNote) method.invoke(goodsReceiptNoteService, input, new InvAssignment());

        assertEquals(note, result);
    }

    @Test
    public void testSaveGoodsReceiptNote() throws Exception {
        InvGoodsReceiptNote input = new InvGoodsReceiptNote();
        GoodsReceiptNoteCreateRequest req = new GoodsReceiptNoteCreateRequest();
        req.setWarehouseId(1L);
        req.setCreatorId("user1");
        when(invGoodsReceiptNoteRepository.findById(null)).thenReturn(Optional.empty());
        when(invGoodsReceiptNoteRepository.save(any())).thenReturn(input);
        when(Utils.currentUserId()).thenReturn(String.valueOf(1L));
        InvWarehouse warehouse = new InvWarehouse();
        warehouse.setGlCode("WH001");
        when(invWarehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));

        Method method = GoodsReceiptNoteService.class.getDeclaredMethod("saveGoodsReceiptNote", InvGoodsReceiptNote.class, GoodsReceiptNoteCreateRequest.class);
        method.setAccessible(true);
        InvGoodsReceiptNote result = (InvGoodsReceiptNote) method.invoke(goodsReceiptNoteService, input, req);

        assertEquals(input, result);
        assertEquals("user1", result.getCreatorId());
        verify(invGoodsReceiptNoteRepository, times(2)).save(any());
    }

    @Test
    public void testSaveDetails() throws Exception {
        List<InvGoodsReceiptNoteDetail> details = List.of(new InvGoodsReceiptNoteDetail());
        InvGoodsReceiptNote note = new InvGoodsReceiptNote();
        note.setId(1L);
        InvAssignment ass = new InvAssignment();
        ass.setAssignmentId(1L);
//        when(invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteID(1L)).thenReturn(Collections.emptyList());
        when(Utils.currentUserId()).thenReturn(String.valueOf(1L));

        Method method = GoodsReceiptNoteService.class.getDeclaredMethod("saveDetails", Collection.class, InvGoodsReceiptNote.class, InvAssignment.class);
        method.setAccessible(true);
        method.invoke(goodsReceiptNoteService, details, note, ass);

        verify(invGoodsReceiptNoteDetailRepository).saveAll(any());
    }

    @Test
    public void testSaveInvoice() throws Exception {
        List<InvInvoice> invoices = List.of(new InvInvoice());
        InvGoodsReceiptNote note = new InvGoodsReceiptNote();
        note.setId(1L);
//        when(invInvoiceRepository.findByGoodsReceiptNoteID(note)).thenReturn(Collections.emptyList());
        when(Utils.currentUserId()).thenReturn(String.valueOf(1L));

        Method method = GoodsReceiptNoteService.class.getDeclaredMethod("saveInvoice", Collection.class, InvGoodsReceiptNote.class);
        method.setAccessible(true);
        Collection<InvInvoice> result = (Collection<InvInvoice>) method.invoke(goodsReceiptNoteService, invoices, note);

        assertEquals(1, result.size());
        verify(invInvoiceRepository).saveAll(any());
    }

    @Test
    public void testSaveInvoice_TooLongSupplierName() throws Exception {
        InvInvoice invoice = new InvInvoice();
        invoice.setSupplierName("A".repeat(500));
        List<InvInvoice> invoices = List.of(invoice);
        InvGoodsReceiptNote note = new InvGoodsReceiptNote();

        Method method = GoodsReceiptNoteService.class.getDeclaredMethod("saveInvoice", Collection.class, InvGoodsReceiptNote.class);
        method.setAccessible(true);
        assertThrows(ApplicationException.class, () -> method.invoke(goodsReceiptNoteService, invoices, note));
    }

    @Test
    public void testSaveWareHouse_WithWarehouseId() throws Exception {
        InvGoodsReceiptNote note = new InvGoodsReceiptNote();
        Long warehouseId = 1L;

        Method method = GoodsReceiptNoteService.class.getDeclaredMethod("saveWareHouse", InvGoodsReceiptNote.class, Long.class, Optional.class);
        method.setAccessible(true);
        method.invoke(goodsReceiptNoteService, note, warehouseId, Optional.empty());

        assertEquals(warehouseId, note.getWarehouseID());
    }

    @Test
    public void testSaveWareHouse_WithDefault() throws Exception {
        InvGoodsReceiptNote note = new InvGoodsReceiptNote();
        InvWarehouse warehouse = new InvWarehouse();
        warehouse.setId(1L);
        when(invWarehouseRepository.findTopByOrderById()).thenReturn(Optional.of(warehouse));

        Method method = GoodsReceiptNoteService.class.getDeclaredMethod("saveWareHouse", InvGoodsReceiptNote.class, Long.class, Optional.class);
        method.setAccessible(true);
        method.invoke(goodsReceiptNoteService, note, null, Optional.of("true"));

        assertEquals(1L, note.getWarehouseID());
    }

    @Test
    public void testConvertDateFrom() throws Exception {
        LocalDate date = LocalDate.of(2023, 1, 1);
        Method method = GoodsReceiptNoteService.class.getDeclaredMethod("convertDateFrom", LocalDate.class);
        method.setAccessible(true);
        Instant result = (Instant) method.invoke(goodsReceiptNoteService, date);

        assertEquals(date.atStartOfDay(ZoneOffset.UTC).toInstant(), result);
    }

    @Test
    public void testConvertDateTo() throws Exception {
        LocalDate date = LocalDate.of(2023, 1, 1);
        Method method = GoodsReceiptNoteService.class.getDeclaredMethod("convertDateTo", LocalDate.class);
        method.setAccessible(true);
        Instant result = (Instant) method.invoke(goodsReceiptNoteService, date);

        assertEquals(date.atTime(23, 59, 59).toInstant(ZoneOffset.UTC), result);
    }

    @Test
    public void testValidateInvoice_Success() throws Exception {
        InvInvoice invoice = new InvInvoice();
        invoice.setBranchCode("BR001");
        invoice.setInvoiceType("TYPE");
        invoice.setInvoiceNo("INV001");
        invoice.setInvoiceDTG(Instant.now());
        invoice.setInvoiceForm("FORM");
        invoice.setInvoiceSerial("SERIAL");
        invoice.setSupplierTaxCode("TAX001");
        invoice.setSupplierName("Supplier");
        invoice.setVatAmount(BigDecimal.ONE);
        invoice.setVatRate(BigDecimal.ONE);
        List<InvInvoice> invoices = List.of(invoice);

        Method method = GoodsReceiptNoteService.class.getDeclaredMethod("validateInvoice", Collection.class);
        method.setAccessible(true);
        method.invoke(goodsReceiptNoteService, invoices);

        // No exception means success
    }

    @Test
    public void testValidateInvoice_Failure() throws Exception {
        InvInvoice invoice = new InvInvoice();
        invoice.setBranchCode("");
        List<InvInvoice> invoices = List.of(invoice);

        Method method = GoodsReceiptNoteService.class.getDeclaredMethod("validateInvoice", Collection.class);
        method.setAccessible(true);
        assertThrows(ApplicationException.class, () -> method.invoke(goodsReceiptNoteService, invoices));
    }

    @Test
    public void testCreateHistory() throws Exception {
        String code = "GR001";
        String description = "Test history";
        Integer status = 1;
        when(Utils.currentUserId()).thenReturn(String.valueOf(1L));

        Method method = GoodsReceiptNoteService.class.getDeclaredMethod("createHistory", String.class, String.class, Integer.class, RrHistoryRepository.class);
        method.setAccessible(true);
        method.invoke(null, code, description, status, rrHistoryRepository);

        verify(rrHistoryRepository).save(any());
    }

    @Test
    void detailById_convertsSignDtg_whenSignDTGInstantPresent() {
        // given
        Long id = 99L;
        InvGoodsReceiptNote note = new InvGoodsReceiptNote();
        note.setId(id);
        note.setCode("GR-TEST-99");
        when(invGoodsReceiptNoteRepository.findById(id)).thenReturn(Optional.of(note));

        InvGoodsReceiptNoteDetail d1 = new InvGoodsReceiptNoteDetail();
        d1.setAssignmentID(777L);
        // findByGoodsReceiptNoteID trả về Streamable -> dùng Streamable.of(...)
        when(invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteID(id))
                .thenReturn(org.springframework.data.util.Streamable.of(d1));

        InvAssignment a = new InvAssignment();
        a.setAssignmentId(777L);
        a.setGoodsReceiptNoteCode("GR-TEST-99");
        a.setSignDTGInstant(Instant.parse("2024-01-02T00:00:00Z"));

        // Nếu method này của InvAssignmentRepository trả về List<InvAssignment>:
        when(invAssignmentRepository.findAllByAssignmentIdAndDeletedAndGoodsReceiptNoteCode(
                eq(777L), eq(com.smart.receipt.data.model.contanst.GlobalConstant.NOT_DELETE), eq("GR-TEST-99")))
                .thenReturn(java.util.List.of(a));
        // Nếu của bạn trả về Streamable<InvAssignment>, đổi dòng trên thành:
        // .thenReturn(org.springframework.data.util.Streamable.of(a));

        // invInvoiceRepository cũng trả Streamable
        when(invInvoiceRepository.findByGoodsReceiptNoteID(note))
                .thenReturn(org.springframework.data.util.Streamable.empty());

        // when
        var res = goodsReceiptNoteService.detailById(id);

        // then
        assertNotNull(res);
        // Tránh dùng getFirst(); kiểm tra trực tiếp object đã mock
        assertNotNull(a.getSignDtg(), "signDtg phải được set từ signDTGInstant");
        verify(invGoodsReceiptNoteDetailRepository).findByGoodsReceiptNoteID(id);
        verify(invAssignmentRepository).findAllByAssignmentIdAndDeletedAndGoodsReceiptNoteCode(anyLong(), anyInt(), anyString());
        verify(invInvoiceRepository).findByGoodsReceiptNoteID(note);
    }

    @Test
    void detailById_throws_whenNoAssignmentIdInDetails() {
        Long id = 100L;
        InvGoodsReceiptNote note = new InvGoodsReceiptNote();
        note.setId(id);
        note.setCode("GR-TEST-100");
        when(invGoodsReceiptNoteRepository.findById(id)).thenReturn(Optional.of(note));

        InvGoodsReceiptNoteDetail d = new InvGoodsReceiptNoteDetail();
        d.setAssignmentID(null);
        when(invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteID(id))
                .thenReturn(org.springframework.data.util.Streamable.of(d));

        assertThrows(NoSuchElementException.class, () -> goodsReceiptNoteService.detailById(id));
        verify(invGoodsReceiptNoteDetailRepository).findByGoodsReceiptNoteID(id);
        verify(invAssignmentRepository, never())
                .findAllByAssignmentIdAndDeletedAndGoodsReceiptNoteCode(anyLong(), anyInt(), anyString());
    }

    @Test
    void create_throwsApplicationException_whenPamsInventoryCommonFails() {
        GoodsReceiptNoteCreateRequest req = new GoodsReceiptNoteCreateRequest();
        req.setAssignmentId(123L);
        req.setCreatorId("creator");
        req.setWarehouseId(1L);
        req.setContractId(9L);

        when(pamsInventoryCommonClient.getInvAssignmentByAssignmentId(any()))
                .thenThrow(new RuntimeException("downstream error"));

        ApplicationException ex = assertThrows(ApplicationException.class,
                () -> goodsReceiptNoteService.create(req, Optional.of("true")));
        assertTrue(ex.getMessage().contains("PAMS Kho"));
        verify(pamsInventoryCommonClient).getInvAssignmentByAssignmentId(eq(123L));
        verify(invGoodsReceiptNoteRepository, never()).save(any());
    }

    @Test
    void create_success_setsDefaultWarehouse_whenWarehouseIdNull_andSetDefaultTrue() {
        GoodsReceiptNoteCreateRequest req = new GoodsReceiptNoteCreateRequest();
        req.setAssignmentId(55L);
        req.setCreatorId("u1");
        req.setContractId(5L);
        req.setWarehouseId(null); // tham số null

        InvWarehouse whTop = new InvWarehouse();
        whTop.setId(888L);
        when(invWarehouseRepository.findTopByOrderById()).thenReturn(Optional.of(whTop));

        InvAssignment ass = new InvAssignment();
        ass.setAssignmentId(55L);
        ass.setAssignmentCode("ASS-55");
        ResponseData<InvAssignment> rdAss = new ResponseData<>();
        rdAss.setData(ass);
        when(pamsInventoryCommonClient.getInvAssignmentByAssignmentId(eq(55L)))
                .thenReturn(rdAss);

        // Mock PAMS Contract
        com.smart.warehouse.model.dto.ContractProductDTO cp = new com.smart.warehouse.model.dto.ContractProductDTO();
        ResponseData<com.smart.warehouse.model.dto.ContractProductDTO> rdCp = new ResponseData<>();
        rdCp.setData(cp);
        when(pamsContractClient.getContractProduct(anyLong()))
                .thenReturn(rdCp);

        when(invGoodsReceiptNoteRepository.save(any())).thenAnswer(inv -> {
            InvGoodsReceiptNote saved = inv.getArgument(0);
            if (saved.getId() == null) saved.setId(111L);
            return saved;
        });

        when(keycloakSecurity.getAccessToken(true)).thenReturn("Bearer x");
        ResponseData<java.util.List<InvAssignmentProduct>> rdCommodity = new ResponseData<>();
        rdCommodity.setData(java.util.Collections.emptyList());
        when(pamsInventoryCommonClient.getListCommodity(any(), any(), any(), any(),
                anyString(), anyInt(), anyInt())).thenReturn(rdCommodity);

        var res = goodsReceiptNoteService.create(req, Optional.of("true"));

        assertNotNull(res);
        InvGoodsReceiptNote saved = res.getBody().getData();
        assertEquals(888L, saved.getWarehouseID());
        assertNotNull(saved.getCode());
        verify(invWarehouseRepository).findTopByOrderById();
        verify(invGoodsReceiptNoteRepository, atLeastOnce()).save(any());
    }

    @Test
    void search_withKeywordAndDateFilters_returnsPage() {
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest();
        req.setKeyword("abc");
        req.setFromDate(LocalDate.of(2024, 1, 1));
        req.setToDate(LocalDate.of(2024, 12, 31));
        Pageable pageable = PageRequest.of(0, 5);

        Page<InvGoodsReceiptNote> page = new PageImpl<>(java.util.List.of(new InvGoodsReceiptNote()));
        when(invGoodsReceiptNoteRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(page);

        var res = goodsReceiptNoteService.search(req, pageable);

        assertNotNull(res);
        assertEquals(1, res.getBody().getData().getContent().size());
        verify(invGoodsReceiptNoteRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void exportExcel_whenNoDataStillReturnsHeaderOnly() throws Exception {
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest();
        when(invGoodsReceiptNoteRepository.findAll(any(Specification.class)))
                .thenReturn(java.util.Collections.emptyList());

        byte[] bytes = goodsReceiptNoteService.exportExcel(req);

        assertNotNull(bytes);
        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertEquals("Danh sách Nhập kho", wb.getSheetAt(0).getSheetName());
            assertNull(wb.getSheetAt(0).getRow(1));
        }
        verify(invGoodsReceiptNoteRepository).findAll(any(Specification.class));
    }

    @Test
    void create_withInvoicesNullAndDetailsNull_doesNotFailAndSavesRecord() {
        GoodsReceiptNoteCreateRequest req = new GoodsReceiptNoteCreateRequest();
        req.setAssignmentId(66L);
        req.setCreatorId("u2");
        req.setContractId(8L);
        req.setInvoices(null);
        req.setInvGoodsReceiptNoteDetails(null);
        req.setWarehouseId(123L);

        InvWarehouse wh = new InvWarehouse();
        wh.setId(123L);
        wh.setGlCode("GL123");
        when(invWarehouseRepository.findById(123L)).thenReturn(Optional.of(wh));

        InvAssignment ass = new InvAssignment();
        ass.setAssignmentId(66L);
        ass.setAssignmentCode("ASS-66");
        ResponseData<InvAssignment> rdAss = new ResponseData<>();
        rdAss.setData(ass);
        when(pamsInventoryCommonClient.getInvAssignmentByAssignmentId(eq(66L)))
                .thenReturn(rdAss);

        com.smart.warehouse.model.dto.ContractProductDTO cp = new com.smart.warehouse.model.dto.ContractProductDTO();
        ResponseData<com.smart.warehouse.model.dto.ContractProductDTO> rdCp = new ResponseData<>();
        rdCp.setData(cp);
        when(pamsContractClient.getContractProduct(anyLong()))
                .thenReturn(rdCp);

        when(invGoodsReceiptNoteRepository.save(any())).thenAnswer(inv -> {
            InvGoodsReceiptNote saved = inv.getArgument(0);
            if (saved.getId() == null) saved.setId(222L);
            return saved;
        });

        when(keycloakSecurity.getAccessToken(true)).thenReturn("Bearer x");
        ResponseData<java.util.List<InvAssignmentProduct>> rdCommodity = new ResponseData<>();
        rdCommodity.setData(java.util.Collections.emptyList());
        when(pamsInventoryCommonClient.getListCommodity(any(), any(), any(), any(),
                anyString(), anyInt(), anyInt())).thenReturn(rdCommodity);

        var res = goodsReceiptNoteService.create(req, Optional.empty());

        assertNotNull(res);
        assertEquals(123L, res.getBody().getData().getWarehouseID());
        verify(invGoodsReceiptNoteRepository, atLeastOnce()).save(any());
        verify(invGoodsReceiptNoteDetailRepository, never()).saveAll(any());
        verify(invInvoiceRepository, never()).saveAll(any());
    }

    @Test
    void create_setsSyncDateFromPamsContract_whenContractProductsHasCreatedDTG() {
        // given
        GoodsReceiptNoteCreateRequest req = new GoodsReceiptNoteCreateRequest();
        req.setAssignmentId(77L);
        req.setCreatorId("creator-sync");
        req.setContractId(99L);
        req.setWarehouseId(123L);

        // Mock warehouse
        InvWarehouse wh = new InvWarehouse();
        wh.setId(123L);
        wh.setGlCode("GL123");
        when(invWarehouseRepository.findById(123L)).thenReturn(Optional.of(wh));

        // Mock assignment từ PAMS Inventory (phải có contractID để parseGoodsReceiptInput gọi PAMS Contract)
        InvAssignment ass = new InvAssignment();
        ass.setAssignmentId(77L);
        ass.setAssignmentCode("ASS-77");
        ass.setContractID(99L);
        ResponseData<InvAssignment> rdAss = new ResponseData<>();
        rdAss.setData(ass);
        when(pamsInventoryCommonClient.getInvAssignmentByAssignmentId(eq(77L)))
                .thenReturn(rdAss);

        // Mock PAMS Contract với contractProducts có createdDTG
        ContractProductDTO cp = new ContractProductDTO();
        ListContractProductsDTO item = new ListContractProductsDTO();
        java.time.LocalDateTime created = java.time.LocalDateTime.of(2024, 5, 6, 0, 0);
        item.setCreatedDTG(created);
        cp.setContractProducts(java.util.List.of(item));
        ResponseData<ContractProductDTO> rdCp = new ResponseData<>();
        rdCp.setData(cp);
        when(pamsContractClient.getContractProduct(eq(99L)))
                .thenReturn(rdCp);

        // save() để có id lần đầu, rồi lần 2 sau generateCode
        when(invGoodsReceiptNoteRepository.save(any())).thenAnswer(inv -> {
            InvGoodsReceiptNote saved = inv.getArgument(0);
            if (saved.getId() == null) saved.setId(555L);
            return saved;
        });

        // Mock lấy commodity (cho qua)
        when(keycloakSecurity.getAccessToken(true)).thenReturn("Bearer x");
        ResponseData<java.util.List<InvAssignmentProduct>> rdCommodity = new ResponseData<>();
        rdCommodity.setData(java.util.Collections.emptyList());
        when(pamsInventoryCommonClient.getListCommodity(any(), any(), any(), any(),
                anyString(), anyInt(), anyInt())).thenReturn(rdCommodity);

        // when
        var res = goodsReceiptNoteService.create(req, Optional.empty());

        // then
        assertNotNull(res);
        InvGoodsReceiptNote note = res.getBody().getData();
        assertEquals(created, note.getSyncDate(), "syncDate phải được set từ createdDTG của contractProducts");
        assertNotNull(note.getCode(), "code phải được sinh sau khi có id");
        verify(pamsContractClient).getContractProduct(eq(99L));
    }

    @Test
    void create_throwsApplicationException_whenPamsContractFails() {
        // given
        GoodsReceiptNoteCreateRequest req = new GoodsReceiptNoteCreateRequest();
        req.setAssignmentId(88L);
        req.setCreatorId("creator-fail");
        req.setContractId(101L);
        req.setWarehouseId(789L);

        InvWarehouse wh = new InvWarehouse();
        wh.setId(789L);
        wh.setGlCode("GL789");
        when(invWarehouseRepository.findById(789L)).thenReturn(Optional.of(wh));

        InvAssignment ass = new InvAssignment();
        ass.setAssignmentId(88L);
        ass.setAssignmentCode("ASS-88");
        ass.setContractID(101L);
        ResponseData<InvAssignment> rdAss = new ResponseData<>();
        rdAss.setData(ass);
        when(pamsInventoryCommonClient.getInvAssignmentByAssignmentId(eq(88L)))
                .thenReturn(rdAss);

        // PAMS Contract ném lỗi → service bắt và wrap thành ApplicationException
        when(pamsContractClient.getContractProduct(eq(101L)))
                .thenThrow(new RuntimeException("downstream contract error"));

        // when & then
        ApplicationException ex = assertThrows(ApplicationException.class,
                () -> goodsReceiptNoteService.create(req, Optional.of("true")));
        assertTrue(ex.getMessage().contains("PAMS Contract"),
                "Thông điệp lỗi phải nhắc đến PAMS Contract");
        verify(pamsContractClient).getContractProduct(eq(101L));
        // Không save record khi lỗi contract
        verify(invGoodsReceiptNoteRepository, never()).save(any());
    }


    @Test
    void create_invokesSaveDetails_deletesOldAndSetsSystemFields() {
        // given
        GoodsReceiptNoteCreateRequest req = new GoodsReceiptNoteCreateRequest();
        req.setAssignmentId(70L);
        req.setCreatorId("creator-details");
        req.setContractId(5L);
        req.setWarehouseId(10L);

        // input details (non-empty => trigger saveDetails)
        InvGoodsReceiptNoteDetail inputDetail = new InvGoodsReceiptNoteDetail();
        req.setInvGoodsReceiptNoteDetails(java.util.List.of(inputDetail));

        // warehouse
        InvWarehouse wh = new InvWarehouse();
        wh.setId(10L);
        wh.setGlCode("GL10");
        when(invWarehouseRepository.findById(10L)).thenReturn(Optional.of(wh));

        // assignment from PAMS Inventory (phải có assignmentId để map)
        InvAssignment ass = new InvAssignment();
        ass.setAssignmentId(70L);
        ass.setAssignmentCode("ASS-70");
        ass.setContractID(5L);
        ResponseData<InvAssignment> rdAss = new ResponseData<>();
        rdAss.setData(ass);
        when(pamsInventoryCommonClient.getInvAssignmentByAssignmentId(eq(70L)))
                .thenReturn(rdAss);

        // PAMS Contract (cho qua, không cần syncDate)
        ContractProductDTO cp = new ContractProductDTO();
        ResponseData<ContractProductDTO> rdCp = new ResponseData<>();
        rdCp.setData(cp);
        when(pamsContractClient.getContractProduct(anyLong())).thenReturn(rdCp);

        // record save -> set id để các bước sau dùng
        when(invGoodsReceiptNoteRepository.save(any())).thenAnswer(inv -> {
            InvGoodsReceiptNote saved = inv.getArgument(0);
            if (saved.getId() == null) saved.setId(9999L);
            return saved;
        });

        // mock old details tồn tại -> để nhánh deleteAllByIdInBatch chạy
        InvGoodsReceiptNoteDetail old = new InvGoodsReceiptNoteDetail();
        old.setId(12345L);
        when(invGoodsReceiptNoteDetailRepository.findByGoodsReceiptNoteID(any()))
                .thenReturn(org.springframework.data.util.Streamable.of(old));

        // commodity cho qua
        when(keycloakSecurity.getAccessToken(true)).thenReturn("Bearer token");
        ResponseData<java.util.List<InvAssignmentProduct>> rdCommodity = new ResponseData<>();
        rdCommodity.setData(java.util.Collections.emptyList());
        when(pamsInventoryCommonClient.getListCommodity(any(), any(), any(), any(),
                anyString(), anyInt(), anyInt())).thenReturn(rdCommodity);

        // mock Utils.currentUserId()
        try (MockedStatic<Utils> mocked = org.mockito.Mockito.mockStatic(Utils.class)) {
            mocked.when(Utils::currentUserId).thenReturn(String.valueOf(1L));
            // cũng có chỗ dùng getCurrentUserName() trong doCreate -> cho qua nếu bị gọi
            mocked.when(Utils::getCurrentUserName).thenReturn("tester");

            // when
            var res = goodsReceiptNoteService.create(req, Optional.empty());

            // then
            assertNotNull(res);
            // verify đã xóa old ids
            ArgumentCaptor<Set<Long>> idsCaptor = ArgumentCaptor.forClass(java.util.Set.class);
            verify(invGoodsReceiptNoteDetailRepository).deleteAllByIdInBatch(idsCaptor.capture());
            assertTrue(idsCaptor.getValue().contains(12345L), "Phải xóa detail cũ có id=12345");

            // verify saveAll và kiểm tra các trường hệ thống đã set
            ArgumentCaptor<java.util.Collection<InvGoodsReceiptNoteDetail>> detailsCaptor =
                    ArgumentCaptor.forClass(java.util.Collection.class);
            verify(invGoodsReceiptNoteDetailRepository).saveAll(detailsCaptor.capture());

            java.util.Collection<InvGoodsReceiptNoteDetail> savedDetails = detailsCaptor.getValue();
            assertEquals(1, savedDetails.size());

            InvGoodsReceiptNoteDetail saved = savedDetails.iterator().next();
            // goodsReceiptNoteID phải gán bằng id record (9999L)
            assertEquals(9999L, saved.getGoodsReceiptNoteID());
            // assignmentID từ ass
            assertEquals(70L, saved.getAssignmentID());
            // createdBy được set từ Utils.currentUserId()
            assertNotNull(saved.getCreatedBy());
            // createdDTG phải được set
            assertNotNull(saved.getCreatedDTG());
            // deleted = 0
            assertEquals(0, saved.getDeleted());
        }
    }


    private InvInvoice buildValidInvoice(String supplierName) {
        InvInvoice inv = new InvInvoice();
        inv.setBranchCode("BR001");
        inv.setInvoiceType("TYPE");
        inv.setInvoiceNo("INV-001");
        inv.setInvoiceDTG(Instant.parse("2024-01-01T00:00:00Z"));
        inv.setInvoiceForm("FORM");
        inv.setInvoiceSerial("SERIAL");
        inv.setSupplierTaxCode("TAX001");
        inv.setSupplierName(supplierName);
        inv.setVatAmount(BigDecimal.ONE);
        inv.setVatRate(BigDecimal.ONE);
        return inv;
    }

    @Test
    void create_invokesSaveInvoice_deletesOldAndSetsSystemFields() {
        // given
        GoodsReceiptNoteCreateRequest req = new GoodsReceiptNoteCreateRequest();
        req.setAssignmentId(701L);
        req.setCreatorId("creator-invoice");
        req.setContractId(900L);
        req.setWarehouseId(10L);

        // 1 invoice hợp lệ để đi qua validateInvoice -> saveInvoice
        InvInvoice newInv = buildValidInvoice("Supplier OK");
        req.setInvoices(java.util.List.of(newInv));

        // warehouse
        InvWarehouse wh = new InvWarehouse();
        wh.setId(10L);
        wh.setGlCode("GL10");
        when(invWarehouseRepository.findById(10L)).thenReturn(Optional.of(wh));

        // assignment từ PAMS Inventory
        InvAssignment ass = new InvAssignment();
        ass.setAssignmentId(701L);
        ass.setAssignmentCode("ASS-701");
        ass.setContractID(900L);
        ResponseData<InvAssignment> rdAss = new ResponseData<>();
        rdAss.setData(ass);
        when(pamsInventoryCommonClient.getInvAssignmentByAssignmentId(eq(701L)))
                .thenReturn(rdAss);

        // PAMS Contract cho qua
        ContractProductDTO cp = new ContractProductDTO();
        ResponseData<ContractProductDTO> rdCp = new ResponseData<>();
        rdCp.setData(cp);
        when(pamsContractClient.getContractProduct(anyLong()))
                .thenReturn(rdCp);

        // save note -> set id để sinh code + gán FK
        when(invGoodsReceiptNoteRepository.save(any())).thenAnswer(inv -> {
            InvGoodsReceiptNote saved = inv.getArgument(0);
            if (saved.getId() == null) saved.setId(3333L);
            return saved;
        });

        // Tồn tại hóa đơn cũ để nhánh delete chạy
        InvInvoice old1 = new InvInvoice();
        old1.setId(111L);
        when(invInvoiceRepository.findByGoodsReceiptNoteID(any(InvGoodsReceiptNote.class)))
                .thenReturn(Streamable.of(old1));

        // commodity cho qua
        when(keycloakSecurity.getAccessToken(true)).thenReturn("Bearer token");
        ResponseData<java.util.List<InvAssignmentProduct>> rdCommodity = new ResponseData<>();
        rdCommodity.setData(java.util.Collections.emptyList());
        when(pamsInventoryCommonClient.getListCommodity(any(), any(), any(), any(),
                anyString(), anyInt(), anyInt())).thenReturn(rdCommodity);

        try (MockedStatic<Utils> mocked = org.mockito.Mockito.mockStatic(Utils.class)) {
            mocked.when(Utils::currentUserId).thenReturn("1001");
            mocked.when(Utils::getCurrentUserName).thenReturn("tester");

            // when
            var res = goodsReceiptNoteService.create(req, Optional.empty());

            // then
            assertNotNull(res);

            // verify đã xóa hóa đơn cũ
            ArgumentCaptor<java.util.Set<Long>> idsCaptor = ArgumentCaptor.forClass(java.util.Set.class);
            verify(invInvoiceRepository).deleteAllByIdInBatch(idsCaptor.capture());
            assertTrue(idsCaptor.getValue().contains(111L), "Phải xóa invoice cũ id=111");

            // verify saveAll và các field hệ thống đã được set
            ArgumentCaptor<java.util.Collection<InvInvoice>> invCaptor =
                    ArgumentCaptor.forClass(java.util.Collection.class);
            verify(invInvoiceRepository).saveAll(invCaptor.capture());

            java.util.Collection<InvInvoice> saved = invCaptor.getValue();
            assertEquals(1, saved.size());
            InvInvoice savedInv = saved.iterator().next();

            // GoodsReceiptNote đã có id = 3333 → FK phải gán
            assertNotNull(savedInv.getGoodsReceiptNoteID());
            assertEquals(3333L, savedInv.getGoodsReceiptNoteID().getId());

            // System fields
            assertEquals("1001", savedInv.getCreatedBy());
            assertEquals("1001", savedInv.getUpdatedBy());
            assertNotNull(savedInv.getCreatedDTG());
            assertNotNull(savedInv.getUpdatedDTG());
        }
    }

    @Test
    void create_throwsApplicationException_whenSupplierNameTooLong() {
        // given
        GoodsReceiptNoteCreateRequest req = new GoodsReceiptNoteCreateRequest();
        req.setAssignmentId(702L);
        req.setCreatorId("creator-invoice-long-name");
        req.setContractId(901L);
        req.setWarehouseId(11L);

        // supplierName > 495 → ném ApplicationException trong saveInvoice
        String longName = "A".repeat(496);
        InvInvoice bad = buildValidInvoice(longName);
        req.setInvoices(java.util.List.of(bad));

        // warehouse
        InvWarehouse wh = new InvWarehouse();
        wh.setId(11L);
        wh.setGlCode("GL11");
        when(invWarehouseRepository.findById(11L)).thenReturn(Optional.of(wh));

        // assignment
        InvAssignment ass = new InvAssignment();
        ass.setAssignmentId(702L);
        ass.setAssignmentCode("ASS-702");
        ass.setContractID(901L);
        ResponseData<InvAssignment> rdAss = new ResponseData<>();
        rdAss.setData(ass);
        when(pamsInventoryCommonClient.getInvAssignmentByAssignmentId(eq(702L)))
                .thenReturn(rdAss);

        // PAMS Contract
        ContractProductDTO cp = new ContractProductDTO();
        ResponseData<ContractProductDTO> rdCp = new ResponseData<>();
        rdCp.setData(cp);
        when(pamsContractClient.getContractProduct(anyLong()))
                .thenReturn(rdCp);

        // Tạo record id
        when(invGoodsReceiptNoteRepository.save(any())).thenAnswer(inv -> {
            InvGoodsReceiptNote saved = inv.getArgument(0);
            if (saved.getId() == null) saved.setId(4444L);
            return saved;
        });

        // Không cần old invoices cho test này
        when(invInvoiceRepository.findByGoodsReceiptNoteID(any(InvGoodsReceiptNote.class)))
                .thenReturn(Streamable.empty());

        // commodity
        when(keycloakSecurity.getAccessToken(true)).thenReturn("Bearer token");
        ResponseData<java.util.List<InvAssignmentProduct>> rdCommodity = new ResponseData<>();
        rdCommodity.setData(java.util.Collections.emptyList());
        when(pamsInventoryCommonClient.getListCommodity(any(), any(), any(), any(),
                anyString(), anyInt(), anyInt())).thenReturn(rdCommodity);

        try (MockedStatic<Utils> mocked = org.mockito.Mockito.mockStatic(Utils.class)) {
            mocked.when(Utils::currentUserId).thenReturn("1002");
            mocked.when(Utils::getCurrentUserName).thenReturn("tester");

            // when + then
            ApplicationException ex = assertThrows(ApplicationException.class,
                    () -> goodsReceiptNoteService.create(req, Optional.empty()));
            assertTrue(ex.getMessage().contains("Tên người bán không được quá 495 ký tự"),
                    "Thông báo phải chứa thông điệp validate độ dài");

            // Không được saveAll invoices vì đã ném lỗi
            verify(invInvoiceRepository, never()).saveAll(any());
        }
    }

    @Test
    void search_triggersCreateSpec_allFilters_executePredicates() {
        // given
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest();
        req.setCode("CODE");
        req.setContractNo("HD001");
        req.setSupplierId(9);
        req.setSupplier("NCC");
        req.setCreatedBy("u1");
        req.setStatus(1);
        req.setWarehouseId(1L);
        req.setWarehouse(java.util.List.of(1L, 2L));
        req.setFromDate(LocalDate.of(2024, 1, 1));
        req.setToDate(LocalDate.of(2024, 12, 31));
        req.setKeyword("kw");

        Pageable pageable = PageRequest.of(0, 5);

        // --- Mocks cho Criteria API (loại bỏ ambiguity) ---
        @SuppressWarnings("unchecked")
        Root<InvGoodsReceiptNote> root = org.mockito.Mockito.mock(Root.class);
        @SuppressWarnings("unchecked")
        CriteriaQuery<Object> query = org.mockito.Mockito.mock(CriteriaQuery.class);
        CriteriaBuilder builder = org.mockito.Mockito.mock(CriteriaBuilder.class);

        @SuppressWarnings("rawtypes")
        Path pathAny = org.mockito.Mockito.mock(Path.class);
        when(root.get(anyString())).thenReturn(pathAny);

        @SuppressWarnings("unchecked")
        Expression<String> exprStr = org.mockito.Mockito.mock(Expression.class);
        when(builder.lower(ArgumentMatchers.<Expression<String>>any())).thenReturn(exprStr);

        Predicate pred = org.mockito.Mockito.mock(Predicate.class);
        when(builder.like(ArgumentMatchers.<Expression<String>>any(), anyString())).thenReturn(pred);
        when(builder.equal(any(), any())).thenReturn(pred);
        when(builder.notEqual(any(), any())).thenReturn(pred);

        // ép kiểu overload (Expression<Instant>, Instant)
        when(builder.greaterThanOrEqualTo(
                ArgumentMatchers.<Expression<java.time.Instant>>any(),
                ArgumentMatchers.<java.time.Instant>any())
        ).thenReturn(pred);
        when(builder.lessThanOrEqualTo(
                ArgumentMatchers.<Expression<java.time.Instant>>any(),
                ArgumentMatchers.<java.time.Instant>any())
        ).thenReturn(pred);

        // Khi repo gọi findAll(spec, pageable) → ép spec evaluate toPredicate(...)
        when(invGoodsReceiptNoteRepository.findAll(any(Specification.class), eq(pageable)))
                .thenAnswer(inv -> {
                    Specification<InvGoodsReceiptNote> spec = inv.getArgument(0);
                    spec.toPredicate(root, query, builder);
                    return new PageImpl<>(java.util.List.of(new InvGoodsReceiptNote()));
                });

        // when
        var res = goodsReceiptNoteService.search(req, pageable);

        // then
        assertNotNull(res);
        assertEquals(1, res.getBody().getData().getContent().size());
        verify(builder, atLeastOnce()).like(any(), anyString());
        verify(builder, atLeastOnce()).equal(any(), any());
        verify(builder, atLeastOnce()).notEqual(any(), any());

    }

    // ---- Test 2: exportExcel() với keyword rỗng → cover nhánh byKeyword "null-spec"
    @Test
    void exportExcel_triggersCreateSpec_keywordEmpty_executesPredicatesAndGeneratesSheet() throws Exception {
        GoodsReceiptNoteRequest req = new GoodsReceiptNoteRequest();
        req.setCode("C1");
        req.setFromDate(LocalDate.of(2024, 2, 1));
        req.setToDate(LocalDate.of(2024, 2, 28));
        // req.setKeyword(null) mặc định → nhánh byKeyword bỏ qua

        // --- Mocks Criteria tương tự ---
        @SuppressWarnings("unchecked")
        Root<InvGoodsReceiptNote> root = org.mockito.Mockito.mock(Root.class);
        @SuppressWarnings("unchecked")
        CriteriaQuery<Object> query = org.mockito.Mockito.mock(CriteriaQuery.class);
        CriteriaBuilder builder = org.mockito.Mockito.mock(CriteriaBuilder.class);

        @SuppressWarnings("rawtypes")
        Path pathAny = org.mockito.Mockito.mock(Path.class);
        when(root.get(anyString())).thenReturn(pathAny);

        @SuppressWarnings("unchecked")
        Expression<String> exprStr = org.mockito.Mockito.mock(Expression.class);
        when(builder.lower(ArgumentMatchers.<Expression<String>>any())).thenReturn(exprStr);

        Predicate pred = org.mockito.Mockito.mock(Predicate.class);
        when(builder.like(ArgumentMatchers.<Expression<String>>any(), anyString())).thenReturn(pred);
        when(builder.equal(any(), any())).thenReturn(pred);
        when(builder.notEqual(any(), any())).thenReturn(pred);
        when(builder.greaterThanOrEqualTo(
                ArgumentMatchers.<Expression<java.time.Instant>>any(),
                ArgumentMatchers.<java.time.Instant>any())
        ).thenReturn(pred);
        when(builder.lessThanOrEqualTo(
                ArgumentMatchers.<Expression<java.time.Instant>>any(),
                ArgumentMatchers.<java.time.Instant>any())
        ).thenReturn(pred);

        // ép spec chạy trong exportExcel
        when(invGoodsReceiptNoteRepository.findAll(any(Specification.class)))
                .thenAnswer(inv -> {
                    Specification<InvGoodsReceiptNote> spec = inv.getArgument(0);
                    spec.toPredicate(root, query, builder);
                    return java.util.Collections.emptyList();
                });

        // when
        byte[] out = goodsReceiptNoteService.exportExcel(req);

        // then
        assertNotNull(out);
        try (Workbook wb = new XSSFWorkbook(new java.io.ByteArrayInputStream(out))) {
            assertEquals("Danh sách Nhập kho", wb.getSheetAt(0).getSheetName());
            assertNull(wb.getSheetAt(0).getRow(1)); // chỉ header
        }
        verify(builder, atLeastOnce()).notEqual(any(), any());          // byDelete
        verify(builder, atLeastOnce()).like(any(), anyString());        // byCode
    }

    @Test
    void create_processesAssignmentProducts_groupsAndSaves_withComputedTotals() {
        // given
        GoodsReceiptNoteCreateRequest req = new GoodsReceiptNoteCreateRequest();
        req.setAssignmentId(910L);
        req.setCreatorId("creator-ap");
        req.setContractId(1001L);
        req.setWarehouseId(31L);

        // Kho
        InvWarehouse wh = new InvWarehouse();
        wh.setId(31L);
        wh.setGlCode("GL31");
        when(invWarehouseRepository.findById(31L)).thenReturn(Optional.of(wh));

        // Assignment từ PAMS Inventory
        InvAssignment ass = new InvAssignment();
        ass.setAssignmentId(910L);
        ass.setAssignmentCode("ASS-910");
        ass.setContractID(1001L);
        ResponseData<InvAssignment> rdAss = new ResponseData<>();
        rdAss.setData(ass);
        when(pamsInventoryCommonClient.getInvAssignmentByAssignmentId(eq(910L)))
                .thenReturn(rdAss);

        // PAMS Contract cho qua
        com.smart.warehouse.model.dto.ContractProductDTO cp = new com.smart.warehouse.model.dto.ContractProductDTO();
        ResponseData<com.smart.warehouse.model.dto.ContractProductDTO> rdCp = new ResponseData<>();
        rdCp.setData(cp);
        when(pamsContractClient.getContractProduct(anyLong())).thenReturn(rdCp);

        // Hàng hóa lấy từ PAMS Inventory để chạy nhánh replaceAll/filter/grouping
        InvAssignmentProduct ap1 = new InvAssignmentProduct();
        ap1.setAssetName("Card A");
        ap1.setCommodityTypeCategoryCode(com.smart.receipt.data.model.contanst.GlobalConstant.CODE_AN_PHAM + "001"); // bắt đầu bằng CODE_AN_PHAM
        ap1.setQuantityImported(2L);
        ap1.setUnitPrice(new BigDecimal("10")); // 2 * 10 = 20

        InvAssignmentProduct ap2 = new InvAssignmentProduct();
        ap2.setAssetName("Card A"); // cùng nhóm category code
        ap2.setCommodityTypeCategoryCode(com.smart.receipt.data.model.contanst.GlobalConstant.CODE_AN_PHAM + "001");
        ap2.setQuantityImported(3L);
        ap2.setUnitPrice(new BigDecimal("20")); // 3 * 20 = 60

        ResponseData<java.util.List<InvAssignmentProduct>> rdCommodity = new ResponseData<>();
        rdCommodity.setData(java.util.List.of(ap1, ap2));
        when(keycloakSecurity.getAccessToken(true)).thenReturn("Bearer token");
        when(pamsInventoryCommonClient.getListCommodity(any(), any(), any(), any(),
                anyString(), anyInt(), anyInt()))
                .thenReturn(rdCommodity);

        // Danh mục (có thể để trống để không phụ thuộc breadcrumb); logic vẫn chạy bình thường
        when(invCommodityTypeCategoryRepository.findAll()).thenReturn(java.util.Collections.emptyList());

        // Lưu phiếu để có id → generateCode
        when(invGoodsReceiptNoteRepository.save(any())).thenAnswer(inv -> {
            InvGoodsReceiptNote saved = inv.getArgument(0);
            if (saved.getId() == null) saved.setId(7007L);
            return saved;
        });

        when(assignmentProductRepository.findAllByGoodsReceiptNoteCodeAndDeleted(anyString(),
                eq(com.smart.receipt.data.model.contanst.GlobalConstant.NOT_DELETE)))
                .thenReturn(java.util.Collections.emptyList());

        // Cho phép save clone BBBG
        when(invAssignmentRepository.save(any(InvAssignment.class))).thenAnswer(inv -> inv.getArgument(0));

        // Bắt tham số saveAll cho assignmentProduct
        ArgumentCaptor<java.util.List<InvAssignmentProduct>> apCaptor = ArgumentCaptor.forClass(java.util.List.class);
        when(assignmentProductRepository.saveAll(apCaptor.capture())).thenAnswer(inv -> inv.getArgument(0));

        // Utils
        try (MockedStatic<Utils> mocked = org.mockito.Mockito.mockStatic(Utils.class)) {
            mocked.when(Utils::currentUserId).thenReturn("u-id");
            mocked.when(Utils::getCurrentUserName).thenReturn("tester");

            // when
            var res = goodsReceiptNoteService.create(req, Optional.empty());

            // then
            assertNotNull(res);
            java.util.List<InvAssignmentProduct> saved = apCaptor.getValue();
            // Hai item cùng category → gộp thành 1 record lưu
            assertEquals(1, saved.size(), "Phải gộp theo CommodityTypeCategoryCode");
            InvAssignmentProduct s = saved.getFirst();

            // totalQuantity = 2 + 3 = 5 (đã set trong replaceAll và gộp)
            assertEquals(new BigDecimal("5"), s.getTotalQuantity());
            // totalAmount = 20 + 60 = 80 → setTotalAmount(...).longValue() = 80
            assertEquals(80L, s.getTotalAmount());
            // unitPrice = 80 / 5 = 16 (scale 4 HALF_UP trong code)
            assertEquals(new BigDecimal("16.0000"), s.getUnitPrice());

            // quantityImported = 5 (đã set theo totalQuantity)
            assertEquals(5L, s.getQuantityImported());

            // commodityNameL2 và L1 lấy từ assetName nếu có
            assertEquals("Card A", s.getCommodityNameL2());
            assertEquals("Card A", s.getCommodityNameL1());

            // metadata khác
            assertEquals(910L, s.getAssignmentId());
            assertEquals(com.smart.receipt.data.model.contanst.GlobalConstant.NOT_DELETE, s.getDeleted());
            assertNotNull(s.getGoodsReceiptNoteCode(), "Phải gán mã phiếu nhập kho vào record sản phẩm");
            assertNotNull(s.getCreatedDTG());
            assertNotNull(s.getUpdatedDTG());
            assertEquals("tester", s.getCreatedBy());
            assertEquals("tester", s.getUpdatedBy());
        }
    }

    @Test
    void create_filtersOutNonMatchingCategoryCodes_beforeGrouping() {
        // given
        GoodsReceiptNoteCreateRequest req = new GoodsReceiptNoteCreateRequest();
        req.setAssignmentId(920L);
        req.setCreatorId("creator-filter");
        req.setContractId(1002L);
        req.setWarehouseId(32L);

        InvWarehouse wh = new InvWarehouse();
        wh.setId(32L);
        wh.setGlCode("GL32");
        when(invWarehouseRepository.findById(32L)).thenReturn(Optional.of(wh));

        InvAssignment ass = new InvAssignment();
        ass.setAssignmentId(920L);
        ass.setAssignmentCode("ASS-920");
        ass.setContractID(1002L);
        ResponseData<InvAssignment> rdAss = new ResponseData<>();
        rdAss.setData(ass);
        when(pamsInventoryCommonClient.getInvAssignmentByAssignmentId(eq(920L)))
                .thenReturn(rdAss);

        // Contract
        com.smart.warehouse.model.dto.ContractProductDTO cp = new com.smart.warehouse.model.dto.ContractProductDTO();
        ResponseData<com.smart.warehouse.model.dto.ContractProductDTO> rdCp = new ResponseData<>();
        rdCp.setData(cp);
        when(pamsContractClient.getContractProduct(anyLong())).thenReturn(rdCp);

        // List commodity: 1 hợp lệ (bắt đầu bằng CODE_PHOI_THE), 1 không hợp lệ (không bắt đầu bằng các prefix)
        InvAssignmentProduct ok = new InvAssignmentProduct();
        ok.setAssetName("Phôi thẻ X");
        ok.setCommodityTypeCategoryCode(com.smart.receipt.data.model.contanst.GlobalConstant.CODE_PHOI_THE + "A01");
        ok.setQuantityImported(1L);
        ok.setUnitPrice(new BigDecimal("50"));

        InvAssignmentProduct bad = new InvAssignmentProduct();
        bad.setAssetName("Khác");
        bad.setCommodityTypeCategoryCode("OTHER-CODE"); // sẽ bị filter bỏ

        ResponseData<java.util.List<InvAssignmentProduct>> rdCommodity = new ResponseData<>();
        rdCommodity.setData(java.util.List.of(ok, bad));
        when(keycloakSecurity.getAccessToken(true)).thenReturn("Bearer token");
        when(pamsInventoryCommonClient.getListCommodity(any(), any(), any(), any(),
                anyString(), anyInt(), anyInt()))
                .thenReturn(rdCommodity);

        when(invCommodityTypeCategoryRepository.findAll()).thenReturn(java.util.Collections.emptyList());

        when(invGoodsReceiptNoteRepository.save(any())).thenAnswer(inv -> {
            InvGoodsReceiptNote saved = inv.getArgument(0);
            if (saved.getId() == null) saved.setId(8008L);
            return saved;
        });

        when(assignmentProductRepository.findAllByGoodsReceiptNoteCodeAndDeleted(anyString(),
                eq(com.smart.receipt.data.model.contanst.GlobalConstant.NOT_DELETE)))
                .thenReturn(java.util.Collections.emptyList());
        when(invAssignmentRepository.save(any(InvAssignment.class))).thenAnswer(inv -> inv.getArgument(0));

        ArgumentCaptor<java.util.List<InvAssignmentProduct>> apCaptor = ArgumentCaptor.forClass(java.util.List.class);
        when(assignmentProductRepository.saveAll(apCaptor.capture())).thenAnswer(inv -> inv.getArgument(0));

        try (MockedStatic<Utils> mocked = org.mockito.Mockito.mockStatic(Utils.class)) {
            mocked.when(Utils::currentUserId).thenReturn("u-id");
            mocked.when(Utils::getCurrentUserName).thenReturn("tester");

            // when
            var res = goodsReceiptNoteService.create(req, Optional.empty());

            // then
            assertNotNull(res);
            java.util.List<InvAssignmentProduct> saved = apCaptor.getValue();

            // Chỉ 1 bản ghi hợp lệ được lưu (item "OTHER-CODE" bị loại)
            assertEquals(1, saved.size());
            assertEquals("Phôi thẻ X", saved.getFirst().getCommodityNameL2());
            assertEquals(new BigDecimal("1"), saved.getFirst().getTotalQuantity());
            assertEquals(50L, saved.getFirst().getTotalAmount());
            assertEquals(new BigDecimal("50.0000"), saved.getFirst().getUnitPrice());
        }
    }

}