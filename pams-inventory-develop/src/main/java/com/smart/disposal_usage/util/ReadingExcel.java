package com.smart.disposal_usage.util;

import com.monitorjbl.xlsx.StreamingReader;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import com.smart.client.exceptions.ApplicationException;
import com.smart.disposal_usage.model.dto.InventoryDto;
import com.smart.disposal_usage.model.dto.WhPublicationDetailDto;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class ReadingExcel {

    public List<InventoryDto> readingExelExportUsingImportBySet(byte[] fileBytes, String fileName) throws ApplicationException {
        List<InventoryDto> dtoList = new ArrayList<>();
        try (InputStream inputStream = new ByteArrayInputStream(fileBytes);
             Workbook workbook = StreamingReader
                     .builder()
                     .rowCacheSize(100)
                     .bufferSize(4112)
                     .open(inputStream)) {
            //đọc sheet 1
            Sheet sheet = workbook.getSheetAt(0);
            Row row = sheet.getRow(0);
            if (Objects.isNull(row)) {
                throw new ApplicationException("Sheet does not contain any row");
            } else {

            }
            int physicalRowCount = sheet.getPhysicalNumberOfRows();
//            if (physicalRowCount > 5001) {
//                throw new ApplicationException("Tối đa 5000 row mỗi lần import để đảm bảo hiệu suất hệ thống");
//            }
            DataFormatter dataFormatter = new DataFormatter();
            for (int i = 1; i < physicalRowCount; i++) {
                row = sheet.getRow(i);
                InventoryDto dto = getInventoryDto(row,dataFormatter);
                if (Objects.nonNull(dto)) {
                    dtoList.add(dto);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new ApplicationException("Có lỗi xảy ra khi đọc file Excel : "
                    + fileName + ": "
                    + e.getMessage());
        }

        return dtoList;
    }

    public static List<WhPublicationDetailDto> readingExelExportUsingImportOdd(byte[] fileBytes, String fileName) throws ApplicationException {
        try {
            InputStream inputStream = new ByteArrayInputStream(fileBytes);
            Workbook workbook = new XSSFWorkbook(inputStream);
            if (workbook.getNumberOfSheets() < 2){
                throw new ApplicationException("File sai định dạng");
            }
            Sheet sheet = workbook.getSheetAt(1);
            List<WhPublicationDetailDto> dtoList = new ArrayList<>();

            int physicalRowCount = sheet.getPhysicalNumberOfRows();
//            if (physicalRowCount > 5001) {
//                throw new ApplicationException("Tối đa 5000 row mỗi lần import để đảm bảo hiệu suất hệ thống");
//            }
            for (int i = 1; i < physicalRowCount; i++) {
                Row row = sheet.getRow(i);
                Cell cell1 = row.getCell(1);
                Cell cell3 = row.getCell(3);
                Cell cell4 = row.getCell(4);
                Cell cell5 = row.getCell(5);
                Cell cell6 = row.getCell(6);
                Cell cell7 = row.getCell(7);
                Cell cell8 = row.getCell(8);
                if (isCellEmpty(cell1) && isCellEmpty(cell3) && isCellEmpty(cell4)
                        && isCellEmpty(cell5) && isCellEmpty(cell6) && isCellEmpty(cell7) && isCellEmpty(cell8)) {
                    break;
                }
                String warehouseCode;
                String commodityCodeL2;
                String disposalTypeName;
                String reasonUsingText;
                int totalPublications;
                String totalPublicationsStr;
                String parentCommodityCodeL2;
                String costReceivingUnitCode;
                WhPublicationDetailDto dto = new WhPublicationDetailDto();
                if (!isCellEmpty(cell1)) {
                    warehouseCode = getValueString(cell1);
                    if (Strings.isNotBlank(warehouseCode)) {
                        dto.setWarehouseCode(warehouseCode.trim().toUpperCase());
                    }
                }
                if (!isCellEmpty(cell3)) {
                    commodityCodeL2 = getValueString(cell3);
                    if (Strings.isNotBlank(commodityCodeL2)) {
                        dto.setCommodityCodeL2(commodityCodeL2.trim());
                    }
                }
                if (!isCellEmpty(cell4)) {
                    disposalTypeName = getValueString(cell4);
                    dto.setDisposalTypeName(disposalTypeName);
                }
                if (!isCellEmpty(cell5)) {
                    reasonUsingText = getValueString(cell5);
                    dto.setReasonUsingText(reasonUsingText);
                }
                if (!isCellEmpty(cell6)) {
                    totalPublications = getValueInt(cell6);
                    dto.setTotalPublications(totalPublications);
                    totalPublicationsStr = getValueString(cell6);
                    if (Strings.isNotBlank(totalPublicationsStr)) {
                        dto.setTotalPublicationsStr(totalPublicationsStr.trim());
                    }
                }
                if (!isCellEmpty(cell7)) {
                    parentCommodityCodeL2 = getValueString(cell7);
                    dto.setParentCommodityCodeL2(parentCommodityCodeL2.trim().toUpperCase());
                }
                if (!isCellEmpty(cell8)) {
                    costReceivingUnitCode = getValueString(cell8);
                    if (Strings.isNotBlank(costReceivingUnitCode)) {
                        dto.setCostReceivingUnitCode(costReceivingUnitCode.trim().toUpperCase());
                    }
                }
                dto.setRowNumber(i);
                dtoList.add(dto);
            }
            return dtoList;
        } catch (Exception e) {
            e.printStackTrace();
            throw new ApplicationException("Có lỗi xảy ra khi đọc file Excel: " + e.getMessage());
        }
    }

    public static String getValueString(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            default:
                return "";
        }
    }
    private static int getValueInt(Cell cell) {
        switch (cell.getCellType()) {
            case STRING:
                try {
                    return Integer.parseInt(cell.getStringCellValue());
                }catch (Exception e) {
                    return 0;
                }
            case NUMERIC:
                return (int) cell.getNumericCellValue();
            default:
                return 0;
        }
    }
    public static boolean isCellEmpty(Cell cell) {
        if (cell == null) {
            return true;
        }

        if (cell.getCellType() == CellType.BLANK) {
            return true;
        }

        if (cell.getCellType() == CellType.STRING && cell.getStringCellValue().trim().isEmpty()) {
            return true;
        }

        return false;
    }

    private InventoryDto getInventoryDto(Row row, DataFormatter dataFormatter) {
        InventoryDto dto = new InventoryDto();
        if (Objects.nonNull(row)) {
            dto.setWarehouseCode(getText(row.getCell(1), dataFormatter)); //B-1 (warehouseCode)
            dto.setWarehouseName(getText(row.getCell(2), dataFormatter)); //C-2
            dto.setCommodityCodeL2(getText(row.getCell(3), dataFormatter)); //C-2
            dto.setCardPortal(getText(row.getCell(4), dataFormatter)); //D-3
            ///  HoanNNT 26/04 - fix bug mantis - nhảy lên 1 dòng do chèn thêm tên HHDV cấp 2 - begin
            dto.setTag(getText(row.getCell(6), dataFormatter)); //G-6
            dto.setCostReceivingUnitCode(getText(row.getCell(7), dataFormatter)); ///H-7
            dto.setDisposalTypeName(getText(row.getCell(8), dataFormatter)); //I-8
            dto.setContentText(getText(row.getCell(9), dataFormatter)); //J-9
            dto.setTotalUsedQuantity(getNumber(row.getCell(10))); //k-10
            dto.setTotalUsedQuantityStr(getText(row.getCell(10),dataFormatter)); //k-10
            dto.setPrintLocationText(getText(row.getCell(11), dataFormatter)); //L-11 /// HoanNNT SSV - 18/4
            ///  HoanNNT 26/04 - fix bug mantis - nhảy lên 1 dòng do chèn thêm tên HHDV cấp 2 - end

            if (Strings.isNotBlank(dto.getWarehouseCode())
                    || Strings.isNotBlank(dto.getWarehouseName())
                    || Strings.isNotBlank(dto.getCommodityCodeL2())
                    || Strings.isNotBlank(dto.getCardPortal())
                    || Strings.isNotBlank(dto.getTag())
                    || Strings.isNotBlank(dto.getCostReceivingUnitCode())
                    || Strings.isNotBlank(dto.getDisposalTypeName())
                    || Objects.nonNull(dto.getTotalUsedQuantity())
                    || Strings.isNotBlank(dto.getContent())) {
                dto.setRowNumber(row.getRowNum());
                return dto;
            }
        }
        return null;
    }

    private Integer getNumber(Cell cell) {
        if (Objects.isNull(cell)) {
            return null;
        }
        try {
            return Integer.parseInt(cell.getStringCellValue());
        } catch (IllegalStateException e) {
            try {
                return (int)Math.round(cell.getNumericCellValue());
            } catch (Exception f) {
                return null;
            }
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String getText(Cell cell, DataFormatter dataFormatter) {
        if (Objects.isNull(cell)) {
            return null;
        }
        try {
            return cell.getStringCellValue().trim();
        } catch (IllegalStateException e) {
            try {
                return dataFormatter.formatCellValue(cell).trim(); // Trả về giá trị như trong Excel
            } catch (Exception f) {
                return null;
            }
        } catch (Exception e) {
            return null;
        }
    }

    private void validateFileExportUsingImportBySet (Row rowHeader) throws ApplicationException  {

    }


}
