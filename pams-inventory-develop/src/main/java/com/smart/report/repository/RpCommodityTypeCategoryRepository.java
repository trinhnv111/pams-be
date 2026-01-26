package com.smart.report.repository;

import com.smart.report.entity.RpCommodityTypeCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Repository
public interface RpCommodityTypeCategoryRepository extends JpaRepository<RpCommodityTypeCategory, Integer> {
    Collection<RpCommodityTypeCategory> findAllByDeleted(Integer noDelete);

    // Lấy tất cả CardGroup
    @Query("SELECT DISTINCT c.cardGroup FROM RpCommodityTypeCategory c WHERE c.cardGroup IS NOT NULL")
    List<String> findAllCardGroups();

    // Lấy danh sách Name theo CardGroup
    @Query("SELECT c.name as name, c.code as code FROM RpCommodityTypeCategory c WHERE c.cardGroup = :cardGroup")
    List<Map<String,String>> findNamesByCardGroup(String cardGroup);
}



