package com.smart.common.utils.xlsx2pdf;

import java.awt.*;
import java.util.regex.Pattern;
//huydq - SSV - 21/05
/**
 * @author huydq
 * @date 5/19/2025
 */
public class CellUtil {
    public static int[] getRowColIndex(String cellRef) {
        if (cellRef != null && cellRef.trim().length() > 0) {
            Pattern regex = Pattern.compile("[A-Za-z]+[0-9]+");
            if (regex.matcher(cellRef).matches()) {
                cellRef = cellRef.trim().toUpperCase();
                int rowIndex = 0;
                int colIndex = 0;

                int i = 0;
                while (i < cellRef.length() && Character.isLetter(cellRef.charAt(i))) {
                    colIndex = colIndex * 26 + (cellRef.charAt(i) - 'A' + 1);
                    i++;
                }
                rowIndex = Integer.parseInt(cellRef.substring(i));

                return new int[]{colIndex, rowIndex};
            }
        }
        return new int[]{};
    }

    public static Color getAWTColor(short index) {
        // Chuyển đổi IndexedColors sang Color
        switch (index) {
            case 0:
                return new Color(0, 0, 0); // BLACK1
            case 1:
                return new Color(255, 255, 255); // WHITE1
            case 2:
                return new Color(255, 0, 0); // RED1
            case 3:
                return new Color(0, 255, 0); // BRIGHT_GREEN1
            case 4:
                return new Color(0, 0, 255); // BLUE1
            case 5:
                return new Color(255, 255, 0); // YELLOW1
            case 6:
                return new Color(255, 192, 203); // PINK1
            case 7:
                return new Color(64, 224, 208); // TURQUOISE1
            case 8:
                return Color.BLACK;
            case 9:
                return Color.WHITE;
            case 10:
                return Color.RED;
            case 11:
                return Color.GREEN;
            case 12:
                return Color.BLUE;
            case 13:
                return Color.YELLOW;
            case 14:
                return Color.PINK;
            case 15:
                return Color.CYAN;
            case 16:
                return new Color(139, 0, 0); // DARK_RED
            case 17:
                return new Color(0, 128, 0); // GREEN
            case 18:
                return new Color(0, 0, 139); // DARK_BLUE
            case 19:
                return new Color(184, 134, 11); // DARK_YELLOW
            case 20:
                return new Color(138, 43, 226); // VIOLET
            case 21:
                return new Color(0, 128, 128); // TEAL
            case 22:
                return new Color(192, 192, 192); // GREY_25_PERCENT
            case 23:
                return new Color(128, 128, 128); // GREY_50_PERCENT
            case 24:
                return new Color(100, 149, 237); // CORNFLOWER_BLUE
            case 25:
                return new Color(128, 0, 0); // MAROON
            case 26:
                return new Color(255, 250, 205); // LEMON_CHIFFON
            case 27:
                return new Color(175, 238, 238); // LIGHT_TURQUOISE1
            case 28:
                return new Color(218, 112, 214); // ORCHID
            case 29:
                return new Color(255, 127, 80); // CORAL
            case 30:
                return new Color(65, 105, 225); // ROYAL_BLUE
            case 31:
                return new Color(173, 216, 230); // LIGHT_CORNFLOWER_BLUE
            default:
                return Color.BLACK;
        }
    }
}
