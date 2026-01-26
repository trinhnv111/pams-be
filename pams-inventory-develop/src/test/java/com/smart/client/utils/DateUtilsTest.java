package com.smart.client.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class DateUtilsTest {


    @Test
    @DisplayName("convertStringToDate with valid date and format should return Date")
    void convertStringToDate_WithValidDateAndFormat_ShouldReturnDate() throws ParseException {
        // Given
        String dateString = "15/12/2023";
        String format = DateUtils.FORMAT_DATE_DD_MM_YYYY;

        // When
        Date result = DateUtils.convertStringToDate(dateString, format);

        // Then
        assertNotNull(result);

        // Verify by converting back to string
        String convertedBack = DateUtils.convertDateToStringFormat(result, format);
        assertEquals(dateString, convertedBack);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("convertStringToDate with null or empty date should return null")
    void convertStringToDate_WithNullOrEmptyDate_ShouldReturnNull(String dateString) throws ParseException {
        // When
        Date result = DateUtils.convertStringToDate(dateString, DateUtils.FORMAT_DATE_DD_MM_YYYY);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("convertStringToDate with null format should use default format")
    void convertStringToDate_WithNullFormat_ShouldUseDefaultFormat() throws ParseException {
        // Given
        String dateString = "15/12/2023";

        // When
        Date result = DateUtils.convertStringToDate(dateString, null);

        // Then
        assertNotNull(result);

        // Should work with default format (dd/MM/yyyy)
        String convertedBack = DateUtils.convertDateToStringFormat(result, DateUtils.FORMAT_DATE_DD_MM_YYYY);
        assertEquals(dateString, convertedBack);
    }

    @Test
    @DisplayName("convertStringToDate with invalid date should throw ParseException")
    void convertStringToDate_WithInvalidDate_ShouldThrowParseException() {
        // Given
        String invalidDate = "invalid-date";
        String format = DateUtils.FORMAT_DATE_DD_MM_YYYY;

        // When & Then
        assertThrows(ParseException.class,
                () -> DateUtils.convertStringToDate(invalidDate, format));
    }

    @Test
    @DisplayName("convertStringToDate with mismatched format should throw ParseException")
    void convertStringToDate_WithMismatchedFormat_ShouldThrowParseException() {
        // Given
        String dateString = "15/12/2023"; // dd/MM/yyyy format
        String wrongFormat = DateUtils.FORMAT_DATE_YYYY_MM_DD; // yyyy-MM-dd format

        // When & Then
        assertThrows(ParseException.class,
                () -> DateUtils.convertStringToDate(dateString, wrongFormat));
    }

    @Test
    @DisplayName("convertDateToStringFormat should format date correctly")
    void convertDateToStringFormat_ShouldFormatDateCorrectly() throws ParseException {
        // Given
        String expectedDateString = "15-12-2023 14:30:45";
        String format = DateUtils.FORMAT_DATE_DD_MM_YYYY_HH_MM_SS;
        Date date = DateUtils.convertStringToDate("15-12-2023 14:30:45", format);

        // When
        String result = DateUtils.convertDateToStringFormat(date, format);

        // Then
        assertEquals(expectedDateString, result);
    }

    @Test
    @DisplayName("convertDateToStringFormat with different formats should work correctly")
    void convertDateToStringFormat_WithDifferentFormats_ShouldWorkCorrectly() throws ParseException {
        // Given
        Date date = DateUtils.convertStringToDate("15/12/2023", DateUtils.FORMAT_DATE_DD_MM_YYYY);

        // Test multiple formats
        String[] formats = {
                DateUtils.FORMAT_DATE_DD_MM_YYYY,
                DateUtils.FORMAT_DATE_DDMMYYYY,
                DateUtils.FORMAT_DATE_YYYY_MM_DD,
                DateUtils.FORMAT_DATE_HH_MM_DD_MM_YYYY
        };

        for (String format : formats) {
            // When
            String result = DateUtils.convertDateToStringFormat(date, format);

            // Then
            assertNotNull(result);
            assertFalse(result.isEmpty());
        }
    }

    @Test
    @DisplayName("convertLocalDateToStringFormat should format LocalDate correctly")
    void convertLocalDateToStringFormat_ShouldFormatLocalDateCorrectly() {
        // Given
        LocalDate localDate = LocalDate.of(2023, 12, 15);
        String format = DateUtils.FORMAT_DATE_DD_MM_YYYY;
        String expected = "15/12/2023";

        // When
        String result = DateUtils.convertLocalDateToStringFormat(localDate, format);

        // Then
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("convertLocalDateToStringFormat with different formats should work correctly")
    void convertLocalDateToStringFormat_WithDifferentFormats_ShouldWorkCorrectly() {
        // Given
        LocalDate localDate = LocalDate.of(2023, 12, 15);

        // Test data: format -> expected result
        String[][] testCases = {
                {DateUtils.FORMAT_DATE_DD_MM_YYYY, "15/12/2023"},
                {DateUtils.FORMAT_DATE_DDMMYYYY, "15122023"},
                {DateUtils.FORMAT_DATE_YYYY_MM_DD, "2023-12-15"},
                {DateUtils.FORMAT_DATE_YY, "23"}
        };

        for (String[] testCase : testCases) {
            String format = testCase[0];
            String expected = testCase[1];

            // When
            String result = DateUtils.convertLocalDateToStringFormat(localDate, format);

            // Then
            assertEquals(expected, result,
                    String.format("Failed for format: %s", format));
        }
    }

    @Test
    @DisplayName("convertDateToLocalDateTime should convert Date to LocalDateTime correctly")
    void convertDateToLocalDateTime_ShouldConvertCorrectly() throws ParseException {
        // Given
        String dateString = "15-12-2023 14:30:45";
        Date date = DateUtils.convertStringToDate(dateString, DateUtils.FORMAT_DATE_DD_MM_YYYY_HH_MM_SS);

        // When
        LocalDateTime result = DateUtils.convertDateToLocalDateTime(date);

        // Then
        assertNotNull(result);
        assertEquals(2023, result.getYear());
        assertEquals(12, result.getMonthValue());
        assertEquals(15, result.getDayOfMonth());
        assertEquals(14, result.getHour());
        assertEquals(30, result.getMinute());
        assertEquals(45, result.getSecond());
    }

    @Test
    @DisplayName("convertDateToLocalDateTime with null date should return null")
    void convertDateToLocalDateTime_WithNullDate_ShouldReturnNull() {
        // When
        LocalDateTime result = DateUtils.convertDateToLocalDateTime(null);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("formatDateToString should format LocalDate to default format")
    void formatDateToString_ShouldFormatToDefaultFormat() {
        // Given
        LocalDate localDate = LocalDate.of(2023, 12, 15);
        String expected = "15/12/2023";

        // When
        String result = DateUtils.formatDateToString(localDate);

        // Then
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("formatDateToString with null LocalDate should return null")
    void formatDateToString_WithNullLocalDate_ShouldReturnNull() {
        // When
        String result = DateUtils.formatDateToString(null);

        // Then
        assertNull(result);
    }

    @ParameterizedTest
    @MethodSource("provideDateFormatsAndValues")
    @DisplayName("convertStringToDate and convertDateToStringFormat should be reversible")
    void convertStringToDateAndConvertDateToStringFormat_ShouldBeReversible(
            String dateString, String format) throws ParseException {
        // When
        Date date = DateUtils.convertStringToDate(dateString, format);
        String convertedBack = DateUtils.convertDateToStringFormat(date, format);

        // Then
        assertEquals(dateString, convertedBack,
                String.format("Failed for format: %s, date: %s", format, dateString));
    }

    private static Stream<Arguments> provideDateFormatsAndValues() {
        return Stream.of(
                Arguments.of("15/12/2023", DateUtils.FORMAT_DATE_DD_MM_YYYY),
                Arguments.of("15122023", DateUtils.FORMAT_DATE_DDMMYYYY),
                Arguments.of("2023-12-15", DateUtils.FORMAT_DATE_YYYY_MM_DD),
                Arguments.of("23", DateUtils.FORMAT_DATE_YY),
                Arguments.of("14304515122023", DateUtils.FORMAT_DATE_HH_MM_SS_DD_MM_YYYY),
                Arguments.of("2312151430", DateUtils.FORMAT_DATE_YY_MM_DD_HH_MM)
        );
    }

    @Test
    @DisplayName("All format constants should be valid patterns")
    void formatConstants_ShouldBeValidPatterns() {
        // Test that all constants can be used to create valid formatters
        String[] formats = {
                DateUtils.FORMAT_DATE_HH_MM_SS_DD_MM_YYYY,
                DateUtils.FORMAT_DATE_DD_MM_YYYY_HH_MM_SS,
                DateUtils.FORMAT_DATE_DD_MM_YYYY,
                DateUtils.FORMAT_DATE_DDMMYYYY,
                DateUtils.FORMAT_DATE_YY,
                DateUtils.FORMAT_DATE_YYYY_MM_DD,
                DateUtils.FORMAT_DATE_YYYY_MM_DD_HH_MM_SS_Z,
                DateUtils.FORMAT_DATE_FORMAT_TIME_ZONE_7_PLUS,
                DateUtils.FORMAT_DATE_YYYY_MM_DD_HH_MM_SS_SSSSSS,
                DateUtils.FORMAT_DATE_HH_MM_DD_MM_YYYY,
                DateUtils.FORMAT_DATE_YY_MM_DD_HH_MM
        };

        for (String format : formats) {
            // Should not throw exception when creating formatter
            assertDoesNotThrow(() -> {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
                assertNotNull(formatter);
            }, String.format("Format '%s' should be valid", format));
        }
    }

    @Test
    @DisplayName("Integration test: convert Date to LocalDateTime and format")
    void integrationTest_ConvertDateToLocalDateTimeAndFormat() throws ParseException {
        // Given
        String originalDateString = "15-12-2023 14:30:45";
        Date date = DateUtils.convertStringToDate(originalDateString,
                DateUtils.FORMAT_DATE_DD_MM_YYYY_HH_MM_SS);

        // When
        LocalDateTime localDateTime = DateUtils.convertDateToLocalDateTime(date);
        String formattedDate = DateUtils.convertLocalDateToStringFormat(
                localDateTime.toLocalDate(), DateUtils.FORMAT_DATE_DD_MM_YYYY);

        // Then
        assertNotNull(localDateTime);
        assertNotNull(formattedDate);
        assertEquals("15/12/2023", formattedDate);
    }
}