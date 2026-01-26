package com.smart.warehouse.services;

import com.smart.warehouse.model.dto.AssignmentProductDTO;
import com.smart.warehouse.model.request.AssignmentProductRequest;

import java.util.List;

public interface AssignmentProductService {
    List<AssignmentProductDTO> getByAssignmentId(Long assignmentId);
    AssignmentProductDTO create(AssignmentProductRequest request);
    AssignmentProductDTO update(Long id, AssignmentProductRequest request);
    void delete(Long id);
}
