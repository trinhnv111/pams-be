package com.smart.transfer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.smart.transfer.entity.TransferCommon;
import com.smart.transfer.model.dto.TransferBaseDTO;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface TransferCommonRepository extends JpaRepository<TransferCommon, Integer> {
    List<TransferCommon> findAllByCommonType(String commonType);
    Optional<TransferCommon> findByCommonCode(String commonCode);
    //    @Query("SELECT DISTINCT tc2.commonName " +
//            "FROM TransferCommodityTypeCategory tc1 " +
//            "JOIN TransferCommon tc2 ON tc1.cardRank = tc2.commonCode " +
//            "WHERE tc1.nameCardPortal = :blankType " )
//    List<String> findCardRanksByBlankType(@Param("blankType") String blankType);
    @Query("SELECT tc1.cardRankTE66 " +
            "FROM TransferCommodityTypeCategory tc1 " +
            "WHERE tc1.nameCardPortal = :blankType " )
    List<String> findCardRanksByBlankType(@Param("blankType") String blankType);
    @Query("SELECT new com.smart.transfer.model.dto.TransferBaseDTO(c.commonCode, c.commonName)" +
            "from TransferCommon c where c.commonType = :commonType")
    List<TransferBaseDTO> findAllTransferBaseByCommonType(@Param("commonType") String commonType);
    List<TransferCommon> findByCommonCodeIn(Set<String> commonCodes);
}

