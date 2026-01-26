package com.smart.disposal_usage.repository;

import com.microsoft.sqlserver.jdbc.SQLServerException;
import com.smart.disposal_usage.model.dto.DisposalUsageDetailMapPublicationDto;
import com.smart.disposal_usage.model.dto.DisposalUsageDetailsDto;
import com.smart.disposal_usage.model.dto.DtoCustom;
import com.smart.disposal_usage.model.dto.InventoryDto;
import com.smart.disposal_usage.model.entity.DisposalInventory;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageDetails;
import com.smart.disposal_usage.model.request.DisposalUsageDetailsSearchParam;
import com.smart.disposal_usage.model.response.*;
import com.smart.report.model.response.*;
import com.smart.transfer.entity.*;
import com.smart.transfer.model.dto.*;
import com.smart.transfer.model.response.DataBaoCaoPhoiLoiHongResponse;
import com.smart.transfer.model.response.NccResponse;
import com.smart.transfer.model.response.ResponseCustom;
import com.smart.warehouse_return.entity.RrInventory;
import com.smart.warehouse_return.entity.RrInventoryTag;
import com.smart.warehouse_return.entity.RrReturnReceiptDetail;
import com.smart.warehouse_return.model.dto.RrInventoryTagDTO;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.jdbc.core.RowCallbackHandler;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface NativeQueryRepository {
    List<IMbOption> getOptionRequestUnitFromDisposalUsageOrder ();
    List<IMbOption> getOptionWarehouseTypeFromDisposalUsageOrder ();
    List<IMbOption> getOptionRecommendationSourceFromDisposalUsageOrder ();
    List<IMbOption> getOptionCreatedUserFromDisposalUsageOrder ();

    List<InventoryResponse> getInventoryResponse (DisposalUsageDetailsSearchParam param);

    List<RecommendAccounting> getDataRecommendAccountingByCode (String code);
    List<QuantityAllocation> getDataQuantityAllocationByCode (String code);
    List<QuantityAllocation> getDataAllocationTableByIssuingBranchByCode (String code);
    List<QuantityAllocation> getDataAllocationTableByUnitByCode (String code);

    List<KeyAndValue> getListContractNo(List<Integer> goodsReceiptNoteDetailID);
    List<InventoryDto> findAllByWarehouseCodeInAndActive(List<String> warehouseCode, Integer active);

    List<DisposalUsageDetailsDto> findAllByCode(String code, Integer delete);

    List<InventoryDto> findAllByWarehouseCodeInAndActiveAndTag(List<String> warehouseCode, List<String> tag);

    InventoryDto findAllByWarehouseCodeAndActiveAndTag(String warehouseCode, String tag);

    BigDecimal getPersonalizationStella(Long wareHouseID);/// HoanNNT - SSV - 15/05 - lấy chi phái cá thể hóa
    BigDecimal getPersonalizationNoStella(Long wareHouseID);/// HoanNNT - SSV - 15/05 - lấy chi phái cá thể hóa
    List<DtoCustom> getPersonalizationPrice(List<Long> wareHouseID);/// HoanNNT - SSV - 15/05 - lấy chi phái cá thể hóa

    List<DtoCustom> getDcTransferOrderIDIsActive (); /// HoanNNT - MBB - 20/05 - Lấy ID những lệnh điều chuyển đang được sử dụng

    List<DcTransferOrderDTO> getPageDcTransferOrderIDIsActive (DcTransferOrderDTO.Request request,
                                                               List<Integer> excludedIdsToWarehouse); /// HoanNNT - MBB - 20/05 - Lấy ID những lệnh điều chuyển đang được sử dụng
    List<DisposalUsageDetailMapPublicationDto> getDisposalUsageDetailMapPublicationDtoByCode(String code);
    List<DisposalUsageDetailMapPublicationDto> getDisposalUsageDetailMapPublicationDtoForDetails(String printLocation,
                                                                                                 Integer wareHouseID,
                                                                                                 String commodityCode);
    List<ResponseCustom> countQuantityCardByListInventory (List<Integer> inventoryId); /// HoanNNT - MBB - 24/09
    List<NccResponse> getListNccResponseByListInventory (List<Integer> inventoryId); /// HoanNNT - MBB - 24/09

    List<DtoCustom> getRemainQuantityByListInventoryId (List<Integer> inventoryId);

    List<QuantityAllocation> getDataBangTongHopCapPhatVTHoaDonATMPOS (String code);
    List<InventoryReportResponse> getDataInventoryReport (List<Integer> warehouseId, String cardGroup,
                                                          String cardIssuer, List<String> codeL2,
                                                          List<Integer> parentID);

    List<InventoryReportResponse> getDataInventoryReportSLNhapKho (List<Integer> warehouseId, String startDate,
                                                                   String endDate);

    List<InventoryReportResponse> getDataInventoryReportSLTaiNhap (List<Integer> warehouseId, String startDate,
                                                                   String endDate);

    List<InventoryReportResponse> getDataInventoryReportSLDCDen (List<Integer> warehouseId, String startDate,
                                                                 String endDate);

    List<InventoryReportResponse> getDataInventoryReportSLXuatKho (List<Integer> warehouseId, String startDate,
                                                                   String endDate);

    List<InventoryReportResponse> getDataInventoryReportSLDCDDi (List<Integer> warehouseId, String startDate,
                                                                 String endDate);

    // ==== Đồng bộ logic tồn đầu kỳ với báo cáo tháng (inventoryReport) ====
    List<InventoryReportResponse> getDataInventoryReportSLDCDiChuaDongHoSo(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<InventoryReportResponse> getDataInventoryReportSLXDTLChuaDongHoSo(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<InventoryReportResponse> getDataInventoryReportAnPhamXuatDungTuDieuChuyen(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<InventoryReportResponse> getDataInventoryReportAnPhamXuatDungTuDieuChuyenChuaDongHoSo(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<DCSupplierResponse> getListNccTheoKho(Integer warehouseId, String transferBase);
    List<DCInventoryBySupplierResponse> getListHangHoaTheoNccVaKho(Integer warehouseId, List<Integer> supplierID,
                                                                   String transferBase);

    // Báo cáo tháng - ReportMonth
    List<ReportMonthResponse> getDataReportMonth(
            List<Integer> warehouseIds,
            String cardGroup,
            String cardIssuer,
            List<String> codeL2,
            List<Integer> parentID,
            List<String> codeL1,
            String nameL1,
            String nameL2
    );

    List<ReportMonthResponse> getDataReportMonthSLTonKhoHienTai(
            List<Integer> warehouseIds

    );

    List<ReportMonthResponse> getDataReportMonthSLNhapKho(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<ReportMonthResponse> getDataReportMonthSLTaiNhap(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<ReportMonthResponse> getDataReportMonthSLDCDen(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<ReportMonthResponse> getDataReportMonthSLXuatDungThanhLy(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<ReportMonthResponse> getDataReportMonthSLDCDi(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<ReportMonthResponse> getDataReportMonthInApp(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<ReportMonthResponse> getDataReportMonthInLo(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<ReportMonthResponse> getDataReportMonthInOutsource(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<ReportMonthResponse> getDataReportMonthXuatDCCN(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<ReportMonthResponse> getDataReportMonthPhoiLoi(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<ReportMonthResponse> getDataReportMonthPhoiInHong(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<ReportMonthResponse> getDataReportMonthPhoiInTest(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

//    List<ReportMonthResponse> getDataReportMonthTongCongPhoiLoiHong(
//            List<Integer> warehouseIds,
//            String startDate,
//            String endDate
//    );
//
//    List<ReportMonthResponse> getDataReportMonthTongTheIn(
//            List<Integer> warehouseIds,
//            String startDate,
//            String endDate
//    );

    List<ReportMonthResponse> getDataReportMonthDCDenTheoNgay(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    /**
     * Lấy số lượng ấn phẩm đi kèm (mã 52*) theo từng ngày trong tháng
     * Dùng để fill dữ liệu cho các dòng hàng hóa mã bắt đầu 52 trong báo cáo tháng
     */
    List<ReportMonth52Response> getDataReportMonthAnPhamTheoNgay(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<ReportMonthResponse> getDataReportMonthPhoiLoiHongTheoNgay(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<InventoryQtyAmountAgg> getDataInventoryInOutStockNhapKho(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<InventoryQtyAmountAgg> getDataInventoryInOutStockTaiNhap(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<InventoryQtyAmountAgg> getDataInventoryInOutStockXuatKho(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<IReportInventoryInOutStock> getDataInventoryInOutStockList(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    /**
     * Dùng để tính Tồn đầu kỳ theo công thức: tồn hiện tại - phát sinh từ startDate đến now.
     */
    List<InventoryQtyAmountAgg> getDataInventoryInOutStockCurrentStock(List<Integer> warehouseIds);

    /**
     * Lấy điều chuyển đến (ToWarehouseId) theo CommodityCodeL2 trong khoảng thời gian.
     */
    List<InventoryQtyAmountAgg> getDataInventoryInOutStockDCDen(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    /**
     * Lấy điều chuyển đi (FromWarehouseId) theo CommodityCodeL2 trong khoảng thời gian.
     */
    List<InventoryQtyAmountAgg> getDataInventoryInOutStockDCDi(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    // ==== Bổ sung để tính Tồn đầu kỳ giống báo cáo tháng (bao gồm HOLD + ẤN PHẨM) ====

    List<InventoryQtyAmountAgg> getDataInventoryInOutStockXuatDungThanhLyBiHold(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<InventoryQtyAmountAgg> getDataInventoryInOutStockDCDiBiHold(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<InventoryQtyAmountAgg> getDataInventoryInOutStockAnPhamXuatDungTuDC(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<InventoryQtyAmountAgg> getDataInventoryInOutStockAnPhamXuatDungTuDCBiHold(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    /**
     * Lấy danh sách HHDV cấp 2 từ danh mục (wh_CommodityTypeCategory) cho báo cáo tổng hợp nhập xuất tồn
     * Query từ bảng wh_CommodityTypeCategory,
     * Bao gồm đầy đủ thông tin: cardGroup, cardIssuer, commodityCodeL1, commodityNameL1, unit, etc.
     */
    List<IReportInventoryInOutStock> getDataInventoryInOutStockFromCategory(
            List<Integer> warehouseIds
    );


    List<DCInventoryBySupplierResponse> getInventoryByWarehouseIdForCode(Integer warehouseId, String transferBase);
    List<DCInventoryTransferBaseErrorResponse> getListHangHoaDieuChuyenXDPhoiLoiHongTheoKho(Integer warehouseId);

    List<DataBaoCaoPhoiLoiHongResponse> getDataBaoCaoDieuChuyenXuatDungPhoiLoiHong(Integer dcTransferOrderId);


    /**
     * Lấy dữ liệu báo cáo phôi lỗi hỏng cho nhiều kho
     */
    List<DataBaoCaoPhoiLoiHongResponse> getDefectiveCardBlankUsageTransferReportDataForMultipleWarehouses(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );
    List<TransferInfoDTO> getTransferInfoDTOByDCTransferOrderIdIn(List<Integer> dcTransferOrderId);
    List<DcTransferDetailsPublicationDTO> getDcTransferDetailsPublicationDTOByDCTransferOrderIdIn(List<Integer> dcTransferOrderId);
    Integer capNhatIdTheXuatDungTheoMaLenhXuatDung(String code, Integer status);
    List<DcTransferDetailsPublicationDTO> layAnPhamDiKemTuDieuChuyenBangCodeXuatDung(String codeXuatDung);
    Integer capNhatSoLuongTheXuatDungTheoList(List<DisposalInventory> inventories);
    List<DtoCustom> validateIdTheTrongKho (List<DisposalUsageDetailsDto> dtos) throws SQLServerException;
    Integer insertChiTietHangHoaLenhXuatDung(List<DisposalWhDisposalUsageDetails> inventories);
    Integer deleteHangHoaChiTietTheoMaLenhXuatDung(String code, Integer deleted);
    Integer capNhatSoLuongTheDieuChuyenTheoList(List<TransferInventory> inventories);
    List<DcTransferDetailsPublicationDTO> layAnPhamDiKemTuDieuChuyenBangIdLenhDieuChuyen(Integer dcTransferOrderId);
    Integer insertChiTietHangHoaLenhDieuChuyen(List<TransferDCTransferDetail> dcTransferDetails);
    Integer insertChiTietAnPhamDiKemLenhDieuChuyen(List<DcTransferDetailsPublicationEntity> dcTransferDetailsPublications);

    Integer insertHangHoaVaoKhoTuLenhTaiNhap(List<RrInventory> rrInventories);
    List<RrInventoryTagDTO> listIdTheTaiNhapTuXuatDungTheoIDLenhTaiNhap(Integer returnReceiptId);
    Integer insertIDTheVaoKhoTuLenhTaiNhap(List<RrInventoryTag> rrInventoryTags);

    List<RrInventory> layHangHoaTrongKhoTheoIdLenhTaiNhap(Integer returnReceiptId);
    List<RrInventoryTag> layIdTheTrongKhoTheoIdLenhTaiNhap(Integer returnReceiptId);

    Integer capNhatInventoryIdChoLenhTaiNhap(List<RrReturnReceiptDetail> rrReturnReceiptDetails);
    Integer capNhatInventoryIdChoTagTheoLenhTaiNhap(List<RrInventoryTag> rrInventoryTags);

    Integer deleteIdTheKhiTuDcChoiNoiBo(Integer dcTransferOrderId);
    Integer activeHangHoaTheoIdLenhDieuChuyen(Integer dcTransferOrderId, Integer active);
    Integer activeTheTheoIdLenhDieuChuyen(Integer dcTransferOrderId, Integer status);

    Integer insertHangHoaVaoKhoTuLenhDieuChuyen(List<TransferInventory> inventories);
    Integer deleteInventoryKhiTuDcChoiNoiBo(String inputCode);
    Integer insertIDTheVaoKhoTuLenhDieuChuyen(List<TransferInventoryTag> transferInventoryTags);

    Integer capNhatInventoryIdChoHangHoaLenhDieuChuyen(List<TransferDCTransferDetail> dcTransferDetails);

    Integer capNhatInventoryIdChoAnPhamDiKemLenhDieuChuyen(List<DcTransferDetailsPublicationDTO> dcTransferDetailsPublicationEntities);

    List<InventoryDto> getAccompanyingPublicationByWarehouseIds(List<Integer> warehouseIds);
    Integer insertTransferInfoTuLenhDeNghiDieuChuyen(List<TransferInfo> transferInfos);
    Integer insertTransferDetailTuLenhDeNghiDieuChuyen(List<TransferTransferDetail> transferDetails);
    Integer deleteTransferInfoByTransferOrderId(Integer transferOrderId);
    List<TransferTransferDetail> getTransferDetailExistTemTag(List<String> temTag) throws SQLServerException;
    List<DisposalInventory> layFullHangHoaTrongKhoTuMaLenhXuatDung(String code);

    Integer deleteFullDetailsDCTransferOrderId(TransferDCTransferOrder dCTransferOrder, String clientMessageId,
                                               String logError);
    List<TransferInfo> layTransferInfoTuIDLenhDeNghi(Integer transferOrderId);

    Integer insertCardImportExcelTransferOrder(List<CardImportExcelTransferOrder> cardImportExcelTransferOrders);

    Integer deleteCardImportExcelTransferOrder(Integer id, String code);

    void streamDataCardImportExcelTransferOrder(String sql, String code, RowCallbackHandler handler);

    List<ReportMonthResponse> getDataReportMonthSLDCDiChuaDongHoSo(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<ReportMonthResponse> getDataReportMonthSLXDTLChuaDongHoSo(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<ReportMonthResponse> getDataAnPhamXuatDungTuDieuChuyen(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    List<ReportMonthResponse> getDataAnPhamXuatDungTuDieuChuyenChuaDongHoSo(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    );

    Integer capTransferDetailStatus(Long transferOrderId, Integer status);

    Integer capToInventoryIDDetailsTheoIdLenhDC(Integer dcTransferOrderId);
    Integer capToIdPublicationTheoIdLenhDC(Integer dcTransferOrderId);

}


