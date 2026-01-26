package com.smart.transfer.repository;

import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import com.smart.transfer.entity.TransferCommon;

import java.util.List;
import java.util.Optional;

public interface TransferWhCommonRepository
        extends JpaRepository<TransferCommon, Long>, JpaSpecificationExecutor<TransferCommon> {
    List<TransferCommon> findAllByCommonType(String commonType);

    @Query(value = "SELECT CommonCode from card.wh_Common_Card WHERE CommonType = :commonType", nativeQuery = true)
    List<String> findAllCommonCodeByCommonType(@Param("commonType") String commonType);

    @Query("SELECT ic.commonCode FROM TransferCommon ic WHERE ic.id = :id")
    Optional<String> findCommonCodeById(@Param("id") Long id);

    Optional<TransferCommon> findWhCommonByCommonCode(String commonCode);
    Optional<TransferCommon> findTransferCommonByCommonCode(String commonCode);

}
