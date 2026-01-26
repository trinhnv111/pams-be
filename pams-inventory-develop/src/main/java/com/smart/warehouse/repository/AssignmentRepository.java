package com.smart.warehouse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.smart.warehouse.entity.WhAssignmentEntity;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<WhAssignmentEntity, Integer> {
    List<WhAssignmentEntity> findAllByAssignmentIdAndDeleted(Long assignmentId, Integer deleted);
}

