package com.smart.transfer.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.XSSFRichTextString;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.transfer.model.dto.InvTransferDetailDTO;
import com.smart.transfer.model.dto.InvTransferOrderDTO;
import com.smart.transfer.repository.TransferTransferDetailRepository;
import com.smart.transfer.repository.TransferTransferOrderRepository;
import com.smart.transfer.service.InvTransferOrderService;
import com.smart.transfer.service.TemplateService;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@Slf4j
@RequiredArgsConstructor
public class ExportTransferService implements TemplateService {

    private final TransferTransferOrderRepository transferOrderRepository;
    private final TransferTransferDetailRepository transferDetailRepository;
    private final InvTransferOrderService invTransferOrderService;

    private static final String TEMPLATE_PATH = "template/";
    private static final String ACCEPTANCE_FORM_OUTPUT = "De nghi cap phoi the.docx";
    private static final String BIEN_BAN_PHAN_PHOI = "Bien_ban_phan_phoi_in_phan_tan.xlsx";
    private static final String PHIEU_IN_GUI_VAT_TU = "Phieu_in_gui_vat_tu.xlsx";
    private static final String PHIEU_GIAO_CHUYEN_VAT_TU = "Phieu_giao_phoi_vat_tu_in_the.xlsx";

    //    private static final String REQUEST_FORM_OUTPUT = "Biên bản đề nghị hạch toán treo kho.xlsx";

    //done
    @Override
    public byte[] exportDocTransferDetail(Integer transferOrderId) {
        try {
            // Lấy chi tiết đơn chuyển hàng
            InvTransferOrderDTO details = invTransferOrderService.findById(transferOrderId);
            log.debug("Detail: code={}, organizationName={}", details.getCode(), details.getOrganizationName());

            // Tạo file DOCX và ghi vào ByteArrayOutputStream
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] acceptanceForm = generateAcceptanceDOCX(details);
            baos.write(acceptanceForm);

            return baos.toByteArray();
        } catch (Exception e) {
            log.error("Error generating templates for GRN {}: {}", transferOrderId, e.getMessage());
            throw new ApplicationException(I18n.TEMPLATE_GENERATION_ERROR);
        }
    }

    @Override
    public Resource generateZipReceptionListFile1(Integer transferOrderId) {
        try {
            // Lấy chi tiết đơn chuyển hàng
            InvTransferOrderDTO details = invTransferOrderService.findById(transferOrderId);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (ZipOutputStream zos = new ZipOutputStream(baos)) {
                byte[] acceptanceForm1 = generateZipReceptionListFile1(details);
                addFileToZip(zos, BIEN_BAN_PHAN_PHOI, acceptanceForm1);
                byte[] acceptanceForm2 = generateZipReceptionListFile2(details);
                addFileToZip(zos, PHIEU_IN_GUI_VAT_TU, acceptanceForm2);
                byte[] acceptanceForm3 = generateZipReceptionListFile3(details);
                addFileToZip(zos, PHIEU_GIAO_CHUYEN_VAT_TU, acceptanceForm3);
            }

//            return baos.toByteArray();
            return new ByteArrayResource(baos.toByteArray());
        } catch (Exception e) {
            log.error("Error generating templates for GRN {}: {}", transferOrderId, e.getMessage());
            throw new ApplicationException(I18n.TEMPLATE_GENERATION_ERROR);
        }
    }

    private void addFileToZip(ZipOutputStream zos, String fileName, byte[] content) throws IOException {
        ZipEntry entry = new ZipEntry(fileName);
        zos.putNextEntry(entry);
        zos.write(content);
        zos.closeEntry();
    }

    public byte[] generateAcceptanceDOCX(InvTransferOrderDTO details) {
        try (XWPFDocument doc = new XWPFDocument()) {
            if (details == null) {
                throw new ApplicationException(I18n.RECORD_NOT_EXITS);
            }
            addDocumentHeader(doc, details);
            addDocumentInfo(doc, details);
            addTitle(doc);
            addMainContent(doc, details);
            createDataTable(doc, details);
            addFooterAndSignatures(doc);

            return getDocumentBytes(doc);
        } catch (Exception e) {
            log.error("Lỗi khi tạo form nghiệm thu: {}", e.getMessage());
            throw new ApplicationException(I18n.TEMPLATE_GENERATION_ERROR);
        }
    }
