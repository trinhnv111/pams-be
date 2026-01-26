package com.smart.disposal_usage.repository;

import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.smart.disposal_usage.model.entity.DisposalCommodityTypeCategory;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface DisposalCommodityTypeCategoryRepository extends JpaRepository<DisposalCommodityTypeCategory, Long> {
    List<DisposalCommodityTypeCategory> findByIdIn(List<Long> ids);

    List<DisposalCommodityTypeCategory> findAllByCodeLikeAndLevel(String code, Integer level);

    List<DisposalCommodityTypeCategory> findAllByCodeNotLikeAndLevel(String code, Integer level);


    List<DisposalCommodityTypeCategory> findByLevelAndStatusAndDeleted(Integer level, Integer status, Integer deleted);

    List<DisposalCommodityTypeCategory> findAllByDeleted(int notDelete);
    Optional<DisposalCommodityTypeCategory> findByCodeAndDeleted(@Size(max = 32) String code, Integer deleted);

    @Query("SELECT d FROM DisposalCommodityTypeCategory d WHERE UPPER(d.keyRule) LIKE UPPER(:keyRule) AND d.deleted = :deleted AND d.status = :status")
    List<DisposalCommodityTypeCategory> findByKeyRuleIgnoreCaseLike(@Param("keyRule") String keyRule,
                                                                    @Param("status") Integer status,
                                                                    @Param("deleted") Integer deleted);
}
