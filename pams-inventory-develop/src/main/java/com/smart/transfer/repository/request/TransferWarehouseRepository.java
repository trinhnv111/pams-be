package com.smart.transfer.repository.request;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.smart.transfer.entity.TransferWarehouse;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TransferWarehouseRepository extends JpaRepository<TransferWarehouse, Integer> {
    @Query("SELECT w FROM TransferWarehouse w WHERE w.warehouseId = :id AND w.deleted = :deleted")
    Optional<TransferWarehouse> findByIdAndDeletedIs(@Param("id") Integer id, @Param("deleted") Integer deleted);

    @Query("""
        SELECT w FROM TransferWarehouse w
            where w.deleted = :deleted
        order by
        case when w.code like 'HO%' then 0 else 1 end,
        case when w.code like 'HO%' then w.code end asc, 
        case when w.code not like 'HO%' then w.warehouseId end desc
    """)
    List<TransferWarehouse> findAllByDeleted(Integer deleted);



    Optional<TransferWarehouse> findByGlCode(String glCode);
    Optional<TransferWarehouse> findByCode(String glCode);

    @Query(value = "select distinct GLCode  from card.wh_Warehouse where" +
            " GLCode is not null and  Deleted = 0 and Status = 21", nativeQuery = true)
    List<String> findAllByDistinctGlCode();
    Optional<TransferWarehouse> findByInputCode(String inputCode);
    List<TransferWarehouse> findByInputCodeIn(Collection<String> inputCode);

    List<TransferWarehouse> findByGlCodeIn(List<String> glCode);
}

