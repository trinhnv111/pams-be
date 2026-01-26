package com.smart.common.utils.xlsx2pdf;
import com.lowagie.text.Font;
import com.lowagie.text.*;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.openxml4j.util.ZipSecureFile;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;
import org.openxmlformats.schemas.drawingml.x2006.main.CTPoint2D;
import org.openxmlformats.schemas.drawingml.x2006.main.CTPositiveSize2D;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * @author huydq
 * @date 5/16/2025
 */
@Service
public class Xlsx2PdfService {
    public static final float PAGE_HEIGHT = 842.0F;
    public static final float MARGIN_TOP_BOTTOM = 50F;
    public static final float MARGIN_LEFT_RIGHT = 30F;
    public static final float PAGE_WIDTH = 595.0F; //A4
    private Logger logger = LoggerFactory.getLogger(Xlsx2PdfService.class);
    private static BaseFont fontTime;
    private final DataFormatter dataFormatter = new DataFormatter();


    public byte[] convert(InputStream inputStream) throws IOException {
        ZipSecureFile.setMinInflateRatio(0.008);
        try (XSSFWorkbook workbook = new XSSFWorkbook(inputStream)) {

            XSSFSheet worksheet = workbook.getSheetAt(0);

            int rowCount = worksheet.getLastRowNum() + 1;
            int colCount = getCollCount(worksheet, rowCount);

            List<Double> collWidthLst = getCollWidth(worksheet, colCount);
            List<Double>
                    rowHeightLst = getRowHeight(worksheet, rowCount);

            float pageWidth = (float) collWidthLst.stream().mapToDouble(Double::doubleValue).sum() + MARGIN_LEFT_RIGHT * 2;
            if (pageWidth < PAGE_WIDTH) pageWidth = PAGE_WIDTH;
            Document document = new Document(new Rectangle(pageWidth, PAGE_HEIGHT));
            document.setMargins(MARGIN_LEFT_RIGHT, MARGIN_LEFT_RIGHT, MARGIN_TOP_BOTTOM, MARGIN_TOP_BOTTOM);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            PdfWriter.getInstance(document, outputStream);
            document.open();
            List<CustomMercell> customMercells = retrieveMergeCells(worksheet);

            PdfPTable table = new PdfPTable(colCount);
            float[] collWithInFloat = new float[collWidthLst.size()];
            for (int i = 0; i < collWithInFloat.length; i++) {
                collWithInFloat[i] = collWidthLst.get(i).floatValue();
            }
            table.setWidths(collWithInFloat);
            table.setWidthPercentage(100);
    //        table.getDefaultCell().setBorder(Rectangle.NO_BORDER);
            table.setSpacingBefore(5f);
            boolean cellIsNull = false;
            Cell cell = null;
            PdfPCell cellPdf = null;
            Row row = null;
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator(); /// HoanNNT SSV - 16/07 hỗ trợ đọc giá trị cellType = FORMULA
            for (int i = 0; i < rowCount; i++) {
                int rowNum = i + 1;
                row = worksheet.getRow(i);
                if (row == null) {
                    for (int k = 0; k < colCount; k++) {
                        cellPdf = new PdfPCell(new Phrase(""));
                        cellPdf.setBorder(Rectangle.NO_BORDER);
                        cellPdf.setMinimumHeight(rowHeightLst.get(i).floatValue());
                        table.addCell(cellPdf);
                    }
                    continue;
                }
                CustomMercell findMergcell = null;
                for (int j = 0; j < colCount; j++) {
                    cellPdf = null;
                    final int cellIndex = j + 1;
                    cell = row.getCell(j);
                    if (cell == null) {
                        cellIsNull = true;
                    }
                    findMergcell = customMercells.stream().filter(x -> x.getStartColl() <= cellIndex && x.getEndColl() >= cellIndex
                                    && x.getStartRow() <= rowNum && x.getEndRow() >= rowNum)
                            .findFirst()
                            .orElse(null);
                    if (!cellIsNull) {
                        String cellValue = getCellValue(cell, evaluator);
                        cellPdf = new PdfPCell(new Phrase(cellValue, getCellStyle(cell)));
                        setBackgroundColor(cell, cellPdf);
                        setCellAlignment(cell, cellPdf);
                        setCellBorder(cell, cellPdf, findMergcell, i + 1, j);
                        cellPdf.setMinimumHeight(rowHeightLst.get(i).floatValue());
                        if (!ObjectUtils.isEmpty(customMercells)) {
                            if (findMergcell != null) {
                                if (findMergcell.getStartColl() == cellIndex && findMergcell.getStartRow() == rowNum) {
                                    cellPdf.setColspan(findMergcell.getEndColl() - findMergcell.getStartColl() + 1);
                                    cellPdf.setRowspan(findMergcell.getEndRow() - findMergcell.getStartRow() + 1);
                                    if (findMergcell.getEndRow() != findMergcell.getStartRow()) {
                                        int cellHeight = 0;
                                        for (int r = findMergcell.getStartRow(); r < findMergcell.getEndRow() + 1; r++) {
                                            cellHeight += rowHeightLst.get(r);
                                        }
                                        cellPdf.setMinimumHeight(cellHeight);
                                    }
                                } else {
                                    continue;
                                }
                            }
                        }
                    } else if (findMergcell == null) {
                        cellPdf = new PdfPCell(new Phrase(""));
                        cellPdf.setBorder(Rectangle.NO_BORDER);
                    }
                    if (cellPdf != null) table.addCell(cellPdf);
                    cellIsNull = false;
                }
            }

            drawImage(worksheet, document);

            document.add(table);
            document.close();
            workbook.close();
            return outputStream.toByteArray();
        } catch (Exception e) {
            logger.error("Lỗi khi convert Excel sang PDF: ", e);
            throw new IOException("Lỗi khi convert Excel sang PDF: " + e.getMessage());
        }
    }

