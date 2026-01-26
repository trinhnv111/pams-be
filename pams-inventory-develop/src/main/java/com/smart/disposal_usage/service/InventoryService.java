package com.smart.disposal_usage.service;

import com.smart.disposal_usage.model.dto.GoodsInventoryDTO;
import com.smart.disposal_usage.model.response.OptionSelectBox;

import java.util.List;

public interface InventoryService {
    List<GoodsInventoryDTO> getPageInventory(Integer wareHouseID, String name, String code,List<String>  exceptionListCode); /// HoanNNT - MBB - 23/04
    List<OptionSelectBox> getOptionHHDVC2ByType(String type, String warehouseId);

}
