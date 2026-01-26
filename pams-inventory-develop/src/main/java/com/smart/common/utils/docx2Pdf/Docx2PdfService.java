package com.smart.common.utils.docx2Pdf;
import com.lowagie.text.Document;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

@Service
public class Docx2PdfService {

    public byte[] convertToPdf(InputStream docxInput) throws Exception {
        XWPFDocument document = new XWPFDocument(docxInput);
        formatDocx(document);

        Document pdfDoc = new Document(PageSize.A3);
        ByteArrayOutputStream pdfOutput = new ByteArrayOutputStream();
        PdfWriter.getInstance(pdfDoc, pdfOutput);
        pdfDoc.open();

        InputStream fontStream = getClass().getClassLoader().getResourceAsStream("fonts/times.ttf");
        InputStream boldFontStream = getClass().getClassLoader().getResourceAsStream("fonts/timesbd.ttf");
        if (fontStream == null || boldFontStream == null) {
            throw new RuntimeException("Font files (times.ttf or timesbd.ttf) not found in classpath");
        }
        BaseFont baseFont = BaseFont.createFont("times.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, fontStream.readAllBytes(), null);
        BaseFont boldBaseFont = BaseFont.createFont("timesbd.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, boldFontStream.readAllBytes(), null);
        Font timesNewRoman = new Font(baseFont, 11, Font.NORMAL);
        Font timesNewRomanBold = new Font(boldBaseFont, 11, Font.BOLD);

        for (IBodyElement element : document.getBodyElements()) {
            if (element instanceof XWPFParagraph) {
                XWPFParagraph paragraph = (XWPFParagraph) element;
                processParagraph(paragraph, pdfDoc, timesNewRoman, timesNewRomanBold);
            } else if (element instanceof XWPFTable) {
                XWPFTable table = (XWPFTable) element;
                if (!isTableHidden(table)) {
                    processTable(table, pdfDoc, timesNewRoman, timesNewRomanBold);
                }
            }
        }

        pdfDoc.close();
        document.close();
        fontStream.close();
        boldFontStream.close();

        return pdfOutput.toByteArray();
    }
    private void processParagraph(XWPFParagraph paragraph, Document pdfDoc, Font normalFont, Font boldFont) throws Exception {
        StringBuilder text = new StringBuilder();
        boolean hasContent = false;

        for (XWPFRun run : paragraph.getRuns()) {
            String runText = run.getText(0);
            if (runText != null && !runText.trim().isEmpty()) {
                text.append(runText);
                hasContent = true;
            }
            for (XWPFPicture picture : run.getEmbeddedPictures()) {
                byte[] imgData = picture.getPictureData().getData();
                Image img = Image.getInstance(imgData);
                img.scaleToFit(100, 100);
                pdfDoc.add(img);
                hasContent = true;
            }
        }

        if (hasContent && text.length() > 0) {
            Paragraph pdfParagraph = new Paragraph();
            switch (paragraph.getAlignment()) {
                case CENTER:
                    pdfParagraph.setAlignment(Element.ALIGN_CENTER);
                    break;
                case RIGHT:
                    pdfParagraph.setAlignment(Element.ALIGN_RIGHT);
                    break;
                default:
                    pdfParagraph.setAlignment(Element.ALIGN_LEFT);
            }

            for (XWPFRun run : paragraph.getRuns()) {
                String runText = run.getText(0);
                if (runText != null && !runText.isEmpty()) {
                    Font baseFont = run.isBold() ? new Font(boldFont) : new Font(normalFont);
                    int style = run.isBold() ? Font.BOLD : Font.NORMAL;
                    if (run.isItalic()) {
                        style = run.isBold() ? Font.BOLDITALIC : Font.ITALIC;
                    }
                    Font font = new Font(baseFont.getBaseFont(), baseFont.getSize(), style);
                    String colorHex = run.getColor();
                    if (colorHex != null && !colorHex.isEmpty()) {
                        Color color = getColorFromHex(colorHex);
                        font.setColor(color.getRed(), color.getGreen(), color.getBlue());
                    }
                    pdfParagraph.add(new Chunk(runText, font));
                }
            }

            pdfDoc.add(pdfParagraph);
        }
    }

    private void processTable(XWPFTable table, Document pdfDoc, Font normalFont, Font boldFont) throws Exception {
        int numCols = table.getRow(0).getTableCells().size();
        PdfPTable pdfTable = new PdfPTable(numCols);
        pdfTable.setWidthPercentage(100);

        float[] columnWidths = calculateColumnWidths(table);
        if (columnWidths != null) {
            pdfTable.setWidths(columnWidths);
        }

        boolean hasVisibleBorder = true;
        CTTblPr tblPr = table.getCTTbl().getTblPr();
        if (tblPr != null && tblPr.getTblBorders() != null) {
            CTTblBorders borders = tblPr.getTblBorders();
            hasVisibleBorder =
                    (borders.isSetTop() && borders.getTop().getVal() != STBorder.NONE && borders.getTop().getVal() != STBorder.NIL) ||
                            (borders.isSetBottom() && borders.getBottom().getVal() != STBorder.NONE && borders.getBottom().getVal() != STBorder.NIL) ||
                            (borders.isSetLeft() && borders.getLeft().getVal() != STBorder.NONE && borders.getLeft().getVal() != STBorder.NIL) ||
                            (borders.isSetRight() && borders.getRight().getVal() != STBorder.NONE && borders.getRight().getVal() != STBorder.NIL) ||
                            (borders.isSetInsideH() && borders.getInsideH().getVal() != STBorder.NONE && borders.getInsideH().getVal() != STBorder.NIL) ||
                            (borders.isSetInsideV() && borders.getInsideV().getVal() != STBorder.NONE && borders.getInsideV().getVal() != STBorder.NIL);
        }

        if (!hasVisibleBorder) {
            pdfTable.getDefaultCell().setBorder(Rectangle.NO_BORDER);
            pdfTable.setSpacingBefore(0f);
            pdfTable.setSpacingAfter(0f);
        } else {
            pdfTable.getDefaultCell().setBorder(Rectangle.BOX);
        }

        for (XWPFTableRow row : table.getRows()) {
            for (XWPFTableCell cell : row.getTableCells()) {
                PdfPCell pdfCell = new PdfPCell();
                if (!hasVisibleBorder) {
                    pdfCell.setBorder(Rectangle.NO_BORDER);
                }
                pdfCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                for (XWPFParagraph cellPara : cell.getParagraphs()) {
                    StringBuilder cellText = new StringBuilder();
                    boolean hasCellContent = false;

                    for (XWPFRun run : cellPara.getRuns()) {
                        String runText = run.getText(0);
                        if (runText != null && !runText.trim().isEmpty()) {
                            cellText.append(runText);
                            hasCellContent = true;
                        }
                        for (XWPFPicture picture : run.getEmbeddedPictures()) {
                            byte[] imgData = picture.getPictureData().getData();
                            Image img = Image.getInstance(imgData);
                            img.scaleToFit(50, 50);
                            pdfCell.addElement(img);
                            hasCellContent = true;
                        }
                    }

                    if (hasCellContent && cellText.length() > 0) {
                        Paragraph cellContent = new Paragraph();
                        cellContent.setAlignment(Element.ALIGN_CENTER);
                        for (XWPFRun run : cellPara.getRuns()) {
                            String runText = run.getText(0);
                            if (runText != null && !runText.isEmpty()) {
                                Font baseFont = run.isBold() ? new Font(boldFont) : new Font(normalFont);
                                int style = run.isBold() ? Font.BOLD : Font.NORMAL;
                                if (run.isItalic()) {
                                    style = run.isBold() ? Font.BOLDITALIC : Font.ITALIC;
                                }
                                Font font = new Font(baseFont.getBaseFont(), baseFont.getSize(), style);
                                String colorHex = run.getColor();
                                if (colorHex != null && !colorHex.isEmpty()) {
                                    Color color = getColorFromHex(colorHex);
                                    font.setColor(color.getRed(), color.getGreen(), color.getBlue());
                                }
                                cellContent.add(new Chunk(runText, font));
                            }
                        }
                        pdfCell.addElement(cellContent);
                    }
                }
                pdfTable.addCell(pdfCell);
            }
        }

        pdfDoc.add(pdfTable);
    }
    private Color getColorFromHex(String colorHex) {
        try {
            if (colorHex != null && colorHex.matches("[0-9A-Fa-f]{6}")) {
                int r = Integer.parseInt(colorHex.substring(0, 2), 16);
                int g = Integer.parseInt(colorHex.substring(2, 4), 16);
                int b = Integer.parseInt(colorHex.substring(4, 6), 16);
                return new Color(r, g, b);
            }
        } catch (Exception e) {
            System.err.println("Invalid color hex: " + colorHex);
        }
        return Color.BLACK; // Màu mặc định nếu không phân tích được
    }
    private boolean isTableHidden(XWPFTable table) {
        CTTblPr tblPr = table.getCTTbl().getTblPr();
        if (tblPr != null && tblPr.getTblBorders() != null) {
            CTTblBorders borders = tblPr.getTblBorders();
            boolean hasVisibleBorder =
                    (borders.isSetTop() && borders.getTop().getVal() != STBorder.NONE && borders.getTop().getVal() != STBorder.NIL) ||
                            (borders.isSetBottom() && borders.getBottom().getVal() != STBorder.NONE && borders.getBottom().getVal() != STBorder.NIL) ||
                            (borders.isSetLeft() && borders.getLeft().getVal() != STBorder.NONE && borders.getLeft().getVal() != STBorder.NIL) ||
                            (borders.isSetRight() && borders.getRight().getVal() != STBorder.NONE && borders.getRight().getVal() != STBorder.NIL) ||
                            (borders.isSetInsideH() && borders.getInsideH().getVal() != STBorder.NONE && borders.getInsideH().getVal() != STBorder.NIL) ||
                            (borders.isSetInsideV() && borders.getInsideV().getVal() != STBorder.NONE && borders.getInsideV().getVal() != STBorder.NIL);
            if (!hasVisibleBorder) {
                boolean hasVisibleContent = false;
                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        for (XWPFParagraph para : cell.getParagraphs()) {
                            if (!para.getText().trim().isEmpty()) {
                                hasVisibleContent = true;
                                break;
                            }
                            for (XWPFRun run : para.getRuns()) {
                                if (!run.getEmbeddedPictures().isEmpty()) {
                                    hasVisibleContent = true;
                                    break;
                                }
                            }
                        }
                        if (hasVisibleContent) break;
                    }
                    if (hasVisibleContent) break;
                }
                return !hasVisibleContent;
            }
        }
        return false;
    }

