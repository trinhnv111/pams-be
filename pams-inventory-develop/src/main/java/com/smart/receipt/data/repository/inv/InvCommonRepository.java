package com.smart.receipt.data.repository.inv;

import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import com.smart.receipt.data.entity.inv.InvCommon;

import java.util.List;

public interface InvCommonRepository
    extends JpaRepository<InvCommon, Long>, JpaSpecificationExecutor<InvCommon> {
    List<InvCommon> findAllByCommonType(String commonType);

    @Query(value = "SELECT CommonCode FROM inv_Common WHERE CommonType = :commonType", nativeQuery = true)
    List<String> findAllCommonCodeByCommonType(@Param("commonType") String commonType);


}
