package com.smart.warehouse_return.services;

import com.smart.warehouse_return.model.dto.RrWarehouseDto;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import com.smart.warehouse_return.model.dto.CommodityInfoDTO;
import com.smart.warehouse_return.model.dto.ContractOrderDTO;
import com.smart.warehouse_return.model.dto.ReturnReceiptDetailsDTO;
import com.smart.warehouse_return.model.request.AccountingRequest;
import com.smart.warehouse_return.model.request.FeeReportRequest;
import com.smart.warehouse_return.model.request.ReturnReceiptDetailSearchRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface RrReturnReceiptDetailService {
    List<String> findAllByDistinctGlCode();
    List<String> findAllByDistinctNameCardPortal();
    CommodityInfoDTO findInfoById(Integer commodityTypeCategory);
    String importHasTagFromExcel(MultipartFile file, Integer returnReceiptId);
    Page<ReturnReceiptDetailsDTO> getReturnReceiptDetails(ReturnReceiptDetailSearchRequest searchRequest,
                                                          Pageable pageable);
    void deleteReturnReceiptDetail(Integer detailId);
    void deleteAllReturnReceiptDetails(Integer returnReceiptId);
    Map<String, Object> checkTagExist(String tagId);
    CommodityInfoDTO getCommodityInfoByName(String nameCardPortal);

    String saveOrUpdate(List<ReturnReceiptDetailsDTO> returnReceiptDetailsDTOList);

    BigDecimal getLatestUnitPrice(String commodityCode);
    BigDecimal getLatestPersonalizedPrice(String commodityCode);
    List<ContractOrderDTO> findContractNosByNameCardPortal(String nameCardPortal,Integer warehouseId);
    Map<String, Object> getExportInfo(Integer orderId);
    Integer findWarehouseIdByGlCode(String glCode);
    byte[] exportToExcelForAccountingRequest(AccountingRequest request);
    byte[] exportToExcelForReturnReport(Integer returnReceiptId);
    byte[] exportToExcelForWarehouseReport(Integer returnReceiptId);
    byte[] exportToExcelForFeeReport(FeeReportRequest request);
    byte[] exportDetailToExcel(Integer returnReceiptId);

    //huydq - SSV - 12/05 - begin
    BigDecimal getLatestUnitPublicationPrice(String commodityCode, String printLocation);
    //huydq - SSV - 12/05 - end

    Resource downloadTemplateCustom (Boolean hasTag);
    List<RrWarehouseDto> getWarehouseLst();
}


