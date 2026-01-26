package com.smart.disposal_usage.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import com.smart.common.rest_client.model.moffice.BaseMoRequest;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class LiquidationDetailDto {
    private String createdBy;

    private Instant createdDTG;

    private String code;

    private Integer orderId;

    private Integer status;

    private BaseMoRequest objRequest;

    private String directorDigitalOpsCardCenterUser;
    private String formCreatorUser;
    private String digitalOperationCardServiceCenterUser;
    private String directorOperationsDivisionUser;

    private List<DisposalUsageDetailsDto> disposalUsageDetails = new ArrayList<>();




    private List<GoodsInventoryDTO> disposalUsageDetail = new ArrayList<>();

    private List<PublicationDetailLiquidationDto> publicationDetails = new ArrayList<>();
}
