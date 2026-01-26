package com.smart.receipt.data.repository.inv;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import com.smart.receipt.data.entity.inv.InvAssignmentProduct;

import java.util.Collection;
import java.util.List;

@Repository
public interface InvAssignmentProductRepository
    extends JpaRepository<InvAssignmentProduct, Long>,
        JpaSpecificationExecutor<InvAssignmentProduct> {
  List<InvAssignmentProduct> findByAssignmentIdIn(Long[] assignmentIds);
  List<InvAssignmentProduct> findByAssignmentIdIn(Collection<Long> assignmentIds);

  List<InvAssignmentProduct> findAllByGoodsReceiptNoteCodeAndDeleted(String goodsReceiptNoteCode, Integer deleted);

}
