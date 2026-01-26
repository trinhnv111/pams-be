package com.smart.transfer.service;

import com.smart.transfer.entity.TransferDCTransferDetail;
import com.smart.transfer.model.dto.DCInventoryBySupplierResponse;
import com.smart.transfer.model.dto.DCSupplierResponse;
import com.smart.transfer.model.dto.DcTransferDetailDTO;
import com.smart.transfer.model.dto.DcTransferDetailsV2DTO;
import com.smart.transfer.model.request.DefectiveCardBlankTransferReportRequest;
import com.smart.transfer.model.response.InventoryInforBBBGDto;

import java.io.IOException;
import java.util.List;
import java.util.Map;


public interface DcTransferDetailService {

    DcTransferDetailDTO createDcTransferDetail(DcTransferDetailDTO transferDetailDTO);

    void saveListDcTransferDetail(List<DcTransferDetailDTO> dcTransferDetailDTOList, int dcTransferOrderID);

    DcTransferDetailDTO updateDcTransferDetail(DcTransferDetailDTO transferDetailDTO);
    DcTransferDetailDTO updateDcTransferDetailCTHType2(DcTransferDetailDTO transferDetailDTO);
    Boolean deleteDcTransferDetailCTHType2(DcTransferDetailDTO transferDetailDTO);

    void deleteDcTransferDetail(int dcTransferDetailID);
    byte[] exportToExcelForAssignmentCardBranch(Integer dcTransferOrderId);
    byte[] exportToExcelForMaterialTransferReceipt(Integer dcTransferOrderId);
    byte[] exportToExcelForCardMaterialDeliveryDispatchDetailsByOrderId(Integer dcTransferOrderId);
    byte[] exportToExcelByOrderId(Integer dcTransferOrderId)  throws IOException;

    InventoryInforBBBGDto getBBCByGoodsReceiptNoteDetailID(Integer id);

    ///  26/04/2025 Mkhai BEGINNNNNNNN
    InventoryInforBBBGDto.IStellaPrice getStellaPrice(Integer wareHouseId);
    ///  26/04/2025 Mkhai ENDDDDDDDDD

    ///
    ///  05/05/2025 Mkhai BEGINNNNNNNN
    DcTransferDetailsV2DTO.saveListResponse createListDcTransferDetail(List<DcTransferDetailDTO> list);
    ///  05/05/2025 Mkhai ENDDDDDDDDD


    List<DcTransferDetailsV2DTO.publicationForDetail> getListPublication(Integer dcTransferDetailsId, Integer wareHouseId, String printLocation);
    ///  05/05/2025 Mkhai ENDDDDDDDDD

    List<DcTransferDetailsV2DTO.getListNccResponse> getListNcc(DcTransferDetailsV2DTO.getListNccRequest request);

    TransferDCTransferDetail getByTag(DcTransferDetailsV2DTO.getByTag request, List<String> codeTiepQuy);
    Boolean checkNextStep(Integer hasError,Integer dcTransferOrderId);

    Map<String, List<DcTransferDetailsV2DTO.publicationForDetail>> getMapListPublication(List<Integer> dcTransferDetailsId);

    List<DcTransferDetailDTO> saveAll(List<DcTransferDetailDTO> list, Integer dcTransferOrderId);
    List<DCSupplierResponse> getListNccTheoKho(Integer warehouseId, String transferBase);
    List<DCInventoryBySupplierResponse> getListHangHoaTheoNccVaKho(Integer warehouseId, List<Integer> supplierID,
                                                                   String transferBase);

//    void dieuChuyenTrongDonViKhiPheDuyetDeNghi();

    byte[] exportToExcelByOrderIdWithTransferBaseError(Integer dcTransferOrderId, String code)  throws IOException;

    /**
     * Xuất báo cáo điều chuyển phôi lỗi hỏng theo KHO + khoảng thời gian.
     */
    byte[] exportDefectiveCardBlankTransferToExcel(DefectiveCardBlankTransferReportRequest request) throws IOException;

    List<DcTransferDetailDTO> apiValidateDataInDb(Integer dcTransferOrderId);

}