    private int getCollCount(XSSFSheet worksheet, int rowCount) {
        int collCountMax = 1;
        int count = 0;
        for (int i = 0; i < rowCount; i++) {
            XSSFRow row = worksheet.getRow(i);
            if (row != null) {
                count = row.getPhysicalNumberOfCells();
                if (count > collCountMax) collCountMax = count;
            }
        }
        return collCountMax;
    }

    private void setCellBorder(Cell cell, PdfPCell cellPdf, CustomMercell findMergcell, int rowIndex, int colIndex) {
        CellStyle cellStyle = cell.getCellStyle();

        BorderStyle borderTop = cellStyle.getBorderTop();
        BorderStyle borderBottom = cellStyle.getBorderBottom();
        BorderStyle borderLeft = cellStyle.getBorderLeft();
        BorderStyle borderRight = cellStyle.getBorderRight();

        // Lấy màu viền
//        short topBorderColor = cellStyle.getTopBorderColor();
//        short bottomBorderColor = cellStyle.getBottomBorderColor();
//        short leftBorderColor = cellStyle.getLeftBorderColor();
//        short rightBorderColor = cellStyle.getRightBorderColor();
        boolean hasTopBorder, hasLeftBorder, hasBottomBoder, hasRightBorder;
        hasTopBorder = borderTop != null && borderTop.getCode() != BorderStyle.NONE.getCode();
        hasBottomBoder = (borderBottom != null && borderBottom.getCode() != BorderStyle.NONE.getCode())
                || (findMergcell != null && findMergcell.isHasBottomBoder());
        hasLeftBorder = borderLeft != null && borderLeft.getCode() != BorderStyle.NONE.getCode();
        hasRightBorder = (borderRight != null && borderRight.getCode() != BorderStyle.NONE.getCode())
                || (findMergcell != null && findMergcell.isHasRightBoder());
        cellPdf.setBorder(Rectangle.NO_BORDER);
        if (hasTopBorder || hasLeftBorder || hasBottomBoder || hasRightBorder) {
            cellPdf.setBorder(Rectangle.BOX);
            cellPdf.setBorderWidthTop(hasTopBorder ? 0.5f : 0f);
            cellPdf.setBorderWidthBottom(hasBottomBoder ? 0.5f : 0f);
            cellPdf.setBorderWidthLeft(hasLeftBorder ? 0.5f : 0f);
            cellPdf.setBorderWidthRight(hasRightBorder ? 0.5f : 0f);
            if (hasTopBorder) cellPdf.setBorderColorTop(java.awt.Color.BLACK);
            else cellPdf.setBorderColorTop(java.awt.Color.WHITE);
            if (hasBottomBoder) cellPdf.setBorderColorBottom(java.awt.Color.BLACK);
            else cellPdf.setBorderColorBottom(java.awt.Color.WHITE);
            if (hasLeftBorder) cellPdf.setBorderColorLeft(java.awt.Color.BLACK);
            else cellPdf.setBorderColorLeft(java.awt.Color.WHITE);
            if (hasRightBorder) cellPdf.setBorderColorRight(java.awt.Color.BLACK);
            else cellPdf.setBorderColorRight(java.awt.Color.WHITE);
        }
    }

