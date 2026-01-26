package com.smart.inventory.utils;//package vn.com.mbbank.pams.ms.inventory.utils;
//
//import lombok.extern.slf4j.Slf4j;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.ss.util.CellRangeAddress;
//import org.apache.poi.ss.util.NumberToTextConverter;
//import org.apache.poi.xssf.usermodel.*;
//import com.smart.inventory.dto.excel.ExcelImportErrorDTO;
//import com.smart.inventory.dto.excel.ExcelMergeCellRangeAddressDTO;
//import com.smart.inventory.dto.excel.ExcelStyleDto;
//
//import java.io.ByteArrayOutputStream;
//import java.io.FileInputStream;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.text.DateFormat;
//import java.text.SimpleDateFormat;
//import java.util.*;
//import java.util.Map.Entry;
//import java.util.concurrent.ConcurrentHashMap;
//import java.util.function.Function;
//import java.util.function.Predicate;
//import java.util.stream.Collectors;
//
//@Slf4j
//public class ExcelUtils {
//
////	public static List<String> validateFileExcel(MultipartFile file) {
////		if (ObjectUtils.isEmpty(file) || StringUtils.isEmpty(file.getOriginalFilename())
////				|| !((file.getOriginalFilename() != null
////						&& file.getOriginalFilename().endsWith(Constant.EXTENSION_EXCEL_2003))
////						|| (file.getOriginalFilename() != null
////								&& file.getOriginalFilename().endsWith(Constant.EXTENSION_EXCEL_2007)))) {
////			throw new ValidateFormException(INCORRECT_TEMPLATE);
////		}
////		float size = file.getSize() / (1024f * 1024f);
////		if (size > 3) {
////			throw new ValidateFormException(I18n.getMessage(MAXIMUM_CAPACITY_FILE_3MB));
////		}
////		return new ArrayList<>();
////	}
//
////	@SneakyThrows
////	public static XSSFWorkbook getXSSFWorkbookFromMultipart(MultipartFile file) {
////		return new XSSFWorkbook(file.getInputStream());
////	}
//
////	public static void validateCommonInputExcelFile(MultipartFile file, Integer lastRowIndex,
////			List<ImportExcelErrorDTO> errors) throws IOException {
////		if (file.isEmpty()) {
////			ImportExcelErrorDTO error = ExcelUtils.buildError(null, null,
////					I18n.getMessage("cpt.settings.file.is.empty"));
////			errors.add(error);
////		}
////		if (StringUtils.isBlank(file.getOriginalFilename()) || (file.getOriginalFilename() != null
////				&& !file.getOriginalFilename().endsWith(Constant.EXTENSION_EXCEL_2003)
////				&& !file.getOriginalFilename().endsWith(Constant.EXTENSION_EXCEL_2007))) {
////			ImportExcelErrorDTO error = ExcelUtils.buildError(null, null,
////					I18n.getMessage("cpt.settings.file.has.error.extension"));
////			errors.add(error);
////		}
////		if (file.getSize() > Constant.FILE_SIZE_10MB) {
////			ImportExcelErrorDTO error = ExcelUtils.buildError(null, null,
////					I18n.getMessage("cpt.setting.file.is.bigger.than.maximum.size"));
////			errors.add(error);
////		}
////		XSSFWorkbook workbook = new XSSFWorkbook(file.getInputStream());
////		XSSFSheet worksheet = workbook.getSheetAt(0);
////		int lastRowNum = worksheet.getLastRowNum();
////		if (lastRowNum < lastRowIndex) {
////			ImportExcelErrorDTO error = ExcelUtils.buildError(null, null, I18n.getMessage("cpt.settings.empty.set"));
////			errors.add(error);
////		}
////	}
//
////	public static void validateHeaders(MultipartFile file, String[] headers, Integer headerRowIndex,
////			Integer lastColumnIndex, DataFormatter formatter, List<ImportExcelErrorDTO> errors) throws IOException {
////		XSSFWorkbook workbook = new XSSFWorkbook(file.getInputStream());
////		XSSFSheet worksheet = workbook.getSheetAt(0);
////		Row headerRow = getRow(worksheet, headerRowIndex);
////		/** Format đang để trống cột cuối chứa lỗi (nếu có) **/
////		for (int index = 0; index <= lastColumnIndex; index++) {
////			Cell cell = getCell(headerRow, index);
////			String header = formatter.formatCellValue(cell);
////			if (!headers[index].equalsIgnoreCase(header)) {
////				ImportExcelErrorDTO error = ExcelUtils.buildError(null, null, Constant.EduSetting.INCORRECT_TEMPLATE);
////				errors.add(error);
////				break;
////			}
////		}
////	}
//
////	public static CellStyle createCellStyle(XSSFWorkbook workbook) {
////		CellStyle style = workbook.createCellStyle();
////		style.setWrapText(true);
////		style.setBorderTop(BorderStyle.THIN);
////		style.setBorderLeft(BorderStyle.THIN);
////		style.setBorderRight(BorderStyle.THIN);
////		style.setBorderBottom(BorderStyle.THIN);
////
////		Font font = workbook.createFont();
////		style.setFont(font);
////		return style;
////	}
//
//	public static byte[] workbookToByte(Workbook workbook) throws IOException {
//		try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
//			workbook.write(bos);
//			return bos.toByteArray();
//		} catch (Exception e) {
//			log.error(e.getMessage());
//		}
//		return new byte[0];
//	}
//
////	public static Row getRow(Sheet sheet, int rowId) {
////		Row row = sheet.getRow(rowId);
////		if (Objects.nonNull(row)) {
////			return row;
////		}
////		return sheet.createRow(rowId);
////	}
////
////	public static Cell getCell(Row row, int columnId) {
////		Cell cell = row.getCell(columnId);
////		if (Objects.nonNull(cell)) {
////			return cell;
////		}
////		return row.createCell(columnId);
////	}
////
////	public static void setBorderCellError(Cell cell) {
////		CellStyle style = cell.getSheet().getWorkbook().createCellStyle();
////		style.setWrapText(true);
////		style.setBorderLeft(BorderStyle.THIN);
////		style.setBorderRight(BorderStyle.THIN);
////		style.setBorderBottom(BorderStyle.THIN);
////		style.setBorderTop(BorderStyle.THIN);
////
////		Font font = cell.getSheet().getWorkbook().createFont();
////		font.setColor(IndexedColors.RED.getIndex());
////		style.setFont(font);
////		cell.setCellStyle(style);
////	}
////
////	public static String getCharForNumber(int i) {
////		return i > 0 && i < 27 ? String.valueOf((char) (i + 64)) : null;
////	}
////
////	public static ImportExcelErrorDTO buildError(Integer rowId, Integer columnId, String type) {
////		return ImportExcelErrorDTO.builder().row(Objects.isNull(rowId) ? null : rowId + 1)
////				.column(Objects.isNull(columnId) ? null : getCharForNumber(columnId + 1)).error(type).build();
////	}
////
////	public static boolean rowsAreEqual(Row myrow, Row otherRow, DataFormatter formatter) {
////		/** Các template tạm thời bỏ qua cột STT (vị trí số 0) **/
////		for (int i = 1; i <= myrow.getLastCellNum(); i++) {
////			Cell c1 = myrow.getCell(i);
////			Cell c2 = otherRow.getCell(i);
////			String s1 = formatter.formatCellValue(c1);
////			String s2 = formatter.formatCellValue(c2);
////			if (!s1.equals(s2)) {
////				return false;
////			}
////		}
////		return true;
////	}
////
////	public static <T> void exportExcelCommon(HttpServletResponse response, String fileName, List<T> source)
////			throws IllegalAccessException, IOException {
////		ClassPathResource resource = new ClassPathResource(fileName);
////		InputStream inputStream = resource.getInputStream();
////		XSSFWorkbook workbook = new XSSFWorkbook(inputStream);
////		XSSFSheet spreadsheet = workbook.getSheetAt(Constant.NUMBER_ZERO);
////		XSSFCellStyle style = workbook.createCellStyle();
////		XSSFRow row;
////		int rowId = 1;
////		for (T t : source) {
////
////			row = spreadsheet.createRow(rowId++);
////			int cellNum = 0;
////
////			var fields = Arrays.stream(t.getClass().getDeclaredFields()).collect(toList());
////			fields.forEach(f -> f.setAccessible(true));
////
////			for (Field value : fields) {
////				Cell cell = row.createCell(cellNum++);
////				cell.setCellValue(value.get(t) != null ? String.valueOf(value.get(t)) : "");
////				style.setWrapText(true);
////				style.setBorderLeft(BorderStyle.THIN);
////				style.setBorderRight(BorderStyle.THIN);
////				style.setBorderTop(BorderStyle.THIN);
////				style.setBorderBottom(BorderStyle.THIN);
////				cell.setCellStyle(style);
////			}
////		}
////
////		ServletOutputStream out = response.getOutputStream();
////		workbook.write(out);
////		workbook.close();
////		inputStream.close();
////		out.close();
////	}
////
////	public static String buildMessageError(int index, String message) {
////		return String.format("Bản ghi %d: %s", index, I18n.getMessageCustom(message));
////	}
////
////	public static String buildMessageError(String name, int index, MessageType messageType) {
////		return String.format("Bản ghi %d: cột %s: %s", index, name, messageType.getMessage());
////	}
////
////	public static String buildMessageError(String name, int index, Object value, MessageType messageType) {
////		return String.format("Bản ghi %d: Cột %s: Giá trị '%s' %s", index, name,
////				Objects.nonNull(value) ? value.toString() : Strings.EMPTY, messageType.getMessage());
////	}
////
////	public static void throwError(List<String> error) {
////		if (!CollectionUtils.isEmpty(error)) {
////			throw new ExcelErrorException(error);
////		}
////	}
////
////	public static void writeError(List<String> errors, Sheet sheet, int column) {
////		for (String error : errors) {
////			try {
////				String message = deleteIndex(error);
////				Integer index = getIndex(error);
////				Row row = getRow(sheet, index);
////				Cell cell = getCell(row, column);
////				writeErrorToCell(message, cell);
////				setBorderCellError(cell);
////			} catch (NumberFormatException e) {
////				log.warn(e.getMessage());
////			}
////		}
////	}
////
////	private static String deleteIndex(String error) {
////		String prefix = error.split(":")[0];
////		return error.replace(prefix + ":", Strings.EMPTY);
////	}
////
////	private static Integer getIndex(String error) {
////		String prefix = error.split(":")[0];
////		String number = prefix.replaceAll("[^0-9?!\\.]", Strings.EMPTY);
////		return Integer.valueOf(number) - 1;
////	}
////
////	public static void writeErrorToCell(String error, Cell cell) {
////		String oldValue = cell.getStringCellValue();
////		if (StringUtils.isNotEmpty(oldValue)) {
////			String newValue = oldValue + "\n-" + error;
////			cell.setCellValue(newValue);
////		} else {
////			cell.setCellValue("-" + error);
////		}
////	}
////
////	public static boolean validateDateFormatDDMMYYYY(String date) {
////		if (StringUtils.isEmpty(date) || date.length() != 10) {
////			return false;
////		}
////		String[] numbers = date.split("/");
////		if (numbers.length != 2) {
////			return false;
////		}
////		if (numbers[0].length() != 2 || numbers[1].length() != 2 || numbers[2].length() != 4) {
////			return false;
////		}
////		return true;
////	}
////
////	public static Workbook fillDataFromSheetNameAndStartRow(Workbook workbook, int startRow,
////			Map<String, List<String>> param) {
////
////		for (String key : param.keySet()) {
////			Sheet sheet = workbook.getSheet(key);
////			if (ObjectUtils.isNotEmpty(sheet)) {
////				List<String> data = param.get(key);
////				for (int indexCurrency = 0; indexCurrency < data.size(); indexCurrency++) {
////					int rowIndex = indexCurrency + startRow;
////					Row row;
////					if (Objects.isNull(sheet.getRow(rowIndex))) {
////						row = sheet.createRow(rowIndex);
////					} else {
////						row = sheet.getRow(rowIndex);
////					}
////					row.createCell(0).setCellValue(data.get(indexCurrency));
////				}
////			}
////		}
////		return workbook;
////	}
//
//	public static String getStringFromRow(XSSFRow row, int colIndex, boolean isRemoveBracket) {
//		String result;
//		if (row == null || row.getCell(colIndex) == null) {
//			return null;
//		}
//		if (row.getCell(colIndex).getCellType() == CellType.FORMULA) {
//			return getStringFromFormulaCell(row.getSheet().getWorkbook(), row, colIndex);
//		}
//		if (row.getCell(colIndex).getCellType() == CellType.NUMERIC) {
//			if (DateUtil.isCellDateFormatted(row.getCell(colIndex))) {
//				DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
//				Calendar calendar = Calendar.getInstance();
//				Date cellValue = row.getCell(colIndex).getDateCellValue();
//				calendar.setTime(cellValue);
//
//				int hour = calendar.get(Calendar.HOUR_OF_DAY);
//				int minute = calendar.get(Calendar.MINUTE);
//
//				if (hour != 0 || minute != 0) {
//					// Ô chứa giờ
//					result = String.format("%02d:%02d", hour, minute);
//				} else {
//					result = df.format(cellValue);
//				}
//			} else {
//				result = NumberToTextConverter.toText(row.getCell(colIndex).getNumericCellValue());
//			}
//		} else {
//			result = row.getCell(colIndex).getStringCellValue();
//		}
//		if (result != null && isRemoveBracket) {
//			result = result.replace("[]", "").trim();
//		}
//		return result;
//	}
//
//	public static String getStringFromRow(XSSFRow row, int colIndex) {
//		return getStringFromRow(row, colIndex, true);
//	}
//
//	public static String getStringFromFormulaCell(Workbook workbook, XSSFRow row, int colIndex) {
//		try {
//			Cell cell = row.getCell(colIndex);
//			if (cell == null) {
//				return null;
//			}
//
//			FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
//
//			CellValue cellValue = evaluator.evaluate(cell);
//			if (cellValue.getCellType() == CellType.NUMERIC) {
//				return NumberToTextConverter.toText(cellValue.getNumberValue());
//			} else {
//				return cellValue.getStringValue();
//			}
//		} catch (Exception e) {
//			return "";
//		}
//	}
//
//	public static <T> Predicate<T> distinctByKeys(List<Function<? super T, ?>> keyExtractors) {
//		final Map<List<?>, Boolean> seen = new ConcurrentHashMap<>();
//		return t -> {
//			final List<?> keys = keyExtractors.parallelStream().map(ke -> ke.apply(t)).toList();
//			return seen.putIfAbsent(keys, Boolean.TRUE) == null;
//		};
//	}
//
//	public static void addErrorDescriptions(XSSFSheet sheet, int rowIndex, int lastColIndex,
//			List<ExcelImportErrorDTO> errors) {
//		XSSFRow row = sheet.getRow(rowIndex);
//		if (row == null) {
//			row = sheet.createRow(rowIndex);
//		}
//		XSSFCell cell = row.createCell(lastColIndex);
//		cell.setCellValue(errors.stream().map(ExcelImportErrorDTO::getDescription).collect(Collectors.joining(", ")));
//	}
//
//	public static void addStylesForRows(String absoluteOutPath, String targetSheetName, List<Integer> rowIndexes,
//			Map<Integer, ExcelStyleDto> mapStyles) {
//		XSSFWorkbook workbook = null;
//		Map<Integer, XSSFCellStyle> mapStyle = new HashMap<>();
//		try (FileInputStream fis = new FileInputStream(absoluteOutPath)) {
//			workbook = new XSSFWorkbook(fis);
//			XSSFSheet targetSheet = workbook.getSheet(targetSheetName);
//			for (int rowIndex : rowIndexes) {
//				XSSFRow targetRow = targetSheet.getRow(rowIndex);
//				if (targetRow == null) {
//					continue;
//				}
//				for (Entry<Integer, ExcelStyleDto> entry : mapStyles.entrySet()) {
//					int colIndex = entry.getKey();
//					ExcelStyleDto style = entry.getValue();
//					XSSFCell targetCell = targetRow.getCell(colIndex);
//					if (targetCell == null) {
//						targetCell = targetRow.createCell(colIndex);
//					}
//					if (!mapStyle.containsKey(colIndex)) {
//						mapStyle.put(colIndex, style.toXSSFCellStyle(workbook, targetCell.getCellStyle()));
//					}
//					targetCell.setCellStyle(mapStyle.get(colIndex));
//					if (style.getColumnWidth() != null) {
//						targetSheet.setColumnWidth(colIndex, style.getColumnWidth());
//					}
//					if (style.getRowHeight() != null) {
//						targetRow.setHeight(style.getRowHeight());
//					}
//				}
//			}
//		} catch (Exception e) {
//			log.error(e.getMessage(), e);
//		}
//		if (workbook == null) {
//			return;
//		}
//		try (FileOutputStream fos = new FileOutputStream(absoluteOutPath)) {
//			workbook.write(fos);
//			workbook.close();
//		} catch (IOException e) {
//			log.error(e.getMessage(), e);
//		}
//	}
//
//	public static void mergeCellForRow(String absoluteOutPath, String targetSheetName, List<ExcelMergeCellRangeAddressDTO> mergeCellRangeAddressDTOS) {
//		XSSFWorkbook workbook = null;
//		try (FileInputStream fis = new FileInputStream(absoluteOutPath)) {
//			workbook = new XSSFWorkbook(fis);
//			XSSFSheet targetSheet = workbook.getSheet(targetSheetName);
//			for (ExcelMergeCellRangeAddressDTO addressDTO : mergeCellRangeAddressDTOS) {
//				targetSheet.addMergedRegion(new CellRangeAddress(addressDTO.getFirstRow(),
//						addressDTO.getLastRow(), addressDTO.getFirstCol(), addressDTO.getLastCol()));
//				if (addressDTO.getText() != null) {
//					// Ghi văn bản vào ô đầu tiên của vùng hợp nhất
//					XSSFRow row = targetSheet.getRow(addressDTO.getFirstRow());
//					if (row == null) {
//						row = targetSheet.createRow(addressDTO.getFirstRow());
//					}
//					XSSFCell cell = row.getCell(addressDTO.getFirstCol());
//					if (cell == null) {
//						cell = row.createCell(addressDTO.getFirstCol());
//					}
//					cell.setCellValue(addressDTO.getText());
//
//					// Tạo và áp dụng kiểu cho ô hợp nhất
//					XSSFCellStyle style = workbook.createCellStyle();
//					style.setAlignment(HorizontalAlignment.CENTER); // Canh giữa theo chiều ngang
//					style.setVerticalAlignment(VerticalAlignment.CENTER); // Canh giữa theo chiều dọc
//
//					// Tạo font chữ và đặt vào style
//					XSSFFont font = workbook.createFont();
//					font.setBold(true);
//					font.setFontName("Times New Roman");
//					font.setFontHeightInPoints((short) 12);
//					font.setColor(new XSSFColor(java.awt.Color.BLACK, new DefaultIndexedColorMap()));
//					style.setFont(font);
//
//					// Đặt màu nền cho ô hợp nhất
//					style.setFillForegroundColor(new XSSFColor(java.awt.Color.WHITE, new DefaultIndexedColorMap()));
//					style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
//
//					// Áp dụng style cho ô đầu tiên của vùng hợp nhất
//					cell.setCellStyle(style);
//
//					// Áp dụng style cho toàn bộ vùng hợp nhất
//					for (int rowIndex = addressDTO.getFirstRow(); rowIndex <= addressDTO.getLastRow(); rowIndex++) {
//						XSSFRow mergedRow = targetSheet.getRow(rowIndex);
//						if (mergedRow == null) {
//							mergedRow = targetSheet.createRow(rowIndex);
//						}
//						for (int colIndex = addressDTO.getFirstCol(); colIndex <= addressDTO.getLastCol(); colIndex++) {
//							XSSFCell mergedCell = mergedRow.getCell(colIndex);
//							if (mergedCell == null) {
//								mergedCell = mergedRow.createCell(colIndex);
//							}
//							mergedCell.setCellStyle(style);
//						}
//					}
//				}
//			}
//		} catch (Exception e) {
//			log.error(e.getMessage(), e);
//		}
//		if (workbook == null) {
//			return;
//		}
//		try (FileOutputStream fos = new FileOutputStream(absoluteOutPath)) {
//			workbook.write(fos);
//			workbook.close();
//		} catch (IOException e) {
//			log.error(e.getMessage(), e);
//		}
//	}
//}
