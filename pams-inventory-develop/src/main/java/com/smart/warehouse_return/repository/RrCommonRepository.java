package com.smart.warehouse_return.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.warehouse_return.entity.RrCommon;

@Repository
public interface RrCommonRepository extends JpaRepository<RrCommon, Integer> {

    RrCommon findByCommonCode(String commonCode);
    @Query("SELECT c FROM RrCommon c WHERE c.commonType = :commonType AND c.commonCode = :commonCode")
    RrCommon findByCommonTypeAndCommonCode(@Param("commonType") String commonType, @Param("commonCode") String commonCode);
}
