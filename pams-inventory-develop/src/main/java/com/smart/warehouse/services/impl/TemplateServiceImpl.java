package com.smart.warehouse.services.impl;


import com.smart.client.utils.Const;
import com.smart.common.rest_client.RestClientUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.slf4j.MDC;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.client.utils.Utils;
import com.smart.common.approval_process.enums.ApprovalType;
import com.smart.common.enums.AttachmentType;
import com.smart.common.enums.Status;
import com.smart.common.rest_client.PamsContractClient;
import com.smart.common.utils.FileSevices;
import com.smart.common.utils.docx2Pdf.Docx2PdfService;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.receipt.data.entity.inv.InvAssignment;
import com.smart.receipt.data.entity.inv.InvAssignmentProduct;
import com.smart.receipt.data.repository.inv.InvAssignmentRepository;
import com.smart.receipt.service.inv.GoodsReceiptNoteFilterService;
import com.smart.receipt.service.inv.GoodsReceiptNoteService;
import com.smart.warehouse.entity.WhGoodsReceiptNoteDetailEntity;
import com.smart.warehouse.entity.WhGoodsReceiptNoteEntity;
import com.smart.warehouse.model.dto.*;
import com.smart.warehouse.model.request.AttachmentRequest;
import com.smart.warehouse.repository.GoodsReceiptNoteDetailRepository;
import com.smart.warehouse.repository.GoodsReceiptNoteRepository;
import com.smart.warehouse.services.TemplateService;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@Slf4j
@RequiredArgsConstructor
public class TemplateServiceImpl implements TemplateService {

