package com.smart.disposal_usage.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;
import com.smart.common.enums.Status;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.mapper.OptionSelectBoxMapper;
import com.smart.disposal_usage.model.mapper.WarehouseMapper;
import com.smart.disposal_usage.model.response.OptionSelectBox;
import com.smart.disposal_usage.repository.DisposalCommodityTypeCategoryRepository;
import com.smart.disposal_usage.repository.DisposalInventoryRepository;
import com.smart.disposal_usage.service.DisposalWarehouseService;
import com.smart.warehouse.entity.WhWarehouseEntity;
import com.smart.warehouse.model.dto.WarehouseDTO;
import com.smart.warehouse.repository.WarehouseRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class DisposalDisposalWarehouseServiceImpl implements DisposalWarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final DisposalInventoryRepository disposalInventoryRepository;
    private final DisposalCommodityTypeCategoryRepository disposalCommodityTypeCategoryRepository;

    @Override
    public List<WarehouseDTO> getAllWareHouse() {
        var entity = warehouseRepository.findAllByDeletedAndStatus(GlobalConstant.NOT_DELETE, Status.IS_ACTIVE);
        return WarehouseMapper.INSTANCE.toListDto(entity);
    }

    @Override
    public List<OptionSelectBox> getAllListOprionSelectBoxGL() {
        var warehouse = warehouseRepository.findAllByDeletedAndStatus(GlobalConstant.NOT_DELETE, Status.IS_ACTIVE);
        var dataFilter = warehouse.stream()
                .filter(Objects::nonNull)
                .filter(el-> Strings.isNotBlank(el.getGLCode()))
                .filter(el->!el.getGLCode().trim().toUpperCase().contains(GlobalConstant.HO_GL_CODE)) /// CR_027
                .distinct()
                .toList();
        List<OptionSelectBox> optionWarehouse = new ArrayList<>();
        for (var data : dataFilter) {
            var parts = data.getName().split(GlobalConstant.TEXT_GACH_CHAN);/// HoanNNT - SSV - 17/05 - fix bugx mantis
            var textLabel = parts.length >= 3 ? parts[1] :
                    parts.length >= 1 ? parts[0] : String.valueOf(data.getName());
            OptionSelectBox option = new OptionSelectBox();
            option.setValue(data.getGLCode());
            option.setLabel(data.getGLCode() + " - " + textLabel);
            optionWarehouse.add(option);
        }
        return optionWarehouse;
    }

    @Override
    public WarehouseDTO getWareHouse(Integer wareHouseID) {
        if (Objects.nonNull(wareHouseID)) {
            return WarehouseMapper.INSTANCE.toDto(warehouseRepository.findByIdAndDeletedIs(wareHouseID,GlobalConstant.NOT_DELETE)
                    .orElse(new WhWarehouseEntity()));
        }
        return new WarehouseDTO();
    }

    @Override
    public List<OptionSelectBox> getOptionHHDVC2ByTypeNotLike(String type) {
        if (Objects.nonNull(type)) {
            String like = type + "%";
            var commodityTypeCategory = disposalCommodityTypeCategoryRepository
                    .findAllByCodeNotLikeAndLevel(like,GlobalConstant.COMMODITY_TYPE_CATEGORY_LEVEL_3);
            var optionCommodityTypeCategory = OptionSelectBoxMapper.INSTANCE
                    .commodityTypeCategoryToListOptionSelectBox(commodityTypeCategory);
            return optionCommodityTypeCategory;
        }
        return new ArrayList<>();
    }
}

