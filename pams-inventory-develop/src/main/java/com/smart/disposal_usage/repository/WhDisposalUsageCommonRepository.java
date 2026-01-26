package com.smart.disposal_usage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.smart.disposal_usage.model.entity.DisposalCommon;

import java.util.List;

public interface WhDisposalUsageCommonRepository
    extends JpaRepository<DisposalCommon, Long>, JpaSpecificationExecutor<DisposalCommon> {
    List<DisposalCommon> findAllByCommonType(String commonType);

}
