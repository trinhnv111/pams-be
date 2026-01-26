package com.smart.disposal_usage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import com.smart.disposal_usage.model.entity.DisposalCommon;

import java.util.List;
import java.util.Optional;

public interface DisposalCommonRepository
        extends JpaRepository<DisposalCommon, Long>, JpaSpecificationExecutor<DisposalCommon> {
    List<DisposalCommon> findAllByCommonType(String commonType);

    @Query(value = "select b  from DisposalCommodityTypeCategory a , DisposalCommon  b where a.department = b.commonCode and a.id= :commodityTypeCategoryID")
    DisposalCommon findDisposalCommonByCommodityTypeCategoryID(Long commodityTypeCategoryID);


    Optional<DisposalCommon> findByCommonCode(String code);
}
