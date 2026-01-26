package com.smart.report.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.smart.report.entity.RpCommon;

@Repository
public interface RpCommonRepository extends JpaRepository<RpCommon, Integer> {

    RpCommon findByCommonCode(String commonCode);
}

