package com.smart.common.print_material.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto;
import com.smart.common.print_material.model.dto.PMCommodityTypeCategoryDto;
import com.smart.common.print_material.model.dto.PMCommonDto;
import com.smart.disposal_usage.model.dto.IResponseCommodityConfigDc;

import java.io.ByteArrayOutputStream;
import java.util.List;

public interface PrintMaterialService {
    List<PMCommodityTypeCategoryDto> findCommodityTypeCategoryWithLevel3(String searchText);
    List<PMCommodityConfigDetailDto> findByCommodityCode(String commodityCode, String printLocation);
    List<PMCommodityTypeCategoryDto> findPrintMaterial(String searchText);
    void saveCommodityConfigDetails(String commodityCode, String printLocation, List<PMCommodityConfigDetailDto> details) throws Exception;

    void updateCommodityConfigDetails(String commodityCode, String printLocation, List<PMCommodityConfigDetailDto> details) throws Exception;

    Page<PMCommodityTypeCategoryDto> search(String searchText,Pageable pageable);
    List<PMCommonDto> findByCommonType(String commonType);
    void deleteCommodityConfigDetail(Long id) throws Exception;

    List<PMCommodityConfigDetailDto> findByCommodityCodeForDc(String commodityCode, String printLocation);

    List<IResponseCommodityConfigDc.Response> findByListCommodityCodeForDc(List<IResponseCommodityConfigDc.Request> req);

    ByteArrayOutputStream importExcel(MultipartFile file);
    byte[] exportPrintMaterial();

}


