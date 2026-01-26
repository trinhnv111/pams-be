package com.smart.receipt.data.repository.inv;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import com.smart.receipt.data.entity.inv.InvCommodityTypeCategory;

import java.util.List;

@Repository
public interface InvCommodityTypeCategoryRepository
    extends JpaRepository<InvCommodityTypeCategory, Long>,
        JpaSpecificationExecutor<InvCommodityTypeCategory> {

    List<InvCommodityTypeCategory> findAllByLevel(Integer level);
}
