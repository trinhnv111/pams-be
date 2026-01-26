package com.smart.client.security.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
public class GlobalConfigDTO implements Serializable {
    private boolean permissionApiByPass;

    @JsonCreator
    public GlobalConfigDTO(@JsonProperty("permissionApiByPass") boolean permissionApiByPass) {
        this.permissionApiByPass = permissionApiByPass;
    }
}
