package com.smart.common.approval_process.model.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.smart.client.validate.annotation.ExcludeField;
import com.smart.client.validate.constraint.TrimToNullString;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BaseRequest {

    @ExcludeField
    public Integer page;

    @ExcludeField
    protected Integer size;

    @ExcludeField
    @JsonDeserialize(using = TrimToNullString.class)
    private String sortBy;

    @ExcludeField
    @JsonDeserialize(using = TrimToNullString.class)
    private String search;
}