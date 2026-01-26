package com.smart.report.service.impl;

import com.smart.client.utils.Const;
import com.smart.client.utils.DateUtils;
import org.apache.poi.ss.util.CellReference;
import com.smart.report.model.response.*;
import com.smart.common.rest_client.PamsInventoryCommonClient;
import com.smart.disposal_usage.model.entity.DisposalCommodityTypeCategory;
import com.smart.disposal_usage.repository.DisposalCommodityTypeCategoryRepository;
import com.smart.disposal_usage.repository.NativeQueryRepository;
import com.smart.manage_warehouse.model.dto.CatCommodityTypeCategoryAPI;
import com.smart.manage_warehouse.model.request.CatCommodityTypeCategorySearchRequest;
import com.smart.transfer.model.dto.DcTransferDetailsV2DTO;
import com.smart.transfer.repository.DcTransferDetailRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.RegionUtil;
import org.apache.poi.xssf.usermodel.*;
import org.apache.poi.xwpf.usermodel.*;
import jakarta.validation.constraints.NotNull;
import org.slf4j.MDC;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.constants.Constant;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.constant.MessageConstant;
import com.smart.report.entity.RpWarehouse;
import com.smart.report.model.request.*;
import com.smart.report.repository.*;
import com.smart.report.repository.custom.RpInventoryRepositoryCustom;
import com.smart.report.repository.custom.RpWarehouseRepositoryCustom;
import com.smart.report.service.ReportService;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReportServiceImpl implements ReportService {

    final RpWarehouseRepository rpWarehouseRepository;
    final RpCommodityTypeCategoryRepository commodityTypeCategoryRepository;
    final RpReturnReceiptRepository rpReturnReceiptRepository;
    final RpInventoryRepository rpInventoryRepository;
    final RpAssignmentProductRepository assignmentProductRepository;
    final RpTransferOrderRepository transferOrderRepository;
    final RpPublicationDetailsRepository rpPublicationDetailsRepository;
    final RpWarehouseRepositoryCustom rpWarehouseRepositoryCustom;
    final RpInventoryRepositoryCustom rpInventoryRepositoryCustom;
    final RpDcTransferDetailRepository rpDcTransferDetailRepository;
    final DcTransferDetailRepository dcTransferDetailRepository;
    final DisposalCommodityTypeCategoryRepository disposalCommodityTypeCategoryRepository;
    private final PamsInventoryCommonClient pamsInventoryCommonClient;
    private final NativeQueryRepository nativeQueryRepository;

    @NotNull
    private static CellStyle normalCellStyle(Workbook workbook) {
        CellStyle cellStyle = workbook.createCellStyle();

        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setWrapText(true);

        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 12);
        font.setFontName("Times New Roman");
        cellStyle.setFont(font);
        return cellStyle;
    }

    @NotNull
    private static CellStyle noBoderCellStyle(Workbook workbook) {
        CellStyle cellStyle = workbook.createCellStyle();

        cellStyle.setWrapText(true);

        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 12);
        font.setFontName("Times New Roman");
        cellStyle.setFont(font);
        return cellStyle;
    }

    @NotNull
    private static CellStyle normalCellStyle(Workbook workbook, HorizontalAlignment alignment, Integer setFormat) {
        CellStyle cellStyle = workbook.createCellStyle();

        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setAlignment(alignment);
        cellStyle.setWrapText(true);

        DataFormat format = workbook.createDataFormat();
        if (setFormat != null) {
            if (setFormat == 2) {
                cellStyle.setDataFormat(format.getFormat("#,##0"));
            }
            if (setFormat == 1) {
                cellStyle.setDataFormat(format.getFormat("#,##"));

            }
        }


        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 12);
        font.setFontName("Times New Roman");
        cellStyle.setFont(font);
        return cellStyle;
    }


    @NotNull
    private static CellStyle normalCellStyle(Workbook workbook, HorizontalAlignment alignment) {
        CellStyle cellStyle = workbook.createCellStyle();

        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setAlignment(alignment);
        cellStyle.setWrapText(true);



        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 12);
        font.setFontName("Times New Roman");
        cellStyle.setFont(font);
        return cellStyle;
    }

    @NotNull
    private static CellStyle getQuantityStyle(Sheet sheet, Workbook workbook) {
        CellStyle quantityStyle = sheet.getWorkbook().createCellStyle();
        DataFormat format = sheet.getWorkbook().createDataFormat();
        quantityStyle.setDataFormat(format.getFormat("#,##0")); // Chỉ số nguyên
        quantityStyle.setBorderTop(BorderStyle.THIN);
        quantityStyle.setBorderBottom(BorderStyle.THIN);
        quantityStyle.setBorderLeft(BorderStyle.THIN);
        quantityStyle.setBorderRight(BorderStyle.THIN);
        quantityStyle.setWrapText(true);

        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 12);
        font.setFontName("Times New Roman");
        quantityStyle.setFont(font);
        return quantityStyle;
    }

    @NotNull
    private static CellStyle getNumberStyle (Sheet sheet, Workbook workbook) {
        CellStyle numberStyle = sheet.getWorkbook().createCellStyle();
        DataFormat format = sheet.getWorkbook().createDataFormat();
        numberStyle.setDataFormat(format.getFormat("#,##0.00"));
        numberStyle.setBorderTop(BorderStyle.THIN);
        numberStyle.setBorderBottom(BorderStyle.THIN);
        numberStyle.setBorderLeft(BorderStyle.THIN);
        numberStyle.setBorderRight(BorderStyle.THIN);
        numberStyle.setWrapText(true);

        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 12);
        font.setFontName("Times New Roman");
        numberStyle.setFont(font);
        return numberStyle;
    }

    private static CellStyle sumCellStyle(Workbook workbook, HorizontalAlignment alignment, Integer setFormat) {
        CellStyle cellStyleSum = workbook.createCellStyle();
        cellStyleSum.setBorderTop(BorderStyle.THIN);
        cellStyleSum.setBorderBottom(BorderStyle.THIN);
        cellStyleSum.setBorderLeft(BorderStyle.THIN);
        cellStyleSum.setBorderRight(BorderStyle.THIN);
        cellStyleSum.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
        cellStyleSum.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        cellStyleSum.setAlignment(alignment);
        cellStyleSum.setVerticalAlignment(VerticalAlignment.CENTER);

        DataFormat format = workbook.createDataFormat();
        if (setFormat != null) {
            if (setFormat == 2) {
                cellStyleSum.setDataFormat(format.getFormat("#,##0"));
            }
            if (setFormat == 1) {
                cellStyleSum.setDataFormat(format.getFormat("#,##"));

            }
        }

        Font fontSum = workbook.createFont();
        fontSum.setBold(true);
        fontSum.setFontHeightInPoints((short) 12);
        fontSum.setFontName("Times New Roman");
        fontSum.setColor(IndexedColors.BLACK.getIndex()); // Màu chữ trắng
        cellStyleSum.setFont(fontSum);
        return cellStyleSum;
    }


    private static CellStyle sumCellStyle(Workbook workbook) {
        CellStyle cellStyleSum = workbook.createCellStyle();
        cellStyleSum.setBorderTop(BorderStyle.THIN);
        cellStyleSum.setBorderBottom(BorderStyle.THIN);
        cellStyleSum.setBorderLeft(BorderStyle.THIN);
        cellStyleSum.setBorderRight(BorderStyle.THIN);
        cellStyleSum.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
        cellStyleSum.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        cellStyleSum.setAlignment(HorizontalAlignment.CENTER);
        cellStyleSum.setVerticalAlignment(VerticalAlignment.CENTER);

        Font fontSum = workbook.createFont();
        fontSum.setBold(true);
        fontSum.setFontHeightInPoints((short) 12);
        fontSum.setFontName("Times New Roman");
        fontSum.setColor(IndexedColors.BLACK.getIndex()); // Màu chữ trắng
        cellStyleSum.setFont(fontSum);
        return cellStyleSum;
    }

    private static CellStyle sumCellStyle(Workbook workbook, HorizontalAlignment alignment) {
        CellStyle cellStyleSum = workbook.createCellStyle();
        cellStyleSum.setBorderTop(BorderStyle.THIN);
        cellStyleSum.setBorderBottom(BorderStyle.THIN);
        cellStyleSum.setBorderLeft(BorderStyle.THIN);
        cellStyleSum.setBorderRight(BorderStyle.THIN);
        cellStyleSum.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
        cellStyleSum.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        cellStyleSum.setAlignment(alignment);
        cellStyleSum.setVerticalAlignment(VerticalAlignment.CENTER);

        Font fontSum = workbook.createFont();
        fontSum.setBold(true);
        fontSum.setFontHeightInPoints((short) 12);
        fontSum.setFontName("Times New Roman");
        fontSum.setColor(IndexedColors.BLACK.getIndex()); // Màu chữ trắng
        cellStyleSum.setFont(fontSum);
        return cellStyleSum;
    }

    private String splitAndGetPart(String input, String delimiter, int index) {
        if (input == null || input.isEmpty()) {
            return "";
        }

        String[] parts = input.split(delimiter);
        if (index >= 0 && index < parts.length) {
            return parts[index].trim();
        } else {
            return "";
        }
    }
    @Override
    public byte[] reportReturn(ReportRequest request) throws IOException {
//        Integer warehouseId = request.getWarehouseId();
        String startDate = request.getStartDate();
        String endDate = request.getEndDate();

//        var warehouse = rpWarehouseRepository.findById(warehouseId)
//                .orElseThrow(() -> new ApplicationException("NOT_FOUND"));
        if (CollectionUtils.isEmpty(request.getWarehouseIds())) {
            throw new ApplicationException("Vui lòng chọn kho");
        }
        var listWarehouseIdPartition = ListUtils.partition(request.getWarehouseIds(), 500);
        // Lay ra Inventory da dieu chuyen tu listInventoryIdNew da distinct
        var warehouse = listWarehouseIdPartition.stream()
                .flatMap(ids ->
                        rpWarehouseRepository.findAllByWarehouseIdInAndDeleted(ids,
                                0).stream())
                .toList();
        List<IReportReturnResponse> list = rpReturnReceiptRepository.returnReceiptReport(
                request.getWarehouseIds(), request.getCommodityTypes(), startDate, endDate);

        String filePath = "template/export/BC_tai_nhap_kho.xlsx";
        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();
        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheet("BC tai nhap");

        int rowIndex = 11;
        int index = 0;

        CellStyle cellStyle = normalCellStyle(workbook);
        BigDecimal totalQuantity = BigDecimal.valueOf(0);
        BigDecimal totalPrice = BigDecimal.valueOf(0);
        BigDecimal totalUnitPrice = BigDecimal.valueOf(0);

        extractedHeader(sheet,
                "Từ ngày : " + formatEndDate(startDate) + " Đến ngày: " + formatEndDate(endDate),
                warehouse);

        CellStyle centerStyle = normalCellStyle(workbook, HorizontalAlignment.CENTER, 1);
        CellStyle leftStyle   = normalCellStyle(workbook, HorizontalAlignment.LEFT, 1);
        CellStyle rightStyle  = normalCellStyle(workbook, HorizontalAlignment.RIGHT, 2);
        for (IReportReturnResponse rowData : list) {
//            sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
            Row row = sheet.createRow(rowIndex++);
            index++;

            Cell cellStt = row.createCell(0);
            Cell cellDateRange = row.createCell(1);
            Cell cellTransferType = row.createCell(2);
            Cell cellGlCode = row.createCell(3);
            Cell cellWarehouseName = row.createCell(4);
            Cell cellNameCardPortal = row.createCell(5);
            Cell cellActive = row.createCell(6);
            Cell cellVisa = row.createCell(7);
            Cell cellJcb = row.createCell(8);
            Cell cellJcbHi1 = row.createCell(9);  // Đơn giá
            Cell cellJcbHi2 = row.createCell(10);  // Số lượng tái nhập
            Cell cellJcbHi3 = row.createCell(11); // Thành tiền

            cellStt.setCellStyle(centerStyle);
            cellDateRange.setCellStyle(cellStyle);
            cellTransferType.setCellStyle(cellStyle);
            cellGlCode.setCellStyle(cellStyle);
            cellWarehouseName.setCellStyle(cellStyle);
            cellNameCardPortal.setCellStyle(cellStyle);
            cellActive.setCellStyle(cellStyle);
            cellVisa.setCellStyle(cellStyle);
            cellJcb.setCellStyle(cellStyle);
            cellJcbHi1.setCellStyle(rightStyle);
            cellJcbHi2.setCellStyle(leftStyle);
            cellJcbHi3.setCellStyle(rightStyle);


            cellStt.setCellValue(index);
            cellDateRange.setCellValue(splitAndGetPart(rowData.getCommodityTypeLevel1Code(), " > ", 1));
            cellTransferType.setCellValue(splitAndGetPart(rowData.getCommodityTypeLevel1Name(), " > ", 1));
            cellGlCode.setCellValue(rowData.getCommodityTypeLevel2Code());
            cellWarehouseName.setCellValue(rowData.getCommodityTypeLevel2Name());
            cellNameCardPortal.setCellValue(rowData.getNameCardPortal() != null ? rowData.getNameCardPortal() : "");
            cellActive.setCellValue(rowData.getClosestOrderCode());
            cellVisa.setCellValue(formatDate(rowData.getClosestOrderUpdatedDTG()));
            cellJcb.setCellValue(rowData.getCommodityUnit());

            // Format Đơn giá
            if (rowData.getClosestOrderUnitPrice() != null && !rowData.getClosestOrderUnitPrice().isEmpty()) {
                try {
                    BigDecimal unitPrice = new BigDecimal(rowData.getClosestOrderUnitPrice());
                    cellJcbHi1.setCellValue(formatBigDecimal(unitPrice));
                    totalUnitPrice = totalUnitPrice.add(unitPrice);
                } catch (NumberFormatException e) {
                    cellJcbHi1.setCellValue("0");
                }
            } else {
                cellJcbHi1.setCellValue("0");
            }

            // Format Số lượng tái nhập
            if (rowData.getQuantityReturn() != null && !rowData.getQuantityReturn().isEmpty()) {
                try {
                    BigDecimal quantity = new BigDecimal(rowData.getQuantityReturn());
                    cellJcbHi2.setCellValue(formatBigDecimal(quantity));
                    totalQuantity = totalQuantity.add(quantity);
                } catch (NumberFormatException e) {
                    cellJcbHi2.setCellValue("0");
                }
            } else {
                cellJcbHi2.setCellValue("0");
            }

            // Format Thành tiền
            if (rowData.getPrice() != null && !rowData.getPrice().isEmpty()) {
                try {
                    BigDecimal price = new BigDecimal(rowData.getPrice());
                    cellJcbHi3.setCellValue(formatBigDecimal(price));
                    totalPrice = totalPrice.add(price);
                } catch (NumberFormatException e) {
                    cellJcbHi3.setCellValue("0");
                }
            } else {
                cellJcbHi3.setCellValue("0");
            }
        }

        // Tự động chỉnh và mở rộng cột "Thành tiền"
//        for (int col = 1; col <= 12; col++) {
//            if (col == 10) {
//                sheet.setColumnWidth(col, 6000); // mở rộng độ rộng cột "Thành tiền"
//            } else {
//                sheet.autoSizeColumn(col);
//            }
//        }
//        sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
        Row totalRow = sheet.createRow(rowIndex);
        totalRow.getCell(4, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK).setCellValue("Tổng cộng"); // Tổng số lượng
        totalRow.getCell(10, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK).setCellValue(formatBigDecimal(totalQuantity)); // Tổng số lượng
        totalRow.getCell(11, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK).setCellValue(formatBigDecimal(totalPrice));   // Tổng thành tiền

        for (int i = 0; i <= 11; i++) {
            Cell cell = totalRow.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            if ( i == 11) {
                cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.RIGHT, 2));
                continue;
            }
            if (i == 10) {
                cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.LEFT, 1));
                continue;

            }

            CellStyle style = sumCellStyle(workbook);
            style.setAlignment(HorizontalAlignment.CENTER);
            cell.setCellStyle(style);
        }

        try {
            byte[] byteArray = convertWorkbookToByteArray(workbook);
            inputStream.close();
            workbook.close();
            return byteArray;
        } catch (IOException e) {
            e.printStackTrace();
        }

        byte[] documentBytes = convertWorkbookToByteArray(workbook);
        workbook.close();
        inputStream.close();
        return documentBytes;
    }


    @Override
    public byte[] inventoryReport(ReportRequest request) throws IOException {
        List<InventoryReportResponse> responses = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(request.getCodeL2())) {
            var listIdPartition = ListUtils.partition(request.getCodeL2(), 500);
            responses = listIdPartition.stream()
                    .flatMap(codeL2 ->
                            nativeQueryRepository
                                    .getDataInventoryReport(request.getWarehouseIds(), request.getCardGroup(),
                                            request.getCardIssuer(), codeL2, request.getParentID()).stream())
                    .toList();
        } else {
            responses = nativeQueryRepository
                    .getDataInventoryReport(request.getWarehouseIds(), request.getCardGroup(),
                            request.getCardIssuer(), request.getCodeL2(), request.getParentID());
        }
        Map<Integer, CatCommodityTypeCategoryAPI> mapLstHhLevel1 = new HashMap<>();
        try {
            CatCommodityTypeCategorySearchRequest requestApi = new CatCommodityTypeCategorySearchRequest();
            requestApi.setType(1);
            var lstHhLevel1 = pamsInventoryCommonClient.getCommodityTypeCategoryV2(requestApi).getData();
            mapLstHhLevel1 = lstHhLevel1.stream()
                    .filter(Objects::nonNull)
                    .filter(el->Objects.nonNull(el.getCommodityTypeCategoryID()))
                    .collect(Collectors.toMap(CatCommodityTypeCategoryAPI::getCommodityTypeCategoryID,
                            e->e,(e1,e2)->e1));
        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory_Common Error");
            log.error("Lỗi kết nối tới hệ thống PAMS_INVENTORY_COMMON : " + e.getMessage());
        }
        String endDateSQL = "";
        if (Strings.isNotBlank(request.getEndDate())) {
            LocalDate date = LocalDate.parse(request.getEndDate());
            LocalDate nextDate = date.plusDays(1);
            endDateSQL = nextDate.toString(); // Cộng thêm 1 ngày
        }
        /// Lấy thông tin số lượng nhập kho (từ ngày đến ngày) và mapping
        var dataNhapKho = nativeQueryRepository.getDataInventoryReportSLNhapKho(request.getWarehouseIds(),
                request.getStartDate(), endDateSQL);
        Map<String, InventoryReportResponse> dataNhapKhoMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataNhapKho)) {
            dataNhapKhoMapping = dataNhapKho.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase() + el.getWareHouseID(),   // key
                            e -> e,                                                 // value
                            (e1, e2) -> {
                                e1.setSoLuongNhapKho(e1.getSoLuongNhapKho()+e2.getSoLuongNhapKho());
                                return e1;
                            }                                          // merge -> cộng dồn và chọn e1
                    ));
        }
        /// Lấy thông tin số lượng tái nhập (từ ngày đến ngày) và mapping
        var dataTaiNhap = nativeQueryRepository.getDataInventoryReportSLTaiNhap(request.getWarehouseIds(),
                request.getStartDate(), endDateSQL);
        Map<String, InventoryReportResponse> dataTaiNhapMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataTaiNhap)) {
            dataTaiNhapMapping = dataTaiNhap.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase() + el.getWareHouseID(),   // key
                            e -> e,                                                 // value
                            (e1, e2) -> {
                                e1.setSoLuongTaiNhap(e1.getSoLuongTaiNhap()+e2.getSoLuongTaiNhap());
                                return e1;
                            }                                          // merge -> cộng dồn và chọn e1
                    ));
        }

        /// Lấy thông tin số lượng điều chuyển đến (từ ngày đến ngày) và mapping
        var dataDCDen = nativeQueryRepository.getDataInventoryReportSLDCDen(request.getWarehouseIds(),
                request.getStartDate(), endDateSQL);
        Map<String, InventoryReportResponse> dataDCDenMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataDCDen)) {
            dataDCDenMapping = dataDCDen.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase() + el.getWareHouseID(),   // key
                            e -> e,                                                 // value
                            (e1, e2) -> {
                                e1.setSoLuongDCDen(e1.getSoLuongDCDen()+e2.getSoLuongDCDen());
                                return e1;
                            }                                          // merge -> cộng dồn và chọn e1
                    ));
        }

        /// Lấy thông tin số lượng xuất kho (từ ngày đến ngày) và mapping
        var dataXuatKho = nativeQueryRepository.getDataInventoryReportSLXuatKho(request.getWarehouseIds(),
                request.getStartDate(), endDateSQL);
        Map<String, InventoryReportResponse> dataXuatKhoMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataXuatKho)) {
            dataXuatKhoMapping = dataXuatKho.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase() + el.getWareHouseID(),   // key
                            e -> e,                                                 // value
                            (e1, e2) -> {
                                e1.setSoLuongXuatKho(e1.getSoLuongXuatKho()+e2.getSoLuongXuatKho());
                                return e1;
                            }                                          // merge -> cộng dồn và chọn e1
                    ));
        }

        /// Lấy thông tin số lượng điều chuyển di (từ ngày đến ngày) và mapping
        var dataDCDi = nativeQueryRepository.getDataInventoryReportSLDCDDi(request.getWarehouseIds(),
                request.getStartDate(), endDateSQL);
        Map<String, InventoryReportResponse> dataDCDiMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataDCDi)) {
            dataDCDiMapping = dataDCDi.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase() + el.getWareHouseID(),   // key
                            e -> e,                                                 // value
                            (e1, e2) -> {
                                e1.setSoLuongDCDi(e1.getSoLuongDCDi()+e2.getSoLuongDCDi());
                                return e1;
                            }                                          // merge -> cộng dồn và chọn e1
                    ));
        }

        /// Lấy thông tin số lượng điều chuyển di (từ ngày đến hiện tại) và mapping
        var dataDCDiTuNgayDenHienTai = nativeQueryRepository.getDataInventoryReportSLDCDDi(request.getWarehouseIds(),
                request.getStartDate(), null);
        Map<String, InventoryReportResponse> dataDCDiTuNgayDenHienTaiMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataDCDiTuNgayDenHienTai)) {
            dataDCDiTuNgayDenHienTaiMapping = dataDCDiTuNgayDenHienTai.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase() + el.getWareHouseID(),   // key
                            e -> e,                                                 // value
                            (e1, e2) -> {
                                e1.setSoLuongDCDi(e1.getSoLuongDCDi()+e2.getSoLuongDCDi());
                                return e1;
                            }                                          // merge -> cộng dồn và chọn e1
                    ));
        }

        /// Lấy thông tin số lượng nhập kho (từ ngày đến hiện tại) và mapping
        var dataNhapKhoTuNgayDenHienTai = nativeQueryRepository.getDataInventoryReportSLNhapKho(request.getWarehouseIds(),
                request.getStartDate(), null);
        Map<String, InventoryReportResponse> dataNhapKhoTuNgayDenHienTaiMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataNhapKhoTuNgayDenHienTai)) {
            dataNhapKhoTuNgayDenHienTaiMapping = dataNhapKhoTuNgayDenHienTai.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase() + el.getWareHouseID(),   // key
                            e -> e,                                                 // value
                            (e1, e2) -> {
                                e1.setSoLuongNhapKho(e1.getSoLuongNhapKho()+e2.getSoLuongNhapKho());
                                return e1;
                            }                                          // merge -> cộng dồn và chọn e1
                    ));
        }
        /// Lấy thông tin số lượng tái nhập (từ ngày đến hiện tại) và mapping
        var dataTaiNhapTuNgayDenHienTai = nativeQueryRepository.getDataInventoryReportSLTaiNhap(request.getWarehouseIds(),
                request.getStartDate(), null);
        Map<String, InventoryReportResponse> dataTaiNhapTuNgayDenHienTaiMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataTaiNhapTuNgayDenHienTai)) {
            dataTaiNhapTuNgayDenHienTaiMapping = dataTaiNhapTuNgayDenHienTai.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase() + el.getWareHouseID(),   // key
                            e -> e,                                                 // value
                            (e1, e2) -> {
                                e1.setSoLuongTaiNhap(e1.getSoLuongTaiNhap()+e2.getSoLuongTaiNhap());
                                return e1;
                            }                                          // merge -> cộng dồn và chọn e1
                    ));
        }

        /// Lấy thông tin số lượng điều chuyển đến (từ ngày đến hiện tại) và mapping
        var dataDCDenTuNgayDenHienTai = nativeQueryRepository.getDataInventoryReportSLDCDen(request.getWarehouseIds(),
                request.getStartDate(), null);
        Map<String, InventoryReportResponse> dataDCDenTuNgayDenHienTaiMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataDCDenTuNgayDenHienTai)) {
            dataDCDenTuNgayDenHienTaiMapping = dataDCDenTuNgayDenHienTai.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase() + el.getWareHouseID(),   // key
                            e -> e,                                                 // value
                            (e1, e2) -> {
                                e1.setSoLuongDCDen(e1.getSoLuongDCDen()+e2.getSoLuongDCDen());
                                return e1;
                            }                                          // merge -> cộng dồn và chọn e1
                    ));
        }

        /// Lấy thông tin số lượng xuất kho (từ ngày đến hiện tại) và mapping
        var dataXuatKhoTuNgayDenHienTai = nativeQueryRepository.getDataInventoryReportSLXuatKho(request.getWarehouseIds(),
                request.getStartDate(), null);
        Map<String, InventoryReportResponse> dataXuatKhoTuNgayDenHienTaiMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataXuatKhoTuNgayDenHienTai)) {
            dataXuatKhoTuNgayDenHienTaiMapping = dataXuatKhoTuNgayDenHienTai.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase() + el.getWareHouseID(),   // key
                            e -> e,                                                 // value
                            (e1, e2) -> {
                                e1.setSoLuongXuatKho(e1.getSoLuongXuatKho()+e2.getSoLuongXuatKho());
                                return e1;
                            }                                          // merge -> cộng dồn và chọn e1
                    ));
        }

        // ==== BỔ SUNG dữ liệu HOLD + ẤN PHẨM (đồng bộ logic tồn đầu kỳ với báo cáo tháng) ====
        var dataXuatDungThanhLyBiHold = nativeQueryRepository.getDataInventoryReportSLXDTLChuaDongHoSo(
                request.getWarehouseIds(), null, null);
        Map<String, InventoryReportResponse> dataXuatDungThanhLyBiHoldMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataXuatDungThanhLyBiHold)) {
            dataXuatDungThanhLyBiHoldMapping = dataXuatDungThanhLyBiHold.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                double v1 = Optional.ofNullable(e1.getSlXuatDungThanhLyBiHold()).orElse(0D);
                                double v2 = Optional.ofNullable(e2.getSlXuatDungThanhLyBiHold()).orElse(0D);
                                e1.setSlXuatDungThanhLyBiHold(v1 + v2);
                                return e1;
                            }
                    ));
        }

        var dataDCDiBiHold = nativeQueryRepository.getDataInventoryReportSLDCDiChuaDongHoSo(
                request.getWarehouseIds(), null, null);
        Map<String, InventoryReportResponse> dataDCDiBiHoldMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataDCDiBiHold)) {
            dataDCDiBiHoldMapping = dataDCDiBiHold.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                double v1 = Optional.ofNullable(e1.getSlDCDiBiHold()).orElse(0D);
                                double v2 = Optional.ofNullable(e2.getSlDCDiBiHold()).orElse(0D);
                                e1.setSlDCDiBiHold(v1 + v2);
                                return e1;
                            }
                    ));
        }

        // Ấn phẩm đi kèm theo điều chuyển (mã 52*) - dùng trong công thức tồn đầu kỳ
        var dataAnPhamXuatDungTuDieuChuyen = nativeQueryRepository.getDataInventoryReportAnPhamXuatDungTuDieuChuyen(
                request.getWarehouseIds(), request.getStartDate(), endDateSQL);
        Map<String, InventoryReportResponse> dataAnPhamXuatDungTuDieuChuyenMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataAnPhamXuatDungTuDieuChuyen)) {
            dataAnPhamXuatDungTuDieuChuyenMapping = dataAnPhamXuatDungTuDieuChuyen.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                double v1 = Optional.ofNullable(e1.getSlAnPhamXuatDungTuDC()).orElse(0D);
                                double v2 = Optional.ofNullable(e2.getSlAnPhamXuatDungTuDC()).orElse(0D);
                                e1.setSlAnPhamXuatDungTuDC(v1 + v2);
                                return e1;
                            }
                    ));
        }

        var dataAnPhamXuatDungTuDieuChuyenBiHold = nativeQueryRepository.getDataInventoryReportAnPhamXuatDungTuDieuChuyenChuaDongHoSo(
                request.getWarehouseIds(), request.getStartDate(), endDateSQL);
        Map<String, InventoryReportResponse> dataAnPhamXuatDungTuDieuChuyenBiHoldMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataAnPhamXuatDungTuDieuChuyenBiHold)) {
            dataAnPhamXuatDungTuDieuChuyenBiHoldMapping = dataAnPhamXuatDungTuDieuChuyenBiHold.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                double v1 = Optional.ofNullable(e1.getSlAnPhamXuatDungTuDCBiHold()).orElse(0D);
                                double v2 = Optional.ofNullable(e2.getSlAnPhamXuatDungTuDCBiHold()).orElse(0D);
                                e1.setSlAnPhamXuatDungTuDCBiHold(v1 + v2);
                                return e1;
                            }
                    ));
        }

        String filePath = "template/export/BC_PHOI_AN_PHAM_TON_KHO.xlsx";
        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();
        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheet("Sheet1");
        int rowIndex = 4;
        int index = 0;
        BigDecimal totalValue = BigDecimal.ZERO;
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 15);
        headerFont.setFontName("Times New Roman");
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        CellStyle cellStyle = normalCellStyle(workbook);

        Row rowDate = sheet.createRow(1);
        Cell dateCell = rowDate.createCell(0);
        LocalDate now = LocalDate.now();
        String text = "Ngày báo cáo: Từ ngày "
                + DateUtils.formatDate(request.getStartDate(),
                DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                + " đến ngày "
                + DateUtils.formatDate(request.getEndDate(),
                DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        RichTextString richText = workbook.getCreationHelper().createRichTextString(text);

        Font timesFont = workbook.createFont();
        timesFont.setFontName("Times New Roman");
        timesFont.setBold(true);
        timesFont.setFontHeightInPoints((short) 15);

        richText.applyFont(timesFont);

        dateCell.setCellValue(richText);
        dateCell.setCellStyle(headerStyle);


        for (InventoryReportResponse rowData : responses) {
//            sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
            Row row = sheet.createRow(rowIndex++);
            index++;
            Cell cellStt = row.createCell(0);
            Cell cellWarehouseName = row.createCell(1);
            Cell cellCodeL1 = row.createCell(2);
            Cell cellNameL1 = row.createCell(3);
            Cell cellCodeL2 = row.createCell(4);
            Cell cellNameL2 = row.createCell(5);
            Cell cellNameCardPortal = row.createCell(6);
            Cell cellCardGroup = row.createCell(7);
            Cell cellCardIssuer = row.createCell(8);
            Cell cellSoTonDauKy = row.createCell(9);
            Cell cellSoLuongNhapKho = row.createCell(10);
            Cell cellSoLuongTaiNhap = row.createCell(11);
            Cell cellSoLuongDCDen = row.createCell(12);
            Cell cellSoLuongXuatKho = row.createCell(13);
            Cell cellTotalQuantity = row.createCell(14);

            cellStt.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.CENTER, 1));
            cellWarehouseName.setCellStyle(cellStyle);
            cellCodeL1.setCellStyle(cellStyle);
            cellNameL1.setCellStyle(cellStyle);
            cellCodeL2.setCellStyle(cellStyle);
            cellNameL2.setCellStyle(cellStyle);
            cellNameCardPortal.setCellStyle(cellStyle);
            cellCardGroup.setCellStyle(cellStyle);
            cellCardIssuer.setCellStyle(cellStyle);
            cellSoTonDauKy.setCellStyle(cellStyle);
            cellSoLuongNhapKho.setCellStyle(cellStyle);
            cellSoLuongTaiNhap.setCellStyle(cellStyle);
            cellSoLuongDCDen.setCellStyle(cellStyle);
            cellSoLuongXuatKho.setCellStyle(cellStyle);
            cellTotalQuantity.setCellStyle(cellStyle);

            cellStt.setCellValue(index);
            cellCardGroup.setCellValue(rowData.getCardGroup() != null ? rowData.getCardGroup() : "");
            cellCardIssuer.setCellValue(rowData.getCardIssuer() != null ? rowData.getCardIssuer() : "");
            cellNameL2.setCellValue(rowData.getCommodityNameL2() != null ? rowData.getCommodityNameL2() : "");
            cellNameCardPortal.setCellValue(rowData.getNameCardPortal() != null ? rowData.getNameCardPortal() : "");
            cellWarehouseName.setCellValue(Strings.isNotBlank(rowData.getWareHouseName()) ? rowData.getWareHouseName() : "0");
            if (Objects.nonNull(mapLstHhLevel1.get(rowData.getParentID()))) {
                var dataMap = mapLstHhLevel1.get(rowData.getParentID());
                cellCodeL1.setCellValue(dataMap.getCode() != null ? dataMap.getCode() : "");
                cellNameL1.setCellValue(dataMap.getName() != null ? dataMap.getName() : "");
            } else {
                cellCodeL1.setCellValue(rowData.getCommodityCodeL1() != null ? rowData.getCommodityCodeL1() : "");
                cellNameL1.setCellValue(rowData.getCommodityNameL1() != null ? rowData.getCommodityNameL1() : "");
            }
            cellCodeL2.setCellValue(rowData.getCommodityCodeL2() != null ? rowData.getCommodityCodeL2() : "");
            BigDecimal value;
            if (rowData.getTotalQuantity() != null) {
                try {
                    value = BigDecimal.valueOf(rowData.getTotalQuantity());
                    totalValue = totalValue.add(value);
                } catch (NumberFormatException e) {
                    // Xử lý lỗi nếu cần
                }
            }
            String codeL2Key = Strings.isNotBlank(rowData.getCommodityCodeL2())
                    ? rowData.getCommodityCodeL2().trim().toUpperCase()
                    : "";
            var keyMap = codeL2Key + rowData.getWareHouseID();
            Double slNhapKho = BigDecimal.ZERO.doubleValue();
            Double slTaiNhap = BigDecimal.ZERO.doubleValue();
            Double slDCDen = BigDecimal.ZERO.doubleValue();
            Double slXuatKho = BigDecimal.ZERO.doubleValue();
            Double slDCDi = BigDecimal.ZERO.doubleValue();
            /// Cot nhap kho
            if (Objects.nonNull(dataNhapKhoMapping.get(keyMap))) {
                cellSoLuongNhapKho.setCellValue(formatBigDecimal(BigDecimal.valueOf(dataNhapKhoMapping.get(keyMap).getSoLuongNhapKho())));
                slNhapKho = dataNhapKhoMapping.get(keyMap).getSoLuongNhapKho();
            } else {
                cellSoLuongNhapKho.setCellValue(formatBigDecimal(BigDecimal.ZERO));
            }
            /// Cot tai nhap
            if (Objects.nonNull(dataTaiNhapMapping.get(keyMap))) {
                cellSoLuongTaiNhap.setCellValue(formatBigDecimal(BigDecimal.valueOf(dataTaiNhapMapping.get(keyMap).getSoLuongTaiNhap())));
                slTaiNhap = dataTaiNhapMapping.get(keyMap).getSoLuongTaiNhap();
            } else {
                cellSoLuongTaiNhap.setCellValue(formatBigDecimal(BigDecimal.ZERO));
            }
            /// Cot tai nhap
            if (Objects.nonNull(dataDCDenMapping.get(keyMap))) {
                cellSoLuongDCDen.setCellValue(formatBigDecimal(BigDecimal.valueOf(dataDCDenMapping.get(keyMap).getSoLuongDCDen())));
                slDCDen = dataDCDenMapping.get(keyMap).getSoLuongDCDen();
            } else {
                cellSoLuongDCDen.setCellValue(formatBigDecimal(BigDecimal.ZERO));
            }
            /// Cot xuat kho
            if (Objects.nonNull(dataXuatKhoMapping.get(keyMap))) {
                cellSoLuongXuatKho.setCellValue(formatBigDecimal(BigDecimal.valueOf(dataXuatKhoMapping.get(keyMap).getSoLuongXuatKho())));
                slXuatKho = dataXuatKhoMapping.get(keyMap).getSoLuongXuatKho();
            } else {
                cellSoLuongXuatKho.setCellValue(formatBigDecimal(BigDecimal.ZERO));
            }
            /// Cot ton kho dau ky

            // ==== CODE CŨ (đóng lại) - tồn đầu kỳ theo công thức cũ (KHÔNG DÙNG NỮA) ====
//            Double slTonKho = Objects.nonNull(rowData.getTotalQuantity()) ? rowData.getTotalQuantity() : BigDecimal.ZERO.doubleValue();
//            Double slNhapKhoTuNgayDenHienTai = BigDecimal.ZERO.doubleValue();
//            Double slTaiNhapTuNgayDenHienTai = BigDecimal.ZERO.doubleValue();
//            Double slDCDenTuNgayDenHienTai = BigDecimal.ZERO.doubleValue();
//            Double slXuatKhoTuNgayDenHienTai = BigDecimal.ZERO.doubleValue();
//            Double slDCDiTuNgayDenHienTai = BigDecimal.ZERO.doubleValue();
//            if (Objects.nonNull(dataNhapKhoTuNgayDenHienTaiMapping.get(keyMap))) {
//                slNhapKhoTuNgayDenHienTai = dataNhapKhoTuNgayDenHienTaiMapping.get(keyMap).getSoLuongNhapKho();
//            }
//            if (Objects.nonNull(dataTaiNhapTuNgayDenHienTaiMapping.get(keyMap))) {
//                slTaiNhapTuNgayDenHienTai = dataTaiNhapTuNgayDenHienTaiMapping.get(keyMap).getSoLuongTaiNhap();
//            }
//            if (Objects.nonNull(dataDCDenTuNgayDenHienTaiMapping.get(keyMap))) {
//                slDCDenTuNgayDenHienTai = dataDCDenTuNgayDenHienTaiMapping.get(keyMap).getSoLuongDCDen();
//            }
//            if (Objects.nonNull(dataXuatKhoTuNgayDenHienTaiMapping.get(keyMap))) {
//                slXuatKhoTuNgayDenHienTai = dataXuatKhoTuNgayDenHienTaiMapping.get(keyMap).getSoLuongXuatKho();
//            }
//            if (Objects.nonNull(dataDCDiTuNgayDenHienTaiMapping.get(keyMap))) {
//                slDCDiTuNgayDenHienTai = dataDCDiTuNgayDenHienTaiMapping.get(keyMap).getSoLuongDCDi();
//            }
//            Double tonKhoDauKy = slTonKho - slNhapKhoTuNgayDenHienTai - slDCDenTuNgayDenHienTai - slTaiNhapTuNgayDenHienTai
//                    + slXuatKhoTuNgayDenHienTai + slDCDiTuNgayDenHienTai;
//            cellSoTonDauKy.setCellValue(formatBigDecimal(BigDecimal.valueOf(tonKhoDauKy)));

            // ==== CODE MỚI - Đồng bộ logic "tồn đầu kỳ" giống hệt báo cáo tháng ====
            BigDecimal slTonKhoHienTaiBD = toBigDecimal(Objects.nonNull(rowData.getTotalQuantity())
                    ? rowData.getTotalQuantity()
                    : 0D);

            BigDecimal slNhapKhoTuNgayDenHienTaiBD = BigDecimal.ZERO;
            if (Objects.nonNull(dataNhapKhoTuNgayDenHienTaiMapping.get(keyMap))) {
                slNhapKhoTuNgayDenHienTaiBD = toBigDecimal(dataNhapKhoTuNgayDenHienTaiMapping.get(keyMap).getSoLuongNhapKho());
            }

            BigDecimal slTaiNhapTuNgayDenHienTaiBD = BigDecimal.ZERO;
            if (Objects.nonNull(dataTaiNhapTuNgayDenHienTaiMapping.get(keyMap))) {
                slTaiNhapTuNgayDenHienTaiBD = toBigDecimal(dataTaiNhapTuNgayDenHienTaiMapping.get(keyMap).getSoLuongTaiNhap());
            }

            BigDecimal slDCDenTuNgayDenHienTaiBD = BigDecimal.ZERO;
            if (Objects.nonNull(dataDCDenTuNgayDenHienTaiMapping.get(keyMap))) {
                slDCDenTuNgayDenHienTaiBD = toBigDecimal(dataDCDenTuNgayDenHienTaiMapping.get(keyMap).getSoLuongDCDen());
            }

            BigDecimal slXuatDungThanhLyTuNgayDenHienTaiBD = BigDecimal.ZERO;
            if (Objects.nonNull(dataXuatKhoTuNgayDenHienTaiMapping.get(keyMap))) {
                // dataXuatKhoTuNgayDenHienTaiMapping đã được đồng bộ theo logic báo cáo tháng (bao gồm PublicationDetails)
                slXuatDungThanhLyTuNgayDenHienTaiBD = toBigDecimal(dataXuatKhoTuNgayDenHienTaiMapping.get(keyMap).getSoLuongXuatKho());
            }

            BigDecimal slDCDiTuNgayDenHienTaiBD = BigDecimal.ZERO;
            if (Objects.nonNull(dataDCDiTuNgayDenHienTaiMapping.get(keyMap))) {
                slDCDiTuNgayDenHienTaiBD = toBigDecimal(dataDCDiTuNgayDenHienTaiMapping.get(keyMap).getSoLuongDCDi());
            }

            BigDecimal slXuatDungThanhLyBiHoldBD = BigDecimal.ZERO;
            if (Objects.nonNull(dataXuatDungThanhLyBiHoldMapping.get(keyMap))) {
                slXuatDungThanhLyBiHoldBD = toBigDecimal(dataXuatDungThanhLyBiHoldMapping.get(keyMap).getSlXuatDungThanhLyBiHold());
            }

            BigDecimal slDCDiBiHoldBD = BigDecimal.ZERO;
            if (Objects.nonNull(dataDCDiBiHoldMapping.get(keyMap))) {
                slDCDiBiHoldBD = toBigDecimal(dataDCDiBiHoldMapping.get(keyMap).getSlDCDiBiHold());
            }

            BigDecimal slAnPhamXuatDungTuDCBD = BigDecimal.ZERO;
            if (Objects.nonNull(dataAnPhamXuatDungTuDieuChuyenMapping.get(keyMap))) {
                slAnPhamXuatDungTuDCBD = toBigDecimal(dataAnPhamXuatDungTuDieuChuyenMapping.get(keyMap).getSlAnPhamXuatDungTuDC());
            }

            BigDecimal slAnPhamXuatDungTuDCBiHoldBD = BigDecimal.ZERO;
            if (Objects.nonNull(dataAnPhamXuatDungTuDieuChuyenBiHoldMapping.get(keyMap))) {
                slAnPhamXuatDungTuDCBiHoldBD = toBigDecimal(dataAnPhamXuatDungTuDieuChuyenBiHoldMapping.get(keyMap).getSlAnPhamXuatDungTuDCBiHold());
            }

            // Công thức giống hệt báo cáo tháng:
            // tồn đầu kỳ = tồn hiện tại
            //            - (nhập + tái nhập + điều chuyển đến)
            //            + (xuất dùng/thanh lý + điều chuyển đi + xuất dùng/thanh lý bị hold + điều chuyển đi bị hold
            //               + ấn phẩm xuất dùng từ ĐC + ấn phẩm xuất dùng từ ĐC bị hold)
            BigDecimal tonKhoDauKyBD = slTonKhoHienTaiBD
                    .subtract(slNhapKhoTuNgayDenHienTaiBD.add(slTaiNhapTuNgayDenHienTaiBD).add(slDCDenTuNgayDenHienTaiBD))
                    .add(slXuatDungThanhLyTuNgayDenHienTaiBD.add(slDCDiTuNgayDenHienTaiBD).add(slXuatDungThanhLyBiHoldBD)
                            .add(slDCDiBiHoldBD).add(slAnPhamXuatDungTuDCBD).add(slAnPhamXuatDungTuDCBiHoldBD));

            cellSoTonDauKy.setCellValue(formatBigDecimal(tonKhoDauKyBD));
            if (Objects.nonNull(dataDCDiMapping.get(keyMap))) {
                slDCDi = dataDCDiMapping.get(keyMap).getSoLuongDCDi();
            }
            // Giữ nguyên công thức tồn cuối kỳ hiện tại của báo cáo inventoryReport
            BigDecimal tonKhoHienTaiBD = tonKhoDauKyBD
                    .add(toBigDecimal(slNhapKho))
                    .add(toBigDecimal(slDCDen))
                    .add(toBigDecimal(slTaiNhap))
                    .subtract(toBigDecimal(slXuatKho))
                    .subtract(toBigDecimal(slDCDi));
            cellTotalQuantity.setCellValue(formatBigDecimal(tonKhoHienTaiBD));

        }

//        sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
        Row totalRow = sheet.createRow(rowIndex);

        for (int i = 0; i <= 14; i++) { // Giả sử từ cột 0 đến cột 14
            Cell cell = totalRow.createCell(i);
            cell.setCellStyle(cellStyle);
        }


        CellStyle wrapStyle = sheet.getWorkbook().createCellStyle();
        wrapStyle.setWrapText(true);
        wrapStyle.setAlignment(HorizontalAlignment.CENTER);
        wrapStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        wrapStyle.setFont(timesFont);
        totalRow.getCell(0).setCellValue("Tổng cộng");
        totalRow.getCell(0).setCellStyle(wrapStyle);
        sheet.addMergedRegion(new CellRangeAddress(rowIndex, rowIndex, 0, 8));

        CellStyle borderStyle = sheet.getWorkbook().createCellStyle();
        borderStyle.cloneStyleFrom(wrapStyle);
        borderStyle.setBorderTop(BorderStyle.THIN);
        borderStyle.setBorderBottom(BorderStyle.THIN);
        borderStyle.setBorderLeft(BorderStyle.THIN);
        borderStyle.setBorderRight(BorderStyle.THIN);

        for (int i = 0; i <= 8; i++) {
            totalRow.getCell(i).setCellStyle(borderStyle);
        }

        totalRow.getCell(14).setCellValue(formatBigDecimal(totalValue)); // Tổng số lượng
        sheet.setColumnWidth(0, 5 * 256); // Nhà cung cấp
        sheet.setColumnWidth(1, 30 * 256); // Nhà cung cấp
        sheet.setColumnWidth(2, 20 * 256); // Nhà cung cấp
        sheet.setColumnWidth(3, 30 * 256); // Nhà cung cấp
        sheet.setColumnWidth(4, 20 * 256); // Nhà cung cấp
        sheet.setColumnWidth(5, 40 * 256); // Nhà cung cấp
        sheet.setColumnWidth(6, 30 * 256); // Tên CardPortal
        sheet.setColumnWidth(7, 15 * 256); // Nhà cung cấp
        sheet.setColumnWidth(8, 15 * 256); // Nhà cung cấp
        sheet.setColumnWidth(9, 15 * 256); // Nhà cung cấp
        sheet.setColumnWidth(10, 15 * 256); // Nhà cung cấp
        sheet.setColumnWidth(11, 15 * 256); // Nhà cung cấp
        sheet.setColumnWidth(12, 15 * 256); // Nhà cung cấp
        sheet.setColumnWidth(13, 15 * 256); // Nhà cung cấp
        sheet.setColumnWidth(14, 15 * 256); // Nhà cung cấp
        try {
            byte[] byteArray = convertWorkbookToByteArray(workbook);
            inputStream.close();
            workbook.close();
            return byteArray;
        } catch (IOException e) {
            e.printStackTrace();
        }

        byte[] documentBytes = convertWorkbookToByteArray(workbook);
        workbook.close();
        inputStream.close();
        return documentBytes;
    }

    @Override
    public byte[] warehouseInventoryReport(ReportRequest request) throws IOException {
//        var warehouse = rpWarehouseRepository.findById(request.getWarehouseId())
//                .orElseThrow(() -> new ApplicationException("NOT_FOUND"));
        if (CollectionUtils.isEmpty(request.getWarehouseIds())) {
            throw new ApplicationException("Vui lòng chọn kho");
        }
        var listWarehouseIdPartition = ListUtils.partition(request.getWarehouseIds(), 500);
        // Lay ra Inventory da dieu chuyen tu listInventoryIdNew da distinct
        var warehouse = listWarehouseIdPartition.stream()
                .flatMap(ids ->
                        rpWarehouseRepository.findAllByWarehouseIdInAndDeleted(ids,
                                0).stream())
                .toList();
        List<IWarehouseInventoryReport> responses = rpInventoryRepository.warehouseInventoryReport(
                request.getWarehouseIds(), request.getCommodityTypes(), request.getEndDate());

        String filePath = "template/export/BC_KIEM_KE_KHO_VT_TON_KHO.xlsx";
        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();
        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheet("BC ton kho phoi");

        int rowIndex = 11;
        int index = 0;
        BigDecimal totalQuantity = BigDecimal.ZERO;
        BigDecimal totalValue = BigDecimal.ZERO;

        CellStyle cellStyle = normalCellStyle(workbook);
        CellStyle cellStyleSum = sumCellStyle(workbook);

        extractedHeader(sheet, "Đến ngày: " + formatEndDate(request.getEndDate()), warehouse);

        for (IWarehouseInventoryReport rowData : responses) {
            sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
            Row row = sheet.createRow(rowIndex++);
            index++;

            Cell cellStt = row.createCell(0);
            Cell cellDateRange = row.createCell(1);
            Cell cellTransferType = row.createCell(2);
            Cell cellGlCode = row.createCell(3);
            Cell cellWarehouseName = row.createCell(4);
            Cell cellCardPortal = row.createCell(5);
            Cell cellActive = row.createCell(6);
            Cell cellVisa = row.createCell(7);
            Cell cellJcb = row.createCell(8);
            Cell cellJcbHi1 = row.createCell(9);   // Đơn giá
            Cell cellJcbHi2 = row.createCell(10);  // Số lượng
            Cell cellJcbHi3 = row.createCell(11);  // Thành tiền


            // Apply cell style
            for (int i = 0; i <= 11; i++) {
                if (i == 0) {
                    row.getCell(i).setCellStyle(normalCellStyle(workbook, HorizontalAlignment.CENTER, 1));
                    continue;
                } else if (i == 8 || i == 10) {
                    row.getCell(i).setCellStyle(normalCellStyle(workbook, HorizontalAlignment.RIGHT, 2));
                    continue;
                }
                row.getCell(i).setCellStyle(cellStyle);
            }

            cellStt.setCellValue(index);
            cellDateRange.setCellValue(rowData.getCommodityCodeL1());
            cellTransferType.setCellValue(rowData.getCommodityNameL1());
            cellGlCode.setCellValue(rowData.getCommodityCodeL2());
            cellWarehouseName.setCellValue(rowData.getCommodityNameL2());
            cellCardPortal.setCellValue(rowData.getNameCardPortal());
            cellActive.setCellValue(rowData.getGoodReceiptNoteCode());
            cellVisa.setCellValue(formatDate(rowData.getUpdatedDTG()));
            cellJcb.setCellValue(rowData.getCatUnit());


            BigDecimal unitPrice = BigDecimal.ZERO;
            BigDecimal quantity = BigDecimal.ZERO;

            // Đơn giá
            if (rowData.getInvUnitPrice() != null && !rowData.getInvUnitPrice().isEmpty()) {
                try {
                    unitPrice = new BigDecimal(rowData.getInvUnitPrice());
                    cellJcbHi1.setCellValue(formatBigDecimal(unitPrice));
                } catch (NumberFormatException e) {
                    cellJcbHi1.setCellValue("0");
                }
            } else {
                cellJcbHi1.setCellValue("0");
            }

            // Số lượng tồn kho
            if (rowData.getInvQuantity() != null && !rowData.getInvQuantity().isEmpty()) {
                try {
                    quantity = new BigDecimal(rowData.getInvQuantity());
                    cellJcbHi2.setCellValue(formatBigDecimal(quantity));
                    totalQuantity = totalQuantity.add(quantity);
                } catch (NumberFormatException e) {
                    cellJcbHi2.setCellValue("0");
                }
            } else {
                cellJcbHi2.setCellValue("0");
            }

            // Thành tiền
            BigDecimal thanhTien = unitPrice.multiply(quantity);
            cellJcbHi3.setCellValue(formatBigDecimal(thanhTien));
            totalValue = totalValue.add(thanhTien);
        }

        // Tổng hàng cuối
        sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
        Row totalRow = sheet.createRow(rowIndex);

        for (int i = 0; i <= 11; i++) {
            Cell cell = totalRow.createCell(i);
            if ( i == 10) {
                cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.RIGHT, 2));
                continue;
            }
            if (i ==9) {
                cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.LEFT, 1));
                continue;

            }
            cell.setCellStyle(cellStyleSum);
        }

        totalRow.getCell(4).setCellValue("Tổng");
        totalRow.getCell(9).setCellValue(formatBigDecimal(totalQuantity)); // Tổng số lượng
        totalRow.getCell(10).setCellValue(formatBigDecimal(totalValue));   // Tổng thành tiền

        // Auto-size + mở rộng riêng cột thành tiền
//        for (int col = 1; col <= 12; col++) {
//            if (col == 10) {
//                sheet.setColumnWidth(col, 6000); // mở rộng cột Thành tiền
//            } else {
//                sheet.autoSizeColumn(col);
//            }
//        }

        try {
            byte[] byteArray = convertWorkbookToByteArray(workbook);
            inputStream.close();
            workbook.close();
            return byteArray;
        } catch (IOException e) {
            e.printStackTrace();
        }

        byte[] documentBytes = convertWorkbookToByteArray(workbook);
        workbook.close();
        inputStream.close();
        return documentBytes;
    }


    @Override
    public byte[] HOReport(ReportRequest request) throws IOException {
        var warehouse = rpWarehouseRepository.findAllById(request.getWarehouseIds());

        String warehouseCodes = warehouse.stream()
                .map(RpWarehouse::getCode)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("\n"));
        String warehouseNames = warehouse.stream()
                .map(RpWarehouse::getName)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("\n"));
        List<IHoReportResponse> responses =
                rpInventoryRepository.HOReport(request.getWarehouseIds(), request.getEndDate());

        String filePath = "template/export/KIEMKE_Bien_ban_kiem_ke_PHOI_va_AN_PHAM_the_tai_HO.xlsx";
        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();
        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheet("1.KKe phoi T12.2023");
        int rowIndex = 11;
        int index = 0;
        BigDecimal totalQuantity = BigDecimal.ZERO;

        CellStyle cellStyleSum = sumCellStyle(workbook);

        CellStyle cellStyle = normalCellStyle(workbook);

        Row rowDate1 = sheet.createRow(3);
        Cell dateCell1 = rowDate1.createCell(0);
        dateCell1.setCellStyle(cellStyle);
        dateCell1.setCellValue("Hôm nay, ngày " + formatEndDate(request.getEndDate()) + " tại Hội sở Ngân hàng Quân Đội chúng tôi gồm có:");

        Row rowDate2 = sheet.createRow(7);
        Cell dateCell2 = rowDate2.createCell(0);
        dateCell2.setCellStyle(cellStyle);
        dateCell2.setCellValue("Chúng tôi thực hiện kiểm kê phôi thẻ còn tồn tại kho TTVHST tính đến ngày " + formatEndDate(request.getEndDate()) + ", kết quả như sau:");

        CellStyle wrapStyle = sheet.getWorkbook().createCellStyle();
        wrapStyle.setWrapText(true);
        wrapStyle.setAlignment(HorizontalAlignment.LEFT);
        wrapStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        sheet.autoSizeColumn(1);
        Row rowWhCode = sheet.createRow(8);
        Cell whCodeCell2 = rowWhCode.createCell(1);
        Cell whCodeCell3 = rowWhCode.createCell(0);
        whCodeCell3.setCellValue("Mã kho");
        whCodeCell2.setCellValue(warehouseCodes);
        whCodeCell2.setCellStyle(wrapStyle);
        whCodeCell3.setCellStyle(wrapStyle);

        Row rowWhName = sheet.createRow(9);
        Cell whNameCell2 = rowWhName.createCell(1);
        Cell whNameCell3 = rowWhName.createCell(0);
        whNameCell3.setCellValue("Tên kho");
        whNameCell2.setCellValue(warehouseNames);
        whNameCell3.setCellStyle(wrapStyle);
        whNameCell2.setCellStyle(wrapStyle);

        rowWhCode.setHeightInPoints((warehouseNames.split("\n").length + 1) * sheet.getDefaultRowHeightInPoints());
        rowWhName.setHeightInPoints((warehouseNames.split("\n").length + 1) * sheet.getDefaultRowHeightInPoints());

        for (IHoReportResponse rowData : responses) {
            sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
            Row row = sheet.createRow(rowIndex++);
            index++;
            Cell cellStt = row.createCell(0);
            Cell cellWhCode = row.createCell(1);
            Cell cellWhName = row.createCell(2);
            Cell cellTranferType = row.createCell(3);
            Cell cellCategory = row.createCell(4);
            Cell cellAppCheck = row.createCell(5);
            Cell cellRealCheck = row.createCell(6);
            Cell cellDiff = row.createCell(7);


            cellStt.setCellStyle(cellStyle);
            cellWhCode.setCellStyle(cellStyle);
            cellWhName.setCellStyle(cellStyle);
            cellTranferType.setCellStyle(cellStyle);
            cellCategory.setCellStyle(cellStyle);
            cellAppCheck.setCellStyle(cellStyle);
            cellRealCheck.setCellStyle(cellStyle);
            cellDiff.setCellStyle(cellStyle);

            cellStt.setCellValue(index);
            cellWhCode.setCellValue(rowData.getWareHouseCode());
            cellWhName.setCellValue(rowData.getWareHouseName());
            cellTranferType.setCellValue(rowData.getCommodityCodeL2());
            cellCategory.setCellValue(rowData.getCommodityNameL2());
            cellAppCheck.setCellValue(rowData.getInvQuantity());
            // Nếu không có dữ liệu thì để giá trị null, không lấy dữ liệu cũ từ file template
            // cellRealCheck và cellDiff sẽ để blank

            BigDecimal quantitySum;
            if (rowData.getInvQuantity() != 0) {
                quantitySum = new BigDecimal(rowData.getInvQuantity());
                totalQuantity = totalQuantity.add(quantitySum);
            }

        }
        sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
        Row totalRow = sheet.createRow(rowIndex);

        for (int i = 0; i <= 7; i++) { // Giả sử từ cột 0 đến cột 10
            Cell cell = totalRow.createCell(i);
            cell.setCellStyle(cellStyleSum);
        }

        // Gán giá trị cho các ô
        totalRow.getCell(4).setCellValue("Tổng"); // Cột chứa chữ "Tổng"
        totalRow.getCell(5).setCellValue(totalQuantity.doubleValue()); // Tổng số lượng

        for (int col = 1; col <= 8; col++) {
            sheet.autoSizeColumn(col);
        }
        try {
            byte[] byteArray = convertWorkbookToByteArray(workbook);
            inputStream.close();
            workbook.close();
            return byteArray;
        } catch (IOException e) {
            e.printStackTrace();
        }

        byte[] documentBytes = convertWorkbookToByteArray(workbook);
        workbook.close();
        inputStream.close();
        return documentBytes;
    }

    @Override
    public byte[] warehouseReceiveReport(ReportRequest request) throws IOException {
//        var warehouse = rpWarehouseRepository.findById(request.getWarehouseId())
//                .orElseThrow(() -> new ApplicationException("NOT_FOUND"));
        if (CollectionUtils.isEmpty(request.getWarehouseIds())) {
            throw new ApplicationException("Vui lòng chọn kho");
        }
        var listWarehouseIdPartition = ListUtils.partition(request.getWarehouseIds(), 500);
        // Lay ra Inventory da dieu chuyen tu listInventoryIdNew da distinct
        var warehouse = listWarehouseIdPartition.stream()
                .flatMap(ids ->
                        rpWarehouseRepository.findAllByWarehouseIdInAndDeleted(ids,
                                0).stream())
                .toList();
        List<IWarehouseReceiveReportResponse> responses = assignmentProductRepository.reportExportWareHouse(
                request.getWarehouseIds(), request.getCommodityTypes(), request.getStartDate(), request.getEndDate());

        String filePath = "template/export/BC_NHAP_KHO.xlsx";
        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();
        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheet("BC nhap kho");

        int rowIndex = 11;
        int index = 0;
        BigDecimal totalQuantity = BigDecimal.ZERO;
        BigDecimal totalValue = BigDecimal.ZERO;

        CellStyle cellStyleSum = sumCellStyle(workbook);
        CellStyle cellStyle = normalCellStyle(workbook);

        extractedHeader(sheet, "Từ ngày : " + formatEndDate(request.getStartDate()) + " Đến ngày: "
                + formatEndDate(request.getEndDate()), warehouse);

        for (IWarehouseReceiveReportResponse rowData : responses) {
            sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
            Row row = sheet.createRow(rowIndex++);
            index++;

            Cell cellStt = row.createCell(0);
            Cell cellDateRange = row.createCell(1);
            Cell cellTransferType = row.createCell(2);
            Cell cellGlCode = row.createCell(3);
            Cell cellWarehouseName = row.createCell(4);
            Cell cellNameCardPortal = row.createCell(5);
            Cell cellActive = row.createCell(6);
            Cell cellVisa = row.createCell(7);
            Cell cellJcb = row.createCell(8);
            Cell cellJcbHi1 = row.createCell(9);  // Đơn giá
            Cell cellJcbHi2 = row.createCell(10);  // Số lượng
            Cell cellJcbHi3 = row.createCell(11); // Thành tiền

//            cellStt.setCellStyle(cellStyle);
//            cellDateRange.setCellStyle(cellStyle);
//            cellTransferType.setCellStyle(cellStyle);
//            cellGlCode.setCellStyle(cellStyle);
//            cellWarehouseName.setCellStyle(cellStyle);
//            cellActive.setCellStyle(cellStyle);
//            cellVisa.setCellStyle(cellStyle);
//            cellJcb.setCellStyle(cellStyle);
//            cellJcbHi1.setCellStyle(cellStyle);
//            cellJcbHi2.setCellStyle(cellStyle);
//            cellJcbHi3.setCellStyle(cellStyle);

            cellStt.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.CENTER, 1));
            cellDateRange.setCellStyle(cellStyle);
            cellTransferType.setCellStyle(cellStyle);
            cellGlCode.setCellStyle(cellStyle);
            cellWarehouseName.setCellStyle(cellStyle);
            cellNameCardPortal.setCellStyle(cellStyle);
            cellActive.setCellStyle(cellStyle);
            cellVisa.setCellStyle(cellStyle);
            cellJcb.setCellStyle(cellStyle);
            cellJcbHi1.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.RIGHT, 2));
            cellJcbHi2.setCellStyle(cellStyle);
            cellJcbHi3.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.RIGHT, 2));


            cellStt.setCellValue(index);
            cellDateRange.setCellValue(rowData.getCommodityCode1());
            String nameL1 = splitAndGetPart(rowData.getCommodityName1(), " > ", 1);
            cellTransferType.setCellValue(nameL1);
            cellGlCode.setCellValue(rowData.getCommodityCode2());
            cellWarehouseName.setCellValue(rowData.getCommodityName2());
            cellNameCardPortal.setCellValue(rowData.getNameCardPortal() != null ? rowData.getNameCardPortal() : "");
            cellActive.setCellValue(rowData.getGoodReceiptNoteCode());
            cellVisa.setCellValue(formatDate(rowData.getGoodReceiptNoteUpdatedDTG()));
            cellJcb.setCellValue(rowData.getCategoryUnit());

            BigDecimal unitPrice = BigDecimal.ZERO;
            BigDecimal quantity = BigDecimal.ZERO;

            if (rowData.getUnitPriceReceived() != null && !rowData.getUnitPriceReceived().isEmpty()) {
                try {
                    unitPrice = new BigDecimal(rowData.getUnitPriceReceived());
                    cellJcbHi1.setCellValue(formatBigDecimal(unitPrice));
                } catch (NumberFormatException e) {
                    cellJcbHi1.setCellValue("0");
                }
            } else {
                cellJcbHi1.setCellValue("0");
            }

            if (rowData.getQuantityReceived() != null && !rowData.getQuantityReceived().isEmpty()) {
                try {
                    quantity = new BigDecimal(rowData.getQuantityReceived());
                    cellJcbHi2.setCellValue(formatBigDecimal(quantity));
                    totalQuantity = totalQuantity.add(quantity);
                } catch (NumberFormatException e) {
                    cellJcbHi2.setCellValue("0");
                }
            } else {
                cellJcbHi2.setCellValue("0");
            }

            BigDecimal thanhTien = unitPrice.multiply(quantity);
            cellJcbHi3.setCellValue(formatBigDecimal(thanhTien));
            totalValue = totalValue.add(thanhTien);
        }

        sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
        Row totalRow = sheet.createRow(rowIndex);

        for (int i = 0; i <= 11; i++) {
            Cell cell = totalRow.createCell(i);
            cell.setCellStyle(cellStyleSum);
        }

        totalRow.getCell(4).setCellValue("Tổng");
        totalRow.getCell(10).setCellValue(formatBigDecimal(totalQuantity));
        totalRow.getCell(11).setCellValue(formatBigDecimal(totalValue));

        for (int col = 0; col <= 11; col++) {
            CellStyle style;

            if(totalRow.getCell(col) == null) {
                totalRow.createCell(col);
            }
            if(col == 10) {
                style = sumCellStyle(workbook, HorizontalAlignment.LEFT,1);
            } else if (col == 11) {
                style = sumCellStyle(workbook, HorizontalAlignment.RIGHT,2);
            } else {
                style = sumCellStyle(workbook, HorizontalAlignment.CENTER,1);
            }
            totalRow.getCell(col).setCellStyle(style);
        }


        // Auto-size + mở rộng riêng cột thành tiền (index 10)
//        for (int col = 1; col <= 12; col++) {
//            if (col == 10) {
//                sheet.setColumnWidth(col, 6000); // mở rộng hơn mặc định
//            } else {
//                sheet.autoSizeColumn(col);
//            }
//        }

        try {
            byte[] byteArray = convertWorkbookToByteArray(workbook);
            inputStream.close();
            workbook.close();
            return byteArray;
        } catch (IOException e) {
            e.printStackTrace();
        }

        byte[] documentBytes = convertWorkbookToByteArray(workbook);
        workbook.close();
        inputStream.close();
        return documentBytes;
    }

    private String formatDate(String rawDate) {
        if(rawDate == null){
            return  "";
        }
        DateTimeFormatter outputFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDateTime dateTime = null;

        // Dùng builder để chấp nhận mili giây linh hoạt (1-9 chữ số)

        DateTimeFormatter flexibleFormatter = new DateTimeFormatterBuilder()
                .appendPattern("yyyy-MM-dd HH:mm:ss")
                .optionalStart()
                .appendFraction(ChronoField.MILLI_OF_SECOND, 1, 9, true)
                .optionalEnd()
                .toFormatter();

        try {
            dateTime = LocalDateTime.parse(rawDate, flexibleFormatter);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Không thể parse ngày: " + rawDate, e);
        }

        return dateTime.format(outputFormat);
    }
    private String formatBigDecimal(BigDecimal number) {
        if (number == null) return "0";
        DecimalFormat df = number.stripTrailingZeros().scale() <= 0
                ? new DecimalFormat("#,###")
                : new DecimalFormat("#,##0");
        return df.format(number);
    }


    @Override
    public byte[] materialExportReport(ReportRequest request) throws IOException {
        List<IMaterialExportReport> responses =new ArrayList<>();
        if (CollectionUtils.isEmpty(request.getWarehouseIds())) {
            throw new ApplicationException("Vui lòng chọn kho");
        }
        var listWarehouseIdPartition = ListUtils.partition(request.getWarehouseIds(), 500);
        // Lay ra Inventory da dieu chuyen tu listInventoryIdNew da distinct
        var warehouse = listWarehouseIdPartition.stream()
                .flatMap(ids ->
                        rpWarehouseRepository.findAllByWarehouseIdInAndDeleted(ids,
                                0).stream())
                .toList();
        List<IMaterialExportReport> phoiTheDC = transferOrderRepository.reportMaterialTransfer(
                request.getWarehouseIds(), request.getCommodityTypes(), request.getStartDate(), request.getEndDate());

        if (CollectionUtils.isNotEmpty(phoiTheDC)) {
            responses.addAll(phoiTheDC);
        }

        List<IMaterialExportReport> anPhamDC = transferOrderRepository.reportMaterialTransferPublication(
                request.getWarehouseIds(), request.getCommodityTypes(), request.getStartDate(), request.getEndDate());

        if (CollectionUtils.isNotEmpty(anPhamDC)) {
            responses.addAll(anPhamDC);
        }

        List<IMaterialExportReport> phoiTheXD = transferOrderRepository.reportMaterialDisposalUsage(
                request.getWarehouseIds(), request.getCommodityTypes(), request.getStartDate(), request.getEndDate());

        if (CollectionUtils.isNotEmpty(phoiTheXD)) {
            responses.addAll(phoiTheXD);
        }

        List<IMaterialExportReport> anPhamXD = transferOrderRepository.reportMaterialDisposalUsagePublication(
                request.getWarehouseIds(), request.getCommodityTypes(), request.getStartDate(), request.getEndDate());

        if (CollectionUtils.isNotEmpty(anPhamXD)) {
            responses.addAll(anPhamXD);
        }

        String filePath = "template/export/BC_DIEU_CHUYEN_HANG_HOA.xlsx";
        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();
        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheet("BC xuat kho");
        int rowIndex = 11;
        int index = 0;

        BigDecimal totalQuantity = BigDecimal.ZERO;
        BigDecimal totalValue = BigDecimal.ZERO;

        // Style bình thường với border và căn giữa (có thể tùy chỉnh thêm nếu cần)
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setAlignment(HorizontalAlignment.LEFT);
        cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        // Style format số (BigDecimal) với border
        CellStyle numberCellStyle = workbook.createCellStyle();
        numberCellStyle.cloneStyleFrom(cellStyle);
        DataFormat format = workbook.createDataFormat();
        numberCellStyle.setDataFormat(format.getFormat("#,##0"));

        // Style cho dòng tổng
//        CellStyle cellStyleSum = workbook.createCellStyle();
        CellStyle cellStyleSum = sumCellStyle(workbook);
        Font fontSum = workbook.createFont();
        fontSum.setBold(true);
        cellStyleSum.setFont(fontSum);
        cellStyleSum.setBorderTop(BorderStyle.THIN);
        cellStyleSum.setBorderBottom(BorderStyle.THIN);
        cellStyleSum.setBorderLeft(BorderStyle.THIN);
        cellStyleSum.setBorderRight(BorderStyle.THIN);
        cellStyleSum.setAlignment(HorizontalAlignment.CENTER);
        cellStyleSum.setVerticalAlignment(VerticalAlignment.CENTER);
        cellStyleSum.setDataFormat(format.getFormat("#,##0"));

        extractedHeader(sheet, "Từ ngày : " + formatEndDate(request.getStartDate()) + " Đến ngày: " + formatEndDate(request.getEndDate()), warehouse);

        for (IMaterialExportReport rowData : responses) {
//            sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
            Row row = sheet.createRow(rowIndex++);
            index++;

            Cell cellStt = row.createCell(0);
            Cell cellDateRange = row.createCell(1);
            Cell cellTransferType = row.createCell(2);
            Cell cellGlCode = row.createCell(3);
            Cell cellCommodityTypeNameL2 = row.createCell(4);
            Cell cellNameCardPortal = row.createCell(5);
            Cell cellActive = row.createCell(6);
            Cell cellWarehouseName = row.createCell(7);
            Cell cellVisa = row.createCell(8);
            Cell cellUnit = row.createCell(9);
            Cell cellUnitPrice = row.createCell(10);
            Cell cellQuantity = row.createCell(11);
            Cell cellTotalPrice = row.createCell(12);

            // Set style cho các ô
//            cellStt.setCellStyle(cellStyle);
//            cellDateRange.setCellStyle(cellStyle);
//            cellTransferType.setCellStyle(cellStyle);
//            cellGlCode.setCellStyle(cellStyle);
//            cellWarehouseName.setCellStyle(cellStyle);
//            cellActive.setCellStyle(cellStyle);
//            cellVisa.setCellStyle(cellStyle);
//            cellUnit.setCellStyle(cellStyle);
//            cellUnitPrice.setCellStyle(numberCellStyle);
//            cellQuantity.setCellStyle(numberCellStyle);
//            cellTotalPrice.setCellStyle(numberCellStyle);

            cellStt.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.CENTER, 1));
            cellDateRange.setCellStyle(cellStyle);
            cellTransferType.setCellStyle(cellStyle);
            cellGlCode.setCellStyle(cellStyle);
            cellCommodityTypeNameL2.setCellStyle(cellStyle);
            cellNameCardPortal.setCellStyle(cellStyle);
            cellWarehouseName.setCellStyle(cellStyle);
            cellActive.setCellStyle(cellStyle);
            cellVisa.setCellStyle(cellStyle);
            cellUnit.setCellStyle(cellStyle);
            cellUnitPrice.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.RIGHT, 2));
            cellQuantity.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.RIGHT, null));
            cellTotalPrice.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.RIGHT, 2));



            // Gán giá trị cho các ô
            cellStt.setCellValue(index);
            cellDateRange.setCellValue(splitAndGetPart(rowData.getCommodityTypeCodeL1(), " > ", 1));
            cellTransferType.setCellValue(splitAndGetPart(rowData.getCommodityTypeNameL1(), " > ", 1));
            cellGlCode.setCellValue(rowData.getCommodityTypeCodeL2());
            cellCommodityTypeNameL2.setCellValue(rowData.getCommodityTypeNameL2());
            cellNameCardPortal.setCellValue(rowData.getNameCardPortal() != null ? rowData.getNameCardPortal() : "");
            cellWarehouseName.setCellValue(rowData.getWarehouseName());
            cellActive.setCellValue(rowData.getOrderCode());
            cellVisa.setCellValue(formatDate(rowData.getOrderDate()));
            cellUnit.setCellValue(rowData.getCommodityUnit());

            // Đơn giá
            BigDecimal unitPrice = BigDecimal.ZERO;
            if (rowData.getCommodityUnitPrice() != null && !rowData.getCommodityUnitPrice().isEmpty()) {
                try {
                    unitPrice = new BigDecimal(rowData.getCommodityUnitPrice());
                    // Nếu muốn nhân đơn giá lên 10 như trước, có thể thêm ở đây
                    // unitPrice = unitPrice.multiply(BigDecimal.TEN).setScale(0, RoundingMode.DOWN);
                } catch (NumberFormatException ignored) {}
            }
            cellUnitPrice.setCellValue(unitPrice.doubleValue());

            // Số lượng xuất kho
            BigDecimal quantity = BigDecimal.ZERO;
            if (rowData.getQuantityTransfer() != null && !rowData.getQuantityTransfer().isEmpty()) {
                try {
                    quantity = new BigDecimal(rowData.getQuantityTransfer());
                } catch (NumberFormatException ignored) {}
            }
            cellQuantity.setCellValue(quantity.doubleValue());

            // Thành tiền = Đơn giá * Số lượng
            BigDecimal totalPrice = unitPrice.multiply(quantity);
            cellTotalPrice.setCellValue(totalPrice.doubleValue());

            // Cộng dồn tổng
            totalQuantity = totalQuantity.add(quantity);
            totalValue = totalValue.add(totalPrice);
        }

        // Thêm dòng tổng
//        sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
        Row totalRow = sheet.createRow(rowIndex);

        for (int i = 0; i <= 12; i++) {
            Cell cell = totalRow.createCell(i);
            cell.setCellStyle(cellStyleSum);
        }

        totalRow.getCell(4).setCellValue("Tổng");
        totalRow.getCell(4).setCellStyle(cellStyleSum);

        totalRow.getCell(11).setCellValue(totalQuantity.doubleValue());
        totalRow.getCell(11).setCellStyle(sumCellStyle(workbook, HorizontalAlignment.LEFT,1)); // Tổng số lượng
//        totalRow.getCell(9).setCellStyle(cellStyleSum);

        totalRow.getCell(12).setCellValue(totalValue.doubleValue());
        totalRow.getCell(12).setCellStyle(sumCellStyle(workbook, HorizontalAlignment.RIGHT,2)); // Tổng giá trị
//        totalRow.getCell(10).setCellStyle(cellStyleSum);

//        for (int col = 1; col <= 12; col++) {
//            sheet.autoSizeColumn(col);
//        }

        try {
            byte[] byteArray = convertWorkbookToByteArray(workbook);
            inputStream.close();
            workbook.close();
            return byteArray;
        } catch (IOException e) {
            e.printStackTrace();
        }

        byte[] documentBytes = convertWorkbookToByteArray(workbook);
        workbook.close();
        inputStream.close();
        return documentBytes;
    }


    @Override
    public List<Map<String, Object>> exportReportDay(String startTime, String endTime, List<Long> listWarehouseId) throws IOException {
        byte[] reportDayByte1 = exportReportDay1(startTime, endTime, listWarehouseId);
        byte[] reportDayByte2 = exportReportDay2(startTime, endTime, listWarehouseId);
        List<Map<String, Object>> mapList = new ArrayList<>();
        Map<String, Object> fileDocx = new HashMap<>();
        fileDocx.put("fileName", "reportDay1.xlsx");
        fileDocx.put("fileContent", Base64.getEncoder().encodeToString(reportDayByte1));
        Map<String, Object> fileXlsx = new HashMap<>();
        fileXlsx.put("fileName", "reportDay2.xlsx");
        fileXlsx.put("fileContent", Base64.getEncoder().encodeToString(reportDayByte2));
        mapList.add(fileXlsx);
        mapList.add(fileDocx);
        return mapList;
    }


    public byte[] exportReportDay1(String startTime, String endTime, List<Long> listWarehouseId) throws IOException {
        var lstHdAtm = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.HD_ATM_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeHdAtm = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstHdAtm)) {
            codeHdAtm = lstHdAtm.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstHdPos = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.HD_POS_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeHdPos = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstHdPos)) {
            codeHdPos = lstHdPos.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        List<IExportReportDay> list = rpPublicationDetailsRepository.getListPublicationDetailReportDay(convertDateFormat(startTime),
                convertDateFormat(endTime), listWarehouseId,
                codeHdAtm, codeHdPos);
//                List.of(GlobalConstant.CODE_HOA_DON_ATM),
//                List.of(GlobalConstant.CODE_HOA_DON_POS));

        String filePath = "template/xuat_phan_bo_hoa_don_atm_pos.xlsx";
        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();
        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheet("Xuat phan bo hoa don");
        int rowIndex = 5;
        int index = 0;
        String label = sheet.getRow(2).getCell(0).getStringCellValue();
        sheet.getRow(2).getCell(0).setCellValue(label.replace("$startTime", startTime).replace("$endTime", endTime));
        CellStyle cellStyle = normalCellStyle(workbook, HorizontalAlignment.LEFT, 1);
        for (IExportReportDay rowData : list) {
            sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
            Row row = sheet.createRow(rowIndex++);
            index++;
            Object[] cellValues = {
                    index,
                    rowData.getCostReceivingUnitCode(),
                    rowData.getReceivingUnit(),
                    formatBigDecimal(BigDecimal.valueOf(rowData.getBillAtm())),
                    formatBigDecimal(BigDecimal.valueOf(rowData.getBillPos())),
                    "Chi phí hóa đơn ATM POS"
            };
            populateRow(row, cellValues, cellStyle, workbook);
        }
        byte[] byteArray = convertWorkbookToByteArray(workbook);
        inputStream.close();
        workbook.close();
        return byteArray;
    }


    public byte[] exportReportDay2(String startTime, String endTime, List<Long> listWarehouseId) throws IOException {
        List<IExportReportDay2> list = rpPublicationDetailsRepository.getListReportDay2(convertDateFormat(startTime), convertDateFormat(endTime), listWarehouseId);

        String filePath = "template/xuat_kho_the_ke_toan.xlsx";
        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();
        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheet("HOAN PHI");
        int rowIndex = 1;
        CellStyle cellStyle = normalCellStyle(workbook);
        for (IExportReportDay2 rowData : list) {
            sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
            Row row = sheet.createRow(rowIndex++);
            Object[] cellValues = {
                    rowData.getCostReceivingUnitCode(),
                    rowData.getDate(),
                    "MB:VND1661200010001",
                    rowData.getDescription(),
                    rowData.getFeecode(),
                    formatBigDecimal(rowData.getSumTotalAmount()),
                    "",
                    "PB PHOI THE T9.24",
                    "",
                    "CDV",
                    rowData.getGlCode(),
                    rowData.getWarehouseCode(),
                    rowData.getWarehouseName()
            };
            for (int i = 0; i < cellValues.length; i++) {
                Cell cell = row.createCell(i);
                cell.setCellStyle(i == 5 ? normalCellStyle(workbook, HorizontalAlignment.RIGHT, 2) : cellStyle);
                cell.setCellValue((String) cellValues[i]);
            }

//            populateRow(row, cellValues, cellStyle);
        }
        byte[] byteArray = convertWorkbookToByteArray(workbook);
        inputStream.close();
        workbook.close();
        return byteArray;
    }

    @Override
    public byte[] exportReportMonth(List<Long> warehouseId, String month) throws IOException {
        // File tổng hợp gửi kinh doanh
        String fileLocation = new StringBuilder()
                .append(GlobalConstant.TEMPLATE_FILE_LOCATION)
                .append(GlobalConstant.BAO_CAO_XUAT_KHO_THEO_THANG)
                .toString();
        var lstJcb = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.JCB_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityJcb = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstJcb)) {
            codeQuantityJcb = lstJcb.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstVisa = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.VISA_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityVisa = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstVisa)) {
            codeQuantityVisa = lstVisa.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstActive = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.ACTIVE_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityActive = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstActive)) {
            codeQuantityActive = lstActive.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstVisaHi = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.VI_SAHI_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityVisaHi = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstVisaHi)) {
            codeQuantityVisaHi = lstVisaHi.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstCleaningAlcohol = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.CLEANING_ALCOHOL_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityCleaningAlcohol = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstCleaningAlcohol)) {
            codeQuantityCleaningAlcohol = lstCleaningAlcohol.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstMerchandise = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.MERCHANDISE_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityMerchandise = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstMerchandise)) {
            codeQuantityMerchandise = lstMerchandise.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var listDataCardRegularAndCardHi = rpInventoryRepositoryCustom.getDataTotalCardRegularAndCardHi(warehouseId, month);
        var listDataCardBlank = rpInventoryRepositoryCustom.getDataTotalCardBlank(warehouseId, month,
                codeQuantityActive, codeQuantityVisa, codeQuantityJcb, codeQuantityVisaHi,
                codeQuantityMerchandise, codeQuantityCleaningAlcohol);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Resource resource = new ClassPathResource(fileLocation);
        var byteData = resource.getContentAsByteArray();
        try (InputStream inputStream = new ByteArrayInputStream(byteData);
             Workbook workbook = new XSSFWorkbook(inputStream)) {
            if (CollectionUtils.isNotEmpty(listDataCardRegularAndCardHi)) {
                ///  Xử lý sheet 1 - 1.BK_Xuat_Phoi_AP
                Sheet sheet1 = workbook.getSheet("1.BK_Xuat_Phoi_AP");
                if (Objects.isNull(sheet1)) {
                    sheet1 = workbook.createSheet("1.BK_Xuat_Phoi_AP");
                }
                int currentRowIndex = 8; /// bắt đầu fill từ row 9 (Lùi 1 vì workbook đếm từ 0)
                var dataCardRegular = listDataCardRegularAndCardHi.stream()
                        .filter(Objects::nonNull)
                        .filter(e -> GlobalConstant.COMMON_CODE_THE_THUONG.equals(e.getCardLine()))
                        .toList();
                Row currentRow = sheet1.createRow(currentRowIndex);
                Cell currentCell = currentRow.createCell(0);
                /// Optimize
                var totalQuantityInAppHO = dataCardRegular.stream()
                        .filter(el -> Objects.nonNull(el.getTotalQuantityInAppHO()))
                        .mapToLong(DataTotalInventoryByMonth::getTotalQuantityInAppHO)
                        .sum();
                var totalQuantityInMK = dataCardRegular.stream()
                        .filter(el -> Objects.nonNull(el.getTotalQuantityInMK()))
                        . mapToLong(DataTotalInventoryByMonth::getTotalQuantityInMK)
                        .sum();
                var totalQuantityInHO = dataCardRegular.stream()
                        .filter(el -> Objects.nonNull(el.getTotalQuantityInHO()))
                        . mapToLong(DataTotalInventoryByMonth::getTotalQuantityInHO)
                        .sum();
                var totalQuantityError = dataCardRegular.stream()
                        .filter(el -> Objects.nonNull(el.getTotalQuantityError()))
                        . mapToLong(DataTotalInventoryByMonth::getTotalQuantityError)
                        .sum();
                var totalQuantityCardBlank = dataCardRegular.stream()
                        .filter(el -> Objects.nonNull(el.getTotalQuantityCardBlank()))
                        . mapToLong(DataTotalInventoryByMonth::getTotalQuantityCardBlank)
                        .sum();
                /// Dòng tổng Phôi thẻ thường
                currentCell.setCellValue("I");
                currentCell = currentRow.createCell(1);
                currentCell.setCellValue("Mã hàng");
                currentCell = currentRow.createCell(2);
                currentCell.setCellValue("Phôi thẻ thường");
                currentCell = currentRow.createCell(3);
                currentCell.setCellValue(totalQuantityInAppHO); /// value = SUM Số lượng thẻ InAPPHO
                currentCell = currentRow.createCell(4);
                currentCell.setCellValue(totalQuantityInMK); /// value = SUM Số lượng thẻ InMK
                currentCell = currentRow.createCell(5);
                currentCell.setCellValue(totalQuantityInHO); /// value = SUM Số lượng thẻ InHO
                currentCell = currentRow.createCell(6);
                currentCell.setCellValue(totalQuantityError); /// value = SUM Số lượng thẻ Error
                currentCell = currentRow.createCell(7);
                currentCell.setCellValue(totalQuantityCardBlank); /// value = SUM Số lượng thẻ Blank
                currentRowIndex++; /// nhảy 1 dòng
                /// Data thẻ thường
                if (CollectionUtils.isNotEmpty(dataCardRegular)) {
                    for (int i = 0; i < dataCardRegular.size(); i++) {
                        currentRow = sheet1.createRow(currentRowIndex);
                        Cell cellData = currentRow.createCell(0); /// STT
                        cellData.setCellValue(i + 1);
                        cellData = currentRow.createCell(1); /// Mã loại sản phẩm
                        cellData.setCellValue(dataCardRegular.get(i).getCardIssuerName());
                        cellData = currentRow.createCell(2); /// Danh mục hàng hóa
                        cellData.setCellValue(dataCardRegular.get(i).getNameCardPortal());
                        if (Objects.nonNull(dataCardRegular.get(i))
                                && Objects.nonNull(dataCardRegular.get(i).getTotalQuantityInAppHO())) {
                            cellData = currentRow.createCell(3); /// SLg thẻ thường + thẻ HI in kênh App tại HO
                            cellData.setCellValue(dataCardRegular.get(i).getTotalQuantityInAppHO());
                        }
                        if (Objects.nonNull(dataCardRegular.get(i))
                                && Objects.nonNull(dataCardRegular.get(i).getTotalQuantityInMK())) {
                            cellData = currentRow.createCell(4); /// SL in outsouce MK
                            cellData.setCellValue(dataCardRegular.get(i).getTotalQuantityInMK());
                        }
                        if (Objects.nonNull(dataCardRegular.get(i))
                                && Objects.nonNull(dataCardRegular.get(i).getTotalQuantityInHO())) {
                            cellData = currentRow.createCell(5); /// SL in theo Lô tại HO
                            cellData.setCellValue(dataCardRegular.get(i).getTotalQuantityInHO());
                        }
                        if (Objects.nonNull(dataCardRegular.get(i))
                                && Objects.nonNull(dataCardRegular.get(i).getTotalQuantityError())) {
                            cellData = currentRow.createCell(6); /// SL phôi lỗi hỏng test
                            cellData.setCellValue(dataCardRegular.get(i).getTotalQuantityError());
                        }
                        if (Objects.nonNull(dataCardRegular.get(i))
                                && Objects.nonNull(dataCardRegular.get(i).getTotalQuantityCardBlank())) {
                            cellData = currentRow.createCell(7); /// SL phôi trắng, vật tư xuất CN, tiếp cho SMB
                            cellData.setCellValue(dataCardRegular.get(i).getTotalQuantityCardBlank());
                        }
                        currentRowIndex++;/// nhảy 1 dòng
                    }
                }
                ///  Data Phôi thẻ Hi Collection
                var dataCardHi = new ArrayList<>(listDataCardRegularAndCardHi.stream()
                        .filter(Objects::nonNull)
                        .filter(e -> GlobalConstant.COMMON_CODE_THE_Hi.equals(e.getCardLine()))
                        .filter(e ->
                                GlobalConstant.COMMON_CODE_CARD_ISSUER_1.equals(e.getCardIssuer())
                                        || GlobalConstant.COMMON_CODE_CARD_ISSUER_2.equals(e.getCardIssuer())
                                        || GlobalConstant.COMMON_CODE_CARD_ISSUER_3.equals(e.getCardIssuer()))
                        .toList());
                /// Dòng tổng Phôi thẻ Hi Collection
                currentRow = sheet1.createRow(currentRowIndex);
                currentCell = currentRow.createCell(0);
                currentCell.setCellValue("II");
                currentCell = currentRow.createCell(1);
                currentCell.setCellValue("Mã hàng");
                currentCell = currentRow.createCell(2);
                currentCell.setCellValue("Phôi thẻ Hi Collection");
                currentCell = currentRow.createCell(3);
                currentCell.setCellValue(dataCardHi.stream()
                        .filter(el -> Objects.nonNull(el.getTotalQuantityInAppHO()))
                        . mapToLong(DataTotalInventoryByMonth::getTotalQuantityInAppHO)
                        .sum()); /// value = SUM Số lượng thẻ InAPPHO
                currentCell = currentRow.createCell(4);
                currentCell.setCellValue(dataCardHi.stream()
                        .filter(el -> Objects.nonNull(el.getTotalQuantityInMK()))
                        . mapToLong(DataTotalInventoryByMonth::getTotalQuantityInMK)
                        .sum()); /// value = SUM Số lượng thẻ InMK
                currentCell = currentRow.createCell(5);
                currentCell.setCellValue(dataCardHi.stream()
                        .filter(el -> Objects.nonNull(el.getTotalQuantityInHO()))
                        . mapToLong(DataTotalInventoryByMonth::getTotalQuantityInHO)
                        .sum()); /// value = SUM Số lượng thẻ InHO
                currentCell = currentRow.createCell(6);
                currentCell.setCellValue(dataCardHi.stream()
                        .filter(el -> Objects.nonNull(el.getTotalQuantityError()))
                        . mapToLong(DataTotalInventoryByMonth::getTotalQuantityError)
                        .sum()); /// value = SUM Số lượng thẻ Error
                currentCell = currentRow.createCell(7);
                currentCell.setCellValue(dataCardHi.stream()
                        .filter(el -> Objects.nonNull(el.getTotalQuantityCardBlank()))
                        . mapToLong(DataTotalInventoryByMonth::getTotalQuantityCardBlank)
                        .sum()); /// value = SUM Số lượng thẻ Blank
                currentRowIndex++; /// nhảy 1 dòng
                /// Data thẻ Hi Collection
                if (CollectionUtils.isNotEmpty(dataCardHi)) {
                    /// Optimize
                    Map<String, Long> mappingTotalQuantityInAppHO = dataCardHi.stream()
                            .collect(Collectors.groupingBy(
                                    DataTotalInventoryByMonth::getCardIssuer,              // key: cardIssuer
                                    Collectors.summingLong(item ->
                                            item.getTotalQuantityInAppHO() == null ? 0L : item.getTotalQuantityInAppHO()
                                    )                                                     // value: sum(totalQuantityInAppHO)
                            ));
                    Map<String, Long> mappingTotalQuantityInMK = dataCardHi.stream()
                            .collect(Collectors.groupingBy(
                                    DataTotalInventoryByMonth::getCardIssuer,              // key: cardIssuer
                                    Collectors.summingLong(item ->
                                            item.getTotalQuantityInMK() == null ? 0L : item.getTotalQuantityInMK()
                                    )                                                     // value: sum(totalQuantityInAppHO)
                            ));
                    Map<String, Long> mappingTotalQuantityInHO = dataCardHi.stream()
                            .collect(Collectors.groupingBy(
                                    DataTotalInventoryByMonth::getCardIssuer,              // key: cardIssuer
                                    Collectors.summingLong(item ->
                                            item.getTotalQuantityInHO() == null ? 0L : item.getTotalQuantityInHO()
                                    )                                                     // value: sum(totalQuantityInAppHO)
                            ));
                    Map<String, Long> mappingTotalQuantityError = dataCardHi.stream()
                            .collect(Collectors.groupingBy(
                                    DataTotalInventoryByMonth::getCardIssuer,              // key: cardIssuer
                                    Collectors.summingLong(item ->
                                            item.getTotalQuantityError() == null ? 0L : item.getTotalQuantityError()
                                    )                                                     // value: sum(totalQuantityInAppHO)
                            ));
                    Map<String, Long> mappingTotalQuantityCardBlank = dataCardHi.stream()
                            .collect(Collectors.groupingBy(
                                    DataTotalInventoryByMonth::getCardIssuer,              // key: cardIssuer
                                    Collectors.summingLong(item ->
                                            item.getTotalQuantityCardBlank() == null ? 0L : item.getTotalQuantityCardBlank()
                                    )                                                     // value: sum(totalQuantityInAppHO)
                            ));
                    for (int i = 0; i < 3; i++) {
                        String filterValue = switch (i) {
                            case 0 -> GlobalConstant.COMMON_CODE_CARD_ISSUER_1;
                            case 1 -> GlobalConstant.COMMON_CODE_CARD_ISSUER_2;
                            case 2 -> GlobalConstant.COMMON_CODE_CARD_ISSUER_3;
                            default -> "";
                        };
                        String cardValue = switch (i) {
                            case 0 -> "Visa";
                            case 1 -> "JCB";
                            case 2 -> "Master";
                            default -> "";
                        };
                        currentRow = sheet1.createRow(currentRowIndex);
                        Cell cellData = currentRow.createCell(0); /// STT
                        cellData.setCellValue(i + 1);
                        cellData = currentRow.createCell(1); /// Mã loại sản phẩm
                        cellData.setCellValue(cardValue);
                        cellData = currentRow.createCell(2); /// Danh mục hàng hóa
                        cellData.setCellValue(cardValue);
                        cellData = currentRow.createCell(3); /// SLg thẻ thường + thẻ HI in kênh App tại HO
                        cellData.setCellValue(mappingTotalQuantityInAppHO.getOrDefault(filterValue,0L)); /// value = SUM Số lượng thẻ InAppHO với filter
                        cellData = currentRow.createCell(4); /// SL in outsouce MK
                        cellData.setCellValue(mappingTotalQuantityInMK.getOrDefault(filterValue,0L)); /// value = SUM Số lượng thẻ InMK với filter
                        cellData = currentRow.createCell(5); /// SL in theo Lô tại HO
                        cellData.setCellValue(mappingTotalQuantityInHO.getOrDefault(filterValue,0L)); /// value = SUM Số lượng thẻ InHO với filter
                        cellData = currentRow.createCell(6); /// SL phôi lỗi hỏng test
                        cellData.setCellValue(mappingTotalQuantityError.getOrDefault(filterValue,0L)); /// value = SUM Số lượng thẻ Error với filter
                        cellData = currentRow.createCell(7); /// SL phôi trắng, vật tư xuất CN, tiếp cho SMB
                        cellData.setCellValue(mappingTotalQuantityCardBlank.getOrDefault(filterValue,0L)); /// value = SUM Số lượng thẻ Blank với filter
                        currentRowIndex++;/// nhảy 1 dòng
                    }
                    /// Tự động điều chỉnh độ rộng cột Sheet 1
                    for (int i = 0; i < 4; i++) {
                        sheet1.autoSizeColumn(i);
                    }
                    ///  Xử lý sheet 2 - 2.Card_Hi
                    Sheet sheet2 = workbook.getSheet("2.Card_Hi");
                    if (Objects.isNull(sheet2)) {
                        sheet2 = workbook.createSheet("2.Card_Hi");
                    }
                    /// Phần Tổng cộng trên cùng (Từ B4 -> G7)
                    Map<String, Long> mappingTotalAll = dataCardHi.stream()
                            .collect(Collectors.groupingBy(
                                            DataTotalInventoryByMonth::getCardIssuer,              // key: cardIssuer
                                            Collectors.summingLong(data ->
                                                    (Objects.nonNull(data.getTotalQuantityInAppHO())?data.getTotalQuantityInAppHO():0)
                                                            + (Objects.nonNull(data.getTotalQuantityInMK())?data.getTotalQuantityInMK():0)
                                                            + (Objects.nonNull(data.getTotalQuantityInHO())?data.getTotalQuantityInHO():0)
                                                            + (Objects.nonNull(data.getTotalQuantityError())?data.getTotalQuantityError():0))
                                    )
                            );
                    int indexRowSum = 3 ; /// bắt đầu fill từ row 4 (Lùi 1 vì workbook đếm từ 0)
                    Row rowSumSheet2 = sheet2.createRow(indexRowSum);
                    for (int i = 0; i < 4; i++) {
                        String filterValue = switch (i) {
                            case 0 -> GlobalConstant.COMMON_CODE_CARD_ISSUER_1;
                            case 1 -> GlobalConstant.COMMON_CODE_CARD_ISSUER_2;
                            case 2 -> GlobalConstant.COMMON_CODE_CARD_ISSUER_3;
                            case 3 -> "Grand Total";
                            default -> "";
                        };
                        String cardValue = switch (i) {
                            case 0 -> "Visa";
                            case 1 -> "JCB";
                            case 2 -> "Master";
                            case 3 -> "Grand Total";
                            default -> "";
                        };
                        rowSumSheet2 = sheet2.createRow(indexRowSum);
                        Cell cellData = rowSumSheet2.createCell(1); /// Mã loại sản phẩm
                        cellData.setCellValue(cardValue);
                        cellData = currentRow.createCell(2); ///  Sum of in mk
                        if (filterValue.equals("Grand Total")) {
                            cellData.setCellValue(mappingTotalQuantityInMK.values().stream()
                                    .mapToLong(Long::longValue).sum()); /// value = SUM Số lượng thẻ InMK với filter
                        } else {
                            cellData.setCellValue(mappingTotalQuantityInMK.getOrDefault(filterValue,0L)); /// value = SUM Số lượng thẻ InMK với filter
                        }
                        cellData.setCellValue(3); ///  Sum of in lô HO
                        if (filterValue.equals("Grand Total")) {
                            cellData.setCellValue(mappingTotalQuantityInHO.values().stream()
                                    .mapToLong(Long::longValue).sum()); /// value = SUM Số lượng thẻ InMK với filter
                        } else {
                            cellData.setCellValue(mappingTotalQuantityInHO.getOrDefault(filterValue,0L)); /// value = SUM Số lượng thẻ InMK với filter
                        }
                        cellData.setCellValue(4); /// Sum of in APP HO
                        if (filterValue.equals("Grand Total")) {
                            cellData.setCellValue(mappingTotalQuantityInAppHO.values().stream()
                                    .mapToLong(Long::longValue).sum()); /// value = SUM Số lượng thẻ InMK với filter
                        } else {
                            cellData.setCellValue(mappingTotalQuantityInAppHO.getOrDefault(filterValue,0L)); /// value = SUM Số lượng thẻ InMK với filter
                        }
                        cellData.setCellValue(5); ///  Sum of in lỗi
                        if (filterValue.equals("Grand Total")) {
                            cellData.setCellValue(mappingTotalQuantityError.values().stream()
                                    .mapToLong(Long::longValue).sum()); /// value = SUM Số lượng thẻ InMK với filter
                        } else {
                            cellData.setCellValue(mappingTotalQuantityError.getOrDefault(filterValue,0L)); /// value = SUM Số lượng thẻ InMK với filter
                        }
                        cellData.setCellValue(6); ///  Sum of tổng
                        if (filterValue.equals("Grand Total")) {
                            cellData.setCellValue(mappingTotalAll.values().stream()
                                    .mapToLong(Long::longValue).sum()); /// value = SUM Số lượng thẻ InMK với filter
                        } else {
                            cellData.setCellValue(mappingTotalAll.getOrDefault(filterValue,0L)); /// value = SUM Số lượng thẻ InMK với filter
                        }
                        indexRowSum++;/// nhảy 1 dòng
                    }
                    /// Phần Data chi tiết (Từ A11 -> ~~)
                    int dataRowIndexSheet2 = 10; /// bắt đầu fill từ row 11 (Lùi 1 vì workbook đếm từ 0)
                    dataCardHi.sort(Comparator.comparing(DataTotalInventoryByMonth::getCardIssuer));
                    Row rowDataSheet2 = sheet2.createRow(dataRowIndexSheet2);
                    for (int i = 0; i < dataCardHi.size(); i++) {
                        rowDataSheet2 = sheet1.createRow(dataRowIndexSheet2);
                        Cell cellData = rowDataSheet2.createCell(0); /// STT
                        cellData.setCellValue(i + 1);
                        cellData = rowDataSheet2.createCell(1); /// Mã loại sản phẩm
                        cellData.setCellValue(dataCardHi.get(i).getCardIssuerName());
                        cellData = rowDataSheet2.createCell(2); /// Danh mục hàng hóa
                        cellData.setCellValue(dataCardHi.get(i).getNameCardPortal());
                        if (Objects.nonNull(dataCardHi.get(i))
                                && Objects.nonNull(dataCardHi.get(i).getTotalQuantityInMK())) {
                            cellData = rowDataSheet2.createCell(3); /// in mk
                            cellData.setCellValue(dataCardHi.get(i).getTotalQuantityInMK());
                        }
                        if (Objects.nonNull(dataCardHi.get(i))
                                && Objects.nonNull(dataCardHi.get(i).getTotalQuantityInHO())) {
                            cellData = rowDataSheet2.createCell(4); /// in lô HO
                            cellData.setCellValue(dataCardHi.get(i).getTotalQuantityInHO());
                        }
                        if (Objects.nonNull(dataCardHi.get(i))
                                && Objects.nonNull(dataCardHi.get(i).getTotalQuantityInAppHO())) {
                            cellData = rowDataSheet2.createCell(5); /// in APP HO
                            cellData.setCellValue(dataCardHi.get(i).getTotalQuantityInAppHO());
                        }
                        if (Objects.nonNull(dataCardHi.get(i))
                                && Objects.nonNull(dataCardHi.get(i).getTotalQuantityError())) {
                            cellData = rowDataSheet2.createCell(6); /// in lỗi
                            cellData.setCellValue(dataCardHi.get(i).getTotalQuantityError());
                        }
                        cellData = rowDataSheet2.createCell(7); /// tổng xuất
                        cellData.setCellValue(
                                (Objects.nonNull(dataCardHi.get(i).getTotalQuantityInMK())?dataCardHi.get(i).getTotalQuantityInMK():0)
                                        + (Objects.nonNull(dataCardHi.get(i).getTotalQuantityInHO())?dataCardHi.get(i).getTotalQuantityInHO():0)
                                        + (Objects.nonNull(dataCardHi.get(i).getTotalQuantityInAppHO())?dataCardHi.get(i).getTotalQuantityInAppHO():0)
                                        + (Objects.nonNull(dataCardHi.get(i).getTotalQuantityError())?dataCardHi.get(i).getTotalQuantityError():0)
                        );
                        dataRowIndexSheet2++;/// nhảy 1 dòng
                    }
                }
            }
            if (CollectionUtils.isNotEmpty(listDataCardBlank)) {
                ///  Xử lý sheet 3 - 3.Card_Blank
                Sheet sheet3 = workbook.getSheet("3.Card_Blank");
                if (Objects.isNull(sheet3)) {
                    sheet3 = workbook.createSheet("3.Card_Blank");
                }
                /// Phần Data chi tiết (Từ A11 -> I~~)
                int dataRowIndexSheet3 = 5; /// bắt đầu fill từ row 6 (Lùi 1 vì workbook đếm từ 0)
                Row currentRowSheet3 = sheet3.createRow(dataRowIndexSheet3);
                for (int i = 0; i < listDataCardBlank.size(); i++) {
                    currentRowSheet3 = sheet3.createRow(dataRowIndexSheet3);
                    Cell cellData = currentRowSheet3.createCell(0); /// STT
                    cellData.setCellValue(i + 1);
                    cellData = currentRowSheet3.createCell(1); /// Tên CN
                    cellData.setCellValue(listDataCardBlank.get(i).getToWarehouseName());
                    cellData = currentRowSheet3.createCell(2); /// Ngày cấp
                    cellData.setCellValue(listDataCardBlank.get(i).getCreatedDTG());
                    if (Objects.nonNull(listDataCardBlank.get(i))
                            && Objects.nonNull(listDataCardBlank.get(i).getTotalActivePlus())) {
                        cellData = currentRowSheet3.createCell(3); /// Active Plus
                        cellData.setCellValue(listDataCardBlank.get(i).getTotalActivePlus());
                    }
                    if (Objects.nonNull(listDataCardBlank.get(i))
                            && Objects.nonNull(listDataCardBlank.get(i).getTotalModernYouth())) {
                        cellData = currentRowSheet3.createCell(4); /// Visa Credit Modern Youth
                        cellData.setCellValue(listDataCardBlank.get(i).getTotalModernYouth());
                    }
                    if (Objects.nonNull(listDataCardBlank.get(i))
                            && Objects.nonNull(listDataCardBlank.get(i).getTotalJCB())) {
                        cellData = currentRowSheet3.createCell(5); /// Phôi JCB Hi Bạc
                        cellData.setCellValue(listDataCardBlank.get(i).getTotalJCB());
                    }
                    if (Objects.nonNull(listDataCardBlank.get(i))
                            && Objects.nonNull(listDataCardBlank.get(i).getTotalVisaHi())) {
                        cellData = currentRowSheet3.createCell(6); /// Phôi Visa Hi Bạc
                        cellData.setCellValue(listDataCardBlank.get(i).getTotalVisaHi());
                    }
                    if (Objects.nonNull(listDataCardBlank.get(i))
                            && Objects.nonNull(listDataCardBlank.get(i).getTotalPrinterInk())) {
                        cellData = currentRowSheet3.createCell(7); /// Băng Mực Máy in thẻ
                        cellData.setCellValue(listDataCardBlank.get(i).getTotalPrinterInk());
                    }
                    if (Objects.nonNull(listDataCardBlank.get(i))
                            && Objects.nonNull(listDataCardBlank.get(i).getTotalCardPrinter())) {
                        cellData = currentRowSheet3.createCell(8); /// Thẻ lau cồn máy in thẻ
                        cellData.setCellValue(listDataCardBlank.get(i).getTotalCardPrinter());
                    }
                    dataRowIndexSheet3++;/// nhảy 1 dòng
                }
                /// Xử lý dòng tổng (Từ D~~ -> I~~)
                /// Bắt đầu từ dòng D ngay tiếp theo của dòng data trên
                Row rowSumSheet3 = sheet3.createRow(dataRowIndexSheet3);
                Cell cellSumSheet3 = rowSumSheet3.createCell(3); /// Active Plus
                cellSumSheet3.setCellValue(listDataCardBlank.stream()
                        .filter(el -> Objects.nonNull(el.getTotalActivePlus()))
                        . mapToLong(DataTotalInventoryByMonth::getTotalActivePlus)
                        .sum());
                cellSumSheet3 = rowSumSheet3.createCell(4); /// Visa Credit Modern Youth
                cellSumSheet3.setCellValue(listDataCardBlank.stream()
                        .filter(el -> Objects.nonNull(el.getTotalModernYouth()))
                        . mapToLong(DataTotalInventoryByMonth::getTotalModernYouth)
                        .sum());
                cellSumSheet3 = rowSumSheet3.createCell(5); /// Phôi JCB Hi Bạc
                cellSumSheet3.setCellValue(listDataCardBlank.stream()
                        .filter(el -> Objects.nonNull(el.getTotalJCB()))
                        . mapToLong(DataTotalInventoryByMonth::getTotalJCB)
                        .sum());
                cellSumSheet3 = rowSumSheet3.createCell(6); /// Phôi Visa Hi Bạc
                cellSumSheet3.setCellValue(listDataCardBlank.stream()
                        .filter(el -> Objects.nonNull(el.getTotalVisaHi()))
                        . mapToLong(DataTotalInventoryByMonth::getTotalVisaHi)
                        .sum());
                cellSumSheet3 = rowSumSheet3.createCell(7); /// Băng Mực Máy in thẻ
                cellSumSheet3.setCellValue(listDataCardBlank.stream()
                        .filter(el -> Objects.nonNull(el.getTotalPrinterInk()))
                        . mapToLong(DataTotalInventoryByMonth::getTotalPrinterInk)
                        .sum());
                cellSumSheet3 = rowSumSheet3.createCell(8); /// Thẻ lau cồn máy in thẻ
                cellSumSheet3.setCellValue(listDataCardBlank.stream()
                        .filter(el -> Objects.nonNull(el.getTotalCardPrinter()))
                        . mapToLong(DataTotalInventoryByMonth::getTotalCardPrinter)
                        .sum());

            }
            // 5. Ghi workbook ra file
            workbook.write(outputStream);
        } catch (IOException e) {
            log.error(MessageConstant.LOI_GENERATE_FILE, e);
        } catch (Exception e) {
            log.error(MessageConstant.LOI_GENERATE_FILE, e);
        }
        return outputStream.toByteArray();
    }

    @Override
    public byte[] exportInventoryPrint(List<Long> warehouseIds, String dateTo) throws IOException {
        if (!isValidDateFormat(dateTo)) {
            throw new ApplicationException("Không đúng định dạng thời gian");
        }
        var lstVisaHi = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.VI_SAHI_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        String codeQuantityVisaHi = (lstVisaHi != null && !lstVisaHi.isEmpty()) ? lstVisaHi.get(0).getCode() : "";
        var lstActive = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.ACTIVE_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        String codeQuantityActive = (lstActive != null && !lstActive.isEmpty()) ? lstActive.get(0).getCode() : "";
        var lstVisa = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.VISA_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        String codeQuantityVisa = (lstVisa != null && !lstVisa.isEmpty()) ? lstVisa.get(0).getCode() : "";
        var lstJcb = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.JCB_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        String codeQuantityJcb = (lstJcb != null && !lstJcb.isEmpty()) ? lstJcb.get(0).getCode() : "";
        List<String> codeThe = new ArrayList<>();
        if (Strings.isNotBlank(codeQuantityVisaHi)) {
            codeThe.add(codeQuantityVisaHi);
        }
        if (Strings.isNotBlank(codeQuantityActive)) {
            codeThe.add(codeQuantityActive);
        }
        if (Strings.isNotBlank(codeQuantityVisa)) {
            codeThe.add(codeQuantityVisa);
        }
        if (Strings.isNotBlank(codeQuantityJcb)) {
            codeThe.add(codeQuantityJcb);
        }

        String datePlus = plusDays(dateTo, 1);
        String[] dateParts = datePlus.split("-");
        String year = dateParts[0];
        String month = dateParts[1];
        String day = dateParts[2];
        List<IReportInventoryPrint> list = rpInventoryRepository.getListReportInventoryPrint(warehouseIds, dateTo, codeThe);

        String filePath = "template/KIEMKE_BIEN_BAN_KIEM_KE_PHOI_IN_SMB.docx";

        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();

        InputStream inputStream = new ByteArrayInputStream(byteData);
        XWPFDocument document = new XWPFDocument(inputStream);
        List<XWPFTable> tables = document.getTables();

        if (!tables.isEmpty()) {

            XWPFTable table = tables.get(0);
            int rowsToRemove = table.getNumberOfRows();
            for (int i = rowsToRemove - 1; i > 1; i--) {
                table.removeRow(i);
            }

            for (IReportInventoryPrint data : list) {
                XWPFTableRow newRow = table.createRow();
                newRow.getCell(0).setText(data.getCommodityCodeL2());
                newRow.getCell(1).setText(data.getCommodityNameL2());
                newRow.getCell(2).setText("");
                newRow.getCell(3).setText(String.valueOf(data.getSumQuantity()));
                newRow.createCell().setText("");
                newRow.createCell().setText("");
                newRow.createCell().setText("");
                newRow.createCell().setText("");
            }
        }

        for (XWPFParagraph paragraph : document.getParagraphs()) {
            String text = paragraph.getText();

            if (text.contains("$DAY")) {
                text = text.replace("$DAY", day);
                for (XWPFRun run : paragraph.getRuns()) {
                    run.setText("", 0);
                }
                paragraph.createRun().setText(text);
            }
            if (text.contains("$MONTH")) {
                text = text.replace("$MONTH", month);
                for (XWPFRun run : paragraph.getRuns()) {
                    run.setText("", 0);
                }
                paragraph.createRun().setText(text);
            }
            if (text.contains("$YEAR")) {
                text = text.replace("$YEAR", year);
                for (XWPFRun run : paragraph.getRuns()) {
                    run.setText("", 0);
                }
                paragraph.createRun().setText(text);
            }
        }

        byte[] documentBytes = convertDocumentToByteArray(document);
        document.close();
        inputStream.close();
        return documentBytes;

    }

    private String plusDays(String inputDate, int days) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate date = LocalDate.parse(inputDate, formatter);
        LocalDate newDate = date.plusDays(days);
        return newDate.format(formatter);
    }

    public static String convertDateFormat(String dateStr) {
        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        LocalDate date = LocalDate.parse(dateStr, inputFormatter);

        return date.format(outputFormatter);
    }


    public static boolean isValidDateFormat(String date) {
        String regex = "^\\d{4}-\\d{2}-\\d{2}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(date);
        return matcher.matches();
    }

    public static void setCellFontSize(XWPFTableCell cell, int fontSize) {
        XWPFParagraph paragraph = cell.getParagraphArray(0);
        if (paragraph == null) {
            paragraph = cell.addParagraph();
        }
        XWPFRun run = paragraph.createRun();
        run.setFontSize(fontSize);
    }

    public static byte[] convertDocumentToByteArray(XWPFDocument document) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            document.write(baos);
            return baos.toByteArray();
        }
    }

    private void extractedHeader(Sheet sheet, String request, List<RpWarehouse> warehouse) {
        Workbook workbook = sheet.getWorkbook();

        // Tạo font Times New Roman
        Font timesFont = workbook.createFont();
        timesFont.setFontName("Times New Roman");
        timesFont.setFontHeightInPoints((short) 12); // bạn có thể thay size theo nhu cầu

        // Tạo CellStyle dùng font này
        CellStyle timesStyle = workbook.createCellStyle();
        timesStyle.setFont(timesFont);

        // --- Ngày báo cáo ---
        Row rowDate = sheet.createRow(5);
        Cell dateCell = rowDate.createCell(0);
        dateCell.setCellValue(request);
        dateCell.setCellStyle(timesStyle); // áp font

        // --- Chuẩn bị dữ liệu warehouse ---
        String glCode = Strings.join(warehouse.stream().filter(Objects::nonNull)
                .filter(el -> Strings.isNotBlank(el.getGLCode())).map(RpWarehouse::getGLCode).toList(), ';');
        String code = Strings.join(warehouse.stream().filter(Objects::nonNull)
                .filter(el -> Strings.isNotBlank(el.getCode())).map(RpWarehouse::getCode).toList(), ';');
        String name = Strings.join(warehouse.stream().filter(Objects::nonNull)
                .filter(el -> Strings.isNotBlank(el.getName())).map(RpWarehouse::getName).toList(), ';');
        glCode = truncate(glCode, 35);
        code = truncate(code, 70);
        name = truncate(name, 120);

        // --- Mã khối/chi nhánh/PGD ---
        Row rowWarehouseName = sheet.createRow(7);
        Cell warehouseNameCell1 = rowWarehouseName.createCell(0);
        warehouseNameCell1.setCellValue("Mã khối/ chi nhánh/PGD");
        warehouseNameCell1.setCellStyle(timesStyle);

        Cell warehouseNameCell2 = rowWarehouseName.createCell(2);
        warehouseNameCell2.setCellValue(glCode);
        warehouseNameCell2.setCellStyle(timesStyle);

        // --- Mã kho ---
        Row rowWarehouseCode = sheet.createRow(8);
        Cell warehouseCodeCell1 = rowWarehouseCode.createCell(0);
        warehouseCodeCell1.setCellValue("Mã kho");
        warehouseCodeCell1.setCellStyle(timesStyle);

        Cell warehouseCodeCell = rowWarehouseCode.createCell(2);
        warehouseCodeCell.setCellValue(code);
        warehouseCodeCell.setCellStyle(timesStyle);

        // --- Tên kho ---
        Row rowGlCode = sheet.createRow(9);
        Cell glCodeCell1 = rowGlCode.createCell(0);
        glCodeCell1.setCellValue("Tên kho");
        glCodeCell1.setCellStyle(timesStyle);

        Cell glCodeCell = rowGlCode.createCell(2);
        glCodeCell.setCellValue(name);
        glCodeCell.setCellStyle(timesStyle);
    }


    private byte[] convertWorkbookToByteArray(Workbook workbook) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } finally {
            outputStream.close();
        }
    }

    public String formatEndDate(String endDate) {
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy");
        try {
            Date date = inputFormat.parse(endDate);
            return outputFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
            return endDate; // Trả về ngày gốc nếu xảy ra lỗi
        }
    }

    @Override
    public Page<RpWarehouseResponse> findAllWarehouse(RpWarehouseSearchRequest request) {
        log.info("Begin search Warehosue with name: {}", request.getName());
        try {
            return rpWarehouseRepositoryCustom.findAllWarehouse(request);
        } catch (Exception e) {
            log.error("Error while searching findByWarehouse: ", e);
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }

    @Override
    public Page<RpInventoryResponse> findAllInventoryInWarehouse(RpInventorySearchRequest request) {
        log.info("Begin search Warehosue with name: {}", request.getCommodityNameL2());
        try {
            return rpInventoryRepositoryCustom.findAllInventoryInWarehouse(request);
        } catch (Exception e) {
            log.error("Error while searching findByWarehouse: ", e);
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }

    @Override
    public byte[] exportReportInventoryAccounting(InventoryAccountingRequest request) throws IOException {
        try {
            // Validate input
            if (request.getCommodityTypeCategoryInWarehouse() == null || request.getCommodityTypeCategoryInWarehouse().isEmpty()) {
                throw new ApplicationException("WAREHOUSE_ID_REQUIRED");
            }
            if (request.getEndDate() == null) {
                throw new ApplicationException("END_DATE_REQUIRED");
            }

            // Gộp danh sách warehouseId và commodityTypeCategoryIds
            Set<Integer> warehouseIds = new HashSet<>();
            Set<Integer> allCommodityTypeCategoryIds = new HashSet<>();
            List<String> warehouseNames = new ArrayList<>();
            List<String> warehouseCodes = new ArrayList<>();
            for (CommodityTypeCategoryInWarehouse warehouseInfo : request.getCommodityTypeCategoryInWarehouse()) {
                warehouseIds.add(warehouseInfo.getWarehouseId());
                RpWarehouse warehouse = rpWarehouseRepository.findById(warehouseInfo.getWarehouseId())
                        .orElseThrow(() -> new ApplicationException("WAREHOUSE_NOT_FOUND"));

                warehouseNames.add(warehouse.getName());
                warehouseCodes.add(warehouse.getCode());
                if (warehouseInfo.getCommodityTypeCategoryIds() == null || warehouseInfo.getCommodityTypeCategoryIds().isEmpty()) {
                    // Lấy tất cả các commodityTypeCategoryIds nếu không được truyền
                    allCommodityTypeCategoryIds.addAll(rpInventoryRepository.findCommodityTypeCategoryIdsByWarehouseId(warehouseInfo.getWarehouseId()));
                } else {
                    allCommodityTypeCategoryIds.addAll(warehouseInfo.getCommodityTypeCategoryIds());
                }
            }

            // Gọi query với danh sách tổng hợp
            List<IReportInventoryAccounting> responses = rpInventoryRepository.getInventoryAccountingReport(
                    warehouseIds,
                    allCommodityTypeCategoryIds,
                    request.getEndDate()
            );

            if (responses.isEmpty()) {
                throw new ApplicationException("NO_DATA");
            }

            // Đọc file template Excel
            String filePath = "template/export/BC_QL_PHOI_AN_PHAM_KE_TOAN.xlsx";
            Resource resource = new ClassPathResource(filePath);
            log.info("Template file exists: {}", resource.exists());
            log.info("Template file path: {}", resource.getFile().getAbsolutePath());
            var byteData = resource.getContentAsByteArray();
            InputStream inputStream = new ByteArrayInputStream(byteData);
            Workbook workbook = new XSSFWorkbook(inputStream);
            Sheet sheet = workbook.getSheetAt(0);

            // Tạo các style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerFont.setFontName("Times New Roman");
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle cellStyle = normalCellStyleInventoryAccounting(workbook);

            // Thêm ngày tháng
            Row dateRow = sheet.getRow(5);
            Cell dateCell = dateRow.getCell(0);
            dateCell.setCellValue(String.format("Ngày %02d tháng %02d năm %d",
                    request.getEndDate().getDayOfMonth(),
                    request.getEndDate().getMonthValue(),
                    request.getEndDate().getYear()));

            CellStyle wrapTextStyle = workbook.createCellStyle();
            wrapTextStyle.setWrapText(true);
            // Thông tin warehouse
            Row warehouseCodeRow = sheet.getRow(8);
            Cell warehouseCodeCell = warehouseCodeRow.getCell(1);
            warehouseCodeCell.setCellValue(String.join("\n", warehouseCodes));
            warehouseCodeCell.setCellStyle(wrapTextStyle);

            Row warehouseNameRow = sheet.getRow(9);
            Cell warehouseNameCell = warehouseNameRow.getCell(1);
            warehouseNameCell.setCellValue(String.join("\n", warehouseNames));
            warehouseNameCell.setCellStyle(wrapTextStyle);

            int rowIndex = 12;
            int index = 1; // Bắt đầu STT từ 1
            BigDecimal totalQuantity = BigDecimal.ZERO;
            BigDecimal totalValue = BigDecimal.ZERO;

            // Thêm dữ liệu vào các dòng
            for (IReportInventoryAccounting rowData : responses) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) {
                    row = sheet.createRow(rowIndex);
                }
                rowIndex++;

                // Tạo và style các cell
                Cell[] cells = new Cell[14]; // 0-11: STT đến Ghi chú
                for (int i = 0; i < cells.length; i++) {
                    cells[i] = row.createCell(i);
                    cells[i].setCellStyle(cellStyle);
                }

                // Điền dữ liệu
                cells[0].setCellValue(index++);  // STT
                cells[1].setCellValue(rowData.getWarehouseCode());  // Mã kho
                cells[2].setCellValue(rowData.getWarehouseName());  // Ten kho
                cells[3].setCellValue(rowData.getCommodityCodeL1());  // Mã HHDV cấp 1
                cells[4].setCellValue(rowData.getCommodityNameL1());  // Tên HHDV cấp 1
                cells[5].setCellValue(rowData.getCommodityCodeL2());  // Mã HHDV cấp 2
                cells[6].setCellValue(rowData.getCommodityNameL2());  // Tên HHDV cấp 2
                cells[7].setCellValue(rowData.getUnit()); // ĐVT

                // Xử lý số liệu
                BigDecimal unitPrice = rowData.getUnitPrice() != null ? rowData.getUnitPrice() : BigDecimal.ZERO;
                BigDecimal quantity = BigDecimal.valueOf(rowData.getQuantity());
                BigDecimal totalAmount = rowData.getTotalAmount() != null ? rowData.getTotalAmount() : BigDecimal.ZERO;

                cells[8].setCellValue(unitPrice.doubleValue());  // Đơn giá
                cells[9].setCellValue(quantity.doubleValue());   // Số lượng
                cells[10].setCellValue(totalAmount.doubleValue()); // Thành tiền
                cells[11].setCellValue(""); // Ghi chú

                // Cộng dồn tổng
                totalQuantity = totalQuantity.add(quantity);
                totalValue = totalValue.add(totalAmount);
            }

            // Điền vào dòng tổng cộng có sẵn
            Row totalRow = sheet.getRow(rowIndex);
            if (totalRow == null) {
                totalRow = sheet.createRow(rowIndex);
            }
            CellStyle blueStyle = workbook.createCellStyle();
            blueStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            blueStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            blueStyle.setAlignment(HorizontalAlignment.CENTER);
            blueStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            for (int col = 0; col < 14; col++) {
                Cell cell = totalRow.getCell(col);
                if (cell == null) {
                    cell = totalRow.createCell(col);
                }
                cell.setCellStyle(blueStyle);
                if (col == 5) {
                    cell.setCellValue("TỔNG CỘNG");
                } else if (col == 9) {
                    cell.setCellValue(totalQuantity.doubleValue());
                } else if (col == 10) {
                    cell.setCellValue(totalValue.doubleValue());
                }
            }

            // Auto size các cột
            for (int col = 0; col < 12; col++) {
                sheet.autoSizeColumn(col);
            }

            // Convert workbook to byte array và cleanup
            byte[] documentBytes = convertWorkbookToByteArrayInventoryAccounting(workbook);
            workbook.close();
            inputStream.close();

            return documentBytes;
        } catch (Exception e) {
            log.error("Error exporting inventory accounting report: ", e);
            throw new ApplicationException("EXPORT_ERROR: " + e.getMessage());
        }
    }

    @Override
    public ReportCommonResponse findReportCommonItem() {
        ReportCommonResponse response = new ReportCommonResponse();
        var warehouseList = rpWarehouseRepository.findAllByDeleted(Constant.NO_DELETE).stream()
                .map(warehouse -> {
                    ReportCommonResponse.WarehouseResponse warehouseSaveDTO = new ReportCommonResponse.WarehouseResponse();
                    warehouseSaveDTO.setWarehouseId(warehouse.getWarehouseId());
                    warehouseSaveDTO.setWarehouseCode(warehouse.getCode());
                    warehouseSaveDTO.setWarehouseName(warehouse.getName());
                    return warehouseSaveDTO;
                })
                .toList();
        response.setWarehouses(warehouseList);
        List<ReportCommonResponse.CommodityTypeResponse> commodityTypeResponses = commodityTypeCategoryRepository.findAllByDeleted(Constant.NO_DELETE).stream()
                .map(commodity -> {
                    ReportCommonResponse.CommodityTypeResponse commodityType = new ReportCommonResponse.CommodityTypeResponse();
                    commodityType.setCommodityTypeCategoryId(commodity.getId());
                    commodityType.setCommodityTypeCode(commodity.getCode());
                    commodityType.setCommodityTypeName(commodity.getName());
                    commodityType.setCommodityTypeLevel(commodity.getLevel());
                    return commodityType;
                })
                .toList();
        response.setCommodityTypes(commodityTypeResponses);
        return response;
    }

    @Override
    public byte[] inventoryWorkpieceReport(ReportRequest request) throws IOException {
        var commodityTypeCategory = commodityTypeCategoryRepository.findById(request.getCommodityTypeCategoryId()).orElseThrow(() -> new ApplicationException("NOT_FOUND"));
        var warehouse = rpWarehouseRepository.findAllById(request.getWarehouseIds());
        String warehouseNames = warehouse.stream()
                .map(RpWarehouse::getName)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("\n"));
        List<IReportWorkpieceResponse> responses = rpWarehouseRepository.reportWorkpiece(request.getWarehouseIds(), request.getCommodityTypeCategoryId(), request.getEndDate());

        String filePath = "template/export/BC_KIEM_KE_PHOI_THE.xlsx";
        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();
        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheet("BCKK phoi");
        int rowIndex = 12;
        int index = 0;

        BigDecimal totalAvg = BigDecimal.ZERO;
        BigDecimal totalQuantity = BigDecimal.ZERO;
        BigDecimal totalValue = BigDecimal.ZERO;

        CellStyle cellStyleSum = sumCellStyle(workbook);
        CellStyle cellStyleCus = sumCellStyle(workbook);
        cellStyleCus.setFillForegroundColor(IndexedColors.WHITE.getIndex());
        CellStyle cellStyle = normalCellStyle(workbook);
        CellStyle numberStyle = getNumberStyle(sheet, workbook);

        Row rowDate = sheet.createRow(5);
        Cell dateCell = rowDate.createCell(0);
        dateCell.setCellValue("Ngày: " + formatEndDate(request.getEndDate()));
        dateCell.setCellStyle(cellStyleCus);

        Row rowWarehouseName = sheet.createRow(7);
        Cell warehouseNameCell1 = rowWarehouseName.createCell(0);
        warehouseNameCell1.setCellValue("Mã phôi thẻ: ");
        Cell warehouseNameCell2 = rowWarehouseName.createCell(1);
        warehouseNameCell2.setCellValue(commodityTypeCategory.getCode());

        Row rowWarehouseCode = sheet.createRow(8);
        Cell warehouseCodeCell1 = rowWarehouseCode.createCell(0);
        warehouseCodeCell1.setCellValue("Tên Phôi thẻ: ");
        Cell warehouseCodeCell = rowWarehouseCode.createCell(1);
        warehouseCodeCell.setCellValue(commodityTypeCategory.getName());

        Row rowGlCode = sheet.createRow(9);
        Cell glCodeCell1 = rowGlCode.createCell(0);
        glCodeCell1.setCellValue("Tên kho: ");
        Cell glCodeCell = rowGlCode.createCell(1);
        glCodeCell.setCellValue(warehouseNames);
        CellStyle wrapStyle = sheet.getWorkbook().createCellStyle();
        wrapStyle.setWrapText(true);
        wrapStyle.setAlignment(HorizontalAlignment.LEFT);
        wrapStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        glCodeCell.setCellStyle(wrapStyle);
        rowGlCode.setHeightInPoints((warehouseNames.split("\n").length + 1) * sheet.getDefaultRowHeightInPoints());
        sheet.autoSizeColumn(1);

        for (IReportWorkpieceResponse rowData : responses) {
            sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
            Row row = sheet.createRow(rowIndex++);
            index++;
            Cell cellStt = row.createCell(0);
            Cell cellDateRange = row.createCell(1);
            Cell cellTransferType = row.createCell(2);
            Cell cellGlCode = row.createCell(3);
            Cell cellWarehouseName = row.createCell(4);
            Cell cellActive = row.createCell(5);
            Cell cellVisa = row.createCell(6);
            Cell cellJcb = row.createCell(7);
            Cell cellJcbHi1 = row.createCell(8);
            Cell cellJcbHi2 = row.createCell(9);

            cellStt.setCellStyle(cellStyle);
            cellDateRange.setCellStyle(cellStyle);
            cellTransferType.setCellStyle(cellStyle);
            cellGlCode.setCellStyle(cellStyle);
            cellWarehouseName.setCellStyle(numberStyle);
            cellActive.setCellStyle(cellStyle);
            cellVisa.setCellStyle(cellStyle);
            cellJcb.setCellStyle(cellStyle);
            cellJcbHi1.setCellStyle(cellStyle);
            cellJcbHi2.setCellStyle(cellStyle);

            cellStt.setCellValue(index);
            cellDateRange.setCellValue(rowData.getWarehouseCode());
            cellTransferType.setCellValue(rowData.getWarehouseName());
            cellGlCode.setCellValue(rowData.getManagerId());
            cellWarehouseName.setCellValue(rowData.getAvgUnitPricePerQuantity());
            cellActive.setCellValue(rowData.getSumQuantity());
            cellVisa.setCellValue(rowData.getTotalValue());

            BigDecimal sumAvg;
            if (rowData.getAvgUnitPricePerQuantity() != null) {
                sumAvg = BigDecimal.valueOf(rowData.getAvgUnitPricePerQuantity());
                totalAvg = totalAvg.add(sumAvg);
            }

            BigDecimal quantitySum;
            if (rowData.getSumQuantity() != null) {
                quantitySum = BigDecimal.valueOf(rowData.getSumQuantity());
                totalQuantity = totalQuantity.add(quantitySum);
            }

            BigDecimal value;
            if (rowData.getTotalValue() != null) {
                try {
                    value = BigDecimal.valueOf(rowData.getTotalValue());
                    totalValue = totalValue.add(value);
                } catch (NumberFormatException e) {
                    // Xử lý lỗi nếu cần
                }
            }

        }
        sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
        Row totalRow = sheet.createRow(rowIndex);

        for (int i = 0; i <= 9; i++) {
            Cell cell = totalRow.createCell(i);
            cell.setCellStyle(cellStyleSum);
        }

        // Gán giá trị cho các ô
        totalRow.getCell(2).setCellValue("TỔNG CỘNG");
        totalRow.getCell(4).setCellValue(totalAvg.doubleValue());
        totalRow.getCell(5).setCellValue(totalQuantity.doubleValue());
        totalRow.getCell(6).setCellValue(totalValue.doubleValue());

        for (int col = 1; col <= 12; col++) {
            sheet.autoSizeColumn(col);
        }
        try {
            byte[] byteArray = convertWorkbookToByteArray(workbook);
            inputStream.close();
            workbook.close();
            return byteArray;
        } catch (IOException e) {
            e.printStackTrace();
        }

        byte[] documentBytes = convertWorkbookToByteArray(workbook);
        workbook.close();
        inputStream.close();
        return documentBytes;
    }

    @Override
    public byte[] exportCardErrorPrint(List<Long> warehouseId, String startTime, String endTime) throws IOException {
        List<IExportCardErrorPrint> list = rpPublicationDetailsRepository.getReportCardErrorPrint(warehouseId, convertDateFormat(startTime), convertDateFormat(endTime));
        String filePath = "template/Bang ke phoi an pham the loi hong trong qua trinh in dong goi.xlsx";
        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();
        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheet("Bảng kê phôi ấn phẩm lỗi hỏng");
        CellStyle borderStyle = normalCellStyle(workbook);
        CellStyle nobordeStyle = noBoderCellStyle(workbook);

//        borderStyle.setBorderTop(BorderStyle.THIN);
//        borderStyle.setBorderBottom(BorderStyle.THIN);
//        borderStyle.setBorderLeft(BorderStyle.THIN);
//        borderStyle.setBorderRight(BorderStyle.THIN);
//        borderStyle.setAlignment(HorizontalAlignment.CENTER);
//        borderStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        // Tạo style cho dòng tổng (viền, nền xám, chữ đậm)
        CellStyle totalStyle = sumCellStyle(workbook);
        Font totalFont = workbook.createFont();
        totalFont.setBold(true);
        totalStyle.setFont(totalFont);
        totalStyle.setBorderTop(BorderStyle.THIN);
        totalStyle.setBorderBottom(BorderStyle.THIN);
        totalStyle.setBorderLeft(BorderStyle.THIN);
        totalStyle.setBorderRight(BorderStyle.THIN);
        totalStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        totalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        totalStyle.setAlignment(HorizontalAlignment.CENTER);
        totalStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        // Định dạng ngày tháng cho tiêu đề
        sheet.getRow(5).getCell(0).setCellValue(String.format("Từ ngày %s đến ngày %s", startTime, endTime));
        sheet.getRow(5).getCell(0).setCellStyle(nobordeStyle); // Áp dụng viền cho ô tiêu đề

        int rowIndex = 8;
        int index = 0;
        Map<Integer, CatCommodityTypeCategoryAPI> mapLstHhLevel1 = new HashMap<>();
        try {
            CatCommodityTypeCategorySearchRequest requestApi = new CatCommodityTypeCategorySearchRequest();
            requestApi.setType(1);
            var lstHhLevel1 = pamsInventoryCommonClient.getCommodityTypeCategoryV2(requestApi).getData();
            mapLstHhLevel1 = lstHhLevel1.stream()
                    .filter(Objects::nonNull)
                    .filter(el->Objects.nonNull(el.getCommodityTypeCategoryID()))
                    .collect(Collectors.toMap(CatCommodityTypeCategoryAPI::getCommodityTypeCategoryID,
                            e->e,(e1,e2)->e1));
        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory_Common Error");
            log.error("Lỗi kết nối tới hệ thống PAMS_INVENTORY_COMMON : " + e.getMessage());
        }
        // Ghi dữ liệu chi tiết
        String codeL1= "";
        String nameL1= "";
        var normalCellStyleLeft = normalCellStyle(workbook,HorizontalAlignment.LEFT,1);
        var normalCellStyleCenter = normalCellStyle(workbook,HorizontalAlignment.CENTER,1);
        if (CollectionUtils.isNotEmpty(list)) {
            sheet.shiftRows(rowIndex, sheet.getLastRowNum(), list.size());
        }
        for (IExportCardErrorPrint rowData : list) {
            index++;
//            sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);

            Row row = sheet.createRow(rowIndex++);
            if (Objects.nonNull(mapLstHhLevel1.get(rowData.getParentID()))) {
                var dataMap = mapLstHhLevel1.get(rowData.getParentID());
                codeL1 = dataMap.getCode() != null ? dataMap.getCode() : "";
                nameL1 = dataMap.getName() != null ? dataMap.getName() : "";
            } else {
                codeL1 = "";
                nameL1 = "";
            }
            Object[] cellValues = {
                    index, // STT - A~0
                    rowData.getWarehouseCode(), // Mã kho - B~1
                    rowData.getWarehouseName(), // Tên kho - C~2
                    codeL1,
                    nameL1,
                    rowData.getCommodityCodeL2(), // Mã hàng L2 - D~3
                    rowData.getCommodityNameL2(), // Tên hàng L2 - E~4
                    rowData.getDefectiveMaterial() != null ? formatBigDecimal(BigDecimal.valueOf(rowData.getDefectiveMaterial())) : "0", // Phôi lỗi - F~5
                    rowData.getDamagedPrint() != null ? formatBigDecimal(BigDecimal.valueOf(rowData.getDamagedPrint())) : "0", // In hỏng - G~6
                    rowData.getTestLiveUatMaterial() != null ? formatBigDecimal(BigDecimal.valueOf(rowData.getTestLiveUatMaterial())) : "0", // Phôi test - H~7
                    rowData.getDamagedDuringPackaging() != null ? formatBigDecimal(BigDecimal.valueOf(rowData.getDamagedDuringPackaging())) : "0", // Hỏng đóng gói - I~8
                    rowData.getDesignChanges() != null ? formatBigDecimal(BigDecimal.valueOf(rowData.getDesignChanges())) : "0", // Thay đổi thiết kế - J~9
                    rowData.getOthers() != null ? formatBigDecimal(BigDecimal.valueOf(rowData.getOthers())) : "0", // Khác - K~10
                    rowData.getTotal() != null ? formatBigDecimal(BigDecimal.valueOf(rowData.getTotal())) : "0" // Tổng - L~11


            };

            // Áp dụng borderStyle cho tất cả các ô
            for (int i = 0; i < cellValues.length; i++) {
                Cell cell = row.createCell(i);
                cell.setCellValue(cellValues[i].toString());
                if (i >= 7) {
//                    cell.setCellValue(Integer.parseInt((StringUtils.isEmpty((String) cellValues[i]) ? 0 : cellValues[i]).toString()));
                    cell.setCellStyle(normalCellStyleLeft);
                    continue;
                }
                if (i == 0) {
                    cell.setCellStyle(normalCellStyleCenter);
                    continue;

                }

                cell.setCellStyle(borderStyle);
            }
        }

        // Áp dụng totalStyle cho dòng tổng
        Row totalRow = sheet.getRow(rowIndex) != null ? sheet.getRow(rowIndex) : sheet.createRow(rowIndex);
        for (int col = 0; col <= 13; col++) {
            Cell cell = totalRow.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            if (col == 0) {
                cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.CENTER, 1));
                continue;
            } else if (col >= 7) {
                cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.LEFT, 1));
                continue;

            } else {
                cell.setCellStyle(totalStyle);

            }
//            cell.setCellStyle(totalStyle);
        }

        // Tạo công thức SUM cho các cột số lượng (F~5 đến L~11)
//        totalRow.getCell(5, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
//                .setCellFormula("SUM(F" + startRow + ":F" + rowIndex + ")");
//        totalRow.getCell(6, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
//                .setCellFormula("SUM(G" + startRow + ":G" + rowIndex + ")");
//        totalRow.getCell(7, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
//                .setCellFormula("SUM(H" + startRow + ":H" + rowIndex + ")");
//        totalRow.getCell(8, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
//                .setCellFormula("SUM(I" + startRow + ":I" + rowIndex + ")");
//        totalRow.getCell(9, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
//                .setCellFormula("SUM(J" + startRow + ":J" + rowIndex + ")");
//        totalRow.getCell(10, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
//                .setCellFormula("SUM(K" + startRow + ":K" + rowIndex + ")");
//        totalRow.getCell(11, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
//                .setCellFormula("SUM(L" + startRow + ":L" + rowIndex + ")");

        BigDecimal totalDefectiveMaterial = list.stream()
                .map(t -> {
                    return BigDecimal.valueOf(t.getDefectiveMaterial() == null ? 0 : t.getDefectiveMaterial());
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalRow.getCell(7, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
                .setCellValue(formatBigDecimal(totalDefectiveMaterial));

        BigDecimal getDamagedPrint = list.stream()
                .map(t -> {
                    return BigDecimal.valueOf(t.getDamagedPrint() == null ? 0 : t.getDamagedPrint());
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalRow.getCell(8, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
                .setCellValue(formatBigDecimal(getDamagedPrint));

        BigDecimal getTestLiveUatMaterial = list.stream()
                .map(t -> {
                    return BigDecimal.valueOf(t.getTestLiveUatMaterial() == null ? 0 : t.getTestLiveUatMaterial());
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalRow.getCell(9, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
                .setCellValue(formatBigDecimal(getTestLiveUatMaterial));

        BigDecimal getDamagedDuringPackaging = list.stream()
                .map(t -> {
                    return BigDecimal.valueOf(t.getDamagedDuringPackaging() == null ? 0 : t.getDamagedDuringPackaging());
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalRow.getCell(10, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
                .setCellValue(formatBigDecimal(getDamagedDuringPackaging));

        BigDecimal getDesignChanges = list.stream()
                .map(t -> {
                    return BigDecimal.valueOf(t.getDesignChanges() == null ? 0 : t.getDesignChanges());
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalRow.getCell(11, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
                .setCellValue(formatBigDecimal(getDesignChanges));

        BigDecimal getOthers = list.stream()
                .map(t -> {
                    return BigDecimal.valueOf(t.getOthers() == null ? 0 : t.getOthers());
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalRow.getCell(12, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
                .setCellValue(formatBigDecimal(getOthers));

        BigDecimal getTotal = list.stream()
                .map(t -> {
                    return BigDecimal.valueOf(t.getTotal() == null ? 0 : t.getTotal());
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalRow.getCell(13, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)
                .setCellValue(formatBigDecimal(getTotal));


//        // Định dạng lại các ô công thức SUM bằng formatBigDecimal
//        for (int col = 5; col <= 11; col++) {
//            Cell cell = totalRow.getCell(col);
//            cell.setCellStyle(totalStyle);
//        }

        byte[] byteArray = convertWorkbookToByteArray(workbook);
        inputStream.close();
        workbook.close();
        return byteArray;
    }
    //huydq 27_07_25_begin

    @Override
    public byte[] exportReportYear(List<Long> warehouseId, String startDate, String endDate,
                                   String cardGroup, String commodityCodeL2) throws IOException {
        // File tổng hợp gửi kinh doanh
        String fileLocation = new StringBuilder()
                .append(GlobalConstant.TEMPLATE_FILE_LOCATION)
                .append(GlobalConstant.BAO_CAO_XUAT_KHO_THEO_NAM)
                .toString();

        ///LayCode
        var lstJcbMdy = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.JCB_MDY_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityJcbMdy = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstJcbMdy)) {
            codeQuantityJcbMdy = lstJcbMdy.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstVisa = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.VISA_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityVisa = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstVisa)) {
            codeQuantityVisa = lstVisa.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstActive = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.ACTIVE_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityActive = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstActive)) {
            codeQuantityActive = lstActive.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstCleaningAlcohol = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.CLEANING_ALCOHOL_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityCleaningAlcohol = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstCleaningAlcohol)) {
            codeQuantityCleaningAlcohol = lstCleaningAlcohol.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstMerchandise = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.MERCHANDISE_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeQuantityMerchandise = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstMerchandise)) {
            codeQuantityMerchandise = lstMerchandise.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }

        var listDataMauTongHop1TheoNam = rpInventoryRepositoryCustom.getDataMauTongHop1TheoNam(warehouseId, startDate,
                endDate, cardGroup, commodityCodeL2);
        var listDataMauTongHop2TheoNam = rpInventoryRepositoryCustom.getDataMauTongHop2TheoNam(warehouseId, startDate,
                endDate, cardGroup, commodityCodeL2);
        var listDataMauTongHop4TheoNam = rpDcTransferDetailRepository.getBCTHNXTReport(
                startDate, endDate, warehouseId, cardGroup, commodityCodeL2 );
        var listDataBaoCaoXuatInThePhanTan = rpInventoryRepositoryCustom.getDataBaoCaoXuatInThePhanTan(warehouseId, startDate,
                endDate, cardGroup, commodityCodeL2, codeQuantityActive, codeQuantityVisa, codeQuantityJcbMdy,
                codeQuantityMerchandise, codeQuantityCleaningAlcohol);
//        var listDataBGLoiHangThang = rpDcTransferDetailRepository.getErrorMonthlyReport(warehouseId.intValue(),startDate,
//                endDate, commodityCodeL2);

        List<DcTransferDetailsV2DTO.reportBGLoiHangThang> listDataBGLoiHangThang = new ArrayList<>();
        try {
            // convert date String to Date
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            // Parse to LocalDate
            LocalDate startLocalDate = LocalDate.parse(startDate, formatter);
            LocalDate endLocalDate = LocalDate.parse(endDate, formatter);

            // Chuyển sang LocalDateTime
            LocalDateTime fromDateTime = startLocalDate.atStartOfDay(); // 00:00:00
            LocalDateTime toDateTime = endLocalDate.atTime(23, 59, 59); // 23:59:59
            var lstWarehouseIdInt = warehouseId.stream()
                    .filter(Objects::nonNull)
                    .map(Long::intValue)
                    .toList();
            listDataBGLoiHangThang = dcTransferDetailRepository.reportByBgLoiHangThang(
                    lstWarehouseIdInt,
                    commodityCodeL2,
                    fromDateTime,
                    toDateTime,
                    cardGroup
            );
        } catch (Exception e) {
            log.error(e.getMessage());
        }


        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Resource resource = new ClassPathResource(fileLocation);
        var byteData = resource.getContentAsByteArray();
        try (InputStream inputStream = new ByteArrayInputStream(byteData);
             Workbook workbook = new XSSFWorkbook(inputStream)) {
            CellStyle borderStyle = workbook.createCellStyle();
            borderStyle.setBorderTop(BorderStyle.THIN);
            borderStyle.setBorderBottom(BorderStyle.THIN);
            borderStyle.setBorderLeft(BorderStyle.THIN);
            borderStyle.setBorderRight(BorderStyle.THIN);
            borderStyle.setAlignment(HorizontalAlignment.CENTER);
            borderStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            CellStyle noBorder = workbook.createCellStyle();
            borderStyle.setAlignment(HorizontalAlignment.CENTER);
            borderStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            // Tạo style cho dòng tổng (viền, nền xám, chữ đậm)
            CellStyle totalStyle = sumCellStyle(workbook,HorizontalAlignment.LEFT,1);
            // Font totalFont = workbook.createFont(); // (không dùng)
//            totalFont.setBold(true);
//            totalStyle.setFont(totalFont);
//            totalStyle.setBorderTop(BorderStyle.THIN);
//            totalStyle.setBorderBottom(BorderStyle.THIN);
//            totalStyle.setBorderLeft(BorderStyle.THIN);
//            totalStyle.setBorderRight(BorderStyle.THIN);
//            totalStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
//            totalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//            totalStyle.setAlignment(HorizontalAlignment.CENTER);
//            totalStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            if (CollectionUtils.isNotEmpty(listDataMauTongHop1TheoNam)) {
                // Xóa item nếu không có data
                listDataMauTongHop1TheoNam.removeIf(item -> Stream.of(
                        item.getSlTonKhoNamCu(),
                        item.getSlNhapKho(),
                        item.getSlNhapKhoThucTe(),
                        item.getTongSLSuDung(),
                        item.getSLInThanhCongHO(),
                        item.getSLInThueNgoai(),
                        item.getSLInLoi(),
                        item.getSLXuatCNInPhanTan(),
                        item.getSlTonKhoHO(),
                        item.getSoLuongTCThang1(),
                        item.getSoLuongTCThang2(),
                        item.getSoLuongTCThang3(),
                        item.getSoLuongTCThang4(),
                        item.getSoLuongTCThang5(),
                        item.getSoLuongTCThang6(),
                        item.getSoLuongTCThang7(),
                        item.getSoLuongTCThang8(),
                        item.getSoLuongTCThang9(),
                        item.getSoLuongTCThang10(),
                        item.getSoLuongTCThang11(),
                        item.getSoLuongTCThang12(),
                        item.getTongSoLuongTCCaNam(),
                        item.getSoLuongLoiThang1(),
                        item.getSoLuongLoiThang2(),
                        item.getSoLuongLoiThang3(),
                        item.getSoLuongLoiThang4(),
                        item.getSoLuongLoiThang5(),
                        item.getSoLuongLoiThang6(),
                        item.getSoLuongLoiThang7(),
                        item.getSoLuongLoiThang8(),
                        item.getSoLuongLoiThang9(),
                        item.getSoLuongLoiThang10(),
                        item.getSoLuongLoiThang11(),
                        item.getSoLuongLoiThang12()
                ).allMatch(Objects::isNull));

                // Xử lý sheet 1 - Mau_Tong_Hop_1_VHST
                Sheet sheet1 = workbook.getSheet("Mau_Tong_Hop_1_VHST");
                if (Objects.isNull(sheet1)) {
                    sheet1 = workbook.createSheet("Mau_Tong_Hop_1_VHST");
                }

                // Tính tổng các số liệu theo tháng
                listDataMauTongHop1TheoNam.replaceAll(el -> {
                    el.setTongSoLuongTCCaNam((Objects.nonNull(el.getSoLuongTCThang1()) ? el.getSoLuongTCThang1() : 0)
                            + (Objects.nonNull(el.getSoLuongTCThang2()) ? el.getSoLuongTCThang2() : 0)
                            + (Objects.nonNull(el.getSoLuongTCThang3()) ? el.getSoLuongTCThang3() : 0)
                            + (Objects.nonNull(el.getSoLuongTCThang4()) ? el.getSoLuongTCThang4() : 0)
                            + (Objects.nonNull(el.getSoLuongTCThang5()) ? el.getSoLuongTCThang5() : 0)
                            + (Objects.nonNull(el.getSoLuongTCThang6()) ? el.getSoLuongTCThang6() : 0)
                            + (Objects.nonNull(el.getSoLuongTCThang7()) ? el.getSoLuongTCThang7() : 0)
                            + (Objects.nonNull(el.getSoLuongTCThang8()) ? el.getSoLuongTCThang8() : 0)
                            + (Objects.nonNull(el.getSoLuongTCThang9()) ? el.getSoLuongTCThang9() : 0)
                            + (Objects.nonNull(el.getSoLuongTCThang10()) ? el.getSoLuongTCThang10() : 0)
                            + (Objects.nonNull(el.getSoLuongTCThang11()) ? el.getSoLuongTCThang11() : 0)
                            + (Objects.nonNull(el.getSoLuongTCThang12()) ? el.getSoLuongTCThang12() : 0));
                    el.setTongSoLuongLoiCaNam((Objects.nonNull(el.getSoLuongLoiThang1()) ? el.getSoLuongLoiThang1() : 0)
                            + (Objects.nonNull(el.getSoLuongLoiThang2()) ? el.getSoLuongLoiThang2() : 0)
                            + (Objects.nonNull(el.getSoLuongLoiThang3()) ? el.getSoLuongLoiThang3() : 0)
                            + (Objects.nonNull(el.getSoLuongLoiThang4()) ? el.getSoLuongLoiThang4() : 0)
                            + (Objects.nonNull(el.getSoLuongLoiThang5()) ? el.getSoLuongLoiThang5() : 0)
                            + (Objects.nonNull(el.getSoLuongLoiThang6()) ? el.getSoLuongLoiThang6() : 0)
                            + (Objects.nonNull(el.getSoLuongLoiThang7()) ? el.getSoLuongLoiThang7() : 0)
                            + (Objects.nonNull(el.getSoLuongLoiThang8()) ? el.getSoLuongLoiThang8() : 0)
                            + (Objects.nonNull(el.getSoLuongLoiThang9()) ? el.getSoLuongLoiThang9() : 0)
                            + (Objects.nonNull(el.getSoLuongLoiThang10()) ? el.getSoLuongLoiThang10() : 0)
                            + (Objects.nonNull(el.getSoLuongLoiThang11()) ? el.getSoLuongLoiThang11() : 0)
                            + (Objects.nonNull(el.getSoLuongLoiThang12()) ? el.getSoLuongLoiThang12() : 0));
                    return el;
                });

                // Phần Data chi tiết (Từ A9 -> AX~~)
                int dataRowIndexSheet1 = 8; // Bắt đầu fill từ row 9 (Lùi 1 vì workbook đếm từ 0)
                Row currentRowSheet1;
                Cell cellData;

                for (int i = 0; i < listDataMauTongHop1TheoNam.size(); i++) {
                    currentRowSheet1 = sheet1.getRow(dataRowIndexSheet1) != null
                            ? sheet1.getRow(dataRowIndexSheet1)
                            : sheet1.createRow(dataRowIndexSheet1);

                    // STT - A~0
                    cellData = currentRowSheet1.createCell(0);
                    cellData.setCellValue(i + 1);
                    cellData.setCellStyle(borderStyle);

                    // Mã hàng - B~1
                    cellData = currentRowSheet1.createCell(1);
                    cellData.setCellValue(listDataMauTongHop1TheoNam.get(i).getCode());
                    cellData.setCellStyle(borderStyle);

                    // Tên hàng hóa - C~2
                    cellData = currentRowSheet1.createCell(2);
                    cellData.setCellValue(listDataMauTongHop1TheoNam.get(i).getName());
                    cellData.setCellStyle(borderStyle);

                    // Loại sản phẩm - D~3
                    cellData = currentRowSheet1.createCell(3);
                    cellData.setCellValue(listDataMauTongHop1TheoNam.get(i).getCardGroup());
                    cellData.setCellStyle(borderStyle);

                    // Tên CardPortal - E~4
                    cellData = currentRowSheet1.createCell(4);
                    cellData.setCellValue(listDataMauTongHop1TheoNam.get(i).getNameCardPortal());
                    cellData.setCellStyle(borderStyle);

                    // Tổ chức PH thẻ - F~5
                    cellData = currentRowSheet1.createCell(5);
                    cellData.setCellValue(listDataMauTongHop1TheoNam.get(i).getCardIssuer());
                    cellData.setCellStyle(borderStyle);

                    // Chất liệu - G~6
                    cellData = currentRowSheet1.createCell(6);
                    cellData.setCellValue(listDataMauTongHop1TheoNam.get(i).getMaterial());
                    cellData.setCellStyle(borderStyle);

                    // SL tồn kho HO đầu năm - H~7
                    Long slTonKhoNamCu = listDataMauTongHop1TheoNam.get(i).getSlTonKhoNamCu();
                    cellData = currentRowSheet1.createCell(7);
                    if (Objects.nonNull(slTonKhoNamCu) && slTonKhoNamCu != 0) {
                        cellData.setCellValue(formatBigDecimal(new BigDecimal(slTonKhoNamCu)));
                    }
                    cellData.setCellStyle(borderStyle);

                    // Các cột I~8 đến N~13: SL đặt hàng Q1-Q4, Tổng SL đặt hàng, Hàng trên đường
                    // (Để trống vì chưa có data trong DTO)

                    // Hàng về kho HO - O~14
                    Long slNhapKho = listDataMauTongHop1TheoNam.get(i).getSlNhapKho();
                    cellData = currentRowSheet1.createCell(14);
                    if (Objects.nonNull(slNhapKho) && slNhapKho != 0) {
                        cellData.setCellValue(formatBigDecimal(new BigDecimal(slNhapKho)));
                    }
                    cellData.setCellStyle(borderStyle);

                    // Hàng sx xong gửi kho đối tác - P~15
                    Long slNhapKhoThucTe = listDataMauTongHop1TheoNam.get(i).getSlNhapKhoThucTe();
                    cellData = currentRowSheet1.createCell(15);
                    if (Objects.nonNull(slNhapKhoThucTe) && slNhapKhoThucTe != 0) {
                        cellData.setCellValue(formatBigDecimal(new BigDecimal(slNhapKhoThucTe)));
                    }
                    cellData.setCellStyle(borderStyle);

                    // Tổng SL thực tế nhập kho 2025 - Q~16
                    // (Để trống vì cần tính = O + P)

                    // SL đã sử dụng 2025 - R~17
                    Long tongSLSuDung = listDataMauTongHop1TheoNam.get(i).getTongSLSuDung();
                    cellData = currentRowSheet1.createCell(17);
                    if (Objects.nonNull(tongSLSuDung) && tongSLSuDung != 0) {
                        cellData.setCellValue(formatBigDecimal(new BigDecimal(tongSLSuDung)));
                    }
                    cellData.setCellStyle(borderStyle);

                    // SL in thành công HO - S~18
                    Long slInThanhCongHO = listDataMauTongHop1TheoNam.get(i).getSLInThanhCongHO();
                    cellData = currentRowSheet1.createCell(18);
                    if (Objects.nonNull(slInThanhCongHO) && slInThanhCongHO != 0) {
                        cellData.setCellValue(formatBigDecimal(new BigDecimal(slInThanhCongHO)));
                    }
                    cellData.setCellStyle(borderStyle);

                    // SL in thuê ngoài - T~19
                    Long slInThueNgoai = listDataMauTongHop1TheoNam.get(i).getSLInThueNgoai();
                    cellData = currentRowSheet1.createCell(19);
                    if (Objects.nonNull(slInThueNgoai) && slInThueNgoai != 0) {
                        cellData.setCellValue(formatBigDecimal(new BigDecimal(slInThueNgoai)));
                    }
                    cellData.setCellStyle(borderStyle);

                    // SL lỗi/test/hỏng - U~20
                    Long slInLoi = listDataMauTongHop1TheoNam.get(i).getSLInLoi();
                    cellData = currentRowSheet1.createCell(20);
                    if (Objects.nonNull(slInLoi) && slInLoi != 0) {
                        cellData.setCellValue(formatBigDecimal(new BigDecimal(slInLoi)));
                    }
                    cellData.setCellStyle(borderStyle);

                    // SL xuất CN in phân tán - V~21
                    Long slXuatCNInPhanTan = listDataMauTongHop1TheoNam.get(i).getSLXuatCNInPhanTan();
                    cellData = currentRowSheet1.createCell(21);
                    if (Objects.nonNull(slXuatCNInPhanTan) && slXuatCNInPhanTan != 0) {
                        cellData.setCellValue(formatBigDecimal(new BigDecimal(slXuatCNInPhanTan)));
                    }
                    cellData.setCellStyle(borderStyle);

                    // SL tồn kho HO - W~22
                    Long slTonKhoHO = listDataMauTongHop1TheoNam.get(i).getSlTonKhoHO();
                    cellData = currentRowSheet1.createCell(22);
                    if (Objects.nonNull(slTonKhoHO) && slTonKhoHO != 0) {
                        cellData.setCellValue(formatBigDecimal(new BigDecimal(slTonKhoHO)));
                    }
                    cellData.setCellStyle(borderStyle);

                    // X~23: SL đã sx xong, gửi kho NCC (để trống)
                    // Y~24: SL đã có yêu cầu đặt hàng/hàng đang sx (để trống)

                    // Số lượng sử dụng tháng 1->12 (Z~25 -> AK~36)
                    Long[] soLuongTC = new Long[]{
                            listDataMauTongHop1TheoNam.get(i).getSoLuongTCThang1(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongTCThang2(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongTCThang3(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongTCThang4(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongTCThang5(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongTCThang6(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongTCThang7(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongTCThang8(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongTCThang9(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongTCThang10(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongTCThang11(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongTCThang12()
                    };
                    for (int j = 0; j < soLuongTC.length; j++) {
                        cellData = currentRowSheet1.createCell(25 + j);
                        if (Objects.nonNull(soLuongTC[j]) && soLuongTC[j] != 0) {
                            cellData.setCellValue(formatBigDecimal(new BigDecimal(soLuongTC[j])));
                        }
                        cellData.setCellStyle(borderStyle);
                    }

                    // Tổng SL in thành công - AL~37
                    Long tongSoLuongTCCaNam = listDataMauTongHop1TheoNam.get(i).getTongSoLuongTCCaNam();
                    cellData = currentRowSheet1.createCell(37);
                    if (Objects.nonNull(tongSoLuongTCCaNam) && tongSoLuongTCCaNam != 0) {
                        cellData.setCellValue(formatBigDecimal(new BigDecimal(tongSoLuongTCCaNam)));
                    }
                    cellData.setCellStyle(borderStyle);

                    // Số lượng Lỗi test hỏng tháng 1->12 (AM~38 -> AX~49)
                    Long[] soLuongLoi = new Long[]{
                            listDataMauTongHop1TheoNam.get(i).getSoLuongLoiThang1(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongLoiThang2(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongLoiThang3(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongLoiThang4(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongLoiThang5(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongLoiThang6(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongLoiThang7(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongLoiThang8(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongLoiThang9(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongLoiThang10(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongLoiThang11(),
                            listDataMauTongHop1TheoNam.get(i).getSoLuongLoiThang12()
                    };
                    for (int j = 0; j < soLuongLoi.length; j++) {
                        cellData = currentRowSheet1.createCell(38 + j);
                        if (Objects.nonNull(soLuongLoi[j]) && soLuongLoi[j] != 0) {
                            cellData.setCellValue(formatBigDecimal(new BigDecimal(soLuongLoi[j])));
                        }
                        cellData.setCellStyle(borderStyle);
                    }

                    // Tổng SL lỗi test hỏng - AY~50
                    Long tongSoLuongLoiCaNam = listDataMauTongHop1TheoNam.get(i).getTongSoLuongLoiCaNam();
                    cellData = currentRowSheet1.createCell(50);
                    if (Objects.nonNull(tongSoLuongLoiCaNam) && tongSoLuongLoiCaNam != 0) {
                        cellData.setCellValue(formatBigDecimal(new BigDecimal(tongSoLuongLoiCaNam)));
                    }
                    cellData.setCellStyle(borderStyle);

                    for (int col = 0; col <= 50; col++) {
                        Cell cell = currentRowSheet1.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                        if (col == 0) {
                            cell.setCellStyle(normalCellStyle(workbook,HorizontalAlignment.CENTER));
                        } else if (col > 0 && col <= 6) {
                            cell.setCellStyle(normalCellStyle(workbook,HorizontalAlignment.LEFT));
                        } else {
                            cell.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.LEFT, 1));
                        }
                    }

                    dataRowIndexSheet1++; // Nhảy 1 dòng
                }

                // Xử lý dòng tổng (Từ N~~ -> AX~~)
                Row rowSumSheet1 = sheet1.getRow(dataRowIndexSheet1) != null
                        ? sheet1.getRow(dataRowIndexSheet1)
                        : sheet1.createRow(dataRowIndexSheet1);


                // Text tổng - C~2
                Cell cellSumSheet1 = rowSumSheet1.createCell(2);
                cellSumSheet1.setCellValue(GlobalConstant.TEXT_TONG);
                cellSumSheet1.setCellStyle(totalStyle);

                // Tổng số lượng tồn kho năm cũ - H~7
                long sumSlTonKhoNamCu = listDataMauTongHop1TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getSlTonKhoNamCu()))
                        .mapToLong(DataMauTongHop1TheoNam::getSlTonKhoNamCu)
                        .sum();
                cellSumSheet1 = rowSumSheet1.createCell(7);
                if (sumSlTonKhoNamCu != 0) {
                    cellSumSheet1.setCellValue(formatBigDecimal(new BigDecimal(sumSlTonKhoNamCu)));
                }
                cellSumSheet1.setCellStyle(totalStyle);

                // Tổng số lượng nhập kho - O~14
                long sumSlNhapKho = listDataMauTongHop1TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getSlNhapKho()))
                        .mapToLong(DataMauTongHop1TheoNam::getSlNhapKho)
                        .sum();
                cellSumSheet1 = rowSumSheet1.createCell(14);
                if (sumSlNhapKho != 0) {
                    cellSumSheet1.setCellValue(formatBigDecimal(new BigDecimal(sumSlNhapKho)));
                }
                cellSumSheet1.setCellStyle(totalStyle);

                // Tổng SL nhập kho thực tế - P~15
                long sumSlNhapKhoThucTe = listDataMauTongHop1TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getSlNhapKhoThucTe()))
                        .mapToLong(DataMauTongHop1TheoNam::getSlNhapKhoThucTe)
                        .sum();
                cellSumSheet1 = rowSumSheet1.createCell(15);
                if (sumSlNhapKhoThucTe != 0) {
                    cellSumSheet1.setCellValue(formatBigDecimal(new BigDecimal(sumSlNhapKhoThucTe)));
                }
                cellSumSheet1.setCellStyle(totalStyle);

                // SL đã sử dụng 2025 - R~17
                long sumTongSLSuDung = listDataMauTongHop1TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getTongSLSuDung()))
                        .mapToLong(DataMauTongHop1TheoNam::getTongSLSuDung)
                        .sum();
                cellSumSheet1 = rowSumSheet1.createCell(17);
                if (sumTongSLSuDung != 0) {
                    cellSumSheet1.setCellValue(formatBigDecimal(new BigDecimal(sumTongSLSuDung)));
                }
                cellSumSheet1.setCellStyle(totalStyle);

                // SL in thành công HO - S~18
                long sumSLInThanhCongHO = listDataMauTongHop1TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getSLInThanhCongHO()))
                        .mapToLong(DataMauTongHop1TheoNam::getSLInThanhCongHO)
                        .sum();
                cellSumSheet1 = rowSumSheet1.createCell(18);
                if (sumSLInThanhCongHO != 0) {
                    cellSumSheet1.setCellValue(formatBigDecimal(new BigDecimal(sumSLInThanhCongHO)));
                }
                cellSumSheet1.setCellStyle(totalStyle);

                // SL in thuê ngoài - T~19
                long sumSLInThueNgoai = listDataMauTongHop1TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getSLInThueNgoai()))
                        .mapToLong(DataMauTongHop1TheoNam::getSLInThueNgoai)
                        .sum();
                cellSumSheet1 = rowSumSheet1.createCell(19);
                if (sumSLInThueNgoai != 0) {
                    cellSumSheet1.setCellValue(formatBigDecimal(new BigDecimal(sumSLInThueNgoai)));
                }
                cellSumSheet1.setCellStyle(totalStyle);

                // SL lỗi/test/hỏng - U~20
                long sumSLInLoi = listDataMauTongHop1TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getSLInLoi()))
                        .mapToLong(DataMauTongHop1TheoNam::getSLInLoi)
                        .sum();
                cellSumSheet1 = rowSumSheet1.createCell(20);
                if (sumSLInLoi != 0) {
                    cellSumSheet1.setCellValue(formatBigDecimal(new BigDecimal(sumSLInLoi)));
                }
                cellSumSheet1.setCellStyle(totalStyle);

                // SL xuất CN in phân tán - V~21
                long sumSLXuatCNInPhanTan = listDataMauTongHop1TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getSLXuatCNInPhanTan()))
                        .mapToLong(DataMauTongHop1TheoNam::getSLXuatCNInPhanTan)
                        .sum();
                cellSumSheet1 = rowSumSheet1.createCell(21);
                if (sumSLXuatCNInPhanTan != 0) {
                    cellSumSheet1.setCellValue(formatBigDecimal(new BigDecimal(sumSLXuatCNInPhanTan)));
                }
                cellSumSheet1.setCellStyle(totalStyle);

                // SL tồn kho HO - W~22
                long sumSlTonKhoHO = listDataMauTongHop1TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getSlTonKhoHO()))
                        .mapToLong(DataMauTongHop1TheoNam::getSlTonKhoHO)
                        .sum();
                cellSumSheet1 = rowSumSheet1.createCell(22);
                if (sumSlTonKhoHO != 0) {
                    cellSumSheet1.setCellValue(formatBigDecimal(new BigDecimal(sumSlTonKhoHO)));
                }
                cellSumSheet1.setCellStyle(totalStyle);

                // Số lượng sử dụng tháng 1->12 (Z~25 -> AK~36)
                for (int month = 1; month <= 12; month++) {
                    final int currentMonth = month;
                    long sumSoLuongTC = switch (currentMonth) {
                        case 1 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongTCThang1()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongTCThang1)
                                .sum();
                        case 2 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongTCThang2()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongTCThang2)
                                .sum();
                        case 3 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongTCThang3()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongTCThang3)
                                .sum();
                        case 4 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongTCThang4()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongTCThang4)
                                .sum();
                        case 5 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongTCThang5()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongTCThang5)
                                .sum();
                        case 6 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongTCThang6()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongTCThang6)
                                .sum();
                        case 7 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongTCThang7()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongTCThang7)
                                .sum();
                        case 8 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongTCThang8()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongTCThang8)
                                .sum();
                        case 9 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongTCThang9()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongTCThang9)
                                .sum();
                        case 10 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongTCThang10()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongTCThang10)
                                .sum();
                        case 11 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongTCThang11()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongTCThang11)
                                .sum();
                        case 12 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongTCThang12()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongTCThang12)
                                .sum();
                        default -> 0L;
                    };
                    cellSumSheet1 = rowSumSheet1.createCell(25 + currentMonth - 1);
                    if (sumSoLuongTC != 0) {
                        cellSumSheet1.setCellValue(formatBigDecimal(new BigDecimal(sumSoLuongTC)));
                    }
                    cellSumSheet1.setCellStyle(totalStyle);
                }

                // Tổng SL in thành công - AL~37
                long sumTongSoLuongTCCaNam = listDataMauTongHop1TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getTongSoLuongTCCaNam()))
                        .mapToLong(DataMauTongHop1TheoNam::getTongSoLuongTCCaNam)
                        .sum();
                cellSumSheet1 = rowSumSheet1.createCell(37);
                if (sumTongSoLuongTCCaNam != 0) {
                    cellSumSheet1.setCellValue(formatBigDecimal(new BigDecimal(sumTongSoLuongTCCaNam)));
                }
                cellSumSheet1.setCellStyle(totalStyle);

                // Số lượng Lỗi test hỏng tháng 1->12 (AM~38 -> AX~49)
                for (int month = 1; month <= 12; month++) {
                    final int currentMonth = month;
                    long sumSoLuongLoi = switch (currentMonth) {
                        case 1 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongLoiThang1()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongLoiThang1)
                                .sum();
                        case 2 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongLoiThang2()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongLoiThang2)
                                .sum();
                        case 3 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongLoiThang3()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongLoiThang3)
                                .sum();
                        case 4 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongLoiThang4()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongLoiThang4)
                                .sum();
                        case 5 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongLoiThang5()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongLoiThang5)
                                .sum();
                        case 6 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongLoiThang6()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongLoiThang6)
                                .sum();
                        case 7 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongLoiThang7()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongLoiThang7)
                                .sum();
                        case 8 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongLoiThang8()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongLoiThang8)
                                .sum();
                        case 9 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongLoiThang9()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongLoiThang9)
                                .sum();
                        case 10 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongLoiThang10()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongLoiThang10)
                                .sum();
                        case 11 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongLoiThang11()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongLoiThang11)
                                .sum();
                        case 12 -> listDataMauTongHop1TheoNam.stream()
                                .filter(el -> Objects.nonNull(el.getSoLuongLoiThang12()))
                                .mapToLong(DataMauTongHop1TheoNam::getSoLuongLoiThang12)
                                .sum();
                        default -> 0L;
                    };
                    cellSumSheet1 = rowSumSheet1.createCell(38 + currentMonth - 1);
                    if (sumSoLuongLoi != 0) {
                        cellSumSheet1.setCellValue(formatBigDecimal(new BigDecimal(sumSoLuongLoi)));
                    }
                    cellSumSheet1.setCellStyle(totalStyle);
                }

                // Tổng SL lỗi test hỏng - AY~50
                long sumTongSoLuongLoiCaNam = listDataMauTongHop1TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getTongSoLuongLoiCaNam()))
                        .mapToLong(DataMauTongHop1TheoNam::getTongSoLuongLoiCaNam)
                        .sum();
                cellSumSheet1 = rowSumSheet1.createCell(50);
                if (sumTongSoLuongLoiCaNam != 0) {
                    cellSumSheet1.setCellValue(formatBigDecimal(new BigDecimal(sumTongSoLuongLoiCaNam)));
                }
                cellSumSheet1.setCellStyle(totalStyle);

                // Cập nhật dòng tổng ở trên đầu (row 7)
                Row rowSumSheetTotal = sheet1.getRow(7) != null ? sheet1.getRow(7) : sheet1.createRow(7);
                List<Integer> listCell = List.of(7, 14, 15, 17, 18, 19, 20, 21, 22, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50);
                for (Integer cellIndex : listCell) {
                    Cell cellTotal = rowSumSheetTotal.getCell(cellIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    Cell sourceCell = rowSumSheet1.getCell(cellIndex);
                    if (sourceCell != null && sourceCell.getCellType() == CellType.STRING && !sourceCell.getStringCellValue().isEmpty()) {
                        cellTotal.setCellValue(sourceCell.getStringCellValue());
                    }
                    cellTotal.setCellStyle(totalStyle);
                }

                for (int col = 0; col <= 50; col++) {
                    Cell cell = rowSumSheetTotal.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    if (col == 2) {
                        cell.setCellStyle(sumCellStyle(workbook,HorizontalAlignment.CENTER));
                    } else if (col > 0 && col <= 6 && col != 2) {
                        cell.setCellStyle(sumCellStyle(workbook,HorizontalAlignment.LEFT));
                    } else {
                        cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.LEFT, 1));
                    }
                }


                // Áp dụng totalStyle cho tất cả các ô trong dòng tổng
                for (int col = 0; col <= 50; col++) {
                    Cell cell = rowSumSheet1.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    if (col == 2) {
                        cell.setCellStyle(sumCellStyle(workbook,HorizontalAlignment.CENTER));
                    } else if (col > 0 && col <= 6) {
                        cell.setCellStyle(sumCellStyle(workbook,HorizontalAlignment.LEFT));
                    } else {
                        cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.LEFT, 1));
                    }
                }

            }
            if (CollectionUtils.isNotEmpty(listDataMauTongHop2TheoNam)) {
                // Xử lý sheet 2 - Mau_Tong_Hop_2_VHST
                Sheet sheet2 = workbook.getSheet("Mau_Tong_Hop_2_VHST");
                if (Objects.isNull(sheet2)) {
                    sheet2 = workbook.createSheet("Mau_Tong_Hop_2_VHST");
                }

                // Map lại data theo tháng
                var mapData = listDataMauTongHop2TheoNam.stream()
                        .collect(Collectors.toMap(DataMauTongHop2TheoNam::getMonth,
                                e -> e,
                                (e1, e2) -> e1));

                // Phần Data chi tiết (Từ A10 -> L22)
                int dataRowIndexSheet2 = 8; // Bắt đầu fill từ row 9 (Lùi 1 vì workbook đếm từ 0)
                Row currentRowSheet2;

                // Dòng tổng (row 9)
                currentRowSheet2 = sheet2.getRow(dataRowIndexSheet2) != null
                        ? sheet2.getRow(dataRowIndexSheet2)
                        : sheet2.createRow(dataRowIndexSheet2);

                // Áp dụng totalStyle cho tất cả các ô trong dòng tổng


                // Text "Cả năm" - B~1
                Cell cellSumSheet2 = currentRowSheet2.createCell(1);
                cellSumSheet2.setCellValue("Cả năm");
                cellSumSheet2.setCellStyle(totalStyle);

                // Tổng Phôi thường in MB - C~2
                long sumPhoiThuongInMB = listDataMauTongHop2TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getPhoiThuongInMB()))
                        .mapToLong(DataMauTongHop2TheoNam::getPhoiThuongInMB)
                        .sum();
                cellSumSheet2 = currentRowSheet2.createCell(2);
                if (sumPhoiThuongInMB != 0) {
                    cellSumSheet2.setCellValue(formatBigDecimal(new BigDecimal(sumPhoiThuongInMB)));
                }
                cellSumSheet2.setCellStyle(totalStyle);

                // Tổng In phân tán tại MB - D~3
                long sumInPhanTanMB = listDataMauTongHop2TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getInPhanTanMB()))
                        .mapToLong(DataMauTongHop2TheoNam::getInPhanTanMB)
                        .sum();
                cellSumSheet2 = currentRowSheet2.createCell(3);
                if (sumInPhanTanMB != 0) {
                    cellSumSheet2.setCellValue(formatBigDecimal(new BigDecimal(sumInPhanTanMB)));
                }
                cellSumSheet2.setCellStyle(totalStyle);

                // Tổng Thẻ HI kim loại in MB - E~4
                long sumTheHiKimLoaiInMB = listDataMauTongHop2TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getTheHiKimLoaiInMB()))
                        .mapToLong(DataMauTongHop2TheoNam::getTheHiKimLoaiInMB)
                        .sum();
                cellSumSheet2 = currentRowSheet2.createCell(4);
                if (sumTheHiKimLoaiInMB != 0) {
                    cellSumSheet2.setCellValue(formatBigDecimal(new BigDecimal(sumTheHiKimLoaiInMB)));
                }
                cellSumSheet2.setCellStyle(totalStyle);

                // Tổng Thẻ liên kết in outsource - F~5
                long sumTheLienKetInOutsource = listDataMauTongHop2TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getTheLienKetInOutsource()))
                        .mapToLong(DataMauTongHop2TheoNam::getTheLienKetInOutsource)
                        .sum();
                cellSumSheet2 = currentRowSheet2.createCell(5);
                if (sumTheLienKetInOutsource != 0) {
                    cellSumSheet2.setCellValue(formatBigDecimal(new BigDecimal(sumTheLienKetInOutsource)));
                }
                cellSumSheet2.setCellStyle(totalStyle);

                // Tổng Thẻ Hybrid in outsource - G~6
                long sumTheHybridInOutsource = listDataMauTongHop2TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getTheHybridInOutsource()))
                        .mapToLong(DataMauTongHop2TheoNam::getTheHybridInOutsource)
                        .sum();
                cellSumSheet2 = currentRowSheet2.createCell(6);
                if (sumTheHybridInOutsource != 0) {
                    cellSumSheet2.setCellValue(formatBigDecimal(new BigDecimal(sumTheHybridInOutsource)));
                }
                cellSumSheet2.setCellStyle(totalStyle);

                // Tổng Thẻ Hybrid PVC in tại MB (app & lô) - I~8
                long sumTheHybridInMB = listDataMauTongHop2TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getTheHybridInMB()))
                        .mapToLong(DataMauTongHop2TheoNam::getTheHybridInMB)
                        .sum();
                cellSumSheet2 = currentRowSheet2.createCell(8);
                if (sumTheHybridInMB != 0) {
                    cellSumSheet2.setCellValue(formatBigDecimal(new BigDecimal(sumTheHybridInMB)));
                }
                cellSumSheet2.setCellStyle(totalStyle);

                // Tổng tính phí - J~9
                long sumTongTinhPhi = listDataMauTongHop2TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getTongTinhPhi()))
                        .mapToLong(DataMauTongHop2TheoNam::getTongTinhPhi)
                        .sum();
                cellSumSheet2 = currentRowSheet2.createCell(9);
                if (sumTongTinhPhi != 0) {
                    cellSumSheet2.setCellValue(formatBigDecimal(new BigDecimal(sumTongTinhPhi)));
                }
                cellSumSheet2.setCellStyle(totalStyle);

                // Tổng thẻ in HO và outsource - K~10
                long sumTongTheInHOvaOutsource = listDataMauTongHop2TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getTongTheInHOvaOutsource()))
                        .mapToLong(DataMauTongHop2TheoNam::getTongTheInHOvaOutsource)
                        .sum();
                cellSumSheet2 = currentRowSheet2.createCell(10);
                if (sumTongTheInHOvaOutsource != 0) {
                    cellSumSheet2.setCellValue(formatBigDecimal(new BigDecimal(sumTongTheInHOvaOutsource)));
                }
                cellSumSheet2.setCellStyle(totalStyle);

                // Tổng Phôi in lỗi/ hỏng/test - L~11
                long sumPhoiInLoi = listDataMauTongHop2TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getPhoiInLoi()))
                        .mapToLong(DataMauTongHop2TheoNam::getPhoiInLoi)
                        .sum();
                cellSumSheet2 = currentRowSheet2.createCell(11);
                if (sumPhoiInLoi != 0) {
                    cellSumSheet2.setCellValue(formatBigDecimal(new BigDecimal(sumPhoiInLoi)));
                }
                cellSumSheet2.setCellStyle(totalStyle);

                for (int col = 0; col <= 11; col++) {
                    Cell cell = currentRowSheet2.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    if (col == 1) {
                        cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.CENTER));
                    } else {
                        cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.LEFT));
                    }
//                    cell.setCellStyle(totalStyle);
                }

                dataRowIndexSheet2++; // Nhảy 1 row

                // Dữ liệu chi tiết theo tháng (row 10 -> 21)
                for (int i = 0; i < 12; i++) {
                    currentRowSheet2 = sheet2.getRow(dataRowIndexSheet2) != null
                            ? sheet2.getRow(dataRowIndexSheet2)
                            : sheet2.createRow(dataRowIndexSheet2);

                    // STT - A~0
                    Cell cellDataSheet2 = currentRowSheet2.createCell(0);
                    cellDataSheet2.setCellValue(i + 1);
                    cellDataSheet2.setCellStyle(borderStyle);

                    // Tháng - B~1
                    cellDataSheet2 = currentRowSheet2.createCell(1);
                    cellDataSheet2.setCellValue(GlobalConstant.TEXT_THANG + " " + (i + 1));
                    cellDataSheet2.setCellStyle(borderStyle);

                    String monthKey = String.format("%02d", i + 1);
                    if (mapData.containsKey(monthKey)) {
                        var dataMonth = mapData.get(monthKey);

                        // Phôi thường in MB - C~2
                        Long phoiThuongInMB = dataMonth.getPhoiThuongInMB();
                        cellDataSheet2 = currentRowSheet2.createCell(2);
                        if (Objects.nonNull(phoiThuongInMB) && phoiThuongInMB != 0) {
                            cellDataSheet2.setCellValue(formatBigDecimal(new BigDecimal(phoiThuongInMB)));
                        }
                        cellDataSheet2.setCellStyle(borderStyle);

                        // In phân tán tại MB - D~3
                        Long inPhanTanMB = dataMonth.getInPhanTanMB();
                        cellDataSheet2 = currentRowSheet2.createCell(3);
                        if (Objects.nonNull(inPhanTanMB) && inPhanTanMB != 0) {
                            cellDataSheet2.setCellValue(formatBigDecimal(new BigDecimal(inPhanTanMB)));
                        }
                        cellDataSheet2.setCellStyle(borderStyle);

                        // Thẻ HI kim loại in MB - E~4
                        Long theHiKimLoaiInMB = dataMonth.getTheHiKimLoaiInMB();
                        cellDataSheet2 = currentRowSheet2.createCell(4);
                        if (Objects.nonNull(theHiKimLoaiInMB) && theHiKimLoaiInMB != 0) {
                            cellDataSheet2.setCellValue(formatBigDecimal(new BigDecimal(theHiKimLoaiInMB)));
                        }
                        cellDataSheet2.setCellStyle(borderStyle);

                        // Thẻ liên kết in outsource - F~5
                        Long theLienKetInOutsource = dataMonth.getTheLienKetInOutsource();
                        cellDataSheet2 = currentRowSheet2.createCell(5);
                        if (Objects.nonNull(theLienKetInOutsource) && theLienKetInOutsource != 0) {
                            cellDataSheet2.setCellValue(formatBigDecimal(new BigDecimal(theLienKetInOutsource)));
                        }
                        cellDataSheet2.setCellStyle(borderStyle);

                        // Thẻ Hybrid in outsource - G~6
                        Long theHybridInOutsource = dataMonth.getTheHybridInOutsource();
                        cellDataSheet2 = currentRowSheet2.createCell(6);
                        if (Objects.nonNull(theHybridInOutsource) && theHybridInOutsource != 0) {
                            cellDataSheet2.setCellValue(formatBigDecimal(new BigDecimal(theHybridInOutsource)));
                        }
                        cellDataSheet2.setCellStyle(borderStyle);

                        // Thẻ Hybrid PVC in tại MB (app & lô) - I~8
                        Long theHybridInMB = dataMonth.getTheHybridInMB();
                        cellDataSheet2 = currentRowSheet2.createCell(8);
                        if (Objects.nonNull(theHybridInMB) && theHybridInMB != 0) {
                            cellDataSheet2.setCellValue(formatBigDecimal(new BigDecimal(theHybridInMB)));
                        }
                        cellDataSheet2.setCellStyle(borderStyle);

                        // Tổng tính phí - J~9
                        Long tongTinhPhi = dataMonth.getTongTinhPhi();
                        cellDataSheet2 = currentRowSheet2.createCell(9);
                        if (Objects.nonNull(tongTinhPhi) && tongTinhPhi != 0) {
                            cellDataSheet2.setCellValue(formatBigDecimal(new BigDecimal(tongTinhPhi)));
                        }
                        cellDataSheet2.setCellStyle(borderStyle);

                        // Tổng thẻ in HO và outsource - K~10
                        Long tongTheInHOvaOutsource = dataMonth.getTongTheInHOvaOutsource();
                        cellDataSheet2 = currentRowSheet2.createCell(10);
                        if (Objects.nonNull(tongTheInHOvaOutsource) && tongTheInHOvaOutsource != 0) {
                            cellDataSheet2.setCellValue(formatBigDecimal(new BigDecimal(tongTheInHOvaOutsource)));
                        }
                        cellDataSheet2.setCellStyle(borderStyle);

                        // Phôi in lỗi/ hỏng/test - L~11
                        Long phoiInLoi = dataMonth.getPhoiInLoi();
                        cellDataSheet2 = currentRowSheet2.createCell(11);
                        if (Objects.nonNull(phoiInLoi) && phoiInLoi != 0) {
                            cellDataSheet2.setCellValue(formatBigDecimal(new BigDecimal(phoiInLoi)));
                        }
                        cellDataSheet2.setCellStyle(borderStyle);
                    } else {
                        // Áp dụng borderStyle cho các ô trống từ C~2 đến L~11
                        for (int col = 2; col <= 11; col++) {
                            cellDataSheet2 = currentRowSheet2.createCell(col);
                            cellDataSheet2.setCellStyle(borderStyle);
                        }
                    }

                    for (int col = 0; col <= 11; col++) {
                        Cell cell = currentRowSheet2.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                        if (col == 0) {
                            cell.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.CENTER));
                        } else if(col == 1) {
                            cell.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.LEFT));
                        } else {
                            cell.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.LEFT, 1));
                        }
//                    cell.setCellStyle(totalStyle);
                    }

                    dataRowIndexSheet2++; // nhảy 1
                }
            }
            if (CollectionUtils.isNotEmpty(listDataMauTongHop4TheoNam)) {
                // Xử lý sheet 4 - BC_TH_NXT_in_the_chon_phoi
                Sheet sheet4 = workbook.getSheet("BC_TH_NXT_in_the_chon_phoi");
                if (Objects.isNull(sheet4)) {
                    sheet4 = workbook.createSheet("BC_TH_NXT_in_the_chon_phoi");
                }

                // Điền giá trị vào placeholder "Từ ngày {startDate} đến ngày {endDate}"
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy");
                String formattedStartDate = startDate;
                String formattedEndDate = endDate;
                try {
                    formattedStartDate = outputFormat.format(inputFormat.parse(startDate));
                    formattedEndDate = outputFormat.format(inputFormat.parse(endDate));
                } catch (ParseException e) {
                    log.error("Error parsing date: {}", e.getMessage());
                }

                // Điền giá trị vào placeholder "Từ ngày {startDate} đến ngày {endDate}"
                String dateRange = String.format("Từ ngày %s đến ngày %s", formattedStartDate, formattedEndDate);
                Row headerRow = sheet4.getRow(2) != null ? sheet4.getRow(2) : sheet4.createRow(2);
                Cell headerCell = headerRow.getCell(0, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                headerCell.setCellValue(dateRange);
                headerCell.setCellStyle(borderStyle); // Áp dụng viền cho ô ngày tháng

                // Phần Data chi tiết (Từ A6 -> I~~)
                int dataRowIndexSheet4 = 5;
                Row currentRowSheet4;
                Cell cellDataSheet4;

                // Ghi dữ liệu chi tiết
                for (int i = 0; i < listDataMauTongHop4TheoNam.size(); i++) {
                    currentRowSheet4 = sheet4.getRow(dataRowIndexSheet4) != null
                            ? sheet4.getRow(dataRowIndexSheet4)
                            : sheet4.createRow(dataRowIndexSheet4);

                    // STT - A~0
                    cellDataSheet4 = currentRowSheet4.createCell(0);
                    cellDataSheet4.setCellValue(i + 1);
                    cellDataSheet4.setCellStyle(borderStyle);

                    // Loại sản phẩm - B~1
                    cellDataSheet4 = currentRowSheet4.createCell(1);
                    cellDataSheet4.setCellValue(listDataMauTongHop4TheoNam.get(i).getProductType());
                    cellDataSheet4.setCellStyle(borderStyle);

                    // Tên phôi thẻ - C~2
                    cellDataSheet4 = currentRowSheet4.createCell(2);
                    cellDataSheet4.setCellValue(listDataMauTongHop4TheoNam.get(i).getCardTemplateName());
                    cellDataSheet4.setCellStyle(borderStyle);

                    // Tên CardPortal - D~3
                    cellDataSheet4 = currentRowSheet4.createCell(3);
                    cellDataSheet4.setCellValue(listDataMauTongHop4TheoNam.get(i).getNameCardPortal());
                    cellDataSheet4.setCellStyle(borderStyle);

                    // Chất liệu - E~4
                    cellDataSheet4 = currentRowSheet4.createCell(4);
                    cellDataSheet4.setCellValue(listDataMauTongHop4TheoNam.get(i).getMaterial());
                    cellDataSheet4.setCellStyle(borderStyle);

                    // Dư đầu kỳ - F~5
                    Long beginningInventory = listDataMauTongHop4TheoNam.get(i).getBeginningInventory();
                    cellDataSheet4 = currentRowSheet4.createCell(5);
                    if (Objects.nonNull(beginningInventory) && beginningInventory != 0) {
                        cellDataSheet4.setCellValue(formatBigDecimal(new BigDecimal(beginningInventory)));
                    }
                    cellDataSheet4.setCellStyle(borderStyle);

                    // SL nhập kho - G~6
                    Long quantityInStock = listDataMauTongHop4TheoNam.get(i).getQuantityInStock();
                    cellDataSheet4 = currentRowSheet4.createCell(6);
                    if (Objects.nonNull(quantityInStock) && quantityInStock != 0) {
                        cellDataSheet4.setCellValue(formatBigDecimal(new BigDecimal(quantityInStock)));
                    }
                    cellDataSheet4.setCellStyle(borderStyle);

                    // SL xuất in thành công - H~7
                    Long quantityPrintedSuccessfully = listDataMauTongHop4TheoNam.get(i).getQuantityPrintedSuccessfully();
                    cellDataSheet4 = currentRowSheet4.createCell(7);
                    if (Objects.nonNull(quantityPrintedSuccessfully) && quantityPrintedSuccessfully != 0) {
                        cellDataSheet4.setCellValue(formatBigDecimal(new BigDecimal(quantityPrintedSuccessfully)));
                    }
                    cellDataSheet4.setCellStyle(borderStyle);

                    // SL lỗi (lỗi phôi/in lỗi/test) - I~8
                    Long quantityWithErrors = listDataMauTongHop4TheoNam.get(i).getQuantityWithErrors();
                    cellDataSheet4 = currentRowSheet4.createCell(8);
                    if (Objects.nonNull(quantityWithErrors) && quantityWithErrors != 0) {
                        cellDataSheet4.setCellValue(formatBigDecimal(new BigDecimal(quantityWithErrors)));
                    }
                    cellDataSheet4.setCellStyle(borderStyle);

                    // SL tồn kho - J~9
                    Long remainingInventory = listDataMauTongHop4TheoNam.get(i).getRemainingInventory();
                    cellDataSheet4 = currentRowSheet4.createCell(9);
                    if (Objects.nonNull(remainingInventory) && remainingInventory != 0) {
                        cellDataSheet4.setCellValue(formatBigDecimal(new BigDecimal(remainingInventory)));
                    }
                    cellDataSheet4.setCellStyle(borderStyle);

                    for (int col = 0; col <= 9; col++) {
                        Cell cell = currentRowSheet4.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                        if (col == 0) {
                            cell.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.CENTER));
                        } else if(col > 0 && col <= 4) {
                            cell.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.LEFT));
                        } else {
                            cell.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.LEFT, 1));
                        }
//                    cell.setCellStyle(totalStyle);
                    }

                    dataRowIndexSheet4++; // Nhảy 1 dòng
                }

                // Xử lý dòng tổng (Ghi đè lên dòng sau khi vòng for kết thúc)
                Row rowSumSheet4 = sheet4.getRow(dataRowIndexSheet4) != null
                        ? sheet4.getRow(dataRowIndexSheet4)
                        : sheet4.createRow(dataRowIndexSheet4);

                // Áp dụng totalStyle cho tất cả các ô trong dòng tổng
//                for (int col = 0; col <= 8; col++) {
//                    Cell cell = rowSumSheet4.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
//                    cell.setCellStyle(totalStyle);
//                }




                // Text tổng - C~2
                Cell cellSumSheet4 = rowSumSheet4.createCell(2);
                cellSumSheet4.setCellValue(GlobalConstant.TEXT_TONG);
                cellSumSheet4.setCellStyle(totalStyle);

                // Tổng Dư đầu kỳ - F~5
                long sumBeginningInventory = listDataMauTongHop4TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getBeginningInventory()))
                        .mapToLong(BCTHNXTReport::getBeginningInventory)
                        .sum();
                cellSumSheet4 = rowSumSheet4.createCell(5);
                if (sumBeginningInventory != 0) {
                    cellSumSheet4.setCellValue(formatBigDecimal(new BigDecimal(sumBeginningInventory)));
                }
                cellSumSheet4.setCellStyle(totalStyle);

                // Tổng SL nhập kho - G~6
                long sumQuantityInStock = listDataMauTongHop4TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getQuantityInStock()))
                        .mapToLong(BCTHNXTReport::getQuantityInStock)
                        .sum();
                cellSumSheet4 = rowSumSheet4.createCell(6);
                if (sumQuantityInStock != 0) {
                    cellSumSheet4.setCellValue(formatBigDecimal(new BigDecimal(sumQuantityInStock)));
                }
                cellSumSheet4.setCellStyle(totalStyle);

                // Tổng SL xuất in thành công - H~7
                long sumQuantityPrintedSuccessfully = listDataMauTongHop4TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getQuantityPrintedSuccessfully()))
                        .mapToLong(BCTHNXTReport::getQuantityPrintedSuccessfully)
                        .sum();
                cellSumSheet4 = rowSumSheet4.createCell(7);
                if (sumQuantityPrintedSuccessfully != 0) {
                    cellSumSheet4.setCellValue(formatBigDecimal(new BigDecimal(sumQuantityPrintedSuccessfully)));
                }
                cellSumSheet4.setCellStyle(totalStyle);

                // Tổng SL lỗi - I~8
                long sumQuantityWithErrors = listDataMauTongHop4TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getQuantityWithErrors()))
                        .mapToLong(BCTHNXTReport::getQuantityWithErrors)
                        .sum();
                cellSumSheet4 = rowSumSheet4.createCell(8);
                if (sumQuantityWithErrors != 0) {
                    cellSumSheet4.setCellValue(formatBigDecimal(new BigDecimal(sumQuantityWithErrors)));
                }
                cellSumSheet4.setCellStyle(totalStyle);

                // Tổng SL tồn kho - J~9
                long sumRemainingInventory = listDataMauTongHop4TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getRemainingInventory()))
                        .mapToLong(BCTHNXTReport::getRemainingInventory)
                        .sum();
                cellSumSheet4 = rowSumSheet4.createCell(9);
                if (sumRemainingInventory != 0) {
                    cellSumSheet4.setCellValue(formatBigDecimal(new BigDecimal(sumRemainingInventory)));
                }
                cellSumSheet4.setCellStyle(totalStyle);

                for (int col = 0; col <= 9; col++) {
                    Cell cell = rowSumSheet4.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    if(col == 2) {
                        cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.CENTER));
                    } else {
                        cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.LEFT, 1));
                    }
//                    cell.setCellStyle(totalStyle);
                }
            }

            if (!listDataBGLoiHangThang.isEmpty()) {
                // Xử lý sheet 3 - BG Loi Hang Thang
                Sheet sheet3 = workbook.getSheet("BG Loi HangThang");
                if (Objects.isNull(sheet3)) {
                    sheet3 = workbook.createSheet("BG Loi HangThang");
                }

                LocalDate today = LocalDate.now();
                LocalDate lastMonthDate = today.minusMonths(1);
                int month = lastMonthDate.getMonthValue(); // 1 - 12
                int year = lastMonthDate.getYear();

                // Set ngày xuất báo cáo
                Cell cellDate = sheet3.getRow(6) != null ? sheet3.getRow(6).getCell(0, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK) : sheet3.createRow(6).createCell(0);
                cellDate.setCellValue("Tháng " + month + " năm " + year);
                cellDate.setCellStyle(noBorder); // Áp dụng viền cho ô ngày tháng

                // Phần Data chi tiết (Từ A10 -> F~~)
                int dataRowIndexSheet3 = 9;
                Row currentRowSheet3;
                Cell cellDataSheet3;

                // Ghi dữ liệu chi tiết
                for (int i = 0; i < listDataBGLoiHangThang.size(); i++) {
                    currentRowSheet3 = sheet3.getRow(dataRowIndexSheet3) != null
                            ? sheet3.getRow(dataRowIndexSheet3)
                            : sheet3.createRow(dataRowIndexSheet3);

                    // STT - A~0
                    cellDataSheet3 = currentRowSheet3.createCell(0);
                    cellDataSheet3.setCellValue(i + 1);
                    cellDataSheet3.setCellStyle(borderStyle);

                    // Tên loại phôi - B~1
                    cellDataSheet3 = currentRowSheet3.createCell(1);
                    cellDataSheet3.setCellValue(listDataBGLoiHangThang.get(i).getCommodityName());
                    cellDataSheet3.setCellStyle(borderStyle);

                    // Tên CardPortal - C~2
                    cellDataSheet3 = currentRowSheet3.createCell(2);
                    cellDataSheet3.setCellValue(listDataBGLoiHangThang.get(i).getNameCardPortal());
                    cellDataSheet3.setCellStyle(borderStyle);

                    // Số lượng phôi lỗi - D~3
                    Long loi = listDataBGLoiHangThang.get(i).getQuantityPrintError();
                    cellDataSheet3 = currentRowSheet3.createCell(3);
                    if (Objects.nonNull(loi) && loi != 0) {
                        cellDataSheet3.setCellValue(formatBigDecimal(new BigDecimal(loi)));
                    }
                    cellDataSheet3.setCellStyle(borderStyle);

                    // Số lượng phôi in hỏng - E~4
                    Long hong = listDataBGLoiHangThang.get(i).getQuantityPrintFail();
                    cellDataSheet3 = currentRowSheet3.createCell(4);
                    if (Objects.nonNull(hong) && hong != 0) {
                        cellDataSheet3.setCellValue(formatBigDecimal(new BigDecimal(hong)));
                    }
                    cellDataSheet3.setCellStyle(borderStyle);

                    // Số lượng phôi in test - F~5
                    Long test = listDataBGLoiHangThang.get(i).getQuantityPrintTest();
                    cellDataSheet3 = currentRowSheet3.createCell(5);
                    if (Objects.nonNull(test) && test != 0) {
                        cellDataSheet3.setCellValue(formatBigDecimal(new BigDecimal(test)));
                    }
                    cellDataSheet3.setCellStyle(borderStyle);

                    // Tổng cộng - G~6
                    long total = (loi != null ? loi : 0) + (hong != null ? hong : 0) + (test != null ? test : 0);
                    cellDataSheet3 = currentRowSheet3.createCell(6);
                    if (total != 0) {
                        cellDataSheet3.setCellValue(formatBigDecimal(new BigDecimal(total)));
                    }
                    cellDataSheet3.setCellStyle(borderStyle);

                    for (int col = 0; col <= 6; col++) {
                        Cell cell = currentRowSheet3.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                        if (col == 0) {
                            cell.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.CENTER));
                        } else if(col == 1 || col == 2) {
                            cell.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.LEFT));
                        } else {
                            cell.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.LEFT, 1));
                        }
//                    cell.setCellStyle(totalStyle);
                    }

                    dataRowIndexSheet3++; // Nhảy 1 dòng
                }

                // Sau vòng for ghi dữ liệu chi tiết
                Row totalRow = sheet3.getRow(dataRowIndexSheet3) != null
                        ? sheet3.getRow(dataRowIndexSheet3)
                        : sheet3.createRow(dataRowIndexSheet3);


                // Ô A (merge với B, C) - ghi chữ "Tổng từng loại"
                Cell cellTotalLabel = totalRow.createCell(0);
                cellTotalLabel.setCellValue("Tổng từng loại");
                cellTotalLabel.setCellStyle(totalStyle);

                // Apply style cho cả merged cell
                totalRow.createCell(1).setCellStyle(totalStyle);
                totalRow.createCell(2).setCellStyle(totalStyle);

                // Merge ô A, B và C
                sheet3.addMergedRegion(new CellRangeAddress(
                        dataRowIndexSheet3, dataRowIndexSheet3, // fromRow, toRow
                        0, 2 // fromCol (A), toCol (C)
                ));

                // Tạo công thức SUM cho các cột số lượng (D, E, F, G)
                for (int col = 3; col <= 6; col++) {
                    Cell sumCell = totalRow.createCell(col);
                    char colLetter = (char) ('A' + col); // Tính chữ cái cột (D = 3 => 'D')
                    int startRow = 9; // Excel row = Java index + 1, dòng dữ liệu bắt đầu
                    int endRow = startRow + listDataBGLoiHangThang.size(); // Tính dòng cuối dựa trên số lượng item

                    // Đảm bảo endRow không nhỏ hơn startRow
                    if (endRow < startRow) {
                        endRow = startRow; // Nếu chỉ có 1 item, endRow = startRow
                    }

//                    String formula = String.format("SUM(%s%d:%s%d)", colLetter, startRow + 1, colLetter, endRow);
                    String formula = String.format("SUMPRODUCT(--%s%d:%s%d)", colLetter, startRow + 1, colLetter, endRow);
                    sumCell.setCellFormula(formula);
                    sumCell.setCellStyle(totalStyle);
                }


                for (int col = 0; col <= 6; col++) {
                    Cell cell = totalRow.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    if (col == 0) {
                        cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.CENTER));
                    } else if(col == 1 || col == 2) {
                        cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.LEFT));
                    } else {
                        cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.LEFT, 1));
                    }
//                    cell.setCellStyle(totalStyle);
                }

                // Tạo dòng text
                int signatureRow = dataRowIndexSheet3 + 3;
                Row textRow = sheet3.getRow(signatureRow) != null
                        ? sheet3.getRow(signatureRow)
                        : sheet3.createRow(signatureRow);
                sheet3.addMergedRegion(new CellRangeAddress(
                        signatureRow, signatureRow, // fromRow, toRow
                        0, 5 // fromCol (A), toCol (F)
                ));

                // Ô A (merge với A-F) - ghi chữ mô tả
                Cell cellTextLabel = textRow.createCell(0);
                cellTextLabel.setCellValue("Khi ký biên bản này, các Bên giao nhận đều hiểu rõ quy trình quy định về việc quản lý phôi thẻ hiện hành và đảm bảo số lượng/ chủng loại phôi in không thành công ở trên đã được cắt chíp, hủy từ và kiểm đếm cẩn thận.");
                cellTextLabel.setCellStyle(borderStyle);

                // Tạo font đậm cho các ô chữ ký
                CellStyle boldStyle = workbook.createCellStyle();
                Font boldFontSignature = workbook.createFont();
                boldFontSignature.setBold(true);
                boldStyle.setFont(boldFontSignature);
//                boldStyle.setBorderTop(BorderStyle.THIN);
//                boldStyle.setBorderBottom(BorderStyle.THIN);
//                boldStyle.setBorderLeft(BorderStyle.THIN);
//                boldStyle.setBorderRight(BorderStyle.THIN);
                boldStyle.setAlignment(HorizontalAlignment.CENTER);
                boldStyle.setVerticalAlignment(VerticalAlignment.CENTER);

                // Dòng chữ ký: Lập bảng, Bộ phận in thẻ, TP nền tảng thẻ & MC
                int signatureRow2 = signatureRow + 1;
                Row signatureRow2Data = sheet3.getRow(signatureRow2) != null
                        ? sheet3.getRow(signatureRow2)
                        : sheet3.createRow(signatureRow2);

                // Merge A-B cho "Lập bảng"
                sheet3.addMergedRegion(new CellRangeAddress(signatureRow2, signatureRow2, 0, 1));
                Cell cellLapBang = signatureRow2Data.createCell(0);
                cellLapBang.setCellValue("Lập bảng");
                cellLapBang.setCellStyle(boldStyle);

                // Merge C-D cho "Bộ phận in thẻ"
                sheet3.addMergedRegion(new CellRangeAddress(signatureRow2, signatureRow2, 2, 3));
                Cell cellBoPhan = signatureRow2Data.createCell(2);
                cellBoPhan.setCellValue("Bộ phận in thẻ");
                cellBoPhan.setCellStyle(boldStyle);

                // Merge E-F cho "TP nền tảng thẻ & MC"
                sheet3.addMergedRegion(new CellRangeAddress(signatureRow2, signatureRow2, 4, 5));
                Cell cellTP = signatureRow2Data.createCell(4);
                cellTP.setCellValue("TP nền tảng thẻ & MC");
                cellTP.setCellStyle(boldStyle);
            }
            if (CollectionUtils.isNotEmpty(listDataMauTongHop4TheoNam)) {
                // Xử lý sheet 5 - BC_phoi_ton_in_the_chon_phoi
                Sheet sheet5 = workbook.getSheet("BC_phoi_ton_in_the_chon_phoi");
                if (Objects.isNull(sheet5)) {
                    sheet5 = workbook.createSheet("BC_phoi_ton_in_the_chon_phoi");
                }

                // Điền giá trị vào placeholder "Ngày báo cáo {startDate}"
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy");
                String formattedStartDate = startDate;
                if (!isValidFormat("dd/MM/yyyy", startDate)) {
                    try {
                        formattedStartDate = outputFormat.format(inputFormat.parse(startDate));
                    } catch (ParseException e) {
                        log.error("Error parsing date: {}", e.getMessage());
                    }
                }

                String dateRange = String.format("Ngày báo cáo %s", formattedStartDate);
                Row headerRow = sheet5.getRow(2) != null ? sheet5.getRow(2) : sheet5.createRow(2);
                Cell headerCell = headerRow.getCell(0, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                headerCell.setCellValue(dateRange);
                headerCell.setCellStyle(noBorder); // Áp dụng viền cho ô ngày báo cáo

                // Phần Data chi tiết (Từ A6 -> E~~)
                int dataRowIndexSheet5 = 5;
                Row currentRowSheet5;
                Cell cellDataSheet5;

                // Ghi dữ liệu chi tiết
                for (int i = 0; i < listDataMauTongHop4TheoNam.size(); i++) {
                    currentRowSheet5 = sheet5.getRow(dataRowIndexSheet5) != null
                            ? sheet5.getRow(dataRowIndexSheet5)
                            : sheet5.createRow(dataRowIndexSheet5);

                    // STT - A~0
                    cellDataSheet5 = currentRowSheet5.createCell(0);
                    cellDataSheet5.setCellValue(i + 1);
                    cellDataSheet5.setCellStyle(borderStyle);

                    // Loại sản phẩm - B~1
                    cellDataSheet5 = currentRowSheet5.createCell(1);
                    cellDataSheet5.setCellValue(listDataMauTongHop4TheoNam.get(i).getProductType());
                    cellDataSheet5.setCellStyle(borderStyle);

                    // Tên phôi thẻ - C~2
                    cellDataSheet5 = currentRowSheet5.createCell(2);
                    cellDataSheet5.setCellValue(listDataMauTongHop4TheoNam.get(i).getCardTemplateName());
                    cellDataSheet5.setCellStyle(borderStyle);

                    // Tên CardPortal - D~3
                    cellDataSheet5 = currentRowSheet5.createCell(3);
                    cellDataSheet5.setCellValue(listDataMauTongHop4TheoNam.get(i).getNameCardPortal());
                    cellDataSheet5.setCellStyle(borderStyle);

                    // Chất liệu - E~4
                    cellDataSheet5 = currentRowSheet5.createCell(4);
                    cellDataSheet5.setCellValue(listDataMauTongHop4TheoNam.get(i).getMaterial());
                    cellDataSheet5.setCellStyle(borderStyle);

                    // SL tồn kho - F~5
                    Long remainingInventory = listDataMauTongHop4TheoNam.get(i).getRemainingInventory();
                    cellDataSheet5 = currentRowSheet5.createCell(5);
                    if (Objects.nonNull(remainingInventory) && remainingInventory != 0) {
                        cellDataSheet5.setCellValue(formatBigDecimal(new BigDecimal(remainingInventory)));
                    }
                    cellDataSheet5.setCellStyle(borderStyle);

                    for (int col = 0; col <= 5; col++) {
                        Cell cell = currentRowSheet5.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                        if (col == 0) {
                            cell.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.CENTER));
                        } else if(col > 0 && col <= 4) {
                            cell.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.LEFT));
                        } else {
                            cell.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.LEFT, 1));
                        }
//                    cell.setCellStyle(totalStyle);
                    }

                    dataRowIndexSheet5++; // Nhảy 1 dòng
                }

                // Xử lý dòng tổng (Ghi đè lên dòng sau khi vòng for kết thúc)
                Row rowSumSheet5 = sheet5.getRow(dataRowIndexSheet5) != null
                        ? sheet5.getRow(dataRowIndexSheet5)
                        : sheet5.createRow(dataRowIndexSheet5);

                // Áp dụng totalStyle cho tất cả các ô trong dòng tổng
//                for (int col = 0; col <= 4; col++) {
//                    Cell cell = rowSumSheet5.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
//                    cell.setCellStyle(totalStyle);
//                }


                // Text tổng - E~4
                Cell cellSumSheet5 = rowSumSheet5.createCell(4);
                cellSumSheet5.setCellValue(GlobalConstant.TEXT_TONG);
                cellSumSheet5.setCellStyle(totalStyle);

                // Tổng SL tồn kho - F~5
                long sumRemainingInventory = listDataMauTongHop4TheoNam.stream()
                        .filter(el -> Objects.nonNull(el.getRemainingInventory()))
                        .mapToLong(BCTHNXTReport::getRemainingInventory)
                        .sum();
                cellSumSheet5 = rowSumSheet5.createCell(5);
                if (sumRemainingInventory != 0) {
                    cellSumSheet5.setCellValue(formatBigDecimal(new BigDecimal(sumRemainingInventory)));
                }
                cellSumSheet5.setCellStyle(totalStyle);

                for (int col = 0; col <= 5; col++) {
                    Cell cell = rowSumSheet5.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    if (col == 4) {
                        cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.CENTER));
                    } else {
                        cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.LEFT, 1));
                    }
//                    cell.setCellStyle(totalStyle);
                }
            }
            if (CollectionUtils.isNotEmpty(listDataBaoCaoXuatInThePhanTan)) {
                // Xử lý sheet 6 - BC_Xuat_In_Phan_Tan
                Sheet sheet6 = workbook.getSheet("BC_Xuat_In_Phan_Tan");
                if (Objects.isNull(sheet6)) {
                    sheet6 = workbook.createSheet("BC_Xuat_In_Phan_Tan");
                }

                // Set ngày xuất báo cáo
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
                String currentDay = dateFormat.format(new Date());
                Row headerRow = sheet6.getRow(5) != null ? sheet6.getRow(5) : sheet6.createRow(5);
                Cell headerCell = headerRow.getCell(11, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                headerCell.setCellValue("Ngày xuất báo cáo: " + currentDay);
                headerCell.setCellStyle(noBorder); // Áp dụng viền cho ô ngày báo cáo

                // Phần Data chi tiết (Từ A20 -> N~~)
                int dataRowIndexSheet6 = 9; // Bắt đầu fill từ row 10 (Lùi 1 vì workbook đếm từ 0)
                Row currentRowSheet6;
                Cell cellDataSheet6;

                // Ghi dữ liệu chi tiết
                for (int i = 0; i < listDataBaoCaoXuatInThePhanTan.size(); i++) {
                    currentRowSheet6 = sheet6.getRow(dataRowIndexSheet6) != null
                            ? sheet6.getRow(dataRowIndexSheet6)
                            : sheet6.createRow(dataRowIndexSheet6);

                    // STT - A~0
                    cellDataSheet6 = currentRowSheet6.createCell(0);
                    cellDataSheet6.setCellValue(i + 1);
                    cellDataSheet6.setCellStyle(borderStyle);

                    // Ngày tháng XK - B~1
                    if (Strings.isNotBlank(listDataBaoCaoXuatInThePhanTan.get(i).getNgayThangXuatKho())) {
                        cellDataSheet6 = currentRowSheet6.createCell(1);
                        cellDataSheet6.setCellValue(listDataBaoCaoXuatInThePhanTan.get(i).getNgayThangXuatKho());
                        cellDataSheet6.setCellStyle(borderStyle);
                    } else {
                        cellDataSheet6 = currentRowSheet6.createCell(1);
                        cellDataSheet6.setCellStyle(borderStyle);
                    }

                    // Mã hàng - C~2
                    if (Strings.isNotBlank(listDataBaoCaoXuatInThePhanTan.get(i).getMaHangHoa())) {
                        cellDataSheet6 = currentRowSheet6.createCell(2);
                        cellDataSheet6.setCellValue(listDataBaoCaoXuatInThePhanTan.get(i).getMaHangHoa());
                        cellDataSheet6.setCellStyle(borderStyle);
                    } else {
                        cellDataSheet6 = currentRowSheet6.createCell(2);
                        cellDataSheet6.setCellStyle(borderStyle);
                    }

                    // Tên hàng hóa - D~3
                    if (Strings.isNotBlank(listDataBaoCaoXuatInThePhanTan.get(i).getTenHangHoa())) {
                        cellDataSheet6 = currentRowSheet6.createCell(3);
                        cellDataSheet6.setCellValue(listDataBaoCaoXuatInThePhanTan.get(i).getTenHangHoa());
                        cellDataSheet6.setCellStyle(borderStyle);
                    } else {
                        cellDataSheet6 = currentRowSheet6.createCell(3);
                        cellDataSheet6.setCellStyle(borderStyle);
                    }

                    // Tên CardPortal - E~4
                    if (Strings.isNotBlank(listDataBaoCaoXuatInThePhanTan.get(i).getNameCardPortal())) {
                        cellDataSheet6 = currentRowSheet6.createCell(4);
                        cellDataSheet6.setCellValue(listDataBaoCaoXuatInThePhanTan.get(i).getNameCardPortal());
                        cellDataSheet6.setCellStyle(borderStyle);
                    } else {
                        cellDataSheet6 = currentRowSheet6.createCell(4);
                        cellDataSheet6.setCellStyle(borderStyle);
                    }

                    // Mã CN - F~5
                    if (Strings.isNotBlank(listDataBaoCaoXuatInThePhanTan.get(i).getMaCN())) {
                        cellDataSheet6 = currentRowSheet6.createCell(5);
                        cellDataSheet6.setCellValue(listDataBaoCaoXuatInThePhanTan.get(i).getMaCN());
                        cellDataSheet6.setCellStyle(borderStyle);
                    } else {
                        cellDataSheet6 = currentRowSheet6.createCell(5);
                        cellDataSheet6.setCellStyle(borderStyle);
                    }

                    // Tên CN - G~6
                    if (Strings.isNotBlank(listDataBaoCaoXuatInThePhanTan.get(i).getTenCN())) {
                        cellDataSheet6 = currentRowSheet6.createCell(6);
                        cellDataSheet6.setCellValue(listDataBaoCaoXuatInThePhanTan.get(i).getTenCN());
                        cellDataSheet6.setCellStyle(borderStyle);
                    } else {
                        cellDataSheet6 = currentRowSheet6.createCell(6);
                        cellDataSheet6.setCellStyle(borderStyle);
                    }

                    // Active Plus - H~7
                    Long activePlus = listDataBaoCaoXuatInThePhanTan.get(i).getActivePlus();
                    cellDataSheet6 = currentRowSheet6.createCell(7);
                    if (Objects.nonNull(activePlus) && activePlus != 0) {
                        cellDataSheet6.setCellValue(formatBigDecimal(new BigDecimal(activePlus)));
                    }
                    cellDataSheet6.setCellStyle(borderStyle);

                    // Visa MDY - I~8
                    Long visaMDY = listDataBaoCaoXuatInThePhanTan.get(i).getVisaMDY();
                    cellDataSheet6 = currentRowSheet6.createCell(8);
                    if (Objects.nonNull(visaMDY) && visaMDY != 0) {
                        cellDataSheet6.setCellValue(formatBigDecimal(new BigDecimal(visaMDY)));
                    }
                    cellDataSheet6.setCellStyle(borderStyle);

                    // JCB MDY - J~9
                    Long jcbMDY = listDataBaoCaoXuatInThePhanTan.get(i).getJcbMDY();
                    cellDataSheet6 = currentRowSheet6.createCell(9);
                    if (Objects.nonNull(jcbMDY) && jcbMDY != 0) {
                        cellDataSheet6.setCellValue(formatBigDecimal(new BigDecimal(jcbMDY)));
                    }
                    cellDataSheet6.setCellStyle(borderStyle);

                    // Ruy băng mực - N~13
                    Long ruyBangMuc = listDataBaoCaoXuatInThePhanTan.get(i).getRuyBangMuc();
                    cellDataSheet6 = currentRowSheet6.createCell(13);
                    if (Objects.nonNull(ruyBangMuc) && ruyBangMuc != 0) {
                        cellDataSheet6.setCellValue(formatBigDecimal(new BigDecimal(ruyBangMuc)));
                    }
                    cellDataSheet6.setCellStyle(borderStyle);

                    // Thẻ cồn vệ sinh máy - O~14
                    Long theCon = listDataBaoCaoXuatInThePhanTan.get(i).getTheCon();
                    cellDataSheet6 = currentRowSheet6.createCell(14);
                    if (Objects.nonNull(theCon) && theCon != 0) {
                        cellDataSheet6.setCellValue(formatBigDecimal(new BigDecimal(theCon)));
                    }
                    cellDataSheet6.setCellStyle(borderStyle);

                    for (int col = 0; col <= 14; col++) {
                        Cell cell = currentRowSheet6.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                        if (col == 0) {
                            cell.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.CENTER));
                        } else if(col > 0 && col <= 6) {
                            cell.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.LEFT));
                        } else {
                            cell.setCellStyle(normalCellStyle(workbook, HorizontalAlignment.LEFT, 1));
                        }
//                    cell.setCellStyle(totalStyle);
                    }

                    dataRowIndexSheet6++;
                }

                // Xử lý dòng tổng
                currentRowSheet6 = sheet6.getRow(dataRowIndexSheet6) != null
                        ? sheet6.getRow(dataRowIndexSheet6)
                        : sheet6.createRow(dataRowIndexSheet6);

                // Áp dụng totalStyle cho tất cả các ô trong dòng tổng
//                for (int col = 0; col <= 13; col++) {
//                    Cell cell = currentRowSheet6.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
//                    cell.setCellStyle(totalStyle);
//                }



                // Text tổng - G~6
                Cell cellSumSheet6 = currentRowSheet6.createCell(6);
                cellSumSheet6.setCellValue(GlobalConstant.TEXT_TONG);
                cellSumSheet6.setCellStyle(totalStyle);

                // Tổng Active Plus - H~7
                long sumActivePlus = listDataBaoCaoXuatInThePhanTan.stream()
                        .filter(el -> Objects.nonNull(el.getActivePlus()))
                        .mapToLong(DataBaoCaoXuatInThePhanTan::getActivePlus)
                        .sum();
                cellSumSheet6 = currentRowSheet6.createCell(7);
                if (sumActivePlus != 0) {
                    cellSumSheet6.setCellValue(formatBigDecimal(new BigDecimal(sumActivePlus)));
                }
                cellSumSheet6.setCellStyle(totalStyle);

                // Tổng Visa MDY - I~8
                long sumVisaMDY = listDataBaoCaoXuatInThePhanTan.stream()
                        .filter(el -> Objects.nonNull(el.getVisaMDY()))
                        .mapToLong(DataBaoCaoXuatInThePhanTan::getVisaMDY)
                        .sum();
                cellSumSheet6 = currentRowSheet6.createCell(8);
                if (sumVisaMDY != 0) {
                    cellSumSheet6.setCellValue(formatBigDecimal(new BigDecimal(sumVisaMDY)));
                }
                cellSumSheet6.setCellStyle(totalStyle);

                // Tổng JCB MDY - J~9
                long sumJcbMDY = listDataBaoCaoXuatInThePhanTan.stream()
                        .filter(el -> Objects.nonNull(el.getJcbMDY()))
                        .mapToLong(DataBaoCaoXuatInThePhanTan::getJcbMDY)
                        .sum();
                cellSumSheet6 = currentRowSheet6.createCell(9);
                if (sumJcbMDY != 0) {
                    cellSumSheet6.setCellValue(formatBigDecimal(new BigDecimal(sumJcbMDY)));
                }
                cellSumSheet6.setCellStyle(totalStyle);

                // Tổng Ruy băng mực - N~13
                long sumRuyBangMuc = listDataBaoCaoXuatInThePhanTan.stream()
                        .filter(el -> Objects.nonNull(el.getRuyBangMuc()))
                        .mapToLong(DataBaoCaoXuatInThePhanTan::getRuyBangMuc)
                        .sum();
                cellSumSheet6 = currentRowSheet6.createCell(13);
                if (sumRuyBangMuc != 0) {
                    cellSumSheet6.setCellValue(formatBigDecimal(new BigDecimal(sumRuyBangMuc)));
                }
                cellSumSheet6.setCellStyle(totalStyle);

                // Tổng Thẻ cồn vệ sinh máy - O~14
                long sumTheCon = listDataBaoCaoXuatInThePhanTan.stream()
                        .filter(el -> Objects.nonNull(el.getTheCon()))
                        .mapToLong(DataBaoCaoXuatInThePhanTan::getTheCon)
                        .sum();
                cellSumSheet6 = currentRowSheet6.createCell(14);
                if (sumTheCon != 0) {
                    cellSumSheet6.setCellValue(formatBigDecimal(new BigDecimal(sumTheCon)));
                }
                cellSumSheet6.setCellStyle(totalStyle);
                for (int col = 0; col <= 14; col++) {
                    Cell cell = currentRowSheet6.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    if (col == 6) {
                        cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.CENTER));
                    } else {
                        cell.setCellStyle(sumCellStyle(workbook, HorizontalAlignment.LEFT, 1));
                    }
//                    cell.setCellStyle(totalStyle);
                }
            }
            //            if (CollectionUtils.isNotEmpty(listDataBGLoiHangThang)) {
//                // Xử lý sheet 7 - BC_TH_NXT_in_the_chon_phoi
//                Sheet sheet7 = workbook.getSheet("BG_Loi_HangThang");
//                if (Objects.isNull(sheet7)) {
//                    sheet7 = workbook.createSheet("BG_Loi_HangThang");
//                }
//
//                // Tạo style in đậm và căn giữa
//                CellStyle headerStyle = workbook.createCellStyle();
//                Font headerFont = workbook.createFont();
//                headerFont.setBold(true); // In đậm
//                headerStyle.setFont(headerFont);
//                headerStyle.setAlignment(HorizontalAlignment.CENTER); // Căn giữa
//
//                // Tạo style không in đậm cho ghi chú
//                CellStyle noteStyle = workbook.createCellStyle();
//                noteStyle.setAlignment(HorizontalAlignment.CENTER);
//
//                // Điền giá trị vào placeholder "Ngày báo cáo {startDate}"
//                Row headerRow = sheet7.getRow(6) != null ? sheet7.getRow(6) : sheet7.createRow(6);
//                Cell headerCell = headerRow.createCell(0); // Ô A7 (cột 0)
//                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");
//                SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy");
//                String formattedStartDate = startDate;
//                try {
//                    formattedStartDate = outputFormat.format(inputFormat.parse(startDate));
//                } catch (ParseException e) {
//                    log.error("Error parsing date: {}", e.getMessage());
//                }
//                String dateRange = String.format(formattedStartDate);
//                headerCell.setCellValue(dateRange);
//                headerCell.setCellStyle(headerStyle);
//
//                // Phần Data chi tiết (Từ A14 -> I~~)
//                int dataRowIndexSheet7 = 9;
//                Row currentRowSheet7;
//                Cell cellDataSheet7;
//
//                // Ghi dữ liệu chi tiết
//                for (int i = 0; i < listDataBGLoiHangThang.size(); i++) {
//                    currentRowSheet7 = sheet7.getRow(dataRowIndexSheet7) != null
//                            ? sheet7.getRow(dataRowIndexSheet7)
//                            : sheet7.createRow(dataRowIndexSheet7);
//
//                    // STT - A~0
//                    cellDataSheet7 = currentRowSheet7.createCell(0);
//                    cellDataSheet7.setCellValue(i + 1);
//
//                    // Tên loại phôi - B~1
//                    cellDataSheet7 = currentRowSheet7.createCell(1);
//                    cellDataSheet7.setCellValue(listDataBGLoiHangThang.get(i).getName());
//
//                    // Số lượng phôi lỗi - C~2
//                    cellDataSheet7 = currentRowSheet7.createCell(2);
//                    cellDataSheet7.setCellValue(listDataBGLoiHangThang.get(i).getErrorQuantity1());
//
//                    // Số lượng phôi in hỏng - D~3
//                    cellDataSheet7 = currentRowSheet7.createCell(3);
//                    cellDataSheet7.setCellValue(listDataBGLoiHangThang.get(i).getErrorQuantity2());
//
//                    // Số lượng phôi in test - E~4
//                    cellDataSheet7 = currentRowSheet7.createCell(4);
//                    cellDataSheet7.setCellValue(listDataBGLoiHangThang.get(i).getErrorQuantity3());
//
//                    // Tổng cộng - F~5
//                    cellDataSheet7 = currentRowSheet7.createCell(5);
//                    cellDataSheet7.setCellFormula(String.format("C%d+D%d+E%d", dataRowIndexSheet7 + 1, dataRowIndexSheet7 + 1, dataRowIndexSheet7 + 1));
//
//                    dataRowIndexSheet7++; // Nhảy 1 dòng
//                }
//
//                Row rowSumSheet7 = sheet7.getRow(dataRowIndexSheet7) != null
//                        ? sheet7.getRow(dataRowIndexSheet7)
//                        : sheet7.createRow(dataRowIndexSheet7);
//
//                // Tạo style cho dòng tổng: background xám, chữ in đậm
//                CellStyle totalStyle = workbook.createCellStyle();
//                Font totalFont = workbook.createFont();
//                totalFont.setBold(true); // Chữ in đậm
//                totalStyle.setFont(totalFont);
//                totalStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
//                totalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//                totalStyle.setAlignment(HorizontalAlignment.RIGHT);
//
//                for (int col = 0; col <= 5; col++) {
//                    Cell cell = rowSumSheet7.getCell(col) != null ? rowSumSheet7.getCell(col) : rowSumSheet7.createCell(col);
//                    cell.setCellStyle(totalStyle);
//                }
//
//                // Text tổng - B~1
//                Cell cellSumSheet4 = rowSumSheet7.createCell(1);
//                cellSumSheet4.setCellValue("Tổng từng loại");
//                cellSumSheet4.setCellStyle(totalStyle);
//
//                // Tổng SL tồn kho - C ~ 2
//                cellSumSheet4 = rowSumSheet7.createCell(2);
//                cellSumSheet4.setCellValue(listDataBGLoiHangThang.stream()
//                        .mapToLong(ErrorMonthlyReport::getErrorQuantity1)
//                        .sum());
//                cellSumSheet4.setCellStyle(totalStyle);
//
//                // Tổng SL tồn kho - D ~ 3
//                cellSumSheet4 = rowSumSheet7.createCell(3);
//                cellSumSheet4.setCellValue(listDataBGLoiHangThang.stream()
//                        .mapToLong(ErrorMonthlyReport::getErrorQuantity2)
//                        .sum());
//                cellSumSheet4.setCellStyle(totalStyle);
//
//                // Tổng SL tồn kho - E ~ 4
//                cellSumSheet4 = rowSumSheet7.createCell(4);
//                cellSumSheet4.setCellValue(listDataBGLoiHangThang.stream()
//                        .mapToLong(ErrorMonthlyReport::getErrorQuantity3)
//                        .sum());
//                cellSumSheet4.setCellStyle(totalStyle);
//
//                // Tổng SL tồn kho - F ~ 5
//                cellSumSheet4 = rowSumSheet7.createCell(5);
//                cellSumSheet4.setCellFormula(String.format("SUM(C%d:E%d)", dataRowIndexSheet7 + 1, dataRowIndexSheet7 + listDataBGLoiHangThang.size()));
//                cellSumSheet4.setCellStyle(totalStyle);
//
//                // Thêm ghi chú cuối bảng
//                int noteRowIndex = dataRowIndexSheet7 + 2;
//                Row noteRow = sheet7.createRow(noteRowIndex);
//                Cell noteCell = noteRow.createCell(0);
//                CellStyle noteStyle1 = workbook.createCellStyle();
//                noteStyle1.setWrapText(true); // Thêm wrap text
//                noteCell.setCellValue(GlobalConstant.FOOTER_REPORT);
//                noteCell.setCellStyle(noteStyle1);
//
//                // Thêm dòng chữ ký với các cột riêng biệt
//                Row signRow = sheet7.createRow(noteRowIndex + 1);
//                Cell signCell1 = signRow.createCell(0);
//                signCell1.setCellValue("Lập bảng");
//                signCell1.setCellStyle(headerStyle);
//                Cell signCell2 = signRow.createCell(2);
//                signCell2.setCellValue("Bộ phận in thẻ");
//                signCell2.setCellStyle(headerStyle);
//                Cell signCell3 = signRow.createCell(4);
//                signCell3.setCellValue("TP nền tảng thẻ & MC");
//                signCell3.setCellStyle(headerStyle);
//
//                // Gộp ô cho ghi chú
//                sheet7.addMergedRegion(new CellRangeAddress(noteRowIndex, noteRowIndex, 0, 5));
//            }            // 5. Ghi workbook ra file
            workbook.write(outputStream);
        } catch (IOException e) {
            log.error(MessageConstant.LOI_GENERATE_FILE, e);
            e.printStackTrace();
        } catch (Exception e) {
            log.error(MessageConstant.LOI_GENERATE_FILE, e);
            e.printStackTrace();
        }
        return outputStream.toByteArray();
    }
    //huydq 27_07_25_end
    public static void populateRow(Row row, Object[] cellValues, CellStyle cellStyle) {
        for (int i = 0; i < cellValues.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellStyle(cellStyle);
            if (cellValues[i] instanceof String) {
                cell.setCellValue((String) cellValues[i]);
            } else if (cellValues[i] instanceof Integer) {
                cell.setCellValue((Integer) cellValues[i]);
            }
        }
    }

    public static void populateRow(Row row, Object[] cellValues, CellStyle cellStyle, Workbook workbook) {
        for (int i = 0; i < cellValues.length; i++) {
            Cell cell = row.createCell(i);
            if (i == 0) {
                cell.setCellStyle(normalCellStyle(workbook,HorizontalAlignment.CENTER, 1));
            } else {
                cell.setCellStyle(cellStyle);

            }
            if (cellValues[i] instanceof String) {
                cell.setCellValue((String) cellValues[i]);
            } else if (cellValues[i] instanceof Integer) {
                cell.setCellValue((Integer) cellValues[i]);
            }
        }
    }


    private static CellStyle normalCellStyleInventoryAccounting(Workbook workbook) {
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setWrapText(true);

        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 11);
        font.setFontName("Times New Roman");
        cellStyle.setFont(font);

        return cellStyle;
    }

    private byte[] convertWorkbookToByteArrayInventoryAccounting(Workbook workbook) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            workbook.write(bos);
            return bos.toByteArray();
        } finally {
            bos.close();
        }
    }


    private static boolean isValidFormat(String format, String value) {
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        sdf.setLenient(false); // không chấp nhận ngày tháng sai kiểu (ví dụ 32/01/2024)
        try {
            Date date = sdf.parse(value);
            return sdf.format(date).equals(value); // kiểm tra lại xem format ra có khớp y chang không
        } catch (ParseException e) {
            return false;
        }
    }

    public static String truncate(String s, Integer maxLen) {
        if (Strings.isBlank(s) || Objects.isNull(maxLen)) {
            return s;
        }
        return s.length() > maxLen ? (s.substring(0, maxLen) + "...") : s;
    }


    private BigDecimal toBigDecimal(Double value) {
        return value != null ? BigDecimal.valueOf(value) : BigDecimal.ZERO;
    }

    @Override
    public byte[] exportReportMonth1(ExportReportMonthRequest request) throws IOException {
        
        String monthInput = request.getMonth();
        String[] monthParts = monthInput.split("/");

        if (monthParts.length != 2) {
            throw new ApplicationException("Format tháng không hợp lệ. Vui lòng nhập theo định dạng MM/yyyy");
        }

        int month;
        int year;
        try {
            month = Integer.parseInt(monthParts[0]);
            year = Integer.parseInt(monthParts[1]);

            // Validate month (1-12)
            if (month < 1 || month > 12) {
                throw new ApplicationException("Tháng không hợp lệ. Vui lòng nhập từ 1-12");
            }

        } catch (NumberFormatException e) {
            throw new ApplicationException("Format tháng không hợp lệ. Vui lòng nhập theo định dạng MM/yyyy ");
        }

        
        LocalDateTime startLocalDateTime;
        LocalDateTime endLocalDateTime;
        try {
            // Tính startDate: ngày đầu tiên của tháng lúc 00:00:00
            startLocalDateTime = LocalDateTime.of(year, month, 1, 0, 0, 0);

            // Tính endDate: ngày cuối cùng của tháng lúc 23:59:59
            LocalDate firstDayOfMonth = LocalDate.of(year, month, 1);
            LocalDate lastDayOfMonth = firstDayOfMonth.withDayOfMonth(firstDayOfMonth.lengthOfMonth());
            endLocalDateTime = lastDayOfMonth.atTime(23, 59, 59);
        } catch (DateTimeException e) {
            throw new ApplicationException("Ngày tháng không hợp lệ: " + e.getMessage());
        }

        // Format startDate và endDate cho query
        String startDate = startLocalDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String endDate = endLocalDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        // Lấy ngày hiện tại để dùng cho các query "từ ngày đến hiện tại"
        String currentDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));


        // tính ngày của tháng trước
        startLocalDateTime = LocalDateTime.of(year, month, 1, 0, 0, 0);

        LocalDate firstDayOfMonth = LocalDate.of(year, month, 1);
        LocalDate lastDayOfMonth = firstDayOfMonth.withDayOfMonth(firstDayOfMonth.lengthOfMonth());
        endLocalDateTime = lastDayOfMonth.atTime(23, 59, 59);

        LocalDateTime startPreviousMonth = null;
        LocalDateTime endPreviousMonth = null;
        String startPreviousMonthStr = null;
        String endPreviousMonthStr = null;

        if (CollectionUtils.isEmpty(request.getCodeL2())) {
            LocalDate previousMonth = firstDayOfMonth.minusMonths(1);

            startPreviousMonth = previousMonth.withDayOfMonth(1).atStartOfDay();
            LocalDate lastDayPrevious = previousMonth.withDayOfMonth(previousMonth.lengthOfMonth());
            endPreviousMonth = lastDayPrevious.atTime(23, 59, 59);

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            startPreviousMonthStr = startPreviousMonth.format(formatter);
            endPreviousMonthStr = endPreviousMonth.format(formatter);

        }



        // 1. Lấy dữ liệu chính với các tiêu chí lọc
        List<ReportMonthResponse> responses = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(request.getCodeL2())) {
            var listIdPartition = ListUtils.partition(request.getCodeL2(), 500);
            responses = listIdPartition.stream()
                    .flatMap(codeL2 ->
                            nativeQueryRepository
                                    .getDataReportMonth(
                                            request.getWarehouseIds(),
                                            request.getCardGroup(),
                                            request.getCardIssuer(),
                                            codeL2,
                                            request.getParentID(),
                                            request.getCodeL1(),
                                            request.getNameL1(),
                                            request.getNameL2()
                                    ).stream())
                    .toList();
        } else {
            responses = nativeQueryRepository
                    .getDataReportMonth(
                            request.getWarehouseIds(),
                            request.getCardGroup(),
                            request.getCardIssuer(),
                            request.getCodeL2(),
                            request.getParentID(),
                            request.getCodeL1(),
                            request.getNameL1(),
                            request.getNameL2()
                    );
        }

        // 2. Lấy danh mục hàng hóa cấp 1 từ API
        // Chỉ lấy những hàng hóa cấp 1 có ParentID xuất hiện trong kết quả query (tối ưu: không lấy tất cả)
        Map<Integer, CatCommodityTypeCategoryAPI> mapLstHhLevel1 = new HashMap<>();
        try {
            // Lấy danh sách ParentID duy nhất từ kết quả query
            Set<Integer> parentIds = responses.stream()
                    .map(ReportMonthResponse::getParentID)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            
            if (!parentIds.isEmpty()) {
                CatCommodityTypeCategorySearchRequest requestApi = new CatCommodityTypeCategorySearchRequest();
                requestApi.setType(1);
                var lstHhLevel1 = pamsInventoryCommonClient.getCommodityTypeCategoryV2(requestApi).getData();
                // Chỉ giữ lại những hàng hóa cấp 1 có ID trong danh sách ParentID đã filter
                mapLstHhLevel1 = lstHhLevel1.stream()
                        .filter(Objects::nonNull)
                        .filter(el -> Objects.nonNull(el.getCommodityTypeCategoryID()))
                        .filter(el -> parentIds.contains(el.getCommodityTypeCategoryID()))
                        .collect(Collectors.toMap(CatCommodityTypeCategoryAPI::getCommodityTypeCategoryID,
                                e -> e, (e1, e2) -> e1));
            }
        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory_Common Error");
            log.error("Lỗi kết nối tới hệ thống PAMS_INVENTORY_COMMON : " + e.getMessage());
        }

        // 3. Lấy các số liệu phát sinh và mapping
        /// Lấy thông tin số lượng tồn kho hiện tại
        
        var dataTonKhoHienTai = nativeQueryRepository.getDataReportMonthSLTonKhoHienTai(
                request.getWarehouseIds());

        Map<String, ReportMonthResponse> dataTonKhoHienTaiMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataTonKhoHienTai)) {
                dataTonKhoHienTaiMapping = dataTonKhoHienTai.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setSlTonKhoHienTai(e1.getSlTonKhoHienTai() + e2.getSlTonKhoHienTai());
                                return e1;
                            }
                    ));
        }


        /// Lấy thông tin số lượng nhập kho (từ ngày đến ngày)
        var dataNhapKho = nativeQueryRepository.getDataReportMonthSLNhapKho(
                request.getWarehouseIds(), startDate, endDate);
        Map<String, ReportMonthResponse> dataNhapKhoMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataNhapKho)) {
            dataNhapKhoMapping = dataNhapKho.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase(),
                            e -> e,
                            (e1, e2) -> {
                                double nhap1 = Optional.ofNullable(e1.getNhapTrongKy()).orElse(0.0);
                                double nhap2 = Optional.ofNullable(e2.getNhapTrongKy()).orElse(0.0);
                                e1.setNhapTrongKy(nhap1 + nhap2);
                                return e1;
                            }
                    ));

        }

        /// Lấy thông tin số lượng nhập kho (từ ngày đến hiện tại)
        
        var dataNhapKhoTuNgayDenHienTai = nativeQueryRepository.getDataReportMonthSLNhapKho(
                request.getWarehouseIds(), startDate, endDate);
        Map<String, ReportMonthResponse> dataNhapKhoTuNgayDenHienTaiMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataNhapKhoTuNgayDenHienTai)) {
            dataNhapKhoTuNgayDenHienTaiMapping = dataNhapKhoTuNgayDenHienTai.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setSlNhapKhoTuNgayDenHienTai(e1.getSlNhapKhoTuNgayDenHienTai() + e2.getSlNhapKhoTuNgayDenHienTai());
                                return e1;
                            }
                    ));
        }

        /// Lấy thông tin số lượng tái nhập (từ ngày đến hiện tại)
      
        var dataTaiNhapTuNgayDenHienTai = nativeQueryRepository.getDataReportMonthSLTaiNhap(
                request.getWarehouseIds(), startDate, endDate);
        Map<String, ReportMonthResponse> dataTaiNhapTuNgayDenHienTaiMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataTaiNhapTuNgayDenHienTai)) {
            dataTaiNhapTuNgayDenHienTaiMapping = dataTaiNhapTuNgayDenHienTai.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setSlTaiNhapTuNgayDenHienTai(e1.getSlTaiNhapTuNgayDenHienTai() + e2.getSlTaiNhapTuNgayDenHienTai());
                                return e1;
                            }
                    ));
        }

        /// Lấy thông tin số lượng điều chuyển đến (từ ngày đến hiện tại)
       
        var dataDCDenTuNgayDenHienTai = nativeQueryRepository.getDataReportMonthSLDCDen(
                request.getWarehouseIds(), startDate, endDate);
        Map<String, ReportMonthResponse> dataDCDenTuNgayDenHienTaiMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataDCDenTuNgayDenHienTai)) {
            dataDCDenTuNgayDenHienTaiMapping = dataDCDenTuNgayDenHienTai.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setSlDCDenTuNgayDenHienTai(e1.getSlDCDenTuNgayDenHienTai() + e2.getSlDCDenTuNgayDenHienTai());
                                return e1;
                            }
                    ));
        }

        /// Lấy thông tin số lượng xuất dùng/thanh lý (từ ngày đến hiện tại)
        
        var dataXuatDungThanhLyTuNgayDenHienTai = nativeQueryRepository.getDataReportMonthSLXuatDungThanhLy(
                request.getWarehouseIds(), startDate, endDate);
        Map<String, ReportMonthResponse> dataXuatDungThanhLyTuNgayDenHienTaiMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataXuatDungThanhLyTuNgayDenHienTai)) {
            dataXuatDungThanhLyTuNgayDenHienTaiMapping = dataXuatDungThanhLyTuNgayDenHienTai.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setSlXuatDungThanhLyTuNgayDenHienTai(e1.getSlXuatDungThanhLyTuNgayDenHienTai() + e2.getSlXuatDungThanhLyTuNgayDenHienTai());
                                return e1;
                            }
                    ));
        }

        /// Lấy thông tin số lượng xuất dùng/thanh lý bi hold

        var dataAnPhamXuatDungTuDieuChuyenBiHold = nativeQueryRepository.getDataAnPhamXuatDungTuDieuChuyenChuaDongHoSo(
                request.getWarehouseIds(), startDate, endDate);
        Map<String, ReportMonthResponse> dataAnPhamXuatDungTuDieuChuyenBiHoldMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataAnPhamXuatDungTuDieuChuyenBiHold)) {
            dataAnPhamXuatDungTuDieuChuyenBiHoldMapping = dataAnPhamXuatDungTuDieuChuyenBiHold.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setSlAnPhamXuatDungTuDCBiHold(e1.getSlAnPhamXuatDungTuDCBiHold()
                                        + e2.getSlAnPhamXuatDungTuDCBiHold());
                                return e1;
                            }
                    ));
        }

        /// Lấy thông tin số lượng xuất dùng/thanh lý bi hold

        var dataAnPhamXuatDungTuDieuChuyen = nativeQueryRepository.getDataAnPhamXuatDungTuDieuChuyen(
                request.getWarehouseIds(), startDate, endDate);
        Map<String, ReportMonthResponse> dataAnPhamXuatDungTuDieuChuyenMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataAnPhamXuatDungTuDieuChuyen)) {
            dataAnPhamXuatDungTuDieuChuyenMapping = dataAnPhamXuatDungTuDieuChuyen.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setSlAnPhamXuatDungTuDC(e1.getSlAnPhamXuatDungTuDC()
                                        + e2.getSlAnPhamXuatDungTuDC());
                                return e1;
                            }
                    ));
        }

        /// Lấy thông tin số lượng xuất dùng/thanh lý bi hold

        var dataXuatDungThanhLyBiHold = nativeQueryRepository.getDataReportMonthSLXDTLChuaDongHoSo(
                request.getWarehouseIds(), null, null);
        Map<String, ReportMonthResponse> dataXuatDungThanhLyBiHoldMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataXuatDungThanhLyBiHold)) {
            dataXuatDungThanhLyBiHoldMapping = dataXuatDungThanhLyBiHold.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setSlXuatDungThanhLyBiHold(e1.getSlXuatDungThanhLyBiHold()
                                        + e2.getSlXuatDungThanhLyBiHold());
                                return e1;
                            }
                    ));
        }

        /// Lấy thông tin số lượng điều chuyển đi (từ ngày đến hiện tại)

        var dataDCDiBiHold = nativeQueryRepository.getDataReportMonthSLDCDiChuaDongHoSo(
                request.getWarehouseIds(), null, null);
        Map<String, ReportMonthResponse> dataDCDiBiHoldMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataDCDiBiHold)) {
            dataDCDiBiHoldMapping = dataDCDiBiHold.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setSlDCDiBiHold(e1.getSlDCDiBiHold() + e2.getSlDCDiBiHold());
                                return e1;
                            }
                    ));
        }

        /// Lấy thông tin số lượng điều chuyển đi (từ ngày đến hiện tại)
        
        var dataDCDiTuNgayDenHienTai = nativeQueryRepository.getDataReportMonthSLDCDi(
                request.getWarehouseIds(), startDate, currentDate);
        Map<String, ReportMonthResponse> dataDCDiTuNgayDenHienTaiMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataDCDiTuNgayDenHienTai)) {
            dataDCDiTuNgayDenHienTaiMapping = dataDCDiTuNgayDenHienTai.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setSlDCDiTuNgayDenHienTai(e1.getSlDCDiTuNgayDenHienTai() + e2.getSlDCDiTuNgayDenHienTai());
                                return e1;
                            }
                    ));
        }

        /// Lấy thông tin IN APP, IN LO, IN OUTSOURCE
        var dataInApp = nativeQueryRepository.getDataReportMonthInApp(
                request.getWarehouseIds(), startDate, endDate);
        Map<String, ReportMonthResponse> dataInAppMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataInApp)) {
            dataInAppMapping = dataInApp.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setInApp(e1.getInApp() + e2.getInApp());
                                return e1;
                            }
                    ));
        }

        var dataInLo = nativeQueryRepository.getDataReportMonthInLo(
                request.getWarehouseIds(), startDate, endDate);
        Map<String, ReportMonthResponse> dataInLoMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataInLo)) {
            dataInLoMapping = dataInLo.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setInLo(e1.getInLo() + e2.getInLo());
                                return e1;
                            }
                    ));
        }

        var dataInOutsource = nativeQueryRepository.getDataReportMonthInOutsource(
                request.getWarehouseIds(), startDate, endDate);
        Map<String, ReportMonthResponse> dataInOutsourceMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataInOutsource)) {
            dataInOutsourceMapping = dataInOutsource.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setInOutsource(e1.getInOutsource() + e2.getInOutsource());
                                return e1;
                            }
                    ));
        }


        /// Lấy thông tin xuất điều chuyển chi nhánh
        var dataXuatDCCN = nativeQueryRepository.getDataReportMonthXuatDCCN(
                request.getWarehouseIds(), startDate, endDate);
        Map<String, ReportMonthResponse> dataXuatDCCNMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataXuatDCCN)) {
            dataXuatDCCNMapping = dataXuatDCCN.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setXuatDieuChuyenChiNhanh(e1.getXuatDieuChuyenChiNhanh() + e2.getXuatDieuChuyenChiNhanh());
                                return e1;
                            }
                    ));
        }

        /// Lấy thông tin phôi lỗi, hỏng, test
        var dataPhoiLoi = nativeQueryRepository.getDataReportMonthPhoiLoi(
                request.getWarehouseIds(), startDate, endDate);
        Map<String, ReportMonthResponse> dataPhoiLoiMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataPhoiLoi)) {
            dataPhoiLoiMapping = dataPhoiLoi.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setPhoiLoi(e1.getPhoiLoi() + e2.getPhoiLoi());
                                return e1;
                            }
                    ));
        }

        var dataPhoiInHong = nativeQueryRepository.getDataReportMonthPhoiInHong(request.getWarehouseIds(), startDate, endDate);
        Map<String, ReportMonthResponse> dataPhoiInHongMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataPhoiInHong)) {
            dataPhoiInHongMapping = dataPhoiInHong.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setPhoiInHong(e1.getPhoiInHong() + e2.getPhoiInHong());
                                return e1;
                            }
                    ));
        }

        var dataPhoiInTest = nativeQueryRepository.getDataReportMonthPhoiInTest(request.getWarehouseIds(), startDate, endDate);
        Map<String, ReportMonthResponse> dataPhoiInTestMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataPhoiInTest)) {
            dataPhoiInTestMapping = dataPhoiInTest.stream().filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getCommodityCodeL2()) && Objects.nonNull(el.getWareHouseID()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2() + el.getWareHouseID(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setPhoiInTest(e1.getPhoiInTest() + e2.getPhoiInTest());
                                return e1;
                            }
                    ));
        }

        // Điều chuyển nội bộ theo từng ngày (từ wh_DCTransferOrders, wh_DCTransferDetails)
        
        var dcTheoNgayList = nativeQueryRepository.getDataReportMonthDCDenTheoNgay(
                request.getWarehouseIds(), startDate, endDate);

        // Map: commodityCodeL2 + warehouseId + ngày → số lượng
        Map<String, Double> dcTheoNgayMap = new HashMap<>();

        if (CollectionUtils.isNotEmpty(dcTheoNgayList)) {
            dcTheoNgayMap = dcTheoNgayList.stream()
                    .filter(Objects::nonNull)
                    .filter(el ->
                            Strings.isNotBlank(el.getCommodityCodeL2())
                                    && el.getWareHouseID() != null
                                    && el.getNgay() != null
                    )
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim()
                                    + "_" + el.getWareHouseID()
                                    + "_" + el.getNgay().format(DateTimeFormatter.ISO_LOCAL_DATE),
                            el -> el.getSoLuongDC() != null ? el.getSoLuongDC() : 0D,
                            Double::sum
                    ));
        }


        // Map: commondityCode52 + warehouseId + ngày → SL ấn phẩm đi kèm (slAnPhamDiKem)
        // Lưu ý: để map được vào dòng CommodityCodeL2 bắt đầu 52, commondityCode52 phải trùng giá trị với commodityCodeL2.

        var anPham52TheoNgayList = nativeQueryRepository.getDataReportMonthAnPhamTheoNgay(
                request.getWarehouseIds(), startDate, endDate);

        Map<String, Double> anPham52TheoNgayMap = new HashMap<>();

        if (CollectionUtils.isNotEmpty(anPham52TheoNgayList)) {
            anPham52TheoNgayMap = anPham52TheoNgayList.stream()
                    .filter(Objects::nonNull)
                    .filter(el ->
                            Strings.isNotBlank(el.getCommondityCode52())
                                    && el.getWareHouseID() != null
                                    && el.getNgay() != null
                    )
                    .collect(Collectors.toMap(
                            el -> el.getCommondityCode52().trim()
                                    + "_" + el.getWareHouseID()
                                    + "_" + el.getNgay().format(DateTimeFormatter.ISO_LOCAL_DATE),
                            el -> el.getSlAnPhamDiKem() != null ? el.getSlAnPhamDiKem() : 0D,
                            Double::sum
                    ));
        }
        

        // Sử dụng trực tiếp dcTheoNgayMap để fill dữ liệu các cột ngày

        // 5. Tạo danh sách tất cả các ngày trong tháng
        List<LocalDate> listNgayTrongThang = new ArrayList<>();

        // Chuyển LocalDateTime sang LocalDate để tạo danh sách ngày
        LocalDate start = startLocalDateTime.toLocalDate();
        LocalDate end = endLocalDateTime.toLocalDate();

        LocalDate current = start;
        while (!current.isAfter(end)) {
            listNgayTrongThang.add(current);
            current = current.plusDays(1);
        }

        // 6. Load template Excel
        String filePath = "template/export/BAO_CAO_XUAT_NHAP_TON_THANG.xlsx";
        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();
        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0); // Hoặc tên sheet cụ thể

        // 6.1. Fill giá trị vào header: Từ ngày, Đến ngày, Kho xuất
        // Lấy danh sách tên kho
        List<RpWarehouse> warehouses = rpWarehouseRepository.findAllByWarehouseIdInAndDeleted(
                request.getWarehouseIds(), 0);
        String warehouseNames = warehouses.stream()
                .map(RpWarehouse::getName)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));

        DateTimeFormatter excelDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String formattedStartDate = startLocalDateTime.format(excelDateFormatter);
        String formattedEndDate = endLocalDateTime.format(excelDateFormatter);


        // Fill vào dòng 2 (index 1): Từ ngày và Đến ngày
        Row rowDate = sheet.getRow(1);
        if (rowDate == null) {
            rowDate = sheet.createRow(1);
        }

        // Tìm cell có chứa "Từ ngày" và fill giá trị vào cell tiếp theo
        for (int col = 0; col < 20; col++) {
            Cell cell = rowDate.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            String cellValue = cell.getStringCellValue();
            if (cellValue != null && cellValue.contains("Từ ngày")) {
                // Fill giá trị vào cell tiếp theo
                Cell valueCell = rowDate.getCell(col + 1, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                valueCell.setCellValue(formattedStartDate);
                break;
            }
        }

        // Tìm cell có chứa "Đến ngày" và fill giá trị vào cell tiếp theo
        for (int col = 0; col < 20; col++) {
            Cell cell = rowDate.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            String cellValue = cell.getStringCellValue();
            if (cellValue != null && cellValue.contains("Đến ngày")) {
                // Fill giá trị vào cell tiếp theo
                Cell valueCell = rowDate.getCell(col + 1, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                valueCell.setCellValue(formattedEndDate);
                break;
            }
        }

        // Fill vào dòng 3 (index 2): Kho xuất
        Row rowWarehouse = sheet.getRow(2);
        if (rowWarehouse == null) {
            rowWarehouse = sheet.createRow(2);
        }

        // Tìm cell có chứa "Kho xuất" và fill giá trị vào cell tiếp theo
        for (int col = 0; col < 20; col++) {
            Cell cell = rowWarehouse.getCell(col, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            String cellValue = cell.getStringCellValue();
            if (cellValue != null && cellValue.contains("Kho xuất")) {
                // Fill giá trị vào cell tiếp theo
                Cell valueCell = rowWarehouse.getCell(col + 1, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                valueCell.setCellValue(warehouseNames);
                break;
            }
        }

        // 7. Set header cho các cột ngày (2 dòng header)
        // Dòng header 1: Ngày theo format ddMMyyyy (merge 2 cột Tên và SL)
        Row headerRow1 = sheet.getRow(4); // Dòng 5 (index 4)
        if (headerRow1 == null) {
            headerRow1 = sheet.createRow(4);
        }

        // Dòng header 2: Tên và SL cho từng ngày
//        Row headerRow2 = sheet.getRow(5); // Dòng 6 (index 5)
//        if (headerRow2 == null) {
//            headerRow2 = sheet.createRow(5);
//        }

        // Fill header cho các cột ngày động (bắt đầu từ cột 21 - do thêm cột Tên CardPortal)
        // Mỗi ngày chỉ có 1 cột: Số lượng điều chuyển nội bộ (đã trừ phôi lỗi hỏng)
        // Header hiển thị ngày theo format dd/MM/yyyy
        int headerColIndex = 21;

        // Tạo CellStyle cho header ngày
        CellStyle headerNgayStyle = workbook.createCellStyle();

        // Căn giữa ngang & dọc
        headerNgayStyle.setAlignment(HorizontalAlignment.CENTER);
        headerNgayStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        // Background: Orange (Accent 2 ~ 40%)
        headerNgayStyle.setFillForegroundColor(IndexedColors.LIGHT_ORANGE.getIndex());
        headerNgayStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Border
        headerNgayStyle.setBorderTop(BorderStyle.THIN);
        headerNgayStyle.setBorderBottom(BorderStyle.THIN);
        headerNgayStyle.setBorderLeft(BorderStyle.THIN);
        headerNgayStyle.setBorderRight(BorderStyle.THIN);

        // Font bold
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerNgayStyle.setFont(headerFont);

        // Tạo header các ngày
        for (LocalDate ngay : listNgayTrongThang) {
            Cell headerNgayCell = headerRow1.createCell(headerColIndex);
            headerNgayCell.setCellValue(ngay.format(excelDateFormatter));
            headerNgayCell.setCellStyle(headerNgayStyle);
            headerColIndex++;
        }


        // 8. Fill dữ liệu vào sheet
        int rowIndex = 5; // Bắt đầu từ dòng 5 (index 4) - sau 2 dòng header
        int index = 0;
        CellStyle cellStyle = normalCellStyle(workbook);
        CellStyle cellStyleStt = normalCellStyle(workbook, HorizontalAlignment.CENTER, 1);

        // phân cách hàng nghìn
        DataFormat dataFormat = workbook.createDataFormat();

        CellStyle numberStyle = workbook.createCellStyle();
        numberStyle.cloneStyleFrom(cellStyle);
        numberStyle.setDataFormat(dataFormat.getFormat("#,##0"));

        CellStyle numberCenterStyle = workbook.createCellStyle();
        numberCenterStyle.cloneStyleFrom(cellStyle);
        numberCenterStyle.setAlignment(HorizontalAlignment.CENTER);
        numberCenterStyle.setDataFormat(dataFormat.getFormat("#,##0"));


        for (ReportMonthResponse rowData : responses) {
            String keyMap = rowData.getCommodityCodeL2() + rowData.getWareHouseID();

            //1. TÍNH TOÀN BỘ SỐ LIỆU

            // Sử dụng BigDecimal cho toàn bộ phép tính để tránh sai số số học và NPE
            BigDecimal slTonKhoHienTaiBD = BigDecimal.ZERO;
            BigDecimal slNhapKhoTuNgayDenHienTaiBD = BigDecimal.ZERO;
            BigDecimal slTaiNhapTuNgayDenHienTaiBD = BigDecimal.ZERO;
            BigDecimal slDCDenTuNgayDenHienTaiBD = BigDecimal.ZERO;
            BigDecimal slXuatDungThanhLyTuNgayDenHienTaiBD = BigDecimal.ZERO;
            BigDecimal slDCDiTuNgayDenHienTaiBD = BigDecimal.ZERO;
            BigDecimal slXuatDungThanhLyBiHold = BigDecimal.ZERO;
            BigDecimal slDCDiBiHold = BigDecimal.ZERO;
            BigDecimal slAnPhamXuatDungTuDC = BigDecimal.ZERO;
            BigDecimal slAnPhamXuatDungTuDCBiHold = BigDecimal.ZERO;

            if (Objects.nonNull(dataTonKhoHienTaiMapping.get(keyMap))) {
                slTonKhoHienTaiBD = toBigDecimal(dataTonKhoHienTaiMapping.get(keyMap).getSlTonKhoHienTai());
            }
            if (Objects.nonNull(dataNhapKhoTuNgayDenHienTaiMapping.get(keyMap))) {
                slNhapKhoTuNgayDenHienTaiBD = toBigDecimal(dataNhapKhoTuNgayDenHienTaiMapping.get(keyMap).getSlNhapKhoTuNgayDenHienTai());
            }
            if (Objects.nonNull(dataTaiNhapTuNgayDenHienTaiMapping.get(keyMap))) {
                slTaiNhapTuNgayDenHienTaiBD = toBigDecimal(dataTaiNhapTuNgayDenHienTaiMapping.get(keyMap).getSlTaiNhapTuNgayDenHienTai());
            }
            if (Objects.nonNull(dataDCDenTuNgayDenHienTaiMapping.get(keyMap))) {
                slDCDenTuNgayDenHienTaiBD = toBigDecimal(dataDCDenTuNgayDenHienTaiMapping.get(keyMap).getSlDCDenTuNgayDenHienTai());
            }
            if (Objects.nonNull(dataXuatDungThanhLyBiHoldMapping.get(keyMap))) {
                slXuatDungThanhLyBiHold = toBigDecimal(dataXuatDungThanhLyBiHoldMapping.get(keyMap).getSlXuatDungThanhLyBiHold());
            }
            if (Objects.nonNull(dataDCDiBiHoldMapping.get(keyMap))) {
                slDCDiBiHold = toBigDecimal(dataDCDiBiHoldMapping.get(keyMap).getSlDCDiBiHold());
            }
            if (Objects.nonNull(dataXuatDungThanhLyTuNgayDenHienTaiMapping.get(keyMap))) {
                slXuatDungThanhLyTuNgayDenHienTaiBD = toBigDecimal(dataXuatDungThanhLyTuNgayDenHienTaiMapping.get(keyMap).getSlXuatDungThanhLyTuNgayDenHienTai());
            }
            if (Objects.nonNull(dataDCDiTuNgayDenHienTaiMapping.get(keyMap))) {
                slDCDiTuNgayDenHienTaiBD = toBigDecimal(dataDCDiTuNgayDenHienTaiMapping.get(keyMap).getSlDCDiTuNgayDenHienTai());
            }
            if (Objects.nonNull(dataAnPhamXuatDungTuDieuChuyenMapping.get(keyMap))) {
                slAnPhamXuatDungTuDC = toBigDecimal(dataAnPhamXuatDungTuDieuChuyenMapping.get(keyMap).getSlAnPhamXuatDungTuDC());
            }
            if (Objects.nonNull(dataAnPhamXuatDungTuDieuChuyenBiHoldMapping.get(keyMap))) {
                slAnPhamXuatDungTuDCBiHold = toBigDecimal(dataAnPhamXuatDungTuDieuChuyenBiHoldMapping.get(keyMap).getSlAnPhamXuatDungTuDCBiHold());
            }

            BigDecimal slDuDauKyBD = slTonKhoHienTaiBD
                    .subtract(slNhapKhoTuNgayDenHienTaiBD.add(slTaiNhapTuNgayDenHienTaiBD).add(slDCDenTuNgayDenHienTaiBD))
                    .add(slXuatDungThanhLyTuNgayDenHienTaiBD.add(slDCDiTuNgayDenHienTaiBD).add(slXuatDungThanhLyBiHold)
                            .add(slDCDiBiHold).add(slAnPhamXuatDungTuDC).add(slAnPhamXuatDungTuDCBiHold));

//            if (slDuDauKyBD.compareTo(BigDecimal.ZERO)>0.5) {
//                System.out.println("STOP " + slDuDauKyBD);
//            } else if (slDuDauKyBD.compareTo(BigDecimal.ZERO)<0) {
//                System.out.println("STOP " + slDuDauKyBD);
//            }


            String codeL2 = rowData.getCommodityCodeL2() == null ? "" : rowData.getCommodityCodeL2().trim().toUpperCase();
            ReportMonthResponse response = dataNhapKhoMapping.get(codeL2);
            BigDecimal nhapTrongKyBD = BigDecimal.ZERO;
            if(response != null && response.getSlNhapKhoTuNgayDenHienTai() != null) {
                nhapTrongKyBD = BigDecimal.valueOf(response.getSlNhapKhoTuNgayDenHienTai());
            }


            BigDecimal inAppBD = BigDecimal.ZERO;
            BigDecimal inLoBD = BigDecimal.ZERO;
            BigDecimal inOutsourceBD = BigDecimal.ZERO;

            if (Objects.nonNull(dataInAppMapping.get(codeL2))) {
                inAppBD = toBigDecimal(dataInAppMapping.get(codeL2).getInApp());
            }
            if (Objects.nonNull(dataInLoMapping.get(codeL2))) {
                inLoBD = toBigDecimal(dataInLoMapping.get(codeL2).getInLo());
            }
            if (Objects.nonNull(dataInOutsourceMapping.get(codeL2))) {
                inOutsourceBD = toBigDecimal(dataInOutsourceMapping.get(codeL2).getInOutsource());
            }

            BigDecimal tongTheInBD = inAppBD.add(inLoBD).add(inOutsourceBD);

            BigDecimal phoiLoiBD = BigDecimal.ZERO;
            if (Objects.nonNull(dataPhoiLoiMapping.get(keyMap))) {
                phoiLoiBD = toBigDecimal(dataPhoiLoiMapping.get(keyMap).getPhoiLoi());
            }

            BigDecimal phoiInHongBD = BigDecimal.ZERO;
            if (Objects.nonNull(dataPhoiInHongMapping.get(keyMap))) {
                phoiInHongBD = toBigDecimal(dataPhoiInHongMapping.get(keyMap).getPhoiInHong());
            }

            BigDecimal phoiInTestBD = BigDecimal.ZERO;
            if (Objects.nonNull(dataPhoiInTestMapping.get(keyMap))) {
                phoiInTestBD = toBigDecimal(dataPhoiInTestMapping.get(keyMap).getPhoiInTest());
            }

            BigDecimal tongCongPhoiLoiHongBD = phoiLoiBD.add(phoiInHongBD).add(phoiInTestBD);

            BigDecimal xuatDieuChuyenInThanhCongBD = tongTheInBD;
//            BigDecimal xuatDieuChuyenInThanhCongBD = tongTheInBD.subtract(tongCongPhoiLoiHongBD);

            BigDecimal xuatDCCNBD = BigDecimal.ZERO;
            if (Objects.nonNull(dataXuatDCCNMapping.get(keyMap))) {
                xuatDCCNBD = toBigDecimal(dataXuatDCCNMapping.get(keyMap).getXuatDieuChuyenChiNhanh());
            }

            BigDecimal duCuoiKyBD = slDuDauKyBD
                    .add(nhapTrongKyBD)
                    .subtract(xuatDieuChuyenInThanhCongBD)
                    .subtract(xuatDCCNBD)
                    .subtract(tongCongPhoiLoiHongBD);

            // 2. check phát sinh ít nhất 1 cột thì mới hiển thị trong báo cáo (so sánh trên BigDecimal)
            boolean hasData = hasAnyNonZero(
                    slDuDauKyBD, nhapTrongKyBD, xuatDieuChuyenInThanhCongBD, inAppBD, inLoBD, inOutsourceBD,
                    tongTheInBD, xuatDCCNBD, duCuoiKyBD, phoiLoiBD, phoiInHongBD, phoiInTestBD, tongCongPhoiLoiHongBD
            );

            if (!hasData) {
                // Sử dụng commodityCodeL2 làm key để match với query
                String keyBase = codeL2 + "_" + rowData.getWareHouseID();
                for (LocalDate ngay : listNgayTrongThang) {
                    String keyNgay = keyBase + "_" + ngay.format(DateTimeFormatter.ISO_LOCAL_DATE);
                    Double soLuongNgay = dcTheoNgayMap.get(keyNgay);
                    if (soLuongNgay != null && Math.abs(soLuongNgay) > 0.000001) {
                        hasData = true;
                        break;
                    }

                }
            }

            if (!hasData) {
                continue;
            }

            // 3. TẠO ROW & FILL CELL

            Row row = sheet.createRow(rowIndex++);
            index++;

            Cell cellStt = row.createCell(0);
            cellStt.setCellValue(index);
            cellStt.setCellStyle(cellStyleStt);
            // Cột 1: Mã nhóm HHDV cấp 1
            Cell cellCodeL1 = row.createCell(1);
            if (Objects.nonNull(mapLstHhLevel1.get(rowData.getParentID()))) {
                var dataMap = mapLstHhLevel1.get(rowData.getParentID());
                cellCodeL1.setCellValue(dataMap.getCode() != null ? dataMap.getCode() : "");
            } else {
                cellCodeL1.setCellValue("");
            }
            cellCodeL1.setCellStyle(cellStyle);

            // Cột 2: Tên nhóm HHDV cấp 1
            Cell cellNameL1 = row.createCell(2);
            if (Objects.nonNull(mapLstHhLevel1.get(rowData.getParentID()))) {
                var dataMap = mapLstHhLevel1.get(rowData.getParentID());
                cellNameL1.setCellValue(dataMap.getName() != null ? dataMap.getName() : "");
            } else {
                cellNameL1.setCellValue("");
            }
            cellNameL1.setCellStyle(cellStyle);

            // Cột 3: Mã HHDV cấp 2
            Cell cellCodeL2 = row.createCell(3);
            cellCodeL2.setCellValue(rowData.getCommodityCodeL2() != null ? rowData.getCommodityCodeL2() : "");
            cellCodeL2.setCellStyle(cellStyle);

            // Cột 4: Tên HHDV cấp 2
            Cell cellNameL2 = row.createCell(4);
            cellNameL2.setCellValue(rowData.getCommodityNameL2() != null ? rowData.getCommodityNameL2() : "");
            cellNameL2.setCellStyle(cellStyle);

            // Cột 5: Tên CardPortal (CỘT MỚI)
            Cell cellNameCardPortal = row.createCell(5);
            cellNameCardPortal.setCellValue(rowData.getNameCardPortal() != null ? rowData.getNameCardPortal() : "");
            cellNameCardPortal.setCellStyle(cellStyle);

            // Cột 6: Loại SP
            Cell cellCardGroup = row.createCell(6);
            cellCardGroup.setCellValue(rowData.getCardGroup() != null ? rowData.getCardGroup() : "");
            cellCardGroup.setCellStyle(cellStyle);

            // Cột 7: Tên Tổ chức phát hành
            Cell cellCardIssuer = row.createCell(7);
            cellCardIssuer.setCellValue(rowData.getCardIssuer() != null ? rowData.getCardIssuer() : "");
            cellCardIssuer.setCellStyle(cellStyle);

            // Cột 8: SL dư đầu kỳ (1)
            row.createCell(8).setCellValue(slDuDauKyBD.doubleValue());
            row.getCell(8).setCellStyle(numberStyle);

            // Cột 9: Nhập trong kỳ (2)
            row.createCell(9).setCellValue(nhapTrongKyBD.doubleValue());
            row.getCell(9).setCellStyle(numberStyle);

            // Cột 10: Xuất điều chuyển in thành công (3)
            row.createCell(10).setCellValue(xuatDieuChuyenInThanhCongBD.doubleValue());
            row.getCell(10).setCellStyle(numberStyle);

            // Cột 11: IN APP
            row.createCell(11).setCellValue(inAppBD.doubleValue());
            row.getCell(11).setCellStyle(numberStyle);

            // Cột 12: In LÔ
            row.createCell(12).setCellValue(inLoBD.doubleValue());
            row.getCell(12).setCellStyle(numberStyle);

            // Cột 13: In outsource
            row.createCell(13).setCellValue(inOutsourceBD.doubleValue());
            row.getCell(13).setCellStyle(numberStyle);

            // Cột 14: Tổng thẻ In
            row.createCell(14).setCellValue(tongTheInBD.doubleValue());
            row.getCell(14).setCellStyle(numberStyle);

            // Cột 15: Xuất điều chuyển chi nhánh (4)
            row.createCell(15).setCellValue(xuatDCCNBD.doubleValue());
            row.getCell(15).setCellStyle(numberStyle);

            // Cột 16: Dư cuối kỳ (5)
            row.createCell(16).setCellValue(duCuoiKyBD.doubleValue());
            row.getCell(16).setCellStyle(numberStyle);

            // Cột 17: Phôi lỗi (6)
            row.createCell(17).setCellValue(phoiLoiBD.doubleValue());
            row.getCell(17).setCellStyle(numberStyle);

            // Cột 18: Phôi in hỏng (7)
            row.createCell(18).setCellValue(phoiInHongBD.doubleValue());
            row.getCell(18).setCellStyle(numberStyle);

            // Cột 19: Phôi in test (8)
            row.createCell(19).setCellValue(phoiInTestBD.doubleValue());
            row.getCell(19).setCellStyle(numberStyle);

            // Cột 20: Tổng cộng phôi lỗi hỏng (9)
            row.createCell(20).setCellValue(tongCongPhoiLoiHongBD.doubleValue());
            row.getCell(20).setCellStyle(numberStyle);

            // ---- Cột ngày động (21+) - do thêm cột Tên CardPortal
            int colIndex = 21;

            // Sử dụng commodityCodeL2 làm key để match với query
            String keyBase = (rowData.getCommodityCodeL2() != null ? rowData.getCommodityCodeL2().trim() : "")
                    + "_" + rowData.getWareHouseID();

            for (LocalDate ngay : listNgayTrongThang) {

                String keyNgay = keyBase + "_" + ngay.format(DateTimeFormatter.ISO_LOCAL_DATE);

                Double soLuongNgay = dcTheoNgayMap.getOrDefault(keyNgay, 0D);

                // Nếu là hàng hóa mã 52* thì ưu tiên fill SL ấn phẩm đi kèm theo ngày
                if (rowData.getCommodityCodeL2() != null
                        && rowData.getCommodityCodeL2().trim().startsWith("52")) {
                    soLuongNgay = anPham52TheoNgayMap.getOrDefault(keyNgay, soLuongNgay);
                }

                Cell cell = row.createCell(colIndex++);
                cell.setCellValue(soLuongNgay);
                cell.setCellStyle(numberStyle);
            }

        }


        // 10. Set column width cho các cột ngày (bắt đầu từ cột 21 do thêm cột Tên CardPortal)
        int colWidthIndex = 21;
        for (int i = 0; i < listNgayTrongThang.size(); i++) {
            // Width cho cột Số lượng (mỗi ngày chỉ có 1 cột)
            sheet.setColumnWidth(colWidthIndex++, 15 * 256);
        }

        // 11. TÍNH TỔNG CỘNG

        int dataStartRow = 5;               // dòng bắt đầu dữ liệu (0-based)
        int dataEndRow = rowIndex - 1;      // dòng kết thúc dữ liệu
        int totalRowIndex = rowIndex;

        Row totalRow = sheet.createRow(totalRowIndex);


        XSSFFont boldFont = ((XSSFWorkbook) workbook).createFont();
        boldFont.setBold(true);


        XSSFColor totalBgColor = new XSSFColor(
                new java.awt.Color(221, 235, 247),
                new DefaultIndexedColorMap()
        );


        XSSFCellStyle totalStyle = (XSSFCellStyle) workbook.createCellStyle();
        totalStyle.cloneStyleFrom(cellStyle);
        totalStyle.setFont(boldFont);
        totalStyle.setFillForegroundColor(totalBgColor);
        totalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);


        XSSFCellStyle totalNumberStyle = (XSSFCellStyle) workbook.createCellStyle();
        totalNumberStyle.cloneStyleFrom(numberStyle);
        totalNumberStyle.setFont(boldFont);
        totalNumberStyle.setFillForegroundColor(totalBgColor);
        totalNumberStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        Font totalFont = workbook.createFont();
        totalFont.setFontName("Times New Roman");
        totalFont.setFontHeightInPoints((short) 15);
        totalFont.setBold(true);

        Cell labelCell = totalRow.createCell(7);
        labelCell.setCellValue("Tổng cộng");
        labelCell.setCellStyle(totalStyle);


        int totalColumnCount = 21 + listNgayTrongThang.size();

        for (int col = 1; col < totalColumnCount; col++) {

            if (col == 7) {
                continue;
            }

            Cell cell = totalRow.createCell(col);


            if (col >= 8) {
                cell.setCellStyle(totalNumberStyle);
            } else {
                cell.setCellStyle(totalStyle);
            }


            if (col >= 8 && dataStartRow <= dataEndRow) {
                String colLetter = CellReference.convertNumToColString(col);
                String formula = String.format(
                        "SUM(%s%d:%s%d)",
                        colLetter,
                        dataStartRow + 1,
                        colLetter,
                        dataEndRow + 1
                );
                cell.setCellFormula(formula);
            }
        }

        // 12. Convert và return
        try {
            workbook.setForceFormulaRecalculation(true);
            byte[] byteArray = convertWorkbookToByteArray(workbook);
            return byteArray;
        } finally {
            try {
                if (workbook != null) {
                    workbook.close();
                }
            } catch (IOException e) {
                log.error("Lỗi khi đóng workbook: {}", e.getMessage());
            }
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException e) {
                log.error("Lỗi khi đóng inputStream: {}", e.getMessage());
            }
        }
    }

    /**
     * Kiểm tra có BigDecimal nào khác 0 với một epsilon nhỏ (0.000001)
     */
    private boolean hasAnyNonZero(BigDecimal... values) {
        if (values == null) {
            return false;
        }
        BigDecimal epsilon = BigDecimal.valueOf(0.000001D);
        for (BigDecimal v : values) {
            if (v != null && v.abs().compareTo(epsilon) > 0) {
                return true;
            }
        }
        return false;
    }

    private CellStyle createQuantityStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        DataFormat df = workbook.createDataFormat();
        style.setDataFormat(df.getFormat("#,##0"));
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle createMoneyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        DataFormat df = workbook.createDataFormat();
        // CHỈ HIỂN THỊ SỐ NGUYÊN – GIỮ GIÁ TRỊ THẬT
        style.setDataFormat(df.getFormat("#,##0"));
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }


    private void setQuantityCell(Cell cell, BigDecimal value, CellStyle style) {
        if (value != null) {
            cell.setCellValue(value.setScale(0, RoundingMode.HALF_UP).doubleValue());
        } else {
            cell.setCellValue(0d);
        }
        cell.setCellStyle(style);
    }

    private void setMoneyCell(Cell cell, BigDecimal value, CellStyle style) {
        if (value != null) {
            cell.setCellValue(value.doubleValue());
        } else {
            cell.setCellValue(0d);
        }
        cell.setCellStyle(style);
    }

    @Override
    public byte[] exportInventoryInOutStock(ExportInventoryInOutStockRequest request) throws IOException {
        // Validation
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new ApplicationException("Ngày bắt đầu phải nhỏ hơn hoặc bằng ngày kết thúc");
        }

        // Format dates cho query
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String startDate = request.getStartDate().format(formatter);
        String endDate = request.getEndDate().format(formatter);

        // Với Tồn đầu kỳ: tính theo khoảng startDate -> now
        String nowDate = LocalDateTime.now().format(formatter);

        // Format dates cho display (dd/MM/yyyy)
        DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String formattedStartDate = request.getStartDate().format(displayFormatter);
        String formattedEndDate = request.getEndDate().format(displayFormatter);

        // Load template Excel
        String filePath = "template/export/BC_TONG_HOP_XUAT_NHAP_TON.xlsx";
        Resource resource = new ClassPathResource(filePath);
        if (!resource.exists()) {
            throw new ApplicationException("Template file not found: " + filePath);
        }

        var byteData = resource.getContentAsByteArray();
        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0);

        // Lấy thông tin kho
        List<RpWarehouse> warehouses = rpWarehouseRepository.findAllByWarehouseIdInAndDeleted(
                request.getWarehouseIds(), 0);

        extractedHeader(sheet, "Từ ngày : " + formattedStartDate + " Đến ngày: " + formattedEndDate, warehouses);

        // Note: mapLstHhLevel1 đã được tạo ở bước 5.3.1 (sau khi lấy responses)

        // 5. Lấy dữ liệu trong kỳ (số lượng và thành tiền) - dùng chung 1 DTO InventoryQtyAmountAgg
        var dataNhapKho = nativeQueryRepository.getDataInventoryInOutStockNhapKho(
                request.getWarehouseIds(), startDate, endDate);
        Map<String, InventoryQtyAmountAgg> dataNhapKhoMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataNhapKho)) {
            dataNhapKhoMapping = dataNhapKho.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setQuantity((e1.getQuantity() != null ? e1.getQuantity() : BigDecimal.ZERO)
                                        .add(e2.getQuantity() != null ? e2.getQuantity() : BigDecimal.ZERO));
                                e1.setAmount((e1.getAmount() != null ? e1.getAmount() : BigDecimal.ZERO)
                                        .add(e2.getAmount() != null ? e2.getAmount() : BigDecimal.ZERO));
                                return e1;
                            }
                    ));
        }

        var dataTaiNhap = nativeQueryRepository.getDataInventoryInOutStockTaiNhap(
                request.getWarehouseIds(), startDate, endDate);
        Map<String, InventoryQtyAmountAgg> dataTaiNhapMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataTaiNhap)) {
            dataTaiNhapMapping = dataTaiNhap.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setQuantity((e1.getQuantity() != null ? e1.getQuantity() : BigDecimal.ZERO)
                                        .add(e2.getQuantity() != null ? e2.getQuantity() : BigDecimal.ZERO));
                                e1.setAmount((e1.getAmount() != null ? e1.getAmount() : BigDecimal.ZERO)
                                        .add(e2.getAmount() != null ? e2.getAmount() : BigDecimal.ZERO));
                                return e1;
                            }
                    ));
        }

        var dataXuatKho = nativeQueryRepository.getDataInventoryInOutStockXuatKho(
                request.getWarehouseIds(), startDate, endDate);
        Map<String, InventoryQtyAmountAgg> dataXuatKhoMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataXuatKho)) {
            dataXuatKhoMapping = dataXuatKho.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setQuantity((e1.getQuantity() != null ? e1.getQuantity() : BigDecimal.ZERO)
                                        .add(e2.getQuantity() != null ? e2.getQuantity() : BigDecimal.ZERO));
                                e1.setAmount((e1.getAmount() != null ? e1.getAmount() : BigDecimal.ZERO)
                                        .add(e2.getAmount() != null ? e2.getAmount() : BigDecimal.ZERO));
                                return e1;
                            }
                    ));
        }

        // 5.3. Lấy danh sách HHDV cấp 2 từ danh mục (main data)

        List<IReportInventoryInOutStock> responses = nativeQueryRepository.getDataInventoryInOutStockFromCategory(
                request.getWarehouseIds());

        // 5.3.1. Lấy danh mục hàng hóa cấp 1 từ API

        Map<Integer, CatCommodityTypeCategoryAPI> mapLstHhLevel1 = new HashMap<>();
        try {
            // Lấy danh sách ParentID duy nhất từ kết quả query
            Set<Integer> parentIds = responses.stream()
                    .map(IReportInventoryInOutStock::getParentID)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            
            if (!parentIds.isEmpty()) {
                CatCommodityTypeCategorySearchRequest requestApi = new CatCommodityTypeCategorySearchRequest();
                requestApi.setType(1);
                var lstHhLevel1 = pamsInventoryCommonClient.getCommodityTypeCategoryV2(requestApi).getData();
                // Chỉ giữ lại những hàng hóa cấp 1 có ID trong danh sách ParentID đã filter
                mapLstHhLevel1 = lstHhLevel1.stream()
                        .filter(Objects::nonNull)
                        .filter(el -> Objects.nonNull(el.getCommodityTypeCategoryID()))
                        .filter(el -> parentIds.contains(el.getCommodityTypeCategoryID()))
                        .collect(Collectors.toMap(CatCommodityTypeCategoryAPI::getCommodityTypeCategoryID,
                                e -> e, (e1, e2) -> e1));
            }
        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory_Common Error");
            log.error("Lỗi kết nối tới hệ thống PAMS_INVENTORY_COMMON: {}", e.getMessage(), e);
        }

        // 5.4. Dữ liệu phục vụ tính Tồn đầu kỳ theo công thức (tính theo startDate -> now)
        // slTonKho: tồn kho hiện tại
        var dataCurrentStock = nativeQueryRepository.getDataInventoryInOutStockCurrentStock(request.getWarehouseIds());
        Map<String, InventoryQtyAmountAgg> currentStockMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataCurrentStock)) {
            currentStockMapping = dataCurrentStock.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase(),
                            e -> e,
                            (e1, e2) -> e1
                    ));
        }

        // slNhapKhoTuNgayDenHienTai
        var dataNhapKhoNow = nativeQueryRepository.getDataInventoryInOutStockNhapKho(
                request.getWarehouseIds(), startDate, nowDate);
        Map<String, InventoryQtyAmountAgg> nhapKhoNowMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataNhapKhoNow)) {
            nhapKhoNowMapping = dataNhapKhoNow.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setQuantity((e1.getQuantity() != null ? e1.getQuantity() : BigDecimal.ZERO)
                                        .add(e2.getQuantity() != null ? e2.getQuantity() : BigDecimal.ZERO));
                                e1.setAmount((e1.getAmount() != null ? e1.getAmount() : BigDecimal.ZERO)
                                        .add(e2.getAmount() != null ? e2.getAmount() : BigDecimal.ZERO));
                                return e1;
                            }
                    ));
        }

        // slTaiNhapTuNgayDenHienTai
        var dataTaiNhapNow = nativeQueryRepository.getDataInventoryInOutStockTaiNhap(
                request.getWarehouseIds(), startDate, nowDate);
        Map<String, InventoryQtyAmountAgg> taiNhapNowMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataTaiNhapNow)) {
            taiNhapNowMapping = dataTaiNhapNow.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setQuantity((e1.getQuantity() != null ? e1.getQuantity() : BigDecimal.ZERO)
                                        .add(e2.getQuantity() != null ? e2.getQuantity() : BigDecimal.ZERO));
                                e1.setAmount((e1.getAmount() != null ? e1.getAmount() : BigDecimal.ZERO)
                                        .add(e2.getAmount() != null ? e2.getAmount() : BigDecimal.ZERO));
                                return e1;
                            }
                    ));
        }

        // slXuatKhoTuNgayDenHienTai
        var dataXuatKhoNow = nativeQueryRepository.getDataInventoryInOutStockXuatKho(
                request.getWarehouseIds(), startDate, nowDate);
        Map<String, InventoryQtyAmountAgg> xuatKhoNowMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataXuatKhoNow)) {
            xuatKhoNowMapping = dataXuatKhoNow.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setQuantity((e1.getQuantity() != null ? e1.getQuantity() : BigDecimal.ZERO)
                                        .add(e2.getQuantity() != null ? e2.getQuantity() : BigDecimal.ZERO));
                                e1.setAmount((e1.getAmount() != null ? e1.getAmount() : BigDecimal.ZERO)
                                        .add(e2.getAmount() != null ? e2.getAmount() : BigDecimal.ZERO));
                                return e1;
                            }
                    ));
        }

        // slDCDenTuNgayDenHienTai
        var dataDCDenNow = nativeQueryRepository.getDataInventoryInOutStockDCDen(
                request.getWarehouseIds(), startDate, nowDate);
        Map<String, InventoryQtyAmountAgg> dcDenNowMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataDCDenNow)) {
            dcDenNowMapping = dataDCDenNow.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setQuantity((e1.getQuantity() != null ? e1.getQuantity() : BigDecimal.ZERO)
                                        .add(e2.getQuantity() != null ? e2.getQuantity() : BigDecimal.ZERO));
                                e1.setAmount((e1.getAmount() != null ? e1.getAmount() : BigDecimal.ZERO)
                                        .add(e2.getAmount() != null ? e2.getAmount() : BigDecimal.ZERO));
                                return e1;
                            }
                    ));
        }

        // slDCDiTuNgayDenHienTai
        var dataDCDiNow = nativeQueryRepository.getDataInventoryInOutStockDCDi(
                request.getWarehouseIds(), startDate, nowDate);
        Map<String, InventoryQtyAmountAgg> dcDiNowMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataDCDiNow)) {
            dcDiNowMapping = dataDCDiNow.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setQuantity((e1.getQuantity() != null ? e1.getQuantity() : BigDecimal.ZERO)
                                        .add(e2.getQuantity() != null ? e2.getQuantity() : BigDecimal.ZERO));
                                e1.setAmount((e1.getAmount() != null ? e1.getAmount() : BigDecimal.ZERO)
                                        .add(e2.getAmount() != null ? e2.getAmount() : BigDecimal.ZERO));
                                return e1;
                            }
                    ));
        }

        // ==== Bổ sung dữ liệu HOLD + ẤN PHẨM để tính Tồn đầu kỳ giống báo cáo tháng ====
        var dataXDTLBiHold = nativeQueryRepository.getDataInventoryInOutStockXuatDungThanhLyBiHold(
                request.getWarehouseIds(), startDate, nowDate);
        Map<String, InventoryQtyAmountAgg> xdtlBiHoldMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataXDTLBiHold)) {
            xdtlBiHoldMapping = dataXDTLBiHold.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setQuantity((e1.getQuantity() != null ? e1.getQuantity() : BigDecimal.ZERO)
                                        .add(e2.getQuantity() != null ? e2.getQuantity() : BigDecimal.ZERO));
                                e1.setAmount((e1.getAmount() != null ? e1.getAmount() : BigDecimal.ZERO)
                                        .add(e2.getAmount() != null ? e2.getAmount() : BigDecimal.ZERO));
                                return e1;
                            }
                    ));
        }

        var dataDCDiBiHold = nativeQueryRepository.getDataInventoryInOutStockDCDiBiHold(
                request.getWarehouseIds(), startDate, nowDate);
        Map<String, InventoryQtyAmountAgg> dcDiBiHoldMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataDCDiBiHold)) {
            dcDiBiHoldMapping = dataDCDiBiHold.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setQuantity((e1.getQuantity() != null ? e1.getQuantity() : BigDecimal.ZERO)
                                        .add(e2.getQuantity() != null ? e2.getQuantity() : BigDecimal.ZERO));
                                e1.setAmount((e1.getAmount() != null ? e1.getAmount() : BigDecimal.ZERO)
                                        .add(e2.getAmount() != null ? e2.getAmount() : BigDecimal.ZERO));
                                return e1;
                            }
                    ));
        }

        var dataAnPhamTuDC = nativeQueryRepository.getDataInventoryInOutStockAnPhamXuatDungTuDC(
                request.getWarehouseIds(), startDate, nowDate);
        Map<String, InventoryQtyAmountAgg> anPhamTuDCMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataAnPhamTuDC)) {
            anPhamTuDCMapping = dataAnPhamTuDC.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setQuantity((e1.getQuantity() != null ? e1.getQuantity() : BigDecimal.ZERO)
                                        .add(e2.getQuantity() != null ? e2.getQuantity() : BigDecimal.ZERO));
                                e1.setAmount((e1.getAmount() != null ? e1.getAmount() : BigDecimal.ZERO)
                                        .add(e2.getAmount() != null ? e2.getAmount() : BigDecimal.ZERO));
                                return e1;
                            }
                    ));
        }

        var dataAnPhamTuDCBiHold = nativeQueryRepository.getDataInventoryInOutStockAnPhamXuatDungTuDCBiHold(
                request.getWarehouseIds(), startDate, nowDate);
        Map<String, InventoryQtyAmountAgg> anPhamTuDCBiHoldMapping = new HashMap<>();
        if (CollectionUtils.isNotEmpty(dataAnPhamTuDCBiHold)) {
            anPhamTuDCBiHoldMapping = dataAnPhamTuDCBiHold.stream()
                    .filter(Objects::nonNull)
                    .filter(el -> Strings.isNotBlank(el.getCommodityCodeL2()))
                    .collect(Collectors.toMap(
                            el -> el.getCommodityCodeL2().trim().toUpperCase(),
                            e -> e,
                            (e1, e2) -> {
                                e1.setQuantity((e1.getQuantity() != null ? e1.getQuantity() : BigDecimal.ZERO)
                                        .add(e2.getQuantity() != null ? e2.getQuantity() : BigDecimal.ZERO));
                                e1.setAmount((e1.getAmount() != null ? e1.getAmount() : BigDecimal.ZERO)
                                        .add(e2.getAmount() != null ? e2.getAmount() : BigDecimal.ZERO));
                                return e1;
                            }
                    ));
        }

        // 6. Fill dữ liệu vào bảng
        DataFormatter dataFormatter = new DataFormatter();
        int headerRowIndex = -1;
        for (int r = 0; r <= Math.min(sheet.getLastRowNum(), 80); r++) {
            Row r0 = sheet.getRow(r);
            if (r0 == null) continue;
            for (int c = 0; c <= 10; c++) { // scan vài cột đầu là đủ
                Cell cell = r0.getCell(c, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                if (cell == null) continue;
                String v = dataFormatter.formatCellValue(cell);
                if (Strings.isNotBlank(v) && v.trim().equalsIgnoreCase("STT")) {
                    headerRowIndex = r;
                    break;
                }
            }
            if (headerRowIndex >= 0) break;
        }
        if (headerRowIndex < 0) {
            throw new ApplicationException("Không tìm thấy dòng header 'STT' trong template báo cáo");
        }

        int rowIndex = headerRowIndex + 2;
        int startDataRow = rowIndex; // Lưu lại dòng bắt đầu để tính tổng
        int index = 0;
        CellStyle cellStyle = normalCellStyle(workbook);
        CellStyle cellStyleStt = normalCellStyle(workbook, HorizontalAlignment.CENTER, 1);
        CellStyle moneyStyle = workbook.createCellStyle();
        DataFormat df = workbook.createDataFormat();

        moneyStyle.setDataFormat(df.getFormat("#,##0"));

        moneyStyle.setAlignment(HorizontalAlignment.RIGHT);
        moneyStyle.setBorderTop(BorderStyle.THIN);
        moneyStyle.setBorderBottom(BorderStyle.THIN);
        moneyStyle.setBorderLeft(BorderStyle.THIN);
        moneyStyle.setBorderRight(BorderStyle.THIN);

        CellStyle quantityStyle = getQuantityStyle(sheet, workbook);

        // Khởi tạo biến tổng cộng
        BigDecimal totalTonDauKySL = BigDecimal.ZERO;
        BigDecimal totalTonDauKyTT = BigDecimal.ZERO;
        BigDecimal totalNhapTrongKySL = BigDecimal.ZERO;
        BigDecimal totalNhapTrongKyTT = BigDecimal.ZERO;
        BigDecimal totalTaiNhapSL = BigDecimal.ZERO;
        BigDecimal totalTaiNhapTT = BigDecimal.ZERO;
        BigDecimal totalXuatTrongKySL = BigDecimal.ZERO;
        BigDecimal totalXuatTrongKyTT = BigDecimal.ZERO;
        BigDecimal totalTonCuoiKySL = BigDecimal.ZERO;
        BigDecimal totalTonCuoiKyTT = BigDecimal.ZERO;

        for (IReportInventoryInOutStock rowData : responses) {
            // Key mapping cho các dữ liệu tổng hợp
            String codeL2 = Strings.isNotBlank(rowData.getCommodityCodeL2())
                    ? rowData.getCommodityCodeL2().trim().toUpperCase()
                    : "";

            // Tính toán tất cả các field trước khi kiểm tra hasAnyNonZero
            // Tồn đầu kỳ theo nghiệp vụ:
            // tonKhoDauKy = slTonKho - slNhapKho(start->now) - slDCDen(start->now) - slTaiNhap(start->now)
            //              + slXuatKho(start->now) + slDCDi(start->now)
            BigDecimal slTonKho = BigDecimal.ZERO;
            BigDecimal ttTonKho = BigDecimal.ZERO;
            if (Strings.isNotBlank(codeL2) && currentStockMapping.containsKey(codeL2)) {
                var st = currentStockMapping.get(codeL2);
                slTonKho = st.getQuantity() != null ? st.getQuantity() : BigDecimal.ZERO;
                ttTonKho = st.getAmount() != null ? st.getAmount() : BigDecimal.ZERO;
            }

            BigDecimal slNhapNow = BigDecimal.ZERO;
            BigDecimal ttNhapNow = BigDecimal.ZERO;
            if (Strings.isNotBlank(codeL2) && nhapKhoNowMapping.containsKey(codeL2)) {
                var nh = nhapKhoNowMapping.get(codeL2);
                slNhapNow = nh.getQuantity() != null ? nh.getQuantity() : BigDecimal.ZERO;
                ttNhapNow = nh.getAmount() != null ? nh.getAmount() : BigDecimal.ZERO;
            }

            BigDecimal slTaiNhapNow = BigDecimal.ZERO;
            BigDecimal ttTaiNhapNow = BigDecimal.ZERO;
            if (Strings.isNotBlank(codeL2) && taiNhapNowMapping.containsKey(codeL2)) {
                var tn = taiNhapNowMapping.get(codeL2);
                slTaiNhapNow = tn.getQuantity() != null ? tn.getQuantity() : BigDecimal.ZERO;
                ttTaiNhapNow = tn.getAmount() != null ? tn.getAmount() : BigDecimal.ZERO;
            }

            BigDecimal slXuatNow = BigDecimal.ZERO;
            BigDecimal ttXuatNow = BigDecimal.ZERO;
            if (Strings.isNotBlank(codeL2) && xuatKhoNowMapping.containsKey(codeL2)) {
                var xk = xuatKhoNowMapping.get(codeL2);
                slXuatNow = xk.getQuantity() != null ? xk.getQuantity() : BigDecimal.ZERO;
                ttXuatNow = xk.getAmount() != null ? xk.getAmount() : BigDecimal.ZERO;
            }

            BigDecimal slDCDenNow = BigDecimal.ZERO;
            BigDecimal ttDCDenNow = BigDecimal.ZERO;
            if (Strings.isNotBlank(codeL2) && dcDenNowMapping.containsKey(codeL2)) {
                var dc = dcDenNowMapping.get(codeL2);
                slDCDenNow = dc.getQuantity() != null ? dc.getQuantity() : BigDecimal.ZERO;
                ttDCDenNow = dc.getAmount() != null ? dc.getAmount() : BigDecimal.ZERO;
            }

            BigDecimal slDCDiNow = BigDecimal.ZERO;
            BigDecimal ttDCDiNow = BigDecimal.ZERO;
            if (Strings.isNotBlank(codeL2) && dcDiNowMapping.containsKey(codeL2)) {
                var dc = dcDiNowMapping.get(codeL2);
                slDCDiNow = dc.getQuantity() != null ? dc.getQuantity() : BigDecimal.ZERO;
                ttDCDiNow = dc.getAmount() != null ? dc.getAmount() : BigDecimal.ZERO;
            }

            // ==== Bổ sung HOLD + ẤN PHẨM để tồn đầu kỳ giống báo cáo tháng ====
            BigDecimal slXDTLBiHold = BigDecimal.ZERO;
            BigDecimal ttXDTLBiHold = BigDecimal.ZERO;
            if (Strings.isNotBlank(codeL2) && xdtlBiHoldMapping.containsKey(codeL2)) {
                var v = xdtlBiHoldMapping.get(codeL2);
                slXDTLBiHold = v.getQuantity() != null ? v.getQuantity() : BigDecimal.ZERO;
                ttXDTLBiHold = v.getAmount() != null ? v.getAmount() : BigDecimal.ZERO;
            }

            BigDecimal slDCDiBiHold = BigDecimal.ZERO;
            BigDecimal ttDCDiBiHold = BigDecimal.ZERO;
            if (Strings.isNotBlank(codeL2) && dcDiBiHoldMapping.containsKey(codeL2)) {
                var v = dcDiBiHoldMapping.get(codeL2);
                slDCDiBiHold = v.getQuantity() != null ? v.getQuantity() : BigDecimal.ZERO;
                ttDCDiBiHold = v.getAmount() != null ? v.getAmount() : BigDecimal.ZERO;
            }

            BigDecimal slAnPhamTuDC = BigDecimal.ZERO;
            BigDecimal ttAnPhamTuDC = BigDecimal.ZERO;
            if (Strings.isNotBlank(codeL2) && anPhamTuDCMapping.containsKey(codeL2)) {
                var v = anPhamTuDCMapping.get(codeL2);
                slAnPhamTuDC = v.getQuantity() != null ? v.getQuantity() : BigDecimal.ZERO;
                ttAnPhamTuDC = v.getAmount() != null ? v.getAmount() : BigDecimal.ZERO;
            }

            BigDecimal slAnPhamTuDCBiHold = BigDecimal.ZERO;
            BigDecimal ttAnPhamTuDCBiHold = BigDecimal.ZERO;
            if (Strings.isNotBlank(codeL2) && anPhamTuDCBiHoldMapping.containsKey(codeL2)) {
                var v = anPhamTuDCBiHoldMapping.get(codeL2);
                slAnPhamTuDCBiHold = v.getQuantity() != null ? v.getQuantity() : BigDecimal.ZERO;
                ttAnPhamTuDCBiHold = v.getAmount() != null ? v.getAmount() : BigDecimal.ZERO;
            }

            BigDecimal tonDauKySL = slTonKho
                    .subtract(slNhapNow != null ? slNhapNow : BigDecimal.ZERO)
                    .subtract(slDCDenNow != null ? slDCDenNow : BigDecimal.ZERO)
                    .subtract(slTaiNhapNow != null ? slTaiNhapNow : BigDecimal.ZERO)
                    .add(slXuatNow != null ? slXuatNow : BigDecimal.ZERO)
                    .add(slDCDiNow != null ? slDCDiNow : BigDecimal.ZERO)
                    .add(slXDTLBiHold != null ? slXDTLBiHold : BigDecimal.ZERO)
                    .add(slDCDiBiHold != null ? slDCDiBiHold : BigDecimal.ZERO)
                    .add(slAnPhamTuDC != null ? slAnPhamTuDC : BigDecimal.ZERO)
                    .add(slAnPhamTuDCBiHold != null ? slAnPhamTuDCBiHold : BigDecimal.ZERO);

            BigDecimal tonDauKyTT = ttTonKho
                    .subtract(ttNhapNow != null ? ttNhapNow : BigDecimal.ZERO)
                    .subtract(ttDCDenNow != null ? ttDCDenNow : BigDecimal.ZERO)
                    .subtract(ttTaiNhapNow != null ? ttTaiNhapNow : BigDecimal.ZERO)
                    .add(ttXuatNow != null ? ttXuatNow : BigDecimal.ZERO)
                    .add(ttDCDiNow != null ? ttDCDiNow : BigDecimal.ZERO)
                    .add(ttXDTLBiHold != null ? ttXDTLBiHold : BigDecimal.ZERO)
                    .add(ttDCDiBiHold != null ? ttDCDiBiHold : BigDecimal.ZERO)
                    .add(ttAnPhamTuDC != null ? ttAnPhamTuDC : BigDecimal.ZERO)
                    .add(ttAnPhamTuDCBiHold != null ? ttAnPhamTuDCBiHold : BigDecimal.ZERO);

            // Tính toán các field còn lại
            BigDecimal nhapTrongKySL = BigDecimal.ZERO;
            BigDecimal nhapTrongKyTT = BigDecimal.ZERO;
            if (Strings.isNotBlank(codeL2) && dataNhapKhoMapping.containsKey(codeL2)) {
                InventoryQtyAmountAgg nhapKhoData = dataNhapKhoMapping.get(codeL2);
                nhapTrongKySL = nhapKhoData.getQuantity() != null ? nhapKhoData.getQuantity() : BigDecimal.ZERO;
                nhapTrongKyTT = nhapKhoData.getAmount() != null ? nhapKhoData.getAmount() : BigDecimal.ZERO;
            }

            BigDecimal taiNhapSL = BigDecimal.ZERO;
            BigDecimal taiNhapTT = BigDecimal.ZERO;
            if (Strings.isNotBlank(codeL2) && dataTaiNhapMapping.containsKey(codeL2)) {
                InventoryQtyAmountAgg taiNhapData = dataTaiNhapMapping.get(codeL2);
                taiNhapSL = taiNhapData.getQuantity() != null ? taiNhapData.getQuantity() : BigDecimal.ZERO;
                taiNhapTT = taiNhapData.getAmount() != null ? taiNhapData.getAmount() : BigDecimal.ZERO;
            }

            BigDecimal xuatTrongKySL = BigDecimal.ZERO;
            BigDecimal xuatTrongKyTT = BigDecimal.ZERO;
            if (Strings.isNotBlank(codeL2) && dataXuatKhoMapping.containsKey(codeL2)) {
                InventoryQtyAmountAgg xuatKhoData = dataXuatKhoMapping.get(codeL2);
                xuatTrongKySL = xuatKhoData.getQuantity() != null ? xuatKhoData.getQuantity() : BigDecimal.ZERO;
                xuatTrongKyTT = xuatKhoData.getAmount() != null ? xuatKhoData.getAmount() : BigDecimal.ZERO;
            }

            // Tính Tồn Cuối Kỳ = (1) + (2) + (3) - (4)
            BigDecimal tonCuoiKySL = (tonDauKySL != null ? tonDauKySL : BigDecimal.ZERO)
                    .add(nhapTrongKySL != null ? nhapTrongKySL : BigDecimal.ZERO)
                    .add(taiNhapSL != null ? taiNhapSL : BigDecimal.ZERO)
                    .subtract(xuatTrongKySL != null ? xuatTrongKySL : BigDecimal.ZERO);
            BigDecimal tonCuoiKyTT = (tonDauKyTT != null ? tonDauKyTT : BigDecimal.ZERO)
                    .add(nhapTrongKyTT != null ? nhapTrongKyTT : BigDecimal.ZERO)
                    .add(taiNhapTT != null ? taiNhapTT : BigDecimal.ZERO)
                    .subtract(xuatTrongKyTT != null ? xuatTrongKyTT : BigDecimal.ZERO);

            // Kiểm tra có ít nhất 1 field có dữ liệu (khác 0) thì mới hiển thị trong báo cáo
            boolean hasData = hasAnyNonZero(
                    tonDauKySL, tonDauKyTT,
                    nhapTrongKySL, nhapTrongKyTT,
                    taiNhapSL, taiNhapTT,
                    xuatTrongKySL, xuatTrongKyTT,
                    tonCuoiKySL, tonCuoiKyTT
            );

            if (!hasData) {
                continue;
            }

            // TẠO ROW & FILL CELL (chỉ khi có dữ liệu)
            Row row = sheet.createRow(rowIndex++);
            index++;

            // STT (cột A - index 0)
            Cell cellStt = row.createCell(0);
            cellStt.setCellValue(index);
            cellStt.setCellStyle(cellStyleStt);

            // Cột 1: Mã nhóm HHDV cấp 1
            Cell cellCodeL1 = row.createCell(1);
            if (Objects.nonNull(mapLstHhLevel1.get(rowData.getParentID()))) {
                var dataMap = mapLstHhLevel1.get(rowData.getParentID());
                cellCodeL1.setCellValue(dataMap.getCode() != null ? dataMap.getCode() : "");
            } else {
                cellCodeL1.setCellValue("");
            }
            cellCodeL1.setCellStyle(cellStyle);

            // Cột 2: Tên nhóm HHDV cấp 1
            Cell cellNameL1 = row.createCell(2);
            if (Objects.nonNull(mapLstHhLevel1.get(rowData.getParentID()))) {
                var dataMap = mapLstHhLevel1.get(rowData.getParentID());
                cellNameL1.setCellValue(dataMap.getName() != null ? dataMap.getName() : "");
            } else {
                cellNameL1.setCellValue("");
            }
            cellNameL1.setCellStyle(cellStyle);

            // Cột 3: Mã HHDV cấp 2
            Cell cellCodeL2 = row.createCell(3);
            cellCodeL2.setCellValue(rowData.getCommodityCodeL2() != null ? rowData.getCommodityCodeL2() : "");
            cellCodeL2.setCellStyle(cellStyle);

            // Cột 4: Tên HHDV cấp 2
            Cell cellNameL2 = row.createCell(4);
            cellNameL2.setCellValue(rowData.getCommodityNameL2() != null ? rowData.getCommodityNameL2() : "");
            cellNameL2.setCellStyle(cellStyle);

            // Cột 5: Tên CardPortal (CỘT MỚI)
            Cell cellNameCardPortal = row.createCell(5);
            cellNameCardPortal.setCellValue(rowData.getNameCardPortal() != null ? rowData.getNameCardPortal() : "");
            cellNameCardPortal.setCellStyle(cellStyle);

            // ĐVT (cột G - index 6)
            Cell cellUnit = row.createCell(6);
            cellUnit.setCellValue(rowData.getUnit() != null ? rowData.getUnit() : "");
            cellUnit.setCellStyle(cellStyle);

            // Tồn Đầu Kỳ: Số Lượng (cột H - index 7), Thành Tiền (cột I - index 8)
            Cell cellTonDauKySL = row.createCell(7);
            Cell cellTonDauKyTT = row.createCell(8);
            // Số lượng: chỉ phần nguyên, Thành tiền: 2 số thập phân
            setQuantityCell(cellTonDauKySL, tonDauKySL, quantityStyle);
            setMoneyCell(cellTonDauKyTT, tonDauKyTT, moneyStyle);
            // Cộng dồn vào tổng Tồn Đầu Kỳ
            totalTonDauKySL = totalTonDauKySL.add(tonDauKySL != null ? tonDauKySL : BigDecimal.ZERO);
            totalTonDauKyTT = totalTonDauKyTT.add(tonDauKyTT != null ? tonDauKyTT : BigDecimal.ZERO);

            // Nhập trong kỳ
            setQuantityCell(row.createCell(9), nhapTrongKySL, quantityStyle);
            setMoneyCell(row.createCell(10), nhapTrongKyTT, moneyStyle);

            // Cộng dồn vào tổng
            totalNhapTrongKySL = totalNhapTrongKySL.add(nhapTrongKySL != null ? nhapTrongKySL : BigDecimal.ZERO);
            totalNhapTrongKyTT = totalNhapTrongKyTT.add(nhapTrongKyTT != null ? nhapTrongKyTT : BigDecimal.ZERO);

            // Tái nhập
            setQuantityCell(row.createCell(11), taiNhapSL, quantityStyle);
            setMoneyCell(row.createCell(12), taiNhapTT, moneyStyle);
            totalTaiNhapSL = totalTaiNhapSL.add(taiNhapSL != null ? taiNhapSL : BigDecimal.ZERO);
            totalTaiNhapTT = totalTaiNhapTT.add(taiNhapTT != null ? taiNhapTT : BigDecimal.ZERO);

            // Xuất trong kỳ
            setQuantityCell(row.createCell(13), xuatTrongKySL, quantityStyle);
            setMoneyCell(row.createCell(14), xuatTrongKyTT, moneyStyle);
            // Cộng dồn vào tổng
            totalXuatTrongKySL = totalXuatTrongKySL.add(xuatTrongKySL != null ? xuatTrongKySL : BigDecimal.ZERO);
            totalXuatTrongKyTT = totalXuatTrongKyTT.add(xuatTrongKyTT != null ? xuatTrongKyTT : BigDecimal.ZERO);

            // Tồn cuối kỳ
            setQuantityCell(row.createCell(15), tonCuoiKySL, quantityStyle);
            setMoneyCell(row.createCell(16), tonCuoiKyTT, moneyStyle);
            // Cộng dồn vào tổng Tồn Cuối Kỳ
            totalTonCuoiKySL = totalTonCuoiKySL.add(tonCuoiKySL != null ? tonCuoiKySL : BigDecimal.ZERO);
            totalTonCuoiKyTT = totalTonCuoiKyTT.add(tonCuoiKyTT != null ? tonCuoiKyTT : BigDecimal.ZERO);
        }



        if (rowIndex > startDataRow) {

            Row totalRow = sheet.createRow(rowIndex);
            DataFormat dataFormat = workbook.createDataFormat();
            Font boldFont = workbook.createFont();
            boldFont.setBold(true);

            // Style cho cột Số lượng
            CellStyle totalStyleQuantity = workbook.createCellStyle();
            totalStyleQuantity.setDataFormat(dataFormat.getFormat("0"));
            totalStyleQuantity.setBorderBottom(BorderStyle.THIN);
            totalStyleQuantity.setBorderTop(BorderStyle.THIN);
            totalStyleQuantity.setBorderLeft(BorderStyle.THIN);
            totalStyleQuantity.setBorderRight(BorderStyle.THIN);
            totalStyleQuantity.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            totalStyleQuantity.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            totalStyleQuantity.setAlignment(HorizontalAlignment.CENTER);
            totalStyleQuantity.setVerticalAlignment(VerticalAlignment.CENTER);
            totalStyleQuantity.setFont(boldFont);

            // Style cho cột Thành tiền
            CellStyle totalStyleAmount = workbook.createCellStyle();
            totalStyleAmount.setDataFormat(dataFormat.getFormat("#,##0"));
            totalStyleAmount.setBorderBottom(BorderStyle.THIN);
            totalStyleAmount.setBorderTop(BorderStyle.THIN);
            totalStyleAmount.setBorderLeft(BorderStyle.THIN);
            totalStyleAmount.setBorderRight(BorderStyle.THIN);
            totalStyleAmount.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            totalStyleAmount.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            totalStyleAmount.setAlignment(HorizontalAlignment.RIGHT);
            totalStyleAmount.setVerticalAlignment(VerticalAlignment.CENTER);
            totalStyleAmount.setFont(boldFont);

            Cell cellTotalLabel = totalRow.createCell(0);
            cellTotalLabel.setCellValue("TỔNG CỘNG");
            cellTotalLabel.setCellStyle(totalStyleQuantity);

            CellRangeAddress mergedRegion = new CellRangeAddress(rowIndex, rowIndex, 0, 6);
            sheet.addMergedRegion(mergedRegion);

            RegionUtil.setBorderTop(BorderStyle.THIN, mergedRegion, sheet);
            RegionUtil.setBorderBottom(BorderStyle.THIN, mergedRegion, sheet);
            RegionUtil.setBorderLeft(BorderStyle.THIN, mergedRegion, sheet);
            RegionUtil.setBorderRight(BorderStyle.THIN, mergedRegion, sheet);

            // Tồn Đầu Kỳ
            Cell cellTotalTonDauKySL = totalRow.createCell(7);
            cellTotalTonDauKySL.setCellValue(
                    totalTonDauKySL != null ? totalTonDauKySL.setScale(0, RoundingMode.HALF_UP).longValue() : 0L
            );
            cellTotalTonDauKySL.setCellStyle(totalStyleAmount);

            Cell cellTotalTonDauKyTT = totalRow.createCell(8);
            cellTotalTonDauKyTT.setCellValue(
                    totalTonDauKyTT != null ? totalTonDauKyTT.setScale(0, RoundingMode.HALF_UP).longValue() : 0L
            );
            cellTotalTonDauKyTT.setCellStyle(totalStyleAmount);

            // Nhập Trong Kỳ
            Cell cellTotalNhapTrongKySL = totalRow.createCell(9);
            cellTotalNhapTrongKySL.setCellValue(
                    totalNhapTrongKySL != null ? totalNhapTrongKySL.setScale(0, RoundingMode.HALF_UP).longValue() : 0L
            );
            cellTotalNhapTrongKySL.setCellStyle(totalStyleAmount);

            Cell cellTotalNhapTrongKyTT = totalRow.createCell(10);
            cellTotalNhapTrongKyTT.setCellValue(
                    totalNhapTrongKyTT != null ? totalNhapTrongKyTT.setScale(0, RoundingMode.HALF_UP).longValue() : 0L
            );
            cellTotalNhapTrongKyTT.setCellStyle(totalStyleAmount);

            // Tái Nhập
            Cell cellTotalTaiNhapSL = totalRow.createCell(11);
            cellTotalTaiNhapSL.setCellValue(
                    totalTaiNhapSL != null ? totalTaiNhapSL.setScale(0, RoundingMode.HALF_UP).longValue() : 0L
            );
            cellTotalTaiNhapSL.setCellStyle(totalStyleAmount);

            Cell cellTotalTaiNhapTT = totalRow.createCell(12);
            cellTotalTaiNhapTT.setCellValue(
                    totalTaiNhapTT != null ? totalTaiNhapTT.setScale(0, RoundingMode.HALF_UP).longValue() : 0L
            );
            cellTotalTaiNhapTT.setCellStyle(totalStyleAmount);

            // Xuất Trong Kỳ
            Cell cellTotalXuatTrongKySL = totalRow.createCell(13);
            cellTotalXuatTrongKySL.setCellValue(
                    totalXuatTrongKySL != null ? totalXuatTrongKySL.setScale(0, RoundingMode.HALF_UP).longValue() : 0L
            );
            cellTotalXuatTrongKySL.setCellStyle(totalStyleAmount);

            Cell cellTotalXuatTrongKyTT = totalRow.createCell(14);
            cellTotalXuatTrongKyTT.setCellValue(
                    totalXuatTrongKyTT != null ? totalXuatTrongKyTT.setScale(0, RoundingMode.HALF_UP).longValue() : 0L
            );
            cellTotalXuatTrongKyTT.setCellStyle(totalStyleAmount);

            // Tồn Cuối Kỳ
            Cell cellTotalTonCuoiKySL = totalRow.createCell(15);
            cellTotalTonCuoiKySL.setCellValue(
                    totalTonCuoiKySL != null ? totalTonCuoiKySL.setScale(0, RoundingMode.HALF_UP).longValue() : 0L
            );
            cellTotalTonCuoiKySL.setCellStyle(totalStyleAmount);

            Cell cellTotalTonCuoiKyTT = totalRow.createCell(16);
            cellTotalTonCuoiKyTT.setCellValue(
                    totalTonCuoiKyTT != null ? totalTonCuoiKyTT.setScale(0, RoundingMode.HALF_UP).longValue() : 0L
            );
            cellTotalTonCuoiKyTT.setCellStyle(totalStyleAmount);
        }


        // Convert và return
        try {
            byte[] byteArray = convertWorkbookToByteArray(workbook);
            return byteArray;
        } finally {
            try {
                if (workbook != null) {
                    workbook.close();
                }
            } catch (IOException e) {
                log.error("Lỗi khi đóng workbook: {}", e.getMessage());
            }
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException e) {
                log.error("Lỗi khi đóng inputStream: {}", e.getMessage());
            }
        }
    }

}