    private List<Double> getRowHeight(XSSFSheet worksheet, int rowCount) {
        Row row;
        List<Double> rowHeight = new ArrayList<>();
        for (int i = 0; i < rowCount; i++) {
            row = worksheet.getRow(i);
            if (row != null) {
//                rowHeight.add(row.getHeight() * 7D / 256);
                rowHeight.add((double) row.getHeightInPoints());
            } else {
//                rowHeight.add(15D * 7D / 256);
                rowHeight.add(17D);
            }
        }
        return rowHeight;
    }

    private List<Double> getCollWidth(XSSFSheet worksheet, int colCount) {
        List<Double> collWidth = new ArrayList<>();
        for (int i = 0; i < colCount; i++) {
            collWidth.add(worksheet.getColumnWidth(i) * 7D / 256);
        }
        return collWidth;
    }

    private String getCellValue(Cell cell, FormulaEvaluator evaluator) {
        if (cell == null) return "";

        try {
            if (cell.getCellType() == CellType.FORMULA) {
                // Evaluate công thức và format kết quả
                return dataFormatter.formatCellValue(cell, evaluator);
            } else if (cell.getCellType() == CellType.STRING
                    || cell.getCellType() == CellType.NUMERIC) {
                // Format giữ nguyên định dạng hiển thị gốc Excel
                return dataFormatter.formatCellValue(cell);
            } else {
                // Format giữ nguyên định dạng hiển thị gốc Excel
                return "";
            }
        } catch (Exception e) {
            logger.error("Lỗi khi đọc giá trị ô Excel", e);
            return "";
        }
    }

