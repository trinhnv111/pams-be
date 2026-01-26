package com.smart.disposal_usage.model.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import com.smart.disposal_usage.model.dto.DisposalUsageDetailsDto;
import com.smart.disposal_usage.model.dto.WhPublicationDetailDto;

import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DataLiquidationFull {
    private String code;
    private List<DisposalUsageDetailsDto> dataInventory;
    private List<WhPublicationDetailDto> dataPublications;

    private String directorDigitalOpsCardCenterUser;
    private String formCreatorUser;
    private String digitalOperationCardServiceCenterUser;
    private String directorOperationsDivisionUser;
}
