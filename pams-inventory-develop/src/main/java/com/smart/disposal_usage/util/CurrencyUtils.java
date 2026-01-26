package com.smart.disposal_usage.util;

import org.apache.logging.log4j.util.Strings;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Objects;

public class CurrencyUtils {


    // Mảng chứa tên của các đơn vị số
    private static final String[] units = {"", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín"};
    private static final String[] scales = {"", "nghìn", "triệu", "tỷ"};

    private static final DecimalFormat decimalFormat = new DecimalFormat("#,###.00");

    /**
     * Định dạng Double thành text với dấu phẩy ngăn cách hàng nghìn
     * và dấu chấm ngăn cách hàng thập phân trong java !
     *
     * @param number
     * @return
     */
    public static String convertNumberToCurrency(double number) {
        try {
            return decimalFormat.format(number);
        } catch (Exception e) {
            return Double.toString(number);
        }
    }

    public static String convertNumberToCurrency(long number) {
        try {
            return decimalFormat.format(number);
        } catch (Exception e) {
            return Double.toString(number);
        }
    }

    public static String convertNumberToCurrency(BigDecimal number, DecimalFormat format) {
        if (Objects.nonNull(number)) {
            try {
                if (Objects.nonNull(format)) {
                    return format.format(number);
                } else {
                    return decimalFormat.format(number);
                }
            } catch (Exception e) {
                return number.toString();
            }
        }
        return "";
    }

    public static String convertNumberToCurrencyText(double number) {
        if (number == 0) {
            return "Không";
        }

        StringBuilder result = new StringBuilder();

        // Chuyển thành số nguyên lớn
        long integerPart = (long) number;

        // Chia nhỏ số thành các nhóm ba chữ số từ phải sang trái
        int scaleIndex = 0;
        while (integerPart > 0) {
            int group = (int) (integerPart % 1000); // Lấy 3 chữ số cuối
            if (group > 0) {
                String groupText = processGroup(group);
                if (!groupText.isEmpty()) {
                    result.insert(0, groupText + " " + scales[scaleIndex] + " ");
                }
            }
            integerPart /= 1000; // Bỏ 3 chữ số cuối
            scaleIndex++;
        }

        return capitalizeFirstLetter(result.toString().trim()); /// HOANNNT - SSVN - 09/05 capitalizeFirstLetter
    }

    // Xử lý một nhóm ba chữ số
    private static String processGroup(int number) {
        StringBuilder groupText = new StringBuilder();

        int hundreds = number / 100; // Hàng trăm
        int tens = (number % 100) / 10; // Hàng chục
        int unitsPlace = number % 10; // Hàng đơn vị

        if (hundreds > 0) {
            groupText.append(units[hundreds]).append(" trăm ");
        }

        if (tens > 1) {
            groupText.append(units[tens]).append(" mươi ");
        } else if (tens == 1) {
            groupText.append("mười ");
        } else if (hundreds > 0 && unitsPlace > 0) {
            groupText.append("linh ");
        }

        if (unitsPlace > 0) {
            if (tens > 1 && unitsPlace == 5) {
                groupText.append("lăm");
            } else if (tens >= 1 && unitsPlace == 1) {
                groupText.append("mốt");
            } else {
                groupText.append(units[unitsPlace]);
            }
        }

        return groupText.toString().trim();
    }

    /// HOANNNT - SSVN - 09/05 capitalizeFirstLetter
    public static String capitalizeFirstLetter(String input) {
        if (Strings.isBlank(input)) return input;

        return input.substring(0, 1).toUpperCase() + input.substring(1);
    }

    public static String convertNumberToCurrencyText(BigDecimal number) {
        if (BigDecimal.ZERO.compareTo(number) == 0) {
            return "Không";
        }

        StringBuilder result = new StringBuilder();

        // Chuyển thành số nguyên lớn
        long integerPart = number.setScale(0, RoundingMode.HALF_UP).longValue();

        // Chia nhỏ số thành các nhóm ba chữ số từ phải sang trái
        int scaleIndex = 0;
        while (integerPart > 0) {
            int group = (int) (integerPart % 1000); // Lấy 3 chữ số cuối
            if (group > 0) {
                String groupText = processGroup(group);
                if (!groupText.isEmpty()) {
                    result.insert(0, groupText + " " + scales[scaleIndex] + " ");
                }
            }
            integerPart /= 1000; // Bỏ 3 chữ số cuối
            scaleIndex++;
        }

        return capitalizeFirstLetter(result.toString().trim()); /// HOANNNT - SSVN - 09/05 capitalizeFirstLetter
    }

}
