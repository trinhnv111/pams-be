package com.smart.client.security.model;

import lombok.Data;

@Data
public class KeycloakProperties {

    private String serverUrl;
    private String realm;
    private String clientId;
    private String clientSecret;
    private String authorizationGrantType;
    private String username;
    private String password;
    private String[] patterns;

}
