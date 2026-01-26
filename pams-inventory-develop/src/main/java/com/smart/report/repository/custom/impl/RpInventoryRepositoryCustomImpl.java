package com.smart.report.repository.custom.impl;

import com.alibaba.excel.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;
import com.smart.common.utils.CardSchemaBaseRepository;
import com.smart.report.model.request.RpInventorySearchRequest;
import com.smart.report.model.response.*;
import com.smart.report.repository.custom.RpInventoryRepositoryCustom;

import java.util.*;

@Repository
@RequiredArgsConstructor
@Slf4j
public class RpInventoryRepositoryCustomImpl extends CardSchemaBaseRepository implements RpInventoryRepositoryCustom {
    @Override
    public Page<RpInventoryResponse> findAllInventoryInWarehouse(RpInventorySearchRequest request) {
        StringBuilder query = new StringBuilder();
        Map<String, Object> params = new HashMap<>();

        query.append("SELECT DISTINCT i.warehouseID, i.commodityNameL2, i.commodityTypeCategoryID ")
                .append("FROM card.wh_Inventory i WHERE i.Deleted = 0 ");

        if (request.getWarehouseIds() != null && !request.getWarehouseIds().isEmpty()) {
            query.append("AND i.warehouseID IN (:warehouseIds) ");
            params.put("warehouseIds", request.getWarehouseIds());
        }

        if (StringUtils.isNotBlank(request.getCommodityNameL2())) {
            query.append("AND i.commodityNameL2 LIKE :commodityNameL2 ");
            params.put("commodityNameL2", appendLikeExpression(request.getCommodityNameL2()));
        }

        return getListPagination(query.toString(), params, request, RpInventoryResponse.class, "warehouseID");
    }

