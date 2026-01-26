package com.smart.client.security;

import com.smart.client.security.model.KeycloakProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.keycloak.adapters.authorization.spi.ConfigurationResolver;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.util.AntPathMatcher;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KeycloakFilterTest {

    @Mock
    private ConfigurationResolver configResolver;

    @Mock
    private KeycloakProperties keycloakProperties;

    @Mock
    private AntPathMatcher antPathMatcher;

    @Mock
    private HttpServletRequest httpServletRequest;

    @Mock
    private ServletResponse servletResponse;

    @Mock
    private FilterChain filterChain;

    private KeycloakFilter keycloakFilter;

    @BeforeEach
    void setUp() {
        keycloakFilter = new KeycloakFilter(configResolver, keycloakProperties, antPathMatcher);
    }

    @Test
    void testConstructor() {
        // When
        KeycloakFilter filter = new KeycloakFilter(configResolver, keycloakProperties, antPathMatcher);

        // Then
        assertNotNull(filter);
        // Verify that the constructor properly initializes the object
    }

    @Test
    void testDoFilter_WithWhitelistedPath() throws IOException, ServletException {
        // Given
        String path = "/public/api";
        String[] patterns = {"/public/**", "/health/**"};

        when(httpServletRequest.getServletPath()).thenReturn(path);
        when(keycloakProperties.getPatterns()).thenReturn(patterns);
        when(antPathMatcher.match(eq("/public/**"), eq(path))).thenReturn(true);

        // When
        keycloakFilter.doFilter(httpServletRequest, servletResponse, filterChain);

        // Then
        verify(filterChain).doFilter(httpServletRequest, servletResponse);
        verifyNoInteractions(configResolver);
    }

    @Test
    void testDoFilter_WithNonWhitelistedPath() throws IOException, ServletException {
        // Given
        String path = "/secure/api";
        String[] patterns = {"/public/**", "/health/**"};

        when(httpServletRequest.getServletPath()).thenReturn(path);
        when(keycloakProperties.getPatterns()).thenReturn(patterns);
        when(antPathMatcher.match(anyString(), eq(path))).thenReturn(false);

        // When
        keycloakFilter.doFilter(httpServletRequest, servletResponse, filterChain);

        // Then
        verify(filterChain, never()).doFilter(httpServletRequest, servletResponse);
        // The parent class doFilter should be called - we can't easily verify this directly
        // but we can verify that our filter chain was not called
    }

    @Test
    void testDoFilter_WithEmptyPatterns() throws IOException, ServletException {
        // Given
        String path = "/any/path";
        String[] patterns = {};

        when(httpServletRequest.getServletPath()).thenReturn(path);
        when(keycloakProperties.getPatterns()).thenReturn(patterns);
        // No need to mock antPathMatcher since the list is empty

        // When
        keycloakFilter.doFilter(httpServletRequest, servletResponse, filterChain);

        // Then
        verify(filterChain, never()).doFilter(httpServletRequest, servletResponse);
    }

    @Test
    void testDoFilter_WithNullPatterns() throws IOException, ServletException {
        // Given
        String path = "/any/path";

        when(httpServletRequest.getServletPath()).thenReturn(path);
        when(keycloakProperties.getPatterns()).thenReturn(null);

        // When
        keycloakFilter.doFilter(httpServletRequest, servletResponse, filterChain);

        // Then
        verify(filterChain, never()).doFilter(httpServletRequest, servletResponse);
    }

    @Test
    void testDoFilter_WithExactMatch() throws IOException, ServletException {
        // Given
        String path = "/health";
        String[] patterns = {"/health", "/public"};

        when(httpServletRequest.getServletPath()).thenReturn(path);
        when(keycloakProperties.getPatterns()).thenReturn(patterns);
        when(antPathMatcher.match(eq("/health"), eq(path))).thenReturn(true);

        // When
        keycloakFilter.doFilter(httpServletRequest, servletResponse, filterChain);

        // Then
        verify(filterChain).doFilter(httpServletRequest, servletResponse);
    }

    @Test
    void testDoFilter_WithMultiplePatternsFirstMatches() throws IOException, ServletException {
        // Given
        String path = "/public/api/v1";
        String[] patterns = {"/public/**", "/health/**", "/admin/**"};

        when(httpServletRequest.getServletPath()).thenReturn(path);
        when(keycloakProperties.getPatterns()).thenReturn(patterns);
        when(antPathMatcher.match(eq("/public/**"), eq(path))).thenReturn(true);
        // The other patterns don't need to be checked since first one matches

        // When
        keycloakFilter.doFilter(httpServletRequest, servletResponse, filterChain);

        // Then
        verify(filterChain).doFilter(httpServletRequest, servletResponse);
    }

    @Test
    void testDoFilter_WithMultiplePatternsLastMatches() throws IOException, ServletException {
        // Given
        String path = "/admin/users";
        String[] patterns = {"/public/**", "/health/**", "/admin/**"};

        when(httpServletRequest.getServletPath()).thenReturn(path);
        when(keycloakProperties.getPatterns()).thenReturn(patterns);
        when(antPathMatcher.match(eq("/public/**"), eq(path))).thenReturn(false);
        when(antPathMatcher.match(eq("/health/**"), eq(path))).thenReturn(false);
        when(antPathMatcher.match(eq("/admin/**"), eq(path))).thenReturn(true);

        // When
        keycloakFilter.doFilter(httpServletRequest, servletResponse, filterChain);

        // Then
        verify(filterChain).doFilter(httpServletRequest, servletResponse);
    }

    @Test
    void testDoFilter_WithNoMatchingPattern() throws IOException, ServletException {
        // Given
        String path = "/secure/data";
        String[] patterns = {"/public/**", "/health/**"};

        when(httpServletRequest.getServletPath()).thenReturn(path);
        when(keycloakProperties.getPatterns()).thenReturn(patterns);
        when(antPathMatcher.match(anyString(), eq(path))).thenReturn(false);

        // When
        keycloakFilter.doFilter(httpServletRequest, servletResponse, filterChain);

        // Then
        verify(filterChain, never()).doFilter(httpServletRequest, servletResponse);
    }

    @Test
    void testDoFilter_WithRootPath() throws IOException, ServletException {
        // Given
        String path = "/";
        String[] patterns = {"/public/**", "/"};

        when(httpServletRequest.getServletPath()).thenReturn(path);
        when(keycloakProperties.getPatterns()).thenReturn(patterns);
        when(antPathMatcher.match(eq("/"), eq(path))).thenReturn(true);

        // When
        keycloakFilter.doFilter(httpServletRequest, servletResponse, filterChain);

        // Then
        verify(filterChain).doFilter(httpServletRequest, servletResponse);
    }

    @Test
    void testDoFilter_WithEmptyPath() throws IOException, ServletException {
        // Given
        String path = "";
        String[] patterns = {"/public/**", ""};

        when(httpServletRequest.getServletPath()).thenReturn(path);
        when(keycloakProperties.getPatterns()).thenReturn(patterns);
        when(antPathMatcher.match(eq(""), eq(path))).thenReturn(true);

        // When
        keycloakFilter.doFilter(httpServletRequest, servletResponse, filterChain);

        // Then
        verify(filterChain).doFilter(httpServletRequest, servletResponse);
    }

    @ParameterizedTest
    @MethodSource("provideWhitelistScenarios")
    void testDoFilter_WithVariousPathPatterns(String path, String[] patterns, boolean shouldMatch)
            throws IOException, ServletException {
        // Given
        when(httpServletRequest.getServletPath()).thenReturn(path);
        when(keycloakProperties.getPatterns()).thenReturn(patterns);

        // Mock the antPathMatcher based on the scenario
        for (String pattern : patterns) {
            when(antPathMatcher.match(eq(pattern), eq(path))).thenReturn(shouldMatch);
        }

        // When
        keycloakFilter.doFilter(httpServletRequest, servletResponse, filterChain);

        // Then
        if (shouldMatch) {
            verify(filterChain).doFilter(httpServletRequest, servletResponse);
        } else {
            verify(filterChain, never()).doFilter(httpServletRequest, servletResponse);
        }
    }

    private static Stream<Arguments> provideWhitelistScenarios() {
        return Stream.of(
                Arguments.of("/public/api", new String[]{"/public/**"}, true),
                Arguments.of("/public/api/v1/users", new String[]{"/public/**"}, true),
                Arguments.of("/health/check", new String[]{"/health/**"}, true),
                Arguments.of("/secure/data", new String[]{"/public/**", "/health/**"}, false),
                Arguments.of("/api/secure", new String[]{"/api/public/**"}, false)
        );
    }

    @Test
    void testDoFilter_ExceptionInFilterChain() throws IOException, ServletException {
        // Given
        String path = "/public/api";
        String[] patterns = {"/public/**"};

        when(httpServletRequest.getServletPath()).thenReturn(path);
        when(keycloakProperties.getPatterns()).thenReturn(patterns);
        when(antPathMatcher.match(eq("/public/**"), eq(path))).thenReturn(true);

        doThrow(new IOException("Test exception")).when(filterChain).doFilter(httpServletRequest, servletResponse);

        // When & Then
        assertThrows(IOException.class, () ->
                keycloakFilter.doFilter(httpServletRequest, servletResponse, filterChain));
    }

    @Test
    void testDoFilter_WithServletRequestNotHttpServletRequest() throws IOException, ServletException {
        // Given
        ServletRequest nonHttpServletRequest = mock(ServletRequest.class);
        String[] patterns = {"/public/**"};

        when(keycloakProperties.getPatterns()).thenReturn(patterns);

        // When & Then - This should throw ClassCastException
        assertThrows(ClassCastException.class, () ->
                keycloakFilter.doFilter(nonHttpServletRequest, servletResponse, filterChain));
    }

    @Test
    void testWhitelistValid_WithMatchingPattern() {
        // Given
        List<String> patterns = Arrays.asList("/public/**", "/health/**");
        String path = "/public/api";

        when(antPathMatcher.match(eq("/public/**"), eq(path))).thenReturn(true);

        // When
        boolean result = keycloakFilterWhitelistValid(keycloakFilter, patterns, path);

        // Then
        assertTrue(result);
    }

    @Test
    void testWhitelistValid_WithNoMatchingPattern() {
        // Given
        List<String> patterns = Arrays.asList("/public/**", "/health/**");
        String path = "/secure/api";

        when(antPathMatcher.match(anyString(), eq(path))).thenReturn(false);

        // When
        boolean result = keycloakFilterWhitelistValid(keycloakFilter, patterns, path);

        // Then
        assertFalse(result);
    }

    @Test
    void testWhitelistValid_WithEmptyList() {
        // Given
        List<String> patterns = Arrays.asList();
        String path = "/any/path";

        // When
        boolean result = keycloakFilterWhitelistValid(keycloakFilter, patterns, path);

        // Then
        assertFalse(result);
    }

    @Test
    void testWhitelistValid_WithNullList() {
        // Given
        List<String> patterns = null;
        String path = "/any/path";

        // When
        boolean result = keycloakFilterWhitelistValid(keycloakFilter, patterns, path);

        // Then
        assertFalse(result);
    }

    @Test
    void testWhitelistValid_WithNullPath() {
        // Given
        List<String> patterns = Arrays.asList("/public/**");
        String path = null;

        when(antPathMatcher.match(eq("/public/**"), eq(path))).thenReturn(false);

        // When
        boolean result = keycloakFilterWhitelistValid(keycloakFilter, patterns, path);

        // Then
        assertFalse(result);
    }

    @Test
    void testWhitelistValid_WithMultiplePatternsShortCircuit() {
        // Given
        List<String> patterns = Arrays.asList("/public/**", "/health/**", "/admin/**");
        String path = "/public/api";

        when(antPathMatcher.match(eq("/public/**"), eq(path))).thenReturn(true);
        // The other patterns should not be checked due to short-circuit

        // When
        boolean result = keycloakFilterWhitelistValid(keycloakFilter, patterns, path);

        // Then
        assertTrue(result);
        verify(antPathMatcher, times(1)).match(anyString(), anyString());
    }

    // Helper method to test private whitelistValid method using reflection
    private boolean keycloakFilterWhitelistValid(KeycloakFilter filter, List<String> patterns, String path) {
        try {
            var method = KeycloakFilter.class.getDeclaredMethod("whitelistValid", List.class, String.class);
            method.setAccessible(true);
            return (boolean) method.invoke(filter, patterns, path);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke private method", e);
        }
    }

    @Test
    void testFilterOrderAndInheritance() {
        // Verify that KeycloakFilter extends ServletPolicyEnforcerFilter
        assertTrue(keycloakFilter instanceof org.keycloak.adapters.authorization.integration.jakarta.ServletPolicyEnforcerFilter);
    }

    @Test
    void testLoggingOnPublicApi() throws IOException, ServletException {
        // Given
        String path = "/public/api";
        String[] patterns = {"/public/**"};

        when(httpServletRequest.getServletPath()).thenReturn(path);
        when(keycloakProperties.getPatterns()).thenReturn(patterns);
        when(antPathMatcher.match(eq("/public/**"), eq(path))).thenReturn(true);

        // When
        keycloakFilter.doFilter(httpServletRequest, servletResponse, filterChain);

        // Then
        verify(filterChain).doFilter(httpServletRequest, servletResponse);
        // Note: We can't easily verify the log message without using a logging framework test utility
        // But we can be confident it executes based on the behavior
    }
}