package com.smart.disposal_usage.service;

import com.smart.disposal_usage.model.dto.CommonDto;
import com.smart.disposal_usage.model.dto.DtoCustom;
import com.smart.disposal_usage.model.response.OptionSelectBox;

import java.math.BigDecimal;
import java.util.List;

public interface DisposalCommonService {

    List<CommonDto> getOptionSelectCommon (String commonType);

    List<OptionSelectBox> toListOptionCommonByCommonType (String commonType);

    BigDecimal getPersonalizationPrice (Long wareHouseID, String commonNameL2);/// HoanNNT - SSV - 15/05 - lấy chi phái cá thể hóa

    List<DtoCustom> getPersonalizationPrice (List<Long> wareHouseID);/// HoanNNT - SSV - 15/05 - lấy chi phái cá thể hóa

}
