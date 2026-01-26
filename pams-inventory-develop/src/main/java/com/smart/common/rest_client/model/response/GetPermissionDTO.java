package com.smart.common.rest_client.model.response;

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
     static final long serialVersionUID = 1L;

     String resourceCode;
     String dataType;
    Set<String> objIds;
    boolean typeAll = false;
}
