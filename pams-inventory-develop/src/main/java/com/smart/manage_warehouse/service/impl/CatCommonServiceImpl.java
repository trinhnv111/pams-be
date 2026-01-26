package com.smart.manage_warehouse.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.smart.manage_warehouse.model.dto.CommonDTO;
import com.smart.manage_warehouse.repository.CatCommonRepository;
import com.smart.manage_warehouse.service.CatCommonService;

import java.util.List;

@Service
public class CatCommonServiceImpl implements CatCommonService {

    @Autowired
    private CatCommonRepository catCommonRepository;

    @Override
    public List<CommonDTO> getCommonValues(String commonType) {
        return catCommonRepository.findByCommonType(commonType);
    }
}
