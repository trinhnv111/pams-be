package com.smart.transfer.repository.custom.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;
import com.smart.common.utils.CardSchemaBaseRepository;
import com.smart.transfer.model.dto.TransferDetailGeneralInformationDTO;
import com.smart.transfer.model.request.TransferDetailSearchRequest;
import com.smart.transfer.repository.custom.TransferDetailRepositoryCustom;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Repository
@RequiredArgsConstructor
public class TransferDetailRepositoryCustomImpl extends CardSchemaBaseRepository implements TransferDetailRepositoryCustom {
    @Override
    public Page<TransferDetailGeneralInformationDTO> search(TransferDetailSearchRequest request) {
        StringBuilder query = new StringBuilder();
        Map<String, Object> params = new HashMap<>();

        query.append(" SELECT  ")
                .append(" ctc.BreadCrumbCode as breadCrumbCode, ")
                .append(" ctc.Name as name, ")
                .append(" td.CommodityTypeCategoryId as commodityTypeCategoryId, ")
                .append(" td.TransferDetailsId as transferDetailsId, ")
                .append(" STUFF(( ")
                .append("    SELECT DISTINCT ',' + CAST(inv.InventoryParentId AS VARCHAR(20)) ")
                .append("    FROM card.wh_TransferInventoryContract tic ")
                .append("    JOIN card.wh_Inventory inv ON inv.inventoryId = tic.InventoryID ")
                .append("    WHERE tic.TransferDetailsID = td.TransferDetailsId ")
                .append("    AND tic.Deleted = 0 ")
                .append("    FOR XML PATH('') ")
                .append(" ), 1, 1, '') as inventoryParentId, ")
                .append(" td.QuantityOrder as quantityOrder, ")
                .append(" ISNULL(( ")
                .append("    SELECT SUM(i.Quantity) ")
                .append("    FROM card.wh_Inventory i ")
                .append("    JOIN card.wh_TransferOrders tfo ON tfo.TransferOrderID = td.TransferOrderID ")
                .append("    WHERE i.CommodityTypeCategoryID = td.CommodityTypeCategoryId ")
                .append("    AND i.wareHouseID = tfo.FromWarehouseID ")
                .append("    AND i.Deleted = 0 ")
                .append(" ), 0) as quantityInventory, ")
                .append(" STUFF(( ")
                .append("    SELECT ',' + CAST(it2.Tag AS VARCHAR(20)) ")
                .append("    FROM card.wh_InventoryTags it2 ")
                .append("    WHERE it2.transferDetailsId = td.transferDetailsId ")
                .append("    AND it2.Deleted = 0 ")
                .append("    FOR XML PATH('') ")
                .append(" ), 1, 1, '') as inventoryTag ")
                .append(" FROM card.wh_TransferDetails td ")
                .append(" LEFT JOIN card.wh_CommodityTypeCategory ctc ")
                .append(" ON ctc.CommodityTypeCategoryID = td.CommodityTypeCategoryID ")
                .append(" LEFT JOIN card.wh_TransferOrders tfo ")
                .append(" ON tfo.TransferOrderID = td.TransferOrderID ")
                .append(" WHERE td.Deleted = 0 ");

        if (request.getTransferOrderId() != null) {
            query.append(" AND td.TransferOrderID = :transferOrderId ");
            params.put("transferOrderId", request.getTransferOrderId());
        }

        if (StringUtils.isNotBlank(request.getSearchText())) {
            query.append(" AND ( ctc.BreadCrumbCode LIKE :searchText ")
                    .append(" OR ctc.Name LIKE :searchText ")
                    .append(" OR CAST(td.QuantityOrder AS NVARCHAR) LIKE :searchText ) ");
            params.put("searchText", appendLikeExpression(request.getSearchText()));
        }

        log.info("Search query: {}", query);
        log.info("Parameters: {}", params);

        return getListPagination(query.toString(), params, request, TransferDetailGeneralInformationDTO.class, "breadCrumbCode DESC");
    }
}