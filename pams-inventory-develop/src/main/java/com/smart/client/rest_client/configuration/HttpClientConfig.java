package com.smart.client.rest_client.configuration;

import com.smart.client.exceptions.ThirdPartyServiceException;
import com.smart.client.i18n.I18n;
import com.smart.client.rest_client.PamsAdminClient;
import com.smart.client.rest_client.payload.ResponseData;
import com.smart.client.utils.JsonUtil;
import com.smart.common.rest_client.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.nio.charset.StandardCharsets;

@Slf4j
@Configuration
@AllArgsConstructor
public class HttpClientConfig {

    private final RestClientFactory restClientFactory;
    /*
        config call http các hệ thống bên trong pams
    */
    @Bean
    public HttpServiceProxyFactory httpServiceProxyFactory(RestClient restClient, ConfigurableBeanFactory configurableBeanFactory) {
        RestClientAdapter adapter = RestClientAdapter.create(restClient);
        return HttpServiceProxyFactory.builderFor(adapter).embeddedValueResolver(configurableBeanFactory::resolveEmbeddedValue).build();
    }

    /*
        config call http các hệ thống bên ngoài
     */
    @Bean
    public HttpServiceProxyFactory httpExtProxyFactory(RestClientFactory restClientFactory, ConfigurableBeanFactory configurableBeanFactory) {
        RestClient restClient1 = restClientFactory.createRestClient(HttpStatusCode::isError, (request, response) -> {
            throw new ThirdPartyServiceException();
        });
        RestClientAdapter adapter = RestClientAdapter.create(restClient1);
        return HttpServiceProxyFactory.builderFor(adapter).embeddedValueResolver(configurableBeanFactory::resolveEmbeddedValue).build();
    }

    /*
        config call http hệ thống MO
    */
    @Bean
    public HttpServiceProxyFactory httpMOProxyFactory(ConfigurableBeanFactory configurableBeanFactory) {
        RestClientAdapter adapter = RestClientAdapter.create(restClientFactory.createRestClient(HttpStatusCode::isError, (request, response) -> {
            String mess = I18n.COMMON_ERROR_EXECUTE_THIRTY_SERVICE;
            try {
                String bodyString = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);
                var bodyError = JsonUtil.fromJson(bodyString, ResponseData.class);
                if (StringUtils.isNotBlank(bodyError.getSoaErrorDesc())) {
                    mess = "MO: " + bodyError.getSoaErrorDesc();
                } else if (StringUtils.isNotBlank(bodyError.getMessage())) {
                    mess = "MO: " + bodyError.getMessage();
                }
            } catch (Exception e) {
                log.error("error get body error {}", e.getMessage(), e);
            }
            throw new ThirdPartyServiceException(mess);
        }));
        return HttpServiceProxyFactory.builderFor(adapter).embeddedValueResolver(configurableBeanFactory::resolveEmbeddedValue).build();
    }

    @Bean
    public PamsAdminClient pamsAdminClient(HttpServiceProxyFactory httpServiceProxyFactory) {
        return httpServiceProxyFactory.createClient(PamsAdminClient.class);
    }

//    @Bean
//    public PamsReportClient pamsReportClient(HttpServiceProxyFactory httpServiceProxyFactory) {
//        return httpServiceProxyFactory.createClient(PamsReportClient.class);
//    }

    @Bean
    public ECMClient ecmClient(HttpServiceProxyFactory httpExtProxyFactory) {
        return httpExtProxyFactory.createClient(ECMClient.class);
    }

//    @Bean
//    public MOClient moClient(HttpServiceProxyFactory httpMOProxyFactory) {
//        return httpMOProxyFactory.createClient(MOClient.class);
//    }
    @Bean
    public PamsMOfficeClient pamsMOfficeClient(HttpServiceProxyFactory httpServiceProxyFactory) {
        return httpServiceProxyFactory.createClient(PamsMOfficeClient.class);
    }

    @Bean
    public PamsContractClient pamsContractClient(HttpServiceProxyFactory httpServiceProxyFactory) {
        return httpServiceProxyFactory.createClient(PamsContractClient.class);
    }

    @Bean
    public PamsInventoryCommonClient pamsInventoryCommonClient(HttpServiceProxyFactory httpServiceProxyFactory) {
        return httpServiceProxyFactory.createClient(PamsInventoryCommonClient.class);
    }

    @Bean
    public PamsNotifyClient pamsNotifyClient(HttpServiceProxyFactory httpServiceProxyFactory) {
        return httpServiceProxyFactory.createClient(PamsNotifyClient.class);
    }
    @Bean
    public MsPamsAdminClient msPamsAdminClient(HttpServiceProxyFactory httpServiceProxyFactory) {
        return httpServiceProxyFactory.createClient(MsPamsAdminClient.class);
    }

    @Bean
    public PamsCommonClient pamsCommonClient(HttpServiceProxyFactory httpServiceProxyFactory) {
        return httpServiceProxyFactory.createClient(PamsCommonClient.class);
    }
}
