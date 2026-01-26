package com.smart.transfer.repository.custom;

import org.springframework.data.domain.Page;
import com.smart.transfer.model.dto.TransferDetailGeneralInformationDTO;
import com.smart.transfer.model.request.TransferDetailSearchRequest;

public interface TransferDetailRepositoryCustom {
    Page<TransferDetailGeneralInformationDTO> search(TransferDetailSearchRequest request);
}