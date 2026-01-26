package com.smart.client.i18n;

import com.smart.client.utils.Const;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MessageSourceConfigurationTest {

    private final MessageSourceConfiguration configuration = new MessageSourceConfiguration();

    @Test
    void testMessageSourceBeanCreation() {
        // Given
        String testMessageBundlePath = "classpath:messages/messages";
        ReflectionTestUtils.setField(MessageSourceConfiguration.class, "messageBundleFileStatic", testMessageBundlePath);

        // When
        ReloadableResourceBundleMessageSource messageSource = MessageSourceConfiguration.messageSource();

        // Then
        assertNotNull(messageSource);
        // Test via behavior rather than direct method calls
        assertDoesNotThrow(() -> messageSource.getMessage("test", null, null));
    }

    @Test
    void testMessageSourceWithDifferentBundlePath() {
        // Given
        String customBundlePath = "classpath:custom/messages";
        ReflectionTestUtils.setField(MessageSourceConfiguration.class, "messageBundleFileStatic", customBundlePath);

        // When
        ReloadableResourceBundleMessageSource messageSource = MessageSourceConfiguration.messageSource();

        // Then
        assertNotNull(messageSource);
        // Test that the message source is functional
        String result = messageSource.getMessage("test.code", null, null);
        assertEquals("test.code", result); // Should return code when useCodeAsDefaultMessage is true
    }

    @Test
    void testMessageSourceWithNullBundlePath() {
        // Given
        ReflectionTestUtils.setField(MessageSourceConfiguration.class, "messageBundleFileStatic", null);

        // When
        ReloadableResourceBundleMessageSource messageSource = MessageSourceConfiguration.messageSource();

        // Then
        assertNotNull(messageSource);
        // Should still be functional even if custom path is null
        assertDoesNotThrow(() -> messageSource.getMessage("test", null, null));
    }

    @Test
    void testMessageSourceWithEmptyBundlePath() {
        // Given
        ReflectionTestUtils.setField(MessageSourceConfiguration.class, "messageBundleFileStatic", "");

        // When
        ReloadableResourceBundleMessageSource messageSource = MessageSourceConfiguration.messageSource();

        // Then
        assertNotNull(messageSource);
        // Should still be functional even if custom path is empty
        assertDoesNotThrow(() -> messageSource.getMessage("test", null, null));
    }

    @Test
    void testSetMessageBundleFile() {
        // Given
        String testMessageBundlePath = "classpath:test/bundle";

        // When
        configuration.setMessageBundleFile(testMessageBundlePath);

        // Then
        String actualValue = (String) ReflectionTestUtils.getField(MessageSourceConfiguration.class, "messageBundleFileStatic");
        assertEquals(testMessageBundlePath, actualValue);
    }

    @Test
    void testSetMessageBundleFileWithNull() {
        // When
        configuration.setMessageBundleFile(null);

        // Then
        String actualValue = (String) ReflectionTestUtils.getField(MessageSourceConfiguration.class, "messageBundleFileStatic");
        assertNull(actualValue);
    }

    @Test
    void testSetMessageBundleFileWithEmptyString() {
        // When
        configuration.setMessageBundleFile("");

        // Then
        String actualValue = (String) ReflectionTestUtils.getField(MessageSourceConfiguration.class, "messageBundleFileStatic");
        assertEquals("", actualValue);
    }

    @Test
    void testConfigurationAnnotation() {
        // Verify that the class is properly annotated as a Spring configuration
        Configuration configurationAnnotation = MessageSourceConfiguration.class.getAnnotation(Configuration.class);
        assertNotNull(configurationAnnotation);
    }

    @Test
    void testBeanMethodIsStatic() {
        // Verify that messageSource method is static
        try {
            var method = MessageSourceConfiguration.class.getMethod("messageSource");
            assertTrue(java.lang.reflect.Modifier.isStatic(method.getModifiers()));
        } catch (NoSuchMethodException e) {
            fail("messageSource method not found");
        }
    }

    @Test
    void testMultipleMessageSourceCalls() {
        // Given
        String testPath = "classpath:test/messages";
        ReflectionTestUtils.setField(MessageSourceConfiguration.class, "messageBundleFileStatic", testPath);

        // When - call multiple times
        ReloadableResourceBundleMessageSource messageSource1 = MessageSourceConfiguration.messageSource();
        ReloadableResourceBundleMessageSource messageSource2 = MessageSourceConfiguration.messageSource();

        // Then - should return different instances or same instance based on implementation
        assertNotNull(messageSource1);
        assertNotNull(messageSource2);
        // Both should be functional
        assertDoesNotThrow(() -> messageSource1.getMessage("test", null, null));
        assertDoesNotThrow(() -> messageSource2.getMessage("test", null, null));
    }

    @Test
    void testMessageSourceBehaviorWithActualMessage() {
        // Given
        String testPath = "classpath:test/messages";
        ReflectionTestUtils.setField(MessageSourceConfiguration.class, "messageBundleFileStatic", testPath);

        // When
        ReloadableResourceBundleMessageSource messageSource = MessageSourceConfiguration.messageSource();

        // Then - Test actual behavior by trying to get a message
        // Since we don't have actual message files, it should return the code as default message
        String result = messageSource.getMessage("test.code", null, null);
        assertEquals("test.code", result); // Because useCodeAsDefaultMessage is true
    }

    @Test
    void testMessageSourceWithParameters() {
        // Given
        String testPath = "classpath:test/messages";
        ReflectionTestUtils.setField(MessageSourceConfiguration.class, "messageBundleFileStatic", testPath);

        // When
        ReloadableResourceBundleMessageSource messageSource = MessageSourceConfiguration.messageSource();

        // Then - Test message retrieval with parameters
        String result = messageSource.getMessage("test.code", new Object[]{"param1", "param2"}, null);
        assertEquals("test.code", result); // Should return code when message not found
    }

    @Test
    void testMessageSourceWithLocale() {
        // Given
        String testPath = "classpath:test/messages";
        ReflectionTestUtils.setField(MessageSourceConfiguration.class, "messageBundleFileStatic", testPath);

        // When
        ReloadableResourceBundleMessageSource messageSource = MessageSourceConfiguration.messageSource();

        // Then - Test with specific locale
        String result = messageSource.getMessage("test.code", null, Locale.ENGLISH);
        assertEquals("test.code", result); // Should return code when message not found
    }

    @Test
    void testMessageSourceAllPropertiesUsingReflection() {
        // Given
        String testPath = "classpath:test/messages";
        ReflectionTestUtils.setField(MessageSourceConfiguration.class, "messageBundleFileStatic", testPath);

        // When
        ReloadableResourceBundleMessageSource messageSource = MessageSourceConfiguration.messageSource();

        // Then - Use reflection to verify all configured properties
        assertNotNull(messageSource);

        // Verify cacheSeconds
        Integer cacheSeconds = (Integer) ReflectionTestUtils.getField(messageSource, "cacheSeconds");
        assertEquals(10, cacheSeconds);

        // Verify defaultLocale
        Locale defaultLocale = (Locale) ReflectionTestUtils.getField(messageSource, "defaultLocale");
        assertEquals(Locale.of("vi"), defaultLocale);

        // Verify useCodeAsDefaultMessage
        Boolean useCodeAsDefaultMessage = (Boolean) ReflectionTestUtils.getField(messageSource, "useCodeAsDefaultMessage");
        assertTrue(useCodeAsDefaultMessage);

        // Verify defaultEncoding
        String defaultEncoding = (String) ReflectionTestUtils.getField(messageSource, "defaultEncoding");
        assertEquals(StandardCharsets.UTF_8.name(), defaultEncoding);

        // Verify basenames - need to check the actual basename values
        String[] basenames = messageSource.getBasenameSet().toArray(new String[0]);
        assertNotNull(basenames);
        assertEquals(2, basenames.length);

        // Check that both expected paths are present (order might vary)
        boolean foundCustomPath = false;
        boolean foundDefaultPath = false;
        for (String basename : basenames) {
            if (basename.contains(testPath)) {
                foundCustomPath = true;
            }
            if (basename.contains(Const.MESSAGE_DEFAULT_PATH)) {
                foundDefaultPath = true;
            }
        }
        assertTrue(foundCustomPath, "Custom message path should be included in basenames");
        assertTrue(foundDefaultPath, "Default message path should be included in basenames");
    }

    @Test
    void testMessageSourceUseCodeAsDefaultMessageBehavior() {
        // Given
        String testPath = "classpath:test/messages";
        ReflectionTestUtils.setField(MessageSourceConfiguration.class, "messageBundleFileStatic", testPath);

        // When
        ReloadableResourceBundleMessageSource messageSource = MessageSourceConfiguration.messageSource();

        // Then - Verify useCodeAsDefaultMessage behavior
        // When a message code is not found, it should return the code itself
        String nonExistentCode = "non.existent.message.code";
        String result = messageSource.getMessage(nonExistentCode, null, null);
        assertEquals(nonExistentCode, result);
    }

    @Test
    void testMessageSourceWithDifferentLocales() {
        // Given
        String testPath = "classpath:test/messages";
        ReflectionTestUtils.setField(MessageSourceConfiguration.class, "messageBundleFileStatic", testPath);

        // When
        ReloadableResourceBundleMessageSource messageSource = MessageSourceConfiguration.messageSource();

        // Then - Test with various locales
        String result1 = messageSource.getMessage("test", null, Locale.ENGLISH);
        String result2 = messageSource.getMessage("test", null, Locale.FRENCH);
        String result3 = messageSource.getMessage("test", null, Locale.JAPANESE);

        assertEquals("test", result1);
        assertEquals("test", result2);
        assertEquals("test", result3);
    }

    @Test
    void testMessageSourceCacheBehavior() {
        // Given
        String testPath = "classpath:test/messages";
        ReflectionTestUtils.setField(MessageSourceConfiguration.class, "messageBundleFileStatic", testPath);

        // When
        ReloadableResourceBundleMessageSource messageSource = MessageSourceConfiguration.messageSource();

        // Then - The message source should be functional and cacheable
        // We can't directly test cache behavior, but we can verify it doesn't throw exceptions
        assertDoesNotThrow(() -> {
            for (int i = 0; i < 10; i++) {
                messageSource.getMessage("test." + i, null, null);
            }
        });
    }

    @Test
    void testMessageSourceInitialization() {
        // Given
        String testPath = "classpath:test/messages";
        ReflectionTestUtils.setField(MessageSourceConfiguration.class, "messageBundleFileStatic", testPath);

        // When & Then - Verify that message source can be initialized without errors
        assertDoesNotThrow(() -> {
            ReloadableResourceBundleMessageSource messageSource = MessageSourceConfiguration.messageSource();
            assertNotNull(messageSource);
        });
    }

    @Test
    void testMessageSourceWithSpecialBundlePath() {
        // Given
        String[] specialPaths = {
                "classpath:messages",
                "classpath:i18n/messages_vi",
                "classpath:custom/messages_en",
                "file:/absolute/path/messages",
                "classpath:folder with spaces/messages"
        };

        for (String specialPath : specialPaths) {
            // When
            ReflectionTestUtils.setField(MessageSourceConfiguration.class, "messageBundleFileStatic", specialPath);
            ReloadableResourceBundleMessageSource messageSource = MessageSourceConfiguration.messageSource();

            // Then
            assertNotNull(messageSource);
            assertDoesNotThrow(() -> messageSource.getMessage("test", null, null));

            // Reset for next iteration
            ReflectionTestUtils.setField(MessageSourceConfiguration.class, "messageBundleFileStatic", null);
        }
    }

    @Test
    void testMessageSourceBasenameFormat() {
        // Given
        String testPath = "classpath:test/messages";
        ReflectionTestUtils.setField(MessageSourceConfiguration.class, "messageBundleFileStatic", testPath);

        // When
        ReloadableResourceBundleMessageSource messageSource = MessageSourceConfiguration.messageSource();

        // Then - Verify the basename format includes both file path and custom path
        String[] basenames = messageSource.getBasenameSet().toArray(new String[0]);
        assertEquals(2, basenames.length);

        // The expected format should be "file_path:custom_path" for the first basename
        String expectedFirstBasename = String.format("%s:%s", Const.FILE_PATH, testPath);
        assertTrue(basenames[0].equals(expectedFirstBasename) || basenames[1].equals(expectedFirstBasename));

        // The second basename should be the default message path
        assertTrue(basenames[0].equals(Const.MESSAGE_DEFAULT_PATH) || basenames[1].equals(Const.MESSAGE_DEFAULT_PATH));
    }
}