    private float[] calculateColumnWidths(XWPFTable table) {
        List<Float> widths = new ArrayList<>();
        float totalWidth = 0;

        XWPFTableRow firstRow = table.getRow(0);
        for (XWPFTableCell cell : firstRow.getTableCells()) {
            CTTc ctTc = cell.getCTTc();
            CTTcPr tcPr = ctTc.isSetTcPr() ? ctTc.getTcPr() : null;
            float cellWidth = 5000; // Increased default width to 5000 DXA
            if (tcPr != null && tcPr.isSetTcW()) {
                CTTblWidth tcW = tcPr.getTcW();
                if (tcW.isSetW() && tcW.getW() != null) {
                    Object widthObj = tcW.getW();
                    if (tcW.getType() == STTblWidth.DXA) {
                        if (widthObj instanceof BigInteger) {
                            cellWidth = ((BigInteger) widthObj).floatValue() * 1.5f; // Increase by 50%
                        } else if (widthObj instanceof String) {
                            try {
                                cellWidth = Float.parseFloat((String) widthObj) * 1.5f;
                            } catch (NumberFormatException e) {
                                System.err.println("Invalid DXA width: " + widthObj);
                            }
                        }
                    } else if (tcW.getType() == STTblWidth.PCT) {
                        if (widthObj instanceof BigInteger) {
                            cellWidth = ((BigInteger) widthObj).floatValue() * 75 / 5000; // Increase PCT conversion
                        } else if (widthObj instanceof String) {
                            try {
                                cellWidth = Float.parseFloat((String) widthObj) * 75 / 5000;
                            } catch (NumberFormatException e) {
                                System.err.println("Invalid PCT width: " + widthObj);
                            }
                        }
                    }
                }
            }
            // Adjust width based on content length (approximate)
            String maxText = getMaxTextLength(cell);
            if (maxText != null) {
                float contentWidth = maxText.length() * 200; // Rough estimate: 200 DXA per character
                cellWidth = Math.max(cellWidth, contentWidth);
            }
            widths.add(cellWidth);
            totalWidth += cellWidth;
        }

        float[] relativeWidths = new float[widths.size()];
        for (int i = 0; i < widths.size(); i++) {
            relativeWidths[i] = (widths.get(i) / totalWidth) * 100;
        }

        return relativeWidths;
    }

