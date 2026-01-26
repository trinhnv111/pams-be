package com.smart.client.rest_client.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Set;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GetPermissionDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String resourceCode;
    private String dataType;
    private Set<String> objIds;
    boolean typeAll = false;
}
