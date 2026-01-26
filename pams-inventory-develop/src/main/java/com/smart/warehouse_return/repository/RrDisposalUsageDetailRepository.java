package com.smart.warehouse_return.repository;


import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.warehouse_return.entity.RrDisposalUsageDetail;
import com.smart.warehouse_return.model.dto.ContractOrderDTO;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface RrDisposalUsageDetailRepository extends JpaRepository<RrDisposalUsageDetail, Integer> {
    Optional<RrDisposalUsageDetail> findByTagAndDeleted(@Size(max = 1000) String tag, Integer deleted);
    List<RrDisposalUsageDetail> findAllByCodeIn(Collection<String> codes);

    @Query("SELECT d FROM RrDisposalUsageDetail d JOIN RrDisposalUsageOrder o ON o.code = d.code" +
            " WHERE (d.tag = :tagReturn OR :tagReturn IS NULL) AND d.deleted = 0 " +
            "ORDER BY o.createdDTG DESC")
    List<RrDisposalUsageDetail> findByTagReturn(@Param("tagReturn") String tagReturn, Pageable pageable);

    @Query(value = "SELECT new com.smart.warehouse_return.model.dto.ContractOrderDTO(d.contractNo, d.id) " +
            "from RrDisposalUsageDetail d " +
            "where (d.tag is null or d.tag = '') " +
            "and d.commodityCodeL2 = :code " +
            "and d.contractNo is not null " +
            "and d.deleted = 0 " +
            "and d.warehouseID = :warehouseId")
    List<ContractOrderDTO> findContractOrdersByCommodityCodeAndWarehouse(
            @Param("code") String code,
            @Param("warehouseId") Integer warehouseId);

    Optional<RrDisposalUsageDetail> findByIdAndDeleted(Integer id, Integer deleted);
    @Query("SELECT d FROM RrDisposalUsageDetail d WHERE (d.tag = :tagReturn OR :tagReturn IS NULL) AND d.deleted = 0")
    List<RrDisposalUsageDetail> findListDisposalUsageDetailByTagReturn(String tagReturn);

    //huydq - SSV - 28/05 - begin
    List<RrDisposalUsageDetail> findAllByTag(String tagId);
    //huydq - SSV - 28/05 - end

    @Query("""
        SELECT d FROM RrDisposalUsageDetail d
        JOIN RrDisposalUsageOrder o ON d.code = o.code
        WHERE d.tag IN :tag
          AND o.status = :orderStatus
          AND o.deleted = :orderDeleted
          AND d.deleted = 0
        ORDER BY d.createdDTG DESC
        """)
    List<RrDisposalUsageDetail> findLatestByTagReturnInAndOrderStatus(
            @Param("tag") List<String> tag,
            @Param("orderStatus") int orderStatus,
            @Param("orderDeleted") int orderDeleted);

}
