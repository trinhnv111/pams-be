package com.smart.warehouse.repository.custom.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;
import com.smart.common.utils.CardSchemaBaseRepository;
import com.smart.warehouse.model.request.GoodsReceiptNoteDetailSearchRequest;
import com.smart.warehouse.model.response.GoodsReceiptNoteDetailResponse;
import com.smart.warehouse.repository.custom.GoodsReceiptNoteDetailRepositoryCustom;

import java.util.HashMap;
import java.util.Map;

@Repository
@RequiredArgsConstructor
@Slf4j
public class GoodsReceiptNoteDetailRepositoryCustomImpl extends CardSchemaBaseRepository implements GoodsReceiptNoteDetailRepositoryCustom {

    @Override
    public Page<GoodsReceiptNoteDetailResponse> search(GoodsReceiptNoteDetailSearchRequest request) {
        StringBuilder query = new StringBuilder();
        Map<String, Object> params = new HashMap<>();

        // Log request
        log.info("Search request - GoodsReceiptNoteId: {}, SearchText: {}",
                request.getGoodsReceiptNoteId(), request.getSearchText());

        query.append(" SELECT DISTINCT ")
                .append(" ap.CommodityTypeCategoryIDL1 as commodityTypeCategoryIdL1, ")
                .append(" ap.CommodityCodeL1 as commodityCodeL1, ")
                .append(" ctc1.Name as commodityNameL1, ")
                .append(" ap.CommodityTypeCategoryIDL2 as commodityTypeCategoryIdL2, ")
                .append(" ap.CommodityCodeL2 as commodityCodeL2, ")
                .append(" ctc2.Name as commodityNameL2, ")
                .append(" grnd.SupplierID as supplierId, ")
                .append(" grnd.SupplierName as supplierName, ")
                // Lấy tổng số lượng theo biên bản
                .append(" (SELECT SUM(ap2.TotalQuantity) FROM card.wh_AssignmentProduct ap2 WHERE ap2.AssignmentID = grnd.AssignmentID AND ap2.CommodityCodeL2 = ap.CommodityCodeL2 AND ap2.Deleted = 0) as handoverQuantity, ")
                // Lấy tổng thành tiền trước VAT theo biên bản
                .append(" (SELECT SUM(ap2.TotalQuantity * ap2.UnitPrice) FROM card.wh_AssignmentProduct ap2 WHERE ap2.AssignmentID = grnd.AssignmentID AND ap2.CommodityCodeL2 = ap.CommodityCodeL2 AND ap2.Deleted = 0) as totalAmountBeforeVat, ")
                // Tính đơn giá trước VAT = Thành tiền / Số lượng
                .append(" CAST(")
                .append("   CASE ")
                .append("     WHEN (SELECT SUM(ap2.TotalQuantity) FROM card.wh_AssignmentProduct ap2 WHERE ap2.AssignmentID = grnd.AssignmentID AND ap2.CommodityCodeL2 = ap.CommodityCodeL2 AND ap2.Deleted = 0) > 0 ")
                .append("     THEN (SELECT SUM(ap2.TotalQuantity * ap2.UnitPrice) FROM card.wh_AssignmentProduct ap2 WHERE ap2.AssignmentID = grnd.AssignmentID AND ap2.CommodityCodeL2 = ap.CommodityCodeL2 AND ap2.Deleted = 0) / ")
                .append("          (SELECT SUM(ap2.TotalQuantity) FROM card.wh_AssignmentProduct ap2 WHERE ap2.AssignmentID = grnd.AssignmentID AND ap2.CommodityCodeL2 = ap.CommodityCodeL2 AND ap2.Deleted = 0) ")
                .append("     ELSE 0 ")
                .append("   END AS decimal(18,2)")
                .append(" ) as priceBeforeVat, ")
                .append(" ap.VAT as vat, ")
                // Thông tin thực nhận
                .append(" SUM(grnd.QuantityReceived) as actualReceivedQuantity, ")
                // Tính thành tiền thực nhận = số lượng thực nhận * đơn giá trước VAT
                .append(" CAST(SUM(grnd.QuantityReceived) * ")
                .append("   CASE ")
                .append("     WHEN (SELECT SUM(ap2.TotalQuantity) FROM card.wh_AssignmentProduct ap2 WHERE ap2.AssignmentID = grnd.AssignmentID AND ap2.CommodityCodeL2 = ap.CommodityCodeL2 AND ap2.Deleted = 0) > 0 ")
                .append("     THEN (SELECT SUM(ap2.TotalQuantity * ap2.UnitPrice) FROM card.wh_AssignmentProduct ap2 WHERE ap2.AssignmentID = grnd.AssignmentID AND ap2.CommodityCodeL2 = ap.CommodityCodeL2 AND ap2.Deleted = 0) / ")
                .append("          (SELECT SUM(ap2.TotalQuantity) FROM card.wh_AssignmentProduct ap2 WHERE ap2.AssignmentID = grnd.AssignmentID AND ap2.CommodityCodeL2 = ap.CommodityCodeL2 AND ap2.Deleted = 0) ")
                .append("     ELSE 0 ")
                .append("   END AS decimal(18,4)")
                .append(" ) as actualTotalBeforeVat, ")
                // Các trường tham chiếu
                .append(" grnd.GoodsReceiptNoteID as goodsReceiptNoteId, ")
                .append(" MIN(grnd.GoodsReceiptNoteDetailID) as goodsReceiptNoteDetailId, ")
                .append(" MIN(grnd.AssignmentID) as assignmentId, ")
                .append(" MIN(grnd.Status) as status, ")
                .append(" MIN(grnd.Type) as type, ")
                .append(" MIN(grnd.AssignmentCode) as assignmentCode, ")
                .append(" MIN(grnd.SignDTG) as signDTG, ")
                .append(" MIN(grnd.AssignmentProductID) as assignmentProductId ")
                .append(" FROM card.wh_GoodsReceiptNote grn ")
                .append(" JOIN card.wh_GoodsReceiptNoteDetail grnd ON grn.GoodsReceiptNoteID = grnd.GoodsReceiptNoteID ")
                .append(" LEFT JOIN card.wh_AssignmentProduct ap ON grnd.AssignmentID = ap.AssignmentID AND ap.Deleted = 0 ")
                .append(" LEFT JOIN card.wh_CommodityTypeCategory ctc1 ON ap.CommodityTypeCategoryIDL1 = ctc1.CommodityTypeCategoryID ")
                .append(" LEFT JOIN card.wh_CommodityTypeCategory ctc2 ON ap.CommodityTypeCategoryIDL2 = ctc2.CommodityTypeCategoryID ")
                .append(" WHERE 1=1 ")
                .append(" AND grn.Deleted = 0 ")
                .append(" AND grnd.Deleted = 0 ");

        if (request.getGoodsReceiptNoteId() != null) {
            query.append(" AND grn.GoodsReceiptNoteID = :goodsReceiptNoteId ");
            params.put("goodsReceiptNoteId", request.getGoodsReceiptNoteId());
        }

        if (StringUtils.isNotBlank(request.getSearchText())) {
            query.append(" AND ( grnd.AssignmentCode LIKE :searchText ")
                    .append(" OR grnd.SupplierName LIKE :searchText ")
                    .append(" OR ctc1.Name LIKE :searchText ")
                    .append(" OR ctc2.Name LIKE :searchText ")
                    .append(" OR CONCAT(ap.CommodityCodeL1, ' > ', ap.CommodityCodeL2) LIKE :searchText ")
                    .append(" OR ap.CommodityCodeL1 LIKE :searchText ")
                    .append(" OR ap.CommodityCodeL2 LIKE :searchText ) ");
            params.put("searchText", appendLikeExpression(request.getSearchText()));
        }

        query.append(" GROUP BY ")
                .append(" ap.CommodityTypeCategoryIDL1, ")
                .append(" ap.CommodityCodeL1, ")
                .append(" ctc1.Name, ")
                .append(" ap.CommodityTypeCategoryIDL2, ")
                .append(" ap.CommodityCodeL2, ")
                .append(" ctc2.Name, ")
                .append(" grnd.SupplierID, ")
                .append(" grnd.SupplierName, ")
                .append(" ap.VAT, ")
                .append(" grnd.GoodsReceiptNoteID, ")
                .append(" grnd.AssignmentID ");

        System.out.println("Query : " + query);
        return getListPagination(query.toString(), params, request, GoodsReceiptNoteDetailResponse.class, "commodityCodeL1, commodityCodeL2");
    }
}