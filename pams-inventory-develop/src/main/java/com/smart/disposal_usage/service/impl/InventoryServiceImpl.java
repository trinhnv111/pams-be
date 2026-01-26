package com.smart.disposal_usage.service.impl;

import com.smart.disposal_usage.model.entity.DisposalCommodityTypeCategory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.dto.GoodsInventoryDTO;
import com.smart.disposal_usage.model.mapper.OptionSelectBoxMapper;
import com.smart.disposal_usage.model.response.OptionSelectBox;
import com.smart.disposal_usage.repository.DisposalCommodityTypeCategoryRepository;
import com.smart.disposal_usage.repository.DisposalCommonRepository;
import com.smart.disposal_usage.repository.DisposalInventoryRepository;
import com.smart.disposal_usage.service.InventoryService;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {
    private final DisposalInventoryRepository disposalInventoryRepository;
    private final DisposalCommonRepository disposalCommonRepository;
    private final DisposalCommodityTypeCategoryRepository disposalCommodityTypeCategoryRepository;

    /// HoanNNT - MBB - 23/04 - begin
    @Override
    public List<GoodsInventoryDTO> getPageInventory(Integer wareHouseID, String name, String code,List<String>  exceptionListCode) {
        List<GoodsInventoryDTO> goodsInventoryDTOList = new ArrayList<>();
        /// HoanNNT - MBB - BUG-C0425-0266 - 23/04 - begin
        if (Objects.isNull(wareHouseID) ||
                (Strings.isBlank(code) && CollectionUtils.isEmpty(exceptionListCode))) {
            return new ArrayList<>();
        }
        /// HoanNNT - MBB - BUG-C0425-0266 - 23/04 - begin
        if (Strings.isNotBlank(code) &&
                !code.equals(GlobalConstant.CODE_AN_PHAM)
                && !code.equals(GlobalConstant.CODE_PHOI_THE)) {
            return new ArrayList<>();
        }
        var lstHdAtm = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.HD_ATM_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeHdAtm = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstHdAtm)) {
            codeHdAtm = lstHdAtm.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        var lstHdPos = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.HD_POS_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeHdPos = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstHdPos)) {
            codeHdPos = lstHdPos.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank).toList();
        }
        List<String> finalCodeHdAtm = codeHdAtm;
        List<String> finalCodeHdPos = codeHdPos;
        exceptionListCode = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(finalCodeHdAtm)){
            exceptionListCode.addAll(finalCodeHdAtm);
        }
        if (CollectionUtils.isNotEmpty(finalCodeHdPos)){
            exceptionListCode.addAll(finalCodeHdPos);
        }
        disposalInventoryRepository.findInventoryByWarehouseId(wareHouseID, name,code,exceptionListCode).forEach(
                item -> goodsInventoryDTOList.add(new GoodsInventoryDTO(item))
        );

        return goodsInventoryDTOList.stream()
                .filter(Objects::nonNull)
                .filter(e-> Objects.nonNull(e.getQuantity()))
                .filter(e-> Objects.isNull(e.getExportQuantity()) || e.getQuantity() - e.getExportQuantity() > 0)
                .toList();
        /// HoanNNT - MBB - 23/04 - end
    }

    @Override
    public List<OptionSelectBox> getOptionHHDVC2ByType(String type, String warehouseId) {
        if (Objects.nonNull(type)) {
            try {
                String like = type + "%";
                int warehouseIdInt = Integer.parseInt(warehouseId);
                var inventoryList = disposalInventoryRepository
                        .findAllByCommodityCodeL2LikeAndWarehouseID(like, warehouseIdInt);
                var optionInventory = OptionSelectBoxMapper.INSTANCE
                        .disposalInventoryToListOptionSelectBox(inventoryList);
                return optionInventory;
            } catch (Exception e) {
                //todo
            }
        }
        return new ArrayList<>();
    }
}
