package com.smart.inventory.dto.excel;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

@Getter
@Setter
@NoArgsConstructor
public class ExcelStyleDto {
    private BorderStyle borderStyle;
    private BorderStyle borderTop;
    private BorderStyle borderBottom;
    private BorderStyle borderLeft;
    private BorderStyle borderRight;
    private HorizontalAlignment horizontalAlignment;
    private VerticalAlignment verticalAlignment;
    private XSSFColor fillForegroundColor;
    private XSSFColor textColor;
    private Boolean isBold;
    private Boolean isWarpText;
    private Integer columnWidth;
    private Short rowHeight;

    public XSSFCellStyle toXSSFCellStyle(XSSFWorkbook workbook, XSSFCellStyle oldStyle) {
        XSSFCellStyle style = workbook.createCellStyle();
        if (oldStyle != null) {
            style.cloneStyleFrom(oldStyle);
        }
        if (fillForegroundColor != null) {
            style.setFillForegroundColor(fillForegroundColor);
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
        if (borderStyle != null) {
            style.setBorderTop(borderStyle);
            style.setBorderBottom(borderStyle);
            style.setBorderLeft(borderStyle);
            style.setBorderRight(borderStyle);
        }
        if (borderTop != null) {
            style.setBorderTop(borderTop);
        }
        if (borderBottom != null) {
            style.setBorderBottom(borderBottom);
        }
        if (borderLeft != null) {
            style.setBorderLeft(borderLeft);
        }
        if (borderRight != null) {
            style.setBorderRight(borderRight);
        }
        if (horizontalAlignment != null) {
            style.setAlignment(horizontalAlignment);
        }
        if (verticalAlignment != null) {
            style.setVerticalAlignment(verticalAlignment);
        }
        XSSFFont oldFont = style.getFont();
        XSSFFont font = workbook.createFont();
        font.setBold(Boolean.TRUE.equals(isBold));
        font.setFamily(oldFont.getFamily());
        font.setFontName(oldFont.getFontName());
        font.setFontHeight(oldFont.getFontHeight());
        if(textColor != null) {
            font.setColor(textColor);
        }
        style.setFont(font);
        style.setWrapText(Boolean.TRUE.equals(isWarpText));
        return style;
    }
}
