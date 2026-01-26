package com.smart.report.repository.custom;

import org.springframework.data.domain.Page;
import com.smart.report.model.request.RpInventorySearchRequest;
import com.smart.report.model.response.*;

import java.util.List;

public interface RpInventoryRepositoryCustom {
    Page<RpInventoryResponse> findAllInventoryInWarehouse(RpInventorySearchRequest request);

    List<DataTotalInventoryByMonth> getDataTotalCardRegularAndCardHi(List<Long> warehouseId, String mouth);

    List<DataTotalInventoryByMonth> getDataTotalCardBlank(List<Long> warehouseId, String mouth,
                                                          List<String> codeActive,
                                                          List<String> codeVisa,
                                                          List<String> codeJCB,
                                                          List<String> codeVisaHi,
                                                          List<String> codePrinterInk,
                                                          List<String> codeCardPrinter);

    List<DataMauTongHop1TheoNam> getDataMauTongHop1TheoNam(List<Long> warehouseId, String startDate, String endDate,
                                                           String cardGroup, String commodityCodeL2);

    List<DataMauTongHop2TheoNam> getDataMauTongHop2TheoNam(List<Long> warehouseId, String startDate, String endDate,
                                                           String cardGroup, String commodityCodeL2);

    List<DataBaoCaoXuatInThePhanTan> getDataBaoCaoXuatInThePhanTan(List<Long> warehouseId, String startDate, String endDate,
                                                                   String cardGroup, String commodityCodeL2,
                                                                   List<String> codeActive,
                                                                   List<String> codeVisa,
                                                                   List<String> codeJCBMDY,
                                                                   List<String> codePrinterInk,
                                                                   List<String> codeCardPrinter);
}
