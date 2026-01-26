package com.smart.manage_warehouse.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import com.smart.manage_warehouse.model.dto.CatCommodityTypeCategoryDTO;
import com.smart.manage_warehouse.model.dto.CatCommodityTypeCategoryListDTO;
import com.smart.manage_warehouse.model.request.CatCommodityTypeCategorySearchRequest;

import java.util.List;

public interface CatCommodityTypeCategoryService {
    Page<CatCommodityTypeCategoryListDTO> search(CatCommodityTypeCategorySearchRequest filter, Pageable pageable);

    byte[] exportExcel(CatCommodityTypeCategorySearchRequest request);

    void importExcel(MultipartFile file);

    CatCommodityTypeCategoryDTO getDetailById(Integer id);
    CatCommodityTypeCategoryDTO save(CatCommodityTypeCategoryDTO dto);
    List<String> getNamesByLevel(Integer level);
    Boolean delete (Integer id);
}
