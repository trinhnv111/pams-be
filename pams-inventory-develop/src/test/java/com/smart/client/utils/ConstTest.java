package com.smart.client.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class ConstTest {

    @Test
    @DisplayName("Test Const constructor is private and cannot be instantiated")
    void testConstConstructorIsPrivate() throws Exception {
        Constructor<Const> constructor = Const.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()),
                "Constructor should be private");

        constructor.setAccessible(true);
        constructor.newInstance(); // Should not throw exception
    }

    @Test
    @DisplayName("Test all string constants have expected values")
    void testStringConstants() {
        assertEquals("%", Const.CHARACTER_PERCENT);
        assertEquals("file", Const.FILE_PATH);
        assertEquals("classpath:messages", Const.MESSAGE_DEFAULT_PATH);
        assertEquals("scheduledTasks", Const.SCHEDULED_TASKS);
        assertEquals(":", Const.DEFAULT_COLON);
        assertEquals(".", Const.DOT);
        assertEquals(",", Const.COMMA);
        assertEquals("'", Const.SINGLE_QUOTE);
        assertEquals("001", Const.GL_HO);
        assertEquals("Bearer %s", Const.API_BEARER);
        assertEquals("Content-Length", Const.CONTENT_LENGTH);
        assertEquals("******", Const.MARK);
        assertEquals("vi", Const.LANGUAGE_VI);
        assertEquals("scope", Const.ATT_SCOPE);
    }

    @Test
    @DisplayName("Test numeric constants have expected values")
    void testNumericConstants() {
        assertEquals(0, Const.PAGE_DEFAULT);
        assertEquals(15, Const.SIZE_DEFAULT);
        assertEquals(200, Const.SIZE_MAX);
        assertEquals('&', Const.DEFAULT_ESCAPE_CHAR);
    }

    @Test
    @DisplayName("Test HttpMonitoringInterceptor constants")
    void testHttpMonitoringInterceptorConstants() {
        assertEquals("startTime", Const.HttpMonitoringInterceptor.START_TIME);
        assertEquals("serviceHeader", Const.HttpMonitoringInterceptor.SERVICE_HEADER);
        assertEquals("Authorization", Const.HttpMonitoringInterceptor.AUTHORIZATION);
        assertEquals("Bearer %s", Const.HttpMonitoringInterceptor.BEARER);
        assertEquals("Basic %s", Const.HttpMonitoringInterceptor.BASIC);
        assertEquals("serviceMessageId", Const.HttpMonitoringInterceptor.SERVICE_MESSAGE_ID);
        assertEquals("logType", Const.HttpMonitoringInterceptor.LOG_TYPE);
        assertEquals("duration", Const.HttpMonitoringInterceptor.DURATION);
        assertEquals("http-request", Const.HttpMonitoringInterceptor.HTTP_REQUEST);
        assertEquals("http-response", Const.HttpMonitoringInterceptor.HTTP_RESPONSE);
        assertEquals("responseCode", Const.HttpMonitoringInterceptor.RESPONSE_CODE);
        assertEquals("SourceAppId", Const.HttpMonitoringInterceptor.APP_ID);
        assertEquals("clientMessageId", Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID);
        assertEquals("x-forwarded-for", Const.HttpMonitoringInterceptor.X_FORWARDED_FOR);
        assertEquals("transactionId", Const.HttpMonitoringInterceptor.TRANSACTION_ID);
        assertEquals("resourceCode", Const.HttpMonitoringInterceptor.RESOURCE_CODE);
        assertEquals("serverId", Const.HttpMonitoringInterceptor.SERVER_ID);
        assertEquals("status", Const.HttpMonitoringInterceptor.STATUS);
        assertEquals("code", Const.HttpMonitoringInterceptor.CODE);
        assertEquals("url", Const.HttpMonitoringInterceptor.URL);
    }

    @Test
    @DisplayName("Test HttpMonitoringInterceptor constructor is private")
    void testHttpMonitoringInterceptorConstructorIsPrivate() throws Exception {
        Constructor<Const.HttpMonitoringInterceptor> constructor =
                Const.HttpMonitoringInterceptor.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()));

        constructor.setAccessible(true);
        constructor.newInstance(); // Should not throw exception
    }

    @Test
    @DisplayName("Test Topic constants")
    void testTopicConstants() {
        assertEquals("userActivityLog-out-0", Const.Topic.USER_ACTIVITY_LOG_0);
    }

    @Test
    @DisplayName("Test Topic constructor is private")
    void testTopicConstructorIsPrivate() throws Exception {
        Constructor<Const.Topic> constructor = Const.Topic.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()));

        constructor.setAccessible(true);
        constructor.newInstance();
    }

    @Test
    @DisplayName("Test StatusEntity constants")
    void testStatusEntityConstants() {
        assertEquals(Integer.valueOf(1), Const.StatusEntity.OFF_RECORD);
        assertEquals(Integer.valueOf(0), Const.StatusEntity.DELETE);
    }

    @Test
    @DisplayName("Test StatusEntity constructor is private")
    void testStatusEntityConstructorIsPrivate() throws Exception {
        Constructor<Const.StatusEntity> constructor = Const.StatusEntity.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()));

        constructor.setAccessible(true);
        constructor.newInstance();
    }

    @Test
    @DisplayName("Test TypeSize constants")
    void testTypeSizeConstants() {
        assertEquals("ZIP", Const.TypeSize.APPLICATION_ZIP);
        assertEquals("application/pdf", Const.TypeSize.APPLICATION_PDF);
        assertEquals("JPG", Const.TypeSize.APPLICATION_JPG);
        assertEquals("JPEG", Const.TypeSize.APPLICATION_JPEG);
        assertEquals("PNG", Const.TypeSize.APPLICATION_PNG);
        assertEquals("application/xlsx", Const.TypeSize.APPLICATION_XLSX);
        assertEquals("application/xls", Const.TypeSize.APPLICATION_XLS);
        assertEquals("application/docx", Const.TypeSize.APPLICATION_DOCX);
        assertEquals("application/doc", Const.TypeSize.APPLICATION_DOC);
    }

    @Test
    @DisplayName("Test TypeSize constructor is private")
    void testTypeSizeConstructorIsPrivate() throws Exception {
        Constructor<Const.TypeSize> constructor = Const.TypeSize.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()));

        constructor.setAccessible(true);
        constructor.newInstance();
    }

    @Test
    @DisplayName("Test SheetNumber constants")
    void testSheetNumberConstants() {
        assertEquals(0, Const.SheetNumber.EXCEL_SHEET_FIRST);
        assertEquals(1, Const.SheetNumber.EXCEL_SHEET_SECOND);
        assertEquals(2, Const.SheetNumber.EXCEL_SHEET_THIRD);
    }

    @Test
    @DisplayName("Test SheetNumber constructor is private")
    void testSheetNumberConstructorIsPrivate() throws Exception {
        Constructor<Const.SheetNumber> constructor = Const.SheetNumber.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()));

        constructor.setAccessible(true);
        constructor.newInstance();
    }

    @Test
    @DisplayName("Test constants are final")
    void testConstantsAreFinal() throws Exception {
        // Test that some key constants are final
        assertTrue(Modifier.isFinal(Const.class.getField("CHARACTER_PERCENT").getModifiers()));
        assertTrue(Modifier.isFinal(Const.class.getField("DEFAULT_ESCAPE_CHAR").getModifiers()));
        assertTrue(Modifier.isFinal(Const.class.getField("PAGE_DEFAULT").getModifiers()));
        assertTrue(Modifier.isFinal(Const.class.getField("SIZE_DEFAULT").getModifiers()));
    }

    @Test
    @DisplayName("Test constants are static")
    void testConstantsAreStatic() throws Exception {
        // Test that some key constants are static
        assertTrue(Modifier.isStatic(Const.class.getField("CHARACTER_PERCENT").getModifiers()));
        assertTrue(Modifier.isStatic(Const.class.getField("DEFAULT_ESCAPE_CHAR").getModifiers()));
        assertTrue(Modifier.isStatic(Const.class.getField("PAGE_DEFAULT").getModifiers()));
        assertTrue(Modifier.isStatic(Const.class.getField("SIZE_DEFAULT").getModifiers()));
    }

    @Test
    @DisplayName("Test constants are public")
    void testConstantsArePublic() throws Exception {
        // Test that some key constants are public
        assertTrue(Modifier.isPublic(Const.class.getField("CHARACTER_PERCENT").getModifiers()));
        assertTrue(Modifier.isPublic(Const.class.getField("DEFAULT_ESCAPE_CHAR").getModifiers()));
        assertTrue(Modifier.isPublic(Const.class.getField("PAGE_DEFAULT").getModifiers()));
    }
}