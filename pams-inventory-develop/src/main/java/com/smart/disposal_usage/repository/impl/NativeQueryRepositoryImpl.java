package com.smart.disposal_usage.repository.impl;

import com.microsoft.sqlserver.jdbc.SQLServerDataTable;
import com.microsoft.sqlserver.jdbc.SQLServerException;
import com.microsoft.sqlserver.jdbc.SQLServerPreparedStatement;
import com.smart.client.utils.Const;
import com.smart.common.utils.BatchUpdateSpec;
import com.smart.common.utils.CardSchemaBaseRepository;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.dto.DisposalUsageDetailMapPublicationDto;
import com.smart.disposal_usage.model.dto.DisposalUsageDetailsDto;
import com.smart.disposal_usage.model.dto.DtoCustom;
import com.smart.disposal_usage.model.dto.InventoryDto;
import com.smart.disposal_usage.model.entity.DisposalInventory;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageDetails;
import com.smart.disposal_usage.model.request.DisposalUsageDetailsSearchParam;
import com.smart.disposal_usage.model.response.*;
import com.smart.disposal_usage.repository.NativeQueryRepository;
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
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.slf4j.MDC;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.sql.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class NativeQueryRepositoryImpl extends CardSchemaBaseRepository implements NativeQueryRepository {

    @Override
    public List<IMbOption> getOptionRequestUnitFromDisposalUsageOrder() {
        Map<String, Object> params = new HashMap<>();
        String sql = "SELECT DISTINCT \n" +
                "RequestingUnit as value, \n" +
                "RequestingUnit as label \n" +
                "FROM card.wh_DisposalUsageOrders ORDER BY RequestingUnit";
        return getList(sql, params, IMbOption.class);
    }


    @Override
    public List<IMbOption> getOptionWarehouseTypeFromDisposalUsageOrder() {
        Map<String, Object> params = new HashMap<>();
        String sql = "SELECT DISTINCT \n" +
                "WarehouseType as value, \n" +
                "WarehouseType as label \n" +
                "FROM card.wh_DisposalUsageOrders ORDER BY WarehouseType";
        return getList(sql, params, IMbOption.class);
    }

    @Override
    public List<IMbOption> getOptionRecommendationSourceFromDisposalUsageOrder() {
        Map<String, Object> params = new HashMap<>();
        String sql = "SELECT DISTINCT \n" +
                "RecommendationSource as value, \n" +
                "RecommendationSource as label \n" +
                "FROM card.wh_DisposalUsageOrders ORDER BY RecommendationSource";
        return getList(sql, params, IMbOption.class);
    }

    @Override
    public List<IMbOption> getOptionCreatedUserFromDisposalUsageOrder() {
        Map<String, Object> params = new HashMap<>();
        String sql = " SELECT DISTINCT \n" +
                " CreatedByID as value, \n" +
                " CreatedFullName as label \n" +
                " FROM card.wh_DisposalUsageOrders \n" +
                " WHERE CreatedFullName IS NOT NULL AND DATALENGTH(TRIM(CreatedFullName)) > 0 \n" +
                " AND CreatedByID IS NOT NULL \n" +
                " ORDER BY CreatedFullName ";
        return getList(sql, params, IMbOption.class);
    }

    @Override
    public List<InventoryResponse> getInventoryResponse(DisposalUsageDetailsSearchParam param) {
        return null;
    }

    @Override
    public List<RecommendAccounting> getDataRecommendAccountingByCode(String code) {
        if (Strings.isNotBlank(code)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "SELECT\n" +
                    "     Code as code \n" +
                    "     , SUM(xuatDung) as xuatDung\n" +
                    "     , createdDTG\n" +
                    " FROM\n" +
                    "    (\n" +
                    "        SELECT\n" +
                    "            DUO.Code as Code,\n" +
                    "            SUM(DUD.TotalAmount) as xuatDung,\n" +
                    "            DUO.CreatedDTG as createdDTG\n" +
                    "        FROM\n" +
                    "            card.wh_DisposalUsageDetails DUD\n" +
                    "                JOIN card.wh_DisposalUsageOrders DUO ON DUD.Code = DUO.Code\n" +
                    "        WHERE DUO.Code = :code\n" +
                    "          AND DUD.Deleted = 0\n" +
                    "        GROUP BY DUO.Code, DUO.CreatedDTG\n" +
                    /// Yêu cầu thêm data ấn phẩm 09/04
                    "        UNION ALL \n" +
                    "        SELECT\n" +
                    "            DUO.Code as Code,\n" +
                    "            SUM(Pub.TotalAmount) as xuatDung,\n" +
                    "            DUO.CreatedDTG as createdDTG\n" +
                    "        FROM\n" +
                    "            card.wh_PublicationDetails Pub\n" +
                    "                JOIN card.wh_DisposalUsageOrders DUO ON Pub.Code = DUO.Code\n" +
                    "        WHERE DUO.Code = :code\n" +
                    "          AND Pub.Deleted = 0\n" +
                    "        GROUP BY DUO.Code, DUO.CreatedDTG\n" +
                    "    ) a\n" +
                    "   GROUP BY Code, CreatedDTG\n";
            params.put("code", code);
            return getList(sql, params, RecommendAccounting.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<QuantityAllocation> getDataQuantityAllocationByCode(String code) {
        if (Strings.isNotBlank(code)) {
            Map<String, Object> params = new HashMap<>();
            String sql = " SELECT \n" +
                    " Details.Code as code, \n" +
                    " Details.CostReceivingUnitCode as maPgdC2, \n" +
                    " Details.ReceivingUnit as pgdC2, \n" +
                    " CASE WHEN Category.NameCardPortal IS NOT NULL \n" + /// Không có NameCardPortal thì lấy Name - Mbbb - 09/05
                    " THEN Category.NameCardPortal \n" + /// NV yêu cầu đổi sang NameCardPortal 09/04
                    " ELSE Category.Name END as phoiThe, \n" + /// Không có NameCardPortal thì lấy Name - Mbbb - 09/05
                    " Details.CommodityCodeL2 as maPhoiThe, \n" +
                    " Details.TotalUsedQuantity as phiPhoiThe, \n" +
                    /// HoanNNT fix bugx mantis - MBBB - 09/05 - begin
                    " CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    " THEN Category.CardGroup \n" +
                    " ELSE '' END as nhomThe, \n" +
                    " CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    " THEN 'Nhóm ' + Common.CommonName \n" +
                    " ELSE '' END as tenNhomThe \n" +
                    /// HoanNNT fix bugx mantis - MBBB - 09/05 - end
                    " FROM card.wh_DisposalUsageDetails Details \n" +
                    " JOIN  card.wh_CommodityTypeCategory Category ON Details.CommodityCodeL2 = Category.Code \n" +
                    " LEFT JOIN  card.wh_Common_Card Common ON Common.CommonCode = Category.CardGroup \n" + /// HoanNNT fix bugx mantis - MBBB - 09/05 - end
                    " Where Details.Deleted = 0 \n" +
                    " And Details.Code = :code \n" +
                    /// Yêu cầu thêm data ấn phẩm 09/04
                    " UNION ALL \n" +
                    " SELECT \n" +
                    " Pub.Code as code, \n" +
                    " Pub.CostReceivingUnitCode as maPgdC2, \n" +
                    " Pub.ReceivingUnit as pgdC2, \n" +
                    " CASE WHEN Category.NameCardPortal IS NOT NULL \n" + /// Không có NameCardPortal thì lấy Name - Mbbb - 09/05
                    " THEN Category.NameCardPortal \n" + /// NV yêu cầu đổi sang NameCardPortal 09/04
                    " ELSE Category.Name END as phoiThe, \n" + /// Không có NameCardPortal thì lấy Name - Mbbb - 09/05
                    " Pub.CommodityCodeL2 as maPhoiThe, \n" +
                    " Pub.totalPublications as phiPhoiThe, \n" +
                    /// HoanNNT fix bugx mantis - MBBB - 09/05 - begin
                    " CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    " THEN Category.CardGroup \n" +
                    " ELSE '' END as nhomThe, \n" +
                    " CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    " THEN 'Nhóm ' + Common.CommonName \n" +
                    " ELSE '' END as tenNhomThe \n" +
                    /// HoanNNT fix bugx mantis - MBBB - 09/05 - end
                    " FROM card.wh_PublicationDetails Pub \n" +
                    " JOIN  card.wh_CommodityTypeCategory Category ON Pub.CommodityCodeL2 = Category.Code \n" +
                    " LEFT JOIN  card.wh_Common_Card Common ON Common.CommonCode = Category.CardGroup \n" +/// HoanNNT fix bugx mantis - MBBB - 09/05 - end
                    " Where Pub.Deleted = 0 \n" +
                    " And Pub.Code = :code ";
            //Data test
//                    " Where Details.Code like 'XK%' ";
            params.put("code", code);
            return getList(sql, params, QuantityAllocation.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<QuantityAllocation> getDataAllocationTableByIssuingBranchByCode(String code) {
        if (Strings.isNotBlank(code)) {
            Map<String, Object> params = new HashMap<>();
            String sql = " SELECT \n" +
                    " Details.Code as code, \n" +
                    " Details.CostReceivingUnitCode as maPgdC2, \n" +
                    " Details.ReceivingUnit as pgdC2, \n" +
                    " CASE WHEN Category.NameCardPortal IS NOT NULL \n" + /// Không có NameCardPortal thì lấy Name - Mbbb - 09/05
                    " THEN Category.NameCardPortal \n" + /// NV yêu cầu đổi sang NameCardPortal 09/04
                    " ELSE Category.Name END as phoiThe, \n" + /// Không có NameCardPortal thì lấy Name - Mbbb - 09/05
                    " Details.CommodityCodeL2 as maPhoiThe, \n" +
                    " ISNULL(Details.TotalUsedQuantity,0) as soLuong, \n" +  ///CR_050
                    " ISNULL(Details.TotalAmount,0)  as thanhTien, \n" +
                    /// HoanNNT fix bugx mantis - MBBB - 09/05 - begin
                    " CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    " THEN Category.CardGroup \n" +
                    " ELSE '' END as nhomThe, \n" +
                    " CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    " THEN 'Nhóm ' + Common.CommonName \n" +
                    " ELSE '' END as tenNhomThe \n" +
                    /// HoanNNT fix bugx mantis - MBBB - 09/05 - end
                    " FROM card.wh_DisposalUsageDetails Details \n" +
                    " JOIN  card.wh_CommodityTypeCategory Category ON Details.CommodityCodeL2 = Category.Code \n" +
                    " LEFT JOIN  card.wh_Common_Card Common ON Common.CommonCode = Category.CardGroup \n" +/// HoanNNT fix bugx mantis - MBBB - 09/05 - end
                    " Where Details.Deleted = 0 \n" +
                    " And Details.Code = :code \n" +
                    /// 09/04 Yêu cầu thêm data ấn phẩm
                    " UNION ALL \n" +
                    " SELECT \n" +
                    " Pub.Code as code, \n" +
                    " Pub.CostReceivingUnitCode as maPgdC2, \n" +
                    " Pub.ReceivingUnit as pgdC2, \n" +
                    " CASE WHEN Category.NameCardPortal IS NOT NULL \n" + /// Không có NameCardPortal thì lấy Name - Mbbb - 09/05
                    " THEN Category.NameCardPortal \n" + /// NV yêu cầu đổi sang NameCardPortal 09/04
                    " ELSE Category.Name END as phoiThe, \n" + /// Không có NameCardPortal thì lấy Name - Mbbb - 09/05
                    " Pub.CommodityCodeL2 as maPhoiThe, \n" +
                    " ISNULL(Pub.totalPublications,0) as soLuong, \n" +  ///CR_050
                    " ISNULL(Pub.TotalAmount,0)  as thanhTien, \n" +
                    /// HoanNNT fix bugx mantis - MBBB - 09/05 - begin
                    " CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    " THEN Category.CardGroup \n" +
                    " ELSE '' END as nhomThe, \n" +
                    " CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    " THEN 'Nhóm ' + Common.CommonName \n" +
                    " ELSE '' END as tenNhomThe \n" +
                    /// HoanNNT fix bugx mantis - MBBB - 09/05 - end
                    " FROM card.wh_PublicationDetails Pub \n" +
                    " JOIN  card.wh_CommodityTypeCategory Category ON Pub.CommodityCodeL2 = Category.Code \n" +
                    " LEFT JOIN  card.wh_Common_Card Common ON Common.CommonCode = Category.CardGroup \n" +
                    " Where Pub.Deleted = 0 \n" +
                    " And Pub.Code = :code \n" ;
            //Data test
//                    " Where Details.Code like 'XK%' ";
            params.put("code", code);
            return getList(sql, params, QuantityAllocation.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<QuantityAllocation> getDataAllocationTableByUnitByCode(String code) {
        if (Strings.isNotBlank(code)) {
            /// HoanNNT - MBB - 09/05 - begin
            Map<String, Object> params = new HashMap<>();
            String sql = "SELECT \n" +
                    " code\n" +
                    " ,maPgdC2\n" +
                    " ,pgdC2\n" +
                    " ,SUM(soLuong) as soLuong\n" +
                    " ,tenKhoi\n" +
                    " ,khoi\n" +
                    " ,tenNhomThe\n" +
                    " ,nhomThe\n" +
                    " ,maPhi\n" +
                    " ,mapHead\n" +
                    " FROM ((\n" +
                    "    SELECT \n" +
                    "        Details.Code as code,\n" +
                    "        Details.CostReceivingUnitCode as maPgdC2,\n" +
                    "        Details.ReceivingUnit as pgdC2,\n" +
                    "        SUM(Details.TotalAmount) as soLuong, \n" +
                    "        CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    "        THEN commonKhoi.CommonName \n" +
                    " ELSE '' \n" +
                    " END as tenKhoi,\n" +
                    "        CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    "        THEN commonKhoi.CommonCode \n" +
                    " ELSE '' \n" +
                    " END as khoi,\n" +
                    " CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    "        THEN commonNhomThe.CommonName \n" +
                    " ELSE ''\n" +
                    " END as tenNhomThe,\n" +
                    " CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    "        THEN commonNhomThe.CommonCode \n" +
                    " ELSE ''\n" +
                    " END as nhomThe,\n" +
                    "        Category.FeeCode as maPhi,\n" +
                    "        (CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    "        THEN commonNhomThe.CommonCode\n" +
                    " ELSE '' \n" +
                    " END ) \n" +
                    " + '-' \n" +
                    " + (CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    " THEN commonKhoi.CommonCode \n" +
                    " ELSE '' \n" +
                    " END ) \n" +
                    " + '-' \n" +
                    " + (Category.FeeCode) as mapHead\n" +
                    "    FROM card.wh_DisposalUsageDetails Details\n" +
                    "    JOIN card.wh_CommodityTypeCategory Category ON Details.CommodityCodeL2 = Category.Code\n" +
                    "    LEFT JOIN card.wh_Common_Card commonNhomThe ON commonNhomThe.CommonCode = Category.CardGroup\n" +
                    "    LEFT JOIN card.wh_Common_Card commonKhoi ON commonKhoi.CommonCode = Category.Department\n" +
                    "    Where Details.Deleted = 0 \n" +
                    "    And Details.Code = :code \n" +
                    "    GROUP BY \n" +
                    "        Details.CostReceivingUnitCode,\n" +
                    "        Category.Department,\n" +
                    "        Category.CardGroup,\n" +
                    "        Category.FeeCode,\n" +
                    "        Details.Code,\n" +
                    "        Details.ReceivingUnit,\n" +
                    "        commonKhoi.CommonName,\n" +
                    "        commonNhomThe.CommonName,\n" +
                    "        commonNhomThe.CommonCode,\n" +
                    "        commonKhoi.CommonCode\n" +
                    " )\n" +
                    " UNION ALL \n" +
                    " (\n" +
                    "    SELECT \n" +
                    "        Pub.Code as code,\n" +
                    "        Pub.CostReceivingUnitCode as maPgdC2,\n" +
                    "        Pub.ReceivingUnit as pgdC2,\n" +
                    "        SUM(Pub.TotalAmount) as soLuong, \n" +
                    "        CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    "        THEN commonKhoi.CommonName \n" +
                    " ELSE '' \n" +
                    " END as tenKhoi,\n" +
                    "        CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    "        THEN commonKhoi.CommonCode \n" +
                    " ELSE '' \n" +
                    " END as khoi,\n" +
                    " CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    "        THEN commonNhomThe.CommonName \n" +
                    " ELSE ''\n" +
                    " END as tenNhomThe,\n" +
                    " CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    "        THEN commonNhomThe.CommonCode \n" +
                    " ELSE ''\n" +
                    " END as nhomThe,\n" +
                    "        Category.FeeCode as maPhi,\n" +
                    "        (CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    "        THEN commonNhomThe.CommonCode\n" +
                    " ELSE '' \n" +
                    " END ) \n" +
                    " + '-' \n" +
                    " + (CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    " THEN commonKhoi.CommonCode \n" +
                    " ELSE '' \n" +
                    " END ) \n" +
                    " + '-' \n" +
                    " + (Category.FeeCode) as mapHead\n" +
                    "    FROM card.wh_PublicationDetails Pub\n" +
                    "    JOIN card.wh_CommodityTypeCategory Category ON Pub.CommodityCodeL2 = Category.Code\n" +
                    "    LEFT JOIN card.wh_Common_Card commonNhomThe ON commonNhomThe.CommonCode = Category.CardGroup\n" +
                    "    LEFT JOIN card.wh_Common_Card commonKhoi ON commonKhoi.CommonCode = Category.Department\n" +
                    "    Where Pub.Deleted = 0 \n" +
                    "    And Pub.Code = :code \n" +
                    "    GROUP BY \n" +
                    "        Pub.CostReceivingUnitCode,\n" +
                    "        Category.Department,\n" +
                    "        Category.CardGroup,\n" +
                    "        Category.FeeCode,\n" +
                    "        Pub.Code,\n" +
                    "        Pub.ReceivingUnit,\n" +
                    "        commonKhoi.CommonName,\n" +
                    "        commonNhomThe.CommonName,\n" +
                    "        commonNhomThe.CommonCode,\n" +
                    "        commonKhoi.CommonCode\n" +
                    "   ))\n" +
                    "   a GROUP BY \n" +
                    "   code\n" +
                    "   ,maPgdC2\n" +
                    "   ,pgdC2\n" +
                    "   ,tenKhoi\n" +
                    "   ,khoi\n" +
                    "   ,tenNhomThe\n" +
                    "   ,nhomThe\n" +
                    "   ,maPhi\n" +
                    "   ,mapHead";
            params.put("code", code);
            return getList(sql, params, QuantityAllocation.class);
        }
        return new ArrayList<>();
        /// HoanNNT - MBB - 09/05 - end
    }

    @Override
    public List<KeyAndValue> getListContractNo(List<Integer> goodsReceiptNoteDetailID) {
        if (CollectionUtils.isNotEmpty(goodsReceiptNoteDetailID)) {
            Map<String, Object> params = new HashMap<>();
            String sql = " SELECT\n" +
                    " a.GoodsReceiptNoteDetailID as [key] , \n" +
                    " c.ContractNo as [value] \n" +
                    " FROM card.wh_Inventory a \n" +
                    " JOIN card.wh_GoodsReceiptNoteDetail b " +
                    " ON a.GoodsReceiptNoteDetailID = b.GoodsReceiptNoteDetailID \n" +
                    " JOIN card.wh_Assignment c ON b.AssignmentID = c.AssignmentID \n" +
                    " WHERE a.GoodsReceiptNoteDetailID in (:goodsReceiptNoteDetailID) ";
            params.put("goodsReceiptNoteDetailID", goodsReceiptNoteDetailID);
            return getList(sql, params, KeyAndValue.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<InventoryDto> findAllByWarehouseCodeInAndActive(List<String> warehouseCode, Integer active) {
        if (CollectionUtils.isNotEmpty(warehouseCode)) {
            Map<String, Object> params = new HashMap<>();
            String sql = " SELECT a.inventoryId as inventoryId \n" +
                    "      ,a.commodityTypeCategoryID as commodityTypeCategoryID \n" +
                    "      ,a.wareHouseID as wareHouseID \n" +
                    "      ,b.Code as warehouseCode \n" +
                    "      ,b.Name as warehouseName \n" +
                    "      ,a.GoodsReceiptNoteDetailID as goodsReceiptNoteDetailID \n" +
                    "      ,a.CommodityTypeCategoryIDL1 as commodityTypeCategoryIDL1 \n" +
                    "      ,a.CommodityNameL1 as commodityNameL1 \n" +
                    "      ,a.CommodityCodeL1 as commodityCodeL1 \n" +
                    "      ,a.CommodityTypeCategoryIDL2 as commodityTypeCategoryIDL2 \n" +
                    "      ,a.CommodityNameL2 as commodityNameL2 \n" +
                    "      ,a.CommodityCodeL2 as commodityCodeL2 \n" +
                    "      ,a.Quantity as quantity \n" +
                    "      ,a.UnitPrice as unitPrice \n" +
                    "      ,a.TotalAmount as totalAmount \n" +
                    "      ,a.CreatedBy as createdBy \n" +
                    "      ,a.CreatedDTG as createdDTG \n" +
                    "      ,a.UpdatedBy as updatedBy \n" +
                    "      ,a.UpdatedDTG as updatedDTG \n" +
                    "      ,a.Deleted as deleted \n" +
                    "      ,a.Version as version \n" +
                    "      ,a.InventoryParentId as inventoryParentId \n" +
                    "      ,a.CommodityCodeL0 as commodityCodeL0 \n" +
                    "      ,a.Active as active \n" +
                    "      ,a.exportquantity as exportquantity \n" +
                    "      ,a.NameCardPortal as nameCardPortal \n" +
                    "      ,a.NameCardPortal as cardPortal \n" +
                    "  FROM card.wh_Warehouse b \n" +
                    "  LEFT JOIN card.wh_Inventory a ON a.wareHouseID = b.WarehouseID and a.Active = :active \n " +
                    "  WHERE b.Code IN (:warehouseCode) ";
            params.put("warehouseCode", warehouseCode);
            params.put("active", active);
            return getList(sql, params, InventoryDto.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<DisposalUsageDetailsDto> findAllByCode(String code, Integer delete) {
        if (Strings.isNotBlank(code)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "\n" +
                    "SELECT A.OrderID AS id \n" +
                    "      ,A.OrderID AS idDisposalUsageDetails \n" +
                    "      ,A.Code AS code \n" +
                    "      ,A.CommodityTypeCategoryID AS commodityTypeCategoryID \n" +
                    "      ,A.WarehouseID AS warehouseID \n" +
                    "      ,A.CommodityTypeCategoryIDL1 AS commodityTypeCategoryIDL1 \n" +
                    "      ,A.CommodityNameL1 AS commodityNameL1 \n" +
                    "      ,A.CommodityCodeL1 AS commodityCodeL1 \n" +
                    "      ,A.CommodityTypeCategoryIDL2 AS commodityTypeCategoryIDL2 \n" +
                    "      ,A.CommodityNameL2 AS commodityNameL2 \n" +
                    "      ,A.CommodityCodeL2 AS commodityCodeL2 \n" +
                    "      ,A.Quantity AS quantity \n" +
                    "      ,A.QuantityUsed AS quantityUsed \n" +
                    "      ,A.UnitPrice AS unitPrice \n" +
                    "      ,A.TotalAmount AS totalAmount \n" +
                    "      ,A.CostReceivingUnitCode AS costReceivingUnitCode \n" +
                    "      ,A.ReceivingUnit AS receivingUnit \n" +
                    "      ,A.Content AS content \n" +
                    "      ,A.WithPublication AS withPublication \n" +
                    "      ,A.CreatedBy AS createdBy \n" +
                    "      ,A.CreatedDTG AS createdDTG \n" +
                    "      ,A.UpdatedBy AS updatedBy \n" +
                    "      ,A.UpdatedDTG AS updatedDTG \n" +
                    "      ,A.Codefee AS feeCode \n" +
                    "      ,A.ContractNo AS contractNo \n" +
                    "      ,A.DisposalQuantity AS disposalQuantity \n" +
                    "      ,A.Tag AS tag \n" +
                    "      ,A.DisposalType AS disposalType \n" +
                    "      ,A.TotalUsedQuantity AS totalUsedQuantity \n" +
                    "      ,A.TotalPublications AS totalPublications \n" +
                    "      ,A.inventoryId AS inventoryId \n" +
                    "      ,A.CommodityCodeL0 AS commodityCodeL0 \n" +
                    "      ,A.exportquantity AS exportquantity \n" +
                    "      ,A.totalUnitPricePublication AS totalUnitPricePublication \n" +
                    "      ,A.Deleted AS deleted \n" +
                    "      ,A.WarehouseCode AS warehouseCode \n" +
                    "      ,A.WarehouseName AS warehouseName \n" +
                    "      ,A.DCTransferDetailsID AS dCTransferDetailsID \n" +
                    "      ,B.InventoryParentId AS inventoryParentId \n" +
                    "   FROM card.wh_DisposalUsageDetails A \n" +
                    "   LEFT JOIN card.wh_Inventory B ON A.inventoryId = B.inventoryId AND B.Active = 1 \n" +
                    "   WHERE Code = :code \n" +
                    "   AND (:delete IS NULL OR A.Deleted =:delete) ";
            params.put("code", code);
            params.put("delete", delete);
            return getList(sql, params, DisposalUsageDetailsDto.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<InventoryDto> findAllByWarehouseCodeInAndActiveAndTag(List<String> warehouseCode, List<String> tag) {
        if (CollectionUtils.isNotEmpty(tag)) {
            Map<String, Object> params = new HashMap<>();
            StringBuilder sql = new StringBuilder();
            sql.append("WITH cte AS (\n" +
                    "    SELECT \n" +
                    "         wI.inventoryId as inventoryId \n" +
                    "        ,wIT.Tag as tag \n" +
                    "        ,wI.commodityTypeCategoryID as commodityTypeCategoryID \n" +
                    "        ,wI.wareHouseID as wareHouseID \n" +
                    "        ,wW.Code as warehouseCode \n" +
                    "        ,wW.Name as warehouseName \n" +
                    "        ,wI.GoodsReceiptNoteDetailID as goodsReceiptNoteDetailID \n" +
                    "        ,wI.CommodityTypeCategoryIDL1 as commodityTypeCategoryIDL1 \n" +
                    "        ,wI.CommodityNameL1 as commodityNameL1 \n" +
                    "        ,wI.CommodityCodeL1 as commodityCodeL1 \n" +
                    "        ,wI.CommodityTypeCategoryIDL2 as commodityTypeCategoryIDL2 \n" +
                    "        ,wI.CommodityNameL2 as commodityNameL2 \n" +
                    "        ,wI.CommodityCodeL2 as commodityCodeL2 \n" +
                    "        ,wI.Quantity as quantity \n" +
                    "        ,wI.UnitPrice as unitPrice \n" +
                    "        ,wI.TotalAmount as totalAmount \n" +
                    "        ,wI.CreatedBy as createdBy \n" +
                    "        ,wI.CreatedDTG as createdDTG \n" +
                    "        ,wI.UpdatedBy as updatedBy \n" +
                    "        ,wI.UpdatedDTG as updatedDTG \n" +
                    "        ,wI.Deleted as deleted \n" +
                    "        ,wI.Version as version \n" +
                    "        ,wI.InventoryParentId as inventoryParentId \n" +
                    "        ,wI.CommodityCodeL0 as commodityCodeL0 \n" +
                    "        ,wI.Active as active \n" +
                    "        ,wI.exportquantity as exportquantity \n" +
                    "        ,wI.NameCardPortal as nameCardPortal \n" +
                    "        ,wI.NameCardPortal as cardPortal \n" +
                    "        ,wIT.Status as activeTag \n" +
                    "        ,wIT.PrintLocation as printLocation \n" +
                    "        ,wIT.UnitPricePublication as totalUnitPricePublication \n" +
                    "        ,wIT.PersonalizedPrice as personalizedPrice \n" +
                    "        ,wIT.customerName as customerName \n" +
                    "        ,wIT.customerCode as customerCode \n" +
                    "        ,dd.ContractNo as contractNo \n" +
                    "        ,dd.DCTransferDetailsID as dCTransferDetailsID\n" +
                    "        ,ROW_NUMBER() OVER (\n" +
                    "            PARTITION BY dd.DCTransferDetailsID, wIT.Tag\n" +
                    "            ORDER BY wI.inventoryId\n" +
                    "        ) AS rn\n" +
                    "    FROM card.wh_InventoryTags wIT\n" +
                    "    JOIN card.wh_Inventory wI ON wI.inventoryId = wIT.InventoryID \n");

            if (CollectionUtils.isNotEmpty(warehouseCode)) {
                sql.append("   JOIN card.wh_Warehouse wW ON wI.wareHouseID = wW.WarehouseID AND  wW.Code IN (:warehouseCode) \n");
                params.put("warehouseCode", warehouseCode);
            } else {
                sql.append("   JOIN card.wh_Warehouse wW ON wI.wareHouseID = wW.WarehouseID \n");
            }
            sql.append("   LEFT JOIN (" +
                            " SELECT dd.* \n" +
                            " FROM card.wh_DCTransferDetails dd\n" +
                            " JOIN card.wh_DCTransferOrders do ON dd.DCTransferOrderID = do.DCTransferOrderID\n" +
                            " WHERE do.Status = 12 ) " +
                            "dd ON dd.tag = wIT.Tag \n")
                    .append("   WHERE wIT.Deleted = 0 AND wI.Active = 1 AND wIT.Status = 1 \n")
                    .append("   AND wIT.Tag IN (:tag) \n")
                    .append(" ) \n")
                    .append(        "SELECT * \n")
                    .append(       "FROM cte \n")
                    .append(      "WHERE rn = 1;");
            params.put("tag", tag);
            return getList(sql.toString(), params, InventoryDto.class);
        }
        return new ArrayList<>();
    }

    @Override
    public InventoryDto findAllByWarehouseCodeAndActiveAndTag(String warehouseCode, String tag) {
        if (Strings.isNotBlank(warehouseCode) && Strings.isNotBlank(tag)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "SELECT \n" +
                    "       wI.inventoryId as inventoryId \n" +
                    "      ,wIT.Tag as tag\n" +
                    "      ,wI.commodityTypeCategoryID as commodityTypeCategoryID \n" +
                    "      ,wI.wareHouseID as wareHouseID \n" +
                    "      ,wW.Code as warehouseCode \n" +
                    "      ,wW.Name as warehouseName \n" +
                    "      ,wI.GoodsReceiptNoteDetailID as goodsReceiptNoteDetailID \n" +
                    "      ,wI.CommodityTypeCategoryIDL1 as commodityTypeCategoryIDL1 \n" +
                    "      ,wI.CommodityNameL1 as commodityNameL1 \n" +
                    "      ,wI.CommodityCodeL1 as commodityCodeL1 \n" +
                    "      ,wI.CommodityTypeCategoryIDL2 as commodityTypeCategoryIDL2 \n" +
                    "      ,wI.CommodityNameL2 as commodityNameL2 \n" +
                    "      ,wI.CommodityCodeL2 as commodityCodeL2 \n" +
                    "      ,wI.Quantity as quantity \n" +
                    "      ,wI.UnitPrice as unitPrice \n" +
                    "      ,wI.TotalAmount as totalAmount \n" +
                    "      ,wI.CreatedBy as createdBy \n" +
                    "      ,wI.CreatedDTG as createdDTG \n" +
                    "      ,wI.UpdatedBy as updatedBy \n" +
                    "      ,wI.UpdatedDTG as updatedDTG \n" +
                    "      ,wI.Deleted as deleted \n" +
                    "      ,wI.Version as version \n" +
                    "      ,wI.InventoryParentId as inventoryParentId \n" +
                    "      ,wI.CommodityCodeL0 as commodityCodeL0 \n" +
                    "      ,wI.Active as active \n" +
                    "      ,wI.exportquantity as exportquantity \n" +
                    "      ,wI.NameCardPortal as nameCardPortal \n" +
                    "      ,wI.NameCardPortal as cardPortal \n" +
                    "      ,wIT.Status as activeTag \n" + /// HoanNNT - SSV - 26/04 - fix bugx mantis
                    "   FROM card.wh_InventoryTags wIT \n" +
                    "   JOIN card.wh_Inventory wI ON wI.inventoryId = wIT.InventoryID \n" +
                    "   JOIN card.wh_Warehouse wW ON wI.wareHouseID = wW.WarehouseID AND wW.Code = :warehouseCode \n" +
                    "   WHERE wIT.Deleted = 0 AND wI.Active = 1 \n" +
                    "   AND wIT.Tag = :tag \n";
            params.put("warehouseCode", warehouseCode);
            params.put("tag", tag);
            var dataLst = getList(sql, params, InventoryDto.class);
            if (CollectionUtils.isNotEmpty(dataLst)) {
                return dataLst.getFirst();
            }
        }
        return null;
    }

    @Override
    public BigDecimal getPersonalizationStella(Long wareHouseID) {
        Map<String, Object> params = new HashMap<>();
        String sql = " SELECT TOP 1 d.UnitPrice \n" +
                " FROM card.wh_Inventory d \n" +
                " WHERE d.Active = 1 AND d.Deleted = 0 \n" +
//                " AND d.CommodityCodeL2 = '532008020' \n" +
                " AND d.CommodityCodeL2 IN (\n" +
                " SELECT b.Code FROM card.wh_CommodityTypeCategory b \n" +
                " WHERE KeyRule = 'ON_STELLA' AND b.Deleted = 0 AND b.Status = 21 \n" +
                " ) \n" +
                " and d.wareHouseID = :wareHouseID \n" +
                " ORDER BY d.CreatedDTG DESC";
        params.put("wareHouseID", wareHouseID);
        var resultLst = getList(sql, params, BigDecimal.class);
        if (CollectionUtils.isNotEmpty(resultLst)) {
            return resultLst.getFirst();
        }
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal getPersonalizationNoStella(Long wareHouseID) {
        Map<String, Object> params = new HashMap<>();
        String sql = " SELECT TOP 1 d.UnitPrice \n" +
                " FROM card.wh_Inventory d \n" +
                " WHERE d.Active = 1 AND d.Deleted = 0 \n" +
//                " AND d.CommodityCodeL2 = '531008010' \n" +
                " AND d.CommodityCodeL2 IN (\n" +
                " SELECT b.Code FROM card.wh_CommodityTypeCategory b \n" +
                " WHERE KeyRule = 'OFF_STELLA' AND b.Deleted = 0 AND b.Status = 21 \n" +
                " ) \n" +
                " and d.wareHouseID = :wareHouseID \n" +
                " ORDER BY d.CreatedDTG DESC";
        params.put("wareHouseID", wareHouseID);
        var resultLst = getList(sql, params, BigDecimal.class);
        if (CollectionUtils.isNotEmpty(resultLst)) {
            return resultLst.getFirst();
        }
        return BigDecimal.ZERO;
    }

    @Override
    public List<DtoCustom> getPersonalizationPrice(List<Long> wareHouseID) {
        if (CollectionUtils.isNotEmpty(wareHouseID)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "    WITH LatestStella AS ( \n" +
                    "        SELECT d.wareHouseID, d.UnitPrice, \n" +
                    "            ROW_NUMBER() OVER (PARTITION BY d.wareHouseID ORDER BY d.CreatedDTG DESC) AS rn \n" +
                    "        FROM card.wh_Inventory d\n" +
//                    "        WHERE d.Active = 1 AND d.Deleted = 0 AND d.CommodityCodeL2 = '532008020' \n" +
                    "        WHERE d.Active = 1 AND d.Deleted = 0 AND d.CommodityCodeL2 IN (\n" +
                    "        SELECT b.Code FROM card.wh_CommodityTypeCategory b WHERE KeyRule = 'ON_STELLA' AND b.Deleted = 0 AND b.Status = 21\n" +
                    "    ) \n" +
                    "    ), \n" +
                    "    LatestNotStella AS ( \n" +
                    "        SELECT d.wareHouseID, d.UnitPrice, \n" +
                    "            ROW_NUMBER() OVER (PARTITION BY d.wareHouseID ORDER BY d.CreatedDTG DESC) AS rn \n" +
                    "        FROM card.wh_Inventory d \n" +
//                    "        WHERE d.Active = 1 AND d.Deleted = 0 AND d.CommodityCodeL2 = '531008010' \n" +
                    "        WHERE d.Active = 1 AND d.Deleted = 0 AND d.CommodityCodeL2 IN (\n" +
                    "        SELECT b.Code FROM card.wh_CommodityTypeCategory b WHERE KeyRule = 'OFF_STELLA' AND b.Deleted = 0 AND b.Status = 21\n" +
                    "    ) \n" +
                    "    ) \n" +
                    "    SELECT \n" +
                    "        a.wareHouseID as warehouseID, \n" +
                    "        ISNULL(s.UnitPrice, 0) AS personalizationStella, \n" +
                    "        ISNULL(n.UnitPrice, 0) AS personalizationNoStella \n" +
                    "    FROM ( \n" +
                    "        SELECT DISTINCT wareHouseID FROM card.wh_Inventory WHERE wareHouseID IN (:wareHouseID) \n" +
                    "    ) a \n" +
                    "    LEFT JOIN LatestStella s ON a.wareHouseID = s.wareHouseID AND s.rn = 1 \n" +
                    "    LEFT JOIN LatestNotStella n ON a.wareHouseID = n.wareHouseID AND n.rn = 1 \n";
            params.put("wareHouseID", wareHouseID);
            return getList(sql, params, DtoCustom.class);
        }
        return new ArrayList<>();
    }

    /// HoanNNT - MBB - 20/05 - Lấy ID những lệnh điều chuyển đang được sử dụng
    @Override
    public List<DtoCustom> getDcTransferOrderIDIsActive() {
        Map<String, Object> params = new HashMap<>();
        String sql = "  SELECT dcTransferOrderID as dcTransferOrderID, \n" +
                "   STRING_AGG(code, ',') as disposalUsageOrdersCode \n" +
                "   FROM card.wh_DisposalUsageOrders \n" +
                "   where \n" +
                "   SaveDraft = 0 and Deleted = 0 \n" +
                "   and status <> 13 and dcTransferOrderID is not null \n" +
                "   group by dcTransferOrderID ";
        var result = getList(sql, params, DtoCustom.class);
        if (CollectionUtils.isNotEmpty(result)) {
            return result;
        }
        return new ArrayList<>();
    }

    @Override
    public List<DcTransferOrderDTO> getPageDcTransferOrderIDIsActive(DcTransferOrderDTO.Request request,
                                                                     List<Integer> excludedIdsToWarehouse) {
        Map<String, Object> params = new HashMap<>();
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder.append(" WITH SplitAIds AS ( \n" +
                "  SELECT TRY_CAST(LTRIM(RTRIM(value)) AS INT) AS AId\n" +
                "  FROM card.wh_DisposalUsageOrders\n" +
                "  CROSS APPLY STRING_SPLIT(dcTransferOrderID, ',') \n" +
                "  WHERE dcTransferOrderID IS NOT NULL \n" +
                "  AND TRY_CAST(LTRIM(RTRIM(value)) AS INT) IS NOT NULL\n" +
                "    AND SaveDraft = 0 \n" +
                "    AND Deleted = 0 \n" +
                "    AND status <> 13\n" +
                " ) \n" +
                " SELECT DISTINCT \n" +
                " a.DCTransferOrderID as dcTransferOrderID \n" +
                " , a.FromWarehouseID as fromWarehouseID \n" +
                " , a.FromWarehouseName as fromWarehouseName \n" +
                " , a.TransferType as transferType \n" +
                " , a.Type as type \n" +
                " , a.Error as errorInteger \n" +
                " , a.Status as status \n" +
                " , a.Deleted as deleted \n" +
                " , a.code as code \n" +
                " , a.PersonalizedCard as personalizedCard \n" +
                " , a.TransferBase as transferBase \n" +
                " , a.UpdatedDTG as updatedDTG \n" +
                " FROM card.wh_DCTransferOrders a \n" +
                " LEFT JOIN SplitAIds SA ON a.DCTransferOrderID = SA.AId \n");
        if (Objects.nonNull(request.getToWarehouseId())) {
            sqlBuilder.append(" LEFT JOIN card.wh_DCTransferDetails b ON a.DCTransferOrderID = b.DCTransferOrderID \n");
        }
        sqlBuilder.append(" WHERE SA.AId IS NULL AND a.Status = 12 and a.Deleted = 0 \n" +
                " AND (a.TransferBase <> N'CM002.008') \n");
        if (Strings.isNotBlank(request.getTransferCode())) {
            sqlBuilder.append(" AND (:transferCode IS NULL OR a.code LIKE CONCAT('%',:transferCode,'%')) \n");
            params.put("transferCode", request.getTransferCode());
        }
        if (Objects.nonNull(request.getFromWarehouseId())) {
            sqlBuilder.append(" AND (:fromWarehouseId IS NULL OR a.FromWarehouseID = :fromWarehouseId) \n");
            params.put("fromWarehouseId", request.getFromWarehouseId());
        }
        if (Objects.nonNull(request.getToWarehouseId())) {
            sqlBuilder.append(" AND (:toWarehouseId IS NULL OR b.toWarehouseID = :toWarehouseId) \n");
            params.put("toWarehouseId", request.getToWarehouseId());
        }
        sqlBuilder.append(" ORDER BY UpdatedDTG DESC ") ;
        return getList(sqlBuilder.toString(), params, DcTransferOrderDTO.class);
    }

    @Override
    public List<DisposalUsageDetailMapPublicationDto> getDisposalUsageDetailMapPublicationDtoByCode(String code) {
        if (Strings.isNotBlank(code)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "  SELECT \n" +
                    "   a.OrderID as detailId, \n" +
                    "   a.CommodityCodeL2 as codeThe, \n" +
                    "   a.CommodityNameL2 as tenThe, \n" +
                    "   a.PrintLocation as noiIn, \n" +
                    "   a.WarehouseID as idKho, \n" +
                    "   a.TotalUsedQuantity as slXuat, \n" +
                    "   b.CommondityConfigCode as commondityConfigCode, \n" +
                    "   b.CommodityCode52 as codeAnPham, \n" +
                    "   b.Ratio as tyLe, \n" +
                    "   c.inventoryId as idAnPham, \n" +
                    "   c.CommodityNameL2 as tenAnPham, \n" +
                    "   c.CreatedDTG as ngayTao, \n" +
                    "   c.Quantity as sLAnPhamNhapKho, \n" +
                    "   c.exportquantity as sLAnPhamDaXuat, \n" +
                    "   ROW_NUMBER() OVER ( \n" +
                    "               PARTITION BY b.CommondityConfigCode, c.inventoryId \n" +
                    "               ORDER BY c.CreatedDTG ASC \n" +
                    "           ) AS rn \n" +
                    "   FROM card.wh_DisposalUsageDetails a \n" +
                    "   JOIN card.wh_CommodityConfigDetail b on a.CommodityCodeL2 = b.CommodityCode \n" +
                    "   and a.PrintLocation = b.PrintLocation \n" +
                    "   JOIN card.wh_Inventory c ON b.CommodityCode52 = c.CommodityCodeL2 and c.wareHouseID = a.WarehouseID and c.Deleted = 0 \n" +
                    "   WHERE \n" +
                    "   a.Code = :code \n" +
                    "   and a.Deleted = 0 and a.WithPublication = 1 ";
            params.put("code", code);
            return getList(sql, params, DisposalUsageDetailMapPublicationDto.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<ResponseCustom> countQuantityCardByListInventory(List<Integer> inventoryId) {
        if (CollectionUtils.isNotEmpty(inventoryId)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "select InventoryID as inventoryId , \n" +
                    " count(1) as countInventory \n " +
                    " from card.wh_InventoryTags wit \n" +
                    " where \n" +
                    "InventoryID is not null and Status = 1 \n" +
                    "and InventoryID IN (:inventoryId)\n" +
                    "GROUP BY InventoryID ";
            params.put("inventoryId", inventoryId);
            return getList(sql, params, ResponseCustom.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<NccResponse> getListNccResponseByListInventory(List<Integer> inventoryId) {
        if (CollectionUtils.isNotEmpty(inventoryId)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "SELECT \n" +
                    "wI.inventoryId as inventoryId,\n" +
                    "wI.Quantity - wI.exportquantity as quantity,\n" +
                    "wGRND.supplierName as supplierName\n" +
                    "FROM card.wh_Inventory wI\n" +
                    "LEFT JOIN card.wh_GoodsReceiptNoteDetail wGRND \n " +
                    "ON wGRND.GoodsReceiptNoteDetailID = wI.GoodsReceiptNoteDetailID\n" +
                    "WHERE\n" +
                    "wI.Deleted =0 \n"+
                    "AND wI.inventoryId IN (:inventoryId)";
            params.put("inventoryId", inventoryId);
            return getList(sql, params, NccResponse.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<DtoCustom> getRemainQuantityByListInventoryId(List<Integer> inventoryId) {
        if (CollectionUtils.isNotEmpty(inventoryId)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "SELECT \n" +
                    "    wi.InventoryID as inventoryID, \n" +
                    "    wi.Quantity \n" +
                    "    - wi.exportquantity \n" +
                    "    - COUNT(wit.InventoryID) AS remainQuantity \n" +
                    "FROM card.wh_Inventory wi \n" +
                    "LEFT JOIN card.wh_InventoryTags wit \n" +
                    "    ON wi.InventoryID = wit.InventoryID \n" +
                    "    AND wit.Status = 1 \n" +
                    "WHERE wi.InventoryID IN (:lstInventoryId) \n" +
                    "GROUP BY wi.InventoryID, wi.Quantity, wi.exportquantity \n" +
                    "ORDER BY wi.InventoryID";
            params.put("lstInventoryId", inventoryId);
            return getList(sql, params, DtoCustom.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<QuantityAllocation> getDataBangTongHopCapPhatVTHoaDonATMPOS(String code) {
        if (Strings.isNotBlank(code)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "SELECT \n" +
                    " Details.Code as code, \n" +
                    " Details.CostReceivingUnitCode as maPgdC2, \n" +
                    " Details.ReceivingUnit as pgdC2, \n" +
                    " CASE WHEN Category.NameCardPortal IS NOT NULL  ----/// Không có NameCardPortal thì lấy Name - Mbbb - 09/05\n" +
                    " THEN Category.NameCardPortal  ----/// NV yêu cầu đổi sang NameCardPortal 09/04\n" +
                    " ELSE Category.Name END as phoiThe,  ----/// Không có NameCardPortal thì lấy Name - Mbbb - 09/05\n" +
                    " Details.CommodityCodeL2 as maPhoiThe, \n" +
                    " Details.TotalUsedQuantity as soLuong, \n" +
                    " Details.TotalAmount as phiPhoiThe, \n" +
                    " CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    " THEN Category.CardGroup \n" +
                    " ELSE '' END as nhomThe, \n" +
                    " CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    " THEN 'Nhóm ' + Common.CommonName \n" +
                    " ELSE '' END as tenNhomThe, \n" +
                    " Category.KeyRule as keyRule\n" +
                    " FROM card.wh_DisposalUsageDetails Details \n" +
                    " JOIN  card.wh_CommodityTypeCategory Category ON Details.CommodityCodeL2 = Category.Code AND (TRIM(UPPER(KeyRule)) LIKE :keyRuleATM \n" +
                    " OR TRIM(UPPER(KeyRule)) LIKE :keyRulePOS) \n" +
                    " LEFT JOIN  card.wh_Common_Card Common ON Common.CommonCode = Category.CardGroup  ----/// HoanNNT fix bugx mantis - MBBB - 09/05 - end\n" +
                    " Where Details.Deleted = 0 \n" +
                    " And Details.Code = :code \n" +
                    " UNION ALL \n" +
                    " SELECT \n" +
                    " Pub.Code as code, \n" +
                    " Pub.CostReceivingUnitCode as maPgdC2, \n" +
                    " Pub.ReceivingUnit as pgdC2, \n" +
                    " CASE WHEN Category.NameCardPortal IS NOT NULL  ----/// Không có NameCardPortal thì lấy Name - Mbbb - 09/05\n" +
                    " THEN Category.NameCardPortal  ----/// NV yêu cầu đổi sang NameCardPortal 09/04\n" +
                    " ELSE Category.Name END as phoiThe,  ----/// Không có NameCardPortal thì lấy Name - Mbbb - 09/05\n" +
                    " Pub.CommodityCodeL2 as maPhoiThe, \n" +
                    " Pub.totalPublications as soLuong, \n" +
                    " Pub.TotalAmount as phiPhoiThe,  \n" +
                    " CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    " THEN Category.CardGroup \n" +
                    " ELSE '' END as nhomThe, \n" +
                    " CASE WHEN Category.CardGroup IS NOT NULL \n" +
                    " THEN 'Nhóm ' + Common.CommonName \n" +
                    " ELSE '' END as tenNhomThe, \n" +
                    " Category.KeyRule as keyRule\n" +
                    " FROM card.wh_PublicationDetails Pub \n" +
                    " JOIN  card.wh_CommodityTypeCategory Category ON Pub.CommodityCodeL2 = Category.Code AND (TRIM(UPPER(KeyRule)) LIKE :keyRuleATM \n" +
                    " OR TRIM(UPPER(KeyRule)) LIKE :keyRulePOS ) \n" +
                    " LEFT JOIN  card.wh_Common_Card Common ON Common.CommonCode = Category.CardGroup ----/// HoanNNT fix bugx mantis - MBBB - 09/05 - end\n" +
                    " Where Pub.Deleted = 0 \n" +
                    " And Pub.Code = :code";
            params.put("code", code);
            params.put("keyRuleATM", GlobalConstant.HD_ATM_LIKE);
            params.put("keyRulePOS", GlobalConstant.HD_POS_LIKE);
            return getList(sql, params, QuantityAllocation.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<InventoryReportResponse> getDataInventoryReport(List<Integer> warehouseId, String cardGroup, String cardIssuer, List<String> codeL2, List<Integer> parentID) {
        if (CollectionUtils.isNotEmpty(warehouseId)) {
            Map<String, Object> params = new HashMap<>();
            StringBuilder sql = new StringBuilder();
            sql.append(" SELECT\n" +
                    "        wC1.CommonName      AS cardGroup,\n" +
                    "        wC2.CommonName      AS cardIssuer,\n" +
                    "        cat.Name  AS commodityNameL2,\n" +
                    "        cat.Code  AS commodityCodeL2,\n" +
                    "        COALESCE(cat.NameCardPortal, '') AS nameCardPortal,\n" +
                    "       COALESCE(SUM(wI.Quantity - wI.exportquantity), 0) AS totalQuantity,\n" +
                    "        cat.ParentID as parentID,\n" +
                    "        wH.WarehouseID as wareHouseID,\n" +
                    "        wH.Name as wareHouseName\n" +
                    "        FROM card.wh_CommodityTypeCategory cat\n" +
                    "        LEFT JOIN card.wh_Inventory wI\n" +
                    "        ON cat.code = wI.CommodityCodeL2\n" +
                    "        AND wI.Deleted = 0\n" +
                    "        AND wI.Active = 1\n" +
                    "            AND (wI.Quantity - wI.exportquantity) > 0\n" +
                    "        LEFT JOIN card.wh_Common_Card wC1\n" +
                    "        ON cat.CardGroup = wC1.CommonCode\n" +
                    "        LEFT JOIN card.wh_Common_Card wC2\n" +
                    "        ON cat.CardIssuer = wC2.CommonCode\n" +
                    "        LEFT JOIN card.wh_Warehouse wH ON wH.WarehouseID = wI.wareHouseID\n" +
                    "        WHERE cat.Deleted = 0 AND cat.Level = 3 \n" +
                    "          AND wI.WareHouseID IN (:warehouseId)\n" +
                    "          AND (:cardGroup IS NULL OR cat.CardGroup = :cardGroup)\n" +
                    "          AND (:cardIssuer IS NULL OR cat.CardIssuer = :cardIssuer)\n");

            params.put("warehouseId", warehouseId);
            params.put("cardGroup", cardGroup);
            params.put("cardIssuer", cardIssuer);
            if (CollectionUtils.isNotEmpty(codeL2)) {
                sql.append("          AND cat.Code IN (:codeL2)\n");
                params.put("codeL2", codeL2);
            }
            if (CollectionUtils.isNotEmpty(parentID)) {
                sql.append("          AND cat.ParentID IN (:parentID)\n");
                params.put("parentID", parentID);
            }
            sql.append("        GROUP BY\n" +
                    "        wC1.CommonName,\n" +
                    "        wC2.CommonName,\n" +
                    "        cat.Name,\n" +
                    "        cat.Code,\n" +
                    "        cat.NameCardPortal,\n" +
                    "        cat.ParentID,\n" +
                    "        wH.WarehouseID,\n" +
                    "        wH.Name\n" +
                    "        ORDER BY\n" +
                    "        cat.Name");
            return getList(sql.toString(), params, InventoryReportResponse.class);
        }
        return  new ArrayList<>();
    }

    @Override
    public List<InventoryReportResponse> getDataInventoryReportSLNhapKho(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("warehouseIds", warehouseIds);

        StringBuilder sql = new StringBuilder();
        sql.append("""
        SELECT 
            c.CommodityCodeL2 AS commodityCodeL2,
            c.CommodityNameL2 AS commodityNameL2,
            c.WareHouseID     AS wareHouseID,
            SUM(b.QuantityReceived) AS soLuongNhapKho
        FROM card.wh_GoodsReceiptNote a
        JOIN card.wh_GoodsReceiptNoteDetail b 
            ON a.GoodsReceiptNoteID = b.GoodsReceiptNoteID
        JOIN card.wh_Inventory c 
            ON b.GoodsReceiptNoteDetailID = c.GoodsReceiptNoteDetailID
        WHERE a.Status = 12
          AND a.Deleted = 0
          AND c.InputCode LIKE 'NK%'
          AND c.WareHouseID IN (:warehouseIds)
    """);

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql.append(" AND a.UpdatedDTG BETWEEN :startDate AND :endDate ");
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql.append(" AND a.UpdatedDTG >= :startDate ");
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql.append(" AND a.UpdatedDTG <= :endDate ");
            params.put("endDate", endDate);
        }

        sql.append("""
        GROUP BY 
            c.WareHouseID,
            c.CommodityCodeL2,
            c.CommodityNameL2
        ORDER BY 
            c.CommodityNameL2
    """);

        return getList(sql.toString(), params, InventoryReportResponse.class);
    }


    @Override
    public List<InventoryReportResponse> getDataInventoryReportSLTaiNhap(List<Integer> warehouseId, String startDate, String endDate) {
        if (CollectionUtils.isNotEmpty(warehouseId)) {
            Map<String, Object> params = new HashMap<>();
            StringBuilder sql = new StringBuilder();
            sql.append(" SELECT \n" +
                    "        cat.Name  AS commodityNameL2, \n" +
                    "        cat.Code  AS commodityCodeL2, \n" +
                    "        wH.Name as wareHouseName, \n" +
                    "        wH.WareHouseID as wareHouseID, \n" +
                    "        SUM(ISNULL(wRRD.QuantityReturn,0)) as soLuongTaiNhap \n" +
                    "        FROM card.wh_CommodityTypeCategory cat \n");
            if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
                sql.append(" LEFT JOIN card.wh_ReturnReceipt wRR ON wRR.Status = 12 AND wRR.UpdatedDTG BETWEEN :startDate AND :endDate \n");
                params.put("startDate", startDate);
                params.put("endDate", endDate);
            } else if (Strings.isNotBlank(startDate)) {
                sql.append(" LEFT JOIN card.wh_ReturnReceipt wRR ON wRR.Status = 12 AND wRR.UpdatedDTG >= :startDate \n");
                params.put("startDate", startDate);
            } else if (Strings.isNotBlank(endDate)) {
                sql.append(" LEFT JOIN card.wh_ReturnReceipt wRR ON wRR.Status = 12 AND wRR.UpdatedDTG <= :endDate \n");
                params.put("endDate", endDate);
            } else {
                sql.append(" LEFT JOIN card.wh_ReturnReceipt wRR ON wRR.Status = 12 \n");
            }
            sql.append("   LEFT JOIN card.wh_ReturnReceiptDetail wRRD ON wRRD.ReturnReceiptID = wRR.ReturnReceiptID \n" +
                    "      AND cat.Code = wRRD.CommodityCode \n" +
                    "        LEFT JOIN card.wh_Warehouse wH ON wH.GLCode = wRRD.GLCode \n" +
                    "        WHERE cat.Deleted = 0 AND cat.Level = 3 \n" +
                    "        AND wH.WareHouseID IN (:warehouseId) \n" +
                    "        GROUP BY \n" +
                    "        cat.Name, \n" +
                    "        cat.Code, \n" +
                    "        wH.Name, \n" +
                    "   wH.WareHouseID \n" +
                    "        ORDER BY \n" +
                    "        cat.Name ");
            params.put("warehouseId", warehouseId);
            return getList(sql.toString(), params, InventoryReportResponse.class);
        }
        return  new ArrayList<>();
    }

    @Override
    public List<InventoryReportResponse> getDataInventoryReportSLDCDen(List<Integer> warehouseId, String startDate, String endDate) {
        if (CollectionUtils.isNotEmpty(warehouseId)) {
            Map<String, Object> params = new HashMap<>();
            // Đồng bộ theo logic báo cáo tháng: tính điều chuyển đến (bao gồm cả ấn phẩm 52*)
            // Status = 12 (đã đóng hồ sơ), Deleted = 0
            StringBuilder sql = new StringBuilder("""
                    SELECT 
                        b.CommodityNameL2 AS commodityNameL2,
                        b.CommodityCodeL2 AS commodityCodeL2,
                        b.ToWarehouseId AS wareHouseID,
                        SUM(b.DCQuantityTransfer) AS soLuongDCDen
                    FROM Card.wh_DCTransferOrders a
                    JOIN Card.wh_DCTransferDetails b 
                        ON a.DCTransferOrderID = b.DCTransferOrderID
                    WHERE a.Status = 12
                      AND a.Deleted = 0
                      AND b.Deleted = 0
                      AND b.ToWarehouseId IN (:warehouseIds)
                    """);

            params.put("warehouseIds", warehouseId);

            boolean hasStart = Strings.isNotBlank(startDate);
            boolean hasEnd   = Strings.isNotBlank(endDate);

            if (hasStart && hasEnd) {
                sql.append(" AND a.UpdatedDTG BETWEEN :startDate AND :endDate ");
                params.put("startDate", startDate);
                params.put("endDate", endDate);
            } else if (hasStart) {
                sql.append(" AND a.UpdatedDTG >= :startDate ");
                params.put("startDate", startDate);
            } else if (hasEnd) {
                sql.append(" AND a.UpdatedDTG <= :endDate ");
                params.put("endDate", endDate);
            }

            sql.append("""
                    GROUP BY 
                        b.CommodityNameL2,
                        b.CommodityCodeL2,
                        b.ToWarehouseId
                    """);

            // Union thêm ấn phẩm (mã 52*) theo Ratio và làm tròn giống báo cáo tháng
            sql.append("""
                    UNION ALL
                        SELECT
                            CommondityName52 AS commodityNameL2,
                            CommondityCode52 AS commodityCodeL2,
                            ToWarehouseId AS wareHouseID,
                            SUM(ROUND(Ratio, 0)) AS soLuongDCDen
                        FROM (
                            SELECT
                                c.CommondityName52 ,
                                c.CommondityCode52,
                                b.ToWarehouseId ,
                                a.code,
                                SUM(ISNULL(c.Ratio,0)) AS Ratio
                            FROM Card.wh_DCTransferOrders a
                            JOIN Card.wh_DCTransferDetails b ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
                            JOIN Card.wh_DcTransferDetailsPublication c ON c.DCTransferDetailsId = b.DCTransferDetailsId AND c.Deleted = 0
                            WHERE a.Status = 12
                              AND a.Deleted = 0
                              AND b.ToWarehouseId IN (:warehouseIds)
                    """);

            if (hasStart && hasEnd) {
                sql.append(" AND a.UpdatedDTG BETWEEN :startDate AND :endDate ");
            } else if (hasStart) {
                sql.append(" AND a.UpdatedDTG >= :startDate ");
            } else if (hasEnd) {
                sql.append(" AND a.UpdatedDTG <= :endDate ");
            }

            sql.append("""
                            GROUP BY 
                                c.CommondityName52,
                                c.CommondityCode52,
                                b.ToWarehouseId,
                                a.code
                        ) total
                        GROUP BY
                            CommondityName52,
                            CommondityCode52,
                            ToWarehouseId
                    """);

            return getList(sql.toString(), params, InventoryReportResponse.class);
        }
        return  new ArrayList<>();
    }

    @Override
    public List<InventoryReportResponse> getDataInventoryReportSLXuatKho(List<Integer> warehouseId, String startDate, String endDate) {
        if (CollectionUtils.isNotEmpty(warehouseId)) {
            Map<String, Object> params = new HashMap<>();
            // Đồng bộ theo logic báo cáo tháng: xuất dùng/thanh lý (bao gồm cả PublicationDetails)
            String sql = """
                    SELECT 
                        b.CommodityNameL2 AS commodityNameL2,
                        b.CommodityCodeL2 AS commodityCodeL2,
                        b.WarehouseID AS wareHouseID,
                        SUM(ISNULL(b.TotalUsedQuantity,0) + ISNULL(b.DisposalQuantity,0)) AS soLuongXuatKho
                    FROM Card.wh_DisposalUsageOrders a
                    JOIN Card.wh_DisposalUsageDetails b 
                        ON a.code = b.code AND b.Deleted = 0
                    WHERE a.Status = 12
                      AND a.Deleted = 0
                      AND a.SaveDraft = 0
                      AND b.WarehouseID IN (:warehouseIds)
                    """;

            params.put("warehouseIds", warehouseId);

            if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
                sql += """
                        AND a.UpdatedDTG BETWEEN :startDate AND :endDate
                        """;
                params.put("startDate", startDate);
                params.put("endDate", endDate);
            } else if (Strings.isNotBlank(startDate)) {
                sql += """
                        AND a.UpdatedDTG >= :startDate
                        """;
                params.put("startDate", startDate);
            } else if (Strings.isNotBlank(endDate)) {
                sql += """
                        AND a.UpdatedDTG <= :endDate
                        """;
                params.put("endDate", endDate);
            }

            sql += """
                    GROUP BY 
                        b.CommodityNameL2, 
                        b.CommodityCodeL2, 
                        b.WarehouseID
                    """;

            // Union PublicationDetails (ấn phẩm đi kèm)
            sql += """
                    UNION ALL
                    SELECT
                        b.CommodityNameL2 AS commodityNameL2,
                        b.CommodityCodeL2 AS commodityCodeL2,
                        b.WarehouseID AS wareHouseID,
                        SUM(ISNULL(b.totalPublications,0) + ISNULL(b.QuantityUsed,0)) AS soLuongXuatKho
                    FROM Card.wh_DisposalUsageOrders a
                    JOIN Card.wh_PublicationDetails b
                        ON a.code = b.code AND b.Deleted = 0
                    WHERE a.Status = 12
                      AND a.Deleted = 0
                      AND a.SaveDraft = 0
                      AND b.WarehouseID IN (:warehouseIds)
                    """;

            if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
                sql += """
                        AND a.UpdatedDTG BETWEEN :startDate AND :endDate
                        """;
            } else if (Strings.isNotBlank(startDate)) {
                sql += """
                        AND a.UpdatedDTG >= :startDate
                        """;
            } else if (Strings.isNotBlank(endDate)) {
                sql += """
                        AND a.UpdatedDTG <= :endDate
                        """;
            }

            sql += """
                    GROUP BY 
                        b.CommodityNameL2, 
                        b.CommodityCodeL2, 
                        b.WarehouseID
                    """;

            return getList(sql, params, InventoryReportResponse.class);
        }
        return  new ArrayList<>();
    }

    @Override
    public List<InventoryReportResponse> getDataInventoryReportSLDCDDi(List<Integer> warehouseId, String startDate, String endDate) {
        if (CollectionUtils.isNotEmpty(warehouseId)) {
            Map<String, Object> params = new HashMap<>();
            // Đồng bộ theo logic báo cáo tháng: điều chuyển đi (bao gồm cả ấn phẩm 52*)
            String sql = """
                    SELECT 
                        b.CommodityNameL2 AS commodityNameL2,
                        b.CommodityCodeL2 AS commodityCodeL2,
                        a.FromWarehouseId AS wareHouseID,
                        SUM(b.DCQuantityTransfer) AS soLuongDCDi
                    FROM Card.wh_DCTransferOrders a
                    JOIN Card.wh_DCTransferDetails b 
                        ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
                    WHERE a.Status = 12
                        AND a.Deleted = 0
                        AND a.FromWarehouseId IN (:warehouseIds)
                    """;

            params.put("warehouseIds", warehouseId);

            if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
                sql += """
                        AND a.UpdatedDTG BETWEEN :startDate AND :endDate
                        """;
                params.put("startDate", startDate);
                params.put("endDate", endDate);
            } else if (Strings.isNotBlank(startDate)) {
                sql += """
                        AND a.UpdatedDTG >= :startDate
                        """;
                params.put("startDate", startDate);
            } else if (Strings.isNotBlank(endDate)) {
                sql += """
                        AND a.UpdatedDTG <= :endDate
                        """;
                params.put("endDate", endDate);
            }

            sql += """
                    GROUP BY 
                        b.CommodityNameL2,
                        b.CommodityCodeL2,
                        a.FromWarehouseId
                    """;

            // Union thêm ấn phẩm (mã 52*) theo Ratio và làm tròn giống báo cáo tháng
            sql += """
                    UNION ALL
                        SELECT
                              CommondityName52 AS commodityNameL2,
                              CommondityCode52 AS commodityCodeL2,
                              FromWarehouseId AS wareHouseID,
                              SUM(ROUND(Ratio, 0)) AS soLuongDCDi
                          FROM (
                            SELECT
                                    c.CommondityName52,
                                    c.CommondityCode52,
                                    a.FromWarehouseId,
                                    a.Code,
                                    SUM(ISNULL(c.Ratio,0)) AS Ratio
                                FROM Card.wh_DCTransferOrders a
                                JOIN Card.wh_DCTransferDetails b ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
                                JOIN Card.wh_DcTransferDetailsPublication c ON c.DCTransferDetailsId = b.DCTransferDetailsId AND c.Deleted = 0
                        WHERE a.Status = 12
                          AND a.Deleted = 0
                          AND a.FromWarehouseId IN (:warehouseIds)
                    """;

            if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
                sql += """
                        AND a.UpdatedDTG BETWEEN :startDate AND :endDate
                        """;
            } else if (Strings.isNotBlank(startDate)) {
                sql += """
                        AND a.UpdatedDTG >= :startDate
                        """;
            } else if (Strings.isNotBlank(endDate)) {
                sql += """
                        AND a.UpdatedDTG <= :endDate
                        """;
            }

            sql += """
                            GROUP BY 
                                    c.CommondityName52,
                                    c.CommondityCode52,
                                    a.FromWarehouseId,
                                    a.Code
                            ) total
                            GROUP BY
                                CommondityName52,
                                CommondityCode52,
                                FromWarehouseId
                    """;

            return getList(sql, params, InventoryReportResponse.class);
        }
        return  new ArrayList<>();
    }

    // ==== BỔ SUNG (InventoryReport) - đồng bộ logic tồn đầu kỳ với báo cáo tháng ====

    @Override
    public List<InventoryReportResponse> getDataInventoryReportSLDCDiChuaDongHoSo(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("warehouseIds", warehouseIds);
        params.put("statusHold", GlobalConstant.STATUS_HOLD_INVENTORY);

        String sql = """
            SELECT 
                b.CommodityNameL2 AS commodityNameL2,
                b.CommodityCodeL2 AS commodityCodeL2,
                a.FromWarehouseId AS wareHouseID,
                SUM(b.DCQuantityTransfer) AS slDCDiBiHold
            FROM Card.wh_DCTransferOrders a
            JOIN Card.wh_DCTransferDetails b 
                ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
            WHERE a.Status NOT IN (:statusHold)
                AND a.Deleted = 0
                AND a.FromWarehouseId IN (:warehouseIds)
            """;

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += " AND a.UpdatedDTG BETWEEN :startDate AND :endDate ";
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += " AND a.UpdatedDTG >= :startDate ";
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += " AND a.UpdatedDTG <= :endDate ";
            params.put("endDate", endDate);
        }

        sql += """
            GROUP BY 
                b.CommodityNameL2,
                b.CommodityCodeL2,
                a.FromWarehouseId
            """;

        sql += """
                 UNION ALL
                SELECT
                                      CommondityName52 AS commodityNameL2,
                                      CommondityCode52 AS commodityCodeL2,
                                      FromWarehouseId AS wareHouseID,
                                      SUM(ROUND(Ratio, 0)) AS slDCDiBiHold
                FROM (
                SELECT
                                      c.CommondityName52 ,
                                      c.CommondityCode52 ,
                                      a.FromWarehouseId ,
                                      a.code,
                                      SUM(ISNULL(c.Ratio,0)) AS Ratio
                                 FROM Card.wh_DCTransferOrders a
                                 JOIN Card.wh_DCTransferDetails b 
                                     ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
                                JOIN Card.wh_DcTransferDetailsPublication c 
                                ON c.DCTransferDetailsId = b.DCTransferDetailsId AND c.Deleted = 0
                         WHERE a.Status NOT IN (:statusHold)
                             AND a.Deleted = 0
                             AND a.FromWarehouseId IN (:warehouseIds)
                         """;

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += " AND a.UpdatedDTG BETWEEN :startDate AND :endDate ";
        } else if (Strings.isNotBlank(startDate)) {
            sql += " AND a.UpdatedDTG >= :startDate ";
        } else if (Strings.isNotBlank(endDate)) {
            sql += " AND a.UpdatedDTG <= :endDate ";
        }

        sql += """
                GROUP BY
                    c.CommondityName52,
                    c.CommondityCode52,
                    a.FromWarehouseId,
                    a.Code) total
                    GROUP BY
                    total.CommondityName52,
                    total.CommondityCode52,
                    total.FromWarehouseId
                """;

        return getList(sql, params, InventoryReportResponse.class);
    }

    @Override
    public List<InventoryReportResponse> getDataInventoryReportSLXDTLChuaDongHoSo(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("warehouseIds", warehouseIds);
        params.put("statusHold", GlobalConstant.STATUS_HOLD_INVENTORY);

        String sql = """
        SELECT 
            b.CommodityNameL2 AS commodityNameL2,
            b.CommodityCodeL2 AS commodityCodeL2,
            b.WarehouseID AS wareHouseID,
            SUM(ISNULL(b.TotalUsedQuantity,0) + ISNULL(b.DisposalQuantity,0)) AS slXuatDungThanhLyBiHold
        FROM Card.wh_DisposalUsageOrders a
        JOIN Card.wh_DisposalUsageDetails b 
            ON a.code = b.code AND b.Deleted = 0
        WHERE a.Status NOT IN (:statusHold)
          AND a.Deleted = 0
          AND a.SaveDraft = 0
          AND b.WarehouseID IN (:warehouseIds)
        """;

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += " AND a.UpdatedDTG BETWEEN :startDate AND :endDate ";
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += " AND a.UpdatedDTG >= :startDate ";
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += " AND a.UpdatedDTG <= :endDate ";
            params.put("endDate", endDate);
        }

        sql += """
        GROUP BY 
            b.CommodityNameL2, 
            b.CommodityCodeL2, 
            b.WarehouseID
        """;

        sql += """
            UNION ALL
            SELECT
                b.CommodityNameL2 AS commodityNameL2,
                b.CommodityCodeL2 AS commodityCodeL2,
                b.WarehouseID AS wareHouseID,
                SUM(ISNULL(b.totalPublications,0) + ISNULL(b.QuantityUsed,0)) AS slXuatDungThanhLyBiHold
            FROM Card.wh_DisposalUsageOrders a
            JOIN Card.wh_PublicationDetails b
                ON a.code = b.code AND b.Deleted = 0
            WHERE a.Status NOT IN (:statusHold)
              AND a.Deleted = 0
              AND a.SaveDraft = 0
              AND b.WarehouseID IN (:warehouseIds)
                """;

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += " AND a.UpdatedDTG BETWEEN :startDate AND :endDate ";
        } else if (Strings.isNotBlank(startDate)) {
            sql += " AND a.UpdatedDTG >= :startDate ";
        } else if (Strings.isNotBlank(endDate)) {
            sql += " AND a.UpdatedDTG <= :endDate ";
        }

        sql += """
        GROUP BY
            b.CommodityNameL2,
            b.CommodityCodeL2,
            b.WarehouseID
        """;

        return getList(sql, params, InventoryReportResponse.class);
    }

    @Override
    public List<InventoryReportResponse> getDataInventoryReportAnPhamXuatDungTuDieuChuyen(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("warehouseIds", warehouseIds);

        String sql = """
                SELECT
                    c.CommondityName52 AS commodityNameL2,
                    c.CommondityCode52 AS commodityCodeL2,
                    b.WarehouseID AS wareHouseID,
                    SUM(ISNULL(c.Ratio,0)) AS slAnPhamXuatDungTuDC
                FROM Card.wh_DisposalUsageOrders a
                JOIN Card.wh_DisposalUsageDetails b ON a.code = b.code AND b.Deleted = 0
                JOIN Card.wh_DcTransferDetailsPublication c 
                ON c.DCTransferDetailsId = b.DCTransferDetailsId AND c.Deleted = 0
                WHERE a.Status = 12
                  AND a.Deleted = 0
                  AND a.SaveDraft = 0
                  AND b.WarehouseID IN (:warehouseIds)
                """;

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += " AND a.UpdatedDTG BETWEEN :startDate AND :endDate ";
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += " AND a.UpdatedDTG >= :startDate ";
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += " AND a.UpdatedDTG <= :endDate ";
            params.put("endDate", endDate);
        }

        sql += """
        GROUP BY 
            c.CommondityName52, 
            c.CommondityCode52, 
            b.WarehouseID
        """;

        return getList(sql, params, InventoryReportResponse.class);
    }

    @Override
    public List<InventoryReportResponse> getDataInventoryReportAnPhamXuatDungTuDieuChuyenChuaDongHoSo(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("warehouseIds", warehouseIds);
        params.put("statusHold", GlobalConstant.STATUS_HOLD_INVENTORY);

        String sql = """
                SELECT
                    c.CommondityName52 AS commodityNameL2,
                    c.CommondityCode52 AS commodityCodeL2,
                    b.WarehouseID AS wareHouseID,
                    SUM(ISNULL(c.Ratio,0)) AS slAnPhamXuatDungTuDCBiHold
                FROM Card.wh_DisposalUsageOrders a
                JOIN Card.wh_DisposalUsageDetails b ON a.code = b.code AND b.Deleted = 0
                JOIN Card.wh_DcTransferDetailsPublication c 
                ON c.DCTransferDetailsId = b.DCTransferDetailsId AND c.Deleted = 0
                WHERE a.Status NOT IN (:statusHold)
                  AND a.Deleted = 0
                  AND a.SaveDraft = 0
                  AND b.WarehouseID IN (:warehouseIds)
                """;

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += " AND a.UpdatedDTG BETWEEN :startDate AND :endDate ";
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += " AND a.UpdatedDTG >= :startDate ";
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += " AND a.UpdatedDTG <= :endDate ";
            params.put("endDate", endDate);
        }

        sql += """
        GROUP BY 
            c.CommondityName52, 
            c.CommondityCode52, 
            b.WarehouseID
        """;

        return getList(sql, params, InventoryReportResponse.class);
    }

    @Override
    public List<DCSupplierResponse> getListNccTheoKho(Integer warehouseId, String transferBase) {
        if (Objects.nonNull(warehouseId)) {
            Map<String, Object> params = new HashMap<>();
            StringBuilder sql = new StringBuilder();
            sql.append("    SELECT \n" +
                    "   wGRND.SupplierID as supplierID\n" +
                    "   , wGRND.SupplierName as supplierName\n" +
                    "   FROM card.wh_Inventory wI \n" +
                    "   JOIN card.wh_GoodsReceiptNoteDetail wGRND \n" +
                    "   ON wGRND.GoodsReceiptNoteDetailID = wI.GoodsReceiptNoteDetailID \n" +
                    "   Where wI.wareHouseID = :warehouseId \n");
            if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(transferBase)) {
                sql.append("   AND wI.TransferBaseError IS NOT NULL \n");
            }
            sql.append("   and wI.Deleted = 0 and wI.active = 1 \n" +
                    "   GROUP BY wGRND.SupplierID, wGRND.SupplierName");
            params.put("warehouseId", warehouseId);
            return getList(sql.toString(), params, DCSupplierResponse.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<DCInventoryBySupplierResponse> getListHangHoaTheoNccVaKho(Integer warehouseId, List<Integer> supplierID,
                                                                          String transferBase) {
        if (Objects.nonNull(warehouseId) && CollectionUtils.isNotEmpty(supplierID)) {
            Map<String, Object> params = new HashMap<>();
            StringBuilder sql = new StringBuilder();
            sql.append("    SELECT \n" +
                    "       wGRND.SupplierID as supplierID \n" +
                    "       , wGRND.SupplierName as supplierName \n" +
                    "       , wI.CommodityCodeL2 as commodityCodeL2 \n" +
                    "       , wI.CommodityNameL2 as commodityNameL2 \n" +
                    "       , wCTC.NameCardPortal as nameCardPortal \n");
            if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(transferBase)) {
                sql.append("   ,wI.TransferBaseError as TransferBaseError \n");
            }
            sql.append("       , SUM(ISNULL(wI.Quantity,0)-ISNULL(wI.exportquantity,0)) as totalRemainQuantity \n" +
                    "       FROM card.wh_Inventory wI \n" +
                    "       JOIN card.wh_GoodsReceiptNoteDetail wGRND ON wGRND.GoodsReceiptNoteDetailID = wI.GoodsReceiptNoteDetailID \n" +
                    "       LEFT JOIN card.wh_CommodityTypeCategory wCTC ON wI.CommodityCodeL2 = wCTC.Code" +
                    "       Where wI.Deleted = 0 and wI.active = 1 and wGRND.SupplierID IS NOT NULL \n" +
                    "       AND (ISNULL(wI.Quantity,0)-ISNULL(wI.exportquantity,0)) > 0 \n" +
                    "       AND wI.wareHouseID = :warehouseId and wGRND.SupplierID IN (:supplierID) \n");
            if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(transferBase)) {
                sql.append("   AND wI.TransferBaseError IS NOT NULL \n");
            }
            sql.append("       GROUP BY wGRND.SupplierID, wGRND.SupplierName, \n" +
                    "       wI.CommodityCodeL2, wI.CommodityNameL2, wCTC.NameCardPortal");
            if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(transferBase)) {
                sql.append("   ,wI.TransferBaseError \n");
            }
            params.put("warehouseId", warehouseId);
            params.put("supplierID", supplierID);
            return getList(sql.toString(), params, DCInventoryBySupplierResponse.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<DisposalUsageDetailMapPublicationDto> getDisposalUsageDetailMapPublicationDtoForDetails(String printLocation,
                                                                                                        Integer wareHouseID,
                                                                                                        String commodityCode) {
        if (Objects.nonNull(wareHouseID) && Strings.isNotBlank(printLocation)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "  SELECT \n" +
                    "   null as detailId, \n" +
                    "   b.CommodityCode as codeThe, \n" +
                    "   null as tenThe, \n" +
                    "   b.PrintLocation as noiIn, \n" +
                    "   c.WarehouseID as idKho, \n" +
                    "   null as slXuat, \n" +
                    "   b.CommondityConfigCode as commodityConfigCode, \n" +
                    "   b.CommodityCode52 as codeAnPham, \n" +
                    "   b.Ratio as tyLe, \n" +
                    "   c.inventoryId as idAnPham, \n" +
                    "   c.CommodityNameL2 as tenAnPham, \n" +
                    "   c.CreatedDTG as ngayTao, \n" +
                    "   c.Quantity as sLAnPhamNhapKho, \n" +
                    "   c.exportquantity as sLAnPhamDaXuat, \n" +
                    "   ROW_NUMBER() OVER ( \n" +
                    "               PARTITION BY b.CommondityConfigCode, c.inventoryId \n" +
                    "               ORDER BY c.CreatedDTG ASC \n" +
                    "           ) AS rn \n" +
                    "   FROM card.wh_CommodityConfigDetail b \n" +
                    "   JOIN card.wh_Inventory c ON b.CommodityCode52 = c.CommodityCodeL2 and c.Deleted = 0 \n" +
                    "   WHERE \n" +
                    "   b.PrintLocation = :printLocation and c.wareHouseID = :wareHouseID \n" +
                    "   and b.CommodityCode = :commodityCode";
            params.put("printLocation", printLocation);
            params.put("wareHouseID", wareHouseID);
            params.put("commodityCode", commodityCode);
            return getList(sql, params, DisposalUsageDetailMapPublicationDto.class);
        }
        return new ArrayList<>();
    }


    // ========== BÁO CÁO THÁNG - REPORT MONTH ==========

    /**
     * Lấy dữ liệu chính cho báo cáo tháng
     * Query danh sách hàng hóa cấp 2 (Level = 3) từ bảng wh_CommodityTypeCategory
     * Join với wh_Common để lấy tên Loại SP (CardGroup) và Tổ chức phát hành (CardIssuer)
     * Join với wh_CommodityTypeCategory parent để lấy thông tin nhóm HHDV cấp 1
     */
    @Override
    public List<ReportMonthResponse> getDataReportMonth(
            List<Integer> warehouseIds,
            String cardGroup,
            String cardIssuer,
            List<String> codeL2,
            List<Integer> parentID,
            List<String> codeL1,
            String nameL1,
            String nameL2
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
            SELECT 
                wC1.CommonName AS cardGroup,
                wC2.CommonName AS cardIssuer,
                cat.Name AS commodityNameL2,
                cat.Code AS commodityCodeL2,
                cat.NameCardPortal AS nameCardPortal,
                cat.ParentID AS parentID,
                wH.WarehouseID AS wareHouseID,
                wH.Name AS wareHouseName
            FROM card.wh_CommodityTypeCategory cat
            LEFT JOIN card.wh_Common_Card wC1 
                ON cat.CardGroup = wC1.CommonCode
            LEFT JOIN card.wh_Common_Card wC2 
                ON cat.CardIssuer = wC2.CommonCode
            LEFT JOIN card.wh_CommodityTypeCategory catL1 
                ON cat.ParentID = catL1.CommodityTypeCategoryID
                AND catL1.Deleted = 0
            LEFT JOIN card.wh_Warehouse wH 
                ON wH.WarehouseID IN (:warehouseIds)
            WHERE cat.Deleted = 0 
                AND cat.Level = 3
                AND wH.WarehouseID IN (:warehouseIds)
                AND (:cardGroup IS NULL OR cat.CardGroup = :cardGroup)
            """;

        params.put("warehouseIds", warehouseIds);
        params.put("cardGroup", cardGroup);

        // Tiêu chí 5: TCPH tìm kiếm gần đúng (LIKE)
        if (Strings.isNotBlank(cardIssuer)) {
            sql += """
                AND wC2.CommonCode LIKE :cardIssuer
                """;
            params.put("cardIssuer", "%" + cardIssuer + "%");
        } else {
            sql += """
                AND (:cardIssuer IS NULL OR cat.CardIssuer IS NULL OR cat.CardIssuer = :cardIssuer)
                """;
            params.put("cardIssuer", cardIssuer);
        }


        if (Strings.isNotBlank(nameL2)) {
            sql += """
                AND cat.Name LIKE :nameL2
                """;
            params.put("nameL2", "%" + nameL2 + "%");
        }


        if (CollectionUtils.isNotEmpty(codeL1)) {
            sql += """
                AND catL1.Code IN (:codeL1)
                """;
            params.put("codeL1", codeL1);
        }


        if (Strings.isNotBlank(nameL1)) {
            sql += """
                AND catL1.Name LIKE :nameL1
                """;
            params.put("nameL1", "%" + nameL1 + "%");
        }

        if (CollectionUtils.isNotEmpty(codeL2)) {
            sql += """
                AND cat.Code IN (:codeL2)
                """;
            params.put("codeL2", codeL2);
        }

        if (CollectionUtils.isNotEmpty(parentID)) {
            sql += """
                AND cat.ParentID IN (:parentID)
                """;
            params.put("parentID", parentID);
        }

        sql += """
            GROUP BY 
                wC1.CommonName,
                wC2.CommonName,
                cat.Name,
                cat.Code,
                cat.NameCardPortal,
                cat.ParentID,
                wH.WarehouseID,
                wH.Name
            ORDER BY cat.Name
            """;

        return getList(sql, params, ReportMonthResponse.class);
    }

    /**
     * Lấy số lượng tồn kho hiện tại theo hàng hóa và kho
     * Query từ bảng wh_Inventory, tính tổng (Quantity - exportquantity) > 0
     * Dùng để tính SL dư đầu kỳ
     */
    @Override
    public List<ReportMonthResponse> getDataReportMonthSLTonKhoHienTai(
            List<Integer> warehouseIds

    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("warehouseIds", warehouseIds);


        String sql = """
        SELECT 
            wI.CommodityCodeL2 AS commodityCodeL2,
            wI.CommodityNameL2 AS commodityNameL2,
            wI.WareHouseID AS wareHouseID,
            SUM(wI.Quantity - wI.exportquantity) AS slTonKhoHienTai
        FROM Card.wh_Inventory wI
        WHERE wI.Deleted = 0
          AND wI.Active = 1
          AND wI.WareHouseID IN (:warehouseIds)        
        GROUP BY 
            wI.CommodityNameL2,
            wI.CommodityCodeL2,
            wI.WareHouseID
    """;

        return getList(sql, params, ReportMonthResponse.class);
    }


    /**
     * Lấy số lượng nhập kho trong khoảng thời gian
     * Query từ bảng wh_GoodsReceiptNote (Status = 12 - đã đóng hồ sơ)
     * Join với wh_GoodsReceiptNoteDetail và wh_Inventory để lấy QuantityReceived
     * Dùng cho: Nhập trong kỳ (2) và tính SL dư đầu kỳ (1)
     */
    @Override
    public List<ReportMonthResponse> getDataReportMonthSLNhapKho(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("warehouseIds", warehouseIds);

        String sql = """
        SELECT 
            c.CommodityCodeL2 AS commodityCodeL2,
            c.CommodityNameL2 AS commodityNameL2,
            c.WareHouseID as wareHouseID,
            SUM(b.QuantityReceived) AS slNhapKhoTuNgayDenHienTai
        FROM card.wh_GoodsReceiptNote a
        JOIN card.wh_GoodsReceiptNoteDetail b 
            ON a.GoodsReceiptNoteID = b.GoodsReceiptNoteID AND b.Deleted = 0
        JOIN card.wh_Inventory c 
            ON b.GoodsReceiptNoteDetailID = c.GoodsReceiptNoteDetailID
        WHERE a.Status = 12
          AND a.Deleted = 0
          AND c.InputCode LIKE 'NK%'
          AND c.WareHouseID IN (:warehouseIds)
        """;


        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG BETWEEN :startDate AND :endDate
        """;
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += " AND a.UpdatedDTG >= :startDate ";
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += " AND a.UpdatedDTG <= :endDate ";
            params.put("endDate", endDate);
        }


        sql += """
        GROUP BY 
            c.wareHouseID,
            c.CommodityCodeL2,
            c.CommodityNameL2
        ORDER BY 
            c.CommodityNameL2
    """;

        return getList(sql, params, ReportMonthResponse.class);
    }



    /**
     * Lấy số lượng tái nhập trong khoảng thời gian
     * Query từ bảng wh_ReturnReceipt (Status = 12 - đã đóng hồ sơ)
     * Join với wh_ReturnReceiptDetail và wh_CommodityTypeCategory để lấy QuantityReturn
     * Dùng để tính SL dư đầu kỳ (1)
     */
    @Override
    public List<ReportMonthResponse> getDataReportMonthSLTaiNhap(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
            SELECT 
                c.Code AS commodityCodeL2,
                c.Name AS commodityNameL2,
                d.WarehouseID AS warehouseId,
                SUM(b.QuantityReturn) AS slTaiNhapTuNgayDenHienTai
            FROM Card.wh_ReturnReceipt a
            JOIN Card.wh_ReturnReceiptDetail b 
                ON a.ReturnReceiptID = b.ReturnReceiptID AND b.Deleted = 0
            JOIN Card.wh_CommodityTypeCategory c 
                ON c.CommodityTypeCategoryID = b.CommodityTypeCategoryID
            JOIN Card.wh_Warehouse d 
                ON d.GLCode = b.GLCode
            WHERE a.Status = 12
                AND a.Deleted = 0
                AND d.WarehouseID IN (:warehouseIds)
            """;

        params.put("warehouseIds", warehouseIds);

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
                AND a.UpdatedDTG BETWEEN :startDate AND :endDate
                """;
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
                AND a.UpdatedDTG >= :startDate
                """;
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
                AND a.UpdatedDTG <= :endDate
                """;
            params.put("endDate", endDate);
        }

        sql += """
            GROUP BY 
                c.Code,
                c.Name, 
                d.WarehouseID
            """;

        return getList(sql, params, ReportMonthResponse.class);
    }

    /**
     * Lấy số lượng điều chuyển đến trong khoảng thời gian
     * Query từ bảng wh_DCTransferOrders (Status = 12 - đã đóng hồ sơ)
     * Join với wh_DCTransferDetails để lấy DCQuantityTransfer
     * Lọc theo ToWarehouseId (kho nhận)
     * Dùng để tính SL dư đầu kỳ (1)
     */
    @Override
    public List<ReportMonthResponse> getDataReportMonthSLDCDen(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        StringBuilder sql = new StringBuilder("""
        SELECT 
            b.CommodityNameL2 AS commodityNameL2,
            b.CommodityCodeL2 AS commodityCodeL2,
            b.ToWarehouseId AS warehouseId,
            SUM(b.DCQuantityTransfer) AS slDCDenTuNgayDenHienTai
        FROM Card.wh_DCTransferOrders a
        JOIN Card.wh_DCTransferDetails b 
            ON a.DCTransferOrderID = b.DCTransferOrderID
        WHERE a.Status = 12
          AND a.Deleted = 0
          AND b.Deleted = 0
          AND b.ToWarehouseId IN (:warehouseIds)
        """);

        params.put("warehouseIds", warehouseIds);

        boolean hasStart = Strings.isNotBlank(startDate);
        boolean hasEnd   = Strings.isNotBlank(endDate);

        if (hasStart && hasEnd) {
            sql.append(" AND a.UpdatedDTG BETWEEN :startDate AND :endDate ");
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (hasStart) {
            sql.append(" AND a.UpdatedDTG >= :startDate ");
            params.put("startDate", startDate);
        } else if (hasEnd) {
            sql.append(" AND a.UpdatedDTG <= :endDate ");
            params.put("endDate", endDate);
        }

        sql.append("""
        GROUP BY 
            b.CommodityNameL2,
            b.CommodityCodeL2,
            b.ToWarehouseId
        """);
        sql.append("""
            UNION ALL
                SELECT
                    CommondityName52 AS commodityNameL2,
                    CommondityCode52 AS commodityCodeL2,
                    ToWarehouseId AS warehouseId,
                    SUM(ROUND(Ratio, 0)) AS slDCDenTuNgayDenHienTai
                FROM (
                    SELECT
                        c.CommondityName52 ,
                        c.CommondityCode52,
                        b.ToWarehouseId ,
                        a.code,
                        SUM(ISNULL(c.Ratio,0)) AS Ratio
                    FROM Card.wh_DCTransferOrders a
                    JOIN Card.wh_DCTransferDetails b ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
                    JOIN Card.wh_DcTransferDetailsPublication c ON c.DCTransferDetailsId = b.DCTransferDetailsId AND c.Deleted = 0
                WHERE a.Status = 12
                  AND a.Deleted = 0
                  AND b.ToWarehouseId IN (:warehouseIds)
                """);
        if (hasStart && hasEnd) {
            sql.append(" AND a.UpdatedDTG BETWEEN :startDate AND :endDate ");
        } else if (hasStart) {
            sql.append(" AND a.UpdatedDTG >= :startDate ");
        } else if (hasEnd) {
            sql.append(" AND a.UpdatedDTG <= :endDate ");
        }

        sql.append("""
        GROUP BY 
            c.CommondityName52,
            c.CommondityCode52,
            b.ToWarehouseId,
            a.code
            ) total
            GROUP BY
            CommondityName52,
            CommondityCode52,
            ToWarehouseId
        """);

        return getList(sql.toString(), params, ReportMonthResponse.class);
    }



    /**
     * Lấy số lượng xuất dùng/thanh lý trong khoảng thời gian
     * Query từ bảng wh_DisposalUsageOrders (Status = 12 - đã đóng hồ sơ)
     * Join với wh_DisposalUsageDetails để lấy Quantity
     * Dùng để tính SL dư đầu kỳ (1)
     */
    @Override
    public List<ReportMonthResponse> getDataReportMonthSLXuatDungThanhLy(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
        SELECT 
            b.CommodityNameL2 AS commodityNameL2,
            b.CommodityCodeL2 AS commodityCodeL2,
            b.WarehouseID AS warehouseId,
            SUM(ISNULL(b.TotalUsedQuantity,0) + ISNULL(b.DisposalQuantity,0)) AS slXuatDungThanhLyTuNgayDenHienTai
        FROM Card.wh_DisposalUsageOrders a
        JOIN Card.wh_DisposalUsageDetails b 
            ON a.code = b.code AND b.Deleted = 0
        WHERE a.Status = 12
          AND a.Deleted = 0
          AND a.SaveDraft = 0
          AND b.WarehouseID IN (:warehouseIds)
        """;

        params.put("warehouseIds", warehouseIds);

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            """;
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
            AND a.UpdatedDTG >= :startDate
            """;
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG <= :endDate
            """;
            params.put("endDate", endDate);
        }

        sql += """
        GROUP BY 
            b.CommodityNameL2, 
            b.CommodityCodeL2, 
            b.WarehouseID
        """;
        sql += """
            UNION ALL
            SELECT
                b.CommodityNameL2 AS commodityNameL2,
                b.CommodityCodeL2 AS commodityCodeL2,
                b.WarehouseID AS warehouseId,
                SUM(ISNULL(b.totalPublications,0) + ISNULL(b.QuantityUsed,0)) AS slXuatDungThanhLyTuNgayDenHienTai
            FROM Card.wh_DisposalUsageOrders a
            JOIN Card.wh_PublicationDetails b
                ON a.code = b.code AND b.Deleted = 0
            WHERE a.Status = 12
              AND a.Deleted = 0
              AND a.SaveDraft = 0
              AND b.WarehouseID IN (:warehouseIds)
                """;
        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            """;
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
            AND a.UpdatedDTG >= :startDate
            """;
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG <= :endDate
            """;
        }
        sql += """
        GROUP BY 
            b.CommodityNameL2, 
            b.CommodityCodeL2, 
            b.WarehouseID
        """
        ;

        return getList(sql, params, ReportMonthResponse.class);
    }

    /**
     * Lấy số lượng điều chuyển đi trong khoảng thời gian
     * Query từ bảng wh_DCTransferOrders (Status = 12 - đã đóng hồ sơ)
     * Join với wh_DCTransferDetails để lấy DCQuantityTransfer
     * Lọc theo FromWarehouseId (kho xuất)
     * Dùng để tính SL dư đầu kỳ (1)
     */
    @Override
    public List<ReportMonthResponse> getDataReportMonthSLDCDi(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
            SELECT 
                b.CommodityNameL2 AS commodityNameL2,
                b.CommodityCodeL2 AS commodityCodeL2,
                a.FromWarehouseId AS warehouseId,
                SUM(b.DCQuantityTransfer) AS slDCDiTuNgayDenHienTai
            FROM Card.wh_DCTransferOrders a
            JOIN Card.wh_DCTransferDetails b 
                ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
            WHERE a.Status = 12
                AND a.Deleted = 0
                AND a.FromWarehouseId IN (:warehouseIds)
            """;

        params.put("warehouseIds", warehouseIds);

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
                AND a.UpdatedDTG BETWEEN :startDate AND :endDate
                """;
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
                AND a.UpdatedDTG >= :startDate
                """;
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
                AND a.UpdatedDTG <= :endDate
                """;
            params.put("endDate", endDate);
        }

        sql += """
            GROUP BY 
                b.CommodityNameL2,
                b.CommodityCodeL2,
                a.FromWarehouseId
            """;
        sql += ("""
                UNION ALL
                    SELECT
                          CommondityName52 AS commodityNameL2,
                          CommondityCode52 AS commodityCodeL2,
                          FromWarehouseId AS warehouseId,
                          SUM(ROUND(Ratio, 0)) AS slDCDiTuNgayDenHienTai
                      FROM (
                        SELECT
                                c.CommondityName52,\s
                                c.CommondityCode52,
                                a.FromWarehouseId,\s
                                a.Code,
                                SUM(ISNULL(c.Ratio,0)) AS Ratio
                            FROM Card.wh_DCTransferOrders a
                            JOIN Card.wh_DCTransferDetails b ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
                            JOIN Card.wh_DcTransferDetailsPublication c ON c.DCTransferDetailsId = b.DCTransferDetailsId AND c.Deleted = 0
                    WHERE a.Status = 12
                      AND a.Deleted = 0
                      AND a.FromWarehouseId IN (:warehouseIds)
                    """);
        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
                AND a.UpdatedDTG BETWEEN :startDate AND :endDate
                """;
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
                AND a.UpdatedDTG >= :startDate
                """;
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
                AND a.UpdatedDTG <= :endDate
                """;
        }
        sql += ("""
                GROUP BY
                    c.CommondityName52,
                    c.CommondityCode52,
                    a.FromWarehouseId,
                    a.Code) total
                    GROUP BY
                    total.CommondityName52,
                    total.CommondityCode52,
                    total.FromWarehouseId
                """);

        return getList(sql, params, ReportMonthResponse.class);
    }

    /**
     * Lấy số lượng IN APP (In tại HO nhưng không phải collector)
     * Query từ bảng wh_TransferOrders (Status = 12 - đã đóng hồ sơ)
     * Join với wh_TransferDetails để lấy QuantityTransfer
     * Điều kiện: CreatedFullName <> 'collector', Location = 'In HO', TransferType = 'CM001.001'
     * Lọc theo thời gian Input (CreatedDTG) - thời gian tạo lệnh điều chuyển
     * Dùng cho cột 9: IN APP
     */
    @Override
    public List<ReportMonthResponse> getDataReportMonthInApp(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
        SELECT 
            b.CommodityCodeL2   AS commodityCodeL2,
            b.CommodityNameL2   AS commodityNameL2,
            SUM(b.DCQuantityTransfer) AS inApp
        FROM card.wh_DCTransferOrders a
        JOIN card.wh_DCTransferDetails b
            ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
        JOIN card.wh_InventoryTags c
            ON b.Tag = c.Tag
        WHERE a.Status = 12
            AND a.Deleted = 0
            AND c.customerName NOT LIKE '%COLLECTOR%'
            AND b.Location = 'In HO'
            AND a.TransferType = 'CM001.001'
            AND a.FromWarehouseID IN (:warehouseIds)
        """;

        params.put("warehouseIds", warehouseIds);

        // Điều kiện thời gian
        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            """;
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
            AND a.UpdatedDTG >= :startDate
            """;
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG <= :endDate
            """;
            params.put("endDate", endDate);
        }

        sql += """
        GROUP BY 
            b.CommodityCodeL2,
            b.CommodityNameL2
        """;

        return getList(sql, params, ReportMonthResponse.class);
    }


    /**
     * Lấy số lượng IN LO (In tại HO với CreatedFullName = 'collector')
     * Query từ bảng wh_TransferOrders (Status = 12 - đã đóng hồ sơ)
     * Join với wh_TransferDetails để lấy QuantityTransfer
     * Điều kiện: CreatedFullName = 'collector', Location = 'In HO', TransferType = 'CM001.001'
     * Dùng cho cột 10: In LÔ
     */


    @Override
    public List<ReportMonthResponse> getDataReportMonthInLo(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
        SELECT 
            b.CommodityCodeL2   AS commodityCodeL2,
            b.CommodityNameL2   AS commodityNameL2,
            SUM(b.DCQuantityTransfer) AS inLo
        FROM card.wh_DCTransferOrders a
        JOIN card.wh_DCTransferDetails b
            ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
        JOIN card.wh_InventoryTags c
            ON b.Tag = c.Tag
        WHERE a.Status = 12
            AND a.Deleted = 0
            AND c.customerName LIKE '%COLLECTOR%'
            AND b.Location = 'In HO'
            AND a.TransferType = 'CM001.001'
            AND a.FromWarehouseID IN (:warehouseIds)
        """;

        params.put("warehouseIds", warehouseIds);

        // Điều kiện thời gian
        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            """;
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
            AND a.UpdatedDTG >= :startDate
            """;
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG <= :endDate
            """;
            params.put("endDate", endDate);
        }

        sql += """
        GROUP BY 
            b.CommodityCodeL2,
            b.CommodityNameL2
        """;

        return getList(sql, params, ReportMonthResponse.class);
    }


    /**
     * Lấy số lượng IN OUTSOURCE (In tại Outsource)
     * Query từ bảng wh_TransferOrders (Status = 12 - đã đóng hồ sơ)
     * Join với wh_TransferDetails và wh_Inventory để lấy QuantityTransfer
     * Điều kiện: Location = 'In Outsource', TransferType = 'CM001.001'
     * Dùng cho cột 11: In outsource
     */

    @Override
    public List<ReportMonthResponse> getDataReportMonthInOutsource(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
        SELECT 
            b.CommodityCodeL2   AS commodityCodeL2,
            b.CommodityNameL2   AS commodityNameL2,
            SUM(b.DCQuantityTransfer) AS inOutsource
        FROM card.wh_DCTransferOrders a
        JOIN card.wh_DCTransferDetails b
            ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
        JOIN card.wh_InventoryTags c
            ON b.Tag = c.Tag
        WHERE a.Status = 12
            AND a.Deleted = 0
            AND c.customerName NOT LIKE '%COLLECTOR%'
            AND b.Location = 'In OUTSOURCE'
            AND a.TransferType = 'CM001.001'
            AND a.FromWarehouseID IN (:warehouseIds)
        """;

        params.put("warehouseIds", warehouseIds);

        // Điều kiện thời gian
        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            """;
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
            AND a.UpdatedDTG >= :startDate
            """;
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG <= :endDate
            """;
            params.put("endDate", endDate);
        }

        sql += """
        GROUP BY 
            b.CommodityCodeL2,
            b.CommodityNameL2
        """;

        return getList(sql, params, ReportMonthResponse.class);
    }


    /**
     * Lấy số lượng xuất điều chuyển chi nhánh (điều chuyển ngoài đơn vị)
     */
    @Override
    public List<ReportMonthResponse> getDataReportMonthXuatDCCN(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
            SELECT 
                b.CommodityNameL2 AS commodityNameL2,
                b.CommodityCodeL2 AS commodityCodeL2,
                a.FromWarehouseID AS warehouseId,
                SUM(b.DCQuantityTransfer) AS xuatDieuChuyenChiNhanh
            FROM Card.wh_DCTransferOrders a
            JOIN Card.wh_DCTransferDetails b 
                ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
            WHERE a.Status = 12
                AND a.Deleted = 0
                AND a.FromWarehouseID IN (:warehouseIds)
                AND a.TransferType = 'CM001.002'
            """;

        params.put("warehouseIds", warehouseIds);

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
                AND a.UpdatedDTG BETWEEN :startDate AND :endDate
                """;
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
                AND a.UpdatedDTG >= :startDate
                """;
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
                AND a.UpdatedDTG <= :endDate
                """;
            params.put("endDate", endDate);
        }

        sql += """
            GROUP BY
                b.CommodityNameL2,
                b.CommodityCodeL2,
                a.FromWarehouseID
            """;

        return getList(sql, params, ReportMonthResponse.class);
    }



    /**
     * Lấy số lượng phôi lỗi
     */
    @Override
    public List<ReportMonthResponse> getDataReportMonthPhoiLoi(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
                    SELECT 
                        b.CommodityCodeL2   AS commodityCodeL2,
                        b.CommodityNameL2   AS commodityNameL2,
                        a.FromWarehouseID   AS wareHouseID,
                        SUM(b.DCQuantityTransfer) AS phoiLoi
                    FROM Card.wh_DCTransferOrders a
                    JOIN Card.wh_DCTransferDetails b
                        ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
                    WHERE a.Status = 12
                        AND a.Deleted = 0
                        AND b.TransferBaseError = 'CM021.001'
                        AND a.FromWarehouseID IN (:warehouseIds)
                    """;


        params.put("warehouseIds", warehouseIds);

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            """;
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
            AND a.UpdatedDTG >= :startDate
            """;
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG <= :endDate
            """;
            params.put("endDate", endDate);
        }

        sql += """
            GROUP BY 
                b.CommodityCodeL2,
                b.CommodityNameL2,
                a.FromWarehouseID
            """;


        return getList(sql, params, ReportMonthResponse.class);
    }


    /**
     * Lấy số lượng phôi in hỏng
     * Dùng cho cột 17: Phôi in hỏng
     */
    @Override
    public List<ReportMonthResponse> getDataReportMonthPhoiInHong(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
                    SELECT 
                        b.CommodityCodeL2   AS commodityCodeL2,
                        b.CommodityNameL2   AS commodityNameL2,
                        a.FromWarehouseID   AS wareHouseID,
                        SUM(b.DCQuantityTransfer) AS phoiInHong
                    FROM Card.wh_DCTransferOrders a
                    JOIN Card.wh_DCTransferDetails b
                        ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
                    WHERE a.Status = 12
                        AND a.Deleted = 0
                        AND b.TransferBaseError = 'CM021.002'
                        AND a.FromWarehouseID IN (:warehouseIds)
                    """;


        params.put("warehouseIds", warehouseIds);

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            """;
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
            AND a.UpdatedDTG >= :startDate
            """;
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG <= :endDate
            """;
            params.put("endDate", endDate);
        }

        sql += """
                GROUP BY 
                    b.CommodityCodeL2,
                    b.CommodityNameL2,
                    a.FromWarehouseID
                """;


        return getList(sql, params, ReportMonthResponse.class);
    }


    /**
     * Lấy số lượng phôi in test
     * Dùng cho cột 18: Phôi in test
     */
    @Override
    public List<ReportMonthResponse> getDataReportMonthPhoiInTest(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
            SELECT 
                b.CommodityCodeL2   AS commodityCodeL2,
                b.CommodityNameL2   AS commodityNameL2,
                a.FromWarehouseID   AS wareHouseID,
                SUM(b.DCQuantityTransfer) AS phoiInTest
            FROM Card.wh_DCTransferOrders a
            JOIN Card.wh_DCTransferDetails b
                ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
            WHERE a.Status = 12
                AND a.Deleted = 0
                AND b.TransferBaseError = 'CM021.003'
                AND a.FromWarehouseID IN (:warehouseIds)
            """;


        params.put("warehouseIds", warehouseIds);

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            """;
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
            AND a.UpdatedDTG >= :startDate
            """;
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG <= :endDate
            """;
            params.put("endDate", endDate);
        }

        sql += """
                GROUP BY 
                    b.CommodityCodeL2,
                    b.CommodityNameL2,
                    a.FromWarehouseID
                """;


        return getList(sql, params, ReportMonthResponse.class);
    }


    /**
     * Lấy số lượng điều chuyển nội bộ theo từng ngày trong tháng
     * Dùng cho các cột ngày động (cột 21+)
     * Query từ wh_DCTransferOrders, wh_DCTransferDetails với điều kiện In HO hoặc In OUTSOURCE
     */
    @Override
    public List<ReportMonthResponse> getDataReportMonthDCDenTheoNgay(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)
                || Strings.isBlank(startDate)
                || Strings.isBlank(endDate)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("warehouseIds", warehouseIds);
        params.put("startDate", startDate);
        params.put("endDate", endDate);

        String sql = """
        SELECT
            b.CommodityCodeL2              AS commodityCodeL2,
            b.CommodityNameL2              AS commodityNameL2,
            a.FromWarehouseID              AS wareHouseID,
            CAST(a.UpdatedDTG AS DATE)     AS ngay,
            SUM(b.DCQuantityTransfer)      AS soLuongDC
        FROM card.wh_DCTransferOrders a
        JOIN card.wh_DCTransferDetails b
            ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
        WHERE a.Status = 12
          AND a.Deleted = 0
          AND (b.Location = 'In HO' OR b.Location = 'In OUTSOURCE')
          AND a.TransferType = 'CM001.001'
          AND a.FromWarehouseID IN (:warehouseIds)
          AND a.UpdatedDTG >= :startDate
          AND a.UpdatedDTG <= :endDate
        GROUP BY
            b.CommodityCodeL2,
            b.CommodityNameL2,
            a.FromWarehouseID,
            CAST(a.UpdatedDTG AS DATE)
        """;

        return getList(sql, params, ReportMonthResponse.class);
    }

    /**
     * Lấy số lượng ấn phẩm đi kèm (mã 52*) theo từng ngày trong tháng
     * Dùng để fill dữ liệu cho các dòng hàng hóa mã bắt đầu 52 trong báo cáo tháng
     */
    @Override
    public List<ReportMonth52Response> getDataReportMonthAnPhamTheoNgay(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)
                || Strings.isBlank(startDate)
                || Strings.isBlank(endDate)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("warehouseIds", warehouseIds);
        params.put("startDate", startDate);
        params.put("endDate", endDate);

        String sql = """
                SELECT 
                    a.Code                      AS code,
                    c.CommondityCode52          AS commondityCode52,
                    c.CommondityName52          AS commondityName52,
                    c.Ratio                     AS ratio,
                    c.Price                     AS price,
                    CAST(a.UpdatedDTG AS DATE)  AS ngay,
                    a.FromWarehouseID           AS wareHouseID,
                    COUNT(c.ToIdPublication)    AS soLuongThe,
                    COUNT(c.CommondityCode52)   AS sldikemchuaNhnTyLe,
                    COUNT(c.CommondityCode52) * c.Ratio AS slAnPhamDiKem,
                    SUM(ISNULL(c.Ratio,0))                AS slAnPhamDiKem2
                FROM card.wh_DCTransferOrders a
                JOIN card.wh_DCTransferDetails b
                    ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
                JOIN card.wh_DcTransferDetailsPublication c 
                    ON b.DCTransferDetailsID = c.DCTransferDetailsId AND c.Deleted = 0
                WHERE a.Code LIKE 'DN%%'
                  AND a.Deleted = 0
                  AND a.FromWarehouseID IN (:warehouseIds)
                  AND a.UpdatedDTG >= :startDate
                  AND a.UpdatedDTG <= :endDate
                GROUP BY 
                    a.Code, 
                    c.CommondityCode52,
                    c.CommondityName52, 
                    c.Ratio, 
                    c.Price,
                    CAST(a.UpdatedDTG AS DATE),
                    a.FromWarehouseID
                ORDER BY CAST(a.UpdatedDTG AS DATE), a.Code
                """;

        return getList(sql, params, ReportMonth52Response.class);
    }


    /**
     * Lấy số lượng phôi lỗi hỏng theo từng ngày trong tháng
     */
    @Override
    public List<ReportMonthResponse> getDataReportMonthPhoiLoiHongTheoNgay(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)
                || Strings.isBlank(startDate)
                || Strings.isBlank(endDate)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("warehouseIds", warehouseIds);
        params.put("startDate", startDate);
        params.put("endDate", endDate);

        String sql = """
                        SELECT
                            CAST(a.UpdatedDTG AS DATE)     AS ngay,
                            a.FromWarehouseID              AS wareHouseID,
                            b.CommodityCodeL2              AS commodityCodeL2,
                            b.CommodityNameL2              AS commodityNameL2,
                            SUM(b.DCQuantityTransfer)      AS soLuongPhoiTheoNgay
                        FROM Card.wh_DCTransferOrders a
                        JOIN Card.wh_DCTransferDetails b
                            ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
                        JOIN Card.wh_InventoryTags c
                            ON b.Tag = c.Tag
                        WHERE a.Status = 12
                          AND a.Deleted = 0
                          AND b.Location IN ('In HO', 'In OUTSOURCE')
                          AND a.TransferType = 'CM001.001'
                          AND a.FromWarehouseID IN (:warehouseIds)
                          AND a.UpdatedDTG >= :startDate
                          AND a.UpdatedDTG <  DATEADD(DAY, 1, :startDate)
                        GROUP BY
                            CAST(a.UpdatedDTG AS DATE),
                            a.FromWarehouseID,
                            b.CommodityCodeL2,
                            b.CommodityNameL2
        """;

        return getList(sql, params, ReportMonthResponse.class);
    }



    /**
     * Lấy số lượng và thành tiền nhập kho trong khoảng thời gian
     */
    @Override
    public List<InventoryQtyAmountAgg> getDataInventoryInOutStockNhapKho(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
        SELECT
            c.CommodityCodeL2 AS commodityCodeL2,
            SUM(ISNULL(b.QuantityReceived,0)) AS quantity,
            SUM(ISNULL(b.TotalAmount,0))      AS amount
        FROM card.wh_GoodsReceiptNote a
        JOIN card.wh_GoodsReceiptNoteDetail b
            ON a.GoodsReceiptNoteID = b.GoodsReceiptNoteID AND b.Deleted = 0
        JOIN Card.wh_Inventory c
            ON b.GoodsReceiptNoteDetailID = c.GoodsReceiptNoteDetailID
        WHERE a.Status = 12
            AND a.Deleted = 0
            AND c.InputCode LIKE 'NK%'
            AND c.WarehouseID IN (:warehouseIds)
            AND a.UpdatedDTG BETWEEN :startDate AND :endDate
        GROUP BY c.CommodityCodeL2
        """;

        params.put("warehouseIds", warehouseIds);
        params.put("startDate", startDate);
        params.put("endDate", endDate);

        return getList(sql, params, InventoryQtyAmountAgg.class);
    }


    /**
     * Lấy số lượng và thành tiền tái nhập trong khoảng thời gian
     * Query từ bảng wh_ReturnReceipt (Status = 12 - đã đóng hồ sơ)
     * Join với wh_ReturnReceiptDetail và wh_CommodityTypeCategory để lấy quantityReturn và Price
     */
    @Override
    public List<InventoryQtyAmountAgg> getDataInventoryInOutStockTaiNhap(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        // Lấy số lượng và thành tiền tái nhập theo mã HHDV cấp 2 (group theo code)
        String sql = """
            SELECT
                c.Code AS commodityCodeL2,
                SUM(ISNULL(b.QuantityReturn, 0)) AS quantity,
                -- Giữ nguyên logic cũ đang lấy thành tiền: SUM(Price)
                SUM(ISNULL(b.Price, 0))          AS amount
            FROM Card.wh_ReturnReceipt a
            JOIN Card.wh_ReturnReceiptDetail b
                ON a.ReturnReceiptID = b.ReturnReceiptID AND b.Deleted = 0
            JOIN Card.wh_CommodityTypeCategory c
                ON c.CommodityTypeCategoryID = b.CommodityTypeCategoryID
            JOIN Card.wh_Warehouse d
                ON d.GLCode = b.GLCode
            WHERE a.Status = 12
                AND a.Deleted = 0
                AND a.UpdatedDTG BETWEEN :startDate AND :endDate
                AND d.WarehouseID IN (:warehouseIds)
            GROUP BY c.Code
            """;

        params.put("warehouseIds", warehouseIds);
        params.put("startDate", startDate);
        params.put("endDate", endDate);

        return getList(sql, params, InventoryQtyAmountAgg.class);
    }

    /**
     * Lấy số lượng và thành tiền xuất kho (dùng/thanh lý) trong khoảng thời gian
     * Query từ bảng wh_DisposalUsageOrders (Status = 12 - đã đóng hồ sơ)
     * Join với wh_DisposalUsageDetails để lấy Quantity và TotalAmount
     */
    @Override
    public List<InventoryQtyAmountAgg> getDataInventoryInOutStockXuatKho(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        // Xuất dùng/thanh lý: đồng bộ quantity theo TotalUsedQuantity + DisposalQuantity (giống nghiệp vụ báo cáo tháng)
        String sql = """
                SELECT
                    b.CommodityCodeL2 AS commodityCodeL2,
                    SUM(ISNULL(b.TotalUsedQuantity, 0) + ISNULL(b.DisposalQuantity, 0)) AS quantity,
                    SUM(ISNULL(b.TotalAmount, 0)) AS amount
                FROM Card.wh_DisposalUsageOrders a
                JOIN Card.wh_DisposalUsageDetails b
                    ON a.Code = b.Code AND b.Deleted = 0
                WHERE a.Status = 12
                    AND a.Deleted = 0
                    AND b.WarehouseID IN (:warehouseIds)
                    AND a.UpdatedDTG BETWEEN :startDate AND :endDate
                GROUP BY b.CommodityCodeL2
                """;

        params.put("warehouseIds", warehouseIds);
        params.put("startDate", startDate);
        params.put("endDate", endDate);

        return getList(sql, params, InventoryQtyAmountAgg.class);
    }

    /**
     * Lấy danh sách HHDV cấp 2
     */
    @Override
    public List<IReportInventoryInOutStock> getDataInventoryInOutStockList(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return Collections.emptyList();
        }

        Map<String, Object> params = new HashMap<>();

        StringBuilder sql = new StringBuilder("""
        SELECT
            i.CommodityCodeL2   AS commodityCodeL2,
            i.CommodityNameL2   AS commodityNameL2,
            cat.ParentID        AS parentID,
            cat.Unit            AS unit,
            i.WarehouseID       AS warehouseID,
            wH.Name             AS warehouseName
        FROM Card.wh_Inventory i
        JOIN Card.wh_CommodityTypeCategory cat
            ON cat.Code = i.CommodityCodeL2
           AND cat.Deleted = 0
           AND cat.Level = 3
        JOIN Card.wh_Warehouse wH
            ON wH.WarehouseID = i.WarehouseID
        WHERE i.Deleted = 0
          AND i.Active = 1
          AND i.WarehouseID IN (:warehouseIds)
    """);

        params.put("warehouseIds", warehouseIds);

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


        if (StringUtils.isNotBlank(startDate)) {
            LocalDateTime start = LocalDateTime.parse(startDate, formatter);
            sql.append(" AND i.UpdatedDTG >= :startDate ");
            params.put("startDate", start);
        }

        if (StringUtils.isNotBlank(endDate)) {
            LocalDateTime end = LocalDateTime.parse(endDate, formatter);
            sql.append(" AND i.UpdatedDTG <= :endDate ");
            params.put("endDate", end);
        }


        sql.append("""
        GROUP BY
            i.CommodityCodeL2,
            i.CommodityNameL2,
            cat.ParentID,
            cat.Unit,
            i.WarehouseID,
            wH.Name
        ORDER BY
            i.CommodityNameL2
    """);

        return getList(sql.toString(), params, IReportInventoryInOutStock.class);
    }

    /**
     * Lấy danh sách HHDV cấp 2 từ danh mục (wh_CommodityTypeCategory) cho báo cáo tổng hợp nhập xuất tồn
     */
    @Override
    public List<IReportInventoryInOutStock> getDataInventoryInOutStockFromCategory(
            List<Integer> warehouseIds
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
            SELECT 
                wC1.CommonName AS cardGroup,
                wC2.CommonName AS cardIssuer,
                cat.Name AS commodityNameL2,
                cat.Code AS commodityCodeL2,
                cat.ParentID AS parentID,
                cat.Unit AS unit,
                cat.NameCardPortal AS nameCardPortal,
                wH.WarehouseID AS warehouseID,
                wH.Name AS warehouseName
            FROM card.wh_CommodityTypeCategory cat
            LEFT JOIN card.wh_Common_Card wC1 
                ON cat.CardGroup = wC1.CommonCode
            LEFT JOIN card.wh_Common_Card wC2 
                ON cat.CardIssuer = wC2.CommonCode
            LEFT JOIN card.wh_Warehouse wH 
                ON wH.WarehouseID IN (:warehouseIds)
            WHERE cat.Deleted = 0 
                AND cat.Level = 3
                AND wH.WarehouseID IN (:warehouseIds)
            GROUP BY 
                wC1.CommonName,
                wC2.CommonName,
                cat.Name,
                cat.Code,
                cat.ParentID,
                cat.Unit,
                cat.NameCardPortal,
                wH.WarehouseID,
                wH.Name
            ORDER BY cat.Name
            """;

        params.put("warehouseIds", warehouseIds);

        return getList(sql, params, IReportInventoryInOutStock.class);
    }


    @Override
    public List<InventoryQtyAmountAgg> getDataInventoryInOutStockCurrentStock(
            List<Integer> warehouseIds
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        String sql = """
                SELECT
                    CommodityCodeL2 AS commodityCodeL2,
                    SUM(ISNULL(Quantity, 0) - ISNULL(ExportQuantity, 0)) AS quantity,
                    SUM((ISNULL(Quantity, 0) - ISNULL(ExportQuantity, 0)) * ISNULL(UnitPrice, 0)) AS amount
                FROM Card.wh_Inventory
                WHERE WarehouseID IN (:warehouseIds)
                  AND Deleted = 0
                  AND Active = 1
                  AND CommodityCodeL2 IS NOT NULL      
                GROUP BY CommodityCodeL2
                """;

        params.put("warehouseIds", warehouseIds);
        return getList(sql, params, InventoryQtyAmountAgg.class);
    }

    @Override
    public List<InventoryQtyAmountAgg> getDataInventoryInOutStockDCDen(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        // Điều chuyển đến (bao gồm cả ấn phẩm mã 52* theo Ratio)
        String sql = """
            SELECT
                b.CommodityCodeL2 AS commodityCodeL2,
                SUM(ISNULL(b.DCQuantityTransfer, 0)) AS quantity,
                SUM(ISNULL(b.TotalFee, 0)) AS amount
            FROM Card.wh_DCTransferOrders a
            JOIN Card.wh_DCTransferDetails b
                ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
            WHERE a.Status = 12
                AND a.Deleted = 0
                AND b.ToWarehouseId IN (:warehouseIds)
                AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            GROUP BY b.CommodityCodeL2

            UNION ALL
            SELECT
                total.CommondityCode52 AS commodityCodeL2,
                SUM(ROUND(total.Ratio, 0)) AS quantity,
                SUM(ROUND(total.Ratio, 0) * total.Price) AS amount
            FROM (
                SELECT
                    c.CommondityCode52,
                    a.Code,
                    SUM(ISNULL(c.Ratio, 0)) AS Ratio,
                    MAX(ISNULL(c.Price, 0)) AS Price
                FROM Card.wh_DCTransferOrders a
                JOIN Card.wh_DCTransferDetails b
                    ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
                JOIN Card.wh_DcTransferDetailsPublication c
                    ON c.DCTransferDetailsId = b.DCTransferDetailsId AND c.Deleted = 0
                WHERE a.Status = 12
                    AND a.Deleted = 0
                    AND b.ToWarehouseId IN (:warehouseIds)
                    AND a.UpdatedDTG BETWEEN :startDate AND :endDate
                GROUP BY
                    c.CommondityCode52,
                    a.Code
            ) total
            GROUP BY total.CommondityCode52
            """;

        params.put("warehouseIds", warehouseIds);
        params.put("startDate", startDate);
        params.put("endDate", endDate);
        return getList(sql, params, InventoryQtyAmountAgg.class);
    }

    @Override
    public List<InventoryQtyAmountAgg> getDataInventoryInOutStockDCDi(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        // Điều chuyển đi (bao gồm cả ấn phẩm mã 52* theo Ratio)
        String sql = """
            SELECT
                b.CommodityCodeL2 AS commodityCodeL2,
                SUM(ISNULL(b.DCQuantityTransfer, 0)) AS quantity,
                SUM(ISNULL(b.TotalFee, 0)) AS amount
            FROM Card.wh_DCTransferOrders a
            JOIN Card.wh_DCTransferDetails b
                ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
            WHERE a.Status = 12
                AND a.Deleted = 0
                AND a.FromWarehouseId IN (:warehouseIds)
                AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            GROUP BY b.CommodityCodeL2

            UNION ALL
            SELECT
                total.CommondityCode52 AS commodityCodeL2,
                SUM(ROUND(total.Ratio, 0)) AS quantity,
                SUM(ROUND(total.Ratio, 0) * total.Price) AS amount
            FROM (
                SELECT
                    c.CommondityCode52,
                    a.Code,
                    SUM(ISNULL(c.Ratio, 0)) AS Ratio,
                    MAX(ISNULL(c.Price, 0)) AS Price
                FROM Card.wh_DCTransferOrders a
                JOIN Card.wh_DCTransferDetails b
                    ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
                JOIN Card.wh_DcTransferDetailsPublication c
                    ON c.DCTransferDetailsId = b.DCTransferDetailsId AND c.Deleted = 0
                WHERE a.Status = 12
                    AND a.Deleted = 0
                    AND a.FromWarehouseId IN (:warehouseIds)
                    AND a.UpdatedDTG BETWEEN :startDate AND :endDate
                GROUP BY
                    c.CommondityCode52,
                    a.Code
            ) total
            GROUP BY total.CommondityCode52
            """;

        params.put("warehouseIds", warehouseIds);
        params.put("startDate", startDate);
        params.put("endDate", endDate);
        return getList(sql, params, InventoryQtyAmountAgg.class);
    }

    @Override
    public List<InventoryQtyAmountAgg> getDataInventoryInOutStockXuatDungThanhLyBiHold(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("warehouseIds", warehouseIds);
        params.put("statusHold", GlobalConstant.STATUS_HOLD_INVENTORY);
        params.put("startDate", startDate);
        params.put("endDate", endDate);

        String sql = """
            SELECT
                b.CommodityCodeL2 AS commodityCodeL2,
                SUM(ISNULL(b.TotalUsedQuantity,0) + ISNULL(b.DisposalQuantity,0)) AS quantity,
                SUM(ISNULL(b.TotalAmount,0)) AS amount
            FROM Card.wh_DisposalUsageOrders a
            JOIN Card.wh_DisposalUsageDetails b
                ON a.code = b.code AND b.Deleted = 0
            WHERE a.Status NOT IN (:statusHold)
              AND a.Deleted = 0
              AND a.SaveDraft = 0
              AND b.WarehouseID IN (:warehouseIds)
              AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            GROUP BY b.CommodityCodeL2

            UNION ALL
            SELECT
                b.CommodityCodeL2 AS commodityCodeL2,
                SUM(ISNULL(b.totalPublications,0) + ISNULL(b.QuantityUsed,0)) AS quantity,
                SUM(ISNULL(b.TotalAmount,0)) AS amount
            FROM Card.wh_DisposalUsageOrders a
            JOIN Card.wh_PublicationDetails b
                ON a.code = b.code AND b.Deleted = 0
            WHERE a.Status NOT IN (:statusHold)
              AND a.Deleted = 0
              AND a.SaveDraft = 0
              AND b.WarehouseID IN (:warehouseIds)
              AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            GROUP BY b.CommodityCodeL2
            """;

        return getList(sql, params, InventoryQtyAmountAgg.class);
    }

    @Override
    public List<InventoryQtyAmountAgg> getDataInventoryInOutStockDCDiBiHold(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("warehouseIds", warehouseIds);
        params.put("statusHold", GlobalConstant.STATUS_HOLD_INVENTORY);
        params.put("startDate", startDate);
        params.put("endDate", endDate);

        String sql = """
            SELECT
                b.CommodityCodeL2 AS commodityCodeL2,
                SUM(ISNULL(b.DCQuantityTransfer, 0)) AS quantity,
                SUM(ISNULL(b.TotalFee, 0)) AS amount
            FROM Card.wh_DCTransferOrders a
            JOIN Card.wh_DCTransferDetails b
                ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
            WHERE a.Status NOT IN (:statusHold)
              AND a.Deleted = 0
              AND a.FromWarehouseId IN (:warehouseIds)
              AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            GROUP BY b.CommodityCodeL2

            UNION ALL
            SELECT
                total.CommondityCode52 AS commodityCodeL2,
                SUM(ROUND(total.Ratio, 0)) AS quantity,
                SUM(ROUND(total.Ratio, 0) * total.Price) AS amount
            FROM (
                SELECT
                    c.CommondityCode52,
                    a.Code,
                    SUM(ISNULL(c.Ratio, 0)) AS Ratio,
                    MAX(ISNULL(c.Price, 0)) AS Price
                FROM Card.wh_DCTransferOrders a
                JOIN Card.wh_DCTransferDetails b
                    ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
                JOIN Card.wh_DcTransferDetailsPublication c
                    ON c.DCTransferDetailsId = b.DCTransferDetailsId AND c.Deleted = 0
                WHERE a.Status NOT IN (:statusHold)
                  AND a.Deleted = 0
                  AND a.FromWarehouseId IN (:warehouseIds)
                  AND a.UpdatedDTG BETWEEN :startDate AND :endDate
                GROUP BY
                    c.CommondityCode52,
                    a.Code
            ) total
            GROUP BY total.CommondityCode52
            """;

        return getList(sql, params, InventoryQtyAmountAgg.class);
    }

    @Override
    public List<InventoryQtyAmountAgg> getDataInventoryInOutStockAnPhamXuatDungTuDC(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("warehouseIds", warehouseIds);
        params.put("startDate", startDate);
        params.put("endDate", endDate);

        // Ấn phẩm đi kèm từ điều chuyển đã đóng hồ sơ (Status = 12)
        String sql = """
            SELECT
                c.CommondityCode52 AS commodityCodeL2,
                SUM(ISNULL(c.Ratio, 0)) AS quantity,
                SUM(ISNULL(c.Ratio, 0) * ISNULL(c.Price, 0)) AS amount
            FROM Card.wh_DisposalUsageOrders a
            JOIN Card.wh_DisposalUsageDetails b
                ON a.code = b.code AND b.Deleted = 0
            JOIN Card.wh_DcTransferDetailsPublication c
                ON c.DCTransferDetailsId = b.DCTransferDetailsId AND c.Deleted = 0
            WHERE a.Status = 12
              AND a.Deleted = 0
              AND a.SaveDraft = 0
              AND b.WarehouseID IN (:warehouseIds)
              AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            GROUP BY c.CommondityCode52
            """;

        return getList(sql, params, InventoryQtyAmountAgg.class);
    }

    @Override
    public List<InventoryQtyAmountAgg> getDataInventoryInOutStockAnPhamXuatDungTuDCBiHold(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("warehouseIds", warehouseIds);
        params.put("statusHold", GlobalConstant.STATUS_HOLD_INVENTORY);
        params.put("startDate", startDate);
        params.put("endDate", endDate);

        // Ấn phẩm đi kèm từ điều chuyển chưa đóng hồ sơ (Status NOT IN hold)
        String sql = """
            SELECT
                c.CommondityCode52 AS commodityCodeL2,
                SUM(ISNULL(c.Ratio, 0)) AS quantity,
                SUM(ISNULL(c.Ratio, 0) * ISNULL(c.Price, 0)) AS amount
            FROM Card.wh_DisposalUsageOrders a
            JOIN Card.wh_DisposalUsageDetails b
                ON a.code = b.code AND b.Deleted = 0
            JOIN Card.wh_DcTransferDetailsPublication c
                ON c.DCTransferDetailsId = b.DCTransferDetailsId AND c.Deleted = 0
            WHERE a.Status NOT IN (:statusHold)
              AND a.Deleted = 0
              AND a.SaveDraft = 0
              AND b.WarehouseID IN (:warehouseIds)
              AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            GROUP BY c.CommondityCode52
            """;

        return getList(sql, params, InventoryQtyAmountAgg.class);
    }

    @Override
    public List<DCInventoryBySupplierResponse> getInventoryByWarehouseIdForCode(Integer warehouseId, String transferBase) {
        if (Objects.nonNull(warehouseId)) {
            Map<String, Object> params = new HashMap<>();
            StringBuilder sql = new StringBuilder();
            sql.append("    SELECT \n" +
                    "   CommodityCodeL2 as commodityCodeL2 \n" +
                    "   ,CommodityNameL2 as commodityNameL2 \n" +
                    "   , wCTC.NameCardPortal as nameCardPortal \n");
            if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(transferBase)) {
                sql.append("   ,wI.TransferBaseError as TransferBaseError \n");
            }
            sql.append("   ,SUM(ISNULL(wI.Quantity,0)-ISNULL(wI.exportquantity,0)) as totalRemainQuantity \n" +
                    "   FROM card.wh_Inventory wI \n" +
                    "   LEFT JOIN card.wh_CommodityTypeCategory wCTC ON wI.CommodityCodeL2 = wCTC.Code \n" +
                    "   WHERE wI.Deleted = 0 AND wI.active = 1 AND CommodityCodeL2 IS NOT NULL \n" +
                    "   AND (ISNULL(wI.Quantity,0)-ISNULL(wI.exportquantity,0)) > 0 \n" +
                    "   AND wI.wareHouseID = :warehouseId \n");
            if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(transferBase)) {
                sql.append("   AND wI.TransferBaseError IS NOT NULL \n");
            }
            sql.append("   GROUP BY CommodityCodeL2, CommodityNameL2, wCTC.NameCardPortal");
            if (GlobalConstant.COMMON_CODE_CM002_009.equalsIgnoreCase(transferBase)) {
                sql.append("   ,wI.TransferBaseError \n");
            }
            params.put("warehouseId", warehouseId);
            return getList(sql.toString(), params, DCInventoryBySupplierResponse.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<DCInventoryTransferBaseErrorResponse> getListHangHoaDieuChuyenXDPhoiLoiHongTheoKho(Integer warehouseId) {
        if (Objects.nonNull(warehouseId)) {
            Map<String, Object> params = new HashMap<>();
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT \n" +
                    "   wI.wareHouseID as warehouseID \n" +
                    "   , wGRND.SupplierID as supplierID \n" +
                    "   , wGRND.SupplierName as supplierName \n" +
                    "   , wI.CommodityCodeL2 as commodityCodeL2 \n" +
                    "   , wI.CommodityNameL2 as commodityNameL2 \n" +
                    "   , wCTC.NameCardPortal as nameCardPortal \n" +
                    "   , wW.Name as warehouseName \n" +
                    "   , wI.TransferBaseError as transferBaseError \n" +
                    "   , SUM(ISNULL(wI.Quantity,0)-ISNULL(wI.exportquantity,0)) as totalRemainQuantity \n" +
                    "   , SUM((ISNULL(wI.Quantity,0)-ISNULL(wI.exportquantity,0))*ISNULL(wI.UnitPrice,0)) \n" +
                    "   as totalFee \n" +
                    "   , STRING_AGG(CAST(wI.inventoryId AS VARCHAR(500)), ';') \n" +
                    "       WITHIN GROUP (ORDER BY wI.inventoryId) AS inventoryIds \n" +
                    "   , STRING_AGG(CAST(ISNULL(wI.Quantity,0)-ISNULL(wI.exportquantity,0) AS VARCHAR(500)), ';') \n" +
                    "       WITHIN GROUP (ORDER BY wI.inventoryId) AS totalRemainQuantityByInventoryIds \n" +
                    "   FROM card.wh_Inventory wI \n" +
                    "   JOIN card.wh_GoodsReceiptNoteDetail wGRND ON wGRND.GoodsReceiptNoteDetailID = wI.GoodsReceiptNoteDetailID \n" +
                    "   LEFT JOIN card.wh_CommodityTypeCategory wCTC ON wI.CommodityCodeL2 = wCTC.Code \n" +
                    "   LEFT JOIN card.wh_Warehouse wW ON wI.wareHouseID = wW.WarehouseID \n" +
                    "   Where wI.Deleted = 0 and wI.active = 1 and wGRND.SupplierID IS NOT NULL \n" +
                    "   AND (ISNULL(wI.Quantity,0)-ISNULL(wI.exportquantity,0)) > 0 \n" +
                    "   AND wI.wareHouseID = :warehouseId \n" +
                    "   AND wI.TransferBaseError IS NOT NULL \n" +
                    "   GROUP BY wGRND.SupplierID, wGRND.SupplierName, \n" +
                    "   wI.CommodityCodeL2, wI.CommodityNameL2, wCTC.NameCardPortal, wI.wareHouseID, wW.Name, wI.TransferBaseError");
            params.put("warehouseId", warehouseId);
            return getList(sql.toString(), params, DCInventoryTransferBaseErrorResponse.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<DataBaoCaoPhoiLoiHongResponse> getDataBaoCaoDieuChuyenXuatDungPhoiLoiHong(Integer dcTransferOrderId) {
        if (Objects.nonNull(dcTransferOrderId)) {
            Map<String, Object> params = new HashMap<>();
            StringBuilder sql = new StringBuilder();
            sql.append("    SELECT \n" +
                    "   c.CommonName as cardGroup   \n" +
                    "   ,b.ParentID as parentID     \n" +
                    "   ,a.CommodityCodeL2 as codeL2    \n" +
                    "   ,a.CommodityNameL2 as nameL2    \n" +
                    "   ,SUM(CASE WHEN a.TransferBaseError = N'CM021.001'   \n" +
                    "   THEN ISNULL(a.DCQuantityTransfer,0) ELSE 0 END) AS phoiLoi  \n" +
                    "   ,SUM(CASE WHEN a.TransferBaseError = N'CM021.002'   \n" +
                    "   THEN ISNULL(a.DCQuantityTransfer,0) ELSE 0 END) AS phoiInHong   \n" +
                    "   ,SUM(CASE WHEN a.TransferBaseError = N'CM021.003'   \n" +
                    "   THEN ISNULL(a.DCQuantityTransfer,0) ELSE 0 END) AS phoiInTest   \n" +
                    "   ,SUM(CASE WHEN a.TransferBaseError = N'CM021.004'   \n" +
                    "   THEN ISNULL(a.DCQuantityTransfer,0) ELSE 0 END) AS phoiHongTrongQuaTrinhDongGoi \n" +
                    "   ,SUM(CASE WHEN a.TransferBaseError = N'CM021.005'   \n" +
                    "   THEN ISNULL(a.DCQuantityTransfer,0) ELSE 0 END) AS phoiThayDoiMauMa \n" +
                    "   ,SUM(CASE WHEN a.TransferBaseError = N'CM021.006'   \n" +
                    "   THEN ISNULL(a.DCQuantityTransfer,0) ELSE 0 END) AS phoiKhac     \n" +
                    "   ,SUM(CASE WHEN a.TransferBaseError LIKE (N'CM021%' )    \n" +
                    "   THEN ISNULL(a.DCQuantityTransfer,0) ELSE 0 END) AS tongCong     \n" +
                    "   FROM card.wh_DCTransferDetails a    \n" +
                    "   LEFT JOIN card.wh_CommodityTypeCategory b ON a.CommodityCodeL2 = b.Code And b.Deleted = 0   \n" +
                    "   LEFT JOIN card.wh_Common_Card c ON c.CommonCode = b.CardGroup   \n" +
                    "   WHERE   \n" +
                    "   a.Deleted = 0 AND a.CommodityCodeL2 IS NOT NULL     \n" +
                    "   AND a.DCTransferOrderID = :dcTransferOrderId    \n" +
                    "   GROUP BY c.CommonName,b.ParentID,a.CommodityCodeL2,a.CommodityNameL2    \n" +
                    "   ORDER BY a.CommodityCodeL2  \n");
            params.put("dcTransferOrderId", dcTransferOrderId);
            return getList(sql.toString(), params, DataBaoCaoPhoiLoiHongResponse.class);
        }
        return new ArrayList<>();
    }




    @Override
    public List<DataBaoCaoPhoiLoiHongResponse> getDefectiveCardBlankUsageTransferReportDataForMultipleWarehouses(
            List<Integer> warehouseIds,
            String startDate,
            String endDate
    ) {
        if (CollectionUtils.isEmpty(warehouseIds)
                || Strings.isBlank(startDate)
                || Strings.isBlank(endDate)) {
            return new ArrayList<>();
        }

        List<Integer> validWarehouseIds = warehouseIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        if (validWarehouseIds.isEmpty()) {
            return new ArrayList<>();
        }

        try {
            Map<String, Object> params = new HashMap<>();
            String sql = """
            SELECT
                  c.CommonName AS cardGroup
                , b.ParentID AS parentID
                , a.CommodityCodeL2 AS codeL2
                , a.CommodityNameL2 AS nameL2
                , wh.Name AS warehouseName
                , SUM(CASE WHEN a.TransferBaseError = N'CM021.001'
                           THEN ISNULL(a.DCQuantityTransfer, 0) ELSE 0 END) AS phoiLoi
                , SUM(CASE WHEN a.TransferBaseError = N'CM021.002'
                           THEN ISNULL(a.DCQuantityTransfer, 0) ELSE 0 END) AS phoiInHong
                , SUM(CASE WHEN a.TransferBaseError = N'CM021.003'
                           THEN ISNULL(a.DCQuantityTransfer, 0) ELSE 0 END) AS phoiInTest
                , SUM(CASE WHEN a.TransferBaseError = N'CM021.004'
                           THEN ISNULL(a.DCQuantityTransfer, 0) ELSE 0 END) AS phoiHongTrongQuaTrinhDongGoi
                , SUM(CASE WHEN a.TransferBaseError = N'CM021.005'
                           THEN ISNULL(a.DCQuantityTransfer, 0) ELSE 0 END) AS phoiThayDoiMauMa
                , SUM(CASE WHEN a.TransferBaseError = N'CM021.006'
                           THEN ISNULL(a.DCQuantityTransfer, 0) ELSE 0 END) AS phoiKhac
                , SUM(CASE WHEN a.TransferBaseError LIKE N'CM021%'
                           THEN ISNULL(a.DCQuantityTransfer, 0) ELSE 0 END) AS tongCong
                , do.FromWarehouseID AS warehouseId
            FROM card.wh_DCTransferOrders do
            JOIN card.wh_DCTransferDetails a
                 ON do.DCTransferOrderID = a.DCTransferOrderID
            LEFT JOIN card.wh_CommodityTypeCategory b
                 ON a.CommodityCodeL2 = b.Code
                AND b.Deleted = 0
            LEFT JOIN card.wh_Common_Card c
                 ON c.CommonCode = b.CardGroup
            LEFT JOIN card.wh_Warehouse wh
                 ON wh.WarehouseID = do.FromWarehouseID
            WHERE a.Deleted = 0
              AND a.CommodityCodeL2 IS NOT NULL
              AND do.Status = 12
              AND do.Deleted = 0
              AND do.FromWarehouseID IN (:warehouseIds)
              AND do.UpdatedDTG BETWEEN :startDate AND :endDate
              AND a.TransferBaseError IN (
                    N'CM021.001', N'CM021.002', N'CM021.003',
                    N'CM021.004', N'CM021.005', N'CM021.006'
              )
            GROUP BY
                  c.CommonName
                , b.ParentID
                , a.CommodityCodeL2
                , a.CommodityNameL2
                , do.FromWarehouseID
                , wh.Name
            ORDER BY
                  do.FromWarehouseID
                , a.CommodityCodeL2
        """;

            params.put("warehouseIds", validWarehouseIds);
            params.put("startDate", startDate);
            params.put("endDate", endDate);

            List<DataBaoCaoPhoiLoiHongResponse> result =
                    getList(sql, params, DataBaoCaoPhoiLoiHongResponse.class);

            return result != null ? result : new ArrayList<>();
        } catch (Exception e) {
            log.error("Lỗi query báo cáo phôi lỗi hỏng ({} kho)",
                    validWarehouseIds.size(), e);
            return new ArrayList<>();
        }
    }


    @Override
    public List<TransferInfoDTO> getTransferInfoDTOByDCTransferOrderIdIn(List<Integer> dcTransferOrderId) {
        if (CollectionUtils.isNotEmpty(dcTransferOrderId)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "SELECT \n" +
                    "ti.transferInfoID as transferInfoID,\n" +
                    "ti.transferDetailsID as transferDetailsID,\n" +
                    "ti.orderCode as orderCode,\n" +
                    "ti.salesChannel as salesChannel,\n" +
                    "ti.oldStatus as oldStatus,\n" +
                    "ti.newStatus as newStatus,\n" +
                    "ti.createdDate  as createdDate ,\n" +
                    "ti.reason as reason,\n" +
                    "ti.processingStatus as processingStatus,\n" +
                    "ti.description as description,\n" +
                    "ti.executor as executor,\n" +
                    "ti.customerName as customerName,\n" +
                    "ti.levelPID as levelPID,\n" +
                    "ti.customerCode as customerCode,\n" +
                    "ti.embossedName as embossedName,\n" +
                    "ti.cardNumber as cardNumber,\n" +
                    "ti.limitAmount as limitAmount,\n" +
                    "ti.issuanceMethod as issuanceMethod,\n" +
                    "ti.issuanceFee as issuanceFee, \n" +
                    "ti.annualFee as annualFee,\n" +
                    "ti.issuanceDate as issuanceDate,\n" +
                    "ti.encryptionDate as encryptionDate,\n" +
                    "ti.cardDeliveryAddress as cardDeliveryAddress,\n" +
                    "ti.status as status,\n" +
                    "ti.issuanceChannel as issuanceChannel,\n" +
                    "ti.businessProgram as businessProgram,\n" +
                    "ti.profileStatus as profileStatus,\n" +
                    "ti.cardType as cardType,\n" +
                    "ti.linkedCardMHV as linkedCardMHV,\n" +
                    "ti.linkedCardNHL as linkedCardNHL,\n" +
                    "ti.caseID as caseID,\n" +
                    "ti.originalCardPrice as originalCardPrice,\n" +
                    "ti.newCardPrice as newCardPrice,\n" +
                    "ti.cardSerial as cardSerial,\n" +
                    "ti.deleted as deleted \n" +
                    "FROM card.wh_DCTransferDetails dtd \n" +
                    "JOIN card.wh_TransferInfo ti ON dtd.TransferDetailsID = ti.transferDetailsID AND ti.Deleted = 0\n" +
                    "WHERE dtd.Deleted = 0 AND dtd.TransferDetailsID IS NOT NULL\n" +
                    "AND dtd.DCTransferOrderID IN (:dcTransferOrderId)";
            params.put("dcTransferOrderId", dcTransferOrderId);
            return getList(sql, params, TransferInfoDTO.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<DcTransferDetailsPublicationDTO> getDcTransferDetailsPublicationDTOByDCTransferOrderIdIn(List<Integer> dcTransferOrderId) {
        if (CollectionUtils.isNotEmpty(dcTransferOrderId)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "SELECT \n" +
                    "dtdp.id as id,\n" +
                    "dtdp.dcTransferDetailsId as dcTransferDetailsId,\n" +
                    "dtdp.idPublication as idPublication,\n" +
                    "dtdp.toIdPublication as toIdPublication,\n" +
                    "dtdp.commondityCode52 as commondityCode52,\n" +
                    "dtdp.commondityName52 as commondityName52,\n" +
                    "dtdp.price as price,\n" +
                    "dtdp.ratio as ratio,\n" +
                    "dtdp.deleted as deleted\n" +
                    "FROM card.wh_DCTransferDetails dtd \n" +
                    "JOIN card.wh_DcTransferDetailsPublication dtdp ON dtd.DCTransferDetailsID = dtdp.DCTransferDetailsID \n" +
                    "AND dtdp.Deleted = 0\n" +
                    "WHERE dtd.Deleted = 0 AND dtd.TransferDetailsID IS NOT NULL\n" +
                    "AND dtd.DCTransferOrderID IN (:dcTransferOrderId)";
            params.put("dcTransferOrderId", dcTransferOrderId);
            return getList(sql, params, DcTransferDetailsPublicationDTO.class);
        }
        return new ArrayList<>();
    }

    @Override
    public Integer capNhatIdTheXuatDungTheoMaLenhXuatDung(String code, Integer status) {
        if (Strings.isNotBlank(code) && Objects.nonNull(status)) {
            String sql = "UPDATE TOP (:batchSize) it            \n" +
                    "SET it.Status = :status                    \n" +
                    "FROM card.wh_InventoryTags it              \n" +
                    "WHERE it.Deleted = 0                       \n" +
                    "  AND it.Status <> :status                 \n" +
                    "  AND EXISTS (                             \n" +
                    "      SELECT 1                             \n" +
                    "      FROM card.wh_DisposalUsageDetails dud\n" +
                    "      WHERE dud.Deleted = 0                \n" +
                    "        AND dud.Code = :code               \n" +
                    "        AND dud.Tag IS NOT NULL            \n" +
                    "        AND dud.Tag = it.Tag               \n" +
                    "        AND dud.inventoryId = it.InventoryID\n" +
                    "  );";
            int total = 0;
            int updated;
            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("batchSize", batchSize)
                    .addValue("code", code)
                    .addValue("status", status);

            while (true) {
                updated = namedParameterJdbcTemplate.update(sql, params);
                total += updated;
                if (updated == 0) break;
            }

            return total;
        }
        return 0;
    }

    @Override
    public List<DcTransferDetailsPublicationDTO> layAnPhamDiKemTuDieuChuyenBangCodeXuatDung(String codeXuatDung) {
        if (Strings.isNotBlank(codeXuatDung)) {
            Map<String, Object> params = new HashMap<>();
            String sql = " SELECT \n" +
                    "    ddp.id, \n" +
                    "    ddp.DCTransferDetailsId, \n" +
                    "    ddp.IdPublication, \n" +
                    "    ddp.ToIdPublication, \n" +
                    "    ddp.CommondityCode52, \n" +
                    "    ddp.CommondityName52, \n" +
                    "    ddp.Price, \n" +
                    "    ddp.Ratio, \n" +
                    "    ddp.Deleted \n" +
                    "FROM card.wh_DisposalUsageDetails dud \n" +
                    "INNER JOIN card.wh_DCTransferDetails dtd \n" +
                    "    ON dtd.DCTransferDetailsID = dud.DCTransferDetailsID \n" +
                    "   AND dtd.Deleted = 0 \n" +
                    "INNER JOIN card.wh_DcTransferDetailsPublication ddp \n" +
                    "    ON ddp.DCTransferDetailsId = dtd.DCTransferDetailsID \n" +
                    "   AND ddp.Deleted = 0 \n" +
                    "WHERE dud.Deleted = 0 \n" +
                    "  AND dud.Code = :code ";
            params.put("code", codeXuatDung);
            return getList(sql, params, DcTransferDetailsPublicationDTO.class);
        }
        return new ArrayList<>();
    }

    @Override
    public Integer capNhatSoLuongTheXuatDungTheoList(List<DisposalInventory> inventories) {
        if (CollectionUtils.isEmpty(inventories)) {
            return 0;
        }
        String sql = """
                UPDATE card.wh_Inventory
                SET exportquantity = ?
                WHERE inventoryId = ?
           """;
        BatchUpdateSpec<DisposalInventory> capNhatSoLuongTheXuatDungTheoInventoryId =
                new BatchUpdateSpec<>(sql,
                        (ps, item) -> {
                            ps.setInt(1, item.getExportquantity());
                            ps.setInt(2, item.getInventoryId());
                        }
                );

        return executeBatchUpdate(inventories, capNhatSoLuongTheXuatDungTheoInventoryId);
    }

    @Override
    public List<DtoCustom> validateIdTheTrongKho(List<DisposalUsageDetailsDto> dtos) throws SQLServerException {
        if (CollectionUtils.isEmpty(dtos)) {
            return Collections.emptyList();
        }

        // 1. Create TVP
        SQLServerDataTable tvp = new SQLServerDataTable();
        tvp.addColumnMetadata("WarehouseID", Types.INTEGER);
        tvp.addColumnMetadata("Tag", Types.VARCHAR);

        // 2. Add data to TVP
        for (DisposalUsageDetailsDto dto : dtos) {
            tvp.addRow(
                    dto.getWarehouseID(),
                    dto.getTag()
            );
        }

        // 3. Call Stored Procedure
        return jdbcTemplate.execute(
                (Connection con) -> {
                    PreparedStatement ps = con.prepareStatement("EXEC card.ValidateWarehouseTags ?");
                    SQLServerPreparedStatement sqlPs = ps.unwrap(SQLServerPreparedStatement.class);
                    sqlPs.setStructured(1, "card.InputWarehouseTagType", tvp);
                    return ps;
                },
                (PreparedStatement ps) -> {
                    ResultSet rs = ps.executeQuery();
                    List<DtoCustom> result = new ArrayList<>();
                    while (rs.next()) {
                        DtoCustom dto = new DtoCustom();
                        dto.setWarehouseID(rs.getInt("WarehouseID"));
                        dto.setTag(rs.getString("Tag"));
                        result.add(dto);
                    }
                    return result;
                }
        );
    }

    @Override
    public Integer insertChiTietHangHoaLenhXuatDung(List<DisposalWhDisposalUsageDetails> inventories) {
        if (CollectionUtils.isEmpty(inventories)) {
            return 0;
        }
        return insertBatch(DisposalWhDisposalUsageDetails.class,inventories);
    }

    @Override
    public Integer deleteHangHoaChiTietTheoMaLenhXuatDung(String code, Integer deleted) {
        if (Strings.isNotBlank(code) && Objects.nonNull(deleted)) {
            Map<String, Object> params = new HashMap<>();
            String sql = " UPDATE card.wh_DisposalUsageDetails set Deleted = :deleted Where Code = :code ";
            params.put("code", code);
            params.put("deleted", deleted);
            return updateList(sql, params);
        }
        return 0;
    }

    @Override
    public Integer capNhatSoLuongTheDieuChuyenTheoList(List<TransferInventory> inventories) {
        if (CollectionUtils.isEmpty(inventories)) {
            return 0;
        }
        Timestamp now = Timestamp.from(Instant.now());
        String sql = """
                UPDATE card.wh_Inventory
                SET exportquantity = ?,
                    UpdatedDTG     = ?              
                WHERE inventoryId  = ?
           """;
        BatchUpdateSpec<TransferInventory> capNhatSoLuongTheXuatDungTheoInventoryId =
                new BatchUpdateSpec<>(sql,
                        (ps, item) -> {
                            ps.setInt(1, item.getExportQuantity());
                            ps.setTimestamp(2, now);
                            ps.setInt(3, item.getInventoryId());
                        }
                );

        return executeBatchUpdate(inventories, capNhatSoLuongTheXuatDungTheoInventoryId);
    }

    @Override
    public List<DcTransferDetailsPublicationDTO> layAnPhamDiKemTuDieuChuyenBangIdLenhDieuChuyen(Integer dcTransferOrderId) {
        if (Objects.isNull(dcTransferOrderId)) {
            return new ArrayList<>();
        }
        Map<String, Object> params = new HashMap<>();
        String sql = "SELECT \n" +
                "dtdp.id as id \n" +
                ",dtdp.DCTransferDetailsId as dcTransferDetailsId \n" +
                ",dtdp.IdPublication as idPublication \n" +
                ",dtdp.ToIdPublication as toIdPublication \n" +
                ",dtdp.CommondityCode52 as commondityCode52 \n" +
                ",dtdp.CommondityName52 as commondityName52 \n" +
                ",dtdp.Price as price \n" +
                ",dtdp.Ratio as ratio \n" +
                ",dtdp.Deleted as deleted \n" +
                "FROM card.wh_DcTransferDetailsPublication dtdp \n" +
                "INNER JOIN card.wh_DCTransferDetails dtd ON dtd.Deleted = 0 \n" +
                "AND dtd.DCTransferDetailsID = dtdp.DCTransferDetailsId \n" +
                "WHERE dtdp.Deleted = 0 \n" +
                "AND dtd.DCTransferOrderID = :dcTransferOrderId";
        params.put("dcTransferOrderId", dcTransferOrderId);
        return getList(sql, params, DcTransferDetailsPublicationDTO.class);
    }

    @Override
    public Integer insertChiTietHangHoaLenhDieuChuyen(List<TransferDCTransferDetail> dcTransferDetails) {
        if (CollectionUtils.isEmpty(dcTransferDetails)) {
            return 0;
        }
        return insertBatch(TransferDCTransferDetail.class,dcTransferDetails);
    }

    @Override
    public Integer insertChiTietAnPhamDiKemLenhDieuChuyen(List<DcTransferDetailsPublicationEntity> dcTransferDetailsPublications) {
        if (CollectionUtils.isEmpty(dcTransferDetailsPublications)) {
            return 0;
        }
        return insertBatch(DcTransferDetailsPublicationEntity.class,dcTransferDetailsPublications);
    }

    @Override
    public Integer insertHangHoaVaoKhoTuLenhTaiNhap(List<RrInventory> rrInventories) {
        if (CollectionUtils.isEmpty(rrInventories)) {
            return 0;
        }
        return insertBatch(RrInventory.class,rrInventories);
    }

    @Override
    public List<RrInventoryTagDTO> listIdTheTaiNhapTuXuatDungTheoIDLenhTaiNhap(Integer returnReceiptId) {
        if (Objects.nonNull(returnReceiptId)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "SELECT \n" +
                    "it.TagID as id \n" +
                    ",it.InventoryID as inventoryID \n" +
                    ",it.tag as tag \n" +
                    ",it.Status as status \n" +
                    ",it.PrintLocation as printLocation \n" +
                    ",it.UnitPricePublication as unitPricePublication \n" +
                    ",it.PersonalizedPrice as personalizedPrice \n" +
                    ",it.customerName as customerName \n" +
                    ",it.customerCode as customerCode \n" +
                    ",dud.OrderID as disposalUsageDetailsId \n"+
                    "FROM card.wh_ReturnReceiptDetail rrd \n" +
                    "INNER JOIN card.wh_DisposalUsageDetails dud \n" +
                    "ON dud.Deleted = 0 \n" +
                    "AND dud.OrderID = rrd.DisposalUsageDetailsId \n" +
                    "INNER JOIN card.wh_DisposalUsageOrders duo ON dud.Code = duo.Code \n" +
                    " AND duo.Status = 12 AND duo.Deleted = 0 \n" +
                    "INNER JOIN card.wh_InventoryTags it ON it.Deleted = 0 \n" +
                    " AND it.Tag = dud.Tag AND it.InventoryID = dud.inventoryId\n" +
                    "WHERE rrd.TagReturn IS NOT NULL \n" +
                    "AND rrd.DisposalUsageDetailsId IS NOT NULL \n" +
                    "AND rrd.ReturnReceiptID = :returnReceiptId \n" +
                    "GROUP BY \n" +
                    "it.TagID \n" +
                    ",it.InventoryID \n" +
                    ",it.tag \n" +
                    ",it.Status \n" +
                    ",it.PrintLocation \n" +
                    ",it.UnitPricePublication \n" +
                    ",it.PersonalizedPrice \n" +
                    ",it.customerName \n" +
                    ",dud.OrderID \n" +
                    ",it.customerCode ";
            params.put("returnReceiptId", returnReceiptId);
            return getList(sql, params, RrInventoryTagDTO.class);
        }
        return new ArrayList<>();
    }

    @Override
    public Integer insertIDTheVaoKhoTuLenhTaiNhap(List<RrInventoryTag> rrInventoryTags) {
        if (CollectionUtils.isEmpty(rrInventoryTags)) {
            return 0;
        }
        return insertBatch(RrInventoryTag.class,rrInventoryTags);
    }

    @Override
    public List<RrInventory> layHangHoaTrongKhoTheoIdLenhTaiNhap(Integer returnReceiptId) {
        if (Objects.nonNull(returnReceiptId)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "SELECT \n" +
                    "wi.inventoryId as inventoryId\n" +
                    ",wi.ReturnReceiptDetailID as returnReceiptDetailID\n" +
                    "FROM card.wh_ReturnReceiptDetail rrd\n" +
                    "INNER JOIN card.wh_Inventory wi ON rrd.ReturnReceiptDetailID = wi.ReturnReceiptDetailID\n" +
                    "WHERE rrd.Deleted=0 AND rrd.ReturnReceiptID = :returnReceiptId";
            params.put("returnReceiptId", returnReceiptId);
            return getList(sql, params, RrInventory.class);
        }
        return new ArrayList<>();
    }

    @Override
    public List<RrInventoryTag> layIdTheTrongKhoTheoIdLenhTaiNhap(Integer returnReceiptId) {
        if (Objects.nonNull(returnReceiptId)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "SELECT \n" +
                    "it.TagID as id\n" +
                    ",it.ReturnReceiptDetailID as returnReceiptDetailID\n" +
                    "FROM card.wh_ReturnReceiptDetail rrd\n" +
                    "INNER JOIN card.wh_InventoryTags it ON rrd.ReturnReceiptDetailID = it.ReturnReceiptDetailID\n" +
                    "WHERE rrd.Deleted=0 AND rrd.ReturnReceiptID = :returnReceiptId";
            params.put("returnReceiptId", returnReceiptId);
            return getList(sql, params, RrInventoryTag.class);
        }
        return new ArrayList<>();
    }

    @Override
    public Integer capNhatInventoryIdChoLenhTaiNhap(List<RrReturnReceiptDetail> rrReturnReceiptDetails) {
        if (CollectionUtils.isEmpty(rrReturnReceiptDetails)) {
            return 0;
        }
        String sql = """
                UPDATE card.wh_ReturnReceiptDetail
                SET InventoryID = ?
                WHERE ReturnReceiptDetailID = ?
           """;
        BatchUpdateSpec<RrReturnReceiptDetail> capInventoryIdChoLenhTaiNhap =
                new BatchUpdateSpec<>(sql,
                        (ps, item) -> {
                            ps.setInt(1, item.getInventoryID());
                            ps.setInt(2, item.getId());
                        }
                );

        return executeBatchUpdate(rrReturnReceiptDetails, capInventoryIdChoLenhTaiNhap);
    }

    @Override
    public Integer capNhatInventoryIdChoTagTheoLenhTaiNhap(List<RrInventoryTag> rrInventoryTags) {
        if (CollectionUtils.isEmpty(rrInventoryTags)) {
            return 0;
        }
        String sql = """
                UPDATE card.wh_InventoryTags
                SET InventoryID = ?
                WHERE ReturnReceiptDetailID = ?
           """;
        BatchUpdateSpec<RrInventoryTag> capInventoryIdChoLenhTaiNhap =
                new BatchUpdateSpec<>(sql,
                        (ps, item) -> {
                            ps.setInt(1, item.getInventoryID());
                            ps.setInt(2, item.getReturnReceiptDetailID());
                        }
                );

        return executeBatchUpdate(rrInventoryTags, capInventoryIdChoLenhTaiNhap);
    }

    @Override
    public Integer deleteIdTheKhiTuDcChoiNoiBo(Integer dcTransferOrderId) {
        if (Objects.nonNull(dcTransferOrderId)) {
//            Map<String, Object> params = new HashMap<>();
//            String sql = " DELETE it FROM card.wh_InventoryTags it \n" +
//                    "WHERE EXISTS (SELECT 1 FROM card.wh_DCTransferDetails dtd \n" +
//                    "WHERE dtd.ToInventoryID = it.InventoryID \n" +
//                    "AND it.tag = dtd.tag \n" +
//                    "AND dtd.DCTransferOrderID = :dcTransferOrderId) ";
//            params.put("dcTransferOrderId", dcTransferOrderId);
//            return updateList(sql, params);
//
            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("batchSize", batchSize)
                    .addValue("dcTransferOrderId", dcTransferOrderId);

            // Delete batch
            int totalDetail = 0;
            while (true) {
                int deleted = namedParameterJdbcTemplate.update(
                        "DELETE TOP (:batchSize) it FROM card.wh_InventoryTags it " +
                                "WHERE EXISTS (SELECT 1 FROM card.wh_DCTransferDetails dtd " +
                                "WHERE dtd.ToInventoryID = it.InventoryID " +
                                "AND it.tag = dtd.tag " +
                                "AND dtd.DCTransferOrderID = :dcTransferOrderId) ", params);
                totalDetail += deleted;
                if (deleted == 0) break;
            }
            log.error("Đã xóa " +totalDetail + " wh_TransferInfo trong db");
            return totalDetail;
        }
        return 0;
    }

    @Override
    public Integer activeHangHoaTheoIdLenhDieuChuyen(Integer dcTransferOrderId, Integer active) {
        if (Objects.nonNull(dcTransferOrderId) && Objects.nonNull(active)) {
            Map<String, Object> paramsThe = new HashMap<>();
            Timestamp now = Timestamp.from(Instant.now());
            String sqlThe = " UPDATE inv \n" +
                    "SET inv.active = :active, \n" +
                    "    inv.UpdatedDTG = :updatedDTG \n" +
                    "FROM card.wh_Inventory inv \n" +
                    "JOIN card.wh_DCTransferDetails dct \n" +
                    "    ON inv.inventoryId = dct.ToInventoryID \n" +
                    "WHERE dct.deleted = 0 \n" +
                    "  AND dct.DCTransferOrderID = :dcTransferOrderId ";
            paramsThe.put("dcTransferOrderId", dcTransferOrderId);
            paramsThe.put("active", active);
            paramsThe.put("updatedDTG", now);
            var countThe = updateList(sqlThe, paramsThe);
            Map<String, Object> paramsAnPham = new HashMap<>();
            String sqlAnPham = "UPDATE inv \n" +
                    "SET inv.active = :active,\n" +
                    "    inv.UpdatedDTG = :updatedDTG \n" +
                    "FROM card.wh_Inventory inv \n" +
                    "JOIN card.wh_DcTransferDetailsPublication ddp ON ddp.ToIdPublication = inv.inventoryId \n" +
                    "JOIN card.wh_DCTransferDetails dct \n" +
                    "    ON ddp.DCTransferDetailsId = dct.DCTransferDetailsID \n" +
                    "WHERE dct.deleted = 0 \n" +
                    "  AND ddp.Deleted = 0 \n" +
                    "  AND dct.DCTransferOrderID = :dcTransferOrderId ";
            paramsAnPham.put("dcTransferOrderId", dcTransferOrderId);
            paramsAnPham.put("active", active);
            paramsAnPham.put("updatedDTG", now);
            var countAnPham = updateList(sqlAnPham, paramsAnPham);
            return countThe+countAnPham;
        }
        return 0;
    }

    @Override
    public Integer activeTheTheoIdLenhDieuChuyen(Integer dcTransferOrderId, Integer status) {
        if (Objects.nonNull(dcTransferOrderId) && Objects.nonNull(status)) {
            Timestamp now = Timestamp.from(Instant.now());
            Map<String, Object> params = new HashMap<>();
            String sql = "UPDATE iT \n" +
                    "SET iT.Status = :status, \n" +
                    "    iT.UpdatedDTG = :updatedDTG \n" +
                    "FROM card.wh_InventoryTags iT \n" +
                    "JOIN card.wh_DCTransferDetails dct \n" +
                    "    ON iT.inventoryId = dct.ToInventoryID \n" +
                    "WHERE dct.deleted = 0 \n" +
                    "  AND dct.DCTransferOrderID = :dcTransferOrderId";
            params.put("dcTransferOrderId", dcTransferOrderId);
            params.put("status", status);
            params.put("updatedDTG", now);
            return updateList(sql, params);
        }
        return 0;
    }

    @Override
    public Integer insertHangHoaVaoKhoTuLenhDieuChuyen(List<TransferInventory> inventories) {
        if (CollectionUtils.isEmpty(inventories)) {
            return 0;
        }
        return insertBatch(TransferInventory.class,inventories);
    }

    @Override
    public Integer deleteInventoryKhiTuDcChoiNoiBo(String inputCode) {
        if (Strings.isNotBlank(inputCode)) {
            Map<String, Object> params = new HashMap<>();
            String sql = " DELETE i FROM card.wh_Inventory i\n" +
                    "WHERE i.InputCode = :inputCode ";
            params.put("inputCode", inputCode);
            return updateList(sql, params);
        }
        return 0;
    }

    @Override
    public Integer insertIDTheVaoKhoTuLenhDieuChuyen(List<TransferInventoryTag> transferInventoryTags) {
        if (CollectionUtils.isEmpty(transferInventoryTags)) {
            return 0;
        }
        return insertBatch(TransferInventoryTag.class,transferInventoryTags);
    }

    @Override
    public Integer capNhatInventoryIdChoHangHoaLenhDieuChuyen(List<TransferDCTransferDetail> dcTransferDetails) {
        if (CollectionUtils.isEmpty(dcTransferDetails)) {
            return 0;
        }
        String sql = """
                UPDATE card.wh_DCTransferDetails
                SET ToInventoryID = ?
                WHERE DCTransferDetailsID = ?
           """;
        BatchUpdateSpec<TransferDCTransferDetail> capInventoryIdHangHoaLenhDieuChuyen =
                new BatchUpdateSpec<>(sql,
                        (ps, item) -> {
                            ps.setInt(1, item.getToInventoryID());
                            ps.setInt(2, item.getDcTransferDetailsID());
                        }
                );

        return executeBatchUpdate(dcTransferDetails, capInventoryIdHangHoaLenhDieuChuyen);
    }

    @Override
    public Integer capNhatInventoryIdChoAnPhamDiKemLenhDieuChuyen(List<DcTransferDetailsPublicationDTO> dcTransferDetailsPublicationEntities) {
        List<DcTransferDetailsPublicationDTO> lstParam = new ArrayList<>();
        if (CollectionUtils.isEmpty(dcTransferDetailsPublicationEntities)) {
            return 0;
        } else {
            lstParam = dcTransferDetailsPublicationEntities.stream()
                    .filter(Objects::nonNull)
                    .filter(el->Objects.nonNull(el.getId()) && Objects.nonNull(el.getToIdPublication()))
                    .toList();
            if (CollectionUtils.isNotEmpty(lstParam)) {
                String sql = """
                        UPDATE card.wh_DcTransferDetailsPublication
                        SET ToIdPublication = ?
                        WHERE id = ?
                   """;
                BatchUpdateSpec<DcTransferDetailsPublicationDTO> capNhatInventoryIdChoAnPhamDiKemLenhDieuChuyen =
                        new BatchUpdateSpec<>(sql,
                                (ps, item) -> {
                                    ps.setInt(1, item.getToIdPublication());
                                    ps.setInt(2, item.getId());
                                }
                        );

                return executeBatchUpdate(lstParam, capNhatInventoryIdChoAnPhamDiKemLenhDieuChuyen);
            } else {
                return 0;
            }
        }
    }

    @Override
    public List<InventoryDto> getAccompanyingPublicationByWarehouseIds(List<Integer> warehouseIds) {
        if (CollectionUtils.isNotEmpty(warehouseIds)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "SELECT \n" +
                    "it.inventoryId as inventoryId\n" +
                    ",it.PersonalizedPrice as personalizedPrice\n" +
                    ",it.UnitPricePublication as totalUnitPricePublication\n" +
                    ",it.PrintLocation as printLocationText\n" +
                    ",cc.CommonCode as printLocation\n" +
                    "FROM card.wh_Inventory i \n" +
                    "INNER JOIN card.wh_InventoryTags it ON i.inventoryId = it.InventoryID \n" +
                    "LEFT JOIN card.wh_Common_Card cc ON it.PrintLocation = cc.CommonName \n" +
                    "Where i.active = 1 and i.Deleted = 0 and it.Status = 1 \n" +
                    "and i.wareHouseID IN(:warehouseIds) \n";
            params.put("warehouseIds", warehouseIds);
            return getList(sql, params, InventoryDto.class);
        }
        return new ArrayList<>();
    }

    @Override
    public Integer insertTransferInfoTuLenhDeNghiDieuChuyen(List<TransferInfo> transferInfos) {
        if (CollectionUtils.isEmpty(transferInfos)) {
            return 0;
        }
        return insertBatch(TransferInfo.class,transferInfos);
    }

    @Override
    public Integer insertTransferDetailTuLenhDeNghiDieuChuyen(List<TransferTransferDetail> transferDetails) {
        if (CollectionUtils.isEmpty(transferDetails)) {
            return 0;
        }
        return insertBatch(TransferTransferDetail.class,transferDetails);
    }

    @Override
    public Integer deleteTransferInfoByTransferOrderId(Integer transferOrderId) {
        if (Objects.nonNull(transferOrderId)) {
//            Map<String, Object> params = new HashMap<>();
//            String sql = "DELETE a \n" +
//                    "FROM card.wh_TransferInfo a \n" +
//                    "JOIN card.wh_TransferDetails b \n" +
//                    "ON a.transferDetailsID = b.TransferDetailsID \n" +
//                    "where b.TransferOrderID = :transferOrderId ";
//            params.put("transferOrderId", transferOrderId);
//            return updateList(sql, params);
            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("batchSize", batchSize)
                    .addValue("transferOrderId", transferOrderId);

            // Delete batch
            int totalDetail = 0;
            while (true) {
                int deleted = namedParameterJdbcTemplate.update(
                        "DELETE TOP (:batchSize) a " +
                                "   FROM card.wh_TransferInfo a " +
                                "   JOIN card.wh_TransferDetails b " +
                                "   ON a.transferDetailsID = b.TransferDetailsID " +
                                "   where b.TransferOrderID = :transferOrderId ", params);
                totalDetail += deleted;
                if (deleted == 0) break;
            }
            log.error("Đã xóa " +totalDetail + " wh_TransferInfo trong db");
            return totalDetail;
        }
        return 0;
    }

    @Override
    public List<TransferTransferDetail> getTransferDetailExistTemTag(List<String> temTags) throws SQLServerException {
        if (CollectionUtils.isEmpty(temTags)) {
            return Collections.emptyList();
        }

        // 1. Create TVP
        SQLServerDataTable tempTagTVP = new SQLServerDataTable();
        tempTagTVP.addColumnMetadata("TempTag", Types.NVARCHAR);

        // 2. Add data to TVP
        for (var temTag : temTags) {
            tempTagTVP.addRow(temTag);
        }

        // 3. Call Stored Procedure
        return jdbcTemplate.execute(
                (Connection con) -> {
                    PreparedStatement ps = con.prepareStatement("EXEC card.sp_GetExistingTransferDetails ?");
                    SQLServerPreparedStatement sqlPs = ps.unwrap(SQLServerPreparedStatement.class);
                    sqlPs.setStructured(1, "card.TransferDetailFilterTagTVP", tempTagTVP);
                    return ps;
                },
                (PreparedStatement ps) -> {
                    ResultSet rs = ps.executeQuery();
                    List<TransferTransferDetail> result = new ArrayList<>();
                    while (rs.next()) {
                        TransferTransferDetail d = new TransferTransferDetail();
                        d.setTransferDetailsId(rs.getInt("TransferDetailsID"));
                        d.setTransferOrderId(rs.getInt("TransferOrderID"));
                        d.setInventoryId(rs.getInt("InventoryId"));
                        d.setCode(rs.getString("Code"));
                        d.setName(rs.getString("Name"));
                        d.setNameCardPortal(rs.getString("NameCardPortal"));
                        d.setCommodityTypeCategoryId(rs.getInt("commodityTypeCategoryId"));
                        d.setQuantityOrder(rs.getInt("QuantityOrder"));
                        d.setQuantityTransfer(rs.getInt("QuantityTransfer"));
                        d.setStatus(rs.getInt("Status"));
                        d.setReceivingUnits(rs.getString("ReceivingUnits"));
                        d.setCodeReceivingUnits(rs.getString("CodeReceivingUnits"));
                        d.setTempTag(rs.getString("TempTag"));
                        d.setCurrentUnits(rs.getString("CurrentUnits"));
                        d.setCodeCurrentUnits(rs.getString("CodeCurrentUnits"));
                        d.setIssuingUnits(rs.getString("IssuingUnits"));
                        d.setCodeIssuingUnits(rs.getString("CodeIssuingUnits"));
                        d.setLocation(rs.getString("Location"));
                        d.setKeyMapping(rs.getString("KeyMapping"));
                        d.setDeleted(rs.getInt("Deleted"));
                        result.add(d);
                    }
                    return result;
                }
        );
    }

    @Override
    public List<DisposalInventory> layFullHangHoaTrongKhoTuMaLenhXuatDung(String code) {
        {
            if (Strings.isNotBlank(code)) {
                Map<String, Object> params = new HashMap<>();
                String sql = "  SELECT \n" +
                        " i.inventoryId as inventoryId,\n" +
                        " i.commodityTypeCategoryID as commodityTypeCategoryID,\n" +
                        " i.wareHouseID as warehouseID,\n" +
                        " i.GoodsReceiptNoteDetailID as goodsReceiptNoteDetailID,\n" +
                        " i.CommodityTypeCategoryIDL1 as commodityTypeCategoryIDL1,\n" +
                        " i.CommodityNameL1 as commodityNameL1,\n" +
                        " i.CommodityCodeL1 as commodityCodeL1,\n" +
                        " i.CommodityTypeCategoryIDL2 as commodityTypeCategoryIDL2,\n" +
                        " i.CommodityNameL2 as commodityNameL2,\n" +
                        " i.CommodityCodeL2 as commodityCodeL2,\n" +
                        " i.Quantity as quantity,\n" +
                        " i.exportquantity as exportquantity,\n" +
                        " i.UnitPrice as unitPrice,\n" +
                        " i.TotalAmount as totalAmount,\n" +
                        " i.InventoryParentId as inventoryParentId,\n" +
                        " i.CommodityCodeL0 as commodityCodeL0,\n" +
                        " i.active as active,\n" +
                        " i.NameCardPortal as nameCardPortal,\n" +
                        " i.InputCode as inputCode,\n" +
                        " i.Deleted as deleted,\n" +
                        " i.Version as version,\n" +
                        " i.CreatedBy as createdBy,\n" +
                        " i.CreatedDTG as createdDTG,\n" +
                        " i.UpdatedBy as updatedBy,\n" +
                        " i.UpdatedDTG as updatedDTG\n" +
                        " FROM card.wh_Inventory i\n" +
                        " WHERE EXISTS(SELECT 1 FROM \n" +
                        " card.wh_DisposalUsageDetails dud WHERE dud.Deleted = 0 AND dud.inventoryId = i.inventoryId \n" +
                        " AND dud.code = :code\n" +
                        " )\n" +
                        " UNION \n" +
                        " SELECT \n" +
                        " i.inventoryId as inventoryId,\n" +
                        " i.commodityTypeCategoryID as commodityTypeCategoryID,\n" +
                        " i.wareHouseID as warehouseID,\n" +
                        " i.GoodsReceiptNoteDetailID as goodsReceiptNoteDetailID,\n" +
                        " i.CommodityTypeCategoryIDL1 as commodityTypeCategoryIDL1,\n" +
                        " i.CommodityNameL1 as commodityNameL1,\n" +
                        " i.CommodityCodeL1 as commodityCodeL1,\n" +
                        " i.CommodityTypeCategoryIDL2 as commodityTypeCategoryIDL2,\n" +
                        " i.CommodityNameL2 as commodityNameL2,\n" +
                        " i.CommodityCodeL2 as commodityCodeL2,\n" +
                        " i.Quantity as quantity,\n" +
                        " i.exportquantity as exportquantity,\n" +
                        " i.UnitPrice as unitPrice,\n" +
                        " i.TotalAmount as totalAmount,\n" +
                        " i.InventoryParentId as inventoryParentId,\n" +
                        " i.CommodityCodeL0 as commodityCodeL0,\n" +
                        " i.active as active,\n" +
                        " i.NameCardPortal as nameCardPortal,\n" +
                        " i.InputCode as inputCode,\n" +
                        " i.Deleted as deleted,\n" +
                        " i.Version as version,\n" +
                        " i.CreatedBy as createdBy,\n" +
                        " i.CreatedDTG as createdDTG,\n" +
                        " i.UpdatedBy as updatedBy,\n" +
                        " i.UpdatedDTG as updatedDTG \n" +
                        " FROM card.wh_Inventory i\n" +
                        " WHERE EXISTS(SELECT 1 FROM \n" +
                        " card.wh_PublicationDetails pd WHERE pd.Deleted = 0 AND pd.inventoryId = i.inventoryId \n" +
                        " AND pd.code = :code ) \n" +
                        " UNION \n" +
                        " SELECT \n" +
                        " i.inventoryId as inventoryId,\n" +
                        " i.commodityTypeCategoryID as commodityTypeCategoryID,\n" +
                        " i.wareHouseID as warehouseID,\n" +
                        " i.GoodsReceiptNoteDetailID as goodsReceiptNoteDetailID,\n" +
                        " i.CommodityTypeCategoryIDL1 as commodityTypeCategoryIDL1,\n" +
                        " i.CommodityNameL1 as commodityNameL1,\n" +
                        " i.CommodityCodeL1 as commodityCodeL1,\n" +
                        " i.CommodityTypeCategoryIDL2 as commodityTypeCategoryIDL2,\n" +
                        " i.CommodityNameL2 as commodityNameL2,\n" +
                        " i.CommodityCodeL2 as commodityCodeL2,\n" +
                        " i.Quantity as quantity,\n" +
                        " i.exportquantity as exportquantity,\n" +
                        " i.UnitPrice as unitPrice,\n" +
                        " i.TotalAmount as totalAmount,\n" +
                        " i.InventoryParentId as inventoryParentId,\n" +
                        " i.CommodityCodeL0 as commodityCodeL0,\n" +
                        " i.active as active,\n" +
                        " i.NameCardPortal as nameCardPortal,\n" +
                        " i.InputCode as inputCode,\n" +
                        " i.Deleted as deleted,\n" +
                        " i.Version as version,\n" +
                        " i.CreatedBy as createdBy,\n" +
                        " i.CreatedDTG as createdDTG,\n" +
                        " i.UpdatedBy as updatedBy,\n" +
                        " i.UpdatedDTG as updatedDTG \n" +
                        " FROM card.wh_Inventory i\n" +
                        " WHERE EXISTS(SELECT 1 FROM card.wh_DcTransferDetailsPublication tdp\n" +
                        " JOIN card.wh_DisposalUsageDetails dud ON dud.DCTransferDetailsID = tdp.DCTransferDetailsId\n" +
                        " WHERE dud.Deleted = 0 AND tdp.Deleted = 0 AND tdp.ToIdPublication = i.inventoryId \n" +
                        " AND dud.code = :code)";
                params.put("code", code);
                return getList(sql, params, DisposalInventory.class);
            }
            return new ArrayList<>();
        }
    }

    @Override
    public Integer deleteFullDetailsDCTransferOrderId(TransferDCTransferOrder dCTransferOrder,
                                                      String clientMessageId,
                                                      String logError) {
        if (Objects.nonNull(dCTransferOrder) && Objects.nonNull(dCTransferOrder.getDcTransferOrderID())) {
            MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
//            Map<String, Object> params = new HashMap<>();
            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("batchSize", batchSize)
                    .addValue("dCTransferOrderID", dCTransferOrder.getDcTransferOrderID());

            // Delete batch
            // roll back hàng hóa nếu trót trừ kho



            // xóa pub trước
            int totalPublication = 0;
            while (true) {
                int deleted = namedParameterJdbcTemplate.update(
                        "DELETE TOP (:batchSize) a " +
                                "FROM card.wh_DcTransferDetailsPublication a " +
                                "WHERE EXISTS ( " +
                                "   SELECT 1 FROM card.wh_DCTransferDetails b " +
                                "   WHERE b.DCTransferDetailsID = a.DCTransferDetailsId " +
                                "   AND b.DCTransferOrderID = :dCTransferOrderID " +
                                ")",
                        params
                );
                totalPublication += deleted;
                if (deleted == 0) break;
            }
            log.error(logError + " đã xóa " +totalPublication + " wh_DcTransferDetailsPublication trong db");
            int totalDetail = 0;
            while (true) {
                int deleted = namedParameterJdbcTemplate.update(
                        "DELETE TOP (:batchSize) " +
                                "    FROM card.wh_DCTransferDetails " +
                                "    WHERE DCTransferOrderID = :dCTransferOrderID", params);
                totalDetail += deleted;
                if (deleted == 0) break;
            }
            log.error(logError + " đã xóa " +totalDetail + " wh_DCTransferDetails trong db");
            return totalDetail + totalPublication;
        }
        return 0;
    }

    @Override
    public List<TransferInfo> layTransferInfoTuIDLenhDeNghi(Integer transferOrderId) {
        if (Objects.nonNull(transferOrderId)) {
            Map<String, Object> params = new HashMap<>();
            String sql = "  SELECT \n" +
                    "   ti.transferInfoID as transferInfoID,\n" +
                    "   ti.transferDetailsID as transferDetailsID,\n" +
                    "   ti.customerCode as customerCode,\n" +
                    "   ti.customerName as customerName\n" +
                    "   FROM card.wh_TransferInfo ti\n" +
                    "   JOIN card.wh_TransferDetails td ON td.Deleted = 0 AND td.TransferDetailsID = ti.transferDetailsID\n" +
                    "   WHERE ti.Deleted = 0 AND td.TransferOrderID = :transferOrderId ";
            params.put("transferOrderId", transferOrderId);
            return getList(sql, params, TransferInfo.class);
        }
        return new ArrayList<>();
    }

    @Override
    public Integer insertCardImportExcelTransferOrder(List<CardImportExcelTransferOrder> cardImportExcelTransferOrders) {
        if (CollectionUtils.isEmpty(cardImportExcelTransferOrders)) {
            return 0;
        }
        return insertBatch(CardImportExcelTransferOrder.class,cardImportExcelTransferOrders);
    }

    @Override
    public Integer deleteCardImportExcelTransferOrder(Integer id, String code) {
        if (Strings.isBlank(code)) {
            return 0;
        }
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("batchSize", batchSize)
                .addValue("code", code);
        int totalDetail = 0;
        while (true) {
            int deleted = namedParameterJdbcTemplate.update(
                    "DELETE TOP (:batchSize) " +
                            "   FROM card.CardImportExcelTransferOrder " +
                            "   where code = :code ", params);
            totalDetail += deleted;
            if (deleted == 0) break;
        }
        log.error("Đã xóa " +totalDetail + " wh_CardImportExcelTransferOrder trong db");
        return totalDetail;
    }

    @Override
    public void streamDataCardImportExcelTransferOrder(String sql, String code,
                                                       RowCallbackHandler handler) {
//        jdbcTemplate.setFetchSize(batchSize);
        jdbcTemplate.query(con -> {
            PreparedStatement ps =
                    con.prepareStatement(sql,
                            ResultSet.TYPE_FORWARD_ONLY,
                            ResultSet.CONCUR_READ_ONLY);

            con.setAutoCommit(false);

            ps.setFetchSize(batchSize);
            ps.setString(1, code);
            return ps;
        }, handler);
    }

    @Override
    public List<ReportMonthResponse> getDataReportMonthSLDCDiChuaDongHoSo(List<Integer> warehouseIds, String startDate, String endDate) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
            SELECT 
                b.CommodityNameL2 AS commodityNameL2,
                b.CommodityCodeL2 AS commodityCodeL2,
                a.FromWarehouseId AS warehouseId,
                SUM(b.DCQuantityTransfer) AS slDCDiBiHold
            FROM Card.wh_DCTransferOrders a
            JOIN Card.wh_DCTransferDetails b 
                ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
            WHERE a.Status NOT IN (:statusHold)
                AND a.Deleted = 0
                AND a.FromWarehouseId IN (:warehouseIds)
            """;
        params.put("warehouseIds", warehouseIds);
        params.put("statusHold", GlobalConstant.STATUS_HOLD_INVENTORY);
        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
                AND a.UpdatedDTG BETWEEN :startDate AND :endDate
                """;
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
                AND a.UpdatedDTG >= :startDate
                """;
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
                AND a.UpdatedDTG <= :endDate
                """;
            params.put("endDate", endDate);
        }
        sql += """
            GROUP BY 
                b.CommodityNameL2,
                b.CommodityCodeL2,
                a.FromWarehouseId
            """;
        sql += """
                 UNION ALL
                SELECT
                                      CommondityName52 AS commodityNameL2,
                                      CommondityCode52 AS commodityCodeL2,
                                      FromWarehouseId AS warehouseId,
                                      SUM(ROUND(Ratio, 0)) AS slDCDiBiHold
                FROM (
                SELECT
                                      c.CommondityName52 ,
                                      c.CommondityCode52 ,
                                      a.FromWarehouseId ,
                                      a.code,
                                      SUM(ISNULL(c.Ratio,0)) AS Ratio
                                 FROM Card.wh_DCTransferOrders a
                                 JOIN Card.wh_DCTransferDetails b\s
                                     ON a.DCTransferOrderID = b.DCTransferOrderID AND b.Deleted = 0
                                JOIN Card.wh_DcTransferDetailsPublication c 
                                ON c.DCTransferDetailsId = b.DCTransferDetailsId AND c.Deleted = 0
                         WHERE a.Status NOT IN (:statusHold)
                             AND a.Deleted = 0
                             AND a.FromWarehouseId IN (:warehouseIds)
                         """;
        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
                AND a.UpdatedDTG BETWEEN :startDate AND :endDate
                """;
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
                AND a.UpdatedDTG >= :startDate
                """;
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
                AND a.UpdatedDTG <= :endDate
                """;
        }
        sql += """
                GROUP BY
                    c.CommondityName52,
                    c.CommondityCode52,
                    a.FromWarehouseId,
                    a.Code) total
                    GROUP BY
                    total.CommondityName52,
                    total.CommondityCode52,
                    total.FromWarehouseId
                """;

        return getList(sql, params, ReportMonthResponse.class);
    }

    @Override
    public List<ReportMonthResponse> getDataReportMonthSLXDTLChuaDongHoSo(List<Integer> warehouseIds, String startDate, String endDate) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
        SELECT 
            b.CommodityNameL2 AS commodityNameL2,
            b.CommodityCodeL2 AS commodityCodeL2,
            b.WarehouseID AS warehouseId,
            SUM(ISNULL(b.TotalUsedQuantity,0) + ISNULL(b.DisposalQuantity,0)) AS slXuatDungThanhLyBiHold
        FROM Card.wh_DisposalUsageOrders a
        JOIN Card.wh_DisposalUsageDetails b 
            ON a.code = b.code AND b.Deleted = 0
        WHERE a.Status NOT IN (:statusHold)
          AND a.Deleted = 0
          AND a.SaveDraft = 0
          AND b.WarehouseID IN (:warehouseIds)
        """;

        params.put("warehouseIds", warehouseIds);
        params.put("statusHold", GlobalConstant.STATUS_HOLD_INVENTORY);

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            """;
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
            AND a.UpdatedDTG >= :startDate
            """;
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG <= :endDate
            """;
            params.put("endDate", endDate);
        }

        sql += """
        GROUP BY 
            b.CommodityNameL2, 
            b.CommodityCodeL2, 
            b.WarehouseID
        """;
        sql +="""
            UNION ALL
            SELECT
                b.CommodityNameL2 AS commodityNameL2,
                b.CommodityCodeL2 AS commodityCodeL2,
                b.WarehouseID AS warehouseId,
                SUM(ISNULL(b.totalPublications,0) + ISNULL(b.QuantityUsed,0)) AS slXuatDungThanhLyBiHold
            FROM Card.wh_DisposalUsageOrders a
            JOIN Card.wh_PublicationDetails b
                ON a.code = b.code AND b.Deleted = 0
            WHERE a.Status NOT IN (:statusHold)
              AND a.Deleted = 0
              AND a.SaveDraft = 0
              AND b.WarehouseID IN (:warehouseIds)
                """;

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            """;
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
            AND a.UpdatedDTG >= :startDate
            """;
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG <= :endDate
            """;
        }

        sql += """
        GROUP BY
            b.CommodityNameL2,
            b.CommodityCodeL2,
            b.WarehouseID
        """;
        return getList(sql, params, ReportMonthResponse.class);
    }

    @Override
    public List<ReportMonthResponse> getDataAnPhamXuatDungTuDieuChuyen(List<Integer> warehouseIds, String startDate, String endDate) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
                SELECT
                    c.CommondityName52 AS commodityNameL2,
                    c.CommondityCode52 AS commodityCodeL2,
                    b.WarehouseID AS warehouseId,
                    SUM(ISNULL(c.Ratio,0)) AS slAnPhamXuatDungTuDC
                FROM Card.wh_DisposalUsageOrders a
                JOIN Card.wh_DisposalUsageDetails b ON a.code = b.code AND b.Deleted = 0
                JOIN Card.wh_DcTransferDetailsPublication c 
                ON c.DCTransferDetailsId = b.DCTransferDetailsId AND c.Deleted = 0
                WHERE a.Status = 12
                  AND a.Deleted = 0
                  AND a.SaveDraft = 0
                  AND b.WarehouseID IN (:warehouseIds)
                """;

        params.put("warehouseIds", warehouseIds);

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            """;
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
            AND a.UpdatedDTG >= :startDate
            """;
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG <= :endDate
            """;
            params.put("endDate", endDate);
        }
        sql += """
        GROUP BY 
            c.CommondityName52, 
            c.CommondityCode52, 
            b.WarehouseID
        """;
        return getList(sql, params, ReportMonthResponse.class);
    }

    @Override
    public List<ReportMonthResponse> getDataAnPhamXuatDungTuDieuChuyenChuaDongHoSo(List<Integer> warehouseIds, String startDate, String endDate) {
        if (CollectionUtils.isEmpty(warehouseIds)) {
            return new ArrayList<>();
        }

        Map<String, Object> params = new HashMap<>();

        String sql = """
                SELECT
                    c.CommondityName52 AS commodityNameL2,
                    c.CommondityCode52 AS commodityCodeL2,
                    b.WarehouseID AS warehouseId,
                    SUM(ISNULL(c.Ratio,0)) AS slAnPhamXuatDungTuDCBiHold
                FROM Card.wh_DisposalUsageOrders a
                JOIN Card.wh_DisposalUsageDetails b ON a.code = b.code AND b.Deleted = 0
                JOIN Card.wh_DcTransferDetailsPublication c 
                ON c.DCTransferDetailsId = b.DCTransferDetailsId AND c.Deleted = 0
                WHERE a.Status NOT IN (:statusHold)
                  AND a.Deleted = 0
                  AND a.SaveDraft = 0
                  AND b.WarehouseID IN (:warehouseIds)
                """;

        params.put("warehouseIds", warehouseIds);
        params.put("statusHold", GlobalConstant.STATUS_HOLD_INVENTORY);

        if (Strings.isNotBlank(startDate) && Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG BETWEEN :startDate AND :endDate
            """;
            params.put("startDate", startDate);
            params.put("endDate", endDate);
        } else if (Strings.isNotBlank(startDate)) {
            sql += """
            AND a.UpdatedDTG >= :startDate
            """;
            params.put("startDate", startDate);
        } else if (Strings.isNotBlank(endDate)) {
            sql += """
            AND a.UpdatedDTG <= :endDate
            """;
            params.put("endDate", endDate);
        }
        sql += """
        GROUP BY 
            c.CommondityName52, 
            c.CommondityCode52, 
            b.WarehouseID
        """;
        return getList(sql, params, ReportMonthResponse.class);
    }

    @Override
    public Integer capTransferDetailStatus(Long transferOrderId, Integer status) {
        if (Objects.nonNull(transferOrderId) && Objects.nonNull(status)) {
            String sql = "UPDATE TOP (:batchSize) td            \n" +
                    "SET td.Status = :status \n" +
                    "FROM card.wh_TransferDetails td \n"+
                    "    WHERE td.TransferOrderID = :transferOrderId \n" +
                    "    AND td.Deleted = 0 AND Status <> :status";
            int total = 0;
            int updated;
            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("batchSize", batchSize)
                    .addValue("transferOrderId", transferOrderId)
                    .addValue("status", status);

            while (true) {
                updated = namedParameterJdbcTemplate.update(sql, params);
                total += updated;
                if (updated == 0) break;
            }

            return total;
        }
        return 0;
    }

    @Override
    public Integer capToInventoryIDDetailsTheoIdLenhDC(Integer dcTransferOrderId) {
        if (Objects.nonNull(dcTransferOrderId) ) {
            String sql = " UPDATE TOP (:batchSize) dctd " +
                    " SET dctd.ToInventoryID = wi.inventoryId\n" +
                    " FROM card.wh_DCTransferDetails dctd " +
                    " JOIN card.wh_Inventory wI ON dctd.InventoryID = TRY_CONVERT(INT, wi.KeyMapping) " +
                    " JOIN card.wh_DCTransferOrders dco ON dco.DCTransferOrderID = dctd.DCTransferOrderID " +
                    " AND dco.code = wi.InputCode " +
                    " WHERE dctd.Deleted = 0  " +
                    " AND (dctd.ToInventoryID is null OR dctd.ToInventoryID<>wi.inventoryId) " +
                    " AND dco.DCTransferOrderID = :dcTransferOrderId";
            int total = 0;
            int updated;
            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("batchSize", batchSize)
                    .addValue("dcTransferOrderId", dcTransferOrderId);

            while (true) {
                updated = namedParameterJdbcTemplate.update(sql, params);
                total += updated;
                if (updated == 0) break;
            }

            return total;
        }
        return 0;
    }

    @Override
    public Integer capToIdPublicationTheoIdLenhDC(Integer dcTransferOrderId) {
        if (Objects.nonNull(dcTransferOrderId) ) {
            String sql = """
                    UPDATE TOP (:batchSize) dp
                    SET dp.ToIdPublication = wi.inventoryId
                    FROM card.wh_DcTransferDetailsPublication dp
                    JOIN card.wh_Inventory wI ON dp.IdPublication = TRY_CONVERT(INT, wi.KeyMapping)
                    JOIN card.wh_DCTransferDetails dctd ON dp.DCTransferDetailsId = dctd.DCTransferDetailsID
                    JOIN card.wh_DCTransferOrders dco ON dco.DCTransferOrderID = dctd.DCTransferOrderID 
                    AND dco.code = wi.InputCode
                    WHERE dctd.Deleted = 0
                    AND (dp.ToIdPublication is null OR dp.ToIdPublication<>wi.inventoryId)
                    AND dco.DCTransferOrderID = :dcTransferOrderId
                """;
            int total = 0;
            int updated;
            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("batchSize", batchSize)
                    .addValue("dcTransferOrderId", dcTransferOrderId);

            while (true) {
                updated = namedParameterJdbcTemplate.update(sql, params);
                total += updated;
                if (updated == 0) break;
            }

            return total;
        }
        return 0;
    }
}
