package com.smart.disposal_usage.service.validate;


import com.microsoft.sqlserver.jdbc.SQLServerException;
import com.smart.common.enums.Status;
import com.smart.disposal_usage.repository.DisposalWarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Component;
import com.smart.client.exceptions.ApplicationException;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.dto.DisposalUsageDetailsDto;
import com.smart.disposal_usage.model.dto.InventoryDto;
import com.smart.disposal_usage.model.dto.WhPublicationDetailDto;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageDetails;
import com.smart.disposal_usage.model.entity.DisposalWhPublicationDetail;
import com.smart.disposal_usage.model.mapper.DisposalUsageDetailsMapper;
import com.smart.disposal_usage.repository.DisposalDisposalUsageDetailsRepository;
import com.smart.disposal_usage.repository.DisposalWhPublicationDetailRepository;
import com.smart.disposal_usage.repository.NativeQueryRepository;
import com.smart.disposal_usage.service.DisposalCommonService;

import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class DisposalUsageDetailsValidate {

    private final NativeQueryRepository nativeQueryRepository;
    private final DisposalCommonService disposalCommonService;
    private final DisposalDisposalUsageDetailsRepository disposalUsageDetailsRepository; /// HoanNNT SSV - 12/05
    private final DisposalWhPublicationDetailRepository whPublicationDetailRepository; /// HoanNNT SSV - 12/05
    private final DisposalWarehouseRepository disposalWarehouseRepository; /// HoanNNT SSV - 12/05


    public List<InventoryDto> validateInventoryFromExcel(List<InventoryDto> lstInventory) {
        Map<Integer, Integer> exportSumByInventory = new HashMap<>(); /// HoanNNT SSV - 12/05
        for (InventoryDto item : lstInventory) {
            List<String> dataMissing = new ArrayList<String>();
            List<String> dataError = new ArrayList<String>();
            if (Strings.isNotBlank(item.getTag())) {
                if (Strings.isBlank(item.getCommodityCodeL2())) {
                    dataError.add("Không tìm thấy id thẻ " + item.getTag()
                            + " trong hệ thống hoặc đang được trình phê duyệt");
                } else if (Objects.isNull(item.getWareHouseID())
                        && Strings.isNotBlank(item.getWarehouseCode())) {
                    dataError.add("Không tìm thấy id thẻ " + item.getTag()
                            + " trong mã kho " + item.getWarehouseCode());
                }
//                if (!GlobalConstant.INVENTORY_TAG_ACTIVE.equals(item.getActiveTag())) {/// HoanNNT - SSV - 26/04 - fix bugx mantis
//                    dataError.add("ID thẻ đang được trình phê duyệt");/// HoanNNT - SSV - 26/04 - fix bugx mantis
//                }/// HoanNNT - SSV - 26/04 - fix bugx mantis
                if (Strings.isBlank(item.getCostReceivingUnitCode())) {
                    dataMissing.add("mã đơn vị nhận chi phí");
                } else if (item.getCostReceivingUnitCode().contains(GlobalConstant.HO_GL_CODE)) {/// CR_027
                    dataError.add("Mã Đơn vị nhận không thể là HO");
                } else if (Strings.isBlank(item.getReceivingUnit())) {
                    dataError.add("Không tìm thấy mã Đơn vị nhận chi phí " + item.getCostReceivingUnitCode()
                            + " trong trong hệ thống");
                }
                if (Strings.isBlank(item.getDisposalTypeName())) {
                    dataMissing.add("loại xuất");
                } else if (Strings.isBlank(item.getDisposalType())) {
                    dataError.add("Không tìm thấy loại xuất " + item.getDisposalTypeName()
                            + " trong hệ thống");
                }
                if (Strings.isBlank(item.getContentText())) {
                    dataMissing.add("cơ sở xuất dùng/xuất huỷ");
                } else if (Strings.isBlank(item.getContent())) {
                    dataError.add("Không tìm thấy cơ sở xuất dùng/xuất huỷ " + item.getContentText()
                            + " trong hệ thống");
                }
                if (CollectionUtils.isNotEmpty(dataMissing)
                        || CollectionUtils.isNotEmpty(dataError)) {
                    var detailsError = new StringBuilder();
                    if (CollectionUtils.isNotEmpty(dataMissing)) {
                        detailsError.append("Thiếu: ").append(Strings.join(dataMissing, ','));
                    }
                    if (CollectionUtils.isNotEmpty(dataError)) {
                        detailsError.append(Strings.join(dataError, ','));
                    }
                    item.setErrorExcel(detailsError.toString());
                }
            } else {
                int currentExportSum = exportSumByInventory.getOrDefault(item.getInventoryId(), 0); /// HoanNNT SSV - 12/05
                if (Strings.isBlank(item.getWarehouseCode())) {
                    dataMissing.add("mã kho");
                }
                if (Strings.isBlank(item.getCommodityCodeL2()) && Strings.isBlank(item.getCardPortal())) {
                    dataMissing.add("mã cấp 2 và tên card portal");
                } else {
                    if (Objects.isNull(item.getInventoryId())) {
                        if (Strings.isNotBlank(item.getCommodityCodeL2())) {
                            dataError.add("Không tìm thấy mã cấp 2 " + item.getCommodityCodeL2()
                                    + " trong kho");
                        }
                        if (Strings.isNotBlank(item.getCardPortal())) {
                            dataError.add("Không tìm thấy tên card portal " + item.getCardPortal()
                                    + " trong kho");
                        }
                    } else { /// HoanNNT SSV - 12/05
                        exportSumByInventory.put(item.getInventoryId(), currentExportSum + item.getTotalUsedQuantity());/// HoanNNT SSV - 12/05
                    }
                }
                if (Strings.isBlank(item.getCostReceivingUnitCode())) {
                    dataMissing.add("mã đơn vị nhận chi phí");
                }
                if (Strings.isBlank(item.getDisposalTypeName())) {
                    dataMissing.add("loại xuất");
                } else if (Strings.isBlank(item.getDisposalType())) {
                    dataError.add("Không tìm thấy loại xuất " + item.getDisposalTypeName()
                            + " trong hệ thống");
                }
                if (Strings.isBlank(item.getContentText())) {
                    dataMissing.add("cơ sở xuất dùng/xuất huỷ");
                } else if (Strings.isBlank(item.getContent())) {
                    dataError.add("Không tìm thấy cơ sở xuất dùng/xuất huỷ " + item.getContentText()
                            + " trong hệ thống");
                }
                if (Objects.isNull(item.getTotalUsedQuantity())) {
                    if (Strings.isBlank(item.getTotalUsedQuantityStr())) {
                        dataMissing.add("thông tin số lượng");
                    } else {
                        dataError.add("Số lượng sai kiểu dữ liệu");
                    }
                } else if (item.getTotalUsedQuantity() <= 0) {
                    dataError.add("Số lượng không được nhỏ hơn 1");
                } else if (Objects.nonNull(item.getInventoryId())
                        && item.getRemainQuantity() < item.getTotalUsedQuantity()) {
                    dataError.add("Số lượng trong kho chỉ còn " + item.getRemainQuantity()
                            + ", vui lòng kiểm tra lại thông tin số lượng");
                } else if (Objects.nonNull(item.getInventoryId())) { /// HoanNNT SSV - 12/05 -- begin
                    if (currentExportSum + item.getTotalUsedQuantity() > item.getRemainQuantity()) {
                        dataError.add("Hàng hóa " + item.getCommodityNameL2()
                                + " trong kho " + item.getWarehouseName()
                                + " không đủ số lượng xuất");
                    } /// HoanNNT SSV - 12/05 -- end
                }
                if (CollectionUtils.isNotEmpty(dataMissing)
                        || CollectionUtils.isNotEmpty(dataError)) {
                    var detailsError = new StringBuilder();
                    if (CollectionUtils.isNotEmpty(dataMissing)) {
                        detailsError.append("Thiếu: ").append(Strings.join(dataMissing, ','));
                    }
                    if (CollectionUtils.isNotEmpty(dataError)) {
                        detailsError.append(Strings.join(dataError, ','));
                    }
                    item.setErrorExcel(detailsError.toString());
                }
            }
        }
        return lstInventory;
    }

    public List<WhPublicationDetailDto> validatePublicationDetailFromExcel
            (List<WhPublicationDetailDto> whPublicationDetailDtos) {
        for (WhPublicationDetailDto item : whPublicationDetailDtos) {
            List<String> dataMissing = new ArrayList<String>();
            List<String> dataError = new ArrayList<String>();
            if (Strings.isBlank(item.getWarehouseCode())) {
                dataMissing.add("mã kho");
            } else if (Objects.isNull(item.getWarehouseID())) {
                dataError.add("Không tìm thấy mã kho " + item.getWarehouseCode()
                        + " trong hệ thống");
            }
            if (Strings.isBlank(item.getCommodityCodeL2())) {
                dataMissing.add("mã ấn phẩm");
            } else {
                if (Objects.isNull(item.getInventoryId())) {
                    dataError.add("Không tìm thấy mã ấn phẩm " + item.getCommodityCodeL2()
                            + " trong kho");
                }
            }
            if (Strings.isBlank(item.getDisposalTypeName())) {
                dataMissing.add("loại xuất");
            } else if (Strings.isBlank(item.getDisposalType())) {
                dataError.add("Không tìm thấy loại xuất " + item.getDisposalType()
                        + " trong hệ thống");
            }
            if (Strings.isBlank(item.getReasonUsingText())) {
                dataMissing.add("cơ sở xuất dùng/xuất huỷ");
            } else if (Strings.isBlank(item.getReasonUsing())) {
                dataError.add("Không tìm thấy cơ sở xuất dùng/xuất huỷ " + item.getReasonUsingText()
                        + " trong hệ thống");
            }
            if (Objects.isNull(item.getTotalPublications())) {
                if (Strings.isBlank(item.getTotalPublicationsStr())) {
                    dataMissing.add("thông tin số lượng xuất dùng");
                } else {
                    dataError.add("Số lượng xuất dùng sai kiểu dữ liệu");
                }
            } else if (item.getRemainQuantity() < item.getTotalPublications()) {
                dataError.add("Số lượng trong kho chỉ còn " + item.getRemainQuantity()
                        + ", vui lòng kiểm tra lại thông tin số lượng");
            }
            if (Strings.isBlank(item.getParentCommodityCodeL2())) {
                dataMissing.add("mã HHDV cấp 2");
            } else if (Strings.isBlank(item.getParentCommodityNameL2())) {
                dataError.add("Không tìm thấy mã HHDV cấp 2 " + item.getParentCommodityCodeL2()
                        + " trong kho");
            }
            if (Strings.isBlank(item.getCostReceivingUnitCode())) {
                dataMissing.add("mã Đơn vị nhận chi phí");
            } else if (Strings.isBlank(item.getReceivingUnit())) {
                dataError.add("Không tìm thấy mã Đơn vị nhận chi phí " + item.getCostReceivingUnitCode()
                        + " trong trong hệ thống");
            } else if (item.getCostReceivingUnitCode().contains(GlobalConstant.HO_GL_CODE)) {/// CR_027
                dataError.add("Mã Đơn vị nhận không thể là HO");
            }
            if (CollectionUtils.isNotEmpty(dataMissing)
                    || CollectionUtils.isNotEmpty(dataError)) {
                var detailsError = new StringBuilder();
                if (CollectionUtils.isNotEmpty(dataMissing)) {
                    detailsError.append("Thiếu: ").append(Strings.join(dataMissing, ','));
                }
                if (CollectionUtils.isNotEmpty(dataError)) {
                    detailsError.append(Strings.join(dataError, ','));
                }
                item.setErrorExcel(detailsError.toString());
            }
        }
        return whPublicationDetailDtos;
    }

    public void validateInventory(DisposalUsageDetailsDto dto) throws ApplicationException {
        /// HoanNNT - SSVN - 24/04 - BUG-D0425-0096 - PENTEST - begin
        ///  lấy data common cơ sở xuất dùng để check
        var commonCSXD = disposalCommonService.getOptionSelectCommon(GlobalConstant.COMMON_TYPE_CO_SO_XUAT_DUNG);
        ///  lấy data common cơ sở xuất dùng để check
        var commonLoaiXuat = disposalCommonService.getOptionSelectCommon(GlobalConstant.COMMON_TYPE_LOAI_XUAT);

        List<String> error = new ArrayList<>();
        if (Strings.isBlank(dto.getDisposalType())) {
            error.add("Loại xuất không được để trống");
        } else if (commonLoaiXuat.stream().noneMatch(el -> el.getCommonCode().equals(dto.getDisposalType()))) {
            error.add("Giá trị loại xuất không có trong hệ thống");
        }
        if (Strings.isBlank(dto.getContent())) {
            error.add("Cơ sở xuất dùng/Xuất dùng phôi lỗi hỏng không được để trống");
        } else if (commonCSXD.stream().noneMatch(el -> el.getCommonCode().equals(dto.getContent()))) {
            error.add("Giá trị cơ sở xuất dùng/Xuất dùng phôi lỗi hỏng không có trong hệ thống");
        }
        /// HoanNNT - SSVN - 24/04 - BUG-D0425-0096 - PENTEST - end
        if (Objects.isNull(dto.getTotalUsedQuantity())) {
            error.add("Số lượng xuất không được để trống");
        } else if (dto.getTotalUsedQuantity() <= 0) {
            error.add("Số lượng xuất phải lớn hơn 0");
        } else if (Objects.isNull(dto.getRemainQuantity())) {
            error.add("Không tìm thấy thông tin số lượng tồn kho");
        } else if (dto.getRemainQuantity() < dto.getTotalUsedQuantity()) {
            error.add("Số lượng tồn kho nhỏ hơn số lượng cần xuất kho");
        } else if (Strings.isNotBlank(dto.getCode()) && Objects.nonNull(dto.getInventoryId())) { /// HoanNNT SSV - 12/05 - begin
            var disposalDetailCheck = disposalUsageDetailsRepository.findAllByCodeAndDeletedAndInventoryId(
                    dto.getCode(), GlobalConstant.NOT_DELETE, dto.getInventoryId()
            );
            if (CollectionUtils.isNotEmpty(disposalDetailCheck)) {
                var totalUsedQuantityWithInventory = disposalDetailCheck.stream()
                        .filter(Objects::nonNull)
                        .filter(e -> Objects.nonNull(e.getId())
                                && (!e.getId().equals(dto.getId()) && !e.getId().equals(dto.getIdDisposalUsageDetails())))
                        .map(DisposalWhDisposalUsageDetails::getTotalUsedQuantity)
                        .filter(Objects::nonNull)
                        .mapToInt(Integer::intValue)
                        .sum();
                if (dto.getRemainQuantity() < (dto.getTotalUsedQuantity() + totalUsedQuantityWithInventory)) {
                    error.add("Số lượng tồn kho nhỏ hơn tổng số lượng cần xuất kho trong đề nghị");
                }
            } /// HoanNNT SSV - 12/05 - end
        }
        if (Objects.isNull(dto.getCostReceivingUnitCode())) {
            error.add("Mã đơn vị nhận chi phí không được để trống");
        } else if (dto.getCostReceivingUnitCode().contains(GlobalConstant.HO_GL_CODE)) {/// CR_027
            error.add("Mã Đơn vị nhận không thể là HO");
        }
        if (Strings.isNotBlank(dto.getTag()) && Strings.isNotBlank(dto.getWarehouseCode())) {
            var dataTag = nativeQueryRepository.findAllByWarehouseCodeAndActiveAndTag(
                    dto.getWarehouseCode(), dto.getTag());
            if (Objects.isNull(dataTag)) {
                error.add("ID thẻ không tồn tại trong kho");
            } else if (!GlobalConstant.INVENTORY_TAG_ACTIVE.equals(dataTag.getActiveTag())) {/// HoanNNT - SSV - 26/04 - fix bugx mantis
                error.add("ID thẻ đang được trình phê duyệt");/// HoanNNT - SSV - 26/04 - fix bugx mantis
            }
        }
        /// VALIDATE MAX LENGTHHHHHHHHHHHHHHHHHHHH
        if(dto.getTag() != null && dto.getTag().length() > 995) {
            throw  new ApplicationException("Id thẻ không được vượt quá 995 ký tự");
        }
        if (CollectionUtils.isNotEmpty(error)) {
            log.info("FALSE VALIDATE");
            throw new ApplicationException(String.join(",\n", error));
        }
    }

    public void validateListInventory(List<DisposalUsageDetailsDto> dtos) throws ApplicationException, SQLServerException {
        List<String> error = new ArrayList<>();
        /// Lấy list warehouse code của ấn phẩm và phôi thẻ để tìm data theo kho

        List<InventoryDto> dataFromDbWithTag = new ArrayList<>();
//        if (CollectionUtils.isNotEmpty(listTag)) {
//            var listTagPatition = ListUtils.partition(listTag, 500);
//            for (var listWarehouse : listWarehouseInventoryPatition) {
//                dataFromDbWithTag.addAll(listTagPatition.stream()
//                        .flatMap(tag ->
//                                nativeQueryRepository.findAllByWarehouseCodeInAndActiveAndTag(listWarehouse,
//                                        tag).stream())
//                        .toList());
//            }
//        }
        var listTagCheck = dtos.stream()
                .filter(Objects::nonNull)
                .filter(el->Strings.isNotBlank(el.getTag()))
                .toList();
        if (CollectionUtils.isNotEmpty(listTagCheck)) {
            var resultValidate = nativeQueryRepository.validateIdTheTrongKho(listTagCheck);
            if (CollectionUtils.isNotEmpty(resultValidate)) {
                for (var validateTag : resultValidate) {
                    error.add("ID thẻ "+ validateTag.getTag()  +" không tồn tại trong kho " + validateTag.getWarehouseID());
                }
            }
        }
        /// validate all list
        if (dtos.stream().anyMatch(el ->
                Strings.isBlank(el.getDisposalType()))) {
            error.add("Có phôi thẻ để trống loại xuất");
        }
        if (dtos.stream().anyMatch(el ->
                Strings.isBlank(el.getContent()))) {
            error.add("Có phôi thẻ để trống cơ sở xuất dùng/Xuất dùng phôi lỗi hỏng");
        }
        if (dtos.stream().anyMatch(el ->
                Objects.isNull(el.getTotalUsedQuantity()))) {
            error.add("Có phôi thẻ để trống Số lượng xuất");
        }
        if (dtos.stream().anyMatch(el ->
                Objects.isNull(el.getRemainQuantity()))) {
            error.add("Có phôi thẻ để trống số lượng tồn kho");
        }
        if (dtos.stream().anyMatch(el ->
                Objects.isNull(el.getCostReceivingUnitCode()))) {
            error.add("Có phôi thẻ để trống mã đơn vị nhận chi phí");
        } else if (dtos.stream().anyMatch(el ->
                el.getCostReceivingUnitCode().contains(GlobalConstant.HO_GL_CODE))) {/// CR_027
            error.add("Có phôi thẻ có Mã Đơn vị nhận chi phí là HO");
        }
        if (dtos.stream()
                .filter(el -> Objects.nonNull(el.getTotalUsedQuantity()))
                .anyMatch(el -> el.getTotalUsedQuantity() <= 0)) {
            error.add("Có phôi thẻ có Số lượng xuất nhỏ hơn hoặc bằng 0");
        }
        ///  map lại 1 lần nữa để check số lượng tồn kho khi có từ 2 dòng hàng hóa giống nhau trở lên;
        var cloneLstCheck = DisposalUsageDetailsMapper.INSTANCE.cloneLstDtos(dtos);
        var disposalDetailMappingInventoryId = cloneLstCheck.stream()
                .filter(Objects::nonNull)
                .filter(e -> Objects.nonNull(e.getInventoryId()))
                .collect(Collectors.toMap(DisposalUsageDetailsDto::getInventoryId,
                        e -> e, (e1, e2) -> {
                            if (Objects.isNull(e1.getRemainQuantity()) && Objects.nonNull(e2.getRemainQuantity())) {
                                e1.setRemainQuantity(e2.getRemainQuantity());
                            }
                            e1.setTotalUsedQuantity((Objects.nonNull(e1.getTotalUsedQuantity()) ? e1.getTotalUsedQuantity() : 0)
                                    + (Objects.nonNull(e2.getTotalUsedQuantity()) ? e2.getTotalUsedQuantity() : 0));
                            return e1;
                        }));
        disposalDetailMappingInventoryId.forEach((id, el) -> {
            if (Objects.nonNull(el.getTotalUsedQuantity()) &&
                    Objects.nonNull(el.getRemainQuantity()) &&
                    el.getRemainQuantity() < el.getTotalUsedQuantity()) {
                error.add("Hàng hóa " + el.getCommodityNameL2()
                        + ": Số lượng tồn kho nhỏ hơn số lượng cần xuất kho");
            }
        });
        if (CollectionUtils.isNotEmpty(error)) {
            log.info("FALSE VALIDATE");
            throw new ApplicationException(String.join(",\n", error));
        }
    }

    public void validateListPublication(List<DisposalWhPublicationDetail> entitys)
            throws ApplicationException {
        List<String> error = new ArrayList<>();
        /// validate all list
        if (entitys.stream().anyMatch(el ->
                Strings.isBlank(el.getWarehouseCode()))) {
            error.add("Có ấn phẩm không xác định mã kho");
        }
        if (entitys.stream().anyMatch(el ->
                Strings.isBlank(el.getCommodityCodeL2()))) {
            error.add("Có ấn phẩm không xác định mã ấn phẩm");
        }
        if (entitys.stream().anyMatch(el ->
                Objects.isNull(el.getInventoryId()))) {
            error.add("Có ấn phẩm không xác định id hàng hóa trong kho");
        }
        if (entitys.stream().anyMatch(el ->
                Strings.isBlank(el.getDisposalType()))) {
            error.add("Có ấn phẩm thiếu loại xuất");
        }
        if (entitys.stream().anyMatch(el ->
                Strings.isBlank(el.getReasonUsing()))) {
            error.add("Có ấn phẩm thiếu cơ sở xuất dùng/xuất huỷ");
        }
        if (entitys.stream().anyMatch(el ->
                Strings.isBlank(el.getParentCommodityCodeL2()))) {
            error.add("Có ấn phẩm thiếu mã HHDV cấp 2");
        }
        if (entitys.stream().anyMatch(el ->
                Strings.isBlank(el.getCostReceivingUnitCode()))) {
            error.add("Có ấn phẩm thiếu Đơn vị nhận");
        } else if (entitys.stream().anyMatch(el ->
                el.getCostReceivingUnitCode().contains(GlobalConstant.HO_GL_CODE))) {/// CR_027
            error.add("Có ấn phẩm có Mã Đơn vị nhận chi phí là HO");
        }
        if (entitys.stream().anyMatch(el ->
                Objects.isNull(el.getTotalPublications()))) {
            error.add("Có ấn phẩm thiếu Tổng số lượng");
        }
        if (entitys.stream()
                .filter(el -> Objects.nonNull(el.getTotalPublications()))
                .anyMatch(el -> el.getTotalPublications() <= 0)) {
            error.add("Có ấn phẩm có Tổng số lượng nhỏ hơn hoặc bằng 0");
        }
        ///  map lại 1 lần nữa để check số lượng tồn kho khi có từ 2 dòng hàng hóa giống nhau trở lên;
        var disposalDetailMappingInventoryId = entitys.stream()
                .filter(Objects::nonNull)
                .filter(e -> Objects.nonNull(e.getInventoryId()))
                .collect(Collectors.toMap(DisposalWhPublicationDetail::getInventoryId,
                        e -> e, (e1, e2) -> {
                            if (Objects.isNull(e1.getQuantity()) && Objects.nonNull(e2.getQuantity())) {
                                e1.setQuantity(e2.getQuantity());
                            }
                            e1.setTotalPublications((Objects.nonNull(e1.getTotalPublications()) ? e1.getTotalPublications() : 0)
                                    + (Objects.nonNull(e2.getTotalPublications()) ? e2.getTotalPublications() : 0));
                            return e1;
                        }));
        disposalDetailMappingInventoryId.forEach((id, el) -> {
            if (Objects.nonNull(el.getTotalPublications()) &&
                    Objects.nonNull(el.getQuantity()) &&
                    el.getQuantity() < el.getTotalPublications()) {
                error.add("Ấn phẩm " + el.getCommodityNameL2()
                        + ": Số lượng tồn kho nhỏ hơn số lượng cần xuất kho");
            }
        });
        if (CollectionUtils.isNotEmpty(error)) {
            log.info("FALSE VALIDATE");
            throw new ApplicationException(String.join(",\n", error));
        }
    }

    public void validatePublication(WhPublicationDetailDto dto) throws ApplicationException {
        List<String> error = new ArrayList<>();
        /// validate all list
        if (Strings.isBlank(dto.getWarehouseCode())) {
            error.add("Ấn phẩm không xác định mã kho");
        }
        if (Strings.isBlank(dto.getCommodityCodeL2())) {
            error.add("Ấn phẩm không xác định mã ấn phẩm");
        }
        if (Objects.isNull(dto.getInventoryId())) {
            error.add("Ấn phẩm không xác định id hàng hóa trong kho");
        }
        if (Strings.isBlank(dto.getDisposalType())) {
            error.add("Ấn phẩm thiếu loại xuất");
        }
        if (Strings.isBlank(dto.getReasonUsing())) {
            error.add("Ấn phẩm thiếu cơ sở xuất dùng/xuất huỷ");
        }
        if (Strings.isBlank(dto.getParentCommodityCodeL2())) {
            /// HoanNNT - SSVN - 24/04 - BUG-D0425-0096 - PENTEST - begin
            if (Strings.isNotBlank(dto.getParentCommodityNameL2())) {
                error.add("Giá trị HHDV cấp 2 không có trong hệ thống");
            } else {
                error.add("Ấn phẩm thiếu tên HHDV cấp 2");
            }
            /// HoanNNT - SSVN - 24/04 - BUG-D0425-0096 - PENTEST - end
        }
        if (Strings.isBlank(dto.getCostReceivingUnitCode())) {
            error.add("Ấn phẩm thiếu mã Đơn vị nhận");
        } else if (dto.getCostReceivingUnitCode().contains(GlobalConstant.HO_GL_CODE)) {/// CR_027
            error.add("Mã Đơn vị nhận không thể là HO");
        }
        if (Objects.isNull(dto.getTotalPublications())) {
            error.add("Ấn phẩm thiếu Tổng số lượng");
        } else if (dto.getTotalPublications() <= 0) {
            error.add("Tổng số lượng phải lớn hơn 0");
        } else if (Objects.isNull(dto.getRemainQuantity()) || dto.getTotalPublications() > dto.getRemainQuantity()) {
            error.add("Tổng số lượng không được lớn hơn số lượng tồn kho");
        } else if (Strings.isNotBlank(dto.getCode()) && Objects.nonNull(dto.getInventoryId())) { /// HoanNNT SSV - 12/05 - begin
            var disposalDetailCheck = whPublicationDetailRepository.findAllByCodeAndDeletedAndInventoryId(
                    dto.getCode(), GlobalConstant.NOT_DELETE, dto.getInventoryId()
            );
            if (CollectionUtils.isNotEmpty(disposalDetailCheck)) {
                var totalPublicationsWithInventory = disposalDetailCheck.stream()
                        .filter(Objects::nonNull)
                        .filter(e -> Objects.nonNull(e.getId())
                                && (!e.getId().equals(dto.getId())))
                        .map(DisposalWhPublicationDetail::getTotalPublications)
                        .filter(Objects::nonNull)
                        .mapToInt(Integer::intValue)
                        .sum();
                if (dto.getRemainQuantity() < (dto.getTotalPublications() + totalPublicationsWithInventory)) {
                    error.add("Số lượng tồn kho nhỏ hơn tổng số lượng cần xuất kho trong đề nghị");
                }
            } /// HoanNNT SSV - 12/05 - end
        }
        if (CollectionUtils.isNotEmpty(error)) {
            log.info("FALSE VALIDATE");
            throw new ApplicationException(String.join(",\n", error));
        }
    }

//    public void validateWithPublication(List<DisposalUsageDetailMapPublicationDto> dto) throws ApplicationException {
//        List<String> error = new ArrayList<>();
//        var dataClone = WhPublicationDetailMapper.INSTANCE.cloneLstDisposalUsageDetailMapPublicationDto(dto);
//        /// Tính tổng hàng hóa còn lại so với sl Xuất
//        /// lấy ra chi tiết thông tin ấn phẩm theo id
//        var chiTietAnPhamTheoIdAnPham = dataClone.stream()
//                .filter(Objects::nonNull)
//                .filter(el->Objects.nonNull(el.getIdAnPham())
//                        && Strings.isNotBlank(el.getCodeAnPham()))
//                .collect(Collectors.collectingAndThen(
//                        Collectors.toMap(
//                                DisposalUsageDetailMapPublicationDto::getIdAnPham,
//                                Function.identity(), // lấy object đầu tiên có idAnPham đó
//                                (e1, e2) -> e1 // giữ lại object đầu tiên
//                        ),
//                        map -> new ArrayList<>(map.values())
//                ));
//        var tongSoLuongAnPhamTheoCodeAnPham = chiTietAnPhamTheoIdAnPham.stream()
//                .collect(Collectors.toMap(e->e.getCodeAnPham()+ "|" +e.getIdKho(),
//                        e->e,
//                        (e1,e2)-> {
//                            e1.setSLAnPhamNhapKho((Objects.nonNull(e1.getSLAnPhamNhapKho()) ? e1.getSLAnPhamNhapKho() : 0)
//                                    + (Objects.nonNull(e2.getSLAnPhamNhapKho()) ? e2.getSLAnPhamNhapKho() : 0));
//                            e1.setSLAnPhamDaXuat((Objects.nonNull(e1.getSLAnPhamDaXuat()) ? e1.getSLAnPhamDaXuat() : 0)
//                                    + (Objects.nonNull(e2.getSLAnPhamDaXuat()) ? e2.getSLAnPhamDaXuat() : 0));
//                            return e1;
//                        }))
//                .values().stream().toList();
//        var tongSoLuongAnPhamTheoHangHoa = chiTietAnPhamTheoIdAnPham.stream()
//                .filter(e -> e.getSlXuat() != null && e.getTyLe() != null)
//                .collect(Collectors.toMap(
//                        e -> (Objects.nonNull(e.getDetailId()) ? e.getDetailId() : "")
//                                + "|" + e.getCodeAnPham()+ "|" +e.getIdKho(), // key kết hợp 2 trường
//                        e -> BigDecimal.valueOf(e.getSlXuat()).multiply(e.getTyLe()), // value = slXuat * tyLe
//                        BigDecimal::add // cộng dồn nếu trùng key
//                ))
//                .entrySet()
//                .stream()
//                .collect(Collectors.toMap(
//                        Map.Entry::getKey,
//                        e -> e.getValue().setScale(0, RoundingMode.HALF_UP).intValue() // làm tròn và convert sang int
//                ));
//        tongSoLuongAnPhamTheoCodeAnPham.forEach(anPham -> {
//            var dataSoLuongAnPhamTheoHangHoa = tongSoLuongAnPhamTheoHangHoa.entrySet().stream()
//                    .filter(e -> e.getKey().trim().toUpperCase()
//                            .contains(anPham.getCodeAnPham().trim().toUpperCase()+ "|" +anPham.getIdKho()))
//                    .mapToInt(Map.Entry::getValue).sum();
//            if (dataSoLuongAnPhamTheoHangHoa > (anPham.getSLAnPhamNhapKho()-anPham.getSLAnPhamDaXuat())) {
//                error.add("Ấn phẩm " + anPham.getTenAnPham()
//                        + " trong cấu hình ấn phẩm thẻ " + anPham.getTenThe()
//                        + "không đủ số lượng xuất kho");
//            }
//        });
//        /// validate all list
//        if (CollectionUtils.isNotEmpty(error)) {
//            log.info("FALSE VALIDATE");
//            throw new ApplicationException(String.join(",\n", error));
//        }
//    }

}

