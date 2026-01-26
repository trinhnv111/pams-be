package com.smart.transfer.service;

import com.smart.transfer.entity.DcTransferDetailsPublicationEntity;
import com.smart.transfer.entity.TransferDCTransferDetail;
import com.smart.transfer.entity.TransferInventory;
import com.smart.transfer.model.dto.DcTransferDetailDTO;

import java.util.List;
import java.util.Map;

public interface DcTransferDetailsPublicationService {

    List<DcTransferDetailsPublicationEntity> findAllByDcTransferDetailsId(Integer dcTransferDetailsId);

    List<DcTransferDetailDTO> savePublicationForDetail(Integer fromWareHouse, List<TransferDCTransferDetail> detail,
                                                       Map<String, TransferInventory> anPhamMap);

    Boolean updatePublicationForDetail(List<DcTransferDetailsPublicationEntity> req, TransferDCTransferDetail detail);
    Boolean updateListDetailPublicationForDetail(List<DcTransferDetailsPublicationEntity> req, Integer fromWareHouse, List<TransferDCTransferDetail> detailList);

}