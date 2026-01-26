package com.smart.report.controller;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.smart.report.service.RPCommodityTypeCategoryService;

import java.util.List;
import java.util.Map;

@RestController
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping("/v1.0/commodityTypeCategory")
@RequiredArgsConstructor
public class RpCommodityTypeCategoryController {

    @Autowired
    private RPCommodityTypeCategoryService commodityService;

    // API cho Combobox 1: Lấy danh sách CardGroup và CommonName
    @GetMapping("/card-groups")
    public ResponseEntity<List<Map<String, String>>> getCardGroups() {
        List<Map<String, String>> cardGroups = commodityService.getCardGroupsForCombobox1();
        return ResponseEntity.ok(cardGroups);
    }

    // API cho Combobox 2: Lấy danh sách Name theo CardGroup
    @GetMapping("/names-by-card-group")
    public ResponseEntity<List<Map<String,String>>> getNamesByCardGroup(@RequestParam String cardGroup) {
        List<Map<String,String>> names = commodityService.getNamesByCardGroup(cardGroup);
        return ResponseEntity.ok(names);
    }
}


