package com.smart.client.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class DateUtils {

    private DateUtils() {
        throw new IllegalStateException("Utility class");
    }

    public static final String FORMAT_DATE_HH_MM_SS_DD_MM_YYYY = "HHmmssddMMyyyy";
    public static final String FORMAT_DATE_DD_MM_YYYY_HH_MM_SS = "dd-MM-yyyy HH:mm:ss";
    public static final String FORMAT_DATE_DD_MM_YYYY = "dd/MM/yyyy";
    public static final String FORMAT_DATE_DDMMYYYY = "ddMMyyyy";
    public static final String FORMAT_DATE_YY = "yy";
    public static final String FORMAT_DATE_YYYY_MM_DD = "yyyy-MM-dd";
    public static final String FORMAT_DATE_YYYY_MM_DD_HH_MM_SS_Z = "yyyy-MM-dd'T'HH:mm:ss'Z'";
    public static final String FORMAT_DATE_FORMAT_TIME_ZONE_7_PLUS = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
    public static final String FORMAT_DATE_YYYY_MM_DD_HH_MM_SS_SSSSSS = "yyyy-MM-dd HH:mm:ss.SSSSSS";
    public static final String FORMAT_DATE_HH_MM_DD_MM_YYYY = "HH:mm dd/MM/yyyy";
    public static final String FORMAT_DATE_YY_MM_DD_HH_MM = "yyMMddHHmm";

    public static Date convertStringToDate(String date, String formatPattern) throws ParseException {
        if (date == null || date.isEmpty()) {
            return null;
        } else {
            String pattern = formatPattern == null ? FORMAT_DATE_DD_MM_YYYY : formatPattern;
            SimpleDateFormat dateFormat = new SimpleDateFormat(pattern);
            return dateFormat.parse(date);
        }
    }

    public static String convertDateToStringFormat(Date date, String format) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(format);
        return dateFormat.format(date);
    }

    public static String convertLocalDateToStringFormat(LocalDate localDate, String format) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        return localDate.format(formatter);
    }

    public static LocalDateTime convertDateToLocalDateTime(Date date) {
        if (date == null) {
            return null;
        }
        Instant instant = date.toInstant();
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }

    public static String formatDateToString(LocalDate date) {
        if (date == null) {
            return null;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(FORMAT_DATE_DD_MM_YYYY);
        return date.format(formatter);
    }

    public static String formatDate(String dateStr,
                                    DateTimeFormatter inputFmt,
                                    DateTimeFormatter outputFmt) {
        LocalDate date = LocalDate.parse(dateStr, inputFmt);
        return date.format(outputFmt);
    }
}
