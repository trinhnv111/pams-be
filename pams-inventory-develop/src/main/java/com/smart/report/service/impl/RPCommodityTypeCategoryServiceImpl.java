package com.smart.report.service.impl;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.smart.report.entity.RpCommon;
import com.smart.report.repository.RpCommodityTypeCategoryRepository;
import com.smart.report.repository.RpCommonRepository;
import com.smart.report.service.RPCommodityTypeCategoryService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RPCommodityTypeCategoryServiceImpl implements RPCommodityTypeCategoryService {
    @Autowired
    private RpCommodityTypeCategoryRepository commodityTypeCategoryRepository;

    @Autowired
    private RpCommonRepository commonRepository;

    @Override
    public List<Map<String, String>> getCardGroupsForCombobox1() {
        List<String> cardGroups = commodityTypeCategoryRepository.findAllCardGroups();
        List<Map<String, String>> result = new ArrayList<>();

        for (String cardGroup : cardGroups) {
            RpCommon common = commonRepository.findByCommonCode(cardGroup);
            if (common != null) { // Chỉ thêm nếu tìm thấy CommonName
                Map<String, String> map = new HashMap<>();
                map.put("cardGroup", cardGroup);
                map.put("commonName", common.getCommonName());
                result.add(map);
            }
        }
        return result;
    }

    @Override
    public List<Map<String,String>> getNamesByCardGroup(String cardGroup) {
        return commodityTypeCategoryRepository.findNamesByCardGroup(cardGroup);
    }

}

