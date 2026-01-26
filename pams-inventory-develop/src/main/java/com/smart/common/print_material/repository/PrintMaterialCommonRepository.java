package com.smart.common.print_material.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.common.print_material.entity.PrintMaterialCommon;
import com.smart.common.print_material.model.dto.PMCommonDto;

import java.util.List;


@Repository
public interface PrintMaterialCommonRepository extends JpaRepository<PrintMaterialCommon, Long> {
   @Query("SELECT new com.smart.common.print_material.model.dto.PMCommonDto(c.commonType, " +
           "c.commonCode, c.commonName) from PrintMaterialCommon c where c.commonType = :commonType")
   List<PMCommonDto> findByCommonType(@Param("commonType") String commonType);
   @Query("SELECT c.commonName FROM PrintMaterialCommon  c WHERE c.commonCode = :commonCode")
   String findByCommonCode(@Param("commonCode") String commonCode);

}

