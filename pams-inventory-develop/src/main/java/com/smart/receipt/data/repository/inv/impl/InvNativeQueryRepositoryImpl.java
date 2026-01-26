package com.smart.receipt.data.repository.inv.impl;

import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.receipt.data.entity.inv.report.ViewGoodsReceiptCard;
import com.smart.receipt.data.model.request.inv.InvReportRequest;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import com.smart.common.utils.CardSchemaBaseRepository;
import com.smart.receipt.data.dto.InvGoodsReceiptNoteDetailCustom;
import com.smart.receipt.data.repository.inv.InvNativeQueryRepository;

import java.time.LocalDateTime;
import java.util.*;

@Component
public class InvNativeQueryRepositoryImpl extends CardSchemaBaseRepository implements InvNativeQueryRepository {


    @Override
    public List<InvGoodsReceiptNoteDetailCustom> getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(List<Long> ids, Integer contractId) {
        Map<String, Object> params = new HashMap<>();
        String sql = " SELECT \n" +
                " b.AssignmentID as assignmentID \n" +
                " ,b.AssignmentCode as assignmentCode \n" +
                " ,a.GoodsReceiptNoteID as goodsReceiptNoteID \n" +
                " ,a.Code as code \n" +
                " ,a.ContractID as contractID \n" +
                " ,a.ContractNo as contractNo \n" +
                " ,a.Deleted as deleted \n" +
                " ,a.Status as status \n" +
                "   FROM card.wh_GoodsReceiptNote a \n" +
                "   JOIN card.wh_GoodsReceiptNoteDetail b ON a.GoodsReceiptNoteID = b.GoodsReceiptNoteID \n" +
                "   Where a.Status <> 13 \n" +
                "   and a.Deleted = 0 \n" +
                "   and a.ContractID = :contractId \n" +
                "   and b.AssignmentID in (:ids) \n" +
                "   ORDER BY a.GoodsReceiptNoteID desc ";
        params.put("contractId", contractId);
        params.put("ids", ids);
        return getList(sql, params, InvGoodsReceiptNoteDetailCustom.class);
    }

    @Override
    public List<InvGoodsReceiptNoteDetailCustom> getListGoodsReceiptNoteDetailActiveByContractId(Integer contractId) {
        Map<String, Object> params = new HashMap<>();
        String sql = " SELECT \n" +
                " b.AssignmentID as assignmentID \n" +
                " ,b.AssignmentCode as assignmentCode \n" +
                " ,a.GoodsReceiptNoteID as goodsReceiptNoteID \n" +
                " ,a.Code as code \n" +
                " ,a.ContractID as contractID \n" +
                " ,a.ContractNo as contractNo \n" +
                " ,a.Deleted as deleted \n" +
                " ,a.Status as status \n" +
                "   FROM card.wh_GoodsReceiptNote a \n" +
                "   JOIN card.wh_GoodsReceiptNoteDetail b ON a.GoodsReceiptNoteID = b.GoodsReceiptNoteID \n" +
                "   Where a.Status <> 13 \n" +
                "   and a.Deleted = 0 \n" +
                "   and a.ContractID = :contractId \n" +
                "   ORDER BY a.GoodsReceiptNoteID desc ";
        params.put("contractId", contractId);
        return getList(sql, params, InvGoodsReceiptNoteDetailCustom.class);
    }

