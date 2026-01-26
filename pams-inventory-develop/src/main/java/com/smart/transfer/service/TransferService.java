package com.smart.transfer.service;

import com.smart.transfer.entity.TransferTransferDetail;
import com.smart.transfer.model.dto.*;
import com.smart.transfer.model.request.TransferDetailSearchRequest;
import com.smart.transfer.model.response.GeneralInfoDetailResponse;
import com.smart.transfer.model.response.GeneralInfoResponse;
import com.smart.transfer.model.response.TransferDetailDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface TransferService {
    Page<TransferDetailDTO> getAllTransferDetails(Integer id, Pageable pageable);
    GeneralInfoResponse getGeneralInfo();
    void deleteTransfer(Integer id);
    //    InputStream importFileExcel(Integer id, MultipartFile file) throws IOException;    //huydq_16_04_25
    List<CommodityTypeDTO> findAllCommodityType();
    List<CommodityTypeDTO> commodityTypeSearch(String breadCrumbCode);
    TransferTransferDetail saveTransferDetail(boolean importFile, Integer id, List<CommodityTypeDTO> input);
    TransferOrderGeneralInformationDTOCustom getGeneralInformationById(Integer id);
    Page<TransferDetailGeneralInformationDTO> search(TransferDetailSearchRequest request);
    byte[] exportExcel(Integer transferOrderId, String searchText, Boolean status);
    void deleteTransferOrder(Integer id);
    void cancelTransferOrder(Integer id);
    void cancelTransferOrderDc(Integer id);

    List<AccessoryDTO> getCommodityAccessories(Integer transferOrderId);
    List<InventoryContractDTO> getInventoryContracts(Integer transferDetailId);
    void saveInventoryTags(boolean create, List<TransferDetailDTO> input);
    GeneralInfoDetailResponse getDetailTransferOrder(Integer id);
    Page<InvHistoryDTO> getListHistory(Long id, Pageable pageable);
    Page<InvHistoryDTO> getListHistoryForDc(Long id, Pageable pageable);
    void sendTCKTTransfer(Integer id);
    void sendTCKTTransferDC(Integer id);

    TransferOrderDTO getTransferOrderDTOById(Integer transferOrderId);
    TransferOrderDTO startLuongDCNgam(Integer transferOrderId, HttpServletRequest httpRequest);
}