    private String getMaxTextLength(XWPFTableCell cell) {
        String maxText = "";
        for (XWPFParagraph para : cell.getParagraphs()) {
            for (XWPFRun run : para.getRuns()) {
                String runText = run.getText(0);
                if (runText != null && runText.length() > maxText.length()) {
                    maxText = runText;
                }
            }
        }
        return maxText.isEmpty() ? null : maxText;
    }

    private void formatDocx(XWPFDocument document) {
        for (XWPFTable table : document.getTables()) {
            table.setWidth("100%");

            for (XWPFTableRow row : table.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    for (XWPFParagraph paragraph : cell.getParagraphs()) {
                        paragraph.setAlignment(ParagraphAlignment.CENTER);
                        for (XWPFRun run : paragraph.getRuns()) {
                            run.setFontFamily("Times New Roman");
                            run.setFontSize(11);
                        }
                    }

                    CTTc ctTc = cell.getCTTc();
                    CTTcPr tcPr = ctTc.isSetTcPr() ? ctTc.getTcPr() : ctTc.addNewTcPr();
                    CTTblWidth tcw = tcPr.isSetTcW() ? tcPr.getTcW() : tcPr.addNewTcW();
                    tcw.setType(STTblWidth.DXA);
                    tcw.setW(BigInteger.valueOf(5000)); // Increased default cell width

                    if (tcPr.isSetNoWrap()) {
                        tcPr.unsetNoWrap();
                    }
                }
            }
        }
    }
}