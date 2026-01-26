package com.smart.configurations;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import io.swagger.v3.oas.models.security.OAuthFlow;
import io.swagger.v3.oas.models.security.OAuthFlows;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class OpenApi30Configuration {

    private static final String SPRING_OAUTH = "spring_oauth";

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri:https://keycloak-internal-uat.mbbank.com.vn/auth/realms/internal}")
    private String tokenUri;

    @Value("${custom.properties.url-base}")
    private String urlBase;

    @Value("${server.servlet.context-path}")
    private String contextPath;

    @Value("${server.port}")
    private String port;

    @Bean
    public OpenAPI customOpenAPI() {

        Server localServer = new Server();
        localServer.setUrl("http://127.0.0.1:" + port + contextPath);
        localServer.setDescription("Server URL in Local environment");

        Server devServer = new Server();
        devServer.setUrl(urlBase + contextPath);
        devServer.setDescription("Server URL in DEV/UAT environment");

        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes(SPRING_OAUTH, new SecurityScheme()
                                .type(SecurityScheme.Type.OAUTH2)
                                .description("Oauth2 flow")
                                .flows(new OAuthFlows()
                                        .password(new OAuthFlow()
                                                .tokenUrl(tokenUri + "/protocol/openid-connect/token")
                                        ))))
                .security(List.of(new SecurityRequirement().addList(SPRING_OAUTH)))
                .servers(List.of(localServer, devServer));
    }

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("pams-moffice-header").addOperationCustomizer((operation, handlerMethod) -> {
                    operation.addParametersItem(
                            new HeaderParameter()
                                    .name("resourceId")
                                    .description("resourceId")
                                    .required(false)

                    ).addParametersItem(
                            new HeaderParameter()
                                    .name("resourceCode")
                                    .description("resourceCode")
                                    .required(false)
                    );
                    return operation;
                })
                .build();
    }
}
