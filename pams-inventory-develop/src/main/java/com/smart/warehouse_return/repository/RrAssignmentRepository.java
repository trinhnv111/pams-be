package com.smart.warehouse_return.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.smart.warehouse_return.entity.RrAssignment;

@Repository
public interface RrAssignmentRepository extends JpaRepository<RrAssignment, Integer> {
}
