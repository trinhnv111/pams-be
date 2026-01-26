package com.smart.warehouse.repository;


import com.smart.common.enums.ApprovalStatus;
import com.smart.common.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.smart.warehouse.entity.WhCommodityTypeCategoryEntity;

import java.util.List;
import java.util.Optional;

public interface CommodityTypeCategoryRepository extends JpaRepository<WhCommodityTypeCategoryEntity, Long> {
    List<WhCommodityTypeCategoryEntity> findAllByLevel(Integer level);
    @Query(value = "SELECT * from card.wh_CommodityTypeCategory " +
            "WHERE CAST(wh_CommodityTypeCategory.BreadCrumbCode AS VARCHAR) LIKE %:breadCrumbCode%",
            nativeQuery = true)
    List<WhCommodityTypeCategoryEntity> findAllByBreadCrumbCodeContaining(String breadCrumbCode);
    Optional<WhCommodityTypeCategoryEntity> findByCode(String code);
    @Query("SELECT w FROM WhCommodityTypeCategoryEntity w WHERE w.commodityTypeCategoryId IN :ids")
    List<WhCommodityTypeCategoryEntity> findByIdIn(@Param("ids") List<Long> ids);
    Optional<WhCommodityTypeCategoryEntity> findByCommodityTypeCategoryIdAndDeleted(Long commodityTypeCategoryId, Integer deleted);

    Optional<WhCommodityTypeCategoryEntity> findByCodeAndDeletedAndStatusAndApprovalStatus(String code, Integer deleted, Status status, ApprovalStatus approvalStatus);

    List<WhCommodityTypeCategoryEntity> findAllByDeletedAndStatusAndApprovalStatus(Integer deleted,
                                                                                   Status status,
                                                                                   ApprovalStatus approvalStatus);

}
