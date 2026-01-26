package com.smart.client.security;

import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.client.redis.CacheConst;
import com.smart.client.security.model.KeycloakProperties;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.ClientRepresentation;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@AllArgsConstructor
public class KeycloakSecurity {
    private static final String BEARER = "Bearer ";
    private final KeycloakProperties keycloakProperties;

    public KeycloakBuilder keycloakBuilder() {
        return KeycloakBuilder.builder()
                .realm(keycloakProperties.getRealm())
                .clientId(keycloakProperties.getClientId())
                .clientSecret(keycloakProperties.getClientSecret())
                .serverUrl(keycloakProperties.getServerUrl())
                .grantType(keycloakProperties.getAuthorizationGrantType());
    }

    public Keycloak getKeycloakInstance() {
        return keycloakBuilder().build();
    }

    @Cacheable(cacheNames = CacheConst.MS_GLOBAL_CLIENT_ID_OF_KEYCLOAK, key = "#root.methodName")
    public String getClientResource() {
        var keycloak = getKeycloakInstance();
        ClientRepresentation repClient = keycloak.realm(keycloakProperties.getRealm()).clients()
                .findByClientId(keycloakProperties.getClientId()).stream()
                .findFirst()
                .orElseThrow(() -> new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR));
        return repClient.getId();
    }

    public String getAccessToken(boolean includedBearer) {
        var keycloak = getKeycloakInstance();
        var token = keycloak.tokenManager().getAccessToken().getToken();
        return StringUtils.join(includedBearer ? BEARER : StringUtils.EMPTY, token);
    }
}
