package com.smart.client.validate.constraint;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.smart.client.validate.annotation.ValidStoredXSS;

import jakarta.validation.ConstraintValidatorContext;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ValidStoredXSSValidatorTest {

    private ValidStoredXSSValidator validator;

    @Mock
    private ConstraintValidatorContext constraintValidatorContext;

    @Mock
    private ValidStoredXSS validStoredXSSAnnotation;

    @BeforeEach
    void setUp() {
        validator = new ValidStoredXSSValidator();
        validator.initialize(validStoredXSSAnnotation);
    }

    @Test
    void initialize_ShouldNotThrowException() {
        // Given
        ValidStoredXSSValidator newValidator = new ValidStoredXSSValidator();

        // When & Then
        assertDoesNotThrow(() -> newValidator.initialize(validStoredXSSAnnotation));
    }

    @Test
    void isValid_WhenValueIsNull_ShouldReturnTrue() {
        // Given
        String value = null;

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValueIsEmptyString_ShouldReturnTrue() {
        // Given
        String value = "";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValueIsPlainText_ShouldReturnTrue() {
        // Given
        String value = "This is plain text without any HTML";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValueContainsBasicHTMLTags_ShouldReturnFalse() {
        // Given
        String value = "<script>alert('XSS')</script>";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueContainsImgTag_ShouldReturnFalse() {
        // Given
        String value = "<img src=\"x\" onerror=\"alert('XSS')\">";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueContainsDivTag_ShouldReturnFalse() {
        // Given
        String value = "<div>Content</div>";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueContainsStyleTag_ShouldReturnFalse() {
        // Given
        String value = "<style>body { color: red; }</style>";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueContainsLinkTag_ShouldReturnFalse() {
        // Given
        String value = "<link rel=\"stylesheet\" href=\"malicious.css\">";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueContainsIframeTag_ShouldReturnFalse() {
        // Given
        String value = "<iframe src=\"malicious.com\"></iframe>";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueContainsUnclosedHTMLTag_ShouldReturnFalse() {
        // Given
        String value = "Text <b>bold text";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueContainsHTMLAttributes_ShouldReturnFalse() {
        // Given
        String value = "<p class=\"test\" onclick=\"alert('xss')\">Content</p>";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueContainsHTMLComments_ShouldReturnFalse() {
        // Given
        String value = "<!-- Comment -->";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueContainsHTMLEntities_ShouldReturnTrue() {
        // Given
        String value = "This is &amp; encoded &lt; text &gt;";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result); // HTML entities are considered safe text
    }

    @Test
    void isValid_WhenValueContainsSpecialCharacters_ShouldReturnTrue() {
        // Given
        String value = "Text with @#$%^&*() special characters";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValueContainsJavaScriptProtocol_ShouldReturnFalse() {
        // Given
        String value = "<a href=\"javascript:alert('XSS')\">Click</a>";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueContainsMixedContent_ShouldReturnFalse() {
        // Given
        String value = "Safe text <script>dangerous</script> more safe text";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueContainsOnlyWhitespace_ShouldReturnTrue() {
        // Given
        String value = "   \t\n  ";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertTrue(result);
    }

    @Test
    void isValid_WhenValueContainsSVGTag_ShouldReturnFalse() {
        // Given
        String value = "<svg onload=\"alert('XSS')\"></svg>";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueContainsFormTag_ShouldReturnFalse() {
        // Given
        String value = "<form action=\"malicious.php\"><input name=\"user\"></form>";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }

    @Test
    void isValid_WhenValueContainsMetaTag_ShouldReturnFalse() {
        // Given
        String value = "<meta http-equiv=\"refresh\" content=\"0;url=malicious.com\">";

        // When
        boolean result = validator.isValid(value, constraintValidatorContext);

        // Then
        assertFalse(result);
    }
}