    private final GoodsReceiptNoteRepository goodsReceiptNoteRepository;
    private final GoodsReceiptNoteDetailRepository goodsReceiptNoteDetailRepository;
    private final FileSevices fileSevices;
    private final GoodsReceiptNoteService goodsReceiptNoteService;
    private final GoodsReceiptNoteFilterService goodsReceiptNoteFilterService;
    private final InvAssignmentRepository invAssignmentRepository;
    private final Docx2PdfService docx2PdfService;     //huydq - SSV - 18/06 - begin
    private final PamsContractClient pamsContractClient;
    //huydq - SSV - 18/06 - begin
    @Override
    public Resource generateTemplates(Integer goodsReceiptNoteId) {
        try {
            WhGoodsReceiptNoteEntity grn = goodsReceiptNoteRepository.findById(goodsReceiptNoteId)
                    .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS));
            ExcelDTO excelDTO = getAssignmentIdsByGoodsReceiptNoteId(goodsReceiptNoteId);
            List<WordDTO> getQuantityDelivered = goodsReceiptNoteRepository.findQuantityDelivered(grn.getContractNo(), grn.getWarehouseId());
            List<InvAssignmentProduct> invAssignmentProducts = goodsReceiptNoteFilterService
                    .getInvAssignmentProduct(excelDTO.getAssignmentIds(), excelDTO.getDetailAssignmentId());
            ContractProductDTO contractProductDTO;
            try {
                contractProductDTO = RestClientUtils.getData(
                        pamsContractClient.getContractProduct(
                                Long.valueOf(grn.getContractId())));
                log.info("contractProductDTOList: {}" , contractProductDTO);
            } catch (Exception ex) {
                MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "pamsContractClient Error");
                log.error("ERROR get ContractProductDTO By IdContracts getContractProduct: {}", grn.getContractId());
                log.error("pamsContractClient Error: {}", ex.getMessage());
                throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS Contract: " +  ex.getMessage());
            }
            if (Objects.isNull(contractProductDTO)) {
                MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "pamsContractClient Error");
                log.error("ERROR get ContractProductDTO By IdContracts getContractProduct: {}", grn.getContractId());
                log.error("pamsContractClient Error: không lấy được thông tin từ hợp đồng");
                throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS Contract: không lấy được thông tin từ hợp đồng");
            }
            List<ListContractProductsDTO> contractProductsDTOList = contractProductDTO.getContractProducts();
            List<ListContractProductsDTO> mergedContractProducts = contractProductsDTOList.stream()
                    .collect(Collectors.groupingBy(
                            ListContractProductsDTO::getCommodityCode,
                            Collectors.collectingAndThen(
                                    Collectors.toList(),
                                    grouped -> {
                                        ListContractProductsDTO result = new ListContractProductsDTO();
                                        result.setCommodityCode(grouped.get(0).getCommodityCode());

                                        // Tính tổng quantity
                                        BigDecimal totalQuantity = grouped.stream()
                                                .map(ListContractProductsDTO::getQuantity)
                                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                                        result.setQuantity(totalQuantity);

                                        // Tính unitPriceWithoutVAT trung bình dựa trên trọng số quantity
                                        BigDecimal weightedPriceSum = grouped.stream()
                                                .map(dto -> dto.getUnitPriceWithoutVAT().multiply(dto.getQuantity()))
                                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                                        BigDecimal avgUnitPrice = totalQuantity.compareTo(BigDecimal.ZERO) > 0
                                                ? weightedPriceSum.divide(totalQuantity, 4, BigDecimal.ROUND_HALF_UP)
                                                : BigDecimal.ZERO;
                                        result.setUnitPriceWithoutVAT(avgUnitPrice);

                                        // Lấy createdDTG bất kỳ (lấy của phần tử đầu tiên)
                                        result.setCreatedDTG(grouped.get(0).getCreatedDTG());

                                        return result;
                                    }
                            )
                    ))
                    .values()
                    .stream()
                    .toList();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (ZipOutputStream zos = new ZipOutputStream(baos)) {

                // Tạo và thêm file Word
                byte[] acceptForm = generateWordForm(grn, invAssignmentProducts, excelDTO, getQuantityDelivered, mergedContractProducts);
                String wordFileName = "PHIẾU NGHIỆM THU HÀNG HÓA VÀ NHẬP KHO_" + grn.getCode() + ".docx";
                saveFile(wordFileName, "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        acceptForm, goodsReceiptNoteId, grn.getCode());
                addFileToZip(zos, wordFileName, acceptForm);

                byte[] pdfBytes;
                try (ByteArrayInputStream wordInputStream = new ByteArrayInputStream(acceptForm)) {
                    pdfBytes = docx2PdfService.convertToPdf(wordInputStream);
                }
                // Lưu file
                String fileNamePdf = "PHIẾU NGHIỆM THU HÀNG HÓA VÀ NHẬP KHO_" + grn.getCode() + ".pdf";
                saveFilePdf(fileNamePdf, GlobalConstant.CONNTENT_TYPE_PDF, pdfBytes, goodsReceiptNoteId, grn.getCode());
                addFileToZip(zos, fileNamePdf, pdfBytes);
                log.info("Hoàn thành xuất phôi thẻ ra PDF cho transferOrderId: {}", goodsReceiptNoteId);

            }

            return new ByteArrayResource(baos.toByteArray());
        } catch (Exception e) {
            log.error("Error generating templates for GRN {}: {}", goodsReceiptNoteId, e.getMessage());
            throw new ApplicationException(I18n.TEMPLATE_GENERATION_ERROR);
        }
    }
    //huydq - SSV - 18/06 - end
    public ExcelDTO getAssignmentIdsByGoodsReceiptNoteId(Integer goodsReceiptNoteId) {
        ExcelDTO excelDTO = new ExcelDTO();
        List<WhGoodsReceiptNoteDetailEntity> details = goodsReceiptNoteDetailRepository
                .findByGoodsReceiptNoteId(goodsReceiptNoteId);

        if (details.isEmpty()) {
            throw new RuntimeException("Không tìm thấy chi tiết phiếu nhập kho");
        }

        Integer detailAssignmentId = details.get(0).getAssignmentId();
        excelDTO.setDetailAssignmentId(detailAssignmentId);
        if (detailAssignmentId == null) {
            throw new RuntimeException("assignmentID trong chi tiết là null");
        }

        WhGoodsReceiptNoteEntity note = goodsReceiptNoteRepository.findByGoodsReceiptNoteIdAndDeleted(goodsReceiptNoteId, 0)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu nhập kho"));

        List<InvAssignment> assignments = invAssignmentRepository
                .findAllByAssignmentIdAndDeletedAndGoodsReceiptNoteCode(Long.valueOf(detailAssignmentId), GlobalConstant.NOT_DELETE, note.getCode());

        if (assignments.isEmpty()) {
            throw new RuntimeException("Không tìm thấy assignment");
        }

        Long assignmentId = assignments.get(0).getAssignmentId();
        Long[] assignmentIds = new Long[]{assignmentId};

        excelDTO.setAssignmentIds(assignmentIds);
        excelDTO.setContractNo(assignments.getFirst().getContractNo());
        excelDTO.setSignDtg(assignments.getFirst().getSignDtg());

        return excelDTO;
    }

    void saveFile(String fileName, String contentType, byte[] content, long refId, String code) {
        MultipartFile fileSave = new MockMultipartFile(fileName,
                fileName,
                contentType,
                content);
        AttachmentRequest request = AttachmentRequest.builder()
                .refId(refId)
                .type(AttachmentType.APPROVAL_DOCUMENT)
                .file(fileSave)
                .build();
        fileSevices.saveAttachment(code, null,
                (long) ApprovalType.WAREHOUSE.getRefType(),
                Status.SYSTEM_FILE, request);
    }
    private void saveFilePdf(String fileName, String contentType, byte[] content, long refId, String code) {
        MultipartFile fileSave = new MockMultipartFile(fileName,
                fileName,
                contentType,
                content);
        AttachmentRequest request = AttachmentRequest.builder()
                .refId(refId)
                .type(AttachmentType.APPROVAL_REQUIRED_DOCUMENT)
                .file(fileSave)
                .build();
        fileSevices.saveAttachment(code, null,
                (long) ApprovalType.TRANSFER_TRANSFER.getRefType(),
                Status.SYSTEM_FILE, request);
    }

    private void addFileToZip(ZipOutputStream zos, String fileName, byte[] content) throws IOException {
        ZipEntry entry = new ZipEntry(fileName);
        zos.putNextEntry(entry);
        zos.write(content);
        zos.closeEntry();
    }


    /*excel*/
    /*excel*/
    public byte[] generateRequestForm(WhGoodsReceiptNoteEntity grn, List<InvAssignmentProduct> invAssignmentProducts, ExcelDTO excelDTO) throws IOException {
        // Đọc file template từ resources
        String templatePath = "template/export/phieu_nhap_kho_va_hach_toan.xlsx";
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(templatePath)) {
            if (inputStream == null) {
                throw new IOException("Template file not found: " + templatePath);
            }

            // Tạo workbook từ template
            try (Workbook workbook = new XSSFWorkbook(inputStream)) {
                Sheet sheet = workbook.getSheetAt(0); // Sử dụng sheet đầu tiên

                // Style cho ô dữ liệu
                CellStyle tableCellStyle = workbook.createCellStyle();
                tableCellStyle.setBorderTop(BorderStyle.THIN);
                tableCellStyle.setBorderBottom(BorderStyle.THIN);
                tableCellStyle.setBorderLeft(BorderStyle.THIN);
                tableCellStyle.setBorderRight(BorderStyle.THIN);

                // Thay thế placeholder ngày tháng năm
                LocalDate currentDate = LocalDate.now();
                String day = String.valueOf(currentDate.getDayOfMonth());
                String month = String.valueOf(currentDate.getMonthValue());
                String year = String.valueOf(currentDate.getYear());

                replacePlaceholders(sheet, "{day}", day);
                replacePlaceholders(sheet, "{month}", month);
                replacePlaceholders(sheet, "{year}", year);

                // Log số lượng hàng dữ liệu đầu vào
                log.info("Số lượng hàng dữ liệu (invAssignmentProducts): {}", invAssignmentProducts.size());
                if (invAssignmentProducts.isEmpty()) {
                    log.warn("Danh sách invAssignmentProducts rỗng, không có dữ liệu để ghi vào Excel.");
                }

                // Bảng dữ liệu bắt đầu từ hàng 10 (hàng 8: "Bảng kê chứng từ kèm theo:", hàng 9: tiêu đề cột)
                int startRow = 10;
                int rowNum = startRow;
                int stt = 1;
                long totalAmountSum = 0;
                long quantityImportedSum = 0;

                DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

                // Ghi dữ liệu vào bảng
                for (InvAssignmentProduct product : invAssignmentProducts) {
                    // Log thông tin chi tiết của từng sản phẩm
                    log.info("Ghi hàng {}: CommodityCodeL2={}, CommodityNameL2={}, SupplierName={}, UnitPrice={}, TotalAmount={}, QuantityImported={}",
                            stt,
                            product.getCommodityCodeL2(),
                            product.getCommodityNameL2(),
                            product.getSupplierName(),
                            product.getUnitPrice(),
                            product.getTotalAmount(),
                            product.getQuantityImported());

                    Row row = sheet.getRow(rowNum) != null ? sheet.getRow(rowNum) : sheet.createRow(rowNum);
                    rowNum++;

                    // STT
                    setCellValue(row, 0, stt++, tableCellStyle);

                    // Số hợp đồng
                    setCellValue(row, 1, excelDTO.getContractNo() != null ? excelDTO.getContractNo() : "", tableCellStyle);

                    // Ngày tháng HĐ
                    setCellValue(row, 2, excelDTO.getSignDtg() != null ? excelDTO.getSignDtg().format(dateFormatter) : "", tableCellStyle);

                    // Nhà cung cấp
                    setCellValue(row, 3, product.getSupplierName() != null ? product.getSupplierName() : "", tableCellStyle);

                    // Mã hàng
                    setCellValue(row, 4, product.getCommodityCodeL2() != null ? product.getCommodityCodeL2() : "", tableCellStyle);

                    // Tên hàng hóa
                    setCellValue(row, 5, product.getCommodityNameL2() != null ? product.getCommodityNameL2() : "", tableCellStyle);

                    // Loại thẻ (để trống)
                    setCellValue(row, 6, "", tableCellStyle);

                    // ĐVT
                    setCellValue(row, 7, "Cái", tableCellStyle);

                    // SL hợp đồng (để trống)
                    setCellValue(row, 8, "", tableCellStyle);

                    // Đơn giá chưa thuế
                    BigDecimal unitPrice = product.getUnitPrice() != null ? product.getUnitPrice() : BigDecimal.ZERO;
                    setCellValue(row, 9, unitPrice.doubleValue(), tableCellStyle);

                    // Thành tiền HĐ
                    long totalAmount = product.getTotalAmount() != null ? product.getTotalAmount() : 0;
                    setCellValue(row, 10, totalAmount, tableCellStyle);
                    totalAmountSum += totalAmount;

                    // SL đã giao tới thời điểm hiện tại (để trống)
                    setCellValue(row, 11, "", tableCellStyle);

                    // SL nhập kho hạch toán lần này
                    long quantityImported = product.getQuantityImported() != null ? product.getQuantityImported() : 0;
                    setCellValue(row, 12, quantityImported, tableCellStyle);
                    quantityImportedSum += quantityImported;

                    // SL chưa giao (để trống)
                    setCellValue(row, 13, "", tableCellStyle);
                }

                // Log giá trị tổng
                log.info("Tổng Thành tiền HĐ: {}, Tổng SL nhập kho hạch toán: {}", totalAmountSum, quantityImportedSum);

                // Dòng tổng
                Row totalRow = sheet.getRow(rowNum) != null ? sheet.getRow(rowNum) : sheet.createRow(rowNum);
                setCellValue(totalRow, 0, "Tổng", tableCellStyle);
                for (int i = 1; i < 10; i++) {
                    setCellValue(totalRow, i, "", tableCellStyle);
                }
                setCellValue(totalRow, 10, totalAmountSum, tableCellStyle);
                setCellValue(totalRow, 11, "", tableCellStyle);
                setCellValue(totalRow, 12, quantityImportedSum, tableCellStyle);
                setCellValue(totalRow, 13, "", tableCellStyle);

                // Ghi chú hợp đồng
                String contractNote = String.format(
                        "Số hàng trên đạt đúng thiết kế, đủ số lượng như yêu cầu trong hợp đồng mua hàng số %s ký ngày %s giữa MB và Công ty %s và test/ đóng gói thành công.",
                        excelDTO.getContractNo() != null ? excelDTO.getContractNo() : "...",
                        excelDTO.getSignDtg() != null ? excelDTO.getSignDtg().format(dateFormatter) : "...",
                        invAssignmentProducts.isEmpty() || invAssignmentProducts.get(0).getSupplierName() == null ? "..." : invAssignmentProducts.get(0).getSupplierName()
                );
                log.info("Ghi chú hợp đồng: {}", contractNote);

// Tạo kiểu in nghiêng (italic) cho ghi chú hợp đồng
                CellStyle italicStyle = workbook.createCellStyle();
                Font italicFont = workbook.createFont();
                italicFont.setItalic(true);
                italicStyle.setFont(italicFont);

                Row noteRow = sheet.getRow(rowNum + 2) != null ? sheet.getRow(rowNum + 2) : sheet.createRow(rowNum + 2);
                setCellValue(noteRow, 0, contractNote, italicStyle);

// Thêm hàng cho "LẬP BẢNG", "PHÒNG NỀN TẢNG THẺ & MC", "BAN GIÁM ĐỐC"
                Row signatureRow = sheet.getRow(rowNum + 3) != null ? sheet.getRow(rowNum + 3) : sheet.createRow(rowNum + 3);

// Tạo kiểu in đậm (bold) và căn giữa với kích thước font lớn hơn
                CellStyle boldCenteredStyle = workbook.createCellStyle();
                Font boldFont = workbook.createFont();
                boldFont.setBold(true);
                boldFont.setFontHeightInPoints((short) 14); // Tăng kích thước font lên 14 (có thể thay đổi thành 12, 16, v.v.)
                boldCenteredStyle.setFont(boldFont);
                boldCenteredStyle.setAlignment(HorizontalAlignment.CENTER);

// Ghi các nhãn và hợp nhất 3 cột cho mỗi nhãn
// "LẬP BẢNG" chiếm cột 0-2
                setCellValue(signatureRow, 0, "LẬP BẢNG", boldCenteredStyle);
                sheet.addMergedRegion(new CellRangeAddress(signatureRow.getRowNum(), signatureRow.getRowNum(), 0, 2));

// "PHÒNG NỀN TẢNG THẺ & MC" chiếm cột 3-5
                setCellValue(signatureRow, 3, "PHÒNG NỀN TẢNG THẺ & MC", boldCenteredStyle);
                sheet.addMergedRegion(new CellRangeAddress(signatureRow.getRowNum(), signatureRow.getRowNum(), 3, 5));

// "BAN GIÁM ĐỐC" chiếm cột 6-8
                setCellValue(signatureRow, 6, "BAN GIÁM ĐỐC", boldCenteredStyle);
                sheet.addMergedRegion(new CellRangeAddress(signatureRow.getRowNum(), signatureRow.getRowNum(), 6, 8));

// Điều chỉnh kích thước cột
                adjustColumnWidths(sheet);

// Ghi workbook vào ByteArrayOutputStream
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                workbook.write(baos);
                log.info("Hoàn tất ghi dữ liệu vào Excel, kích thước file: {} bytes", baos.size());
                return baos.toByteArray();
            }
        }
    }
    // Hàm thay thế placeholder trong sheet
    private void replacePlaceholders(Sheet sheet, String placeholder, String value) {
        for (Row row : sheet) {
            for (Cell cell : row) {
                if (cell.getCellType() == CellType.STRING) {
                    String cellValue = cell.getStringCellValue();
                    if (cellValue.contains(placeholder)) {
                        cell.setCellValue(cellValue.replace(placeholder, value));
                    }
                }
            }
        }
    }

    // Hàm ghi giá trị vào ô với style
    private void setCellValue(Row row, int column, String value, CellStyle style) {
        Cell cell = row.getCell(column) != null ? row.getCell(column) : row.createCell(column);
        cell.setCellValue(value);
        if (style != null) {
            cell.setCellStyle(style);
        }
    }

    private void setCellValue(Row row, int column, double value, CellStyle style) {
        Cell cell = row.getCell(column) != null ? row.getCell(column) : row.createCell(column);
        cell.setCellValue(value);
        if (style != null) {
            cell.setCellStyle(style);
        }
    }

    private void setCellValue(Row row, int column, long value, CellStyle style) {
        Cell cell = row.getCell(column) != null ? row.getCell(column) : row.createCell(column);
        cell.setCellValue(value);
        if (style != null) {
            cell.setCellStyle(style);
        }
    }

    // Hàm điều chỉnh kích thước cột
    private void adjustColumnWidths(Sheet sheet) {
        // Đặt chiều rộng cột A (chứa logo) để không bị kéo dài
        sheet.setColumnWidth(0, 30 * 40); // Cột A, chứa logo, 30 ký tự

        // Đặt chiều rộng cho các cột khác
        sheet.setColumnWidth(1, 15 * 256); // Số hợp đồng
        sheet.setColumnWidth(2, 15 * 256); // Ngày tháng HĐ
        sheet.setColumnWidth(3, 20 * 256); // Nhà cung cấp
        sheet.setColumnWidth(4, 15 * 256); // Mã hàng
        sheet.setColumnWidth(5, 30 * 256); // Tên hàng hóa
        sheet.setColumnWidth(6, 20 * 256); // Loại thẻ
        sheet.setColumnWidth(7, 10 * 256); // ĐVT
        sheet.setColumnWidth(8, 15 * 256); // SL hợp đồng
        sheet.setColumnWidth(9, 20 * 256); // Đơn giá chưa thuế
        sheet.setColumnWidth(10, 20 * 256); // Thành tiền HĐ
        sheet.setColumnWidth(11, 20 * 256); // SL đã giao
        sheet.setColumnWidth(12, 20 * 256); // SL nhập kho
        sheet.setColumnWidth(13, 15 * 256); // SL chưa giao
    }
    //huydq - SSV - 04/06 - begin
    //word
    private void setCellAlignment(XWPFTableCell cell, ParagraphAlignment alignment) {
        for (XWPFParagraph paragraph : cell.getParagraphs()) {
            paragraph.setAlignment(alignment);
        }
    }
    public byte[] generateWordForm(WhGoodsReceiptNoteEntity grn, List<InvAssignmentProduct> invAssignmentProducts,
                                   ExcelDTO excelDTO, List<WordDTO> getQuantityDelivered,
                                   List<ListContractProductsDTO> contractProductsDTOList) throws IOException {
        String templatePath = "template/export/phieu_nhap_kho_va_hach_toan.docx";
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(templatePath)) {
            if (inputStream == null) {
                throw new IOException("Template file not found: " + templatePath);
            }
            Map<String, Long> quantityDeliveredMap = new HashMap<>();
            for (WordDTO wordDTO : getQuantityDelivered) {
                String commodityCodeL2 = wordDTO.getCommodityCodeL2() != null ? wordDTO.getCommodityCodeL2() : "";
                BigDecimal unitPrice = wordDTO.getUnitPrice() != null ? wordDTO.getUnitPrice() : BigDecimal.ZERO;
                // Tạo khóa duy nhất bằng cách kết hợp commodityCodeL2 và unitPrice
                String key = commodityCodeL2 + "#" + unitPrice.toString();
                quantityDeliveredMap.put(key, wordDTO.getQuantityDelivered());
            }
            Map<String, BigDecimal[]> contractProductMap = new HashMap<>();
            for (ListContractProductsDTO product : contractProductsDTOList) {
                String commodityCode = product.getCommodityCode() != null ? product.getCommodityCode() : "";
                BigDecimal unitPriceWithoutVAT = product.getUnitPriceWithoutVAT() != null ? product.getUnitPriceWithoutVAT() : BigDecimal.ZERO;
                BigDecimal quantity = product.getQuantity() != null ? product.getQuantity() : BigDecimal.ZERO;
                BigDecimal totalAmount = quantity.multiply(unitPriceWithoutVAT);

                String key = commodityCode + "#" + unitPriceWithoutVAT.toString();
                contractProductMap.put(key, new BigDecimal[]{quantity, totalAmount});
            }

            try (XWPFDocument document = new XWPFDocument(inputStream)) {
                // Thay thế placeholder ngày tháng năm và tên người dùng
                LocalDate currentDate = LocalDate.now();
                String day = String.valueOf(currentDate.getDayOfMonth());
                String month = String.valueOf(currentDate.getMonthValue());
                String year = String.valueOf(currentDate.getYear());

                replacePlaceholdersInDocument(document, "{day}", day);
                replacePlaceholdersInDocument(document, "{month}", month);
                replacePlaceholdersInDocument(document, "{year}", year);
                replacePlaceholdersInDocument(document, "{user}", Utils.getCurrentUserName());
                log.info("Utils.getUserName(): {}", Utils.getCurrentUserName());

                // Log số lượng hàng dữ liệu đầu vào
                log.info("Số lượng hàng dữ liệu (invAssignmentProducts): {}", invAssignmentProducts.size());
                if (invAssignmentProducts.isEmpty()) {
                    log.warn("Danh sách invAssignmentProducts rỗng, không có dữ liệu để ghi vào Word.");
                }
                String contractNo = excelDTO.getContractNo() == null  ? "" : excelDTO.getContractNo();
                String supplierName = invAssignmentProducts.getFirst().getSupplierName() == null ? "" : invAssignmentProducts.getFirst().getSupplierName();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
                String signDtg = contractProductsDTOList.get(0).getCreatedDTG() == null
                        ? ""
                        : contractProductsDTOList.get(0).getCreatedDTG().format(formatter);
                XWPFTable table1 = document.getTables().get(1);
                XWPFTableRow row1 = table1.getRow(0);
                setTableCellValue(row1.getCell(2), contractNo);
                XWPFTableRow row2 = table1.getRow(1);
                setTableCellValue(row2.getCell(2), signDtg);
                XWPFTableRow row3 = table1.getRow(2);
                setTableCellValue(row3.getCell(2), supplierName);

                // Tìm bảng thứ ba trong tài liệu
                XWPFTable table = document.getTables().get(2);
                int expectedColumns = 11;
                XWPFTableRow headerRow = table.getRow(0);
                if (headerRow == null || headerRow.getTableCells().size() < expectedColumns) {
                    throw new IOException("Bảng trong template Word không đủ " + expectedColumns + " cột, chỉ có: " + (headerRow == null ? 0 : headerRow.getTableCells().size()));
                }

                // Xóa các hàng dữ liệu mẫu (giữ lại hàng tiêu đề)
                while (table.getRows().size() > 1) {
                    table.removeRow(1);
                }


                // Tạo kiểu chữ in đậm và căn giữa
                XWPFParagraph tempPara = document.createParagraph();
                XWPFRun tempRun = tempPara.createRun();
                tempRun.setBold(true);
                tempRun.setFontSize(12);
                tempRun.setFontFamily("Times New Roman");
                // Thêm dữ liệu vào bảng
                int stt = 1;
                long totalAmountSum = 0;
                long quantityImportedSum = 0;
                try {
                    for (InvAssignmentProduct product : invAssignmentProducts) {
                        XWPFTableRow row = table.createRow();
                        while (row.getTableCells().size() < expectedColumns) {
                            row.createCell();
                        }

                        setTableCellValue(row.getCell(0), String.valueOf(stt++));
                        setCellAlignment(row.getCell(0), ParagraphAlignment.CENTER);

                        setTableCellValue(row.getCell(1), product.getCommodityCodeL2() != null ? product.getCommodityCodeL2() : "");
                        setCellAlignment(row.getCell(1), ParagraphAlignment.LEFT);

                        setTableCellValue(row.getCell(2), product.getCommodityNameL2() != null ? product.getCommodityNameL2() : "");
                        setCellAlignment(row.getCell(2), ParagraphAlignment.LEFT);

                        setTableCellValue(row.getCell(3), "Cái");
                        setCellAlignment(row.getCell(3), ParagraphAlignment.LEFT);

                        BigDecimal unitPrice = product.getUnitPrice() != null ? product.getUnitPrice() : BigDecimal.ZERO;
                        setTableCellValue(row.getCell(4), formatBigDecimal(unitPrice));
                        setCellAlignment(row.getCell(4), ParagraphAlignment.RIGHT);

                        String key = product.getCommodityCodeL2() != null ? product.getCommodityCodeL2() : "";
                        String mapKey = key + "#" + unitPrice.toString();

                        BigDecimal[] quantityAndAmount = contractProductMap.getOrDefault(mapKey, new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});

                        BigDecimal quantityFromContract = quantityAndAmount[0];
                        long quantityLong = quantityFromContract != null ? quantityFromContract.longValue() : 0L;
                        BigDecimal totalAmountFromContract = quantityAndAmount[1];

                        setTableCellValue(row.getCell(5), formatBigDecimal(quantityFromContract));
                        setCellAlignment(row.getCell(5), ParagraphAlignment.RIGHT);

                        setTableCellValue(row.getCell(6), formatBigDecimal(totalAmountFromContract));
                        setCellAlignment(row.getCell(6), ParagraphAlignment.RIGHT);

                        Long quantityDelivered = quantityDeliveredMap.getOrDefault(mapKey, 0L);
                        setTableCellValue(row.getCell(7), String.valueOf(quantityDelivered));
                        setCellAlignment(row.getCell(7), ParagraphAlignment.RIGHT);

                        long quantityImported = product.getQuantityImported() != null ? product.getQuantityImported() : 0;
                        setTableCellValue(row.getCell(8), formatBigDecimal(BigDecimal.valueOf(quantityImported)));
                        setCellAlignment(row.getCell(8), ParagraphAlignment.RIGHT);
                        quantityImportedSum += quantityImported;

                        long totalAmount = product.getTotalAmount() != null ? product.getTotalAmount() : 0;
                        setTableCellValue(row.getCell(9), formatBigDecimal(BigDecimal.valueOf(totalAmount)));
                        setCellAlignment(row.getCell(9), ParagraphAlignment.RIGHT);
                        totalAmountSum += totalAmount;

                        long result = quantityLong - quantityDelivered - quantityImported ;
                        setTableCellValue(row.getCell(10), formatBigDecimal(BigDecimal.valueOf(result)));
                        setCellAlignment(row.getCell(10), ParagraphAlignment.RIGHT);
                    }

// Thêm hàng tổng
                    XWPFTableRow totalRow = table.createRow();
                    while (totalRow.getTableCells().size() < expectedColumns) {
                        totalRow.createCell();
                    }

                    setTableCellValue(totalRow.getCell(0), "Tổng");
                    setCellAlignment(totalRow.getCell(0), ParagraphAlignment.CENTER);

                    for (int i = 1; i < 8; i++) {
                        setTableCellValue(totalRow.getCell(i), "");
                        setCellAlignment(totalRow.getCell(i), ParagraphAlignment.CENTER);
                    }

                    setTableCellValue(totalRow.getCell(8), formatBigDecimal(BigDecimal.valueOf(quantityImportedSum)));
                    setCellAlignment(totalRow.getCell(8), ParagraphAlignment.RIGHT);

                    setTableCellValue(totalRow.getCell(9), formatBigDecimal(BigDecimal.valueOf(totalAmountSum)));
                    setCellAlignment(totalRow.getCell(9), ParagraphAlignment.RIGHT);

                    setTableCellValue(totalRow.getCell(10), "");
                    setCellAlignment(totalRow.getCell(10), ParagraphAlignment.CENTER);

                    // In đậm toàn bộ hàng tổng
                    for (XWPFTableCell cell : totalRow.getTableCells()) {
                        for (XWPFParagraph p : cell.getParagraphs()) {
                            for (XWPFRun run : p.getRuns()) {
                                run.setBold(true);
                            }
                        }
                    }
                    /// Kéo xuống 3 dòng
                    for (int i = 0; i < 3; i++) {
                        document.createParagraph();
                    }
                    // Thêm phần chữ ký
                    XWPFTable signatureTable = document.createTable(9, 2);

                    // căn giữa bảng
                    signatureTable.setWidth("100%");
                    signatureTable.setInsideHBorder(XWPFTable.XWPFBorderType.NONE, 0, 0, "FFFFFF");
                    signatureTable.setInsideVBorder(XWPFTable.XWPFBorderType.NONE, 0, 0, "FFFFFF");
                    signatureTable.setTopBorder(XWPFTable.XWPFBorderType.NONE, 0, 0, "FFFFFF");
                    signatureTable.setBottomBorder(XWPFTable.XWPFBorderType.NONE, 0, 0, "FFFFFF");
                    signatureTable.setLeftBorder(XWPFTable.XWPFBorderType.NONE, 0, 0, "FFFFFF");
                    signatureTable.setRightBorder(XWPFTable.XWPFBorderType.NONE, 0, 0, "FFFFFF");
                    // Cột trái
                    XWPFParagraph p1 = signatureTable.getRow(0).getCell(0).getParagraphs().get(0);
                    p1.setAlignment(ParagraphAlignment.CENTER);
                    XWPFRun r1 = p1.createRun();
                    r1.setBold(true);
                    r1.setFontSize(14);
                    r1.setFontFamily("Times New Roman");
                    r1.setText("LẬP BẢNG");

                    // Cột phải
                    XWPFParagraph p2 = signatureTable.getRow(0).getCell(1).getParagraphs().get(0);
                    p2.setAlignment(ParagraphAlignment.CENTER);
                    XWPFRun r2 = p2.createRun();
                    r2.setBold(true);
                    r2.setFontSize(14);
                    r2.setFontFamily("Times New Roman");
                    r2.setText("TRUNG TÂM DV VẬN HÀNH SỐ & THẺ");
                    // Thêm phần tên dưới chữ ký
                    // Cột trái
                    XWPFParagraph p3 = signatureTable.getRow(8).getCell(0).getParagraphs().get(0);
                    p3.setAlignment(ParagraphAlignment.CENTER);
                    XWPFRun r3 = p3.createRun();
                    r3.setBold(true);
                    r3.setFontSize(14);
                    r3.setFontFamily("Times New Roman");
                    r3.setText(Strings.isNotBlank(grn.getCreateTableUser())
                            ? grn.getCreateTableUser()
                            : "");

                    // Cột phải
                    XWPFParagraph p4 = signatureTable.getRow(8).getCell(1).getParagraphs().get(0);
                    p4.setAlignment(ParagraphAlignment.CENTER);
                    XWPFRun r4 = p4.createRun();
                    r4.setBold(true);
                    r4.setFontSize(14);
                    r4.setFontFamily("Times New Roman");
                    r4.setText(Strings.isNotBlank(grn.getDigitalOperationCardServiceCenterUser())
                            ? grn.getDigitalOperationCardServiceCenterUser()
                            : "");
//                    XWPFParagraph signatureParagraph = document.createParagraph();
//                    signatureParagraph.setAlignment(ParagraphAlignment.CENTER);
//                    XWPFRun signatureRun1 = signatureParagraph.createRun();
//                    signatureRun1.setBold(true);
//                    signatureRun1.setFontSize(14);
//                    signatureRun1.setText("LẬP BẢNG               ");
//                    signatureRun1.setFontFamily("Times New Roman");
//                    signatureRun1.addTab();
//                    signatureRun1.addTab();
//                    XWPFRun signatureRun2 = signatureParagraph.createRun();
//                    signatureRun2.setBold(true);
//                    signatureRun2.setFontSize(14);
//                    signatureRun2.setText("  TRUNG TÂM DV VẬN HÀNH SỐ & THẺ");
//                    signatureRun2.setFontFamily("Times New Roman");
//                    // Thêm phần tên dưới chữ ký
//                    XWPFParagraph signatureParagraphName = document.createParagraph();
//                    signatureParagraphName.setAlignment(ParagraphAlignment.CENTER);
//                    XWPFRun signatureRunName1 = signatureParagraphName.createRun();
//                    signatureRunName1.setBold(true);
//                    signatureRunName1.setFontSize(14);
//                    signatureRunName1.setText((Strings.isNotBlank(grn.getCreateTableUser())
//                            ?grn.getCreateTableUser():"")
//                            +"               ");
//                    signatureRunName1.setFontFamily("Times New Roman");
//                    signatureRunName1.addTab();
//                    signatureRunName1.addTab();
//                    XWPFRun signatureRunName2 = signatureParagraphName.createRun();
//                    signatureRunName2.setBold(true);
//                    signatureRunName2.setFontSize(14);
//                    signatureRunName2.setText("   "
//                    +(Strings.isNotBlank(grn.getDigitalOperationCardServiceCenterUser())
//                            ?grn.getDigitalOperationCardServiceCenterUser():""));
//                    signatureRunName2.setFontFamily("Times New Roman");
                } catch (Exception e) {
                    log.error("Error populating Word table for GRN {}: {}", grn.getGoodsReceiptNoteId(), e.getMessage(), e);
                    throw new IOException("Lỗi khi điền dữ liệu vào bảng Word: " + e.getMessage(), e);
                }

                // Ghi tài liệu vào ByteArrayOutputStream
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                document.write(baos);
                log.info("Hoàn tất ghi dữ liệu vào Word, kích thước file: {} bytes", baos.size());
                return baos.toByteArray();
            }
        }
    }
    //huydq - SSV - 04/06 - end
    private String formatBigDecimal(BigDecimal number) {
        if (number == null) return "0";
        DecimalFormat df = number.stripTrailingZeros().scale() <= 0
                ? new DecimalFormat("#,###")
                : new DecimalFormat("#,##0.00");
        return df.format(number);
    }


    // Hàm thay thế placeholder trong tài liệu Word
    private void replacePlaceholdersInDocument(XWPFDocument document, String placeholder, String replacement) {
        for (XWPFParagraph paragraph : document.getParagraphs()) {
            for (XWPFRun run : paragraph.getRuns()) {
                String text = run.getText(0);
                if (text != null && text.contains(placeholder)) {
                    text = text.replace(placeholder, replacement);
                    run.setText(text, 0);  // Chỉ thay nội dung, không thay run
                }
            }
        }

        // Lặp qua các bảng nếu có placeholder trong bảng
        for (XWPFTable table : document.getTables()) {
            for (XWPFTableRow row : table.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    for (XWPFParagraph paragraph : cell.getParagraphs()) {
                        for (XWPFRun run : paragraph.getRuns()) {
                            String text = run.getText(0);
                            if (text != null && text.contains(placeholder)) {
                                text = text.replace(placeholder, replacement);
                                run.setText(text, 0);
                            }
                        }
                    }
                }
            }
        }
    }

    private void replacePlaceholderInParagraph(XWPFParagraph paragraph, String placeholder, String value) {
        List<XWPFRun> runs = paragraph.getRuns();
        if (runs == null || runs.isEmpty()) return;

        // Nối tất cả run thành 1 string
        StringBuilder paragraphText = new StringBuilder();
        for (XWPFRun run : runs) {
            String text = run.getText(0);
            if (text != null) {
                paragraphText.append(text);
            }
        }
        String fullText = paragraphText.toString();

        if (fullText.contains(placeholder)) {
            // Thay thế placeholder
            String replacedText = fullText.replace(placeholder, value);

            // Xóa tất cả run hiện có
            int runCount = runs.size();
            for (int i = runCount - 1; i >= 0; i--) {
                paragraph.removeRun(i);
            }

            // Tạo 1 run mới với text đã thay thế
            XWPFRun newRun = paragraph.createRun();
            newRun.setText(replacedText);
        }
    }


    // Hàm đặt giá trị cho ô trong bảng Word
    private void setTableCellValue(XWPFTableCell cell, String value) {
        if (cell == null) {
            throw new IllegalStateException("Ô trong bảng Word là null");
        }
        XWPFParagraph paragraph = cell.getParagraphs().isEmpty() ? cell.addParagraph() : cell.getParagraphs().get(0);
        XWPFRun run = paragraph.getRuns().isEmpty() ? paragraph.createRun() : paragraph.getRuns().get(0);
        run.setText(value, 0);
    }
}
