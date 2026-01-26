package com.smart.receipt.service.inv;

import com.smart.client.security.KeycloakSecurity;
import com.smart.client.utils.Const;
import com.smart.common.rest_client.RestClientUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.util.Strings;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.ResponseUtils;
import com.smart.common.enums.CommonTypeEnum;
import com.smart.common.rest_client.PamsContractClient;
import com.smart.common.rest_client.PamsInventoryCommonClient;
import com.smart.receipt.data.dto.ReportFilterDTO;
import com.smart.receipt.data.entity.inv.*;
import com.smart.receipt.data.model.contanst.GlobalConstant;
import com.smart.receipt.data.model.request.inv.GoodsReceiptNoteRequest;
import com.smart.receipt.data.model.response.inv.ContractResponse;
import com.smart.receipt.data.model.response.inv.PageResponse;
import com.smart.receipt.data.repository.inv.InvCommodityTypeCategoryRepository;
import com.smart.receipt.data.repository.inv.InvCommonRepository;
import com.smart.receipt.data.repository.inv.InvNativeQueryRepository;
import com.smart.receipt.data.repository.inv.InvWarehouseRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class GoodsReceiptNoteFilterService {

    private final InvCommonRepository commonRepository;
    private final InvCommodityTypeCategoryRepository invCommodityTypeCategoryRepository;
    private final InvWarehouseRepository invWarehouseRepository;
    private final PamsContractClient pamsContractClient;
    private final PamsInventoryCommonClient pamsInventoryCommonClient;
    private final KeycloakSecurity keycloakSecurity;
    private final InvNativeQueryRepository invNativeQueryRepository;

    public ResponseEntity<ResponseData<Page<ContractResponse>>> getContracts(
            GoodsReceiptNoteRequest req, String keyword, Pageable pageable) {
        PageResponse<ContractResponse> page = null;
        // CALL API sang PAMS-Contract
        try {
            page = RestClientUtils.getData(pamsContractClient.getContract(
                    pageable.getPageNumber(),
                    pageable.getPageSize(),
                    keyword,
                    GlobalConstant.TYPE_APPT));
        } catch (Exception ex) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Contract Error");
            log.error("Pams_Contract Error: " + ex.getMessage());
            throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS Hợp Đồng: " +  ex.getMessage());
        }
        if (Objects.isNull(page) || CollectionUtils.isEmpty(page.getContent())) {
            return ResponseUtils.success(new PageImpl<>(new ArrayList<>(), pageable, GlobalConstant.TOTAL_ZERO));
        }
        var data = page.getContent();
        data.forEach(contract -> {
            if (Objects.nonNull(contract) && Objects.nonNull(contract.getContractId())) {
                contract.setId(contract.getContractId());
            }
        });
        return ResponseUtils.success(new PageImpl<>(data, pageable, page.getTotalElements()));
//        return ResponseUtils.success(doGetContracts(req, keyword, pageable));
    }

    public ResponseEntity<ResponseData<Page<InvAssignment>>> getByIdContracts(
            Long contractId, Pageable pageable) {
        List<InvAssignment> list = new ArrayList<>();
        ///CR_005 - END
        if (Objects.isNull(contractId)) {
            return ResponseUtils.success(
                    new PageImpl<>(list, pageable, GlobalConstant.TOTAL_ZERO));
        }
        try {
            list =RestClientUtils.getData(pamsInventoryCommonClient.getInvAssignment(
                    contractId));
        } catch (Exception ex) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory_Common Error");
            log.error("ERROR get InvAssignment By IdContracts getInvAssignment: {}", contractId);
            log.error("Pams_Inventory_Common Error: {}", ex.getMessage());
            throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS Kho: " +  ex.getMessage());
        }
        if (CollectionUtils.isNotEmpty(list)) {
            var lstCheck = invNativeQueryRepository
                    .getListGoodsReceiptNoteDetailActiveByContractId(contractId.intValue());
            list.forEach(el -> {
                if (Objects.nonNull(el.getSignDtg())) {
                    el.setSignDTGInstant(el.getSignDtg().atStartOfDay(ZoneOffset.UTC).toInstant());
                }
                el.setNote(null); /// clear note
                if (CollectionUtils.isNotEmpty(lstCheck)) {
                    var dataCheck = lstCheck.stream()
                            .filter(Objects::nonNull)
                            .filter(check -> check.getAssignmentID().equals(el.getAssignmentId()))
                            .findFirst().orElse(null);
                    if (Objects.nonNull(dataCheck)) {
                        el.setNote("BBBG đang thuộc phiếu nhập kho " + dataCheck.getCode());
                    }
                }
            });
            ///CR_005 - END
            pageable = PageRequest.of(0, list.size());
            return ResponseUtils.success(
                    new PageImpl<>(list, pageable, list.size()));
        } else {
            return ResponseUtils.success(new PageImpl<>(new ArrayList<>(), pageable, 0));
        }
    }

    public ResponseEntity<ResponseData<ReportFilterDTO>> getFilterExport() {
        List<InvCommon> typeCategories =
                invCommodityTypeCategoryRepository.findAllByLevel(3).stream()
                        .map(
                                type ->
                                        InvCommon.builder()
                                                .id(type.getId().intValue())
                                                .commonCode(type.getCode())
                                                .commonName(type.getName())
                                                .build())
                        .toList();

        List<InvWarehouse> warehouse = invWarehouseRepository.findAll();
        return ResponseUtils.success(
                ReportFilterDTO.builder()
                        .cardName(typeCategories)
                        .typeCard(commonRepository.findAllByCommonType(CommonTypeEnum.CM003.getType()))
                        .material(commonRepository.findAllByCommonType(CommonTypeEnum.CM007.getType()))
                        .typeProduct(commonRepository.findAllByCommonType(CommonTypeEnum.CM004.getType()))
                        .typeInputForm(commonRepository.findAllByCommonType(CommonTypeEnum.CM010.getType()))
                        .warehouse(warehouse)
                        .build());
    }

    // HoanNNT -- fix issue - MBBB 06/05 - begin
    public List<InvAssignmentProduct> getInvAssignmentProduct(Long[] ids, Integer contractId) {
        /// validate
        var lstId = Arrays.stream(ids).filter(Objects::nonNull).toList();
        if (Objects.isNull(contractId) || CollectionUtils.isEmpty(lstId)) {
            throw new ApplicationException("Vui lòng chọn hợp đồng và BBBG");
        }
        var lstCheck = invNativeQueryRepository
                .getListGoodsReceiptNoteDetailByContractIdAndassignmentIDIn(lstId,contractId);
        if (CollectionUtils.isNotEmpty(lstCheck)) {
            throw new ApplicationException("BBBG đang thuộc phiếu nhập kho " + lstCheck.getFirst().getCode());
        }
        List<InvAssignmentProduct> data;
        List<InvAssignmentProduct> dataResult = new ArrayList<>();
        try {
            data = RestClientUtils.getData(pamsInventoryCommonClient
                            .getListCommodity(
//                                    keycloakSecurity.getAccessToken(true), //token
                                    null, null, null, null, //param null
                                    Arrays.stream(ids)
                                            .filter(Objects::nonNull)
                                            .map(String::valueOf)
                                            .collect(Collectors.joining(",")),
                                    contractId, GlobalConstant.TYPE_APPT));
        } catch (Exception ex) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory_Common Error");
            log.error("ERROR get InvAssignment By IdContracts getInvAssignment: {}", contractId);
            log.error("Pams_Inventory_Common Error: {}", ex.getMessage());
            throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS Kho: " +  ex.getMessage());
        }
        if (CollectionUtils.isEmpty(data)) {
            log.error("Data empty when get InvAssignment By IdContracts getInvAssignment: {}", contractId);
            return new ArrayList<>();
        } else {
            data.replaceAll(el -> {
                if (Objects.nonNull(el.getQuantityImported())) {
                    el.setTotalQuantity(BigDecimal.valueOf(el.getQuantityImported()));
                } else {
                    el.setTotalQuantity(BigDecimal.ZERO);
                }
                el.setCommodityNameL2(el.getAssetName());
                return el;
            });
        }

        var dataFilter = data
                .stream()
                .filter(Objects::nonNull)
                .filter(e -> Strings.isNotBlank(e.getCommodityTypeCategoryCode()))
                .filter(e -> e.getCommodityTypeCategoryCode().trim().startsWith(GlobalConstant.CODE_PHOI_THE)
                        || e.getCommodityTypeCategoryCode().trim().startsWith(GlobalConstant.CODE_AN_PHAM)
                        || e.getCommodityTypeCategoryCode().trim().startsWith(GlobalConstant.CODE_AN_PHAM_53))
                .toList();

        Map<String, List<InvAssignmentProduct>> dataGroup =
                dataFilter.stream()
                        .filter(el -> Strings.isNotBlank(el.getCommodityTypeCategoryCode()))
                        .collect(
                                Collectors.groupingBy(InvAssignmentProduct::getCommodityTypeCategoryCode));
        /// get commondityTypeCategory
        List<InvCommodityTypeCategory> typeCategories =
                invCommodityTypeCategoryRepository.findAllByLevel(3);
        var mapCodeL2 = typeCategories.stream()
                        .filter(Objects::nonNull)
                        .filter(el -> Strings.isNotBlank(el.getCode()))
                        .collect(Collectors.toMap(InvCommodityTypeCategory::getCode,
                                e->e,(e1,e2)->e1));
        dataGroup.forEach((e,listHH)->{
            InvAssignmentProduct hh = listHH.getFirst();
            if (Strings.isNotBlank(hh.getAssetName())) {
                hh.setCommodityNameL2(hh.getAssetName());
                hh.setCommodityNameL1(hh.getAssetName());
            }
            if (Strings.isNotBlank(hh.getCommodityTypeCategoryCode())) {
                var category = mapCodeL2.get(hh.getCommodityTypeCategoryCode());
                if (Objects.nonNull(category) && Strings.isNotBlank(category.getBreadcrumbCode())) {
                    List<String> commodityCodeLevel = Arrays.stream(category.getBreadcrumbCode()
                            .split(GlobalConstant.SEPARATOR_CATEGORY_CODE)).toList();
                    if (CollectionUtils.isNotEmpty(commodityCodeLevel)
                            && commodityCodeLevel.size() > 1) {
                        hh.setCommodityCodeL2(commodityCodeLevel.get(commodityCodeLevel.size() - 1).trim());
                        hh.setCommodityCodeL1(commodityCodeLevel.get(commodityCodeLevel.size() - 2).trim());
                    }
                }
            }
            var totalAmount = listHH.stream()
                    .map(item -> item.getTotalQuantity().multiply(
                            (Objects.nonNull(item.getUnitPrice())? item.getUnitPrice() : BigDecimal.ZERO)))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            var totalQuantity = listHH.stream()
                    .map(InvAssignmentProduct::getTotalQuantity)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            var unitPrice = totalAmount.divide(totalQuantity, 4, RoundingMode.HALF_UP);
            hh.setTotalAmount(totalAmount.setScale(0, RoundingMode.HALF_UP).longValue());
            hh.setTotalQuantity(totalQuantity);
            hh.setQuantityImported(totalQuantity.setScale(0, RoundingMode.HALF_UP).longValue());
            hh.setUnitPrice(unitPrice);
            dataResult.add(hh);
        });
        return dataResult;
    }
    // HoanNNT -- fix issue - MBBB 06/05 - end

}
