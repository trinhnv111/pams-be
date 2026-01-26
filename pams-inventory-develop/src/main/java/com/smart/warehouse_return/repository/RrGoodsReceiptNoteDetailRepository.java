package com.smart.warehouse_return.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.warehouse_return.entity.RrGoodsReceiptNoteDetail;

import java.util.List;

@Repository
public interface RrGoodsReceiptNoteDetailRepository extends JpaRepository<RrGoodsReceiptNoteDetail, Integer> {
    @Query(value = "select gd.AssignmentCode " +
            "from card.wh_GoodsReceiptNoteDetail gd " +
            "         join card.wh_GoodsReceiptNote g on gd.GoodsReceiptNoteID = g.GoodsReceiptNoteID " +
            "    and g.Deleted = 0 and gd.Deleted = 0 and g.Status = 12 and g.ContractNo = :contractNo", nativeQuery = true)
    List<String> findAssigmentCodeByContractNo(@Param("contractNo") String contractNo);
    @Query("SELECT gd FROM RrGoodsReceiptNoteDetail gd " +
            "JOIN RrGoodsreceiptNote g ON gd.goodsReceiptNoteID = g.id " +
            "JOIN RrAssignmentProduct ap ON gd.assignmentProductID = ap.assignmentProductId " +
            "WHERE g.deleted = 0 AND gd.deleted = 0 AND " +
            "ap.commodityCodeL2 = :commodityCode AND g.status = :status " +
            "ORDER BY g.createdDTG DESC")
    List<RrGoodsReceiptNoteDetail> findLatestByStatusAndCommodityCode(
            @Param("status") Integer status,
            @Param("commodityCode") String commodityCode);
}
