package com.smart.inventory.utils;//package vn.com.mbbank.pams.ms.inventory.utils;
//
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.ss.util.CellRangeAddressList;
//import org.apache.poi.util.Units;
//import org.apache.poi.xssf.usermodel.*;
//import org.springframework.core.io.ClassPathResource;
//import com.smart.inventory.dto.excel.*;
//
//import java.io.*;
//import java.nio.file.Files;
//import java.nio.file.Paths;
//import java.text.SimpleDateFormat;
//import java.util.*;
//
//@Slf4j
//public class PoiTransformerUtils {
//    private static final String RESULT = "Result";
//
//    public static String poiTransformer(String relativeTemplatePath, Map<String, Object> mapBeanParams, String outPath,
//                                        String fileName) {
//        PoiTransformerDto poiTransformerDto = new PoiTransformerDto();
//        poiTransformerDto.setRelativeTemplatePath(relativeTemplatePath);
//        poiTransformerDto.setMapBeanParams(mapBeanParams);
//        poiTransformerDto.setOutPath(outPath);
//        poiTransformerDto.setFileName(fileName);
//        return PoiTransformerUtils.transformer(poiTransformerDto);
//    }
//
//    public static String poiTransformer(String relativeTemplatePath, Map<String, Object> mapBeanParams, String outPath,
//                                        String fileName, Map<String, String> template2ResultSheets) {
//        PoiTransformerDto poiTransformerDto = new PoiTransformerDto();
//        poiTransformerDto.setRelativeTemplatePath(relativeTemplatePath);
//        poiTransformerDto.setMapBeanParams(mapBeanParams);
//        poiTransformerDto.setOutPath(outPath);
//        poiTransformerDto.setFileName(fileName);
//        poiTransformerDto.setTemplate2ResultSheets(template2ResultSheets);
//        return PoiTransformerUtils.transformer(poiTransformerDto);
//    }
//
//    public static String poiTransformer(String relativeTemplatePath, Map<String, Object> mapBeanParams, String outPath,
//                                        String fileName, Map<String, String> template2ResultSheets, Map<String, String> hideSheets) {
//        PoiTransformerDto poiTransformerDto = new PoiTransformerDto();
//        poiTransformerDto.setRelativeTemplatePath(relativeTemplatePath);
//        poiTransformerDto.setMapBeanParams(mapBeanParams);
//        poiTransformerDto.setOutPath(outPath);
//        poiTransformerDto.setFileName(fileName);
//        poiTransformerDto.setTemplate2ResultSheets(template2ResultSheets);
//        poiTransformerDto.setHideSheets(hideSheets);
//        return PoiTransformerUtils.transformer(poiTransformerDto);
//    }
//
//    public static String transformer(PoiTransformerDto dto) {
//        System.out.println("Start export Excel!");
//        long startTime = System.nanoTime();
//
//        if (dto.getFileName() == null || dto.getFileName().isEmpty()) {
//            dto.setFileName(new SimpleDateFormat("yyyyMMdd-HHmmssSSS").format(new Date()) + "_"
//                    + dto.getRelativeTemplatePath().substring(dto.getRelativeTemplatePath().lastIndexOf('/') + 1));
//        }
//
//        if (dto.getTemplate2ResultSheets().isEmpty()) {
//            dto.getTemplate2ResultSheets().put("", RESULT);
//        }
//
//        String absoluteOutPath = Paths.get(dto.getOutPath(), dto.getFileName()).toString();
//
//        try (InputStream inputStream = new ClassPathResource(dto.getRelativeTemplatePath()).getInputStream();
//             OutputStream outputStream = new FileOutputStream(absoluteOutPath)) {
//            Workbook workbook = new XSSFWorkbook(inputStream);
//
//            for (Map.Entry<String, String> entry : dto.getTemplate2ResultSheets().entrySet()) {
//                Sheet templateSheet = workbook.getSheet(entry.getKey());
//                if (templateSheet == null) continue;
//
//                Sheet resultSheet = workbook.createSheet(entry.getValue());
//                copySheet(templateSheet, resultSheet);
//
//                fillData(resultSheet, dto.getMapBeanParams());
//            }
//
//            for (Map.Entry<String, String> entry : dto.getHideSheets().entrySet()) {
//                Sheet sheet = workbook.getSheet(entry.getKey());
//                if (sheet != null) {
//                    workbook.setSheetHidden(workbook.getSheetIndex(sheet), true);
//                }
//            }
//
//            workbook.write(outputStream);
//            System.out.println("Export completed: " + absoluteOutPath);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return null;
//        }
//
//        long endTime = System.nanoTime();
//        System.out.println("Total time to export Excel: " + ((endTime - startTime) / 1e9) + "s");
//        return absoluteOutPath;
//    }
//
//    private static void copySheet(Sheet source, Sheet target) {
//        for (int i = 0; i <= source.getLastRowNum(); i++) {
//            Row sourceRow = source.getRow(i);
//            if (sourceRow == null) continue;
//
//            Row targetRow = target.createRow(i);
//            for (int j = 0; j < sourceRow.getLastCellNum(); j++) {
//                Cell sourceCell = sourceRow.getCell(j);
//                if (sourceCell == null) continue;
//
//                Cell targetCell = targetRow.createCell(j);
//                copyCell(sourceCell, targetCell);
//            }
//        }
//    }
//
//    private static void copyCell(Cell source, Cell target) {
//        target.setCellStyle(source.getCellStyle());
//        switch (source.getCellType()) {
//            case STRING:
//                target.setCellValue(source.getStringCellValue());
//                break;
//            case NUMERIC:
//                target.setCellValue(source.getNumericCellValue());
//                break;
//            case BOOLEAN:
//                target.setCellValue(source.getBooleanCellValue());
//                break;
//            case FORMULA:
//                target.setCellFormula(source.getCellFormula());
//                break;
//            default:
//                break;
//        }
//    }
//
//    private static void fillData(Sheet sheet, Map<String, Object> data) {
//        for (Row row : sheet) {
//            for (Cell cell : row) {
//                if (cell.getCellType() == CellType.STRING) {
//                    String value = cell.getStringCellValue();
//                    if (data.containsKey(value)) {
//                        Object newValue = data.get(value);
//                        if (newValue instanceof String) {
//                            cell.setCellValue((String) newValue);
//                        } else if (newValue instanceof Number) {
//                            cell.setCellValue(((Number) newValue).doubleValue());
//                        }
//                    }
//                }
//            }
//        }
//    }
//
//    public static void addComment(String absoluteOutPath, String resultSheetName, List<ExcelCommentDTO> commentDtos) {
//        XSSFWorkbook workbook = null;
//        try (FileInputStream fis = new FileInputStream(absoluteOutPath)) {
//            workbook = new XSSFWorkbook(fis);
//            XSSFSheet sheet = workbook.getSheet(resultSheetName);
//            for (ExcelCommentDTO commentDto : commentDtos) {
//                int rowIdx = commentDto.getRowIndex();
//                int colIdx = commentDto.getColIndex();
//                CreationHelper factory = workbook.getCreationHelper();
//                Row row = sheet.getRow(rowIdx);
//                if (row == null) {
//                    row = sheet.createRow(rowIdx);
//                }
//                Cell cell = row.getCell(colIdx);
//                if (cell == null) {
//                    cell = row.createCell(colIdx);
//                }
//                ClientAnchor anchor = factory.createClientAnchor();
//                anchor.setCol1(cell.getColumnIndex() + 1);
//                anchor.setCol2(cell.getColumnIndex() + 1 + commentDto.getColPlus());
//                anchor.setRow1(rowIdx + 1);
//                anchor.setRow2(rowIdx + 1 + commentDto.getRowPlus());
//                XSSFDrawing drawing = sheet.createDrawingPatriarch();
//                Comment comment = drawing.createCellComment(anchor);
//                comment.setString(factory.createRichTextString(commentDto.getComment()));
//                comment.setAuthor(commentDto.getAuthor());
//                cell.setCellComment(comment);
//            }
//        } catch (Exception e) {
//            log.error(e.getMessage(), e);
//        }
//        if (workbook != null) {
//            try (FileOutputStream fos = new FileOutputStream(absoluteOutPath)) {
//                workbook.write(fos);
//                workbook.close();
//            } catch (IOException e) {
//                log.error(e.getMessage(), e);
//            }
//        }
//    }
//
//    public static void addDataValidation(String absoluteOutPath, String resultSheetName,
//                                         List<ExcelDataValidationDTO> dataValidationDtos) {
//        XSSFWorkbook workbook = null;
//        try (FileInputStream fis = new FileInputStream(absoluteOutPath)) {
//            workbook = new XSSFWorkbook(fis);
//            XSSFSheet sheet = workbook.getSheet(resultSheetName);
//            DataValidationHelper helper = sheet.getDataValidationHelper();
//            for (ExcelDataValidationDTO dataValidationDto : dataValidationDtos) {
//                DataValidationConstraint constraint = helper
//                        .createFormulaListConstraint(dataValidationDto.getFormula());
//                CellRangeAddressList range = new CellRangeAddressList(dataValidationDto.getFirstRow(),
//                        dataValidationDto.getLastRow(), dataValidationDto.getFirstCol(),
//                        dataValidationDto.getLastCol());
//                DataValidation validation = helper.createValidation(constraint, range);
//                sheet.addValidationData(validation);
//            }
//        } catch (Exception e) {
//            log.error(e.getMessage(), e);
//        }
//        if (workbook != null) {
//            try (FileOutputStream fos = new FileOutputStream(absoluteOutPath)) {
//                workbook.write(fos);
//                workbook.close();
//            } catch (IOException e) {
//                log.error(e.getMessage(), e);
//            }
//        }
//    }
//
//    public static void addDataFormular(String absoluteOutPath, String resultSheetName,
//                                       List<ExcelCellFormularDTO> cellFormularDTOs) {
//        XSSFWorkbook workbook = null;
//        try (FileInputStream fis = new FileInputStream(absoluteOutPath)) {
//            workbook = new XSSFWorkbook(fis);
//            XSSFSheet sheet = workbook.getSheet(resultSheetName);
//            for (ExcelCellFormularDTO cellFormularDto : cellFormularDTOs) {
//                Row row = sheet.getRow(cellFormularDto.getRowIndex());
//                if (row == null) {
//                    row = sheet.createRow(cellFormularDto.getRowIndex());
//                }
//                Cell cell = row.getCell(cellFormularDto.getColIndex());
//                if (cell == null) {
//                    cell = row.createCell(cellFormularDto.getColIndex());
//                }
//                cell.setCellFormula(cellFormularDto.getFormular());
//            }
//        } catch (Exception e) {
//            log.error(e.getMessage(), e);
//        }
//        if (workbook != null) {
//            try (FileOutputStream fos = new FileOutputStream(absoluteOutPath)) {
//                workbook.write(fos);
//                workbook.close();
//            } catch (IOException e) {
//                log.error(e.getMessage(), e);
//            }
//        }
//    }
//
//    public static void addImage(String absoluteOutPath, String resultSheetName,
//                                List<ExcelDrawBase64DTO> drawBase64DTOs) {
//        XSSFWorkbook workbook = null;
//        try (FileInputStream fis = new FileInputStream(absoluteOutPath)) {
//            workbook = new XSSFWorkbook(fis);
//            XSSFSheet sheet = workbook.getSheet(resultSheetName);
//            final XSSFDrawing drawing = sheet.createDrawingPatriarch();
//            int padding = 1;
//            for (ExcelDrawBase64DTO drawBase64DTO : drawBase64DTOs) {
//                final int pictureIndex = workbook.addPicture(Base64.getDecoder().decode(drawBase64DTO.getBase64()),
//                        Workbook.PICTURE_TYPE_PNG);
//                XSSFClientAnchor anchor = new XSSFClientAnchor(padding * Units.EMU_PER_PIXEL,
//                        padding * Units.EMU_PER_PIXEL, -padding * Units.EMU_PER_PIXEL, -padding * Units.EMU_PER_PIXEL,
//                        drawBase64DTO.getBeginColIndex(), drawBase64DTO.getBeginRowIndex(),
//                        drawBase64DTO.getEndColIndex(), drawBase64DTO.getEndRowIndex());
//                anchor.setAnchorType(ClientAnchor.AnchorType.DONT_MOVE_AND_RESIZE);
//                drawing.createPicture(anchor, pictureIndex);
//            }
//        } catch (Exception e) {
//            log.error(e.getMessage(), e);
//        }
//        if (workbook != null) {
//            try (FileOutputStream fos = new FileOutputStream(absoluteOutPath)) {
//                workbook.write(fos);
//                workbook.close();
//            } catch (IOException e) {
//                log.error(e.getMessage(), e);
//            }
//        }
//    }
//
//    private static void source2Target(XSSFSheet targetSheet, int targetLastRow, XSSFSheet sourceSheet,
//                                      ExcelAppendCellRangeAddressDTO sourceCellRangeAddress, List<Integer> rowsIgnoreBlankCell) {
//        Map<Integer, XSSFCellStyle> mapStyle = new HashMap<>();
//        for (int rowIndex = sourceCellRangeAddress.getFirstRow(); rowIndex <= sourceCellRangeAddress
//                .getLastRow(); rowIndex++) {
//            XSSFRow targetRow = targetSheet.getRow(++targetLastRow);
//            if (targetRow == null) {
//                targetRow = targetSheet.createRow(targetLastRow);
//            }
//            XSSFRow sourceRow = sourceSheet.getRow(rowIndex);
//            if (sourceRow == null) {
//                continue;
//            }
//            for (int colIndex = sourceCellRangeAddress.getFirstCol(); colIndex <= sourceCellRangeAddress
//                    .getLastCol(); colIndex++) {
//                XSSFCell sourceCell = sourceRow.getCell(colIndex);
//                if (sourceCell == null || (rowsIgnoreBlankCell.contains(rowIndex)
//                        && StringUtils.isEmpty(ExcelUtils.getStringFromRow(sourceRow, colIndex, false)))) {
//                    continue;
//                }
//                XSSFCell targetCell = targetRow.getCell(colIndex);
//                if (targetCell == null) {
//                    targetCell = targetRow.createCell(colIndex, sourceCell.getCellType());
//                }
//                if (!mapStyle.containsKey(colIndex)) {
//                    XSSFCellStyle sourceCellStyle = sourceCell.getCellStyle();
//                    XSSFCellStyle targetCellStyle = targetSheet.getWorkbook().createCellStyle();
//                    targetCellStyle.cloneStyleFrom(sourceCellStyle);
//                    mapStyle.put(colIndex, targetCellStyle);
//                }
//                targetCell.setCellStyle(mapStyle.get(colIndex));
//                if (CellType.NUMERIC.equals(sourceCell.getCellType())) {
//                    targetCell.setCellValue(sourceCell.getNumericCellValue());
//                } else {
//                    targetCell.setCellValue(sourceCell.getStringCellValue());
//                }
//            }
//        }
//    }
//
//    public static void appendCellRangeAddress(String absoluteOutPath, String targetSheetName,
//                                              List<ExcelAppendCellRangeAddressDTO> appendCellRangeAddressDTOs) {
//        appendCellRangeAddress(absoluteOutPath, targetSheetName, appendCellRangeAddressDTOs, new ArrayList<>());
//    }
//
//    public static void appendCellRangeAddress(String absoluteOutPath, String targetSheetName,
//                                              List<ExcelAppendCellRangeAddressDTO> appendCellRangeAddressDTOs, List<Integer> rowsIgnoreBlankCell) {
//        XSSFWorkbook workbook = null;
//        try (FileInputStream fis = new FileInputStream(absoluteOutPath)) {
//            workbook = new XSSFWorkbook(fis);
//            XSSFSheet targetSheet = workbook.getSheet(targetSheetName);
//            for (ExcelAppendCellRangeAddressDTO appendCellRangeAddressDTO : appendCellRangeAddressDTOs) {
//                int targetLastRow = targetSheet.getLastRowNum();
//                XSSFSheet sourceSheet = workbook.getSheet(appendCellRangeAddressDTO.getSheetName());
//                source2Target(targetSheet, targetLastRow, sourceSheet, appendCellRangeAddressDTO, rowsIgnoreBlankCell);
//            }
//        } catch (Exception e) {
//            log.error(e.getMessage(), e);
//        }
//        if (workbook == null) {
//            return;
//        }
//        try (FileOutputStream fos = new FileOutputStream(absoluteOutPath)) {
//            workbook.write(fos);
//            workbook.close();
//        } catch (IOException e) {
//            log.error(e.getMessage(), e);
//        }
//    }
//
//    public static void mergeFile(String targetFile, String sourceFile, int sourceStartRowIndex, int sourceLastColIndex,
//                                 Integer sttColIndex) throws IOException {
//        mergeFile(targetFile, sourceFile, sourceStartRowIndex, sourceLastColIndex, sttColIndex, new ArrayList<>());
//    }
//
//    public static void mergeFile(String targetFile, String sourceFile, int sourceStartRowIndex, int sourceLastColIndex,
//                                 Integer sttColIndex, List<Integer> rowsIgnoreBlankCell) throws IOException {
//        File file = new File(sourceFile);
//        XSSFWorkbook targetWorkbook = null;
//        try (FileInputStream targetFis = new FileInputStream(targetFile);
//             FileInputStream sourceFis = new FileInputStream(file);
//             XSSFWorkbook sourceWorkbook = new XSSFWorkbook(sourceFis);) {
//            targetWorkbook = new XSSFWorkbook(targetFis);
//            XSSFSheet targetSheet = targetWorkbook.getSheet(RESULT);
//            XSSFSheet sourceSheet = sourceWorkbook.getSheet(RESULT);
//            ExcelAppendCellRangeAddressDTO sourceCellRangeAddress = new ExcelAppendCellRangeAddressDTO(null,
//                    sourceStartRowIndex, sourceSheet.getLastRowNum(), 0, sourceLastColIndex);
//            source2Target(targetSheet, targetSheet.getLastRowNum(), sourceSheet, sourceCellRangeAddress,
//                    rowsIgnoreBlankCell);
//            if (sttColIndex != null) {
//                log.info("Đánh lại STT sau khi mergeFile");
//                for (int i = sourceStartRowIndex; i <= targetSheet.getLastRowNum(); i++) {
//                    XSSFRow targetRow = targetSheet.getRow(i);
//                    XSSFCell targetCell = targetRow.getCell(sttColIndex);
//                    if (targetCell == null) {
//                        targetCell = targetRow.createCell(sttColIndex);
//                    }
//                    int stt = i - sourceStartRowIndex + 1;
//                    targetCell.setCellValue(stt);
//                }
//            }
//        } catch (Exception e) {
//            log.error(e.getMessage(), e);
//        } finally {
//            if (file.exists()) {
//                Files.delete(file.toPath());
//            }
//        }
//        if (targetWorkbook == null) {
//            return;
//        }
//        try (FileOutputStream targetFos = new FileOutputStream(targetFile)) {
//            targetWorkbook.write(targetFos);
//            targetWorkbook.close();
//        } catch (IOException e) {
//            log.error(e.getMessage(), e);
//        }
//    }
//
//}
//
//