    void drawImage(XSSFSheet sheet, Document document) throws IOException {
        XSSFDrawing drawing = sheet.createDrawingPatriarch();
        List<XSSFShape> shapes = drawing.getShapes();

        double imageWidth = 0, imageHeight = 0;
        float imageX = 0, imageY = 0;
        for (XSSFShape shape : shapes) {
            if (shape instanceof XSSFPicture) {
                XSSFPicture picture = (XSSFPicture) shape;
                XSSFClientAnchor anchor = picture.getClientAnchor();
                PictureData pictureData = picture.getPictureData();
                ClientAnchor.AnchorType anchorType = anchor.getAnchorType();
                CTPositiveSize2D size = anchor.getSize();
                CTPoint2D position = anchor.getPosition();
                short col1 = anchor.getCol1();
                short col2 = anchor.getCol2();
                int row1 = anchor.getRow1();
                int row2 = anchor.getRow2();
                int dx1 = anchor.getDx1();
                int dx2 = anchor.getDx2();
                int dy1 = anchor.getDy1();
                int dy2 = anchor.getDy2();
                if (anchorType == ClientAnchor.AnchorType.DONT_MOVE_AND_RESIZE) {
//                    sheet - needed to calculate starting and ending points based on column/row sizes
//                    position - starting absolute position
//                    size - object size, to calculate ending position
//                    imageX = position.getX();
//                    imageY = position.getY();
//                    imageHeight = size.getCy();
//                    imageWidth = size.getCx();
                    imageWidth = (col2 - col1 + 1) * 36f; // Mỗi cột khoảng 36 points
                    imageHeight = (row2 - row1 + 1) * 20f; // Mỗi hàng khoảng 20 points
                    imageX = col1 * 36f + MARGIN_LEFT_RIGHT;
                    imageY = PAGE_HEIGHT - MARGIN_TOP_BOTTOM * 2 - row1 * 20f; // OpenPDF sử dụng hệ tọa độ khác Excel
                } else if (anchorType == ClientAnchor.AnchorType.DONT_MOVE_DO_RESIZE) {
//                    logger.error("Không hỗ trợ anchor");
                    imageHeight = 0;
                    imageWidth = 0;
                    imageX = 0;
                    imageY = 0;
                } else if (anchorType == ClientAnchor.AnchorType.MOVE_DONT_RESIZE) {
//                    sheet - needed to calculate ending point based on column/row sizes
//                    cell1 - starting anchor point
//                    size - object size, to calculate ending anchor point
                    imageX = col1 * 36f + MARGIN_LEFT_RIGHT + dx1 / 9525f; // Mỗi cột ≈ 36 points
                    imageY = PAGE_HEIGHT - MARGIN_TOP_BOTTOM * 2 - (row1 * 20f + dy1 / 9525f); // OpenPDF sử dụng hệ tọa độ khác Excel

                    // Kích thước ảnh giữ nguyên
                    imageWidth = picture.getImageDimension().getWidth();
                    imageHeight = picture.getImageDimension().getHeight();
                } else if (anchorType == ClientAnchor.AnchorType.MOVE_AND_RESIZE) {
//                    cell1 - starting anchor point
//                    cell2 - ending anchor point
                    imageX = col1 * 36f + MARGIN_LEFT_RIGHT + dx1 / 9525f; // Mỗi cột ≈ 36 points
                    imageY = PAGE_HEIGHT - MARGIN_TOP_BOTTOM * 2 - (row1 * 20f + dy1 / 9525f); // OpenPDF sử dụng hệ tọa độ khác Excel

                    // Chuyển đổi kích thước từ EMU sang Point
                    imageWidth = (col2 - col1) * 36f + dx2 / 9525f;
                    imageHeight = (row2 - row1) * 20f + dy2 / 9525f;
                }

                // Lấy vị trí và kích thước ảnh
//                logger.info("Ảnh tại cột: %s, hàng: %d x:%s y: %s".formatted(col1,
//                        anchor.getRow1(),
//                        anchor.getDx1() / 9525F,
//                        anchor.getDy1() / 9525F));
//                logger.info("Chiều rộng: " + size.getCx() / 9525 + ", chiều cao: " + size.getCy() / 9525);
                Image img = Image.getInstance(pictureData.getData());
                img.scaleToFit((float) imageWidth, (float) imageHeight); // Điều chỉnh kích thước ảnh
                img.setAbsolutePosition(imageX, imageY);
                document.add(img);
            }
        }
    }

    private BaseFont createFont() throws IOException {
        if (fontTime == null) {
            ClassPathResource fontResource = new ClassPathResource("fonts/times.ttf");
            InputStream fontStream = fontResource.getInputStream();
            return BaseFont.createFont(
                    "times.ttf",
                    BaseFont.IDENTITY_H,
                    BaseFont.EMBEDDED,
                    true,
                    fontStream.readAllBytes(),
                    null);
        }
        return fontTime;
    }

    private Font getCellStyle(Cell cell) throws DocumentException, IOException {
        Font font = new Font();
        CellStyle cellStyle = cell.getCellStyle();
        org.apache.poi.ss.usermodel.Font cellFont = cell.getSheet()
                .getWorkbook()
                .getFontAt(cellStyle.getFontIndexAsInt());
//        logger.info("font: " + cellFont);
        String fontName = cellFont.getFontName();

        if (fontName != null && fontName.trim().length() > 0) {
            if (FontFactory.isRegistered(fontName)) {
                font.setFamily(fontName);
            } else if ("Times New Roman".equals(fontName)) {
                font = new Font(createFont());
            } else font.setFamily("Helvetica");
        } else {
            font.setFamily("Helvetica");
        }
        int fontStyle = 0;
        if (cellFont.getItalic()) {
            fontStyle |= Font.ITALIC;
        }
        if (cellFont.getBold()) {
            fontStyle |= Font.BOLD;
        }
        if (cellFont.getStrikeout()) {
            fontStyle |= Font.STRIKETHRU;
        }
        if (cellFont.getUnderline() == 1) {
            fontStyle |= Font.UNDERLINE;
        }
        font.setStyle(fontStyle);

        short fontSize = cellFont.getFontHeightInPoints();
        font.setSize(fontSize);

        short colorIndex = cellFont.getColor();
        IndexedColors indexedColors = IndexedColors.fromInt(colorIndex);
        if (indexedColors != null) {
            font.setColor(CellUtil.getAWTColor(indexedColors.getIndex()));
        }


        return font;
    }

