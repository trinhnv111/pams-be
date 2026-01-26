package com.smart.client.security;

import com.smart.client.security.model.KeycloakProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.adapters.authorization.integration.jakarta.ServletPolicyEnforcerFilter;
import org.keycloak.adapters.authorization.spi.ConfigurationResolver;
import org.springframework.util.AntPathMatcher;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Slf4j
public class KeycloakFilter extends ServletPolicyEnforcerFilter {

    private final KeycloakProperties keycloakProperties;
    private final AntPathMatcher antPathMatcher;

    public KeycloakFilter(ConfigurationResolver configResolver, KeycloakProperties keycloakProperties, AntPathMatcher antPathMatcher) {
        super(configResolver);
        this.keycloakProperties = keycloakProperties;
        this.antPathMatcher = antPathMatcher;
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) servletRequest;
        var path = httpRequest.getServletPath();
        if (whitelistValid(Arrays.asList(keycloakProperties.getPatterns()), path)) {
            log.info("api {} public", path);
            filterChain.doFilter(servletRequest, servletResponse);
        } else {
            super.doFilter(servletRequest, servletResponse, filterChain);
        }
    }

    private boolean whitelistValid(List<String> list, String path) {
        return list.stream().anyMatch(allow -> antPathMatcher.match(allow, path));
    }
}
