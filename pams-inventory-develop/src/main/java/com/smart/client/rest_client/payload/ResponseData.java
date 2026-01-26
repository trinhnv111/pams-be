package com.smart.client.rest_client.payload;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ResponseData<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String timestamp;

    private String clientMessageId;

    private String transactionId;

    private int code;

    private String message;

    private String path;

    private int status;

    private int soaErrorCode;

    private String soaErrorDesc;

    private T data;

}
