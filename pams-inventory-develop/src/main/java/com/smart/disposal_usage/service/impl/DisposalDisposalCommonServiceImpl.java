package com.smart.disposal_usage.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Service;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.dto.CommonDto;
import com.smart.disposal_usage.model.dto.DtoCustom;
import com.smart.disposal_usage.model.mapper.CommonMapper;
import com.smart.disposal_usage.model.mapper.OptionSelectBoxMapper;
import com.smart.disposal_usage.model.response.OptionSelectBox;
import com.smart.disposal_usage.repository.DisposalCommonRepository;
import com.smart.disposal_usage.repository.NativeQueryRepository;
import com.smart.disposal_usage.repository.WhDisposalUsageCommonRepository;
import com.smart.disposal_usage.service.DisposalCommonService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class DisposalDisposalCommonServiceImpl implements DisposalCommonService {

    private final DisposalCommonRepository disposalCommonRepository;
    private final WhDisposalUsageCommonRepository commonRepository;
    private final NativeQueryRepository nativeQueryRepository;

    @Override
    public List<CommonDto> getOptionSelectCommon(String commonType) {
        if (Strings.isNotBlank(commonType)) {
            return CommonMapper.INSTANCE.toListDto(disposalCommonRepository.findAllByCommonType(commonType));
        }
        return new ArrayList<>();
    }

    @Override
    public List<OptionSelectBox> toListOptionCommonByCommonType(String commonType) {
        if (Strings.isNotBlank(commonType)) {
            var common = getOptionSelectCommon(commonType);
            if (CollectionUtils.isNotEmpty(common)) {
                return OptionSelectBoxMapper.INSTANCE.toListOptionSelectBox(common);
            }
        }
        return new ArrayList<>();
    }

    /// HoanNNT - SSV - 15/05 - lấy chi phái cá thể hóa
    @Override
    public BigDecimal getPersonalizationPrice(Long wareHouseID, String commonNameL2) {
        if (Strings.isNotBlank(commonNameL2) && Objects.nonNull(wareHouseID)) {
            if (commonNameL2.toUpperCase().contains(GlobalConstant.TEXT_STELLA)) {
                return nativeQueryRepository.getPersonalizationStella(wareHouseID);
            } else {
                return nativeQueryRepository.getPersonalizationNoStella(wareHouseID);
            }
        }
        return BigDecimal.ZERO;
    }


    @Override
    public List<DtoCustom> getPersonalizationPrice(List<Long> wareHouseID) {
        if (CollectionUtils.isNotEmpty(wareHouseID)) {
            var lstWareHouseIDPatition = ListUtils.partition(wareHouseID,500);
            var result = lstWareHouseIDPatition.stream()
                    .flatMap(ids->
                            nativeQueryRepository.getPersonalizationPrice(ids).stream())
                    .toList();
            return result;
        }
        return new ArrayList<>();
    }

}
