package com.smart.disposal_usage.service;


import com.microsoft.sqlserver.jdbc.SQLServerException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;
import com.smart.disposal_usage.model.dto.*;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageOrders;
import com.smart.disposal_usage.model.request.DataSendApproval;
import com.smart.disposal_usage.model.request.DisposalUsageDetailsSearchParam;

import java.io.IOException;
import java.util.List;

public interface DisposalDisposalUsageDetailsService {

    Page<InventoryDto> getListInventoryByWarehouseIdAndKey(DisposalUsageDetailsSearchParam requestParam);


    DisposalUsageDetailsDto createDisposalUsageDetails( DisposalUsageDetailsDto dto);

    DisposalUsageDetailsDto updateDisposalUsageDetails(Long disposalUsageDetailsId, DisposalUsageDetailsDto dto);

    void deleteDisposalUsageDetails(Long disposalUsageDetailsId);

    void importFileExcel(MultipartFile file, String code, String type);

    DisposalUsageOrdersDto sendApproval(DataSendApproval requestParam, String action, HttpServletRequest httpRequest) throws SQLServerException;

    DisposalWhDisposalUsageOrders importExportUsing(String importType, MultipartFile file,
                                                     String currentCode, String currentUser,
                                                    HttpServletRequest request);

    Page<InventoryDto> getListDataByCode(DisposalUsageDetailsSearchParam requestParam);


    void deleteByCode(String code);


    byte[] exportReport( String startTime, String endTime, String listCode) throws IOException;

    List<InventoryDto> getListForCheck(String warehouseId);

    ExportDocumentDto exportDocumentAndSaveDraftLiquidation(LiquidationDetailDto liquidationDto);

    byte[] getTemplateLiquidation();

    void exportFileExportUsing (String code, String type);

    Resource downloadTemplateCustom (String originComponentType, String importType);

    Page<InventoryDto> getListPublicationDetailByWarehouseIdAndKey(DisposalUsageDetailsSearchParam requestParam);

    String generateCode(String prefix);

    /// Hàm lưu chi tiết hàng hóa trong lệnh xuất dùng
    DisposalUsageDetailsDto saveDisposalUsageDetails(DisposalUsageDetailsDto dto, String action,String currentUser);

    /// Hàm lưu chi tiết ấn phẩm trong lệnh xuất dùng
    WhPublicationDetailDto saveWhPublicationDetailDto(WhPublicationDetailDto dto, String action,String currentUser);

    DisposalWhDisposalUsageOrders submitTransferOrder(String code);

    void deleteDetails (List<Integer> ids, String type);

    List<InventoryDto> getAccompanyingPublicationByWarehouseIds(List<Integer> warehouseIds);/// HoanNNT - SSV - 14/05

    void exportDataExportUsingToExcel (String code, HttpServletRequest request);/// CR_049

}