//done
    private void addDocumentHeader(XWPFDocument doc, InvTransferOrderDTO details) {
        XWPFTable table = doc.createTable(1, 2);
        table.getCTTbl().getTblPr().unsetTblBorders();

        table.setWidth("150%");
        CTTblWidth width = table.getCTTbl().addNewTblPr().addNewTblW();
        width.setType(STTblWidth.DXA);
        width.setW(BigInteger.valueOf(9000));

        XWPFTableRow row = table.getRow(0);
        XWPFTableCell logoCell = row.getCell(0);
        XWPFTableCell textCell = row.getCell(1);

        logoCell.setWidth("50%");
        textCell.setWidth("100%");

        try {
            XWPFParagraph logoPara;
            if (logoCell.getParagraphs().isEmpty()) {
                logoPara = logoCell.addParagraph();
            } else {
                logoPara = logoCell.getParagraphs().get(0);
            }

            Resource resource = new ClassPathResource(TEMPLATE_PATH + "mb.png");
            if (resource.exists()) {
                XWPFRun logoRun = logoPara.createRun();
                logoRun.addPicture(
                        resource.getInputStream(),
                        Document.PICTURE_TYPE_PNG,
                        "mb.png",
                        Units.toEMU(50),
                        Units.toEMU(50)
                );
            }
        } catch (Exception e) {
            log.error("Error adding logo: {}", e.getMessage());
        }

        // Add header text
        String[] headerLines = {
                "Mẫu biểu: HD.VHT.MAYINTHE.01",
                "HUB VẬN HÀNH – CN HỒ CHÍ MINH",
                details.getOrganizationName(),
                "18B, Cộng Hòa, Phường 14, Quận Tân Bình",
                "Điện thoại:  028.3811.8090  –  Fax: 028.3811.8091"
        };

        for (int i = 0; i < headerLines.length; i++) {
            XWPFParagraph para;
            if (i == 0 && !textCell.getParagraphs().isEmpty()) {
                para = textCell.getParagraphs().getFirst();
            } else {
                para = textCell.addParagraph();
            }

            para.setAlignment(ParagraphAlignment.CENTER);
            para.setSpacingAfter(200);

            XWPFRun run = para.createRun();
            run.setText(headerLines[i]);
            run.setBold(i < 2);
            run.setFontFamily("Times New Roman");
            run.setFontSize(12);
        }

        XWPFParagraph spacer = doc.createParagraph();
        spacer.setSpacingAfter(200);
    }

    //done
    private void addDocumentInfo(XWPFDocument doc, InvTransferOrderDTO details) {
        XWPFParagraph datePara = doc.createParagraph();
        datePara.setAlignment(ParagraphAlignment.RIGHT);
        XWPFRun dateRun = datePara.createRun();
        LocalDate now = LocalDate.now();
        dateRun.setText(String.format("TP.HCM, Ngày %02d tháng %02d năm %d",
                now.getDayOfMonth(), now.getMonthValue(), now.getYear()));
        dateRun.setItalic(true);
        dateRun.setFontFamily("Times New Roman");

        XWPFParagraph docNumPara = doc.createParagraph();
        docNumPara.setAlignment(ParagraphAlignment.LEFT);
        XWPFRun docNumRun = docNumPara.createRun();
        String code = details.getCode();
        docNumRun.setText("Số: / " + code);
        docNumRun.setBold(true);

        docNumRun.setFontFamily("Times New Roman");
    }


    private void addTitle(XWPFDocument doc) {
        // ĐỀ NGHỊ - căn giữa
        XWPFParagraph titlePara = doc.createParagraph();
        titlePara.setAlignment(ParagraphAlignment.CENTER);
        titlePara.setSpacingBefore(300);
        titlePara.setSpacingAfter(200);

        XWPFRun titleRun = titlePara.createRun();
        titleRun.setText("ĐỀ NGHỊ");
        titleRun.setBold(true);
        titleRun.setFontFamily("Times New Roman");
        titleRun.setFontSize(14);

        // V/v: Cấp phôi thẻ và vật tư - căn trái
        XWPFParagraph subjectPara = doc.createParagraph();
        subjectPara.setAlignment(ParagraphAlignment.CENTER);
        subjectPara.setSpacingAfter(100);

        XWPFRun subjectRun = subjectPara.createRun();
        subjectRun.setText("V/v: Cấp phôi thẻ và vật tư");
        subjectRun.setBold(true);
        subjectRun.setItalic(true);
        subjectRun.setFontFamily("Times New Roman");
        subjectRun.setFontSize(12);
        // Kính gửi: Trung tâm Dịch vụ Vận hành Số & Thẻ - căn trái
        XWPFParagraph receiverPara = doc.createParagraph();
        receiverPara.setAlignment(ParagraphAlignment.CENTER);
        receiverPara.setSpacingAfter(300);

        XWPFRun receiverRun = receiverPara.createRun();
        receiverRun.setText("Kính gửi: Trung tâm Dịch vụ Vận hành Số & Thẻ");
        receiverRun.setItalic(true);
        receiverRun.setFontFamily("Times New Roman");
        receiverRun.setFontSize(12);
    }


    private void addMainContent(XWPFDocument doc, InvTransferOrderDTO details) {
        XWPFParagraph para = doc.createParagraph();
        XWPFRun run = para.createRun();
        run.setText("Hub Vận hành – CN Hồ Chí Minh " + details.getOrganizationName() +
                    " kính đề nghị Trung tâm Dịch vụ Vận hành Số & Thẻ cung cấp phôi thẻ trắng và vật tư phục vụ hoạt động in thẻ như sau:");
        run.setFontFamily("Times New Roman");
    }

    private void addSignatures(XWPFDocument doc) {
        // Dòng "NGƯỜI ĐỀ NGHỊ" và "NGƯỜI PHÊ DUYỆT"
        XWPFParagraph signPara = doc.createParagraph();
        signPara.setAlignment(ParagraphAlignment.CENTER);

        XWPFRun leftRun = signPara.createRun();
        leftRun.setText("NGƯỜI ĐỀ NGHỊ");
        leftRun.setBold(true);
        leftRun.setFontFamily("Times New Roman");
        leftRun.setFontSize(12);

        for (int i = 0; i < 7; i++) {
            leftRun.addTab(); // Thêm tab để căn khoảng cách giữa các cột
        }

        XWPFRun rightRun = signPara.createRun();
        rightRun.setText("NGƯỜI PHÊ DUYỆT");
        rightRun.setBold(true);
        rightRun.setFontFamily("Times New Roman");
        rightRun.setFontSize(12);

        // Dòng ghi chú "(Ký, ghi rõ họ tên)"
        XWPFParagraph notePara = doc.createParagraph();
        notePara.setAlignment(ParagraphAlignment.CENTER);

        XWPFRun noteLeftRun = notePara.createRun();
        noteLeftRun.setText("(Ký, ghi rõ họ tên)");
        noteLeftRun.setItalic(true);
        noteLeftRun.setFontFamily("Times New Roman");
        noteLeftRun.setFontSize(11);

        for (int i = 0; i < 7; i++) {
            noteLeftRun.addTab();
        }

        XWPFRun noteRightRun = notePara.createRun();
        noteRightRun.setText("(Ký, ghi rõ họ tên và đóng dấu)");
        noteRightRun.setItalic(true);
        noteRightRun.setFontFamily("Times New Roman");
        noteRightRun.setFontSize(11);

        // Paragraph 5: Khoảng trắng trước chữ ký
        XWPFParagraph spacePara = doc.createParagraph();
        spacePara.setSpacingBefore(500);
        spacePara.createRun().addBreak();
    }

    // Hàm cập nhật createDataTable
    private void createDataTable(XWPFDocument doc, InvTransferOrderDTO details) {
        log.debug("Creating table for {} details", details.getInvTransferDetails().size());
        try {
            // Tạo bảng mới
            XWPFTable table = doc.createTable();
            if (table == null) {
                throw new ApplicationException(I18n.TEMPLATE_GENERATION_ERROR);
            }

            // Thiết lập chiều rộng bảng
            setTableWidth(table);

            // Tạo hàng tiêu đề
            XWPFTableRow headerRow = table.getRow(0);
            if (headerRow == null) {
                headerRow = table.createRow();
            }

            // Định nghĩa tiêu đề các cột
            String[] headers = {"TT", "Loại vật tư", "Tên sản phẩm", "ĐVT", "Số lượng", "Note"};
            styleHeaderRow(headerRow, headers);

            log.debug("Header row created with {} cells", headerRow.getTableCells().size());

            // Điền dữ liệu vào các dòng dữ liệu (ngoại trừ cột "Ghi chú" có thể để trống)
            int totalQty = fillDataRows(table, details.getInvTransferDetails());
            log.debug("Filled {} data rows with total quantity {}", details.getInvTransferDetails().size(), totalQty);

            // Tạo dòng tổng kết (tổng số lượng hoặc các thông tin khác)
            XWPFTableRow totalRow = table.createRow();
            if (totalRow == null) {
                log.error("Failed to create total row");
                throw new ApplicationException(I18n.TEMPLATE_GENERATION_ERROR);
            }

            log.debug("Total row added successfully");

            // Thêm phần chữ ký sau bảng
            addSignatures(doc);

        } catch (Exception e) {
            log.error("Error creating data table: {}", e.getMessage(), e);
            throw new ApplicationException(I18n.TEMPLATE_GENERATION_ERROR);
        }
    }


    private void styleHeaderRow(XWPFTableRow row, String[] headers) {
        while (row.getTableCells().size() < headers.length) {
            row.createCell();  // Tạo thêm ô mới nếu thiếu
        }
        for (int i = 0; i < headers.length; i++) {
            XWPFTableCell cell = row.getCell(i);

            if (cell.getParagraphs().isEmpty()) {
                cell.addParagraph();  // Thêm đoạn văn nếu chưa có
            }
            XWPFParagraph p = cell.getParagraphs().getFirst();

            // Xóa tất cả các Run (nếu có) để thêm lại nội dung mới
            for (XWPFRun r : p.getRuns()) {
                p.removeRun(0);
            }
            XWPFRun run = p.createRun();
            run.setText(headers[i]);  // Gán tên cột
            run.setBold(true);  // In đậm tên cột
            run.setFontSize(11);  // Kích thước font chữ
            run.setFontFamily("Times New Roman");  // Font chữ

            p.setAlignment(ParagraphAlignment.CENTER);  // Căn giữa
            cell.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);  // Căn theo chiều dọc
            setCellBorders(cell);  // Đặt viền cho ô
            setCellBackgroundColor(cell, "D9D9D9");  // Đặt màu nền cho ô
            setCellWidth(cell, getColumnWidth(i));  // Đặt chiều rộng ô
        }
    }


    private void setCellContent(XWPFTableCell cell, String text, ParagraphAlignment alignment) {
        // Xóa các đoạn văn nếu có thêm hơn 1 đoạn văn trong cell
        while (cell.getParagraphs().size() > 1) {
            cell.removeParagraph(1);
        }

        // Lấy đoạn văn đầu tiên hoặc tạo đoạn văn mới
        XWPFParagraph p = cell.getParagraphs().isEmpty() ? cell.addParagraph() : cell.getParagraphs().getFirst();

        // Xóa các "runs" cũ trong đoạn văn
        while (!p.getRuns().isEmpty()) {
            p.removeRun(0);
        }

        // Thiết lập căn chỉnh và nội dung văn bản
        p.setAlignment(alignment);
        XWPFRun run = p.createRun();
        run.setText(text != null ? text : "");  // Nếu text null thì để trống
        run.setFontFamily("Times New Roman");
        run.setFontSize(11);

        // Căn chỉnh theo chiều dọc của ô
        cell.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);
        setCellBorders(cell);  // Giả sử hàm setCellBorders sẽ thiết lập viền cho ô
    }

    private int fillDataRows(XWPFTable table, List<InvTransferDetailDTO> details) {
        int totalQty = 0;  // Cập nhật tổng số lượng
        try {
            for (int i = 0; i < details.size(); i++) {
                InvTransferDetailDTO detail = details.get(i);

                // Tạo hàng mới trong bảng
                XWPFTableRow row = table.createRow();
                if (row == null) {
                    log.error("Failed to create row {}", i);
                    continue;
                }

                // Đảm bảo tạo đủ 6 ô trong mỗi hàng
                while (row.getTableCells().size() < 6) {
                    row.createCell();
                }

                // Thiết lập giá trị cho các ô trong hàng
                String commodityName = String.join(" ",
                        detail.getCommodityTypeCategoryParentName() != null ? detail.getCommodityTypeCategoryParentName() : "").trim();

                setCellContent(row.getCell(0), String.valueOf(i + 1), ParagraphAlignment.CENTER);  // Số thứ tự
                setCellContent(row.getCell(1), commodityName, ParagraphAlignment.CENTER);  // Loại vật tư
                setCellContent(row.getCell(2), detail.getCommodityTypeCategoryName(), ParagraphAlignment.CENTER);  // Tên sản phẩm
                setCellContent(row.getCell(3), detail.getCommodityTypeCategoryUnit(), ParagraphAlignment.CENTER);  // ĐVT
                setCellContent(row.getCell(4), String.valueOf(detail.getQuantityOrder()), ParagraphAlignment.CENTER);  // Số lượng

                // Cột Ghi chú có thể để trống hoặc để dữ liệu nếu có
                setCellContent(row.getCell(5), "", ParagraphAlignment.CENTER);  // Ghi chú
            }
        } catch (Exception e) {
            log.error("Error filling data rows: {}", e.getMessage(), e);
        }
        return totalQty;
    }


    private void addFooterAndSignatures(XWPFDocument doc) {
        XWPFParagraph emptyPara = doc.createParagraph();
        emptyPara.setSpacingBefore(200);

        XWPFParagraph linePara = doc.createParagraph();
        linePara.setBorderBottom(Borders.THICK);  // Thêm đường kẻ ngang dưới

        // Paragraph 1: Tiêu đề PHẦN DÀNH CHO TRUNG TÂM DỊCH VỤ VẬN HÀNH SỐ & THẺ
        XWPFParagraph headerPara = doc.createParagraph();
        headerPara.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun headerRun = headerPara.createRun();
        headerRun.setText("PHẦN DÀNH CHO TRUNG TÂM DỊCH VỤ VẬN HÀNH SỐ & THẺ");
        headerRun.setBold(true);
        headerRun.setFontFamily("Times New Roman");

        // Paragraph 2: Thời gian
        XWPFParagraph timePara = doc.createParagraph();
        timePara.setSpacingBefore(200);
        XWPFRun timeRun = timePara.createRun();
        timeRun.setFontFamily("Times New Roman");
        timeRun.setText("1. Thời gian: …… giờ …… phút …… ngày …… tháng …… năm …………………………");

        // Paragraph 3: Người nhận và ký xác nhận
        XWPFParagraph receiverPara = doc.createParagraph();
        receiverPara.setSpacingBefore(200);
        XWPFRun receiverRun = receiverPara.createRun();
        receiverRun.setFontFamily("Times New Roman");
        receiverRun.setText("2. Người nhận: ………………………………………  Ký xác nhận: ………………………………………");

        // Paragraph 4: Hình thức nhận
        XWPFParagraph methodPara = doc.createParagraph();
        methodPara.setSpacingBefore(200);
        XWPFRun methodRun = methodPara.createRun();
        methodRun.setFontFamily("Times New Roman");
        methodRun.setText("3. Hình thức nhận: …………………………………………………………………………………");
        // Paragraph 6: Phần chữ ký
        addSignatures(doc);

    }

    private byte[] getDocumentBytes(XWPFDocument doc) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        doc.write(out);
        return out.toByteArray();
    }

    private void setTableWidth(XWPFTable table) {
        table.setWidth("100%");
        CTTbl ttbl = table.getCTTbl();
        CTTblPr tblPr = ttbl.getTblPr();
        if (tblPr == null) tblPr = ttbl.addNewTblPr();
        CTTblWidth tblWidth = tblPr.addNewTblW();
        tblWidth.setW(BigInteger.valueOf(9000));
        tblWidth.setType(STTblWidth.DXA);
    }

