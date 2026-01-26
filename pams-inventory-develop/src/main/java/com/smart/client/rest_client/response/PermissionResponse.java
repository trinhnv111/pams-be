package com.smart.client.rest_client.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PermissionResponse {
    private Boolean typeAll;
    private List<Long> lsIdOrg;
}
