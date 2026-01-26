package com.smart.disposal_usage.util;

import org.apache.logging.log4j.util.Strings;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;

public class DisposalDateUtils {
    public static final String FORMAT_DATE_HH_MM_SS_DD_MM_YYYY = "HHmmssddMMyyyy";
    public static final String FORMAT_DATE_DD_MM_YYYY_HH_MM_SS = "dd-MM-yyyy HH:mm:ss";
    public static final String FORMAT_DATE_DD_MM_YYYY = "dd/MM/yyyy";
    public static final String FORMAT_DATE_DDMMYYYY = "ddMMyyyy";
    public static final String FORMAT_DATE_YY = "yy";
    public static final String FORMAT_DATE_YYYY_MM_DD = "yyyy-MM-dd";
    public static final String FORMAT_DATE_YYYY_MM_DD_HH_MM_SS_Z = "yyyy-MM-dd'T'HH:mm:ss'Z'";
    public static final String FORMAT_DATE_YYYY_MM_DD_HH_MM_SS_SSSSSS = "yyyy-MM-dd HH:mm:ss.SSSSSS";
    public static final String FORMAT_DATE_HH_MM_DD_MM_YYYY = "HH:mm dd/MM/yyyy";
    public static final String FORMAT_DATE_YY_MM_DD_HH_MM = "yyMMddHHmm";

    public static Date convertStringToDate(String date, String formatPattern) {
        if (date == null || date.isEmpty()) {
            return null;
        }
        try {
            String pattern = formatPattern == null ? FORMAT_DATE_DD_MM_YYYY : formatPattern;
            SimpleDateFormat dateFormat = new SimpleDateFormat(pattern);
            return dateFormat.parse(date);
        } catch (Exception e) {
            return null;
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

    public static Instant roundToStartOfDay(LocalDate localDate) {
        if (Objects.nonNull(localDate)) {
            Date date = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            return calendar.toInstant();
        }
        return null;
    }

    public static Instant roundToEndOfDay(LocalDate localDate) {
        if (Objects.nonNull(localDate)) {
            Date date = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.set(Calendar.HOUR_OF_DAY, 23);
            calendar.set(Calendar.MINUTE, 59);
            calendar.set(Calendar.SECOND, 59);
            calendar.set(Calendar.MILLISECOND, 999);
            return calendar.toInstant();
        }
        return null;
    }

    public static Instant roundToStartOfDay(Date date) {
        if (Objects.nonNull(date)) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            return calendar.toInstant();
        }
        return null;
    }

    public static Instant roundToEndOfDay(Date date) {
        if (Objects.nonNull(date)) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.set(Calendar.HOUR_OF_DAY, 23);
            calendar.set(Calendar.MINUTE, 59);
            calendar.set(Calendar.SECOND, 59);
            calendar.set(Calendar.MILLISECOND, 999);
            return calendar.toInstant();
        }
        return null;
    }

}
