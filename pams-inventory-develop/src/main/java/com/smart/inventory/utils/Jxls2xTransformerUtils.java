package com.smart.inventory.utils;//package vn.com.mbbank.pams.ms.inventory.utils;
//
//import org.apache.commons.lang3.StringUtils;
//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;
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
//
//public class Jxls2xTransformerUtils {
//	private static final String RESULT = "Result";
//	public static final String GRID_OBJECT_PROPERTIES = "GRID_OBJECT_PROPERTIES";
//
//	private Jxls2xTransformerUtils() {
//	}
//
//	private static final Logger log = LogManager.getLogger(Jxls2xTransformerUtils.class);
//
//	public static String poiTransformer(String relativeTemplatePath, Map<String, Object> mapBeanParams, String outPath,
//			String fileName) {
//		Jxls2xTransformerDto jxls2xTransformerDto = new Jxls2xTransformerDto();
//		jxls2xTransformerDto.setRelativeTemplatePath(relativeTemplatePath);
//		jxls2xTransformerDto.setMapBeanParams(mapBeanParams);
//		jxls2xTransformerDto.setOutPath(outPath);
//		jxls2xTransformerDto.setFileName(fileName);
//		return Jxls2xTransformerUtils.transformer(jxls2xTransformerDto);
//	}
//
//	public static String poiTransformer(String relativeTemplatePath, Map<String, Object> mapBeanParams, String outPath,
//			String fileName, Map<String, String> template2ResultSheets) {
//		Jxls2xTransformerDto jxls2xTransformerDto = new Jxls2xTransformerDto();
//		jxls2xTransformerDto.setRelativeTemplatePath(relativeTemplatePath);
//		jxls2xTransformerDto.setMapBeanParams(mapBeanParams);
//		jxls2xTransformerDto.setOutPath(outPath);
//		jxls2xTransformerDto.setFileName(fileName);
//		jxls2xTransformerDto.setTemplate2ResultSheets(template2ResultSheets);
//		return Jxls2xTransformerUtils.transformer(jxls2xTransformerDto);
//	}
//
//	public static String poiTransformer(String relativeTemplatePath, Map<String, Object> mapBeanParams, String outPath,
//			String fileName, Map<String, String> template2ResultSheets, Map<String, String> hideSheets) {
//		Jxls2xTransformerDto jxls2xTransformerDto = new Jxls2xTransformerDto();
//		jxls2xTransformerDto.setRelativeTemplatePath(relativeTemplatePath);
//		jxls2xTransformerDto.setMapBeanParams(mapBeanParams);
//		jxls2xTransformerDto.setOutPath(outPath);
//		jxls2xTransformerDto.setFileName(fileName);
//		jxls2xTransformerDto.setTemplate2ResultSheets(template2ResultSheets);
//		jxls2xTransformerDto.setHideSheets(hideSheets);
//		return Jxls2xTransformerUtils.transformer(jxls2xTransformerDto);
//	}
//
//	public static String transformer(Jxls2xTransformerDto jxls2xTransformerDto) {
//		Jxls2xTransformerUtils.log.info("Start export Excel!");
//		long startTime = System.nanoTime();
//
//		if (jxls2xTransformerDto.getFileName() == null || jxls2xTransformerDto.getFileName().isEmpty()) {
//			jxls2xTransformerDto.setFileName(new SimpleDateFormat("yyyyMMdd-HHmmssSSS").format(new Date()) + "_"
//					+ Paths.get(jxls2xTransformerDto.getRelativeTemplatePath()).getFileName());
//		}
//
//		if (jxls2xTransformerDto.getTemplate2ResultSheets().isEmpty()) {
//			jxls2xTransformerDto.getTemplate2ResultSheets().put("", "RESULT");
//		}
//
//		String absoluteOutPath = Paths.get(jxls2xTransformerDto.getOutPath(), jxls2xTransformerDto.getFileName()).toString();
//
//		try (InputStream inputStream = new ClassPathResource(jxls2xTransformerDto.getRelativeTemplatePath()).getInputStream();
//			 OutputStream outputStream = new FileOutputStream(absoluteOutPath)) {
//
//			if (inputStream.available() <= 0) {
//				return null;
//			}
//
//			Workbook workbook = WorkbookFactory.create(inputStream);
//			FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
//
//			for (Map.Entry<String, String> entry : jxls2xTransformerDto.getTemplate2ResultSheets().entrySet()) {
//				Sheet templateSheet = workbook.getSheet(entry.getKey());
//				if (templateSheet == null) continue;
//
//				Sheet resultSheet = workbook.createSheet(entry.getValue());
//				copySheet(templateSheet, resultSheet);
//				evaluateFormulas(workbook, evaluator);
//
//				if (jxls2xTransformerDto.getHideSheets().containsKey(entry.getKey())) {
//					int sheetIndex = workbook.getSheetIndex(entry.getKey());
//					workbook.setSheetHidden(sheetIndex, true);
//				}
//			}
//
//			workbook.write(outputStream);
//			long endTime = System.nanoTime();
//			Jxls2xTransformerUtils.log.info("Total time to export Excel: {}", ((endTime - startTime) / 1e9));
//			return absoluteOutPath;
//
//		} catch (Exception e) {
//			Jxls2xTransformerUtils.log.error(e.getMessage(), e);
//			deleteFile(absoluteOutPath);
//			return null;
//		}
//	}
//
//	private static void copySheet(Sheet source, Sheet target) {
//		for (int i = 0; i <= source.getLastRowNum(); i++) {
//			Row srcRow = source.getRow(i);
//			Row tgtRow = target.createRow(i);
//			if (srcRow != null) {
//				for (int j = 0; j < srcRow.getLastCellNum(); j++) {
//					Cell srcCell = srcRow.getCell(j);
//					Cell tgtCell = tgtRow.createCell(j);
//					if (srcCell != null) {
//						copyCell(srcCell, tgtCell);
//					}
//				}
//			}
//		}
//	}
//
//	private static void copyCell(Cell src, Cell tgt) {
//		switch (src.getCellType()) {
//			case STRING -> tgt.setCellValue(src.getStringCellValue());
//			case NUMERIC -> tgt.setCellValue(src.getNumericCellValue());
//			case BOOLEAN -> tgt.setCellValue(src.getBooleanCellValue());
//			case FORMULA -> tgt.setCellFormula(src.getCellFormula());
//			default -> tgt.setCellValue("");
//		}
//	}
//
//	private static void evaluateFormulas(Workbook workbook, FormulaEvaluator evaluator) {
//		evaluator.evaluateAll();
//	}
//
//	private static void deleteFile(String path) {
//		File file = new File(path);
//		if (file.exists()) {
//			file.delete();
//		}
//	}
//	private static void setGridObjectProperties(Sheet sheet, Jxls2xTransformerDto jxls2xTransformerDto) {
//		Object gridProps = jxls2xTransformerDto.getMapBeanParams().get("GRID_OBJECT_PROPERTIES");
//		if (gridProps == null) {
//			return;
//		}
//		Jxls2xTransformerUtils.log.info("Cấu hình báo cáo động...");
//		sheet.setColumnWidth(0, Integer.parseInt(gridProps.toString()));
//	}
//
//	private static void deleteFileWhenException(String absoluteOutPath) {
//		if (StringUtils.isEmpty(absoluteOutPath)) {
//			return;
//		}
//		File file = new File(absoluteOutPath);
//		if (file.exists()) {
//			try {
//				Files.delete(file.toPath());
//			} catch (Exception ex) {
//				Jxls2xTransformerUtils.log.error(ex.getMessage(), ex);
//			}
//		}
//	}
//
//	public static void addComment(String absoluteOutPath, String resultSheetName, List<ExcelCommentDTO> commentDtos) {
//		XSSFWorkbook workbook = null;
//		try (FileInputStream fis = new FileInputStream(absoluteOutPath)) {
//			workbook = new XSSFWorkbook(fis);
//			XSSFSheet sheet = workbook.getSheet(resultSheetName);
//			for (ExcelCommentDTO commentDto : commentDtos) {
//				int rowIdx = commentDto.getRowIndex();
//				int colIdx = commentDto.getColIndex();
//				CreationHelper factory = workbook.getCreationHelper();
//				Row row = sheet.getRow(rowIdx);
//				if (row == null) {
//					row = sheet.createRow(rowIdx);
//				}
//				Cell cell = row.getCell(colIdx);
//				if (cell == null) {
//					cell = row.createCell(colIdx);
//				}
//				ClientAnchor anchor = factory.createClientAnchor();
//				anchor.setCol1(cell.getColumnIndex() + 1);
//				anchor.setCol2(cell.getColumnIndex() + 1 + commentDto.getColPlus());
//				anchor.setRow1(rowIdx + 1);
//				anchor.setRow2(rowIdx + 1 + commentDto.getRowPlus());
//				XSSFDrawing drawing = sheet.createDrawingPatriarch();
//				Comment comment = drawing.createCellComment(anchor);
//				comment.setString(factory.createRichTextString(commentDto.getComment()));
//				comment.setAuthor(commentDto.getAuthor());
//				cell.setCellComment(comment);
//			}
//		} catch (Exception e) {
//			Jxls2xTransformerUtils.log.error(e.getMessage(), e);
//		}
//		if (workbook != null) {
//			try (FileOutputStream fos = new FileOutputStream(absoluteOutPath)) {
//				workbook.write(fos);
//				workbook.close();
//			} catch (IOException e) {
//				Jxls2xTransformerUtils.log.error(e.getMessage(), e);
//			}
//		}
//	}
//
//	public static void addDataValidation(String absoluteOutPath, String resultSheetName,
//			List<ExcelDataValidationDTO> dataValidationDtos) {
//		XSSFWorkbook workbook = null;
//		try (FileInputStream fis = new FileInputStream(absoluteOutPath)) {
//			workbook = new XSSFWorkbook(fis);
//			XSSFSheet sheet = workbook.getSheet(resultSheetName);
//			DataValidationHelper helper = sheet.getDataValidationHelper();
//			for (ExcelDataValidationDTO dataValidationDto : dataValidationDtos) {
//				DataValidationConstraint constraint = helper
//						.createFormulaListConstraint(dataValidationDto.getFormula());
//				CellRangeAddressList range = new CellRangeAddressList(dataValidationDto.getFirstRow(),
//						dataValidationDto.getLastRow(), dataValidationDto.getFirstCol(),
//						dataValidationDto.getLastCol());
//				DataValidation validation = helper.createValidation(constraint, range);
//				sheet.addValidationData(validation);
//			}
//		} catch (Exception e) {
//			Jxls2xTransformerUtils.log.error(e.getMessage(), e);
//		}
//		if (workbook != null) {
//			try (FileOutputStream fos = new FileOutputStream(absoluteOutPath)) {
//				workbook.write(fos);
//				workbook.close();
//			} catch (IOException e) {
//				Jxls2xTransformerUtils.log.error(e.getMessage(), e);
//			}
//		}
//	}
//
//	public static void addDataFormular(String absoluteOutPath, String resultSheetName,
//			List<ExcelCellFormularDTO> cellFormularDTOs) {
//		XSSFWorkbook workbook = null;
//		try (FileInputStream fis = new FileInputStream(absoluteOutPath)) {
//			workbook = new XSSFWorkbook(fis);
//			XSSFSheet sheet = workbook.getSheet(resultSheetName);
//			for (ExcelCellFormularDTO cellFormularDto : cellFormularDTOs) {
//				Row row = sheet.getRow(cellFormularDto.getRowIndex());
//				if (row == null) {
//					row = sheet.createRow(cellFormularDto.getRowIndex());
//				}
//				Cell cell = row.getCell(cellFormularDto.getColIndex());
//				if (cell == null) {
//					cell = row.createCell(cellFormularDto.getColIndex());
//				}
//				cell.setCellFormula(cellFormularDto.getFormular());
//			}
//		} catch (Exception e) {
//			Jxls2xTransformerUtils.log.error(e.getMessage(), e);
//		}
//		if (workbook != null) {
//			try (FileOutputStream fos = new FileOutputStream(absoluteOutPath)) {
//				workbook.write(fos);
//				workbook.close();
//			} catch (IOException e) {
//				Jxls2xTransformerUtils.log.error(e.getMessage(), e);
//			}
//		}
//	}
//
//	public static void addImage(String absoluteOutPath, String resultSheetName,
//			List<ExcelDrawBase64DTO> drawBase64DTOs) {
//		XSSFWorkbook workbook = null;
//		try (FileInputStream fis = new FileInputStream(absoluteOutPath)) {
//			workbook = new XSSFWorkbook(fis);
//			XSSFSheet sheet = workbook.getSheet(resultSheetName);
//			final XSSFDrawing drawing = sheet.createDrawingPatriarch();
//			int padding = 1;
//			for (ExcelDrawBase64DTO drawBase64DTO : drawBase64DTOs) {
//				final int pictureIndex = workbook.addPicture(Base64.getDecoder().decode(drawBase64DTO.getBase64()),
//						Workbook.PICTURE_TYPE_PNG);
//				XSSFClientAnchor anchor = new XSSFClientAnchor(padding * Units.EMU_PER_PIXEL,
//						padding * Units.EMU_PER_PIXEL, -padding * Units.EMU_PER_PIXEL, -padding * Units.EMU_PER_PIXEL,
//						drawBase64DTO.getBeginColIndex(), drawBase64DTO.getBeginRowIndex(),
//						drawBase64DTO.getEndColIndex(), drawBase64DTO.getEndRowIndex());
//				anchor.setAnchorType(ClientAnchor.AnchorType.DONT_MOVE_AND_RESIZE);
//				drawing.createPicture(anchor, pictureIndex);
//			}
//		} catch (Exception e) {
//			Jxls2xTransformerUtils.log.error(e.getMessage(), e);
//		}
//		if (workbook != null) {
//			try (FileOutputStream fos = new FileOutputStream(absoluteOutPath)) {
//				workbook.write(fos);
//				workbook.close();
//			} catch (IOException e) {
//				Jxls2xTransformerUtils.log.error(e.getMessage(), e);
//			}
//		}
//	}
//
//	private static void source2Target(XSSFSheet targetSheet, int targetLastRow, XSSFSheet sourceSheet,
//			ExcelAppendCellRangeAddressDTO sourceCellRangeAddress, List<Integer> rowsIgnoreBlankCell) {
//		Map<Integer, XSSFCellStyle> mapStyle = new HashMap<>();
//		for (int rowIndex = sourceCellRangeAddress.getFirstRow(); rowIndex <= sourceCellRangeAddress
//				.getLastRow(); rowIndex++) {
//			XSSFRow targetRow = targetSheet.getRow(++targetLastRow);
//			if (targetRow == null) {
//				targetRow = targetSheet.createRow(targetLastRow);
//			}
//			XSSFRow sourceRow = sourceSheet.getRow(rowIndex);
//			if (sourceRow == null) {
//				continue;
//			}
//			for (int colIndex = sourceCellRangeAddress.getFirstCol(); colIndex <= sourceCellRangeAddress
//					.getLastCol(); colIndex++) {
//				XSSFCell sourceCell = sourceRow.getCell(colIndex);
//				if (sourceCell == null || (rowsIgnoreBlankCell.contains(rowIndex)
//						&& StringUtils.isEmpty(ExcelUtils.getStringFromRow(sourceRow, colIndex, false)))) {
//					continue;
//				}
//				XSSFCell targetCell = targetRow.getCell(colIndex);
//				if (targetCell == null) {
//					targetCell = targetRow.createCell(colIndex, sourceCell.getCellType());
//				}
//				if (!mapStyle.containsKey(colIndex)) {
//					XSSFCellStyle sourceCellStyle = sourceCell.getCellStyle();
//					XSSFCellStyle targetCellStyle = targetSheet.getWorkbook().createCellStyle();
//					targetCellStyle.cloneStyleFrom(sourceCellStyle);
//					mapStyle.put(colIndex, targetCellStyle);
//				}
//				targetCell.setCellStyle(mapStyle.get(colIndex));
//				if (CellType.NUMERIC.equals(sourceCell.getCellType())) {
//					targetCell.setCellValue(sourceCell.getNumericCellValue());
//				} else {
//					targetCell.setCellValue(sourceCell.getStringCellValue());
//				}
//			}
//		}
//	}
//
//	public static void appendCellRangeAddress(String absoluteOutPath, String targetSheetName,
//			List<ExcelAppendCellRangeAddressDTO> appendCellRangeAddressDTOs) {
//		appendCellRangeAddress(absoluteOutPath, targetSheetName, appendCellRangeAddressDTOs, new ArrayList<>());
//	}
//
//	public static void appendCellRangeAddress(String absoluteOutPath, String targetSheetName,
//			List<ExcelAppendCellRangeAddressDTO> appendCellRangeAddressDTOs, List<Integer> rowsIgnoreBlankCell) {
//		XSSFWorkbook workbook = null;
//		try (FileInputStream fis = new FileInputStream(absoluteOutPath)) {
//			workbook = new XSSFWorkbook(fis);
//			XSSFSheet targetSheet = workbook.getSheet(targetSheetName);
//			for (ExcelAppendCellRangeAddressDTO appendCellRangeAddressDTO : appendCellRangeAddressDTOs) {
//				int targetLastRow = targetSheet.getLastRowNum();
//				XSSFSheet sourceSheet = workbook.getSheet(appendCellRangeAddressDTO.getSheetName());
//				source2Target(targetSheet, targetLastRow, sourceSheet, appendCellRangeAddressDTO, rowsIgnoreBlankCell);
//			}
//		} catch (Exception e) {
//			Jxls2xTransformerUtils.log.error(e.getMessage(), e);
//		}
//		if (workbook == null) {
//			return;
//		}
//		try (FileOutputStream fos = new FileOutputStream(absoluteOutPath)) {
//			workbook.write(fos);
//			workbook.close();
//		} catch (IOException e) {
//			Jxls2xTransformerUtils.log.error(e.getMessage(), e);
//		}
//	}
//
//	public static void mergeFile(String targetFile, String sourceFile, int sourceStartRowIndex, int sourceLastColIndex,
//			Integer sttColIndex) throws IOException {
//		mergeFile(targetFile, sourceFile, sourceStartRowIndex, sourceLastColIndex, sttColIndex, new ArrayList<>());
//	}
//
//	public static void mergeFile(String targetFile, String sourceFile, int sourceStartRowIndex, int sourceLastColIndex,
//			Integer sttColIndex, List<Integer> rowsIgnoreBlankCell) throws IOException {
//		File file = new File(sourceFile);
//		XSSFWorkbook targetWorkbook = null;
//		try (FileInputStream targetFis = new FileInputStream(targetFile);
//				FileInputStream sourceFis = new FileInputStream(file);
//				XSSFWorkbook sourceWorkbook = new XSSFWorkbook(sourceFis);) {
//			targetWorkbook = new XSSFWorkbook(targetFis);
//			XSSFSheet targetSheet = targetWorkbook.getSheet(RESULT);
//			XSSFSheet sourceSheet = sourceWorkbook.getSheet(RESULT);
//			ExcelAppendCellRangeAddressDTO sourceCellRangeAddress = new ExcelAppendCellRangeAddressDTO(null,
//					sourceStartRowIndex, sourceSheet.getLastRowNum(), 0, sourceLastColIndex);
//			source2Target(targetSheet, targetSheet.getLastRowNum(), sourceSheet, sourceCellRangeAddress,
//					rowsIgnoreBlankCell);
//			if (sttColIndex != null) {
//				Jxls2xTransformerUtils.log.info("Đánh lại STT sau khi mergeFile");
//				for (int i = sourceStartRowIndex; i <= targetSheet.getLastRowNum(); i++) {
//					XSSFRow targetRow = targetSheet.getRow(i);
//					XSSFCell targetCell = targetRow.getCell(sttColIndex);
//					if (targetCell == null) {
//						targetCell = targetRow.createCell(sttColIndex);
//					}
//					int stt = i - sourceStartRowIndex + 1;
//					targetCell.setCellValue(stt);
//				}
//			}
//		} catch (Exception e) {
//			Jxls2xTransformerUtils.log.error(e.getMessage(), e);
//		} finally {
//			if (file.exists()) {
//				Files.delete(file.toPath());
//			}
//		}
//		if (targetWorkbook == null) {
//			return;
//		}
//		try (FileOutputStream targetFos = new FileOutputStream(targetFile)) {
//			targetWorkbook.write(targetFos);
//			targetWorkbook.close();
//		} catch (IOException e) {
//			Jxls2xTransformerUtils.log.error(e.getMessage(), e);
//		}
//	}
//}