    private void setCellAlignment(Cell cell, PdfPCell cellPdf) {
        CellStyle cellStyle = cell.getCellStyle();

        HorizontalAlignment horizontalAlignment = cellStyle.getAlignment();
//        logger.info("cell align: " + cellStyle.getAlignment());
        switch (horizontalAlignment) {
            case LEFT:
                cellPdf.setHorizontalAlignment(Element.ALIGN_LEFT);
                break;
            case CENTER:
                cellPdf.setHorizontalAlignment(Element.ALIGN_CENTER);
                break;
            case JUSTIFY:
            case FILL:
                cellPdf.setHorizontalAlignment(Element.ALIGN_JUSTIFIED);
                break;
            case RIGHT:
                cellPdf.setHorizontalAlignment(Element.ALIGN_RIGHT);
                break;
        }
        VerticalAlignment verticalAlignment = cellStyle.getVerticalAlignment();
        switch (verticalAlignment) {
            case TOP:
                cellPdf.setVerticalAlignment(Element.ALIGN_TOP);
                break;
            case CENTER:
                cellPdf.setVerticalAlignment(Element.ALIGN_CENTER);
                break;
            case BOTTOM:
                cellPdf.setVerticalAlignment(Element.ALIGN_BOTTOM);
                break;
            case JUSTIFY:
                cellPdf.setVerticalAlignment(Element.ALIGN_JUSTIFIED);
                break;
            case DISTRIBUTED:
                cellPdf.setVerticalAlignment(Element.ALIGN_BASELINE);
                break;
        }
        cellPdf.setNoWrap(!cellStyle.getWrapText());
    }

    private void setBackgroundColor(Cell cell, PdfPCell cellPdf) {
        short bgColorIndex = cell.getCellStyle()
                .getFillForegroundColor();
//        logger.info("bgColorIndex: " + bgColorIndex);
        if (bgColorIndex != IndexedColors.AUTOMATIC.getIndex()) {
            XSSFColor bgColor = (XSSFColor) cell.getCellStyle()
                    .getFillForegroundColorColor();
            if (bgColor != null) {
                byte[] rgb = bgColor.getRGB();
                if (rgb != null && rgb.length == 3) {
                    cellPdf.setBackgroundColor(new java.awt.Color(rgb[0] & 0xFF, rgb[1] & 0xFF, rgb[2] & 0xFF));
                }
            }
        }
    }

