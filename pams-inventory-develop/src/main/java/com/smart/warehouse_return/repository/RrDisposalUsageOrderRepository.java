package com.smart.warehouse_return.repository;

import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.smart.warehouse_return.entity.RrDisposalUsageOrder;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface RrDisposalUsageOrderRepository extends JpaRepository<RrDisposalUsageOrder, Integer> {
    Optional<RrDisposalUsageOrder> findByIdAndDeleted(Integer id, Integer deleted);

    List<RrDisposalUsageOrder> findAllByCodeIn(Collection<String> codes);
    Optional<RrDisposalUsageOrder> findByIdAndStatusAndDeleted(Integer id, Integer status, Integer deleted);

    Optional<RrDisposalUsageOrder> findByCodeAndStatusAndDeleted(@Size(max = 50) String code, Integer status, Integer deleted);
}
