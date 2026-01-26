package com.smart.disposal_usage.service;

import org.springframework.data.domain.Page;
import com.smart.disposal_usage.model.dto.DisposalUsageOrdersDto;
import com.smart.disposal_usage.model.dto.LiquidationDetailDto;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageOrders;
import com.smart.disposal_usage.model.request.DataLiquidationFull;
import com.smart.disposal_usage.model.request.DisposalUsageOrderSearchParam;
import com.smart.disposal_usage.model.response.IMbOption;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DisposalDisposalUsageOrdersService {

    Page<DisposalUsageOrdersDto> getListSuggestions (DisposalUsageOrderSearchParam requestParam);

    List<IMbOption> getOptionDisposalUsageOrders(String optionType);

    void deleteByCode(String code) ;

    LiquidationDetailDto getDetailDisposalUsageOrder(String disposalUsageOrdersCode);

    byte[] exportExcel(DisposalUsageOrderSearchParam requestParam);

    DisposalUsageOrdersDto findByCodeAndDeleted(String code, int notDelete);


    List<DisposalUsageOrdersDto> getListDisposalUsageOrders(String startTime, String endTime);


    void destroyByCode(String code);

    void submitOrder(String code);

    DisposalWhDisposalUsageOrders saveDraft();
    void updateDataLiquidationFull(DataLiquidationFull dataLiquidationFull); /// CR_024

    void uploadFileBoSungHoSo(MultipartFile file, String code);
    void sendTCKT(String code);

    DisposalUsageOrdersDto updateDisposalOrder (DisposalUsageOrdersDto data);
}
