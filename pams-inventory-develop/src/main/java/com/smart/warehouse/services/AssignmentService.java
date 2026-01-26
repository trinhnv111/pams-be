package com.smart.warehouse.services;

import com.smart.warehouse.model.dto.AssignmentDTO;
import com.smart.warehouse.model.request.AssignmentRequest;
import com.smart.warehouse.model.request.AssignmentSearchRequest;

import java.util.List;

public interface AssignmentService {
    AssignmentDTO getById(Long id);
    AssignmentDTO create(AssignmentRequest request);
    AssignmentDTO update(Long id, AssignmentRequest request);
    void delete(Long id);
    List<AssignmentDTO> search(AssignmentSearchRequest request);
}
