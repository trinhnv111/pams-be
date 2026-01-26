package com.smart.receipt.data.repository.inv;

import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.receipt.data.entity.inv.InvAssignment;

import java.util.List;

@Repository
public interface InvAssignmentRepository
    extends JpaRepository<InvAssignment, Long>, JpaSpecificationExecutor<InvAssignment> {

  @Query(value = "select asig.* from card.wh_Assignment asig where asig.Status = 3 " +
          " and (exists (select 1 from card.wh_GoodsReceiptNoteDetail noted " +
          " join card.wh_GoodsReceiptNote note on note.GoodsReceiptNoteID = noted.GoodsReceiptNoteID " +
          " where noted.AssignmentID = asig.AssignmentID and (note.Status = 13 or note.Deleted = 1)) or not exists " +
          " (select 1 from card.wh_GoodsReceiptNoteDetail noted " +
          " join card.wh_GoodsReceiptNote note on note.GoodsReceiptNoteID = noted.GoodsReceiptNoteID " +
          " where noted.AssignmentID = asig.AssignmentID)) and asig.ContractID = :contractID", nativeQuery = true)
  Page<InvAssignment> findByContractID(@Param("contractID") Long contractID, Pageable pageable);

  List<InvAssignment> findAllByAssignmentIdAndDeletedAndGoodsReceiptNoteCode(Long assignmentId, Integer deleted, @Size(max = 50) String goodsReceiptNoteCode);
  List<InvAssignment> findAllByGoodsReceiptNoteCodeAndDeleted(String goodsReceiptNoteCode, Integer deleted);

}
