package com.smart.warehouse_return.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.smart.warehouse_return.entity.RrTransferDetail;

import java.util.Collection;
import java.util.List;

@Repository
public interface RrTransferDetailRepository extends JpaRepository<RrTransferDetail, Integer> {
    List<RrTransferDetail> findAllByTransferOrderIDIn(Collection<Integer> transferOrderIDS);

}
