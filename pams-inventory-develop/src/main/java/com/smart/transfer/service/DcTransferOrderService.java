package com.smart.transfer.service;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import com.smart.common.rest_client.model.moffice.BaseMoRequest;
import com.smart.transfer.model.dto.DcTransferOrderDTO;
import com.smart.warehouse.model.dto.AttachmentDTO;

import java.util.List;


public interface DcTransferOrderService {

    DcTransferOrderDTO importTransferCard(MultipartFile file, int dcTransferOrderId);

    DcTransferOrderDTO importTransferNoCard(MultipartFile file, int dcTransferOrderId);

    DcTransferOrderDTO getDetailDcTransferOrder(int dcTransferOrderID, String name, String code, String tag, Pageable pageable);
    DcTransferOrderDTO searchDetailDcTransferOrder(int dcTransferOrderID, String text, Pageable pageable);

    DcTransferOrderDTO saveTransferOrderDraft(DcTransferOrderDTO dcTransferOrderDTO);


    void submitTransferOrder(Integer id);

    Page<DcTransferOrderDTO> getAllDcTransferOrder(DcTransferOrderDTO.Request request, Pageable pageable);

    DcTransferOrderDTO saveSuggestion(int fromWarehouseId, String transferType, int type, boolean personalizedCard,
                                      List<Integer> transferOrderIds, String transferBase,
                                      Integer dcTransferOrderID, int isViewList,
                                      String transferorFullNameUser, String transferorPosition,
                                      String transfereeFullNameUser, String transfereePosition,
                                      String transferorFullNameUser2, String transferorPosition2,
                                      String transfereeFullNameUser2, String transfereePosition2,
                                      String requestForIssuanceUser, String createTableUser, String controlledByUser,
                                      String deptManagerOperationsSupportUser, String issuingPartyUser,
                                      String receivingPartyUser, String platformMerchantManagerUser,
                                      String executiveBoardDigitalOpsCardCenterUser);

    void deleteTransferOrder(Integer id);

    byte[] exportExcelDcTransfer(DcTransferOrderDTO.Request request);


    void approvalDcTransfer(int dcTransferOrderId, BaseMoRequest baseMoRequest);

    Page<AttachmentDTO> getListFileTransferOrder(DcTransferOrderDTO.FileRequest request);

    DcTransferOrderDTO updateFileInfoOrder(DcTransferOrderDTO dcTransferOrderDTO);
}


