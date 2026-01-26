package com.smart.warehouse.services.impl;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.warehouse.model.request.CommodityTypeCategorySearchRequest;
import com.smart.warehouse.model.response.CommodityTypeCategoryResponse;
import com.smart.warehouse.repository.custom.CommodityTypeCategoryRepositoryCustom;
import com.smart.warehouse.services.CommodityTypeCategoryService;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommodityTypeCategoryServiceImpl implements CommodityTypeCategoryService {
    private final CommodityTypeCategoryRepositoryCustom commodityTypeCategoryRepositoryCustom;
    @Override
    @Transactional(readOnly = true)
    public Page<CommodityTypeCategoryResponse> findAllCommodityTypeCategoryWithLevel2(CommodityTypeCategorySearchRequest request){
        log.info("Begin search GoodsReceiptNoteDetail with request: {}", request);
        try {
            return commodityTypeCategoryRepositoryCustom.findAllCommodityTypeCategoryWithLevel2(request);
        } catch (Exception e) {
            log.error("Error while searching GoodsReceiptNoteDetail: ", e);
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }
    @Override
    @Transactional(readOnly = true)
    public Page<CommodityTypeCategoryResponse> findAllCommodityTypeCategoryWithLevel3ByParentId(CommodityTypeCategorySearchRequest request){
        log.info("Begin search GoodsReceiptNoteDetail with request: {}", request);
        try {
            return commodityTypeCategoryRepositoryCustom.findAllCommodityTypeCategoryWithLevel3ByParentId(request);
        } catch (Exception e) {
            log.error("Error while searching GoodsReceiptNoteDetail: ", e);
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }
}


