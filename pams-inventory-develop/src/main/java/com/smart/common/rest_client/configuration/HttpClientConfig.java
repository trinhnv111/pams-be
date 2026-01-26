package com.smart.common.rest_client.configuration;//package vn.com.mbbank.pams.moffice.ms.rest_client.configuration;
//
//import lombok.AllArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.beans.factory.config.ConfigurableBeanFactory;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpStatusCode;
//import org.springframework.util.StreamUtils;
//import org.springframework.web.client.RestClient;
//import org.springframework.web.client.support.RestClientAdapter;
//import org.springframework.web.service.invoker.HttpServiceProxyFactory;
//import vn.com.mbbank.pams.moffice.client.exceptions.ThirdPartyServiceException;
//import com.smart.client.i18n.I18n;
//import vn.com.mbbank.pams.moffice.client.rest_client.configuration.RestClientFactory;
//import com.smart.client.utils.ResponseData;
//import vn.com.mbbank.pams.moffice.client.utils.JsonUtil;
//import vn.com.mbbank.pams.moffice.ms.rest_client.PamsMOfficeClient;
//import vn.com.mbbank.pams.moffice.rest_client.ECMClient;
//import vn.com.mbbank.pams.moffice.rest_client.MOClient;
//import vn.com.mbbank.pams.moffice.rest_client.PamsAdminClient;
//import vn.com.mbbank.pams.moffice.rest_client.PamsReportClient;
//
//import java.nio.charset.StandardCharsets;
//
//@Slf4j
//@Configuration
//@AllArgsConstructor
//public class HttpClientConfig {
//
//    private final RestClientFactory restClientFactory;
//    /*
//        config call http các hệ thống bên trong pams
//    */
//    @Bean
//    public HttpServiceProxyFactory httpServiceProxyFactory(RestClient restClient, ConfigurableBeanFactory configurableBeanFactory) {
//        RestClientAdapter adapter = RestClientAdapter.create(restClient);
//        return HttpServiceProxyFactory.builderFor(adapter).embeddedValueResolver(configurableBeanFactory::resolveEmbeddedValue).build();
//    }
//
//    /*
//        config call http các hệ thống bên ngoài
//     */
//    @Bean
//    public HttpServiceProxyFactory httpExtProxyFactory(RestClientFactory restClientFactory, ConfigurableBeanFactory configurableBeanFactory) {
//        RestClient restClient1 = restClientFactory.createRestClient(HttpStatusCode::isError, (request, response) -> {
//            throw new ThirdPartyServiceException();
//        });
//        RestClientAdapter adapter = RestClientAdapter.create(restClient1);
//        return HttpServiceProxyFactory.builderFor(adapter).embeddedValueResolver(configurableBeanFactory::resolveEmbeddedValue).build();
//    }
//
//    /*
//        config call http hệ thống MO
//    */
//    @Bean
//    public HttpServiceProxyFactory httpMOProxyFactory(ConfigurableBeanFactory configurableBeanFactory) {
//        RestClientAdapter adapter = RestClientAdapter.create(restClientFactory.createRestClient(HttpStatusCode::isError, (request, response) -> {
//            String mess = I18n.COMMON_ERROR_EXECUTE_THIRTY_SERVICE;
//            try {
//                String bodyString = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);
//                var bodyError = JsonUtil.fromJson(bodyString, ResponseData.class);
//                if (StringUtils.isNotBlank(bodyError.getSoaErrorDesc())) {
//                    mess = "MO: " + bodyError.getSoaErrorDesc();
//                } else if (StringUtils.isNotBlank(bodyError.getMessage())) {
//                    mess = "MO: " + bodyError.getMessage();
//                }
//            } catch (Exception e) {
//                log.error("error get body error {}", e.getMessage(), e);
//            }
//            throw new ThirdPartyServiceException(mess);
//        }));
//        return HttpServiceProxyFactory.builderFor(adapter).embeddedValueResolver(configurableBeanFactory::resolveEmbeddedValue).build();
//    }
//
//    @Bean
//    public PamsAdminClient pamsAdminClient(HttpServiceProxyFactory httpServiceProxyFactory) {
//        return httpServiceProxyFactory.createClient(PamsAdminClient.class);
//    }
//
//    @Bean
//    public PamsReportClient pamsReportClient(HttpServiceProxyFactory httpServiceProxyFactory) {
//        return httpServiceProxyFactory.createClient(PamsReportClient.class);
//    }
//
//    @Bean
//    public ECMClient ecmClient(HttpServiceProxyFactory httpExtProxyFactory) {
//        return httpExtProxyFactory.createClient(ECMClient.class);
//    }
//
//    @Bean
//    public MOClient moClient(HttpServiceProxyFactory httpMOProxyFactory) {
//        return httpMOProxyFactory.createClient(MOClient.class);
//    }
//    @Bean
//    public PamsMOfficeClient pamsMOfficeClient(HttpServiceProxyFactory httpServiceProxyFactory) {
//        return httpServiceProxyFactory.createClient(PamsMOfficeClient.class);
//    }
//}