    private List<CustomMercell> retrieveMergeCells(XSSFSheet sheet) {
        List<CustomMercell> lsMergeCells = new ArrayList<>();
        List<CellRangeAddress> mergedRegions = sheet.getMergedRegions();
        for (CellRangeAddress region : mergedRegions) {
            String[] cellNames = region.formatAsString().split(":");
            if (cellNames.length == 2) {
                CustomMercell customMercell = new CustomMercell();
                int[] rowColIndex = CellUtil.getRowColIndex(cellNames[0]);
                int[] rowColIndex1 = CellUtil.getRowColIndex(cellNames[1]);
                boolean hasRightBorder = false;
                boolean hasBottomBorder = false;
                if (rowColIndex.length == 2 && rowColIndex1.length == 2) {
                    customMercell.setStartColl(rowColIndex[0]);
                    customMercell.setStartRow(rowColIndex[1]);
                    XSSFRow row = sheet.getRow(rowColIndex[1] - 1);
                    if (row != null) {
                        if (row.getFirstCellNum() >= 0) {
                            XSSFCell firstCell = row.getCell(rowColIndex[0] - 1);
                            if (firstCell != null) {
                                CellStyle cellStyle = firstCell.getCellStyle();
                                BorderStyle borderBottom = cellStyle.getBorderBottom();
                                BorderStyle borderRight = cellStyle.getBorderRight();
                                if (borderBottom != null && borderBottom.getCode() != BorderStyle.NONE.getCode()) {
                                    hasBottomBorder = true;
                                }
                                if (borderRight != null && borderRight.getCode() != BorderStyle.NONE.getCode()) {
                                    hasRightBorder = true;
                                }
                            }
                        }
                        if (row.getLastCellNum() >= 0) {
                            XSSFCell lastCell = row.getCell(rowColIndex1[0] - 1);
                            if (lastCell != null) {
                                CellStyle cellStyle = lastCell.getCellStyle();
                                BorderStyle borderBottom = cellStyle.getBorderBottom();
                                BorderStyle borderRight = cellStyle.getBorderRight();
                                if (borderBottom != null && borderBottom.getCode() != BorderStyle.NONE.getCode()) {
                                    hasBottomBorder = true;
                                }
                                if (borderRight != null && borderRight.getCode() != BorderStyle.NONE.getCode()) {
                                    hasRightBorder = true;
                                }
                            }
                        }
                    }

                    customMercell.setEndColl(rowColIndex1[0]);
                    customMercell.setEndRow(rowColIndex1[1]);
                    if (rowColIndex1[1] != rowColIndex[1]) {
                        XSSFRow row1 = sheet.getRow(rowColIndex1[1] - 1);
                        if (row1 != null) {
                            if (row1.getFirstCellNum() >= 0) {
                                XSSFCell firstCell = row1.getCell(rowColIndex[0] - 1);
                                if (firstCell != null) {
                                    CellStyle cellStyle = firstCell.getCellStyle();
                                    BorderStyle borderBottom = cellStyle.getBorderBottom();
                                    BorderStyle borderRight = cellStyle.getBorderRight();
                                    if (borderBottom != null && borderBottom.getCode() != BorderStyle.NONE.getCode()) {
                                        hasBottomBorder = true;
                                    }
                                    if (borderRight != null && borderRight.getCode() != BorderStyle.NONE.getCode()) {
                                        hasRightBorder = true;
                                    }
                                }
                            }
                            if (row1.getLastCellNum() >= 0) {
                                XSSFCell lastCell = row1.getCell(rowColIndex1[0] - 1);
                                if (lastCell != null) {
                                    CellStyle cellStyle = lastCell.getCellStyle();
                                    BorderStyle borderBottom = cellStyle.getBorderBottom();
                                    BorderStyle borderRight = cellStyle.getBorderRight();
                                    if (borderBottom != null && borderBottom.getCode() != BorderStyle.NONE.getCode()) {
                                        hasBottomBorder = true;
                                    }
                                    if (borderRight != null && borderRight.getCode() != BorderStyle.NONE.getCode()) {
                                        hasRightBorder = true;
                                    }
                                }
                            }
                        }
                    }
                }
                customMercell.setHasRightBoder(hasRightBorder);
                customMercell.setHasBottomBoder(hasBottomBorder);
                lsMergeCells.add(customMercell);
            }
        }
        return lsMergeCells;
    }



