package com.smart.report.service;

import java.util.List;
import java.util.Map;

public interface RPCommodityTypeCategoryService {
    // Lấy danh sách CardGroup và CommonName cho Combobox 1
    List<Map<String, String>> getCardGroupsForCombobox1();

    // Lấy danh sách Name theo CardGroup cho Combobox 2
    List<Map<String,String>> getNamesByCardGroup(String cardGroup);
}


