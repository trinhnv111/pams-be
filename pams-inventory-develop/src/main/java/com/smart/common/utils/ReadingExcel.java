package com.smart.common.utils;

import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import com.smart.client.exceptions.ApplicationException;
import com.smart.disposal_usage.model.dto.InventoryDto;

import java.util.Objects;

public class ReadingExcel {



    public static String getValueString(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                return String.valueOf((int) cell.getNumericCellValue());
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
            dto.setCommodityCodeL2(getText(row.getCell(1), dataFormatter)); //B-1
//            dto.setCommodityNameL2(getText(row.getCell(2))); //C-2
            dto.setTag(getText(row.getCell(2), dataFormatter)); //C-2
            dto.setCostReceivingUnitCode(getText(row.getCell(3), dataFormatter)); //D-3
            dto.setReceivingUnit(getText(row.getCell(4), dataFormatter)); //E-4
            dto.setContent(getText(row.getCell(5), dataFormatter)); //F-5
            dto.setQuantityUsed(getNumber(row.getCell(6))); //G-6
            dto.setDefectiveMaterial(getNumber(row.getCell(7))); //H-7
            dto.setDamagedPrint(getNumber(row.getCell(8))); //I-8
            dto.setTestLiveUatMaterial(getNumber(row.getCell(9))); //J-9

            if (Strings.isNotBlank(dto.getCommodityNameL2())
                    || Strings.isNotBlank(dto.getCommodityCodeL2())
                    || Strings.isNotBlank(dto.getTag())
                    || Strings.isNotBlank(dto.getCostReceivingUnitCode())
                    || Strings.isNotBlank(dto.getReceivingUnit())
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
                return (int) cell.getNumericCellValue();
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
            return cell.getStringCellValue();
        } catch (IllegalStateException e) {
            try {
                return dataFormatter.formatCellValue(cell); // Trả về giá trị như trong Excel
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

