package com.smart.transfer.repository.request;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.transfer.entity.TransferTransferOrder;

import java.time.LocalDateTime;
import java.util.Optional;


@Repository
public interface TransferOrderRequestRepository extends JpaRepository<TransferTransferOrder, Integer> {
    Optional<TransferTransferOrder> findByTransferOrderIdAndDeleted(Integer transferOrderId, Integer deleted);
    Optional<TransferTransferOrder> findByTransferOrderId(Integer transferOrderId);
    ////huydq - SSV - 25/04 - fix theo logic pentest - begin
    @Query(value = """
            SELECT TOP 1 t.*\s
                FROM card.wh_TransferOrders t\s
                WHERE t.Code LIKE CONCAT(:prefix, '%')\s
                  AND t.Deleted = 0
                ORDER BY TRY_CAST(RIGHT(t.Code, 5) AS INT) DESC
            """, nativeQuery = true)
    Optional<TransferTransferOrder> findFirstByCodeStartingWithOrderByCodeDesc(@Param("prefix") String prefix);
    ////huydq - SSV - 25/04 - fix theo logic pentest - end
//huydq - SSV - 12/05 - begin
    @Query("SELECT COUNT(t.code) FROM TransferTransferOrder t WHERE t.deleted = 0 AND t.saveDraft = 0 AND t.createdDTG BETWEEN :startOfDay AND :endOfDay")
    Integer countTransferTransferOrderByCreatedDTG(
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay
    );
    //huydq - SSV - 12/05 - end
}
