package com.smart.common.rest_client.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PermissionResponse {
     Boolean typeAll;
     List<Long> lsIdOrg;
}
