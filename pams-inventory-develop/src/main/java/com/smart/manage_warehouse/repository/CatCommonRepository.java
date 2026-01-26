package com.smart.manage_warehouse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.smart.manage_warehouse.entity.CatCommon;
import com.smart.manage_warehouse.model.dto.CommonDTO;

import java.util.List;
import java.util.Optional;

public interface CatCommonRepository extends JpaRepository<CatCommon, Integer> {
    Optional<CatCommon> findByCommonNameAndCommonType(String commonName, String commonType);

    Optional<CatCommon> findByCommonCode(String commonCode);

    @Query("SELECT new com.smart.manage_warehouse.model.dto.CommonDTO(" +
            "c.commonCode, c.commonName) " +
            "FROM CatCommon c " +
            "WHERE c.commonType = :commonType")
    List<CommonDTO> findByCommonType(@Param("commonType") String commonType);
}
