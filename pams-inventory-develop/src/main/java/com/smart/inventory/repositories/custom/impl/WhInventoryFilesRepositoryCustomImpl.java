package com.smart.inventory.repositories.custom.impl;

import com.smart.constants.Constant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Repository;
import com.smart.client.exceptions.ApplicationException;
import com.smart.common.utils.CardSchemaBaseRepository;
import com.smart.inventory.dto.request.ConditionExportInventory;
import com.smart.inventory.dto.request.SearchWhInventoryFileRequest;
import com.smart.inventory.dto.response.ExportWarehouseInventoryResponse;
import com.smart.inventory.dto.response.InventoryAttachmentFileDto;
import com.smart.inventory.dto.response.InventoryFileResponse;
import com.smart.inventory.repositories.custom.WhInventoryFilesRepositoryCustom;
import com.smart.inventory.utils.InventoryUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
@Slf4j
public class WhInventoryFilesRepositoryCustomImpl extends CardSchemaBaseRepository implements WhInventoryFilesRepositoryCustom {

    public String getSeqGenerateCode(String dataKey) {
        if (StringUtils.isBlank(dataKey)) {
            log.error("dataKey is empty");
            throw new ApplicationException();
        }
        log.info("dataKey {}", dataKey);
        try {
            MapSqlParameterSource parameters = new MapSqlParameterSource();
            parameters.addValue("DataType", "card.wh_MaKiemKe");
            parameters.addValue("DataKey", dataKey);
            Object rs = callProcedure("SP_GENERATENEWSEQ", parameters).get("Seq");
            return rs.toString();
        } catch (Exception ex) {
            log.error("error getSeqGenerateBucketCode: {}", ex.getMessage());
            throw new ApplicationException();
        }
    }

    @Override
    public Page<InventoryFileResponse> search(SearchWhInventoryFileRequest request) {

        Map<String, Object> params = new HashMap<>();
        String sql = """
                SELECT wif.WAREHOUSE_NAME as warehouseName,
                       wif.WAREHOUSE_CODE as warehouseCode,
                       wif.CHECK_LEAD     as checkLead,
                       wif.CHECK_DATE     as checkDate,
                       wif.CLOSE_DATE     as closeDate,
                       wif.TYPE           as type,
                       wif.STATUS         as status,
                       wif.ID as id
                FROM card.wh_INVENTORY_FILES wif
                WHERE (1 = 1)
                  AND (
                          CASE
                              WHEN wif.CHECK_DATE >= CONVERT(DATETIME, :checkDate, 120)
                                  THEN wif.CHECK_DATE
                              ELSE CONVERT(DATETIME, :checkDate, 120)
                              END
                          ) <= (
                          CASE
                              WHEN wif.CLOSE_DATE <= CONVERT(DATETIME, :closeDate, 120)
                                  THEN wif.CLOSE_DATE
                              ELSE CONVERT(DATETIME, :closeDate, 120)
                              END
                          )
                """;

        params.put("checkDate", InventoryUtils.convertToLocalDateTimeToDate(
                request.getCheckDate() == null ? LocalDateTime.of(1753, 1, 1, 0, 0)
                        : request.getCheckDate().toLocalDate().atStartOfDay()));
        params.put("closeDate", InventoryUtils.convertToLocalDateTimeToDate(
                request.getCloseDate() == null ? LocalDateTime.of(9999, 12, 31, 23, 59)
                        : request.getCloseDate().toLocalDate().atStartOfDay()));

        if (request.getType() != null) {
            params.put("type", request.getType());
            sql += " AND wif.TYPE = :type";
        }

        if (request.getWarehouseCode() != null) {
            sql += " AND (wif.WAREHOUSE_CODE like :warehouseCode OR wif.WAREHOUSE_NAME like :warehouseCode)";
            params.put("warehouseCode", appendLikeExpression(request.getWarehouseCode()));
        }

        if (request.getCheckLead() != null) {
            sql += " AND (wif.CHECK_LEAD like :checkLead)";
            params.put("checkLead", appendLikeExpression(request.getCheckLead()));
        }

        if (request.getStatus() != null) {
            sql += " AND (wif.STATUS = :status)";
            params.put("status", request.getStatus());
        }

        return getListPagination(sql, params, request, InventoryFileResponse.class);
    }

