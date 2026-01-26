package com.smart.manage_warehouse.service;

import com.smart.manage_warehouse.model.dto.CommonDTO;

import java.util.List;

public interface CatCommonService {
    List<CommonDTO> getCommonValues(String commonType);
}
