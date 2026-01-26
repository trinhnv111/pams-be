package vn.com.mbbank.template.ms.report.service;

import com.smart.constants.Constant;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.report.entity.RpCommodityTypeCategory;
import com.smart.report.entity.RpWarehouse;
import com.smart.report.model.request.*;
import com.smart.report.model.response.*;
import com.smart.report.repository.*;
import com.smart.report.repository.custom.RpInventoryRepositoryCustom;
import com.smart.report.repository.custom.RpWarehouseRepositoryCustom;
import com.smart.report.service.impl.ReportServiceImpl;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReportServiceTest {

    @Mock
    private RpWarehouseRepository rpWarehouseRepository;

    @Mock
    private RpCommodityTypeCategoryRepository commodityTypeCategoryRepository;

    @Mock
    private RpReturnReceiptRepository rpReturnReceiptRepository;

    @Mock
    RpInventoryRepositoryCustom rpInventoryRepositoryCustom;

    @Mock
    RpPublicationDetailsRepository rpPublicationDetailsRepository;
    @Mock
    RpDcTransferDetailRepository rpDcTransferDetailRepository;
    @Mock
    RpTransferOrderRepository transferOrderRepository;
    @Mock
    private RpInventoryRepository rpInventoryRepository;
    @Mock
    RpWarehouseRepositoryCustom rpWarehouseRepositoryCustom;

    @Mock
    RpAssignmentProductRepository assignmentProductRepository;


    @Mock
    private ClassPathResource mockResource;

    @InjectMocks
    private ReportServiceImpl reportService;

    @BeforeEach
    void setUp() throws IOException {

        MockitoAnnotations.openMocks(this);
        Workbook workbook = new XSSFWorkbook();
        workbook.createSheet("Mau_Tong_Hop_1_VHST");
        workbook.createSheet("Mau_Tong_Hop_2_VHST");
        workbook.createSheet("BC_TH_NXT_in_the_chon_phoi");
        workbook.createSheet("BC_phoi_ton_in_the_chon_phoi");
        workbook.createSheet("BC_Xuat_In_Phan_Tan");

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        when(mockResource.getContentAsByteArray()).thenReturn(outputStream.toByteArray());
    }

    @Test
    void testFindReportCommonItem() {
        RpWarehouse warehouse1 = mock(RpWarehouse.class);
        when(warehouse1.getWarehouseId()).thenReturn(1);
        when(warehouse1.getCode()).thenReturn("WH001");
        when(warehouse1.getName()).thenReturn("Warehouse 1");

        RpWarehouse warehouse2 = mock(RpWarehouse.class);
        when(warehouse2.getWarehouseId()).thenReturn(2);
        when(warehouse2.getCode()).thenReturn("WH002");
        when(warehouse2.getName()).thenReturn("Warehouse 2");

        when(rpWarehouseRepository.findAllByDeleted(Constant.NO_DELETE))
                .thenReturn(Arrays.asList(warehouse1, warehouse2));

        RpCommodityTypeCategory commodity1 = mock(RpCommodityTypeCategory.class);
        when(commodity1.getId()).thenReturn(1);
        when(commodity1.getCode()).thenReturn("CT001");
        when(commodity1.getName()).thenReturn("Commodity 1");

        RpCommodityTypeCategory commodity2 = mock(RpCommodityTypeCategory.class);
        when(commodity2.getId()).thenReturn(2);
        when(commodity2.getCode()).thenReturn("CT002");
        when(commodity2.getName()).thenReturn("Commodity 2");

        when(commodityTypeCategoryRepository.findAllByDeleted(Constant.NO_DELETE))
                .thenReturn(Arrays.asList(commodity1, commodity2));

        ReportCommonResponse response = reportService.findReportCommonItem();

        assertNotNull(response);
        assertEquals(2, response.getWarehouses().size());
        assertEquals(2, response.getCommodityTypes().size());

        ReportCommonResponse.WarehouseResponse warehouseResponse1 = response.getWarehouses().get(0);
        assertEquals(1, warehouseResponse1.getWarehouseId());
        assertEquals("WH001", warehouseResponse1.getWarehouseCode());
        assertEquals("Warehouse 1", warehouseResponse1.getWarehouseName());

        ReportCommonResponse.CommodityTypeResponse commodityResponse1 = response.getCommodityTypes().get(0);
        assertEquals(1, commodityResponse1.getCommodityTypeCategoryId());
        assertEquals("CT001", commodityResponse1.getCommodityTypeCode());
        assertEquals("Commodity 1", commodityResponse1.getCommodityTypeName());

        verify(rpWarehouseRepository, times(1)).findAllByDeleted(Constant.NO_DELETE);
        verify(commodityTypeCategoryRepository, times(1)).findAllByDeleted(Constant.NO_DELETE);
    }


    @Test
    void testReportReturn() throws IOException {
        ReportRequest request = new ReportRequest();
        request.setWarehouseId(1);
        request.setStartDate("2025-01-01");
        request.setEndDate("2025-01-31");

        RpWarehouse warehouse = mock(RpWarehouse.class);

        when(rpWarehouseRepository.findById(1)).thenReturn(java.util.Optional.of(warehouse));

        IReportReturnResponse response1 = mock(IReportReturnResponse.class);


        List<IReportReturnResponse> responses = List.of(response1);
        when(rpReturnReceiptRepository.returnReceiptReport(1, null, "2025-01-01", "2025-01-31")).thenReturn(responses);

        when(mockResource.getContentAsByteArray()).thenReturn(new byte[0]);

        byte[] result = reportService.reportReturn(request);

        assertNotNull(result);

    }

    @Test
    void testInventoryReport() throws IOException {
        ReportRequest request = new ReportRequest();
        request.setWarehouseId(1);

        IInventoryReportResponse response1 = mock(IInventoryReportResponse.class);
        when(response1.getTotalQuantity()).thenReturn(100.0);

        List<IInventoryReportResponse> responses = List.of(response1);
        when(commodityTypeCategoryRepository.inventoryReport(1)).thenReturn(responses);

        when(mockResource.getContentAsByteArray()).thenReturn(new byte[0]);

        byte[] result = reportService.inventoryReport(request);

        assertNotNull(result);
        verify(commodityTypeCategoryRepository, times(1)).inventoryReport(1);
    }

    @Test
    void testWarehouseInventoryReport() throws IOException {
        ReportRequest request = new ReportRequest();
        request.setWarehouseId(1);
        request.setEndDate("2025-01-31");

        RpWarehouse warehouse = mock(RpWarehouse.class);

        when(rpWarehouseRepository.findById(1)).thenReturn(java.util.Optional.of(warehouse));

        IWarehouseInventoryReport response1 = mock(IWarehouseInventoryReport.class);
        when(response1.getCommodityCodeL1()).thenReturn("51ABC");

        List<IWarehouseInventoryReport> responses = List.of(response1);
        when(rpInventoryRepository.warehouseInventoryReport(1, null, "2025-01-31")).thenReturn(responses);

        when(mockResource.getContentAsByteArray()).thenReturn(new byte[0]);

        byte[] result = reportService.warehouseInventoryReport(request);

        assertNotNull(result);

    }

    @Test
    void testHOReport() throws IOException {
        ReportRequest request = new ReportRequest();
        request.setWarehouseIds(List.of(1));
        request.setEndDate("2025-01-31");

        RpWarehouse warehouse = mock(RpWarehouse.class);

        when(rpWarehouseRepository.findAllById(List.of(1))).thenReturn(List.of(warehouse));

        IHoReportResponse response = mock(IHoReportResponse.class);

        when(response.getInvQuantity()).thenReturn(10);
        when(rpInventoryRepository.HOReport(List.of(1), "2025-01-31")).thenReturn(List.of(response));

        when(mockResource.getContentAsByteArray()).thenReturn(new byte[0]);

        byte[] result = reportService.HOReport(request);

        assertNotNull(result);

    }

    @Test
    void testWarehouseReceiveReport() throws IOException {
        ReportRequest request = new ReportRequest();
        request.setWarehouseId(1);
        request.setStartDate("2025-01-01");
        request.setEndDate("2025-01-31");

        RpWarehouse warehouse = mock(RpWarehouse.class);
        when(rpWarehouseRepository.findById(1)).thenReturn(Optional.of(warehouse));

        // Mock response với timestamp hợp lệ
        IWarehouseReceiveReportResponse mockResponse = mock(IWarehouseReceiveReportResponse.class);
        when(mockResponse.getGoodReceiptNoteUpdatedDTG()).thenReturn("2025-01-15 10:30:45.123");
        when(mockResponse.getCommodityCode1()).thenReturn("CODE1");
        when(mockResponse.getCommodityName1()).thenReturn("Name1");
        when(mockResponse.getCommodityCode2()).thenReturn("CODE2");
        when(mockResponse.getCommodityName2()).thenReturn("Name2");
        when(mockResponse.getGoodReceiptNoteCode()).thenReturn("GRN001");
        when(mockResponse.getCategoryUnit()).thenReturn("PCS");
        when(mockResponse.getUnitPriceReceived()).thenReturn("100.00");
        when(mockResponse.getQuantityReceived()).thenReturn("50");

        when(assignmentProductRepository.reportExportWareHouse(1, null, "2025-01-01", "2025-01-31"))
                .thenReturn(List.of(mockResponse));
        when(mockResource.getContentAsByteArray()).thenReturn(new byte[0]);

        byte[] result = reportService.warehouseReceiveReport(request);
        assertNotNull(result);
    }

    @Test
    void testMaterialExportReport() throws IOException {
        ReportRequest request = new ReportRequest();
        request.setWarehouseId(1);
        request.setStartDate("2025-01-01");
        request.setEndDate("2025-01-31");
        RpWarehouse warehouse = mock(RpWarehouse.class);
        when(rpWarehouseRepository.findById(1)).thenReturn(java.util.Optional.of(warehouse));
        when(transferOrderRepository.reportMaterialTransfer(1, null, "2025-01-01", "2025-01-31"))
                .thenReturn(List.of(mock(IMaterialExportReport.class)));
        when(mockResource.getContentAsByteArray()).thenReturn(new byte[0]);
        byte[] result = reportService.materialExportReport(request);
        assertNotNull(result);
    }


    @Test
    void testExportReportDay() throws IOException {
        String startTime = "01/01/2025";
        String endTime = "31/01/2025";
        List<Long> warehouseIds = List.of(1L);

//        when(rpPublicationDetailsRepository.getListPublicationDetailReportDay(anyString(), anyString(), anyList()))
//                .thenReturn(List.of(mock(IExportReportDay.class)));

        IExportReportDay2 reportDay2Mock = mock(IExportReportDay2.class);
        when(reportDay2Mock.getSumTotalAmount()).thenReturn(BigDecimal.TEN);
        when(rpPublicationDetailsRepository.getListReportDay2(anyString(), anyString(), anyList()))
                .thenReturn(List.of(reportDay2Mock));

        when(mockResource.getContentAsByteArray()).thenReturn(new byte[0]);

        List<Map<String, Object>> result = reportService.exportReportDay(startTime, endTime, warehouseIds);

        assertEquals(2, result.size());
    }

    @Test
    void testExportReportMonth() throws IOException {
        Long warehouseId = 1L;
        String month = "2025-01";

        DataTotalInventoryByMonth cardRegular = mock(DataTotalInventoryByMonth.class);
        when(cardRegular.getCardLine()).thenReturn(GlobalConstant.COMMON_CODE_THE_THUONG);
        DataTotalInventoryByMonth cardHi = mock(DataTotalInventoryByMonth.class);
        when(cardHi.getCardLine()).thenReturn(GlobalConstant.COMMON_CODE_THE_Hi);
        when(cardHi.getCardIssuer()).thenReturn(GlobalConstant.COMMON_CODE_CARD_ISSUER_1);
        when(rpInventoryRepositoryCustom.getDataTotalCardRegularAndCardHi(warehouseId, month))
                .thenReturn(List.of(cardRegular, cardHi));
        when(rpInventoryRepositoryCustom.getDataTotalCardBlank(warehouseId, month,
                new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),
                new ArrayList<>(),new ArrayList<>()))
                .thenReturn(List.of(mock(DataTotalInventoryByMonth.class)));
        when(mockResource.getContentAsByteArray()).thenReturn(new byte[0]);

        byte[] result = reportService.exportReportMonth(warehouseId, month);

        assertNotNull(result);
    }

    @Test
    void testExportInventoryPrint() throws IOException {
        List<Long> warehouseIds = List.of(1L);
        String dateTo = "2025-01-31";
        List<String> codeThe = new ArrayList<>();

        when(rpInventoryRepository.getListReportInventoryPrint(warehouseIds, dateTo, codeThe))
                .thenReturn(List.of(mock(IReportInventoryPrint.class)));
        when(mockResource.getContentAsByteArray()).thenReturn(new byte[0]);

        byte[] result = reportService.exportInventoryPrint(warehouseIds, dateTo);

        assertNotNull(result);
    }

    @Test
    void testFindAllWarehouse() {
        RpWarehouseSearchRequest request = new RpWarehouseSearchRequest();
        request.setName("Test Warehouse");
        Pageable pageable = PageRequest.of(0, 10);
        Page<RpWarehouseResponse> page = new PageImpl<>(List.of(new RpWarehouseResponse()));
        when(rpWarehouseRepositoryCustom.findAllWarehouse(request)).thenReturn(page);

        Page<RpWarehouseResponse> result = reportService.findAllWarehouse(request);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testFindAllInventoryInWarehouse() {
        RpInventorySearchRequest request = new RpInventorySearchRequest();
        request.setCommodityNameL2("Test Commodity");
        Pageable pageable = PageRequest.of(0, 10);
        Page<RpInventoryResponse> page = new PageImpl<>(List.of(new RpInventoryResponse()));
        when(rpInventoryRepositoryCustom.findAllInventoryInWarehouse(request)).thenReturn(page);

        Page<RpInventoryResponse> result = reportService.findAllInventoryInWarehouse(request);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testExportReportInventoryAccounting() throws IOException {
        InventoryAccountingRequest request = new InventoryAccountingRequest();
        request.setEndDate(LocalDate.of(2025, 1, 31));
        CommodityTypeCategoryInWarehouse warehouseInfo = new CommodityTypeCategoryInWarehouse();
        warehouseInfo.setWarehouseId(1);
        warehouseInfo.setCommodityTypeCategoryIds(List.of(1));
        request.setCommodityTypeCategoryInWarehouse(List.of(warehouseInfo));

        RpWarehouse warehouse = mock(RpWarehouse.class);
        when(warehouse.getName()).thenReturn("Test Warehouse");
        when(warehouse.getCode()).thenReturn("WH001");
        when(rpWarehouseRepository.findById(1)).thenReturn(Optional.of(warehouse));
        when(rpInventoryRepository.getInventoryAccountingReport(anySet(), anySet(), any()))
                .thenReturn(List.of(mock(IReportInventoryAccounting.class)));
        when(mockResource.getContentAsByteArray()).thenReturn(new byte[0]);

        byte[] result = reportService.exportReportInventoryAccounting(request);

        assertNotNull(result);
    }

    @Test
    void testInventoryWorkpieceReport() throws IOException {
        ReportRequest request = new ReportRequest();
        request.setCommodityTypeCategoryId(1);
        request.setWarehouseIds(List.of(1));
        request.setEndDate("2025-01-31");

        RpCommodityTypeCategory commodityType = mock(RpCommodityTypeCategory.class);
        when(commodityType.getCode()).thenReturn("COM001");
        when(commodityType.getName()).thenReturn("Test Commodity");
        when(commodityTypeCategoryRepository.findById(1)).thenReturn(Optional.of(commodityType));
        when(rpWarehouseRepository.findAllById(List.of(1))).thenReturn(List.of(mock(RpWarehouse.class)));
        when(rpWarehouseRepository.reportWorkpiece(List.of(1), 1, "2025-01-31"))
                .thenReturn(List.of(mock(IReportWorkpieceResponse.class)));
        when(mockResource.getContentAsByteArray()).thenReturn(new byte[0]);

        byte[] result = reportService.inventoryWorkpieceReport(request);

        assertNotNull(result);
    }

    @Test
    void exportReportYear_WithEmptyData_ReturnsValidFile() throws IOException {
        when(rpInventoryRepositoryCustom.getDataMauTongHop1TheoNam(anyLong(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        when(rpInventoryRepositoryCustom.getDataMauTongHop2TheoNam(anyLong(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        when(rpDcTransferDetailRepository.getBCTHNXTReport(anyString(), anyString(), anyInt(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        when(rpInventoryRepositoryCustom.getDataBaoCaoXuatInThePhanTan(anyLong(), anyString(), anyString(), anyString(), anyString(),
                new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>()))
                .thenReturn(Collections.emptyList());
        when(mockResource.getContentAsByteArray()).thenReturn(new byte[]{1, 2, 3});

        byte[] result = reportService.exportReportYear(1L, "01/01/2023", "31/12/2023", "GROUP1", "CODE1");

        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    void exportReportYear_WithSheet4Data_ProperlyFillsCells() throws IOException {
        BCTHNXTReport testData = mock(BCTHNXTReport.class);
        when(testData.getBeginningInventory()).thenReturn(100L);
        when(testData.getQuantityInStock()).thenReturn(50L);
        when(testData.getQuantityPrintedSuccessfully()).thenReturn(30L);
        when(testData.getQuantityWithErrors()).thenReturn(5L);
        when(testData.getRemainingInventory()).thenReturn(115L);

        when(rpInventoryRepositoryCustom.getDataMauTongHop1TheoNam(anyLong(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        when(rpInventoryRepositoryCustom.getDataMauTongHop2TheoNam(anyLong(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        when(rpDcTransferDetailRepository.getBCTHNXTReport(anyString(), anyString(), anyInt(), anyString(), anyString()))
                .thenReturn(new ArrayList<>(Collections.singletonList(testData)));
        when(rpInventoryRepositoryCustom.getDataBaoCaoXuatInThePhanTan(anyLong(), anyString(), anyString(), anyString(), anyString(),
                new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>()))
                .thenReturn(Collections.emptyList());
        when(mockResource.getContentAsByteArray()).thenReturn(new byte[]{1, 2, 3});

        byte[] result = reportService.exportReportYear(1L, "01/01/2023", "31/12/2023", "GROUP1", "CODE1");

        assertNotNull(result);
        assertTrue(result.length > 0);

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(result))) {
            Sheet sheet4 = workbook.getSheet("BC_TH_NXT_in_the_chon_phoi");
            assertNotNull(sheet4);
            Row headerRow = sheet4.getRow(2);
            assertNotNull(headerRow);
            Row dataRow = sheet4.getRow(5);
            assertNotNull(dataRow);
            Row totalRow = sheet4.getRow(6);
            assertNotNull(totalRow);

            Sheet sheet5 = workbook.getSheet("BC_phoi_ton_in_the_chon_phoi");
            assertNotNull(sheet5);
            headerRow = sheet5.getRow(2);
            assertNotNull(headerRow);
            assertTrue(headerRow.getCell(0).getStringCellValue().contains("Ngày báo cáo"));
            dataRow = sheet5.getRow(5);
            assertNotNull(dataRow);
            totalRow = sheet5.getRow(6);
            assertNotNull(totalRow);
        }
    }

    @Test
    void exportReportYear_WithSheet1Data_ProperlyFillsCells() throws IOException {
        DataMauTongHop1TheoNam testData = new DataMauTongHop1TheoNam();
        testData.setCode("TEST001");
        testData.setName("Test Product");
        testData.setCardGroup("GROUP1");
        testData.setCardIssuer("ISSUER1");
        testData.setMaterial("PVC");
        testData.setSoLuongTCThang1(100L);
        testData.setSoLuongLoiThang1(5L);
        testData.setSlTonKhoNamCu(1000L);

        when(rpInventoryRepositoryCustom.getDataMauTongHop1TheoNam(anyLong(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(new ArrayList<>(Collections.singletonList(testData)));
        when(rpInventoryRepositoryCustom.getDataMauTongHop2TheoNam(anyLong(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        when(rpDcTransferDetailRepository.getBCTHNXTReport(anyString(), anyString(), anyInt(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        when(rpInventoryRepositoryCustom.getDataBaoCaoXuatInThePhanTan(anyLong(), anyString(), anyString(), anyString(), anyString(),
                new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>()))
                .thenReturn(Collections.emptyList());
        when(mockResource.getContentAsByteArray()).thenReturn(new byte[]{1, 2, 3});

        byte[] result = reportService.exportReportYear(1L, "01/01/2023", "31/12/2023", "GROUP1", "CODE1");

        assertNotNull(result);

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(result))) {
            Sheet sheet1 = workbook.getSheet("Mau_Tong_Hop_1_VHST");
            assertNotNull(sheet1);

            Row dataRow = sheet1.getRow(8);
            assertNotNull(dataRow);

            Row totalRow = sheet1.getRow(9);
            assertNotNull(totalRow);

        }
    }

    @Test
    void exportReportYear_WithSheet2Data_ProperlyFillsMonthlyData() throws IOException {
        DataMauTongHop2TheoNam testData = new DataMauTongHop2TheoNam();
        testData.setMonth("01");
        testData.setPhoiThuongInMB(50L);
        testData.setInPhanTanMB(30L);

        when(rpInventoryRepositoryCustom.getDataMauTongHop1TheoNam(anyLong(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        when(rpInventoryRepositoryCustom.getDataMauTongHop2TheoNam(anyLong(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(new ArrayList<>(Collections.singletonList(testData)));
        when(rpDcTransferDetailRepository.getBCTHNXTReport(anyString(), anyString(), anyInt(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        when(rpInventoryRepositoryCustom.getDataBaoCaoXuatInThePhanTan(anyLong(), anyString(), anyString(), anyString(), anyString(),
                new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>()))
                .thenReturn(Collections.emptyList());
        when(mockResource.getContentAsByteArray()).thenReturn(new byte[]{1, 2, 3});

        byte[] result = reportService.exportReportYear(1L, "01/01/2023", "31/12/2023", "GROUP1", "CODE1");

        assertNotNull(result);

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(result))) {
            Sheet sheet2 = workbook.getSheet("Mau_Tong_Hop_2_VHST");
            assertNotNull(sheet2);

            Row totalRow = sheet2.getRow(9);
            assertNotNull(totalRow);

            Row januaryRow = sheet2.getRow(10);
            assertNotNull(januaryRow);

        }
    }


    @Test
    void exportReportYear_WithSheet6Data_ProperlyFillsCells() throws IOException {
        DataBaoCaoXuatInThePhanTan testData = new DataBaoCaoXuatInThePhanTan();
        testData.setNgayThangXuatKho("01/01/2023");
        testData.setMaHangHoa("ITEM001");
        testData.setTenHangHoa("Item Name");
        testData.setMaCN("CN001");
        testData.setTenCN("Branch1");
        testData.setActivePlus(200L);
        testData.setVisaMDY(150L);

        when(rpInventoryRepositoryCustom.getDataMauTongHop1TheoNam(anyLong(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        when(rpInventoryRepositoryCustom.getDataMauTongHop2TheoNam(anyLong(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        when(rpDcTransferDetailRepository.getBCTHNXTReport(anyString(), anyString(), anyInt(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        when(rpInventoryRepositoryCustom.getDataBaoCaoXuatInThePhanTan(anyLong(), anyString(), anyString(), anyString(), anyString(),
                new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),new ArrayList<>()))
                .thenReturn(new ArrayList<>(Collections.singletonList(testData)));
        when(mockResource.getContentAsByteArray()).thenReturn(new byte[]{1, 2, 3});

        byte[] result = reportService.exportReportYear(1L, "01/01/2023", "31/12/2023", "GROUP1", "CODE1");

        assertNotNull(result);

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(result))) {
            Sheet sheet6 = workbook.getSheet("BC_Xuat_In_Phan_Tan");
            assertNotNull(sheet6);

            Row dataRow = sheet6.getRow(9);
            assertNotNull(dataRow);

            Row totalRow = sheet6.getRow(10);
            assertNotNull(totalRow);

        }
    }

    @Test
    void exportCardErrorPrint_WithData_ProperlyFillsCells() throws IOException {
        IExportCardErrorPrint data = mock(IExportCardErrorPrint.class);
        when(data.getWarehouseCode()).thenReturn("WH001");
        when(data.getWarehouseName()).thenReturn("Warehouse 1");
        when(data.getCommodityCodeL2()).thenReturn("CODE001");
        when(data.getCommodityNameL2()).thenReturn("Card Product");
        when(data.getDefectiveMaterial()).thenReturn(10);
        when(data.getDamagedPrint()).thenReturn(5);
        when(data.getTestLiveUatMaterial()).thenReturn(3);
        when(data.getDamagedDuringPackaging()).thenReturn(2);
        when(data.getDesignChanges()).thenReturn(1);
        when(data.getOthers()).thenReturn(4);
        when(data.getTotal()).thenReturn(25);

        when(rpPublicationDetailsRepository.getReportCardErrorPrint(anyList(), anyString(), anyString()))
                .thenReturn(List.of(data));
        when(mockResource.getContentAsByteArray()).thenReturn(new byte[]{1, 2, 3});

        byte[] result = reportService.exportCardErrorPrint(List.of(1L), "01/01/2023", "31/01/2023");

        assertNotNull(result);
        assertTrue(result.length > 0);

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(result))) {
            Sheet sheet = workbook.getSheet("Bảng kê phôi ấn phẩm lỗi hỏng");
            assertNotNull(sheet);

            Row headerRow = sheet.getRow(5);
            assertNotNull(headerRow);
            assertEquals("Từ ngày 01/01/2023 đến ngày 31/01/2023", headerRow.getCell(0).getStringCellValue());

            Row dataRow = sheet.getRow(8);
            assertNotNull(dataRow);

            Row totalRow = sheet.getRow(9);
            assertNotNull(totalRow);

        }
    }

    @Test
    void setCellFontSize_ShouldSetFontSizeForCell() throws IOException {
        // Given
        XWPFDocument document = new XWPFDocument();
        XWPFTable table = document.createTable();
        XWPFTableRow row = table.createRow();
        XWPFTableCell cell = row.createCell();

        int fontSize = 14;

        // When
        ReportServiceImpl.setCellFontSize(cell, fontSize);

        // Then
        XWPFParagraph paragraph = cell.getParagraphArray(0);
        assertNotNull(paragraph);

        List<XWPFRun> runs = paragraph.getRuns();
        assertFalse(runs.isEmpty());

        XWPFRun run = runs.get(0);
        assertEquals(fontSize, run.getFontSize());

        document.close();
    }

    @Test
    void setCellFontSize_WithNullParagraph_ShouldCreateNewParagraph() throws IOException {
        // Given
        XWPFDocument document = new XWPFDocument();
        XWPFTable table = document.createTable();
        XWPFTableRow row = table.createRow();
        XWPFTableCell cell = row.createCell();

        // Xóa paragraph hiện có để test trường hợp paragraph null
        cell.removeParagraph(0);

        int fontSize = 12;

        // When
        ReportServiceImpl.setCellFontSize(cell, fontSize);

        // Then
        XWPFParagraph paragraph = cell.getParagraphArray(0);
        assertNotNull(paragraph); // Paragraph mới phải được tạo

        List<XWPFRun> runs = paragraph.getRuns();
        assertFalse(runs.isEmpty());

        XWPFRun run = runs.get(0);
        assertEquals(fontSize, run.getFontSize());

        document.close();
    }

    @Test
    void convertDocumentToByteArray_ShouldConvertDocumentToByteArray() throws IOException {
        // Given
        XWPFDocument document = new XWPFDocument();
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText("Test document content");

        // When
        byte[] result = ReportServiceImpl.convertDocumentToByteArray(document);

        // Then
        assertNotNull(result);
        assertTrue(result.length > 0);

        // Verify the byte array can be read back as a document
        try (XWPFDocument newDocument = new XWPFDocument(new ByteArrayInputStream(result))) {
            assertNotNull(newDocument);
        }

        document.close();
    }

    @Test
    void isValidFormat_WithValidFormat_ShouldReturnTrue() throws Exception {
        // Given
        String format = "dd/MM/yyyy";
        String value = "15/10/2025";

        // When - Use Reflection to access private method
        Method method = ReportServiceImpl.class.getDeclaredMethod("isValidFormat", String.class, String.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(null, format, value);

        // Then
        assertTrue(result);
    }

    @Test
    void isValidFormat_WithInvalidFormat_ShouldReturnFalse() throws Exception {
        // Given
        String format = "dd/MM/yyyy";
        String value = "2025-10-15"; // Wrong format

        // When - Use Reflection to access private method
        Method method = ReportServiceImpl.class.getDeclaredMethod("isValidFormat", String.class, String.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(null, format, value);

        // Then
        assertFalse(result);
    }

    @Test
    void isValidFormat_WithInvalidDate_ShouldReturnFalse() throws Exception {
        // Given
        String format = "dd/MM/yyyy";
        String value = "32/10/2025"; // Invalid day

        // When - Use Reflection to access private method
        Method method = ReportServiceImpl.class.getDeclaredMethod("isValidFormat", String.class, String.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(null, format, value);

        // Then
        assertFalse(result);
    }
}