//    private void styleTotalRow(XWPFTableRow row, int totalQty) {
//        try {
//            while (row.getTableCells().size() < 5) {
//                row.createCell();
//            }
//
//            mergeCellsHorizontally(row, 0, 2);
//
//            setCellContent(row.getCell(3), String.valueOf(totalQty), ParagraphAlignment.CENTER);
//
//            if (row.getCell(4) != null) {
//                row.getCell(4).setText("");
//            }
//
//            for (XWPFTableCell cell : row.getTableCells()) {
//                if (cell != null) {
//                    XWPFParagraph p = cell.getParagraphs().isEmpty() ?
//                            cell.addParagraph() : cell.getParagraphs().get(0);
//
//                    XWPFRun run = p.createRun();
//                    run.setBold(true);
//
//                    setCellBorders(cell);
//                }
//            }
//        } catch (Exception e) {
//            log.error("Error styling total row: {} {}", e.getMessage(), e);
//            throw e;
//        }
//    }

    private void setCellBorders(XWPFTableCell cell) {
        CTTc tc = cell.getCTTc();
        CTTcPr tcPr = tc.getTcPr();
        if (tcPr == null) tcPr = tc.addNewTcPr();

        CTTcBorders borders = tcPr.isSetTcBorders() ? tcPr.getTcBorders() : tcPr.addNewTcBorders();
        borders.addNewTop().setVal(STBorder.SINGLE);
        borders.addNewBottom().setVal(STBorder.SINGLE);
        borders.addNewLeft().setVal(STBorder.SINGLE);
        borders.addNewRight().setVal(STBorder.SINGLE);
    }

    private void setCellBackgroundColor(XWPFTableCell cell, String rgbStr) {
        CTTc tc = cell.getCTTc();
        CTTcPr tcPr = tc.getTcPr();
        if (tcPr == null) tcPr = tc.addNewTcPr();

        CTShd ctshd = tcPr.isSetShd() ? tcPr.getShd() : tcPr.addNewShd();
        ctshd.setColor("auto");
        ctshd.setVal(STShd.CLEAR);
        ctshd.setFill(rgbStr);
    }

    private void setCellWidth(XWPFTableCell cell, String width) {
        CTTc tc = cell.getCTTc();
        CTTcPr tcPr = tc.getTcPr();
        if (tcPr == null) tcPr = tc.addNewTcPr();
        CTTblWidth cellWidth = tcPr.addNewTcW();
        cellWidth.setType(STTblWidth.DXA);
        cellWidth.setW(BigInteger.valueOf(Long.parseLong(width)));
    }