    public byte[] convertV2(InputStream inputStream) throws IOException {
        ZipSecureFile.setMinInflateRatio(0.008);

        try (XSSFWorkbook workbook = new XSSFWorkbook(inputStream)) {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            // Lấy tổng số cột lớn nhất trong tất cả các sheet
            int globalColCount = 0;
            for (int s = 0; s < workbook.getNumberOfSheets(); s++) {
                XSSFSheet sheet = workbook.getSheetAt(s);
                for (int i = 0; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row != null && !isRowEmpty(row)) {
                        for (int j = row.getFirstCellNum(); j < row.getLastCellNum(); j++) {
                            Cell cell = row.getCell(j);
                            if (cell != null && cell.getCellType() != CellType.BLANK && !cell.toString().trim().isEmpty()) {
                                globalColCount = Math.max(globalColCount, j + 1);
                            }
                        }
                    }
                }
            }

            // Lấy chiều rộng cho từng cột từ sheet đầu (hoặc sheet đầu không trống)
            XSSFSheet widthSheet = workbook.getSheetAt(0);
            List<Double> collWidthLst = getCollWidth(widthSheet, globalColCount);

            float totalTableWidth = (float) collWidthLst.stream().mapToDouble(Double::doubleValue).sum();
            Rectangle pageSize = new Rectangle(totalTableWidth + MARGIN_LEFT_RIGHT * 2, PAGE_HEIGHT);

            Document document = new Document(pageSize);
            PdfWriter.getInstance(document, outputStream);
            document.setMargins(MARGIN_LEFT_RIGHT, MARGIN_LEFT_RIGHT, MARGIN_TOP_BOTTOM, MARGIN_TOP_BOTTOM);
            document.open();

            // Convert từng sheet
            for (int s = 0; s < workbook.getNumberOfSheets(); s++) {
                XSSFSheet sheet = workbook.getSheetAt(s);

                if (s > 0) {
                    document.newPage(); // chuyển trang
                }

                convertSheetToPdf(workbook, sheet, collWidthLst, globalColCount, document);
            }

            document.close();
            workbook.close();
            return outputStream.toByteArray();

        } catch (Exception e) {
            logger.error("Lỗi khi convert Excel sang PDF: ", e);
            throw new IOException("Lỗi khi convert Excel sang PDF: " + e.getMessage());
        }
    }

    private void convertSheetToPdf(XSSFWorkbook workbook, XSSFSheet sheet, List<Double> collWidthLst, int colCount, Document document) throws Exception {
        List<Double> rowHeightLst = getRowHeight(sheet, sheet.getLastRowNum() + 1);

        List<CustomMercell> customMercells = retrieveMergeCells(sheet);
        drawImage(sheet, document);

        float[] collWithInFloat = new float[collWidthLst.size()];
        for (int i = 0; i < collWithInFloat.length; i++) {
            collWithInFloat[i] = collWidthLst.get(i).floatValue();
        }

        PdfPTable table = new PdfPTable(colCount);
        table.setWidths(collWithInFloat);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10f);

        float currentHeight = 0;
        Cell cell;
        PdfPCell cellPdf;
        Row row;
        FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();

        int actualRowIndex = -1;
        for (int i = 0; i <= sheet.getLastRowNum(); i++) {
            row = sheet.getRow(i);
            if (row == null || isRowEmpty(row)) continue;
            actualRowIndex++;
            if (actualRowIndex >= rowHeightLst.size()) break;

            int rowNum = i + 1;
            float rowHeight = rowHeightLst.get(actualRowIndex).floatValue();
            currentHeight += rowHeight;

            if (currentHeight > PAGE_HEIGHT - MARGIN_TOP_BOTTOM * 2 && actualRowIndex > 0) {
                document.add(table);
                document.newPage();
                table = new PdfPTable(colCount);
                table.setWidths(collWithInFloat);
                table.setWidthPercentage(100);
                table.setSpacingBefore(15f);
                currentHeight = rowHeight;
            }

            for (int j = 0; j < colCount; j++) {
                final int cellIndex = j + 1;
                cell = row.getCell(j);
                CustomMercell findMergcell = customMercells.stream()
                        .filter(x -> x.getStartColl() <= cellIndex && x.getEndColl() >= cellIndex
                                && x.getStartRow() <= rowNum && x.getEndRow() >= rowNum)
                        .findFirst()
                        .orElse(null);

                if (cell != null) {
                    String cellValue = getCellValue(cell, evaluator);
                    // cellPdf = new PdfPCell(new Phrase(cellValue, getCellStyle(cell)));

                    Phrase phrase = new Phrase(cellValue, getCellStyle(cell));
                    phrase.setLeading(1.5f); // 1.5 = 150% line spacing

                    cellPdf = new PdfPCell(phrase);

                    // 🔥 sửa ở đây: thêm padding trên/dưới để thoáng hơn
                    cellPdf.setPaddingTop(5f);
                    cellPdf.setPaddingBottom(5f);

                    setBackgroundColor(cell, cellPdf);
                    setCellAlignment(cell, cellPdf);
                    setCellBorderOld(cell, cellPdf);
                    cellPdf.setMinimumHeight(rowHeight);

                    if (!ObjectUtils.isEmpty(customMercells)) {
                        if (findMergcell != null) {
                            if (findMergcell.getStartColl() == cellIndex && findMergcell.getStartRow() == rowNum) {
                                cellPdf.setColspan(findMergcell.getEndColl() - findMergcell.getStartColl() + 1);
                                cellPdf.setRowspan(findMergcell.getEndRow() - findMergcell.getStartRow() + 1);
                                if (findMergcell.getEndRow() != findMergcell.getStartRow()) {
                                    int cellHeight = 0;
                                    int startIdx = findMergcell.getStartRow() - 1;
                                    int endIdx = findMergcell.getEndRow() - 1;
                                    int heightIdx = actualRowIndex;
                                    for (int r = startIdx; r < endIdx && heightIdx < rowHeightLst.size(); r++) {
                                        if (!isRowEmpty(sheet.getRow(r))) {
                                            cellHeight += rowHeightLst.get(heightIdx).intValue();
                                            heightIdx++;
                                        }
                                    }
                                    cellPdf.setMinimumHeight(cellHeight);
                                }
                            } else {
                                continue;
                            }
                        }
                    }
                } else if (findMergcell == null) {
                    cellPdf = new PdfPCell(new Phrase(""));
                    cellPdf.setBorder(Rectangle.NO_BORDER);
                } else {
                    continue;
                }

                table.addCell(cellPdf);
            }
        }

        document.add(table);
    }

    private boolean isRowEmpty(Row row) {
        if (row == null) return true;
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK && !cell.toString().trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }
    private void setCellBorderOld(Cell cell, PdfPCell cellPdf) {
        CellStyle cellStyle = cell.getCellStyle();

        BorderStyle borderTop = cellStyle.getBorderTop();
        BorderStyle borderBottom = cellStyle.getBorderBottom();
        BorderStyle borderLeft = cellStyle.getBorderLeft();
        BorderStyle borderRight = cellStyle.getBorderRight();

        // Lấy màu viền
//        short topBorderColor = cellStyle.getTopBorderColor();
//        short bottomBorderColor = cellStyle.getBottomBorderColor();
//        short leftBorderColor = cellStyle.getLeftBorderColor();
//        short rightBorderColor = cellStyle.getRightBorderColor();
        boolean hasTopBorder = false, hasLeftBorder = false, hasBottomBoder = false, hasRightBorder = false;
        if (borderTop != null && borderTop.getCode() != BorderStyle.NONE.getCode()) {
            hasTopBorder = true;
        }
        if (borderBottom != null && borderBottom.getCode() != BorderStyle.NONE.getCode()) {
            hasBottomBoder = true;
        }
        if (borderLeft != null && borderLeft.getCode() != BorderStyle.NONE.getCode()) {
            hasLeftBorder = true;
        }
        if (borderRight != null && borderRight.getCode() != BorderStyle.NONE.getCode()) {
            hasRightBorder = true;
        }
        cellPdf.setBorder(Rectangle.NO_BORDER);
        if (hasTopBorder || hasLeftBorder || hasBottomBoder || hasRightBorder) {
            cellPdf.setBorder(Rectangle.BOX);
            cellPdf.setBorderWidthTop(hasTopBorder ? 0.5f : 0f);
            cellPdf.setBorderWidthBottom(hasBottomBoder ? 0.5f : 0f);
            cellPdf.setBorderWidthLeft(hasLeftBorder ? 0.5f : 0f);
            cellPdf.setBorderWidthRight(hasRightBorder ? 0.5f : 0f);
            if (hasTopBorder) cellPdf.setBorderColorTop(java.awt.Color.BLACK);
            else cellPdf.setBorderColorTop(java.awt.Color.WHITE);
            if (hasBottomBoder) cellPdf.setBorderColorBottom(java.awt.Color.BLACK);
            else cellPdf.setBorderColorBottom(java.awt.Color.WHITE);
            if (hasLeftBorder) cellPdf.setBorderColorLeft(java.awt.Color.BLACK);
            else cellPdf.setBorderColorLeft(java.awt.Color.WHITE);
            if (hasRightBorder) cellPdf.setBorderColorRight(java.awt.Color.BLACK);
            else cellPdf.setBorderColorRight(java.awt.Color.WHITE);
        }
    }

}

