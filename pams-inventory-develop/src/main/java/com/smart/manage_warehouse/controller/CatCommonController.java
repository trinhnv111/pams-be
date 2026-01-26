package com.smart.manage_warehouse.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.smart.manage_warehouse.model.dto.CommonDTO;
import com.smart.manage_warehouse.service.CatCommonService;

import java.util.List;

@RestController
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping("/v1.0/common")
@RequiredArgsConstructor
public class CatCommonController {

    @Autowired
    private CatCommonService catCommonService;

    @GetMapping("/values")
    public ResponseEntity<List<CommonDTO>> getCommonValues(@RequestParam("commonType") String commonType) {
        List<CommonDTO> result = catCommonService.getCommonValues(commonType);
        return ResponseEntity.ok(result);
    }
}
