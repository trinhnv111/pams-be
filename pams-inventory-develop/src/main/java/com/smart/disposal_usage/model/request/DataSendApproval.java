package com.smart.disposal_usage.model.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import com.smart.common.rest_client.model.moffice.BaseMoRequest;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DataSendApproval {
    private String code;
    private String currentUser;
//    private List<DisposalUsageDetailsDto> dataInventory;
//    private List<WhPublicationDetailDto> dataPublications;
    private BaseMoRequest objRequest;
}
