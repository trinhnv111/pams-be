package com.smart.transfer.utils;

import com.smart.common.print_material.entity.PrintMaterialCommodityConfigDetail;
import com.smart.common.print_material.repository.PrintMaterialCommodityConfigDetailRepository;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.transfer.repository.TransferCommodityTypeCategoryRepository;
import com.smart.transfer.repository.request.TransferWarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@RequiredArgsConstructor
@Component
public class ExcelUtils {

    private final TransferCommodityTypeCategoryRepository commodityTypeCategoryRepository;
    private final TransferWarehouseRepository transferWarehouseRepository;
    private final PrintMaterialCommodityConfigDetailRepository printMaterialCommodityConfigDetailRepository;

    public static CellStyle headerCellStyle(Workbook workbook) {
        CellStyle cellStyle = workbook.createCellStyle();

        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);

        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 12);
        font.setBold(true);
        font.setFontName("Times New Roman");
        cellStyle.setFont(font);
        return cellStyle;
    }

    public static CellStyle normalCellStyle(Workbook workbook) {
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

    public Resource generateDataTheThuongDNDC (Resource resource) {
        try {
            var byteData = resource.getContentAsByteArray();
            InputStream inputStream = new ByteArrayInputStream(byteData);
            Workbook workbook = new XSSFWorkbook(inputStream);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            CellStyle cellStyleWrapText = getCellStyleWrapText(workbook);
            var commondity = commodityTypeCategoryRepository.findAllByLevelAndDeletedOrderByCode(GlobalConstant.LEVEL_3,
                    GlobalConstant.NOT_DELETE);
            var dataWarehouse = transferWarehouseRepository.findAll();
            if (CollectionUtils.isNotEmpty(commondity)) {
                Sheet sheet = workbook.getSheet("Du_lieu_ten_phoi");
                if (Objects.isNull(sheet)) {
                    sheet = workbook.createSheet("Du_lieu_ten_phoi");
                }
                Row row;
                Cell cellA;
                Cell cellB;
                Cell cellC;
                Cell cellD;
                Cell cellE;
                Cell cellF;
                Integer currentRow = 1;
                for ( var dataRow : commondity ) {
                    row = sheet.createRow(currentRow);
                    cellA = row.createCell(0);
                    cellA.setCellValue(Objects.nonNull(dataRow.getCode())?dataRow.getCode():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellA.setCellStyle(cellStyleWrapText);

                    cellB = row.createCell(1);
                    cellB.setCellValue(Objects.nonNull(dataRow.getName())?dataRow.getName():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellB.setCellStyle(cellStyleWrapText);

                    cellC = row.createCell(2);
                    cellC.setCellValue(Objects.nonNull(dataRow.getProductTypeTE66())?dataRow.getProductTypeTE66():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellC.setCellStyle(cellStyleWrapText);

                    cellD = row.createCell(3);
                    cellD.setCellValue(Objects.nonNull(dataRow.getCardRankTE66())?dataRow.getCardRankTE66():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellD.setCellStyle(cellStyleWrapText);

                    cellE = row.createCell(4);
                    cellE.setCellValue(Objects.nonNull(dataRow.getCardBlankTE66())?
                            dataRow.getCardBlankTE66():GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellE.setCellStyle(cellStyleWrapText);

                    cellF = row.createCell(5);
                    cellF.setCellValue(Objects.nonNull(dataRow.getBlankTypeTE66())?dataRow.getBlankTypeTE66():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellF.setCellStyle(cellStyleWrapText);
                    currentRow++;
                }
                sheet.setColumnWidth(0, 20 * 256);
                sheet.setColumnWidth(1, 45 * 256);
                sheet.setColumnWidth(2, 30 * 256);
                sheet.setColumnWidth(3, 35 * 256);
                sheet.setColumnWidth(4, 40 * 256);
                sheet.setColumnWidth(5, 20 * 256);
            }
            if (CollectionUtils.isNotEmpty(dataWarehouse)) {
                var dataWarehouseFilter = dataWarehouse.stream()
                        .filter(Objects::nonNull)
                        .filter(el->Objects.nonNull(el.getDeleted()) && GlobalConstant.NOT_DELETE == el.getDeleted()
                            && Strings.isNotBlank(el.getName()))
                        .toList();
                dataWarehouseFilter.forEach(el->{
                    var parts = el.getName().split(GlobalConstant.TEXT_GACH_CHAN);
                    var textLabel = parts.length >= 3 ? parts[1] :
                            parts.length >= 1 ? parts[0] : el.getName();
                    el.setNameOrganization(textLabel);
                });
                Sheet sheet = workbook.getSheet("Chi_nhanh");
                if (Objects.isNull(sheet)) {
                    sheet = workbook.createSheet("Chi_nhanh");
                }
                Row row;
                Cell cellA;
                Cell cellB;
                Integer currentRow = 1;
                for ( var dataRow : dataWarehouseFilter ) {
                    row = sheet.createRow(currentRow);
                    cellA = row.createCell(0);
                    cellA.setCellValue(Objects.nonNull(dataRow.getGlCode())?dataRow.getGlCode():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellA.setCellStyle(cellStyleWrapText);

                    cellB = row.createCell(1);
                    cellB.setCellValue(Objects.nonNull(dataRow.getNameOrganization())?dataRow.getNameOrganization():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellB.setCellStyle(cellStyleWrapText);
                    currentRow++;
                }
                sheet.setColumnWidth(0, 20 * 256);
                sheet.setColumnWidth(1, 45 * 256);

            }
            workbook.write(outputStream);
            workbook.close();
            return new ByteArrayResource(outputStream.toByteArray());
        } catch (Exception e) {
            log.error("downloadTemplateForCard import_the_thuong_dieu_chuyen.xlsx;" +
                    " Lỗi khi lấy generate data ừ DB : " + e.getMessage());
            return resource;
        }
    }

    public Resource generateDataTheHiDNDC (Resource resource) {
        try {
            var byteData = resource.getContentAsByteArray();
            InputStream inputStream = new ByteArrayInputStream(byteData);
            Workbook workbook = new XSSFWorkbook(inputStream);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            CellStyle cellStyleWrapText = getCellStyleWrapText(workbook);
            var commondity = commodityTypeCategoryRepository.findAllByLevelAndDeletedOrderByCode(GlobalConstant.LEVEL_3,
                    GlobalConstant.NOT_DELETE);
            var dataWarehouse = transferWarehouseRepository.findAll();
            if (CollectionUtils.isNotEmpty(commondity)) {
                Sheet sheet = workbook.getSheet("Ten_phoi_the");
                if (Objects.isNull(sheet)) {
                    sheet = workbook.createSheet("Ten_phoi_the");
                }
                Row row;
                Cell cellA;
                Cell cellB;
                Cell cellC;
                Cell cellD;
                Integer currentRow = 1;
                for ( var dataRow : commondity ) {
                    row = sheet.createRow(currentRow);
                    cellA = row.createCell(0);
                    cellA.setCellValue(Objects.nonNull(dataRow.getCode())?dataRow.getCode():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellA.setCellStyle(cellStyleWrapText);

                    cellB = row.createCell(1);
                    cellB.setCellValue(Objects.nonNull(dataRow.getName())?dataRow.getName():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellB.setCellStyle(cellStyleWrapText);

                    cellC = row.createCell(2);
                    cellC.setCellValue(Objects.nonNull(dataRow.getNameCardPortal())?dataRow.getNameCardPortal():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellC.setCellStyle(cellStyleWrapText);

                    cellD = row.createCell(3);
                    cellD.setCellValue(Objects.nonNull(dataRow.getCardRankTE66())?dataRow.getCardRankTE66():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellD.setCellStyle(cellStyleWrapText);
                    currentRow++;
                }
                sheet.setColumnWidth(0, 20 * 256);
                sheet.setColumnWidth(1, 45 * 256);
                sheet.setColumnWidth(2, 45 * 256);
                sheet.setColumnWidth(3, 45 * 256);
            }
            if (CollectionUtils.isNotEmpty(dataWarehouse)) {
                var dataWarehouseFilter = dataWarehouse.stream()
                        .filter(Objects::nonNull)
                        .filter(el->Objects.nonNull(el.getDeleted()) && GlobalConstant.NOT_DELETE == el.getDeleted()
                                && Strings.isNotBlank(el.getName()))
                        .toList();
                dataWarehouseFilter.forEach(el->{
                    var parts = el.getName().split(GlobalConstant.TEXT_GACH_CHAN);
                    var textLabel = parts.length >= 3 ? parts[1] :
                            parts.length >= 1 ? parts[0] : el.getName();
                    el.setNameOrganization(textLabel);
                });
                Sheet sheet = workbook.getSheet("Chi_nhanh");
                if (Objects.isNull(sheet)) {
                    sheet = workbook.createSheet("Chi_nhanh");
                }
                Row row;
                Cell cellA;
                Cell cellB;
                Integer currentRow = 1;
                for ( var dataRow : dataWarehouseFilter ) {
                    row = sheet.createRow(currentRow);
                    cellA = row.createCell(0);
                    cellA.setCellValue(Objects.nonNull(dataRow.getGlCode())?dataRow.getGlCode():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellA.setCellStyle(cellStyleWrapText);

                    cellB = row.createCell(1);
                    cellB.setCellValue(Objects.nonNull(dataRow.getNameOrganization())?dataRow.getNameOrganization():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellB.setCellStyle(cellStyleWrapText);
                    currentRow++;
                }
                sheet.setColumnWidth(0, 20 * 256);
                sheet.setColumnWidth(1, 60 * 256);

            }
            workbook.write(outputStream);
            workbook.close();
            return new ByteArrayResource(outputStream.toByteArray());
        } catch (Exception e) {
            log.error("downloadTemplateForCard template_the_hi_dieu_chuyen.xlsx;" +
                    " Lỗi khi lấy generate data ừ DB : " + e.getMessage());
            return resource;
        }
    }

    public Resource generateDataTheSMBDNDC (Resource resource) {
        try {
            var byteData = resource.getContentAsByteArray();
            InputStream inputStream = new ByteArrayInputStream(byteData);
            Workbook workbook = new XSSFWorkbook(inputStream);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            CellStyle cellStyleWrapText = getCellStyleWrapText(workbook);
            var commondity = commodityTypeCategoryRepository.findAllByLevelAndDeletedOrderByCode(GlobalConstant.LEVEL_3,
                    GlobalConstant.NOT_DELETE);
            var commonConfigDetail = printMaterialCommodityConfigDetailRepository.findAllByPrintLocation(GlobalConstant.COMMON_CODE_CM019_003);
            List<String> commondityCodeConfig = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(commonConfigDetail)) {
                commondityCodeConfig = commonConfigDetail.stream()
                        .filter(Objects::nonNull)
                        .map(PrintMaterialCommodityConfigDetail::getCommodityCode)
                        .distinct()
                        .filter(Strings::isNotBlank)
                        .toList();
            }
//            var dataWarehouse = transferWarehouseRepository.findAll();
            if (CollectionUtils.isNotEmpty(commondity)) {
                Sheet sheet = workbook.getSheet("Hang_hoa");
                if (Objects.isNull(sheet)) {
                    sheet = workbook.createSheet("Hang_hoa");
                }
                Row row;
                Cell cellA;
                Cell cellB;
                Integer currentRow = 1;
                for ( var dataRow : commondity ) {
                    if (dataRow.getCode().startsWith(GlobalConstant.CODE_AN_PHAM)
                        || (dataRow.getCode().startsWith(GlobalConstant.CODE_PHOI_THE)
                            && CollectionUtils.isNotEmpty(commondityCodeConfig)
                            && commondityCodeConfig.contains(dataRow.getCode()))) {
                        row = sheet.createRow(currentRow);
                        cellA = row.createCell(0);
                        cellA.setCellValue(Objects.nonNull(dataRow.getCode()) ? dataRow.getCode() :
                                GlobalConstant.NOT_DATA_IN_DATABASE);
                        cellA.setCellStyle(cellStyleWrapText);

                        cellB = row.createCell(1);
                        cellB.setCellValue(Objects.nonNull(dataRow.getName()) ? dataRow.getName() :
                                GlobalConstant.NOT_DATA_IN_DATABASE);
                        cellB.setCellStyle(cellStyleWrapText);
                        currentRow++;
                    }
                }
                sheet.setColumnWidth(0, 20 * 256);
                sheet.setColumnWidth(1, 50 * 256);
            }
            workbook.write(outputStream);
            workbook.close();
            return new ByteArrayResource(outputStream.toByteArray());
        } catch (Exception e) {
            log.error("downloadTemplateForCard template_the_smb_dieu_chuyen.xlsx;" +
                    " Lỗi khi lấy generate data ừ DB : " + e.getMessage());
            return resource;
        }
    }

    public Resource generateDataTemplateDC (Resource resource) {
        try {
            var byteData = resource.getContentAsByteArray();
            InputStream inputStream = new ByteArrayInputStream(byteData);
            Workbook workbook = new XSSFWorkbook(inputStream);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            CellStyle cellStyleWrapText = getCellStyleWrapText(workbook);
            var commondity = commodityTypeCategoryRepository.findAllByLevelAndDeletedOrderByCode(GlobalConstant.LEVEL_3,
                    GlobalConstant.NOT_DELETE);
            var dataWarehouse = transferWarehouseRepository.findAll();
            if (CollectionUtils.isNotEmpty(commondity)) {
                Sheet sheet = workbook.getSheet("Hang_hoa");
                if (Objects.isNull(sheet)) {
                    sheet = workbook.createSheet("Hang_hoa");
                }
                Row row;
                Cell cellA;
                Cell cellB;
                Cell cellC;
                Integer currentRow = 1;
                for ( var dataRow : commondity ) {
                    row = sheet.createRow(currentRow);
                    cellA = row.createCell(0);
                    cellA.setCellValue(Objects.nonNull(dataRow.getCode())?dataRow.getCode():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellA.setCellStyle(cellStyleWrapText);

                    cellB = row.createCell(1);
                    cellB.setCellValue(Objects.nonNull(dataRow.getName())?dataRow.getName():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellB.setCellStyle(cellStyleWrapText);

                    cellC = row.createCell(2);
                    cellC.setCellValue(Objects.nonNull(dataRow.getNameCardPortal())?dataRow.getNameCardPortal():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellC.setCellStyle(cellStyleWrapText);
                    currentRow++;
                }
                sheet.setColumnWidth(0, 20 * 256);
                sheet.setColumnWidth(1, 60 * 256);
                sheet.setColumnWidth(2, 55 * 256);
            }
            if (CollectionUtils.isNotEmpty(dataWarehouse)) {
                var dataWarehouseFilter = dataWarehouse.stream()
                        .filter(Objects::nonNull)
                        .filter(el->Objects.nonNull(el.getDeleted()) && GlobalConstant.NOT_DELETE == el.getDeleted()
                                && Strings.isNotBlank(el.getName()))
                        .toList();
                dataWarehouseFilter.forEach(el->{
                    var parts = el.getName().split(GlobalConstant.TEXT_GACH_CHAN);
                    var textLabel = parts.length >= 3 ? parts[1] :
                            parts.length >= 1 ? parts[0] : el.getName();
                    el.setNameOrganization(textLabel);
                });
                Sheet sheet = workbook.getSheet("Don_vi");
                if (Objects.isNull(sheet)) {
                    sheet = workbook.createSheet("Don_vi");
                }
                Row row;
                Cell cellA;
                Cell cellB;
                Integer currentRow = 1;
                for ( var dataRow : dataWarehouseFilter ) {
                    row = sheet.createRow(currentRow);
                    cellA = row.createCell(0);
                    cellA.setCellValue(Objects.nonNull(dataRow.getGlCode())?dataRow.getGlCode():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellA.setCellStyle(cellStyleWrapText);

                    cellB = row.createCell(1);
                    cellB.setCellValue(Objects.nonNull(dataRow.getNameOrganization())?dataRow.getNameOrganization():
                            GlobalConstant.NOT_DATA_IN_DATABASE);
                    cellB.setCellStyle(cellStyleWrapText);
                    currentRow++;
                }
                sheet.setColumnWidth(0, 20 * 256);
                sheet.setColumnWidth(1, 45 * 256);

            }
            workbook.write(outputStream);
            workbook.close();
            return new ByteArrayResource(outputStream.toByteArray());
        } catch (Exception e) {
            log.error("downloadTemplateForCard import_the_thuong_dieu_chuyen.xlsx;" +
                    " Lỗi khi lấy generate data ừ DB : " + e.getMessage());
            return resource;
        }
    }


    public static CellStyle getCellStyleWrapText(Workbook workbook) {
        CellStyle wrapText = workbook.createCellStyle();
        wrapText.setWrapText(true); // Bật wrap text
        wrapText.setAlignment(HorizontalAlignment.LEFT);    // Căn trái
        wrapText.setBorderTop(BorderStyle.THIN); // Đường viền mỏng
        wrapText.setBorderBottom(BorderStyle.THIN);
        wrapText.setBorderLeft(BorderStyle.THIN);
        wrapText.setBorderRight(BorderStyle.THIN);
        wrapText.setTopBorderColor(IndexedColors.BLACK.getIndex());
        wrapText.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        wrapText.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        wrapText.setRightBorderColor(IndexedColors.BLACK.getIndex());
        Font font = workbook.createFont();
        font.setFontName("Times New Roman");
        font.setFontHeightInPoints((short) 12);
        wrapText.setFont(font);
        return wrapText;
    }
}
