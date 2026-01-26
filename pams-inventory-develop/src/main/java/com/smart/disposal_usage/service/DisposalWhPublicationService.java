package com.smart.disposal_usage.service;

import com.smart.disposal_usage.model.dto.PublicationDetailLiquidationDto;
import com.smart.disposal_usage.model.dto.WhPublicationDetailDto;

import java.util.List;

public interface DisposalWhPublicationService {
    List<WhPublicationDetailDto> getListPublicationsByCode(String code);

    WhPublicationDetailDto updatePublicationDetail(Long id, WhPublicationDetailDto dto);

    void deletePublicationDetail(Long id);

    WhPublicationDetailDto createPublicationDetail(WhPublicationDetailDto dto);

    void savePublicationDetails(List<PublicationDetailLiquidationDto> publicationDetailDtos, String code);
}
