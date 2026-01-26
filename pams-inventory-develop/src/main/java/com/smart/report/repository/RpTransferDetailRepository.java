package com.smart.report.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.smart.report.entity.RpTransferDetail;

@Repository
public interface RpTransferDetailRepository extends JpaRepository<RpTransferDetail, Integer> {
}