//    private void mergeCellsHorizontally(XWPFTableRow row, int fromCell, int toCell) {
//        try {
//            while (row.getTableCells().size() <= toCell) {
//                row.createCell();
//            }
//
//            for (int cellIndex = fromCell; cellIndex <= toCell; cellIndex++) {
//                XWPFTableCell cell = row.getCell(cellIndex);
//                if (cell == null) {
//                    continue;
//                }
//
//                if (cellIndex == fromCell) {
//                    cell.getCTTc().addNewTcPr().addNewHMerge().setVal(STMerge.RESTART);
//                } else {
//                    cell.getCTTc().addNewTcPr().addNewHMerge().setVal(STMerge.CONTINUE);
//                }
//            }
//        } catch (Exception e) {
//            log.error("Error merging cells horizontally: {} {}", e.getMessage(), e);
//            throw e;
//        }
//    }

    private String getColumnWidth(int colIndex) {
        // Đảm bảo rằng mảng widths có đủ 6 phần tử
        String[] widths = {"1000", "3000", "1000", "1500", "2500", "2000"};
        return widths[colIndex];
    }

    /*excel*/
    private byte[] generateZipReceptionListFile1(InvTransferOrderDTO details) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Sheet1");
            CellStyle centerStyle = createCenterStyle(workbook);
            CellStyle leftStyle = createLeftStyle(workbook);
            CellStyle tableHeaderStyle = createTableHeaderStyle(workbook);
            CellStyle tableCellStyle = createTableCellStyle(workbook);
            CellStyle textBoldStyle = createTextBoldCellStyle(workbook);
            CellStyle titleStyle = createTitleStyle(workbook);
            CellStyle subTitleStyle = createSubTitleStyle(workbook);


            int[] columnWidths = {6, 20, 15, 45, 10, 10};
            for (int i = 0; i < columnWidths.length; i++) {
                sheet.setColumnWidth(i, columnWidths[i] * 256);
            }

            Row logoRow = sheet.createRow(0);
            logoRow.setHeight((short) 1000);

            try {
                Resource resource = new ClassPathResource(TEMPLATE_PATH + "mb.png");
                if (resource.exists()) {
                    byte[] bytes = resource.getInputStream().readAllBytes();
                    int pictureIdx = workbook.addPicture(bytes, Workbook.PICTURE_TYPE_PNG);
                    Drawing<?> drawing = sheet.createDrawingPatriarch();
                    ClientAnchor anchor = drawing.createAnchor(0, 0, 0, 0, 0, 0, 2, 2);
                    Picture picture = drawing.createPicture(anchor, pictureIdx);
                }
            } catch (Exception e) {
                log.error("Error adding logo: {}", e.getMessage());
            }

            Cell headerCell = logoRow.createCell(3); // Ô ở cột 3
            headerCell.setCellValue("CỘNG HÒA XÃ HỘI CHỦ NGHĨA VIỆT NAM");
            headerCell.setCellStyle(titleStyle);
            // Hợp nhất ô từ cột 3 đến cột 5 trên dòng 0
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 3, 5));

            // Tạo hàng addressRow ở dòng 1
            Row addressRow = sheet.createRow(1); // Dòng thứ hai
            Cell addressCell = addressRow.createCell(3); // Ô ở cột 3
            addressCell.setCellValue("Độc lập - Tự do - Hạnh phúc");
            addressCell.setCellStyle(centerStyle);
            // Hợp nhất ô từ cột 3 đến cột 5 trên dòng 1
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 3, 5));

            Row titleRow = sheet.createRow(4);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("BIÊN BẢN GIAO PHÔI IN PHÂN TÁN");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(4, 4, 0, 5));

            Row subTitleRow = sheet.createRow(5);
            Cell subTitleCell = subTitleRow.createCell(0);
            subTitleCell.setCellValue("Cấp phôi thẻ trắng/ vật tư máy in phân tán" + " ");
            subTitleCell.setCellStyle(subTitleStyle);
            sheet.addMergedRegion(new CellRangeAddress(5, 5, 0, 5));

            Row dateRow = sheet.createRow(6);
            Cell dateCell = dateRow.createCell(0);
            LocalDate now = LocalDate.now();
            dateCell.setCellValue(String.format("Ngày %02d tháng %02d năm %d chúng tôi có: ",
                    now.getDayOfMonth(), now.getMonthValue(), now.getYear()));
            dateCell.setCellStyle(leftStyle);
            sheet.addMergedRegion(new CellRangeAddress(6, 6, 0, 5));

            Row titleContent1Row = sheet.createRow(7);

            // Ô đầu tiên - chứa "1. Bên bàn giao:" với định dạng in đậm
            Cell titleContent1Cell = titleContent1Row.createCell(0);
            RichTextString richText = new XSSFRichTextString("1. Bên bàn giao:");
            Font boldFont = workbook.createFont();
            boldFont.setBold(true);
            richText.applyFont(boldFont);
            titleContent1Cell.setCellValue(richText);
            titleContent1Cell.setCellStyle(leftStyle);

            // Ô thứ hai - chứa "TTDV VHST - Phòng nền tảng thẻ và Merchant" (nội dung bình thường)
            Cell contentCell = titleContent1Row.createCell(3);// Tạo ô tại cột thứ 2
            contentCell.setCellValue("TTDV VHST - Phòng nền tảng thẻ và Merchant");

            // Áp dụng style cho ô thứ hai (nếu cần)
            CellStyle normalStyle = workbook.createCellStyle();
            normalStyle.setAlignment(HorizontalAlignment.LEFT);
            contentCell.setCellStyle(normalStyle);

            // Nếu cần hợp nhất các cột cho phần văn bản
            sheet.addMergedRegion(new CellRangeAddress(7, 7, 2, 5)); // Gộp từ cột 2 đến cột 5

            int currentRow = 8;
            createInfoRowCustom(sheet, currentRow++, "Ông (Bà): Nguyễn Thành Hưng");
            createInfoRowCustom(sheet, currentRow++, "Chức vụ:  Khối Vận hành - Trung tâm Dịch vụ Vận hành số & thẻ - Phòng Nền tảng thẻ & Merchant");
            createInfoRowCustom(sheet, currentRow++, "Ông (Bà): Triệu Kim Chung");
            createInfoRowCustom(sheet, currentRow++, "Chức vụ:  Khối Vận hành - Trung tâm Dịch vụ Vận hành số & thẻ - Phòng Nền tảng thẻ & Merchant");


            Row titleContent2Row = sheet.createRow(12);

            // Ô đầu tiên - chứa "1. Bên bàn giao:" với định dạng in đậm
            Cell titleContent2Cell = titleContent2Row.createCell(0);
            RichTextString richText2 = new XSSFRichTextString("2. Bên nhận bàn giao:");
            Font boldFont2 = workbook.createFont();
            boldFont2.setBold(true);
            richText2.applyFont(boldFont2);
            titleContent2Cell.setCellValue(richText2);
            titleContent2Cell.setCellStyle(leftStyle);

            // Ô thứ hai - chứa "TTDV VHST - Phòng nền tảng thẻ và Merchant" (nội dung bình thường)
            Cell contentCell2 = titleContent2Row.createCell(3);// Tạo ô tại cột thứ 2
            contentCell2.setCellValue("");
            contentCell2.setCellStyle(normalStyle);
            currentRow = 13;

            createInfoRowCustom(sheet, currentRow++, "Ông (Bà): ...");
            createInfoRowCustom(sheet, currentRow++, "Chức vụ:  ");
            createInfoRowCustom(sheet, currentRow++, "Ông (Bà): ...");
            createInfoRowCustom(sheet, currentRow++, "Chức vụ:  ");

            Row titleContent3Row = sheet.createRow(17);

            // Ô đầu tiên - chứa "1. Bên bàn giao:" với định dạng in đậm
            Cell titleContent3Cell = titleContent3Row.createCell(0);
            RichTextString richText3 = new XSSFRichTextString("3. Thông tin hàng hóa:");
            Font boldFont3 = workbook.createFont();
            boldFont3.setBold(true);
            richText3.applyFont(boldFont3);
            titleContent3Cell.setCellValue(richText3);
            titleContent3Cell.setCellStyle(leftStyle);

            Row titleContent3RowSub = sheet.createRow(18);

            // Ô đầu tiên - chứa "1. Bên bàn giao:" với định dạng in đậm
            Cell titleContent3CellSub = titleContent3RowSub.createCell(0);
            RichTextString richText3Sub = new XSSFRichTextString("3.1 Lý do bàn giao:");
            Font boldFont3Sub = workbook.createFont();
            boldFont3Sub.setBold(false);
            richText3Sub.applyFont(boldFont3Sub);
            titleContent3CellSub.setCellValue(richText3Sub);
            titleContent3CellSub.setCellStyle(leftStyle);

            Cell contentCell3Sub = titleContent2Row.createCell(3);// Tạo ô tại cột thứ 2
            contentCell3Sub.setCellValue(details.getTransferBase());
            contentCell3Sub.setCellStyle(normalStyle);

            Row titleContent3RowSub2 = sheet.createRow(19);

            // Ô đầu tiên - chứa "1. Bên bàn giao:" với định dạng in đậm
            Cell titleContent3CellSub2 = titleContent3RowSub2.createCell(0);
            RichTextString richText3Sub2 = new XSSFRichTextString("3.2 Thông tin vật tư thẻ bàn giao:");
            Font boldFont3Sub2 = workbook.createFont();
            boldFont3Sub2.setBold(false);
            richText3Sub2.applyFont(boldFont3Sub2);
            titleContent3CellSub2.setCellValue(richText3Sub2);
            titleContent3CellSub2.setCellStyle(leftStyle);

            Cell contentCell3Sub2 = titleContent3RowSub2.createCell(3);// Tạo ô tại cột thứ 2
            contentCell3Sub2.setCellValue("Cấp vật tư phôi thẻ trắng sử dụng tại máy in phân tán");
            contentCell3Sub2.setCellStyle(normalStyle);


            currentRow = 20;
            currentRow++;
            Row headerRow = sheet.createRow(currentRow++);
            String[] headers = {
                    "STT", "Nhóm HHDV", "Nhóm thẻ", "Tên loại phôi thẻ", "ĐVT", "Số lượng"};

            for (int i = 0; i < headers.length; i++) {
                if (!headers[i].isEmpty()) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(headers[i]);
                    cell.setCellStyle(tableHeaderStyle);
                }
            }


            CellStyle numberFormatStyle = createNumberFormatStyle(workbook);
            int stt = 1;
            double totalQuantity = 0; // Tổng số lượng chuyển
            for (InvTransferDetailDTO detail : details.getInvTransferDetails()) {
                Row row = sheet.createRow(currentRow++);
                int col = 0;

                for (int i = 0; i < headers.length; i++) {
                    Cell cell = row.createCell(i);
                    cell.setCellStyle(tableCellStyle);
                }

                row.getCell(col++).setCellValue(stt++);
                row.getCell(col++).setCellValue(detail.getCommodityTypeCategoryParentName());
                row.getCell(col++).setCellValue(detail.getCommodityTypeCategoryCardGroup());
                row.getCell(col++).setCellValue(detail.getCommodityTypeCategoryName());
                row.getCell(col++).setCellValue(detail.getCommodityTypeCategoryUnit());
                int sumQuantity = detail.getSumQuantity() != null ? detail.getSumQuantity() : 0;
                row.getCell(col++).setCellValue(sumQuantity);

                totalQuantity += sumQuantity;
            }

            // Thêm dòng tổng
            Row totalRow = sheet.createRow(currentRow++);
            int col = 0;

            // Tạo các ô trong dòng tổng
            for (int i = 0; i < headers.length; i++) {
                Cell cell = totalRow.createCell(i);
                cell.setCellStyle(textBoldStyle);
            }

            // Ghi dữ liệu dòng tổng
            totalRow.getCell(col).setCellValue("Tổng:");
            sheet.addMergedRegion(new CellRangeAddress(currentRow - 1, currentRow - 1, 0, headers.length - 2)); // Gộp cột từ 0 đến headers.length-2

            totalRow.getCell(headers.length - 1).setCellValue(totalQuantity); // Ghi tổng số lượng vào cột cuối
            totalRow.getCell(headers.length - 1).setCellStyle(numberFormatStyle); // Sử dụng định dạng số nếu cần

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            workbook.write(bos);
            return bos.toByteArray();
        }
    }

    private byte[] generateZipReceptionListFile2(InvTransferOrderDTO details) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Sheet1");

            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dateStyle = createDateStyle(workbook);
            CellStyle leftStyle = createLeftStyle(workbook);
            CellStyle titleStyle = createTitleStyle(workbook);

            int[] columnWidths = {10, 10, 50, 15, 10, 10};
            for (int i = 0; i < columnWidths.length; i++) {
                sheet.setColumnWidth(i, columnWidths[i] * 256);
            }
            // Tạo hàng content1Row ở dòng 1
            Row content1Row = sheet.createRow(1); // Dòng thứ hai
            Cell content1Cell1 = content1Row.createCell(0);
            RichTextString richText = new XSSFRichTextString("Gửi từ:");
            Font boldFont = workbook.createFont();
            boldFont.setBold(false);
            richText.applyFont(boldFont);
            content1Cell1.setCellValue(richText);
            content1Cell1.setCellStyle(leftStyle);

            // Ô thứ hai
            Cell content1Cell2 = content1Row.createCell(2);// Tạo ô tại cột thứ 2
            content1Cell2.setCellValue("Phòng nền tảng thẻ và merchart/ TTDV vận hành & Thẻ");
            content1Cell2.setCellStyle(headerStyle);

            // Tạo hàng content2Row ở dòng 2
            Row content2Row = sheet.createRow(2); // Dòng thứ hai
            Cell content2Cell1 = content2Row.createCell(0);
            RichTextString richText2 = new XSSFRichTextString("Người gửi:");
            content2Cell1.setCellValue(richText2);
            content2Cell1.setCellStyle(leftStyle);

            // Ô thứ hai
            Cell content2Cell2 = content2Row.createCell(2);// Tạo ô tại cột thứ 2
            content2Cell2.setCellValue("");
            content2Cell2.setCellStyle(leftStyle);

            // Tạo hàng content3Row ở dòng 3
            Row content3Row = sheet.createRow(3); // Dòng thứ hai
            Cell content3Cell1 = content3Row.createCell(0);
            RichTextString richText3 = new XSSFRichTextString("Địa chỉ:");
            content3Cell1.setCellValue(richText3);
            content3Cell1.setCellStyle(leftStyle);

            // Ô thứ hai
            Cell content3Cell2 = content3Row.createCell(2);// Tạo ô tại cột thứ 2
            content3Cell2.setCellValue(details.getWarehouseFromLocation());
            content3Cell2.setCellStyle(leftStyle);

            // Tạo hàng content4Row ở dòng 4
            Row content4Row = sheet.createRow(4); // Dòng thứ hai
            Cell content4Cell1 = content4Row.createCell(0);
            RichTextString richText4 = new XSSFRichTextString("Tel:");
            content4Cell1.setCellValue(richText4);
            content4Cell1.setCellStyle(leftStyle);

            // Ô thứ hai
            Cell content4Cell2 = content4Row.createCell(2);// Tạo ô tại cột thứ 2
            content4Cell2.setCellValue("");
            content4Cell2.setCellStyle(leftStyle);

            // Tạo hàng content5Row ở dòng 5
            Row content5Row = sheet.createRow(5); // Dòng thứ hai
            Cell content5Cell1 = content5Row.createCell(0);
            RichTextString richText5 = new XSSFRichTextString("Email:");
            content5Cell1.setCellValue(richText5);
            content5Cell1.setCellStyle(leftStyle);

            // Ô thứ hai
            Cell content5Cell2 = content5Row.createCell(2);// Tạo ô tại cột thứ 2
            content5Cell2.setCellValue("");
            content5Cell2.setCellStyle(leftStyle);

            // Tạo hàng content6Row ở dòng 6
            Row content6Row = sheet.createRow(6); // Dòng thứ hai
            Cell content6Cell1 = content6Row.createCell(0);
            content6Cell1.setCellValue("");
            sheet.addMergedRegion(new CellRangeAddress(6, 6, 0, 3));


            // Tạo hàng content7Row ở dòng 7
            Row content7Row = sheet.createRow(7); // Dòng thứ hai
            Cell content7Cell1 = content7Row.createCell(0);
            RichTextString richText7 = new XSSFRichTextString("Bên nhận:");
            Font boldFont7 = workbook.createFont();
            boldFont7.setBold(false);
            richText7.applyFont(boldFont7);
            content7Cell1.setCellValue(richText7);
            content7Cell1.setCellStyle(leftStyle);

            // Ô thứ hai
            Cell content7Cell2 = content7Row.createCell(2);// Tạo ô tại cột thứ 2
            content7Cell2.setCellValue("NH Quân đội - CN. Hải Dương");
            content7Cell2.setCellStyle(headerStyle);

            // Tạo hàng content8Row ở dòng 8
            Row content8Row = sheet.createRow(8); // Dòng thứ hai
            Cell content8Cell1 = content8Row.createCell(0);
            RichTextString richText8 = new XSSFRichTextString("Ngày gửi:");
            content8Cell1.setCellValue(richText8);
            content8Cell1.setCellStyle(leftStyle);

            // Ô thứ hai
            LocalDate now = LocalDate.now();
            Cell content8Cell2 = content8Row.createCell(2);// Tạo ô tại cột thứ 2
            content8Cell2.setCellValue(now);
            content8Cell2.setCellStyle(dateStyle);

            // Tạo hàng content9Row ở dòng 9
            Row content9Row = sheet.createRow(9); // Dòng thứ hai
            Cell content9Cell1 = content9Row.createCell(0);
            RichTextString richText9 = new XSSFRichTextString("Người nhận:");
            content9Cell1.setCellValue(richText9);
            content9Cell1.setCellStyle(leftStyle);

            // Ô thứ hai
            Cell content9Cell2 = content9Row.createCell(2);
            content9Cell2.setCellValue("");
            content9Cell2.setCellStyle(leftStyle);

            // Tạo hàng content10Row ở dòng 10
            Row content10Row = sheet.createRow(10);
            Cell content10Cell1 = content10Row.createCell(0);
            RichTextString richText10 = new XSSFRichTextString("Điện thoại:");
            content10Cell1.setCellValue(richText10);
            content10Cell1.setCellStyle(leftStyle);

            // Ô thứ hai
            Cell content10Cell2 = content10Row.createCell(2);
            content10Cell2.setCellValue("");
            content10Cell2.setCellStyle(leftStyle);

            // Tạo hàng content11Row ở dòng 11
            Row content11Row = sheet.createRow(11);
            Cell content11Cell1 = content11Row.createCell(0);
            RichTextString richText11 = new XSSFRichTextString("Email:");
            content11Cell1.setCellValue(richText11);
            content11Cell1.setCellStyle(leftStyle);

            // Ô thứ hai
            Cell content11Cell2 = content11Row.createCell(2);
            content11Cell2.setCellValue("");
            content11Cell2.setCellStyle(leftStyle);

            Row content12Row = sheet.createRow(12);
            Cell content12Cell1 = content12Row.createCell(0);
            RichTextString richText12 = new XSSFRichTextString("Tên hàng hóa:");
            content12Cell1.setCellValue(richText12);
            content12Cell1.setCellStyle(leftStyle);

            // Ô thứ hai
            Cell content12Cell2 = content12Row.createCell(2);
            content12Cell2.setCellValue("Phôi thẻ trắng tiếp máy in phân tán");
            content12Cell2.setCellStyle(leftStyle);

            Cell content12Cell3 = content12Row.createCell(3);
            content12Cell3.setCellValue("Số lượng kiện hàng");
            content12Cell3.setCellStyle(leftStyle);

            Cell content12Cell4 = content12Row.createCell(4);
            content12Cell4.setCellValue("2");
            content12Cell4.setCellStyle(leftStyle);


            Row content13Row = sheet.createRow(14);
            Cell content13Cell1 = content13Row.createCell(0);
            content13Cell1.setCellValue("HÀNG DỄ VỠ, XIN VUI LÒNG NHẸ TAY!");
            content13Cell1.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(14, 14, 0, 4));

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            workbook.write(bos);
            return bos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private byte[] generateZipReceptionListFile3(InvTransferOrderDTO details) throws IOException {
        List<InvTransferDetailDTO> response = details.getInvTransferDetails();
        String filePath = "template/export/In_phieu_giao_chuyen_phat_vat_tu.xlsx";
        Resource resource = new ClassPathResource(filePath);
        var byteData = resource.getContentAsByteArray();
        InputStream inputStream = new ByteArrayInputStream(byteData);
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheet("Sheet1");
        int rowIndex = 8;
        int index = 0;

        CellStyle cellItalicStyle = createSubTitleStyle(workbook);
        CellStyle centerStyle = createCenterStyle(workbook);
        CellStyle tableCellStyle = createTableCellStyle(workbook);

        CellStyle wrapTextStyle = workbook.createCellStyle();
        wrapTextStyle.cloneStyleFrom(tableCellStyle); // Kế thừa style cũ nếu cần
        wrapTextStyle.setWrapText(true);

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

        Row row5 = sheet.createRow(5);
        createCellWithStyle(row5, 1, "Tên hàng hóa", centerStyle);
        createCellWithStyle(row5, 2, "Phôi thẻ trắng", centerStyle);
        sheet.addMergedRegion(new CellRangeAddress(6, 6, 2, 3));

        createCellWithStyle(row5, 4, "Ngày gửi", centerStyle);
        Cell dateCell = row5.createCell(5);
        LocalDateTime timeExport = LocalDateTime.now();
        dateCell.setCellValue(String.format("%02d/%02d/%d",
                timeExport.getDayOfMonth(), timeExport.getMonthValue(), timeExport.getYear()));
        dateCell.setCellStyle(cellItalicStyle);
        StringBuilder detailsSummary = new StringBuilder();
        for (InvTransferDetailDTO rowData : response) {

            if (!detailsSummary.isEmpty()) {
                detailsSummary.append("; "); // Thêm dấu phân cách giữa các mục
            }

            Integer quantity = rowData.getSumQuantity();
            String quantityStr = (quantity != null) ? String.valueOf(quantity) : "0"; // Giá trị mặc định là 0 nếu null
            String commodityName = rowData.getCommodityTypeCategoryName();
            detailsSummary.append(quantityStr)
                    .append(" ")
                    .append(commodityName != null ? commodityName : ""); // Giá trị mặc định là chuỗi rỗng nếu null
        }
        sheet.shiftRows(rowIndex, sheet.getLastRowNum(), 1);
        Row row = sheet.createRow(rowIndex);
        index++;
        Cell cellStt = row.createCell(0);
        Cell cellWarehouseName = row.createCell(1);
        Cell cellTransferType = row.createCell(2);
        Cell cellGlCode = row.createCell(3);
        Cell cellWarehouseName1 = row.createCell(4);
        Cell cellActive = row.createCell(5);


        cellStt.setCellStyle(cellStyle);
        cellWarehouseName.setCellStyle(cellStyle);
        cellTransferType.setCellStyle(cellStyle);
        cellGlCode.setCellStyle(cellStyle);
        cellWarehouseName1.setCellStyle(cellStyle);
        cellActive.setCellStyle(cellStyle);


        cellStt.setCellValue(index);
        cellWarehouseName.setCellValue(details.getWareHouseToName());
        cellTransferType.setCellValue(String.format("%02d/%02d/%d",
                timeExport.getDayOfMonth(), timeExport.getMonthValue(), timeExport.getYear()));
        cellGlCode.setCellValue("");
        cellWarehouseName1.setCellValue("");
        cellActive.setCellValue(detailsSummary.toString());
        cellActive.setCellStyle(wrapTextStyle);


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

    private byte[] convertWorkbookToByteArray(Workbook workbook) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } finally {
            outputStream.close();
        }
    }

    private void createCellWithStyle(Row row, int colIndex, String value, CellStyle style) {
        Cell cell = row.createCell(colIndex);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private CellStyle createLeftStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

//    private CellStyle createSignatureStyle(Workbook workbook) {
//        CellStyle style = workbook.createCellStyle();
//        Font font = workbook.createFont();
//        font.setBold(true);
//        style.setFont(font);
//        style.setAlignment(HorizontalAlignment.CENTER);
//        style.setVerticalAlignment(VerticalAlignment.CENTER);
//        return style;
//    }

    private void createInfoRowCustom(XSSFSheet sheet, int rowNum, String text) {
        // Tạo một dòng mới
        Row row = sheet.createRow(rowNum);

        // Tách chuỗi trước và sau dấu hai chấm
        String[] parts = text.split(":", 2); // Chia thành 2 phần

        // Ô 1 (cột 0): để trống
        Cell cellEmpty = row.createCell(0);
        cellEmpty.setCellValue(""); // Ô trống

        // Ô 2 (cột 1): Phần trước dấu hai chấm
        Cell cell1 = row.createCell(1);
        cell1.setCellValue(parts[0] + ":"); // Chỉ nội dung trước dấu hai chấm
        CellStyle leftBoldStyle = sheet.getWorkbook().createCellStyle();
        Font boldFont = sheet.getWorkbook().createFont();
        leftBoldStyle.setFont(boldFont);
        leftBoldStyle.setAlignment(HorizontalAlignment.LEFT);
        cell1.setCellStyle(leftBoldStyle);

        // Ô 3 (cột 2): Phần sau dấu hai chấm
        Cell cell2 = row.createCell(2);
        if (parts.length > 1) {
            cell2.setCellValue(parts[1].trim()); // Nội dung sau dấu hai chấm
        }
        CellStyle normalStyle = sheet.getWorkbook().createCellStyle();
        normalStyle.setAlignment(HorizontalAlignment.LEFT);
        normalStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        cell2.setCellStyle(normalStyle);

        // Gộp các ô tiếp theo nếu cần (từ cột 3 đến cột 5)
        sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 2, 5));
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle createDateStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setDataFormat(workbook.createDataFormat().getFormat("dd/MM/yyyy"));
        return style;
    }

//    private CellStyle createNumberStyle(Workbook workbook) {
//        CellStyle style = workbook.createCellStyle();
//        style.setAlignment(HorizontalAlignment.RIGHT);
//        return style;
//    }

    private CellStyle createNumberFormatStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle createTableHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setWrapText(true);
        style.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private CellStyle createTableCellStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private CellStyle createTextBoldCellStyle(Workbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        CellStyle style = workbook.createCellStyle();
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setFont(font);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 15);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private CellStyle createCenterStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    private CellStyle createSubTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        font.setItalic(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

}
