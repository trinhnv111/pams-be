package com.smart.disposal_usage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import com.smart.disposal_usage.model.entity.DisposalInventory;
import com.smart.disposal_usage.model.entity.DisposalWarehouse;

import java.util.List;
import java.util.Optional;

@Repository
public interface DisposalWarehouseRepository  extends JpaRepository<DisposalWarehouse, Integer>,
        JpaSpecificationExecutor<DisposalInventory> {
    /// HoanNNT SSV - 18/4 - xóa 2 hàm k dùng
    Optional<DisposalWarehouse> findByCodeOrGlCode(String code, String glCode); /// HoanNNT SSV - 18/4

    List<DisposalWarehouse> findAllByDeletedAndStatus(Integer deleted, Integer status);
}
