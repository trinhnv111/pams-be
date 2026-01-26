package com.smart.warehouse_return.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.smart.warehouse_return.entity.RrReturnReceipt;
import com.smart.warehouse_return.model.dto.ReturnReceiptGeneralInformationProjection;

import java.util.List;
import java.util.Optional;


@Repository
public interface RrReturnReceiptRepository extends JpaRepository<RrReturnReceipt, Integer> {
    @Query(value = """
            SELECT 
                r.Code as code,
                c.CommonName as returnBase,
                w.Name as warehouseName,
                CONVERT(NVARCHAR(MAX), r.ReturnReason) as returnReason,
                c2.CommonName as typeID,
                r.Status as status  
            from card.wh_ReturnReceipt r
            LEFT join card.wh_Common_Card c ON c.CommonCode = CONVERT(NVARCHAR(MAX), r.ReturnBase)
            LEFT join card.wh_Warehouse w ON w.WarehouseID = r.WarehouseID
            LEFT join card.wh_Common_Card c2 ON c2.CommonCode = r.TypeID
            WHERE r.ReturnReceiptID = :returnReceiptId AND r.Deleted = 0
            """, nativeQuery = true)
    ReturnReceiptGeneralInformationProjection findReturnReceiptGeneralInformationById(@Param("returnReceiptId") Integer returnReceiptId);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(value = """
            UPDATE card.wh_ReturnReceipt 
            SET Status = :status 
            WHERE ReturnReceiptID = :returnReceiptID 
            AND Deleted = 0
            """, nativeQuery = true)
    int updateStatus(@Param("returnReceiptID") Long returnReceiptID,
                     @Param("status") Integer status);

    @Query(value = """
            SELECT TOP 1 t.*
            from card.wh_ReturnReceipt t 
            WHERE t.Code LIKE :prefix% 
            AND t.Deleted = 0 and t.SaveDraft = 0 
            ORDER BY t.Code DESC
            """, nativeQuery = true)
    Optional<RrReturnReceipt> findFirstByCodeStartingWithOrderByCodeDesc(@Param("prefix") String prefix);

    Optional<RrReturnReceipt> findByIdAndDeleted(Integer id, Integer deleted);

    Optional<RrReturnReceipt> findById(Integer id);
    @Query(value = """
            SELECT * FROM card.wh_ReturnReceipt 
            WHERE ReturnReceiptID = :returnReceiptId 
            AND (Deleted IS NULL OR Deleted = 0)  AND SaveDraft = 0 
            """, nativeQuery = true)
    Optional<RrReturnReceipt> findByIdAndNotDeleted(@Param("returnReceiptId") Integer returnReceiptId);
    @Query(value = """
    SELECT * FROM card.wh_ReturnReceipt 
    WHERE Code = :code AND (Deleted = :deleted OR Deleted IS NULL)  AND SaveDraft = 0 
    """, nativeQuery = true)
    Optional<RrReturnReceipt> findByCodeAndDeleted(
            @Param("code") String code,
            @Param("deleted") Integer deleted
    );
    @Modifying
    @Transactional
    @Query(value = """
        UPDATE card.wh_ReturnReceipt SET Status = :status WHERE ReturnReceiptID = :returnReceiptId""", nativeQuery = true)
    void updateStatus(@Param("returnReceiptId") Integer returnReceiptId, @Param("status") Integer status);

    @Query("SELECT r FROM RrReturnReceipt r WHERE r.id IN :ids AND r.deleted = :deleted")
    List<RrReturnReceipt> findByIdInAndDeleted(
            @Param("ids") List<Integer> ids,
            @Param("deleted") Integer deleted);

}
