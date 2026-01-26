package com.smart.client.rest_client;

import lombok.Data;

@Data
public class HttpConnPoolProperties {

    private int maxConnections = 25;
    private int maxPerConnections = 25;
    private int ttl = 120000;
    private int connectTimeout = 15000;
    private int socketTimeout = 60000;
    private int inactiveValidationTime;
    private int maxIdleTime = 20000;
    private int leaseRequestTimeout = 60000;
    private boolean evictExpiredConnections = false;
    private boolean evictIdleConnections = false;
    private int retryLimit = 3;
    private int retryWaitTimeMillis = 750;
    private Integer[] retryException = {500, 502, 503, 504};

}