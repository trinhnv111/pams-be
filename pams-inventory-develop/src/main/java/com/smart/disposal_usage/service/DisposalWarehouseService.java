package com.smart.disposal_usage.service;

import com.smart.disposal_usage.model.response.OptionSelectBox;
import com.smart.warehouse.model.dto.WarehouseDTO;

import java.util.List;

public interface DisposalWarehouseService {

    List<WarehouseDTO> getAllWareHouse ();
    List<OptionSelectBox> getAllListOprionSelectBoxGL ();
    WarehouseDTO getWareHouse (Integer wareHouseID);
    List<OptionSelectBox> getOptionHHDVC2ByTypeNotLike(String type);
}