    @Override
    public List<ViewGoodsReceiptCard> getReceiptCards(InvReportRequest request) {
        if (Objects.nonNull(request) && Objects.nonNull(request.getFromDate())
                && Objects.nonNull(request.getToDate())) {

            // Tạo khoảng thời gian
            LocalDateTime fromDateTime = request.getFromDate().atStartOfDay();
            LocalDateTime toDateTime = request.getToDate().plusDays(1).atStartOfDay();      // nhảy lên đầu ngày tiếp theo
            Map<String, Object> params = new HashMap<>();
            StringBuilder sqlBuilder = new StringBuilder();
            sqlBuilder.append("SELECT \n" +
                    "wI.inventoryId as id\n" +
                    ",wI.CreatedDTG as ngayNhap\n" +
                    ",N'Nhập mới từ NCC' as hinhThuc\n" +
                    ",N'NCC' as hinhThucCode\n" +
                    ",loaiThe.CommonName as loaiThe\n" +
                    ",loaiThe.CommonCode as loaiTheCode\n" +
                    ",loaiSP.CommonName as loaiSanPham\n" +
                    ",loaiSP.CommonCode as loaiSanPhamCode\n" +
                    ",wAP.CommodityNameL2 as tenPhoi\n" +
                    ",wAP.CommodityCodeL2 as tenPhoiCode\n" +
                    ",wCTC.BreadCrumbName as chatLieu\n" +
                    ",wCTC.BreadCrumbCode as chatLieuCode\n" +
                    ",wGRN.ContractNo as soHopDong\n" +
                    ",wGRN.SyncDate as ngayHopDong\n" +
                    ",wGRN.SupplierName as nhaCungCap\n" +
                    ",wAP.TotalQuantity as slTheoHd\n" +
                    ",wAP.UnitPrice as donGiaTheoHd\n" +
                    ",wAP.TotalQuantity as slThucTe\n" +
                    ",ISNULL(wAP.TotalQuantity,0)*ISNULL(wAP.UnitPrice,0) as thanhTienThucTe\n" +
                    "FROM card.wh_Inventory wI\n" +
                    "JOIN card.wh_GoodsReceiptNoteDetail wGRND ON wI.GoodsReceiptNoteDetailID = wGRND.GoodsReceiptNoteDetailID and wGRND.Deleted = 0\n" +
                    "JOIN card.wh_GoodsReceiptNote wGRN ON wGRND.GoodsReceiptNoteID = wGRN.GoodsReceiptNoteID AND wGRN.Deleted = 0 AND wGRN.Status = 12\n" +
                    "JOIN card.wh_AssignmentProduct wAP ON wAP.GoodsReceiptNoteCode = wGRN.Code \n" +
                    "AND wAP.AssignmentProductID = wGRND.AssignmentProductID AND wAP.Deleted = 0\n" +
                    "JOIN card.wh_CommodityTypeCategory wCTC ON wCTC.Code = wAP.CommodityCodeL2\n" +
                    "LEFT JOIN card.wh_Common_Card loaiThe ON loaiThe.CommonCode = wCTC.CardGroup\n" +
                    "LEFT JOIN card.wh_Common_Card loaiSP ON loaiSP.CommonCode = wCTC.CardIssuer\n" +
                    "where 1=1 \n" +
                    " AND wI.CreatedDTG >= :fromDateTime  AND wI.createdDTG < :toDateTime \n" );
            params.put("fromDateTime", fromDateTime);
            params.put("toDateTime", toDateTime);
            sqlBuilder.append(" AND wI.InputCode LIKE CONCAT(:inputCode,'%') \n" );
            params.put("inputCode", GlobalConstant.NHAP_KHO_PREFIX);
            if (CollectionUtils.isNotEmpty(request.getTypeCard())) {
                sqlBuilder.append("  AND wCTC.CardGroup IN (:lstCardGroup) \n");
                params.put("lstCardGroup", request.getTypeCard());
            }
            if (CollectionUtils.isNotEmpty(request.getTypeProduct())) {
                sqlBuilder.append("  AND wCTC.CardIssuer IN (:lstCardIssuer) \n");
                params.put("lstCardIssuer", request.getTypeProduct());
            }
            if (CollectionUtils.isNotEmpty(request.getInputForm())) {

            }
            if (CollectionUtils.isNotEmpty(request.getMaterial())) {

            }
            if (CollectionUtils.isNotEmpty(request.getCardName())) {
                sqlBuilder.append("  AND wI.CommodityCodeL2 IN (:lstCommodityCodeL2) \n");
                params.put("lstCommodityCodeL2", request.getCardName());
            }

            sqlBuilder.append("   ORDER BY wI.CreatedDTG desc ");
            return getList(sqlBuilder.toString(), params, ViewGoodsReceiptCard.class);
        }
        return new ArrayList<>();
    }
}