    @Override
    public List<ExportWarehouseInventoryResponse> exportWarehouseInventory(ConditionExportInventory conditionExportInventory) {

        Map<String, Object> params = new HashMap<>();
        String sql = """
                select wi.wareHouseID,
                       wi.CommodityCodeL1         as commodityCategoryLevel1Code,
                       wi.CommodityNameL1            commodityCategoryLevel1Name,
                       wi.CommodityCodeL2         as commodityCategoryLevel2Code,
                       wi.CommodityNameL2            commodityCategoryLevel2Name,
                       wCTC.Unit                  as unit,
                       wCTC.ParentID                  as parentId,
                       wi.UnitPrice               as bqUnitPrice,
                       wi.Quantity                as quantity,
                       wi.Quantity * wi.UnitPrice as amount,
                       wi.CommodityCodeL0         as commodityCategoryLevel0Code,
                       wW.OrganizationID          as organizationId,
                       wW.Name                    as warehouseName,
                       wW.Code                    as warehouseCode
                from card.wh_Inventory wi
                         LEFT JOIN card.wh_CommodityTypeCategory wCTC ON wi.CommodityCodeL2 = wCTC.Code AND wCTC.Deleted = 0
                         LEFT JOIN card.wh_Warehouse wW ON wi.wareHouseID = wW.WarehouseID
                where wi.Active = 1
                """;

        if (conditionExportInventory.getWarehouseId() != null) {
            sql += " AND wi.wareHouseID IN (:warehouseID)";
            params.put("warehouseID", conditionExportInventory.getWarehouseId());
        }

        if (conditionExportInventory.getCommodityCode() != null
                && !conditionExportInventory.getCommodityCode().isEmpty()) {
            sql += " AND wi.CommodityCodeL2 IN (:categoryCode)";
            params.put("categoryCode", conditionExportInventory.getCommodityCode());
        }

        return getList(sql, params, ExportWarehouseInventoryResponse.class);
    }
    @Override
    public List<ExportWarehouseInventoryResponse> exportWarehouseInventory1(ConditionExportInventory conditionExportInventory) {

        Map<String, Object> params = new HashMap<>();
        String sql = """
                  select wi.CommodityCodeL2 as commodityCategoryLevel2Code,
                       wi.CommodityNameL2 as commodityCategoryLevel2Name,
                       sum (wi.Quantity - wi.exportquantity) as quantity
                from card.wh_Inventory wi
                where wi.Active = 'true' and wi.Deleted = 0
                """;

        if (conditionExportInventory.getWarehouseId() != null) {
            sql += " AND wi.wareHouseID IN (:warehouseID)";
            params.put("warehouseID", conditionExportInventory.getWarehouseId());
        }

        if (conditionExportInventory.getCommodityCode() != null
                && !conditionExportInventory.getCommodityCode().isEmpty()) {
            sql += " AND wi.CommodityCodeL2 IN (:categoryCode)";
            params.put("categoryCode", conditionExportInventory.getCommodityCode());
        }
        sql += "group by wi.CommodityCodeL2, wi.CommodityNameL2";

        return getList(sql, params, ExportWarehouseInventoryResponse.class);
    }
    @Override
    public List<InventoryAttachmentFileDto> findAttachmentById(Integer id, Integer type) {
        Map<String, Object> params = new HashMap<>();
        String sql = """
                SELECT wA.FileName as fileName,
                       wA.CreatedBy as uploadUser,
                       wA.CreatedDTG as uploadDate,
                       wA.Status as status,
                       wA.Adm_AttachmentID as admAttachmentId,
                       wA.Type as type,
                       wA.AttachmentID as id
                FROM card.wh_INVENTORY_FILES wif
                         LEFT JOIN card.wh_Attachment wA ON wif.ID = wA.RefID
                WHERE wA.RefID = :id and wA.Deleted = 0 and wA.Code = :code
                """;
        params.put("id", id);
        params.put("code", Constant.InventoryFileType.findByType(type).getRefType().toString());
        return getList(sql, params, InventoryAttachmentFileDto.class);
    }
}
