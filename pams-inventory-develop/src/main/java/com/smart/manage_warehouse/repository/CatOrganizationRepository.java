package com.smart.manage_warehouse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.smart.manage_warehouse.entity.CatOrganization;

@Repository
public interface CatOrganizationRepository extends JpaRepository<CatOrganization, Integer> {
}
