package com.smart.client.i18n;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class I18nTest {

    private static ReloadableResourceBundleMessageSource mockMessageSource;

    @BeforeAll
    static void setUp() {
        // Mock MessageSourceConfiguration trước khi I18n class được load
        try (MockedStatic<MessageSourceConfiguration> configMock = mockStatic(MessageSourceConfiguration.class)) {
            mockMessageSource = mock(ReloadableResourceBundleMessageSource.class);
            configMock.when(MessageSourceConfiguration::messageSource).thenReturn(mockMessageSource);

            // Setup default responses for the constants
            when(mockMessageSource.getMessage(eq("common.successful"), any(), any()))
                    .thenReturn("Successful");
            when(mockMessageSource.getMessage(eq("record.not.exists"), any(), any()))
                    .thenReturn("Record not exists");
            when(mockMessageSource.getMessage(eq("record.exists"), any(), any()))
                    .thenReturn("Record exists");
            when(mockMessageSource.getMessage(eq("user.not.exists"), any(), any()))
                    .thenReturn("User not exists");
            when(mockMessageSource.getMessage(eq("common.error.forbidden"), any(), any()))
                    .thenReturn("Forbidden");
            when(mockMessageSource.getMessage(eq("common.error.data.validate"), any(), any()))
                    .thenReturn("Data validate error");
            when(mockMessageSource.getMessage(eq("common.error.server.error"), any(), any()))
                    .thenReturn("Server error");
            when(mockMessageSource.getMessage(eq("common.error.execute.thirty.service"), any(), any()))
                    .thenReturn("Execute thirty service error");
            when(mockMessageSource.getMessage(eq("common.error.import.duplicate"), any(), any()))
                    .thenReturn("Import duplicate error");
            when(mockMessageSource.getMessage(eq("file.is.required"), any(), any()))
                    .thenReturn("File is required");
            when(mockMessageSource.getMessage(eq("file.type.not.supported"), any(), any()))
                    .thenReturn("File type not supported");
            when(mockMessageSource.getMessage(eq("file.size.exceeded"), any(), any()))
                    .thenReturn("File size exceeded");
            when(mockMessageSource.getMessage(eq("file.upload.failed"), any(), any()))
                    .thenReturn("File upload failed");
            when(mockMessageSource.getMessage(eq("file.delete.failed"), any(), any()))
                    .thenReturn("File delete failed");
            when(mockMessageSource.getMessage(eq("file.not.found"), any(), any()))
                    .thenReturn("File not found");
            when(mockMessageSource.getMessage(eq("file.access.denied"), any(), any()))
                    .thenReturn("File access denied");
            when(mockMessageSource.getMessage(eq("template.generation.error"), any(), any()))
                    .thenReturn("Template generation error");
            when(mockMessageSource.getMessage(eq("template.not.found"), any(), any()))
                    .thenReturn("Template not found");

            // Force class loading after mocks are setup
            Class.forName("com.smart.client.i18n.I18n");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testGetMessageWithCodeOnly() {
        try (MockedStatic<LocaleContextHolder> localeMock = mockStatic(LocaleContextHolder.class)) {
            Locale locale = new Locale("en");
            localeMock.when(LocaleContextHolder::getLocale).thenReturn(locale);

            when(mockMessageSource.getMessage(eq("test.code"), eq(null), eq(locale)))
                    .thenReturn("Test Message");

            String result = I18n.getMessage("test.code");

            assertEquals("Test Message", result);
            verify(mockMessageSource).getMessage(eq("test.code"), eq(null), eq(locale));
        }
    }

    @Test
    void testGetMessageWithCodeAndArguments() {
        try (MockedStatic<LocaleContextHolder> localeMock = mockStatic(LocaleContextHolder.class)) {
            Locale locale = new Locale("en");
            localeMock.when(LocaleContextHolder::getLocale).thenReturn(locale);

            when(mockMessageSource.getMessage(eq("welcome.message"), eq(null), eq(locale)))
                    .thenReturn("Hello, %s! Welcome to %s.");

            String result = I18n.getMessage("welcome.message", "John", "Application");

            assertEquals("Hello, John! Welcome to Application.", result);
            verify(mockMessageSource).getMessage(eq("welcome.message"), eq(null), eq(locale));
        }
    }

    @Test
    void testGetMessageWithNullArguments() {
        try (MockedStatic<LocaleContextHolder> localeMock = mockStatic(LocaleContextHolder.class)) {
            Locale locale = new Locale("en");
            localeMock.when(LocaleContextHolder::getLocale).thenReturn(locale);

            when(mockMessageSource.getMessage(eq("simple.message"), eq(null), eq(locale)))
                    .thenReturn("Simple Message");

            String result = I18n.getMessage("simple.message", (Object[]) null);

            assertEquals("Simple Message", result);
            verify(mockMessageSource).getMessage(eq("simple.message"), eq(null), eq(locale));
        }
    }

    @Test
    void testGetMessageWithEmptyArguments() {
        try (MockedStatic<LocaleContextHolder> localeMock = mockStatic(LocaleContextHolder.class)) {
            Locale locale = new Locale("en");
            localeMock.when(LocaleContextHolder::getLocale).thenReturn(locale);

            when(mockMessageSource.getMessage(eq("empty.args.message"), eq(null), eq(locale)))
                    .thenReturn("Message with empty args");

            String result = I18n.getMessage("empty.args.message", new Object[0]);

            assertEquals("Message with empty args", result);
            verify(mockMessageSource).getMessage(eq("empty.args.message"), eq(null), eq(locale));
        }
    }

    @Test
    void testConstantsAreInitialized() {
        // Test that constants are properly initialized
        assertEquals("Successful", I18n.COMMON_SUCCESSFUL);
        assertEquals("Record not exists", I18n.RECORD_NOT_EXITS);
        assertEquals("Record exists", I18n.RECORD_EXITS);
        assertEquals("User not exists", I18n.USER_NOT_EXITS);
        assertEquals("Forbidden", I18n.COMMON_ERROR_FORBIDDEN);
        assertEquals("Data validate error", I18n.COMMON_ERROR_DATA_VALIDATE);
        assertEquals("Server error", I18n.COMMON_ERROR_SERVER_ERROR);
        assertEquals("Execute thirty service error", I18n.COMMON_ERROR_EXECUTE_THIRTY_SERVICE);
        assertEquals("Import duplicate error", I18n.COMMON_ERROR_IMPORT_DUPLICATE);
        assertEquals("File is required", I18n.FILE_IS_REQUIRED);
        assertEquals("File type not supported", I18n.FILE_TYPE_NOT_SUPPORTED);
        assertEquals("File size exceeded", I18n.FILE_SIZE_EXCEEDED);
        assertEquals("File upload failed", I18n.FILE_UPLOAD_FAILED);
        assertEquals("File delete failed", I18n.FILE_DELETE_FAILED);
        assertEquals("File not found", I18n.FILE_NOT_FOUND);
        assertEquals("File access denied", I18n.FILE_ACCESS_DENIED);
        assertEquals("Template generation error", I18n.TEMPLATE_GENERATION_ERROR);
        assertEquals("Template not found", I18n.TEMPLATE_NOT_FOUND);
    }

    @Test
    void testDifferentLocales() {
        try (MockedStatic<LocaleContextHolder> localeMock = mockStatic(LocaleContextHolder.class)) {
            Locale vietnameseLocale = new Locale("vi", "VN");
            localeMock.when(LocaleContextHolder::getLocale).thenReturn(vietnameseLocale);

            when(mockMessageSource.getMessage(eq("test.message"), eq(null), eq(vietnameseLocale)))
                    .thenReturn("Tin nhắn tiếng Việt");

            String result = I18n.getMessage("test.message");

            assertEquals("Tin nhắn tiếng Việt", result);
            verify(mockMessageSource).getMessage(eq("test.message"), eq(null), eq(vietnameseLocale));
        }
    }

    @Test
    void testMessageWithMultipleArguments() {
        try (MockedStatic<LocaleContextHolder> localeMock = mockStatic(LocaleContextHolder.class)) {
            Locale locale = new Locale("en");
            localeMock.when(LocaleContextHolder::getLocale).thenReturn(locale);

            when(mockMessageSource.getMessage(eq("multiple.args.message"), eq(null), eq(locale)))
                    .thenReturn("User %s with ID %d has %d items in cart.");

            String result = I18n.getMessage("multiple.args.message", "John", 123, 5);

            assertEquals("User John with ID 123 has 5 items in cart.", result);
            verify(mockMessageSource).getMessage(eq("multiple.args.message"), eq(null), eq(locale));
        }
    }

    @Test
    void testMessageFormattingWithSpecialCharacters() {
        try (MockedStatic<LocaleContextHolder> localeMock = mockStatic(LocaleContextHolder.class)) {
            Locale locale = new Locale("en");
            localeMock.when(LocaleContextHolder::getLocale).thenReturn(locale);

            when(mockMessageSource.getMessage(eq("special.chars.message"), eq(null), eq(locale)))
                    .thenReturn("Amount: $%.2f for product: %s");

            String result = I18n.getMessage("special.chars.message", 19.99, "Laptop");

            assertEquals("Amount: $19.99 for product: Laptop", result);
            verify(mockMessageSource).getMessage(eq("special.chars.message"), eq(null), eq(locale));
        }
    }

    @Test
    void testNullMessageCode() {
        try (MockedStatic<LocaleContextHolder> localeMock = mockStatic(LocaleContextHolder.class)) {
            Locale locale = new Locale("en");
            localeMock.when(LocaleContextHolder::getLocale).thenReturn(locale);

            assertDoesNotThrow(() -> I18n.getMessage(null));
        }
    }

    @Test
    void testEmptyMessageCode() {
        try (MockedStatic<LocaleContextHolder> localeMock = mockStatic(LocaleContextHolder.class)) {
            Locale locale = new Locale("en");
            localeMock.when(LocaleContextHolder::getLocale).thenReturn(locale);

            assertDoesNotThrow(() -> I18n.getMessage(""));
        }
    }

    @Test
    void testGetLocaleMethod() {
        try (MockedStatic<LocaleContextHolder> localeMock = mockStatic(LocaleContextHolder.class)) {
            Locale expectedLocale = new Locale("fr", "FR");
            localeMock.when(LocaleContextHolder::getLocale).thenReturn(expectedLocale);

            when(mockMessageSource.getMessage(eq("test"), any(), eq(expectedLocale)))
                    .thenReturn("French Message");

            String result = I18n.getMessage("test");
            assertEquals("French Message", result);
        }
    }

    @Test
    void testMessageWithSingleArgument() {
        try (MockedStatic<LocaleContextHolder> localeMock = mockStatic(LocaleContextHolder.class)) {
            Locale locale = new Locale("en");
            localeMock.when(LocaleContextHolder::getLocale).thenReturn(locale);

            when(mockMessageSource.getMessage(eq("single.arg.message"), eq(null), eq(locale)))
                    .thenReturn("Hello, %s!");

            String result = I18n.getMessage("single.arg.message", "World");

            assertEquals("Hello, World!", result);
            verify(mockMessageSource).getMessage(eq("single.arg.message"), eq(null), eq(locale));
        }
    }

    @Test
    void testMessageWithNoFormatSpecifiers() {
        try (MockedStatic<LocaleContextHolder> localeMock = mockStatic(LocaleContextHolder.class)) {
            Locale locale = new Locale("en");
            localeMock.when(LocaleContextHolder::getLocale).thenReturn(locale);

            when(mockMessageSource.getMessage(eq("no.format.message"), eq(null), eq(locale)))
                    .thenReturn("This message has no format specifiers");

            String result = I18n.getMessage("no.format.message", "extra", "args");

            assertEquals("This message has no format specifiers", result);
            verify(mockMessageSource).getMessage(eq("no.format.message"), eq(null), eq(locale));
        }
    }
}