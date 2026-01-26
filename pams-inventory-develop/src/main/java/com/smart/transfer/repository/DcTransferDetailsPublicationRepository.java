package com.smart.transfer.repository;

import io.lettuce.core.dynamic.annotation.Param;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.smart.transfer.entity.DcTransferDetailsPublicationEntity;

import java.util.Collection;
import java.util.List;

@Repository
public interface DcTransferDetailsPublicationRepository extends JpaRepository<DcTransferDetailsPublicationEntity, Integer> {

    List<DcTransferDetailsPublicationEntity> findAllByDcTransferDetailsIdInAndDeleted(List<Integer> dcTransferDetailsId, Integer deleted);

    List<DcTransferDetailsPublicationEntity> findAllByDcTransferDetailsIdAndDeleted(Integer dcTransferDetailsId, Integer deleted);

    @Modifying
    @Transactional
    @Query("Update DcTransferDetailsPublicationEntity e set e.deleted = 1 WHERE e.dcTransferDetailsId = :dcTransferDetailsId")
    void deleteAllByDcTransferDetailsId(Integer dcTransferDetailsId);


    @Modifying
    @Transactional
    @Query("UPDATE DcTransferDetailsPublicationEntity e SET e.deleted = 1 WHERE e.dcTransferDetailsId = :dcTransferDetailsId AND e.commondityCode52 = :commondityCode52")
    void deleteByDcTransferDetailsIdAndCommondityCode52(Integer dcTransferDetailsId,
                                                        String commondityCode52);


    @Query(value = """
    SELECT
        cc.ID,
        cc.CommodityCode,
        cc.CommodityCode52,
        e.Ratio,
        cc.CommonGroupCode,
        cc.CommondityConfigCode,
        cc.PrintLocation,
        e.price
    from card.wh_CommodityConfigDetail cc
    join card.wh_DcTransferDetailsPublication e
        ON e.CommondityCode52 = cc.CommodityCode52
    WHERE cc.CommodityCode = :commodityCode
      AND cc.PrintLocation = :printLocation
      AND e.DCTransferDetailsId = :dcTransferDetailsId
      AND e.Deleted = 0
    ORDER BY cc.CommonGroupCode ASC
    """, nativeQuery = true)
    List<Object[]> findByListPublicForDc(
            @Param("commodityCode") String commodityCode,
            @Param("printLocation") String printLocation,
            @Param("dcTransferDetailsId") Integer dcTransferDetailsId
    );



    @Query(value = """
            SELECT
                e.id AS ID,
                NULL AS CommodityCode,
                e.CommondityCode52 AS CommodityCode52,
                e.Ratio,
                NULL AS CommonGroupCode,
                NULL AS CommondityConfigCode,
                CASE
                    WHEN LOWER(d.location) = 'in ho' THEN 'CM019.001'
                    ELSE 'CM019.002'
                END AS PrintLocation,
                e.price,
                e.DCTransferDetailsId
            FROM card.wh_DcTransferDetailsPublication e
            JOIN card.wh_DCTransferDetails d
                ON e.DCTransferDetailsId = d.DCTransferDetailsId
            WHERE e.DCTransferDetailsId = :dcTransferDetailsId
              AND e.Deleted = 0
           
    """, nativeQuery = true)
    List<Object[]> findByListPublicForDc(
            @Param("dcTransferDetailsId") Integer dcTransferDetailsId
    );


    @Query(value = """
    SELECT null as ID,
        null as CommodityCode,
        e.CommondityCode52,
        e.Ratio,
        --e.CommonGroupCode,
        null as CommonGroupCode,
        null as CommondityConfigCode,
        CASE
           WHEN LOWER(d.location) = 'in ho' THEN 'CM019.001'
           ELSE 'CM019.002'  END AS PrintLocation,
        e.price,
        e.DCTransferDetailsId
    FROM card.wh_DcTransferDetailsPublication e 
    JOIN card.wh_DCTransferDetails d on e.DCTransferDetailsId = d.DCTransferDetailsId
    -- JOIN wh_CommodityConfigDetail cc
        -- ON e.CommondityCode52 = cc.CommodityCode52
    WHERE  e.DCTransferDetailsId IN :dcTransferDetailsIds
      AND e.Deleted = 0
    -- group by
           -- cc.CommodityCode52,
           -- e.Ratio,
           -- cc.CommonGroupCode,
           -- cc.PrintLocation,
           -- e.price,
           -- e.DCTransferDetailsId
   -- ORDER BY e.CommonGroupCode ASC
    """, nativeQuery = true)
    List<Object[]> findByMapListPublicForDc(
            @Param("dcTransferDetailsIds") List<Integer> dcTransferDetailsIds
    );



    @Query(value = """
    SELECT * from card.wh_DcTransferDetailsPublication 
    WHERE DCTransferDetailsId = :dcTransferDetailsId 
      AND Deleted = 0
    """, nativeQuery = true)
    List<DcTransferDetailsPublicationEntity> findAllByDcTransferDetailsIdNative(Integer dcTransferDetailsId);


    @Modifying
    @Transactional
    @Query(
            value = "update card.wh_DcTransferDetailsPublication " +
                    "SET Deleted = 1 " +
                    "WHERE DCTransferDetailsId = :dcTransferDetailsId " +
                    "AND CommondityCode52 = :commondityCode52",
            nativeQuery = true
    )
    void deleteByDcTransferDetailsIdAndCommondityCode52Native(
            @Param("dcTransferDetailsId") Integer dcTransferDetailsId,
            @Param("commondityCode52") String commondityCode52);


    @Query(value = """
    SELECT * from card.wh_DcTransferDetailsPublication 
    WHERE DCTransferDetailsId IN (:dcTransferDetailsId)
      AND Deleted = 0
    """, nativeQuery = true)
    List<DcTransferDetailsPublicationEntity> findAllByDcTransferDetailsIdInNative(List<Integer> dcTransferDetailsId);

}
