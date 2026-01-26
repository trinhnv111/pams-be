package com.smart.common.rest_client.model.moffice;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MONewTextAutoSendRequest {
    Set<Long> receiverIds;
    Set<Long> receiverIdsCc;
}