    @Override
    public List<DataTotalInventoryByMonth> getDataTotalCardRegularAndCardHi(List<Long> warehouseId, String mouth) {
        if (StringUtils.isNotBlank(mouth) && CollectionUtils.isNotEmpty(warehouseId)) {
            String query = "SELECT   \n" +
                    " wCTC.CardLine as cardLine  \n" +
                    ", wCTC.NameCardPortal as  nameCardPortal  \n" +
                    ", wCTC.CardIssuer as cardIssuer  \n" +
                    ", cM004.CommonName as cardIssuerName  \n" +
                    ", wTO.Type as type  \n" +
                    ", wTO.PersonalizedCard as personalizedCard  \n" +
                    ", wTD.Location as location  \n" +
                    ", wTO.Error as error  \n" +
                    ", CASE WHEN wTO.Type = 0 AND wTO.PersonalizedCard = 1  \n" +
                    " THEN SUM(COALESCE(wTD.DCQuantityTransfer,0)) END AS  totalQuantityInAppHO  \n" +
                    ", CASE WHEN wTD.Location = 'In Outsource' AND wTO.PersonalizedCard = 1  \n" +
                    " THEN SUM(COALESCE(wTD.DCQuantityTransfer,0)) END AS  totalQuantityInMK  \n" +
                    ", CASE WHEN wTD.Location = 'In HO' AND wTO.PersonalizedCard = 1  \n" +
                    " THEN SUM(COALESCE(wTD.DCQuantityTransfer,0)) END AS  totalQuantityInHO  \n" +
                    ", CASE WHEN wTO.Error = 1  \n" +
                    " THEN SUM(COALESCE(wTD.DCQuantityTransfer,0)) END AS  totalQuantityError  \n" +
                    ", CASE WHEN wTO.PersonalizedCard = 0  \n" +
                    " THEN SUM(COALESCE(wTD.DCQuantityTransfer,0)) END AS  totalQuantityCardBlank  \n" +
                    " FROM card.wh_DCTransferDetails wTD  \n" +
                    " JOIN card.wh_DCTransferOrders wTO ON wTD.DCTransferOrderID = wTO.DCTransferOrderID AND wTO.Status = 12   \n" +
                    " JOIN card.wh_CommodityTypeCategory wCTC ON wTD.CommodityCodeL2 = wCTC.Code\n" +
                    " LEFT JOIN card.wh_Common_Card cM004 ON wCTC.CardIssuer = cM004.CommonCode\n" +
                    " WHERE  wTO.FromWarehouseID IN (:warehouseId) \n" +
                    " AND wTO.CreatedDTG >= DATEFROMPARTS(RIGHT(:mouth, 4), LEFT(:mouth, 2), 1)\n" +
                    " AND wTO.CreatedDTG <= DATEADD(DAY, 1, EOMONTH(DATEFROMPARTS(RIGHT(:mouth, 4), LEFT(:mouth, 2), 1)))\n" +
                    "GROUP BY\n" +
                    " wCTC.NameCardPortal  \n" +
                    " , wCTC.CardIssuer  \n" +
                    " , wTO.Type  \n" +
                    " , wTO.PersonalizedCard  \n" +
                    " , wTD.Location  \n" +
                    " , wTO.Error  \n" +
                    " , wCTC.CardLine  \n" +
                    ", cM004.CommonName ";
            Map<String, Object> params = new HashMap<>();
            params.put("warehouseId", warehouseId);
            params.put("mouth", mouth);
            return getList(query, params, DataTotalInventoryByMonth.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<DataTotalInventoryByMonth> getDataTotalCardBlank(List<Long> warehouseId, String mouth,
                                                                 List<String> codeActive,
                                                                 List<String> codeVisa,
                                                                 List<String> codeJCB,
                                                                 List<String> codeVisaHi,
                                                                 List<String> codePrinterInk,
                                                                 List<String> codeCardPrinter) {
        if (StringUtils.isNotBlank(mouth) && CollectionUtils.isNotEmpty(warehouseId)) {
            String query = "SELECT \n" +
                    "  wTD.ToWarehouseName as toWarehouseName \n" +
                    " , CONVERT(VARCHAR, wTO.CreatedDTG,103) as createdDTG \n" +
                    " ,wTD.CommodityCodeL2 as commodityCodeL2 \n" +

//                    " , CASE WHEN TRIM(wTD.CommodityCodeL2) = '511009010' \n" +
                    " , CASE WHEN TRIM(wTD.CommodityCodeL2) IN (:codeActive) \n" +
                    "  THEN SUM(COALESCE(wTD.DCQuantityTransfer,0)) END AS  totalActivePlus \n" +

//                    " , CASE WHEN TRIM(wTD.CommodityCodeL2) = '511004105' \n" +
                    " , CASE WHEN TRIM(wTD.CommodityCodeL2) IN (:codeVisa) \n" +
                    "  THEN SUM(COALESCE(wTD.DCQuantityTransfer,0)) END AS  totalModernYouth \n" +

//                    " , CASE WHEN TRIM(wTD.CommodityCodeL2) = '511003100' \n" +
                    " , CASE WHEN TRIM(wTD.CommodityCodeL2) IN (:codeJCB) \n" +
                    "  THEN SUM(COALESCE(wTD.DCQuantityTransfer,0)) END AS  totalJCB \n" +

//                    " , CASE WHEN TRIM(wTD.CommodityCodeL2) = '511004200' \n" +
                    " , CASE WHEN TRIM(wTD.CommodityCodeL2) IN (:codeVisaHi) \n" +
                    "  THEN SUM(COALESCE(wTD.DCQuantityTransfer,0)) END AS  totalVisaHi \n" +

//                    " , CASE WHEN TRIM(wTD.CommodityCodeL2) = '523009004' \n" +
                    " , CASE WHEN TRIM(wTD.CommodityCodeL2) IN (:codePrinterInk) \n" +
                    "  THEN SUM(COALESCE(wTD.DCQuantityTransfer,0)) END AS  totalPrinterInk \n" +

//                    " , CASE WHEN TRIM(wTD.CommodityCodeL2) = '523009006' \n" +
                    " , CASE WHEN TRIM(wTD.CommodityCodeL2) IN (:codeCardPrinter) \n" +
                    "  THEN SUM(COALESCE(wTD.DCQuantityTransfer,0)) END AS  totalCardPrinter \n" +

                    " FROM card.wh_DCTransferDetails wTD \n" +
                    " JOIN card.wh_DCTransferOrders wTO ON wTD.DCTransferOrderID = wTO.DCTransferOrderID AND wTO.Status = 12 \n" +
                    " WHERE TRIM(wTD.CommodityCodeL2) IN (:totalCode)\n" +
                    " AND wTO.FromWarehouseID IN (:warehouseId) \n" +
                    " AND wTO.CreatedDTG >= DATEFROMPARTS(RIGHT(:mouth, 4), LEFT(:mouth, 2), 1)\n" +
                    " AND wTO.CreatedDTG <= DATEADD(DAY, 1, EOMONTH(DATEFROMPARTS(RIGHT(:mouth, 4), LEFT(:mouth, 2), 1)))\n" +
                    "GROUP BY\n" +
                    " wTD.ToWarehouseName \n" +
                    " ,CONVERT(VARCHAR, wTO.CreatedDTG,103) \n" +
                    " ,wTD.CommodityCodeL2 ";
            Map<String, Object> params = new HashMap<>();
            params.put("warehouseId", warehouseId);
            params.put("mouth", mouth);
            params.put("codeActive", codeActive);
            params.put("codeVisa", codeVisa);
            params.put("codeJCB", codeJCB);
            params.put("codeVisaHi", codeVisaHi);
            params.put("codePrinterInk", codePrinterInk);
            params.put("codeCardPrinter", codeCardPrinter);
            List<String> totalCode = new ArrayList<>();
            totalCode.addAll(codeActive);
            totalCode.addAll(codeVisa);
            totalCode.addAll(codeJCB);
            totalCode.addAll(codeVisaHi);
            totalCode.addAll(codePrinterInk);
            totalCode.addAll(codeCardPrinter);
            params.put("totalCode", totalCode);
            return getList(query, params, DataTotalInventoryByMonth.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<DataMauTongHop1TheoNam> getDataMauTongHop1TheoNam(List<Long> warehouseId, String startDate, String endDate,
                                                                  String cardGroup, String commodityCodeL2) {
        if (StringUtils.isNotBlank(startDate) && CollectionUtils.isNotEmpty(warehouseId) && StringUtils.isNotBlank(endDate)) {
            String query = "WITH\n" +
                    "    SoLuongTonKhoHODauNam AS (\n" +
                    "        SELECT\n" +
                    "            wI.CommodityCodeL2,\n" +
                    "            SUM(wI.Quantity - wI.exportquantity) as Quantity\n" +
                    "        FROM card.wh_Inventory wI\n" +
                    "                 JOIN card.wh_CommodityTypeCategory wCTC ON wCTC.Code = wI.CommodityCodeL2\n" +
                    "        WHERE YEAR(wI.CreatedDTG) = (YEAR(CONVERT(DATETIME, :startDate ,103))-1)\n" +
                    "          AND wI.wareHouseID IN (:warehouseId)\n" +
                    "          AND (:cardGroup IS NULL OR wCTC.CardGroup = :cardGroup)\n" +
                    "          AND (:commodityCodeL2 IS NULL OR wI.CommodityCodeL2 = :commodityCodeL2)\n" +
                    "          AND wi.Deleted = 0 and wi.Active = 1 \n" +
                    "        GROUP BY wI.CommodityCodeL2\n" +
                    "    ),\n" +
                    "    TongSLDaNhapKho AS (\n" +
                    "        SELECT\n" +
                    "            wAP.CommodityCodeL2\n" +
                    "             , SUM(wGRND.QuantityReceived) as TotalQuantity\n" +
                    "             , SUM(wGRND.QuantityReceived) as QuantityReceived\n" +
                    "        FROM card.wh_AssignmentProduct wAP\n" +
                    "         JOIN card.wh_GoodsReceiptNoteDetail wGRND ON wAP.AssignmentProductID = wGRND.AssignmentProductID\n" +
                    "         JOIN card.wh_GoodsReceiptNote wGRN ON wGRND.GoodsReceiptNoteID = wGRN.GoodsReceiptNoteID AND wGRN.Status = 12\n" +
                    "         JOIN card.wh_CommodityTypeCategory wCTC ON wCTC.Code = wAP.CommodityCodeL2\n" +
                    "        WHERE wGRN.CreatedDTG >= CONVERT(DATETIME, :startDate ,103)\n" +
                    "          AND wGRN.CreatedDTG <= DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))\n" +
                    "          AND wGRN.WarehouseID IN (:warehouseId)\n" +
                    "          AND (:commodityCodeL2 IS NULL OR wAP.CommodityCodeL2 = :commodityCodeL2)\n" +
                    "          AND (:cardGroup IS NULL OR wCTC.CardGroup = :cardGroup)\n" +
                    "        GROUP BY wAP.CommodityCodeL2\n" +
                    "    ),\n" +
                    "    SoLuongXuatDungTrongKy AS (\n" +
                    "        SELECT\n" +
                    "            CommodityCodeL2\n" +
                    "             , SUM(tongSLSuDung) AS tongSLSuDung\n" +
                    "             , SUM(sLInThanhCongHO) AS sLInThanhCongHO\n" +
                    "             , SUM(sLInThueNgoai) AS sLInThueNgoai\n" +
                    "             , SUM(sLInLoi) AS sLInLoi\n" +
                    "             , SUM(sLXuatCNInPhanTan) as sLXuatCNInPhanTan\n" +
                    "        FROM (\n" +
                    "                 SELECT\n" +
                    "                     wI.CommodityCodeL2\n" +
                    "                      , SUM(wDTD.DCQuantityTransfer) AS tongSLSuDung\n" +
                    "                      , CASE WHEN wDTD.Location = 'In HO' THEN SUM(wDTD.DCQuantityTransfer)\n" +
                    "                     END AS sLInThanhCongHO\n" +
                    "                     ,SUM( CASE WHEN LOWER(wDTD.Location) = 'in outsource' THEN wDTD.DCQuantityTransfer ELSE null END ) " +
                    "                      AS sLInThueNgoai\n" +
//                    "                      , CASE WHEN wDTD.Location = 'In Outsouce' THEN SUM(wDTD.DCQuantityTransfer)\n" +
//                    "                     END AS sLInThueNgoai\n" +
                    "                      , CASE WHEN wDTO.Error = 1 THEN SUM(wDTD.DCQuantityTransfer)\n" +
                    "                     END AS sLInLoi\n" +
                    "                      , CASE WHEN wDTO.PersonalizedCard = 0 AND wDTO.Error <> 1 THEN SUM(wDTD.DCQuantityTransfer)\n" +
                    "                     END AS sLXuatCNInPhanTan\n" +
                    "                 FROM card.wh_DCTransferDetails wDTD\n" +
                    "                  JOIN card.wh_DCTransferOrders wDTO ON wDTD.DCTransferOrderID = wDTO.DCTransferOrderID AND wDTO.Status = 12\n" +
                    "                  JOIN card.wh_Inventory wI ON wDTD.InventoryID = wI.inventoryId\n" +
                    "                  JOIN card.wh_CommodityTypeCategory wCTC ON wCTC.Code = wDTD.CommodityCodeL2\n" +
                    "                 WHERE wDTO.CreatedDTG >= CONVERT(DATETIME, :startDate ,103)\n" +
                    "                   AND wDTO.CreatedDTG <= DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))\n" +
                    "                   AND wDTO.FromWarehouseID IN (:warehouseId)\n" +
                    "                   AND (:commodityCodeL2 IS NULL OR wI.CommodityCodeL2 = :commodityCodeL2)\n" +
                    "                   AND (:cardGroup IS NULL OR wCTC.CardGroup = :cardGroup)\n" +
                    "                 GROUP BY\n" +
                    "                     wI.CommodityCodeL2\n" +
                    "                        , wDTD.Location\n" +
                    "                        , wDTO.Error\n" +
                    "                        , wDTO.PersonalizedCard\n" +
                    "             ) a\n" +
                    "        GROUP BY a.CommodityCodeL2\n" +
                    "    ),\n" +
                    "    ChiTietXuatDungThanhCongTungThang AS (\n" +
                    "        SELECT\n" +
                    "            a.commodityCodeL2,\n" +
                    "            SUM(CASE WHEN a.month like '01%' THEN a.soLuong ELSE 0 END) AS soLuongThang1,\n" +
                    "            SUM(CASE WHEN a.month like '02%' THEN a.soLuong ELSE 0 END) AS soLuongThang2,\n" +
                    "            SUM(CASE WHEN a.month like '03%' THEN a.soLuong ELSE 0 END) AS soLuongThang3,\n" +
                    "            SUM(CASE WHEN a.month like '04%' THEN a.soLuong ELSE 0 END) AS soLuongThang4,\n" +
                    "            SUM(CASE WHEN a.month like '05%' THEN a.soLuong ELSE 0 END) AS soLuongThang5,\n" +
                    "            SUM(CASE WHEN a.month like '06%' THEN a.soLuong ELSE 0 END) AS soLuongThang6,\n" +
                    "            SUM(CASE WHEN a.month like '07%' THEN a.soLuong ELSE 0 END) AS soLuongThang7,\n" +
                    "            SUM(CASE WHEN a.month like '08%' THEN a.soLuong ELSE 0 END) AS soLuongThang8,\n" +
                    "            SUM(CASE WHEN a.month like '09%' THEN a.soLuong ELSE 0 END) AS soLuongThang9,\n" +
                    "            SUM(CASE WHEN a.month like '10%' THEN a.soLuong ELSE 0 END) AS soLuongThang10,\n" +
                    "            SUM(CASE WHEN a.month like '11%' THEN a.soLuong ELSE 0 END) AS soLuongThang11,\n" +
                    "            SUM(CASE WHEN a.month like '12%' THEN a.soLuong ELSE 0 END) AS soLuongThang12\n" +
                    "        FROM (\n" +
                    "                 SELECT\n" +
                    "                     wI.CommodityCodeL2 AS commodityCodeL2,\n" +
                    "                     RIGHT('0' + CONVERT(VARCHAR, MONTH(wDTO.CreatedDTG)), 2)\n" +
                    "                         + '/' + CONVERT(VARCHAR, YEAR(wDTO.CreatedDTG)) AS month,\n" +
                    "                     SUM(wDTD.DCQuantityTransfer) AS soLuong\n" +
                    "                 FROM card.wh_DCTransferDetails wDTD\n" +
                    "                 JOIN card.wh_DCTransferOrders wDTO ON wDTD.DCTransferOrderID = wDTO.DCTransferOrderID\n" +
                    "                     AND wDTO.Status = 12 AND (wDTO.Error IS NULL OR wDTO.Error = 0)\n" +
                    "                 JOIN card.wh_Inventory wI ON wDTD.InventoryID = wI.inventoryId\n" +
                    "                 JOIN card.wh_CommodityTypeCategory wCTC ON wCTC.Code = wDTD.CommodityCodeL2\n" +
                    "                 WHERE wDTO.CreatedDTG >= CONVERT(DATETIME, :startDate ,103)\n" +
                    "                   AND wDTO.CreatedDTG <= DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))\n" +
                    "                   AND wDTO.FromWarehouseID IN (:warehouseId)\n" +
                    "                   AND (:commodityCodeL2 IS NULL OR wI.CommodityCodeL2 = :commodityCodeL2)\n" +
                    "                   AND (:cardGroup IS NULL OR wCTC.CardGroup = :cardGroup)\n" +
                    "                 GROUP BY wI.CommodityCodeL2,\n" +
                    "                          RIGHT('0' + CONVERT(VARCHAR, MONTH(wDTO.CreatedDTG)), 2)\n" +
                    "                              + '/' + CONVERT(VARCHAR, YEAR(wDTO.CreatedDTG))\n" +
                    "             ) a\n" +
                    "        GROUP BY a.commodityCodeL2\n" +
                    "    ),\n" +
                    "    ChiTietXuatLoiTungThang AS (\n" +
                    "        SELECT\n" +
                    "            a.commodityCodeL2,\n" +
                    "            SUM(CASE WHEN a.month like '01%' THEN a.soLuong ELSE 0 END) AS soLuongThang1,\n" +
                    "            SUM(CASE WHEN a.month like '02%' THEN a.soLuong ELSE 0 END) AS soLuongThang2,\n" +
                    "            SUM(CASE WHEN a.month like '03%' THEN a.soLuong ELSE 0 END) AS soLuongThang3,\n" +
                    "            SUM(CASE WHEN a.month like '04%' THEN a.soLuong ELSE 0 END) AS soLuongThang4,\n" +
                    "            SUM(CASE WHEN a.month like '05%' THEN a.soLuong ELSE 0 END) AS soLuongThang5,\n" +
                    "            SUM(CASE WHEN a.month like '06%' THEN a.soLuong ELSE 0 END) AS soLuongThang6,\n" +
                    "            SUM(CASE WHEN a.month like '07%' THEN a.soLuong ELSE 0 END) AS soLuongThang7,\n" +
                    "            SUM(CASE WHEN a.month like '08%' THEN a.soLuong ELSE 0 END) AS soLuongThang8,\n" +
                    "            SUM(CASE WHEN a.month like '09%' THEN a.soLuong ELSE 0 END) AS soLuongThang9,\n" +
                    "            SUM(CASE WHEN a.month like '10%' THEN a.soLuong ELSE 0 END) AS soLuongThang10,\n" +
                    "            SUM(CASE WHEN a.month like '11%' THEN a.soLuong ELSE 0 END) AS soLuongThang11,\n" +
                    "            SUM(CASE WHEN a.month like '12%' THEN a.soLuong ELSE 0 END) AS soLuongThang12\n" +
                    "        FROM (\n" +
                    "                SELECT\n" +
                    "                     wI.CommodityCodeL2 AS commodityCodeL2,\n" +
                    "                     RIGHT('0' + CONVERT(VARCHAR, MONTH(wDTO.CreatedDTG)), 2)\n" +
                    "                         + '/' + CONVERT(VARCHAR, YEAR(wDTO.CreatedDTG)) AS month,\n" +
                    "                     SUM(wDTD.DCQuantityTransfer) AS soLuong\n" +
                    "                FROM card.wh_DCTransferDetails wDTD\n" +
                    "                JOIN card.wh_DCTransferOrders wDTO ON wDTD.DCTransferOrderID = wDTO.DCTransferOrderID\n" +
//                    "                     AND wDTO.Status = 12 AND (wDTO.Error IS NULL OR wDTO.Error = 1)\n" +
                    "                     AND wDTO.Status = 12 AND wDTO.Error = 1\n" +
                    "                JOIN card.wh_Inventory wI ON wDTD.InventoryID = wI.inventoryId\n" +
                    "                JOIN card.wh_CommodityTypeCategory wCTC ON wCTC.Code = wDTD.CommodityCodeL2\n" +
                    "                WHERE wDTO.CreatedDTG >= CONVERT(DATETIME, :startDate ,103)\n" +
                    "                    AND wDTO.CreatedDTG <= DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))\n" +
                    "                    AND wDTO.FromWarehouseID IN (:warehouseId)\n" +
                    "                    AND (:commodityCodeL2 IS NULL OR wI.CommodityCodeL2 = :commodityCodeL2)\n" +
                    "                    AND (:cardGroup IS NULL OR wCTC.CardGroup = :cardGroup)\n" +
                    "                GROUP BY wI.CommodityCodeL2,\n" +
                    "                    RIGHT('0' + CONVERT(VARCHAR, MONTH(wDTO.CreatedDTG)), 2)\n" +
                    "                        + '/' + CONVERT(VARCHAR, YEAR(wDTO.CreatedDTG))\n" +
                    "             ) a\n" +
                    "        GROUP BY a.commodityCodeL2\n" +
                    "    ),\n" +
                    " SoLuongTonKhoHO AS (\n" +
                    "        SELECT\n" +
                    "            wI.CommodityCodeL2,\n" +
                    "            SUM(wI.Quantity - ISNULL(wI.ExportQuantity, 0)) AS slTonKhoHO\n" +
                    "        FROM wh_Inventory wI\n" +
                    "        JOIN wh_CommodityTypeCategory wCTC ON wCTC.Code = wI.CommodityCodeL2\n" +
                    "        WHERE wI.CreatedDTG >= CONVERT(DATETIME, :startDate ,103)\n" +
                    "          AND wI.CreatedDTG <= DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))\n" +
                    "          AND wI.wareHouseID IN (:warehouseId)\n" +
                    "          AND (wI.Quantity - ISNULL(wI.ExportQuantity, 0)) > 0\n" +
                    "          AND (:commodityCodeL2 IS NULL OR wI.CommodityCodeL2 = :commodityCodeL2)\n" +
                    "          AND (:cardGroup IS NULL OR wCTC.CardGroup = :cardGroup)\n" +
                    "        GROUP BY wI.CommodityCodeL2\n" +
                    "    ) "+
                    "select\n" +
                    "    wCTC.Code as code\n" +
                    "     , wCTC.Name as name\n" +
                    "     , cardGroupCM.CommonName as cardGroup\n" +
                    "     , wCTC.NameCardPortal as nameCardPortal\n" +
                    "     , cardIssuerCM.CommonName as cardIssuer\n" +
                    "     , materialCM.CommonName as material\n" +
                    "     --- Lấy số lượng tồn kho năm trước\n" +
                    "     , tKDN.Quantity as slTonKhoNamCu -- Số lượng tồn kho năm cũ\n" +
                    "     --- Tổng SL đã nhập kho\n" +
                    "     , slNK.TotalQuantity as slNhapKho -- Số lượng nhập kho\n" +
                    "     , slNK.QuantityReceived as slNhapKhoThucTe -- Số lượng nhập kho thực tế\n" +
                    "     --- SL XUẤT DÙNG TRONG KỲ\n" +
                    "     ,slXDTrongKy.tongSLSuDung as tongSLSuDung -- Tổng số lượng sử dụng\n" +
                    "     ,slXDTrongKy.sLInThanhCongHO as sLInThanhCongHO -- Số lượng in HO\n" +
                    "     ,slXDTrongKy.sLInThueNgoai as sLInThueNgoai -- Số lượng in thuê ngoài\n" +
                    "     ,slXDTrongKy.sLInLoi as sLInLoi -- Số lượng in lỗi\n" +
                    "     ,slXDTrongKy.sLXuatCNInPhanTan as sLXuatCNInPhanTan -- Số lượng in phân tán\n" +
                    "     --- CHI TIẾT XUẤT DÙNG THÀNH CÔNG TỪNG THÁNG\n" +
                    "     ,cTXDTCTT.soLuongThang1 as soLuongTCThang1 -- Số lượng xuất dùng thành công tháng 1\n" +
                    "     ,cTXDTCTT.soLuongThang2 as soLuongTCThang2 -- Số lượng xuất dùng thành công tháng 2\n" +
                    "     ,cTXDTCTT.soLuongThang3 as soLuongTCThang3 -- Số lượng xuất dùng thành công tháng 3\n" +
                    "     ,cTXDTCTT.soLuongThang4 as soLuongTCThang4 -- Số lượng xuất dùng thành công tháng 4\n" +
                    "     ,cTXDTCTT.soLuongThang5 as soLuongTCThang5 -- Số lượng xuất dùng thành công tháng 5\n" +
                    "     ,cTXDTCTT.soLuongThang6 as soLuongTCThang6 -- Số lượng xuất dùng thành công tháng 6\n" +
                    "     ,cTXDTCTT.soLuongThang7 as soLuongTCThang7 -- Số lượng xuất dùng thành công tháng 7\n" +
                    "     ,cTXDTCTT.soLuongThang8 as soLuongTCThang8 -- Số lượng xuất dùng thành công tháng 8\n" +
                    "     ,cTXDTCTT.soLuongThang9 as soLuongTCThang9 -- Số lượng xuất dùng thành công tháng 9\n" +
                    "     ,cTXDTCTT.soLuongThang10 as soLuongTCThang10 -- Số lượng xuất dùng thành công tháng 10\n" +
                    "     ,cTXDTCTT.soLuongThang11 as soLuongTCThang11 -- Số lượng xuất dùng thành công tháng 11\n" +
                    "     ,cTXDTCTT.soLuongThang12 as soLuongTCThang12 -- Số lượng xuất dùng thành công tháng 12\n" +
                    "     --- CHI TIẾT XUẤT LỖI HỎNG TEST TỪNG THÁNG\n" +
                    "     ,cTXLTT.soLuongThang1 as soLuongLoiThang1 -- Số lượng xuất lỗi tháng 1\n" +
                    "     ,cTXLTT.soLuongThang2 as soLuongLoiThang2 -- Số lượng xuất lỗi tháng 2\n" +
                    "     ,cTXLTT.soLuongThang3 as soLuongLoiThang3 -- Số lượng xuất lỗi tháng 3\n" +
                    "     ,cTXLTT.soLuongThang4 as soLuongLoiThang4 -- Số lượng xuất lỗi tháng 4\n" +
                    "     ,cTXLTT.soLuongThang5 as soLuongLoiThang5 -- Số lượng xuất lỗi tháng 5\n" +
                    "     ,cTXLTT.soLuongThang6 as soLuongLoiThang6 -- Số lượng xuất lỗi tháng 6\n" +
                    "     ,cTXLTT.soLuongThang7 as soLuongLoiThang7 -- Số lượng xuất lỗi tháng 7\n" +
                    "     ,cTXLTT.soLuongThang8 as soLuongLoiThang8 -- Số lượng xuất lỗi tháng 8\n" +
                    "     ,cTXLTT.soLuongThang9 as soLuongLoiThang9 -- Số lượng xuất lỗi tháng 9\n" +
                    "     ,cTXLTT.soLuongThang10 as soLuongLoiThang10 -- Số lượng xuất lỗi tháng 10\n" +
                    "     ,cTXLTT.soLuongThang11 as soLuongLoiThang11 -- Số lượng xuất lỗi tháng 11\n" +
                    "     ,cTXLTT.soLuongThang12 as soLuongLoiThang12 -- Số lượng xuất lỗi tháng 12\n" +
                    "     ,tKHO.slTonKhoHO\n" +
                    "  FROM card.wh_CommodityTypeCategory wCTC\n" +
                    "         --- Lấy số lượng tồn kho năm trước\n" +
                    "         LEFT JOIN SoLuongTonKhoHODauNam tKDN ON tKDN.CommodityCodeL2 = wCTC.Code\n" +
                    "    --- Tổng SL đã nhập kho\n" +
                    "         LEFT JOIN TongSLDaNhapKho slNK ON slNK.CommodityCodeL2 = wCTC.Code\n" +
                    "    --- SL TỒN KHO HO\n" +
                    "         LEFT JOIN SoLuongTonKhoHO tKHO ON tKHO.CommodityCodeL2 = wCTC.Code" +
                    "    --- SL XUẤT DÙNG TRONG KỲ\n" +
                    "         LEFT JOIN SoLuongXuatDungTrongKy slXDTrongKy ON wCTC.Code = slXDTrongKy.CommodityCodeL2\n" +
                    "    --- CHI TIẾT XUẤT DÙNG THÀNH CÔNG TỪNG THÁNG\n" +
                    "         LEFT JOIN ChiTietXuatDungThanhCongTungThang cTXDTCTT ON wCTC.Code = cTXDTCTT.commodityCodeL2\n" +
                    "    --- CHI TIẾT XUẤT LỖI HỎNG TEST TỪNG THÁNG\n" +
                    "         LEFT JOIN ChiTietXuatLoiTungThang cTXLTT ON wCTC.Code = cTXLTT.commodityCodeL2\n" +
                    "    --- JOIN COMMON\n" +
                    "         LEFT JOIN card.wh_Common_Card cardGroupCM ON wCTC.CardGroup = cardGroupCM.CommonCode\n" +
                    "         LEFT JOIN card.wh_Common_Card cardIssuerCM ON wCTC.CardIssuer = cardIssuerCM.CommonCode\n" +
                    "         LEFT JOIN card.wh_Common_Card materialCM ON wCTC.Material = materialCM.CommonCode\n" +
                    " WHERE wCTC.Level = 3 AND wCTC.Code IS NOT NULL";
            Map<String, Object> params = new HashMap<>();
            params.put("warehouseId", warehouseId);
            params.put("startDate", startDate);
            params.put("endDate", endDate);
            params.put("cardGroup", Strings.isNotBlank(cardGroup) ? cardGroup : null);
            params.put("commodityCodeL2", Strings.isNotBlank(commodityCodeL2) ? commodityCodeL2 : null);
            return getList(query, params, DataMauTongHop1TheoNam.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<DataMauTongHop2TheoNam> getDataMauTongHop2TheoNam(List<Long> warehouseId, String startDate, String endDate,
                                                                  String cardGroup, String commodityCodeL2) {
        if (StringUtils.isNotBlank(startDate) && CollectionUtils.isNotEmpty(warehouseId) && StringUtils.isNotBlank(endDate)) {
            String query = "SELECT \n" +
                    "        month \n" +
                    "        , phoiThuongInMB \n" +
                    "        , inPhanTanMB \n" +
                    "        , theHiKimLoaiInMB \n" +
                    "        , theLienKetInOutsource \n" +
                    "        , theHybridInOutsource  \n" +
                    "        , theHybridInMB  \n" +
                    "        , phoiThuongInMB + theLienKetInOutsource as tongTinhPhi \n" +
                    "        , theHiKimLoaiInMB + theHybridInOutsource + theHybridInMB \n" +
                    "            + phoiThuongInMB + theLienKetInOutsource as tongTheInHOvaOutsource \n" +
                    "        , phoiInLoi  \n" +
                    "    FROM ( \n" +
                    "        SELECT  \n" +
                    "            RIGHT('0' + CONVERT(VARCHAR, MONTH(wDTO.CreatedDTG)), 2) AS month  \n" +
                    "            , SUM(CASE WHEN wDTD.Location = 'In HO' AND wDTO.Status = 12 \n" +
                    "            AND wCTC.CardLine = 'CM008.001' \n" +
                    "            THEN wDTD.DCQuantityTransfer ELSE 0 END) AS phoiThuongInMB  \n" +
                    "            , SUM(CASE WHEN wDTO.Status = 12 AND wDTO.PersonalizedCard = 0 \n" +
                    "            THEN wDTD.DCQuantityTransfer ELSE 0 END) AS inPhanTanMB \n" +
                    "            , SUM(CASE WHEN wDTO.Status = 12 AND wDTD.Location = 'In HO' \n" +
                    "            AND wCTC.CardLine = 'CM008.002' \n" +
                    "            THEN wDTD.DCQuantityTransfer ELSE 0 END) AS theHiKimLoaiInMB \n" +
                    "            , SUM(CASE WHEN wDTO.Status = 12 AND wCTC.PersonalizedPrintingLocation = 'CM019.002' \n" +
                    "            AND (wCTC.CardGroup = 'CM003.003' OR wCTC.CardGroup = 'CM003.004') \n" +
                    "            THEN wDTD.DCQuantityTransfer ELSE 0 END) AS theLienKetInOutsource  \n" +
                    "            , SUM(CASE WHEN wCTC.PersonalizedPrintingLocation = 'CM019.002' \n" +
                    "            AND wCTC.CardGroup = 'CM003.002' \n" +
                    "            THEN wDTD.DCQuantityTransfer ELSE 0 END) AS theHybridInOutsource  \n" +
                    "            , SUM(CASE WHEN wCTC.PersonalizedPrintingLocation = 'CM019.001'  \n" +
                    "            AND wCTC.CardGroup = 'CM003.002' \n" +
                    "            THEN wDTD.DCQuantityTransfer ELSE 0 END) AS theHybridInMB \n" +
                    "            , SUM(CASE WHEN wDTO.Error = 1 AND wDTO.Status = 12 \n" +
                    "            THEN wDTD.DCQuantityTransfer ELSE 0 END) AS phoiInLoi \n" +
                    "        FROM card.wh_DCTransferDetails wDTD   \n" +
                    "        JOIN card.wh_DCTransferOrders wDTO ON wDTD.DCTransferOrderID = wDTO.DCTransferOrderID \n" +
                    "        JOIN card.wh_CommodityTypeCategory wCTC ON wDTD.CommodityCodeL2 = wCTC.Code \n" +
                    "        WHERE wDTO.CreatedDTG >= CONVERT(DATETIME, :startDate ,103)\n" +
                    "           AND wDTO.CreatedDTG <= DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))\n" +
                    "           AND wDTO.FromWarehouseID IN (:warehouseId)\n" +
                    "           AND (:commodityCodeL2 IS NULL OR wDTD.CommodityCodeL2 = :commodityCodeL2)\n" +
                    "           AND (:cardGroup IS NULL OR wCTC.CardGroup = :cardGroup)\n" +
                    "        GROUP BY RIGHT('0' + CONVERT(VARCHAR, MONTH(wDTO.CreatedDTG)), 2) \n" +
                    "    ) a ";
            Map<String, Object> params = new HashMap<>();
            params.put("warehouseId", warehouseId);
            params.put("startDate", startDate);
            params.put("endDate", endDate);
            params.put("cardGroup", Strings.isNotBlank(cardGroup) ? cardGroup : null);
            params.put("commodityCodeL2", Strings.isNotBlank(commodityCodeL2) ? commodityCodeL2 : null);
            return getList(query, params, DataMauTongHop2TheoNam.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<DataBaoCaoXuatInThePhanTan> getDataBaoCaoXuatInThePhanTan(List<Long> warehouseId, String startDate, String endDate,
                                                                          String cardGroup, String commodityCodeL2,
                                                                          List<String> codeActive,
                                                                          List<String> codeVisa,
                                                                          List<String> codeJCBMDY,
                                                                          List<String> codePrinterInk,
                                                                          List<String> codeCardPrinter) {
        if (StringUtils.isNotBlank(startDate) && CollectionUtils.isNotEmpty(warehouseId) && StringUtils.isNotBlank(endDate)) {
            String query = "SELECT\n" +
                    "    CONVERT(VARCHAR, wDTO.CreatedDTG, 103) as ngayThangXuatKho\n" +
                    "     , wW.GLCode as maCN\n" +
                    "     , wW.Name as tenCN\n" +
                    "     , wDTD.CommodityCodeL2 as maHangHoa\n" +
                    "     , wDTD.CommodityNameL2 as tenHangHoa\n" +
                    "     , wCTC.NameCardPortal as nameCardPortal\n" +
//                    "     , SUM(CASE WHEN wDTD.CommodityCodeL2 = '511009000' THEN wDTD.DCQuantityTransfer ELSE 0 END) AS activePlus\n" +
//                    "     , SUM(CASE WHEN wDTD.CommodityCodeL2 = '511004005' THEN wDTD.DCQuantityTransfer ELSE 0 END) AS visaMDY\n" +
//                    "     , SUM(CASE WHEN wDTD.CommodityCodeL2 = '511003002' THEN wDTD.DCQuantityTransfer ELSE 0 END) AS jcbMDY\n" +
//                    "     , SUM(CASE WHEN wDTD.CommodityCodeL2 = '523006003' THEN wDTD.DCQuantityTransfer ELSE 0 END) AS ruyBangMuc\n" +
//                    "     , SUM(CASE WHEN wDTD.CommodityCodeL2 = '523006005' THEN wDTD.DCQuantityTransfer ELSE 0 END) AS theCon\n" +
                    "     , SUM(CASE WHEN wDTD.CommodityCodeL2 IN (:codeActive) THEN wDTD.DCQuantityTransfer ELSE 0 END) AS activePlus\n" +
                    "     , SUM(CASE WHEN wDTD.CommodityCodeL2 IN (:codeVisa) THEN wDTD.DCQuantityTransfer ELSE 0 END) AS visaMDY\n" +
                    "     , SUM(CASE WHEN wDTD.CommodityCodeL2 IN (:codeJCBMDY) THEN wDTD.DCQuantityTransfer ELSE 0 END) AS jcbMDY\n" +
                    "     , SUM(CASE WHEN wDTD.CommodityCodeL2 IN (:codePrinterInk) THEN wDTD.DCQuantityTransfer ELSE 0 END) AS ruyBangMuc\n" +
                    "     , SUM(CASE WHEN wDTD.CommodityCodeL2 IN (:codeCardPrinter) THEN wDTD.DCQuantityTransfer ELSE 0 END) AS theCon\n" +
                    "FROM card.wh_DCTransferOrders wDTO\n" +
                    "         JOIN card.wh_DCTransferDetails wDTD ON wDTO.DCTransferOrderID = wDTD.DCTransferOrderID\n" +
                    "         JOIN card.wh_CommodityTypeCategory wCTC ON wDTD.CommodityCodeL2 = wCTC.Code\n" +
                    "         LEFT JOIN card.wh_Warehouse wW ON wW.WarehouseID = wDTD.ToWarehouseID\n" +
                    "WHERE wDTO.CreatedDTG >= CONVERT(DATETIME, :startDate ,103)\n" +
                    "  AND wDTO.CreatedDTG <= DATEADD(SECOND, -1, DATEADD(DAY, 1, CONVERT(DATETIME, :endDate, 103)))\n" +
                    "  AND wDTO.FromWarehouseID IN (:warehouseId)\n" +
                    "  AND (:commodityCodeL2 IS NULL OR wDTD.CommodityCodeL2 = :commodityCodeL2)\n" +
                    "  AND (:cardGroup IS NULL OR wCTC.CardGroup = :cardGroup)\n" +
                    "  AND  wDTO.Status = 12 and wDTO.PersonalizedCard = 0 AND wDTD.Deleted = 0 and wCTC.Deleted = 0 and wW.Deleted = 0 \n" +
                    "GROUP BY CONVERT(VARCHAR, wDTO.CreatedDTG, 103)\n" +
                    "       , wW.GLCode\n" +
                    "       , wW.Name\n" +
                    "       , wDTD.CommodityCodeL2\n" +
                    "       , wDTD.CommodityNameL2\n" +
                    "       , wCTC.NameCardPortal";
            Map<String, Object> params = new HashMap<>();
            params.put("warehouseId", warehouseId);
            params.put("startDate", startDate);
            params.put("endDate", endDate);
            params.put("cardGroup", Strings.isNotBlank(cardGroup) ? cardGroup : null);
            params.put("commodityCodeL2", Strings.isNotBlank(commodityCodeL2) ? commodityCodeL2 : null);
            params.put("codeActive", codeActive);
            params.put("codeVisa", codeVisa);
            params.put("codeJCBMDY", codeJCBMDY);
            params.put("codePrinterInk", codePrinterInk);
            params.put("codeCardPrinter", codeCardPrinter);
            return getList(query, params, DataBaoCaoXuatInThePhanTan.class);
        }
        return new ArrayList<>();
    }

}
