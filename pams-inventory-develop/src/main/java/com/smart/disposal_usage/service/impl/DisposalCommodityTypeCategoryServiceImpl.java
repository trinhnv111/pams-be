package com.smart.disposal_usage.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.entity.DisposalCommodityTypeCategory;
import com.smart.disposal_usage.repository.DisposalCommodityTypeCategoryRepository;
import com.smart.disposal_usage.service.DisposalCommodityTypeCategoryService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DisposalCommodityTypeCategoryServiceImpl implements DisposalCommodityTypeCategoryService {

    private final DisposalCommodityTypeCategoryRepository disposalCommodityTypeCategoryRepository;

    @Override
    public List<DisposalCommodityTypeCategory> getListCommodityTypeCategory() {
        return disposalCommodityTypeCategoryRepository.findAllByDeleted(GlobalConstant.NOT_DELETE);

    }
}
