package com.smart.common.rest_client;

import com.smart.client.utils.ResponseData;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import com.smart.receipt.data.model.response.inv.ContractResponse;
import com.smart.receipt.data.model.response.inv.PageResponse;
import com.smart.warehouse.model.dto.ContractProductDTO;

@HttpExchange(url = "${custom.properties.url-base-pams-contract}")
public interface PamsContractClient {

    @GetExchange(url = "/v1.0/contract/get-list-with-product")
    ResponseData<PageResponse<ContractResponse>> getContract(
                                                             @RequestParam() int page,
                                                             @RequestParam() int size,
                                                             @RequestParam() String search,
                                                             @RequestParam() int type);
    @GetExchange(url = "/v1.0/contract/detail-contract-product/{id}")
    ResponseData<ContractProductDTO> getContractProduct(
                                                              @PathVariable Long id );
}
