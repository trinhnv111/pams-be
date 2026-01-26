package com.smart.client.validate.constraint;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.smart.client.validate.annotation.ValidUrl;

import jakarta.validation.ConstraintValidatorContext;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ValidUrlConstraintTest {

    private ValidUrlConstraint validator;

    @Mock
    private ConstraintValidatorContext constraintValidatorContext;

    @Mock
    private ValidUrl validUrlAnnotation;

    @BeforeEach
    void setUp() {
        validator = new ValidUrlConstraint();
        validator.initialize(validUrlAnnotation);
    }

    @Test
    void initialize_ShouldNotThrowException() {
        // Given
        ValidUrlConstraint newValidator = new ValidUrlConstraint();

        // When & Then
        assertDoesNotThrow(() -> newValidator.initialize(validUrlAnnotation));
    }

    @Test
    void isValid_WhenValueIsNull_ShouldReturnTrue() {
        // Given
        String url = null;

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValueIsEmpty_ShouldReturnTrue() {
        // Given
        String url = "";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValueIsBlank_ShouldReturnTrue() {
        // Given
        String url = "   ";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValidHttpUrl_ShouldReturnTrue() {
        // Given
        String url = "http://example.com";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValidHttpsUrl_ShouldReturnTrue() {
        // Given
        String url = "https://www.example.com";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValidUrlWithPath_ShouldReturnTrue() {
        // Given
        String url = "https://example.com/path/to/resource";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValidUrlWithQueryParameters_ShouldReturnTrue() {
        // Given
        String url = "https://example.com/search?q=test&page=1";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValidUrlWithFragment_ShouldReturnTrue() {
        // Given
        String url = "https://example.com/page#section";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValidUrlWithPort_ShouldReturnTrue() {
        // Given
        String url = "http://localhost:8080";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValidFtpUrl_ShouldReturnTrue() {
        // Given
        String url = "ftp://ftp.example.com";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenInvalidUrlMissingProtocol_ShouldReturnFalse() {
        // Given
        String url = "example.com";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenInvalidUrlWithSpaces_ShouldReturnFalse() {
        // Given
        String url = "https://example.com/path with spaces";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenInvalidUrlWithInvalidCharacters_ShouldReturnFalse() {
        // Given
        String url = "https://example.com/\\invalid";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenMalformedUrl_ShouldReturnFalse() {
        // Given
        String url = "://invalid-url";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenJustProtocol_ShouldReturnFalse() {
        // Given
        String url = "http://";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValidUrlWithSubdomain_ShouldReturnTrue() {
        // Given
        String url = "https://api.example.com";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValidUrlWithMultipleSubdomains_ShouldReturnTrue() {
        // Given
        String url = "https://cdn.api.example.com";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValidUrlWithInternationalDomain_ShouldReturnTrue() {
        // Given
        String url = "https://例子.测试";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValidUrlWithEncodedCharacters_ShouldReturnTrue() {
        // Given
        String url = "https://example.com/path%20with%20spaces";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValidUrlWithAuthentication_ShouldReturnTrue() {
        // Given
        String url = "https://user:password@example.com";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValidFileUrl_ShouldReturnTrue() {
        // Given
        String url = "file:///C:/path/to/file.txt";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValidMailtoUrl_ShouldReturnFalse() {
        // Given
        String url = "mailto:test@example.com";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertFalse(result); // Mailto URLs are typically not validated by default UrlValidator
    }

    @Test
    void isValid_WhenValidTelUrl_ShouldReturnFalse() {
        // Given
        String url = "tel:+1234567890";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertFalse(result); // Tel URLs are typically not validated by default UrlValidator
    }

    @Test
    void isValid_WhenVeryLongValidUrl_ShouldReturnTrue() {
        // Given
        String url = "https://example.com/" + "a".repeat(100) + "?" + "b".repeat(100);

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValidIpAddressUrl_ShouldReturnTrue() {
        // Given
        String url = "http://192.168.1.1";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValidIpv6AddressUrl_ShouldReturnTrue() {
        // Given
        String url = "http://[2001:db8::1]";

        // When
        boolean result = validator.isValid(url, constraintValidatorContext);

        // Then
        assertTrue(result);
    }
}