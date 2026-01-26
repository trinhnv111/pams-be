package com.smart.inventory.dto.page_custom;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PageResponse<T> {
    private String timestamp;
    private String clientMessageId;
    private String transactionId;
    private Integer code;
    private String message;
    private Data<T> data;
}

