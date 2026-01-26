package com.smart.client.i18n;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.stereotype.Component;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LanguageResolverTest {

    @Mock
    private HttpServletRequest request;

    private final LanguageResolver languageResolver = new LanguageResolver();

    @Test
    void testResolveLocaleWithValidLanguageHeader() {
        // Given
        String languageHeader = "en-US";
        when(request.getHeader("Accept-Language")).thenReturn(languageHeader);

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertEquals(Locale.forLanguageTag("en-US"), result);
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testResolveLocaleWithVietnameseLanguageHeader() {
        // Given
        String languageHeader = "vi-VN";
        when(request.getHeader("Accept-Language")).thenReturn(languageHeader);

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertEquals(Locale.forLanguageTag("vi-VN"), result);
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testResolveLocaleWithSimpleLanguageCode() {
        // Given
        String languageHeader = "en";
        when(request.getHeader("Accept-Language")).thenReturn(languageHeader);

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertEquals(Locale.forLanguageTag("en"), result);
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testResolveLocaleWithEmptyLanguageHeader() {
        // Given
        when(request.getHeader("Accept-Language")).thenReturn("");

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertEquals(Locale.of("vi"), result);
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testResolveLocaleWithBlankLanguageHeader() {
        // Given
        when(request.getHeader("Accept-Language")).thenReturn("   ");

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertEquals(Locale.of("vi"), result);
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testResolveLocaleWithNullLanguageHeader() {
        // Given
        when(request.getHeader("Accept-Language")).thenReturn(null);

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertEquals(Locale.of("vi"), result);
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testResolveLocaleWithMultipleLanguages() {
        // Given
        String languageHeader = "en-US,en;q=0.9,vi;q=0.8";
        when(request.getHeader("Accept-Language")).thenReturn(languageHeader);

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertEquals(Locale.forLanguageTag("en-US"), result);
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testResolveLocaleWithChineseLanguage() {
        // Given
        String languageHeader = "zh-CN";
        when(request.getHeader("Accept-Language")).thenReturn(languageHeader);

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertEquals(Locale.forLanguageTag("zh-CN"), result);
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testResolveLocaleWithJapaneseLanguage() {
        // Given
        String languageHeader = "ja-JP";
        when(request.getHeader("Accept-Language")).thenReturn(languageHeader);

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertEquals(Locale.forLanguageTag("ja-JP"), result);
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testResolveLocaleWithKoreanLanguage() {
        // Given
        String languageHeader = "ko-KR";
        when(request.getHeader("Accept-Language")).thenReturn(languageHeader);

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertEquals(Locale.forLanguageTag("ko-KR"), result);
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testResolveLocaleWithFrenchLanguage() {
        // Given
        String languageHeader = "fr-FR";
        when(request.getHeader("Accept-Language")).thenReturn(languageHeader);

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertEquals(Locale.forLanguageTag("fr-FR"), result);
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testResolveLocaleWithGermanLanguage() {
        // Given
        String languageHeader = "de-DE";
        when(request.getHeader("Accept-Language")).thenReturn(languageHeader);

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertEquals(Locale.forLanguageTag("de-DE"), result);
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testResolveLocaleWithSpanishLanguage() {
        // Given
        String languageHeader = "es-ES";
        when(request.getHeader("Accept-Language")).thenReturn(languageHeader);

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertEquals(Locale.forLanguageTag("es-ES"), result);
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testResolveLocaleWithInvalidLanguageHeader() {
        // Given
        String languageHeader = "invalid-language-tag";
        when(request.getHeader("Accept-Language")).thenReturn(languageHeader);

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertNotNull(result);
        // Locale.forLanguageTag sẽ trả về Locale mặc định cho tag không hợp lệ
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testResolveLocaleWithOnlyCountryCode() {
        // Given
        String languageHeader = "US";
        when(request.getHeader("Accept-Language")).thenReturn(languageHeader);

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertNotNull(result);
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testResolveLocaleWithSpecialCharacters() {
        // Given
        String languageHeader = "en-US,en;q=0.9,vi;q=0.8,fr;q=0.7";
        when(request.getHeader("Accept-Language")).thenReturn(languageHeader);

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertEquals(Locale.forLanguageTag("en-US"), result);
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testResolveLocaleCaseInsensitive() {
        // Given
        String languageHeader = "EN-us";
        when(request.getHeader("Accept-Language")).thenReturn(languageHeader);

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertEquals(Locale.forLanguageTag("en-US"), result);
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testDefaultLocaleIsVietnamese() {
        // Given
        when(request.getHeader("Accept-Language")).thenReturn(null);

        // When
        Locale result = languageResolver.resolveLocale(request);

        // Then
        assertEquals("vi", result.getLanguage());
        assertEquals("", result.getCountry()); // No country specified for default
        verify(request).getHeader("Accept-Language");
    }

    @Test
    void testComponentAnnotation() {
        // Verify that the class is properly annotated as a Spring component
        Component componentAnnotation = LanguageResolver.class.getAnnotation(Component.class);
        assertNotNull(componentAnnotation);
    }

    @Test
    void testExtendsAcceptHeaderLocaleResolver() {
        // Verify inheritance
        assertTrue(LanguageResolver.class.getSuperclass().getSimpleName().contains("AcceptHeaderLocaleResolver"));
    }

    @Test
    void testLocaleConstruction() {
        // Test various locale constructions
        Locale viLocale = Locale.of("vi");
        assertEquals("vi", viLocale.getLanguage());

        Locale enUsLocale = Locale.forLanguageTag("en-US");
        assertEquals("en", enUsLocale.getLanguage());
        assertEquals("US", enUsLocale.getCountry());
    }

    @Test
    void testMultipleCalls() {
        // Given
        when(request.getHeader("Accept-Language")).thenReturn("en-US");

        // When - call multiple times
        Locale result1 = languageResolver.resolveLocale(request);
        Locale result2 = languageResolver.resolveLocale(request);

        // Then
        assertEquals(result1, result2);
        verify(request, times(2)).getHeader("Accept-Language");
    }

    @Test
    void testDifferentRequests() {
        // Given
        HttpServletRequest request1 = mock(HttpServletRequest.class);
        HttpServletRequest request2 = mock(HttpServletRequest.class);

        when(request1.getHeader("Accept-Language")).thenReturn("en-US");
        when(request2.getHeader("Accept-Language")).thenReturn("vi-VN");

        // When
        Locale result1 = languageResolver.resolveLocale(request1);
        Locale result2 = languageResolver.resolveLocale(request2);

        // Then
        assertEquals(Locale.forLanguageTag("en-US"), result1);
        assertEquals(Locale.forLanguageTag("vi-VN"), result2);

        verify(request1).getHeader("Accept-Language");
        verify(request2).getHeader("Accept-Language");
    }
}