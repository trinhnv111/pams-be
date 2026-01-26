package com.smart.inventory.utils;

import com.smart.constants.Constant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import com.smart.inventory.dto.SignatureDto;
import com.smart.inventory.dto.excel.ExcelSheetDataDto;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class ApachePoiExcelUtils {

    public static <T> byte[] fillDataToTemplate(List<ExcelSheetDataDto<T>> sheetDataList, Object object, String filePath, Boolean isSum, List<String> notes, List<SignatureDto> signatureDtos) throws IOException {
        ClassPathResource resource = new ClassPathResource(filePath);

        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            // Tạo font Times New Roman
            XSSFFont timesNewRomanFont = (XSSFFont) workbook.createFont();
            timesNewRomanFont.setFontName("Times New Roman");
            timesNewRomanFont.setFontHeightInPoints((short) 11);

            // Lặp qua từng sheet để điền dữ liệu
            if (CollectionUtils.isNotEmpty(sheetDataList)) {
                for (ExcelSheetDataDto<T> sheetData : sheetDataList) {
                    fillSheetData(workbook, sheetData, object, isSum, notes, signatureDtos, filePath, timesNewRomanFont);
                }
            }
            // Ghi ra output stream
            workbook.write(outputStream);
            workbook.close();

            byte[] excelData = outputStream.toByteArray();
            outputStream.close();

            return excelData;
        }
    }

    private static <T> void fillSheetData(Workbook workbook, ExcelSheetDataDto<T> sheetData, Object report,
                                          Boolean isSum, List<String> notes, List<SignatureDto> signatureDtos,
                                          String filePath, XSSFFont timesNewRomanFont) {
        Map<String, CellStyle> cellStyleMap = new HashMap<>();

        Sheet sheet = workbook.getSheetAt(sheetData.getSheetIndex());

        // Tạo style với font Times New Roman
        CellStyle borderStyle = createBorderStyle(workbook, timesNewRomanFont);
        borderStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        CellStyle numericStyle = workbook.createCellStyle();
        numericStyle.setFont(timesNewRomanFont);
        numericStyle.setBorderTop(BorderStyle.THIN);
        numericStyle.setBorderBottom(BorderStyle.THIN);
        numericStyle.setBorderLeft(BorderStyle.THIN);
        numericStyle.setBorderRight(BorderStyle.THIN);
        numericStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        Font boldFont = workbook.createFont();
        boldFont.setFontName("Times New Roman");
        boldFont.setFontHeightInPoints((short) 11);
        boldFont.setBold(true);

        CellStyle textStyle = workbook.createCellStyle();
        textStyle.setFont(boldFont);

        CellStyle normalTextStyle = workbook.createCellStyle();
        Font normalFont = workbook.createFont();
        normalFont.setFontName("Times New Roman");
        normalFont.setFontHeightInPoints((short) 11);
        normalTextStyle.setFont(normalFont);
        normalTextStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        Font italicFont = workbook.createFont();
        italicFont.setFontName("Times New Roman");
        italicFont.setFontHeightInPoints((short) 11);
        italicFont.setItalic(true);

        CellStyle italicStyle = workbook.createCellStyle();
        italicStyle.setFont(italicFont);
        italicStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        cellStyleMap.put("BOLD", textStyle);
        cellStyleMap.put("BORDER", borderStyle);
        cellStyleMap.put("NUMERIC", numericStyle);

        // 1. Điền dữ liệu đơn lẻ vào sheet
        for (Map.Entry<String, String> entry : sheetData.getCellMapping().entrySet()) {
            String fieldName = entry.getKey();
            String cellRef = entry.getValue();

            Object value = getFieldValue(report, fieldName);

            if (value != null) {
                CellReference ref = new CellReference(cellRef);
                Row row = sheet.getRow(ref.getRow());
                if (row == null) {
                    row = sheet.createRow(ref.getRow());
                }
                Cell cell = row.getCell(ref.getCol());
                if (cell == null) {
                    cell = row.createCell(ref.getCol());
                }
                if (value instanceof Number) {
                    cell.setCellValue(formatBigDecimal(value instanceof BigDecimal ? (BigDecimal) value : new BigDecimal(value.toString())));
                    cell.setCellStyle(numericStyle);
                } else {
                    cell.setCellValue(value.toString());
                    if ("dateNow".equals(fieldName) ) {
                        cell.setCellStyle(italicStyle);
                    } else {
                        cell.setCellStyle(normalTextStyle);
                    }                }
            }
        }

        // 2. Điền danh sách vào bảng từ `startRow`
        List<T> dataList = sheetData.getDataList();
        if (dataList != null) {
            int startRow = sheetData.getStartRow();
            int lastColumn = sheetData.getLastCol();

            for (int i = 0; i < dataList.size(); i++) {
                T dataItem = dataList.get(i);
                Row row = sheet.getRow(startRow + i);
                if (row == null) {
                    row = sheet.createRow(startRow + i);
                }

                for (Map.Entry<String, Integer> entry : sheetData.getColumnMapping().entrySet()) {
                    String fieldName = entry.getKey();
                    int columnIndex = entry.getValue();

                    Object value = getFieldValue(dataItem, fieldName);

                    Cell cell = row.getCell(columnIndex);
                    if (cell == null) {
                        cell = row.createCell(columnIndex);
                    }
                    if (value instanceof Number) {
                        cell.setCellValue(formatBigDecimal(value instanceof BigDecimal ? (BigDecimal) value : new BigDecimal(value.toString())));
                        cell.setCellStyle(numericStyle);
                    } else {
                        cell.setCellValue(value != null ? value.toString() : "");
                        cell.setCellStyle(borderStyle);
                    }
                }
            }
            if (isSum) {
                addSummaryRow(sheet, startRow, startRow + dataList.size(), lastColumn, cellStyleMap);
            }
            if (notes != null && !notes.isEmpty()) {
                addStringListToSheet(sheet, startRow + dataList.size() + 2, notes, textStyle);
            }
            if (signatureDtos != null && !signatureDtos.isEmpty() && notes != null) {
                addSignaturesToSheet(sheet, startRow + dataList.size() + notes.size() + 3, signatureDtos, cellStyleMap);
            }
            // Kéo độ dài ô riêng file EXPORT_INVENTORY_TUNG_LOAI
            if (Constant.ExcelPath.EXPORT_INVENTORY_TUNG_LOAI.equals(filePath)) {
                sheet.setColumnWidth(1, 13 * 256);
                sheet.setColumnWidth(2, 30 * 256);
                sheet.setColumnWidth(3, 55 * 256);
                sheet.setColumnWidth(4, 30 * 256);
                for (int i = 5; i <= lastColumn; i++) {
                    sheet.setColumnWidth(i, 20 * 256);
                }
            }
        }
    }

    private static String formatBigDecimal(BigDecimal number) {
        if (number == null) return "0";
        DecimalFormat df = number.stripTrailingZeros().scale() <= 0
                ? new DecimalFormat("#,###")
                : new DecimalFormat("#,##0.00");
        return df.format(number);
    }

    private static Object getFieldValue(Object dto, String fieldName) {
        try {
            Field field = dto.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(dto);
            return value != null ? value : "";
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return "";
        }
    }

    private static CellStyle createBorderStyle(Workbook workbook, XSSFFont font) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setFont(font);
        return style;
    }

    private static void addSummaryRow(Sheet sheet, int startRow, int lastRow, int lastColumn, Map<String, CellStyle> style) {
        int summaryRowIndex = lastRow;
        Row summaryRow = sheet.createRow(summaryRowIndex);

        for (int col = 1; col <= lastColumn; col++) {
            Cell cell = summaryRow.createCell(col);
            if (col == 1) {
                cell.setCellValue("Tổng cộng");
                cell.setCellStyle(style.get("BOLD"));
            } else {
                cell.setCellStyle(style.get("BORDER"));
                if (col == 7 || col == 8 || col == 9) {
                    String columnLetter = CellReference.convertNumToColString(col);
                    String formula = "SUM(" + columnLetter + (startRow + 1) + ":" + columnLetter + lastRow + ")";
                    cell.setCellFormula(formula);
                    cell.setCellStyle(style.get("NUMERIC"));
                }
            }
        }
    }

    private static void addStringListToSheet(Sheet sheet, int startRow, List<String> dataList, CellStyle cellStyle) {
        for (int i = 0; i < dataList.size(); i++) {
            Row row = sheet.createRow(startRow + i);
            Cell cell = row.createCell(2);
            cell.setCellValue(dataList.get(i));
            if (cellStyle != null) {
                cell.setCellStyle(cellStyle);
            }
        }
    }

    private static void addSignaturesToSheet(Sheet sheet, int startRow,
                                             List<SignatureDto> signatures, Map<String, CellStyle> style) {
        Row titleRow = sheet.createRow(startRow);
        Row nameRow = sheet.createRow(startRow + 3);

        for (SignatureDto sig : signatures) {
            int col = sig.getCellIndex();
            Cell titleCell = titleRow.createCell(col);
            titleCell.setCellValue(sig.getPosition());
            titleCell.setCellStyle(style.get("BOLD"));

            Cell nameCell = nameRow.createCell(col);
            nameCell.setCellValue(sig.getSigner());
            nameCell.setCellStyle(style.get("BOLD"));
        }
    }
}