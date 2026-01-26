package com.smart.transfer.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import com.smart.transfer.model.dto.*;
import com.smart.transfer.model.request.FindTE66Request;
import com.smart.transfer.model.request.TransferDetailSearchRequest;
import com.smart.transfer.model.response.WhCommodityTypeCategoryProjection;
import com.smart.warehouse.model.dto.AttachmentDTO;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface TransferRequestService {
    TransferOrderDTO createOrUpdateTransferOrder(TransferOrderDTO transferOrderDTO);

    ImportResultWithFile importNormalCard(MultipartFile file, Integer transferOrderId, HttpServletRequest request) throws IOException;

    List<NormalCardImportDTO> saveManualTransferRequest(List<NormalCardImportDTO> dtos, Integer transferOrderId);

    ImportResult<NormalCardImportDTO> readExcelFileForNormalCard(MultipartFile file);

    Page<NormalCardImportDTO> getDetails(TransferDetailSearchRequest transferDetailSearchRequest, Pageable pageable);

    AttachmentDTO uploadSupplementaryDocument(Long refId, MultipartFile file);

//    TransferOrderDTO saveCompleteTransferRequest(TransferRequestCompleteDTO completeDTO);

    List<String> findAllByDistinctBlankTypeTE66();

    List<String> findAllByDistinctProductTypeTE66();

    List<String> findAllByDistinctCardBlankTE66();

    List<String> findAllByDistinctCardRankTE66();

    List<String> findAllByDistinctNameCardPortal();

    List<String> findAllByDistinctGlCode();

    List<String> findAllByDistinctName();

    void updateOrderSaveDraft(Integer transferOrderId, Integer saveDraft);  ////huydq - SSV - 25/04 - fix theo logic pentest

    void deleteTransferDetail(Integer detailId);

    ImportResult<HiCardImportDTO> readExcelFileForHiCard(MultipartFile file);

    ImportResultWithFile importHiCardFromFile(MultipartFile file, Integer transferOrderId) throws IOException;

    List<HiCardImportDTO> saveManualHiCardRequest(List<HiCardImportDTO> dtos, Integer transferOrderId);

    Page<HiCardImportDTO> getHiDetails(TransferDetailSearchRequest transferDetailSearchRequest, Pageable pageable);

    void deleteAllDetailsForTransferOrder(Integer transferOrderId);

    Map<String, List<String>> getAllCardRanksForHi();

    List<SmbCardImportDTO> saveManualSmbCardRequest(List<SmbCardImportDTO> dtos, Integer transferOrderId);

    Page<SmbCardImportDTO> getSmbDetails(TransferDetailSearchRequest transferDetailSearchRequest, Pageable pageable);

    ImportResultWithFile importSmbCardFromFile(MultipartFile file, Integer transferOrderId) throws IOException;

    ImportResult<SmbCardImportDTO> readExcelFileForSmbCard(MultipartFile file);

    TransferCommodityTypeCategoryDTO findCommodityTypeByName(String name);

    String updateTransferStatus(Integer transferDetailId, boolean transfer);

    byte[] exportTransferDetailsToWord(Integer transferOrderId) throws IOException;

    byte[] exportTransferDetailsToExcel(Integer transferOrderId) throws IOException;

    List<TransferBaseDTO> findAllTransferBaseByCommonType(String commonType);

    WhCommodityTypeCategoryProjection findByTE66(FindTE66Request findTE66Request);//huydq

    List<String> findAllPrintLocation(String commodityCode);

    String findCommodityCodeByNameCardPortal(String nameCardPortal); //huydq - SSV - 12/05
    //CR_044 bg
    byte[] exportCardDetail(Integer transferOrderId, Boolean isView) throws IOException;
    byte[] exportCardTest(Integer transferOrderId) throws IOException;

    //CR_044 end
    void exportLogCardImportExcelTransferOrder(String code,HttpServletResponse response);

}


