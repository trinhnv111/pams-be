package com.smart.disposal_usage.service.impl;

import com.smart.disposal_usage.model.response.OptionSelectBox;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.smart.client.exceptions.ApplicationException;
import com.smart.common.enums.Status;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.dto.CommonDto;
import com.smart.disposal_usage.model.dto.PublicationDetailLiquidationDto;
import com.smart.disposal_usage.model.dto.WhPublicationDetailDto;
import com.smart.disposal_usage.model.entity.DisposalInventory;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageOrders;
import com.smart.disposal_usage.model.entity.DisposalWhPublicationDetail;
import com.smart.disposal_usage.model.mapper.OptionSelectBoxMapper;
import com.smart.disposal_usage.model.mapper.WhPublicationDetailMapper;
import com.smart.disposal_usage.repository.DisposalDisposalUsageOrdersRepository;
import com.smart.disposal_usage.repository.DisposalInventoryRepository;
import com.smart.disposal_usage.repository.DisposalWhPublicationDetailRepository;
import com.smart.disposal_usage.service.DisposalCommonService;
import com.smart.disposal_usage.service.DisposalWarehouseService;
import com.smart.disposal_usage.service.DisposalWhPublicationService;
import com.smart.warehouse.repository.WarehouseRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class DisposalWhPublicationServiceImpl implements DisposalWhPublicationService {

    private final DisposalWhPublicationDetailRepository whPublicationDetailRepository;
    private final DisposalCommonService disposalCommonService;
    private final DisposalDisposalUsageOrdersRepository disposalDisposalUsageOrdersRepository;
    private final WarehouseRepository warehouseRepository;
    private final DisposalWarehouseService disposalWarehouseService;
    private final DisposalInventoryRepository inventoryRepository;
    private final DisposalDisposalUsageOrdersRepository disposalUsageOrdersRepository;



    @Override
    public List<WhPublicationDetailDto> getListPublicationsByCode(String code) {
        if (Strings.isNotBlank(code)) {
            var disposalUsageOrder = disposalDisposalUsageOrdersRepository
                    .findFirstByCode(code);
            if (Objects.nonNull(disposalUsageOrder)) {
                //
                var listPublicationDetail = whPublicationDetailRepository.findAllByCodeAndDeleted(code,
                        GlobalConstant.NOT_DELETE);
                if (CollectionUtils.isNotEmpty(listPublicationDetail)) {
                    var result = WhPublicationDetailMapper.INSTANCE.toListDto(listPublicationDetail);
                    // Lấy common code loại xuất hỗ trợ select box FER
                    var commonLoaiXuat = disposalCommonService.getOptionSelectCommon(GlobalConstant.COMMON_TYPE_LOAI_XUAT);
                    var optionLoaiXuat = OptionSelectBoxMapper.INSTANCE.toListOptionSelectBox(commonLoaiXuat);
                    var mappingLoaiXuat = commonLoaiXuat.stream()
                            .filter(Objects::nonNull)
                            .filter(e -> Strings.isNotBlank(e.getCommonCode()) && Strings.isNotBlank(e.getCommonName()))
                            .collect(Collectors.toMap(CommonDto::getCommonCode, CommonDto::getCommonName, (e1, e2) -> e1));
                    // Lấy list đơn vị nhận hỗ trợ select box FER
                    var warehouseLst = warehouseRepository.findAllByDeletedAndStatus(GlobalConstant.NOT_DELETE, Status.IS_ACTIVE);
//                    List<String> listGl = new ArrayList<>();
                    List<OptionSelectBox> optionWarehouse = new ArrayList<>();
                    if (Objects.nonNull(warehouseLst) && !warehouseLst.isEmpty()) {
                        var dataFilter = warehouseLst.stream()
                                .filter(Objects::nonNull)
                                .filter(el->Strings.isNotBlank(el.getGLCode()))
                                .filter(el->!el.getGLCode().trim().toUpperCase().contains(GlobalConstant.HO_GL_CODE)) /// CR_027
                                .distinct()
                                .toList();
                        for (var data : dataFilter) {
                            var parts = data.getName().split(GlobalConstant.TEXT_GACH_CHAN);/// HoanNNT - SSV - 17/05 - fix bugx mantis
                            var textLabel = parts.length >= 3 ? parts[1] :
                                    parts.length >= 1 ? parts[0] : String.valueOf(data.getName());
                            OptionSelectBox option = new OptionSelectBox();
                            option.setValue(data.getGLCode());
                            option.setLabel(data.getGLCode() + " - " + textLabel);
                            optionWarehouse.add(option);
                        }
                    }
                    // Lấy list hàng hóa DV cấp 2 hỗ trợ select box FER
                    var optionHHDVC2 = disposalWarehouseService.getOptionHHDVC2ByTypeNotLike(GlobalConstant.CODE_AN_PHAM);
                    // Lấy list common content hỗ trợ ô select bõ trên FE
                    List<CommonDto> listReasonUsing = disposalCommonService.getOptionSelectCommon(GlobalConstant.COMMON_TYPE_CO_SO_XUAT_DUNG_PUBLICATION);
                    var reasonUsing = disposalCommonService.getOptionSelectCommon(GlobalConstant.COMMON_TYPE_CO_SO_XUAT_DUNG_PUBLICATION);
                    var optionReasonUsingXuatDung = OptionSelectBoxMapper.INSTANCE
                            .toListOptionSelectBox(reasonUsing.stream()
                                    .filter(option->
                                            GlobalConstant.COMMON_GROUP_1.equals(option.getCommonGroup()))
                                    .toList());
                    var optionReasonUsingXuatHuy = OptionSelectBoxMapper.INSTANCE
                            .toListOptionSelectBox(reasonUsing.stream()
                                    .filter(option->
                                            GlobalConstant.COMMON_GROUP_2.equals(option.getCommonGroup()))
                                    .toList());
                    var mappingReasonUsing = reasonUsing.stream()
                            .filter(Objects::nonNull)
                            .filter(e -> Strings.isNotBlank(e.getCommonCode()) && Strings.isNotBlank(e.getCommonName()))
                            .collect(Collectors.toMap(CommonDto::getCommonCode, CommonDto::getCommonName, (e1, e2) -> e1));
                    result.forEach(el -> {
                        el.setOptiondisposalType(optionLoaiXuat);
                        el.setOptioncostReceivingUnitCode(optionWarehouse);
                        el.setOptionparentCommodityCodeL2(optionHHDVC2);
                        el.setOptionreasonUsingNotFilter(listReasonUsing);
                        if (Strings.isNotBlank(el.getDisposalType()) && Strings.isNotBlank(mappingLoaiXuat.get(el.getDisposalType()))) {
                            el.setDisposalTypeName(mappingLoaiXuat.get(el.getDisposalType()));
                        }
                        if (GlobalConstant.COMMON_CODE_XUAT_DUNG.equals(el.getDisposalType())) {
                            el.setOptionreasonUsing(optionReasonUsingXuatDung);
                        } else if (GlobalConstant.COMMON_CODE_XUAT_HUY.equals(el.getDisposalType())) {
                            el.setOptionreasonUsing(optionReasonUsingXuatHuy);
                        }
                        if (Strings.isNotBlank(el.getReasonUsing())
                                && Strings.isNotBlank(mappingReasonUsing.get(el.getReasonUsing()))) {
                            el.setReasonUsingText(mappingReasonUsing.get(el.getReasonUsing()));
                        }
                        if (Strings.isNotBlank(el.getCostReceivingUnitCode())) {
                            var glView = optionWarehouse.stream().filter(Objects::nonNull)
                                    .filter(gl -> el.getCostReceivingUnitCode().trim().equalsIgnoreCase(gl.getValue().trim()))
                                    .findFirst().orElse(null);
                            if (Objects.nonNull(glView)) {
                                el.setCostReceivingUnitCodeView(glView.getLabel());
                            }
                        }
                    });
                    return result;
                }
            }
        }
        return new ArrayList<>();
    }

    @Override
    public WhPublicationDetailDto updatePublicationDetail(Long id, WhPublicationDetailDto dto) {
        DisposalWhPublicationDetail detail = whPublicationDetailRepository.findById(id).orElseThrow(() -> new ApplicationException(" not found"));
        ///  22/04/2025 BEGINNNNNN
        DisposalWhDisposalUsageOrders orders = disposalDisposalUsageOrdersRepository.findByCodeAndDeleted(detail.getCode(), 0);
        if(orders == null) {
            throw new RuntimeException("not found");
        }
        // 24/04/2025 BUG-C0425-0262 BEGINNNNNNNNNNN
        if (orders.getStatus() != 1 && orders.getStatus() != 3) {
            throw new RuntimeException("Không được sửa bản ghi");

        }
        // 24/04/2025 BUG-C0425-0261 BEGINNNNNNNNNNN
        ///  22/04/2025 ENDDDDDD
        /// HoanNNT SSV - 18/4 - begin
        if (dto.getInventoryId() == null) {
            throw new ApplicationException("Lỗi không tìm thấy inventory");
        }
        DisposalInventory disposalInventory = inventoryRepository.findById(dto.getInventoryId()).orElseThrow(() -> new ApplicationException("Lỗi không tìm thấy inventory"));
        if (dto.getQuantityUsed() == null || dto.getQuantityUsed() <= 0) {
            throw new ApplicationException("Số lượng thanh lý phải lớn hơn 0");
        }
        if (dto.getQuantityUsed() > (disposalInventory.getQuantity() - disposalInventory.getExportquantity())) {
            throw new ApplicationException("Số lượng thanh lý phải nhỏ hơn hoặc bằng số lượng tồn kho");
        }
        if (Strings.isBlank(dto.getCostReceivingUnitCode())) {
            throw new ApplicationException("Mã đơn vị nhận chi phí không được để trống");
        }
        if (Strings.isBlank(dto.getParentCommodityCodeL2())) {
            throw new ApplicationException("Tên HHDV cấp 2 không được để trống");
        }
        /// HoanNNT SSV - 18/4 - end
        detail.setParentCommodityCodeL2(dto.getParentCommodityCodeL2());
        detail.setCostReceivingUnitCode(dto.getCostReceivingUnitCode());


        whPublicationDetailRepository.save(detail);

        return WhPublicationDetailMapper.INSTANCE.toDto(detail);
    }

    @Override
    @Transactional
    public void deletePublicationDetail(Long id) {
        DisposalWhPublicationDetail detail = whPublicationDetailRepository.findById(id).orElseThrow(() ->
                new ApplicationException("Không tìm thấy thông tin bản ghi"));
        ///  22/04/2025 BEGINNNNNN
        DisposalWhDisposalUsageOrders orders = disposalDisposalUsageOrdersRepository.findByCodeAndDeleted(detail.getCode(), 0);
        if(orders == null) {
            throw new ApplicationException("Không tìm thấy thông tin phiếu");
        }
        // 24/04/2025 BUG-C0425-0262 BEGINNNNNNNNNNN
        if (orders.getStatus() != 1) {
            throw new ApplicationException("Không được xóa bản ghi");
        }
        // 24/04/2025 BUG-C0425-0262 BEGINNNNNNNNNNN
        ///  22/04/2025 ENDDDDDD
        detail.setDeleted(GlobalConstant.IS_DELETE);
        whPublicationDetailRepository.save(detail); /// HoanNNT - MBB - 08/05
    }

    @Override
    @Transactional
    public WhPublicationDetailDto createPublicationDetail(WhPublicationDetailDto dto) {

        // 24/04/2025 BUG-C0425-0261 BEGINNNNNNNNNNN
        DisposalWhDisposalUsageOrders order = disposalUsageOrdersRepository.findByCodeAndDeleted(dto.getCode(), 0);

        if(order == null) {
            throw new ApplicationException("Disposal usage order not found");
        }
        if(order.getStatus() != 1 && order.getStatus() != 3) {
            throw new ApplicationException("Bản ghi không được thêm/sửa");
        }
        // 24/04/2025 BUG-C0425-0261 ENDDDDDDDD

        if (dto.getInventoryId() == null) {
            throw new ApplicationException("Lỗi không tìm thấy inventory");
        }
        DisposalInventory disposalInventory = inventoryRepository.findById(dto.getInventoryId()).orElseThrow(() -> new ApplicationException("Lỗi không tìm thấy inventory"));
        if (dto.getQuantityUsed() == null || dto.getQuantityUsed() <= 0) {
            throw new ApplicationException("Số lượng thanh lý phải lớn hơn 0");
        }
        if (dto.getQuantityUsed() > (disposalInventory.getQuantity() - disposalInventory.getExportquantity())) {
            throw new ApplicationException("Số lượng thanh lý phải nhỏ hơn hoặc bằng số lượng tồn kho");
        }
        if (Strings.isBlank(dto.getCostReceivingUnitCode())) {
            throw new ApplicationException("Mã đơn vị nhận chi phí không được để trống");
        }
        if (Strings.isBlank(dto.getParentCommodityCodeL2())) {
            throw new ApplicationException("Tên HHDV cấp 2 không được để trống");
        }
        DisposalWhPublicationDetail detail = WhPublicationDetailMapper.INSTANCE.toEntity(dto);
        detail.setCode(dto.getCode());
        detail.setCreatedBy("");
        detail.setDeleted(GlobalConstant.NOT_DELETE);
        detail.setCreatedDTG(LocalDateTime.now());
        if (dto.getInventoryId() == null) {
            throw new ApplicationException("Thiếu inventory id");
        }
        detail.setInventoryId(dto.getInventoryId());
        whPublicationDetailRepository.save(detail);
        return WhPublicationDetailMapper.INSTANCE.toDto(detail);
    }

    @Override
    @Async
    public void savePublicationDetails(List<PublicationDetailLiquidationDto> publicationDetailDtos, String code) {
        log.info("save publication details---------------"+ LocalDateTime.now());
        for(PublicationDetailLiquidationDto dto : publicationDetailDtos) {
            DisposalWhPublicationDetail detail = WhPublicationDetailMapper.INSTANCE.dtoToEntity(dto);
            detail.setCode(code);
            detail.setWarehouseID(dto.getWarehouseId());
            detail.setDeleted(GlobalConstant.NOT_DELETE);
            if (detail.getInventoryId() != null) {
                BigDecimal unitPrice = inventoryRepository.findUnitPriceByInventoryId(detail.getInventoryId());
                detail.setUnitPrice(unitPrice);
            }
            whPublicationDetailRepository.save(detail);
        }
    }


}


