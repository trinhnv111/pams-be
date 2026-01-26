package com.smart.warehouse_return.services.impl;

import com.smart.client.utils.Utils;
import com.smart.common.print_material.entity.PrintMaterialCommodityConfigDetail;
import com.smart.common.rest_client.model.response.AdmEmpDTO;
import com.smart.common.utils.UserUtils;
import com.smart.disposal_usage.model.entity.DisposalCommodityTypeCategory;
import com.smart.disposal_usage.repository.DisposalCommodityTypeCategoryRepository;
import com.smart.warehouse_return.mapper.RrWarehouseMapper;
import com.smart.warehouse_return.model.constant.RrExcelHeaderConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.RegionUtil;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.common.approval_process.enums.ApprovalType;
import com.smart.common.enums.AttachmentType;
import com.smart.common.enums.Status;
import com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto;
import com.smart.common.print_material.repository.PrintMaterialCommodityConfigDetailRepository;
import com.smart.common.utils.FileSevices;
import com.smart.common.utils.xlsx2pdf.Xlsx2PdfService;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.warehouse.model.request.AttachmentRequest;
import com.smart.warehouse_return.entity.*;
import com.smart.warehouse_return.model.dto.*;
import com.smart.warehouse_return.model.request.AccountingRequest;
import com.smart.warehouse_return.model.request.FeeReportRequest;
import com.smart.warehouse_return.model.request.ReturnReceiptDetailSearchRequest;
import com.smart.warehouse_return.repository.*;
import com.smart.warehouse_return.services.RrReturnReceiptDetailService;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RrReturnReceiptDetailServiceImpl implements RrReturnReceiptDetailService {
    final RrWarehouseRepository rrWarehouseRepository;
    final RrCommodityTypeCategoryRepository rrCommodityTypeCategoryRepository;
    final RrDisposalUsageDetailRepository rrDisposalUsageDetailRepository;
    final RrDisposalUsageOrderRepository rrDisposalUsageOrderRepository;
    final RrReturnReceiptDetailRepository rrReturnReceiptDetailRepository;
    final RrInventoryTagRepository rrInventoryTagRepository;
    final RrReturnReceiptRepository rrReturnReceiptRepository;
    final RrInventoryRepository rrInventoryRepository;
    final FileSevices fileSevices;
    final RrCommonRepository rrCommonRepository;
    final PrintMaterialCommodityConfigDetailRepository printMaterialCommodityConfigDetailRepository; //huydq - SSV - 12/05
    final Xlsx2PdfService xlsx2PdfService;
    final DisposalCommodityTypeCategoryRepository disposalCommodityTypeCategoryRepository;
    final UserUtils userUtils;

    public static class CreateResult {
        private RrReturnReceiptDetail entity;
        private List<String> errors;

        public CreateResult(RrReturnReceiptDetail entity, List<String> errors) {
            this.entity = entity;
            this.errors = errors != null ? errors : new ArrayList<>();
        }

        public RrReturnReceiptDetail getEntity() {
            return entity;
        }

        public List<String> getErrors() {
            return errors;
        }
    }
    private static class RowInfo {
        private final int index;
        private final String commodityCode;

        public RowInfo(int index, String commodityCode) {
            this.index = index;
            this.commodityCode = commodityCode;
        }

        public int getIndex() {
            return index;
        }

        public String getCommodityCode() {
            return commodityCode;
        }
    }
    public class Pair<T, U> {
        private final T first;
        private final U second;

        public Pair(T first, U second) {
            this.first = first;
            this.second = second;
        }

        public T getFirst() {
            return first;
        }

        public U getSecond() {
            return second;
        }
    }
    @Override
    public List<String> findAllByDistinctGlCode() {
        return rrWarehouseRepository.findAllByDistinctGlCode();
    }
    @Override
    public List<String> findAllByDistinctNameCardPortal() {
        return rrCommodityTypeCategoryRepository.findAllByDistinctNameCardPortal();
    }
    @Override
    public Integer findWarehouseIdByGlCode(String glCode){
        return rrWarehouseRepository.findWarehouseIdByGlCode(glCode);
    }
    @Override
    public CommodityInfoDTO findInfoById(Integer commodityTypeCategoryId) {
        Optional<RrCommodityTypeCategory> category = rrCommodityTypeCategoryRepository
                .findByCommodityTypeCategoryId(commodityTypeCategoryId);
        if (category.isEmpty()) {
            throw new ApplicationException("Không tìm thấy hàng hóa với id= " + commodityTypeCategoryId);
        }
        RrCommodityTypeCategory entity = category.get();
        return new CommodityInfoDTO(entity.getCode(), entity.getName(), entity.getNameCardPortal());
    }
    @Transactional(rollbackFor = Exception.class)
    public String saveOrUpdate(List<ReturnReceiptDetailsDTO> dtoList) {
        if (dtoList == null || dtoList.isEmpty()) {
            throw new ApplicationException("Danh sách DTO rỗng hoặc null");
        }

        // Validate returnReceiptId (giả sử tất cả DTO dùng cùng returnReceiptId)
        Integer returnReceiptId = dtoList.get(0).getReturnReceiptId();
        if (returnReceiptId == null) {
            throw new ApplicationException("returnReceiptId không được để trống");
        }

        // Validate return receipt
        RrReturnReceipt returnReceipt = rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu tái nhập"));
        List<Integer> allowedStatuses = Arrays.asList(1, 3, 5, 7, 11);
        if (!allowedStatuses.contains(returnReceipt.getStatus())) {
            throw new ApplicationException("Trạng thái phiếu tái nhập không được phép thêm mới, chỉnh sửa chi tiết");
        }
        /// Lay code the tiep quy de check
        var lstTiepQuy = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(GlobalConstant.TIEP_QUY_LIKE,
                GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                GlobalConstant.NOT_DELETE);
        List<String> codeTiepQuy = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lstTiepQuy)) {
            codeTiepQuy = lstTiepQuy.stream()
                    .filter(Objects::nonNull)
                    .map(DisposalCommodityTypeCategory::getCode)
                    .filter(Strings::isNotBlank)
                    .distinct().toList();
        }
        List<RrReturnReceiptDetail> detailsToSave = new ArrayList<>();
        Map<Integer, List<String>> errorMap = new HashMap<>();

        // Kiểm tra trùng lặp trong danh sách DTO
        Map<String, List<ReturnReceiptDetailsDTO>> duplicateCheckMap = dtoList.stream()
                .filter(dto -> dto.getTagReturn() != null && !dto.getTagReturn().isEmpty())
                .collect(Collectors.groupingBy(ReturnReceiptDetailsDTO::getTagReturn));
        List<String> finalCodeTiepQuy = codeTiepQuy;
        for (Map.Entry<String, List<ReturnReceiptDetailsDTO>> entry : duplicateCheckMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                boolean allSpecialCode = entry.getValue().stream()
                        //.allMatch(dto -> "511008000".equals(dto.getCommodityCode()));
                        .allMatch(dto -> finalCodeTiepQuy.contains(dto.getCommodityCode()));
                if (!allSpecialCode) {
                    List<Integer> indices = entry.getValue().stream()
                            .map(dto -> dto.getIndex() != null ? dto.getIndex() : dtoList.indexOf(dto) + 1)
                            .sorted()
                            .collect(Collectors.toList());
                    String errorMsg = "ID thẻ " + entry.getKey() + " bị trùng lặp tại các dòng: " +
                            String.join(", ", indices.stream().map(String::valueOf).toList()) +
                            ". Chỉ cho phép trùng id thẻ nếu là loại phôi TIẾP QUỸ'";
                    for (ReturnReceiptDetailsDTO dto : entry.getValue()) {
                        int idx = dto.getIndex() != null ? dto.getIndex() : dtoList.indexOf(dto) + 1;
                        errorMap.computeIfAbsent(idx, k -> new ArrayList<>()).add(errorMsg);
                    }
                }
            }
        }
        List<PrintMaterialCommodityConfigDetail> commodityConfigDetailDtos =
                printMaterialCommodityConfigDetailRepository.findAll();
        Map<String, List<PrintMaterialCommodityConfigDetail>> mapCommodityConfigDetail = new HashMap<>();
        if (CollectionUtils.isNotEmpty(commodityConfigDetailDtos)) {
            mapCommodityConfigDetail = commodityConfigDetailDtos.stream()
                    .filter(Objects::nonNull)
                    .filter(e-> Strings.isNotBlank(e.getCommodityCode()))
                    .collect(Collectors.groupingBy(PrintMaterialCommodityConfigDetail::getCommodityCode));
        }

        // Xử lý từng DTO
        AtomicInteger index = new AtomicInteger(0);
        for (ReturnReceiptDetailsDTO dto : dtoList) {
            int currentIndex = dto.getIndex() != null ? dto.getIndex() : index.getAndIncrement() + 1;

            // Set commodityCode nếu thiếu
            if (dto.getCommodityCode() == null && dto.getNameCardPortal() != null) {
                try {
                    Optional<RrCommodityTypeCategory> cat = Optional.ofNullable(rrCommodityTypeCategoryRepository.findByNameCardPortal(dto.getNameCardPortal()));
                    if (cat.isPresent()) {
                        dto.setCommodityCode(cat.get().getCode());
                    } else {
                        errorMap.computeIfAbsent(currentIndex, k -> new ArrayList<>())
                                .add("Không tìm thấy commodity từ nameCardPortal: " + dto.getNameCardPortal());
                        continue;
                    }
                } catch (Exception e) {
                    errorMap.computeIfAbsent(currentIndex, k -> new ArrayList<>())
                            .add("Lỗi xử lý commodity từ nameCardPortal: " + e.getMessage());
                    continue;
                }
            }

            // Validate DTO
            List<String> valErrors = validateReturnReceiptDetailsDTO(dto, true);
            if (!valErrors.isEmpty()) {
                errorMap.computeIfAbsent(currentIndex, k -> new ArrayList<>()).addAll(valErrors);
                continue;
            }

            // Check reason length
            if (dto.getReason() != null && dto.getReason().length() > 195) {
                errorMap.computeIfAbsent(currentIndex, k -> new ArrayList<>())
                        .add("Lý do tại dòng " + currentIndex + " không được quá 195 ký tự");
                continue;
            }

            // Set returnReceiptId
            dto.setReturnReceiptId(returnReceiptId);

            // Check duplicate
            Optional<String> dupError = checkDuplicateTagReturn(
                    dto.getTagReturn(), returnReceiptId, dto.getReturnReceiptDetailId(), dto.getCommodityCode(),
                    finalCodeTiepQuy);
            if (dupError.isPresent()) {
                errorMap.computeIfAbsent(currentIndex, k -> new ArrayList<>()).add(dupError.get());
                continue;
            }

            // Create hoặc update entity
            CreateResult result;
            if (dto.getReturnReceiptDetailId() != null) {
                result = updateHasTagReturnFromDto(dto, finalCodeTiepQuy);
            } else {
                result =  createHasTagReturnFromDto(dto, finalCodeTiepQuy);
            }
            if (!result.getErrors().isEmpty()) {
                errorMap.computeIfAbsent(currentIndex, k -> new ArrayList<>()).addAll(result.getErrors());
                continue;
            }
            /// Validate với cấu hình ấn phẩm
            if (Strings.isNotBlank(dto.getCommodityCode()) && Strings.isNotBlank(dto.getPrintLocation())) {
                var dataCheck = mapCommodityConfigDetail.get(dto.getCommodityCode());
                if (CollectionUtils.isEmpty(dataCheck) ||
                    dataCheck.stream().noneMatch(el->dto.getPrintLocation()
                            .equalsIgnoreCase(el.getPrintLocation()))) {
                    errorMap.computeIfAbsent(currentIndex, k -> new ArrayList<>())
                            .add("Tại dòng " + currentIndex + " hàng hóa chưa được cấu hình nơi cá thể hóa đã chọn");
                    continue;
                }
            }
            detailsToSave.add(result.getEntity());
        }

        // Nếu có lỗi, throw với errorMap
        if (!errorMap.isEmpty()) {
            List<Map<String, Object>> errors = errorMap.entrySet().stream()
                    .map(e -> {
                        Map<String, Object> error = new HashMap<>();
                        error.put("index", e.getKey());
                        error.put("error", String.join("; ", e.getValue()));
                        return error;
                    })
                    .collect(Collectors.toList());
            throw new ApplicationException("Lỗi trong dữ liệu thủ công. Không lưu bản ghi nào.", errors);
        }

        // Lưu nếu không có lỗi
        rrReturnReceiptDetailRepository.saveAll(detailsToSave);
        return "Lưu thành công " + detailsToSave.size() + " bản ghi.";
    }

    //huydq_05_08_25_bg
    private Optional<RrDisposalUsageDetail> getLatestRecordByTag(String tagReturn) {
        Pageable pageable = PageRequest.of(0, 1);
        List<RrDisposalUsageDetail> result = rrDisposalUsageDetailRepository.findByTagReturn(tagReturn, pageable);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.getFirst());
    }
    //huydq_05_08_25_end



    private CreateResult createHasTagReturnFromDto(ReturnReceiptDetailsDTO dto, List<String> codeTiepQuy) {
        List<String> errors = new ArrayList<>();
        RrReturnReceiptDetail entity = new RrReturnReceiptDetail();

        try {
            // Set basic fields
            entity.setReturnReceiptID(dto.getReturnReceiptId());
            entity.setTagReturn(dto.getTagReturn());

            // Validate DTO
            List<String> valErrors = validateReturnReceiptDetailsDTO(dto, true);
            errors.addAll(valErrors);

            // Check duplicate
            Optional<String> dupError = checkDuplicateTagReturn(
                    dto.getTagReturn(), dto.getReturnReceiptId(), dto.getReturnReceiptDetailId(), dto.getCommodityCode(),
                    codeTiepQuy);
            dupError.ifPresent(errors::add);

            Optional<RrDisposalUsageDetail> rrDisposalUsageDetail = getLatestRecordByTag(dto.getTagReturn());
            if (rrDisposalUsageDetail.isPresent()) {
                Optional<RrDisposalUsageOrder> rrDisposalUsageOrder = rrDisposalUsageOrderRepository
                        .findByCodeAndStatusAndDeleted(rrDisposalUsageDetail.get().getCode(), 12, 0);
                if (rrDisposalUsageOrder.isPresent()) {
                    Optional<RrCommodityTypeCategory> commodityTypeCategory = rrCommodityTypeCategoryRepository
                            .findByCodeAndDeleted(rrDisposalUsageDetail.get().getCommodityCodeL2(), 0);
                    if (commodityTypeCategory.isEmpty()) {
                        errors.add("Không tìm thấy loại hàng hóa với mã: " + rrDisposalUsageDetail.get().getCommodityCodeL2());
                    } else {
                        entity.setCommodityTypeCategoryID(commodityTypeCategory.get().getId());
                        entity.setCommodityCode(rrDisposalUsageDetail.get().getCommodityCodeL2());
                    }

                    String printLocation = rrDisposalUsageDetail.get().getPrintLocation() != null
                            ? rrDisposalUsageDetail.get().getPrintLocation()
                            : "CM019.001";
                    entity.setPrintLocation(printLocation);

                    // GL code
                    if (dto.getGlCode() != null) {
                        Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(dto.getGlCode());
                        if (wareHouseId == null) {
                            errors.add("Không tìm thấy mã đơn vị tái nhập: " + dto.getGlCode());
                        } else {
                            entity.setGlCode(dto.getGlCode());
                            entity.setWareHouseId(dto.getWareHouseId());
                        }
                    } else {
                        String costReceivingUnitCode = rrDisposalUsageDetail.get().getCostReceivingUnitCode();
                        if (costReceivingUnitCode != null) {
                            Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(costReceivingUnitCode);
                            if (wareHouseId == null) {
                                errors.add("Đơn vị nhận chi phí không hợp lệ: " + costReceivingUnitCode);
                            } else {
                                entity.setGlCode(costReceivingUnitCode);
                                entity.setWareHouseId(dto.getWareHouseId());
                            }
                        } else {
                            errors.add("Đơn vị nhận chi phí không tồn tại trong chi tiết xuất dùng");
                        }
                    }

                    // Receiving GL code
                    if (dto.getReceivingGLCode() != null) {
                        Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(dto.getReceivingGLCode());
                        if (wareHouseId == null) {
                            errors.add("Không tìm thấy mã đơn vị nhận chi phí: " + dto.getReceivingGLCode());
                        } else {
                            entity.setReceivingGLCode(dto.getReceivingGLCode());
                        }
                    } else {
                        String costReceivingUnitCode = rrDisposalUsageDetail.get().getCostReceivingUnitCode();
                        if (costReceivingUnitCode != null) {
                            Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(costReceivingUnitCode);
                            if (wareHouseId == null) {
                                errors.add("Đơn vị nhận chi phí không hợp lệ: " + costReceivingUnitCode);
                            } else {
                                entity.setReceivingGLCode(costReceivingUnitCode);
                            }
                        } else {
                            errors.add("Đơn vị nhận chi phí không tồn tại trong chi tiết xuất dùng");
                        }
                    }

                    entity.setPrice(rrDisposalUsageDetail.get().getTotalAmount());
                    entity.setQuantityReturn(1);
                    entity.setDisposalUsageDetailsId(rrDisposalUsageDetail.get().getId());
                    entity.setDeleted(0);

                    entity.setUnitPrice(rrDisposalUsageDetail.get().getUnitPrice() != null
                            ? rrDisposalUsageDetail.get().getUnitPrice() : BigDecimal.ZERO);

                    entity.setUnitPublication(rrDisposalUsageDetail.get().getTotalUnitPricePublication() != null
                            ? rrDisposalUsageDetail.get().getTotalUnitPricePublication() : BigDecimal.ZERO);

                    entity.setPersonalizedPrice(rrDisposalUsageDetail.get().getPersonalizedPrice() != null
                            ? new BigDecimal(rrDisposalUsageDetail.get().getPersonalizedPrice()) : BigDecimal.ZERO);

                    if (dto.getReason() != null) {
                        entity.setReason(dto.getReason());
                    }
                } else {
                    if (dto.getNameCardPortal() == null || dto.getNameCardPortal().trim().isEmpty()) {
                        errors.add("ID thẻ " + dto.getTagReturn() +
                                " chưa được xuất dùng (hoặc phiếu xuất dùng không ở trạng thái hợp lệ), cần cung cấp Tên hàng hóa trên Card Portal");
                    }
                    if (dto.getPrintLocation() == null || dto.getPrintLocation().trim().isEmpty()) {
                        errors.add("ID thẻ " + dto.getTagReturn() +
                                " chưa được xuất dùng (hoặc phiếu xuất dùng không ở trạng thái hợp lệ), cần cung cấp Nơi in");
                    }

                    // GL code
                    if (dto.getGlCode() != null) {
                        Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(dto.getGlCode());
                        if (wareHouseId == null) {
                            errors.add("Không tìm thấy mã đơn vị tái nhập: " + dto.getGlCode());
                        } else {
                            entity.setGlCode(dto.getGlCode());
                            entity.setWareHouseId(dto.getWareHouseId());
                        }
                    }

                    // Receiving GL code
                    if (dto.getReceivingGLCode() != null) {
                        Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(dto.getReceivingGLCode());
                        if (wareHouseId == null) {
                            errors.add("Không tìm thấy mã đơn vị nhận chi phí: " + dto.getReceivingGLCode());
                        } else {
                            entity.setReceivingGLCode(dto.getReceivingGLCode());
                        }
                    }

                    if (dto.getNameCardPortal() != null && !dto.getNameCardPortal().trim().isEmpty()) {
                        RrCommodityTypeCategory commodityTypeCategory =
                                rrCommodityTypeCategoryRepository.findByNameCardPortal(dto.getNameCardPortal());
                        if (commodityTypeCategory == null) {
                            errors.add("Không tìm thấy loại hàng hóa với tên: " + dto.getNameCardPortal());
                        } else {
                            entity.setCommodityTypeCategoryID(commodityTypeCategory.getId());
                            entity.setCommodityCode(commodityTypeCategory.getCode());
                        }
                    }

                    if (dto.getPrintLocation() != null && !dto.getPrintLocation().trim().isEmpty()) {
                        entity.setPrintLocation(dto.getPrintLocation());
                    }

                    if (entity.getCommodityCode() != null) {
                        List<RrInventory> inventories = rrInventoryRepository
                                .findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc(entity.getCommodityCode(), 1);
                        if (inventories.isEmpty()) {
                            errors.add("Không tìm thấy thông tin phí thẻ cho mã hàng hóa: " + entity.getCommodityCode());
                        } else {
                            BigDecimal unitPrice = inventories.getFirst().getUnitPrice();
                            if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
                                errors.add("Không thể xác định phí thẻ từ kho. Vui lòng nhập thủ công");
                            } else {
                                entity.setUnitPrice(unitPrice);
                            }
                        }

                        Pair<BigDecimal, String> pubPricePair = getLatestUnitPublicationPrice1(
                                entity.getCommodityCode(), dto.getPrintLocation());
                        if (pubPricePair.getSecond() != null) {
                            errors.add(pubPricePair.getSecond());
                        } else {
                            entity.setUnitPublication(pubPricePair.getFirst());
                        }

                        if ("CM019.001".equalsIgnoreCase(dto.getPrintLocation())) {
                            entity.setPersonalizedPrice(BigDecimal.ZERO);
                        } else {
                            Pair<BigDecimal, String> persPricePair = getLatestPersonalizedPrice1(entity.getCommodityCode());
                            if (persPricePair.getSecond() != null) {
                                errors.add(persPricePair.getSecond());
                            } else {
                                entity.setPersonalizedPrice(persPricePair.getFirst());
                            }
                        }
                    }

                    if (dto.getReason() != null) {
                        entity.setReason(dto.getReason());
                    }

                    if (entity.getUnitPublication() != null && entity.getUnitPrice() != null && entity.getPersonalizedPrice() != null) {
                        BigDecimal price = entity.getUnitPublication()
                                .add(entity.getUnitPrice())
                                .add(entity.getPersonalizedPrice());
                        entity.setPrice(price);
                    }
                    entity.setQuantityReturn(1);
                    entity.setDeleted(0);
                }
            } else {
                if (dto.getNameCardPortal() == null || dto.getNameCardPortal().trim().isEmpty()) {
                    errors.add("ID thẻ " + dto.getTagReturn() +
                            " chưa được xuất dùng, cần cung cấp Tên hàng hóa trên Card Portal");
                }
                if (dto.getPrintLocation() == null || dto.getPrintLocation().trim().isEmpty()) {
                    errors.add("ID thẻ " + dto.getTagReturn() +
                            " chưa được xuất dùng, cần cung cấp Nơi in");
                }

                // GL code
                if (dto.getGlCode() != null) {
                    Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(dto.getGlCode());
                    if (wareHouseId == null) {
                        errors.add("Không tìm thấy mã đơn vị tái nhập: " + dto.getGlCode());
                    } else {
                        entity.setGlCode(dto.getGlCode());
                        entity.setWareHouseId(dto.getWareHouseId());
                    }
                }

                // Receiving GL code
                if (dto.getReceivingGLCode() != null) {
                    Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(dto.getReceivingGLCode());
                    if (wareHouseId == null) {
                        errors.add("Không tìm thấy mã đơn vị nhận chi phí: " + dto.getReceivingGLCode());
                    } else {
                        entity.setReceivingGLCode(dto.getReceivingGLCode());
                    }
                }

                if (dto.getNameCardPortal() != null && !dto.getNameCardPortal().trim().isEmpty()) {
                    RrCommodityTypeCategory commodityTypeCategory =
                            rrCommodityTypeCategoryRepository.findByNameCardPortal(dto.getNameCardPortal());
                    if (commodityTypeCategory == null) {
                        errors.add("Không tìm thấy loại hàng hóa với tên: " + dto.getNameCardPortal());
                    } else {
                        entity.setCommodityTypeCategoryID(commodityTypeCategory.getId());
                        entity.setCommodityCode(commodityTypeCategory.getCode());
                    }
                }

                if (dto.getPrintLocation() != null && !dto.getPrintLocation().trim().isEmpty()) {
                    entity.setPrintLocation(dto.getPrintLocation());
                }

                if (entity.getCommodityCode() != null) {
                    List<RrInventory> inventories = rrInventoryRepository
                            .findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc(entity.getCommodityCode(), 1);
                    if (inventories.isEmpty()) {
                        errors.add("Không tìm thấy thông tin phí thẻ cho mã hàng hóa: " + entity.getCommodityCode());
                    } else {
                        BigDecimal unitPrice = inventories.getFirst().getUnitPrice();
                        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
                            errors.add("Không thể xác định phí thẻ từ kho. Vui lòng nhập thủ công");
                        } else {
                            entity.setUnitPrice(unitPrice);
                        }
                    }

                    Pair<BigDecimal, String> pubPricePair = getLatestUnitPublicationPrice1(
                            entity.getCommodityCode(), dto.getPrintLocation());
                    if (pubPricePair.getSecond() != null) {
                        errors.add(pubPricePair.getSecond());
                    } else {
                        entity.setUnitPublication(pubPricePair.getFirst());
                    }

                    if ("CM019.001".equalsIgnoreCase(dto.getPrintLocation())) {
                        entity.setPersonalizedPrice(BigDecimal.ZERO);
                    } else {
                        Pair<BigDecimal, String> persPricePair = getLatestPersonalizedPrice1(entity.getCommodityCode());
                        if (persPricePair.getSecond() != null) {
                            errors.add(persPricePair.getSecond());
                        } else {
                            entity.setPersonalizedPrice(persPricePair.getFirst());
                        }
                    }
                }

                if (dto.getReason() != null) {
                    entity.setReason(dto.getReason());
                }

                if (entity.getUnitPublication() != null && entity.getUnitPrice() != null && entity.getPersonalizedPrice() != null) {
                    BigDecimal price = entity.getUnitPublication()
                            .add(entity.getUnitPrice())
                            .add(entity.getPersonalizedPrice());
                    entity.setPrice(price);
                }
                entity.setQuantityReturn(1);
                entity.setDeleted(0);
            }

            // Nếu có lỗi, trả về entity = null
            if (!errors.isEmpty()) {
                return new CreateResult(null, errors);
            }

            return new CreateResult(entity, errors);
        } catch (Exception e) {
            errors.add("Lỗi xử lý DTO: " + e.getMessage());
            return new CreateResult(null, errors);
        }
    }
    private CreateResult updateHasTagReturnFromDto(ReturnReceiptDetailsDTO dto, List<String> codeTiepQuy) {
        List<String> errors = new ArrayList<>();
        Optional<RrReturnReceiptDetail> existingDetail = rrReturnReceiptDetailRepository
                .findById(dto.getReturnReceiptDetailId());
        if (existingDetail.isEmpty()) {
            errors.add("Không tìm thấy chi tiết phiếu tái nhập với ID: " + dto.getReturnReceiptDetailId());
            return new CreateResult(null, errors);
        }

        RrReturnReceiptDetail entity = existingDetail.get();

        try {
            // Validate DTO
            List<String> valErrors = validateReturnReceiptDetailsDTO(dto, true);
            errors.addAll(valErrors);

            // Cập nhật tagReturn và returnReceiptId
            entity.setTagReturn(dto.getTagReturn());
            entity.setReturnReceiptID(dto.getReturnReceiptId());

            // Check duplicate
            Optional<String> dupError = checkDuplicateTagReturn(
                    dto.getTagReturn(), dto.getReturnReceiptId(), dto.getReturnReceiptDetailId(), dto.getCommodityCode(),
                    codeTiepQuy);
            dupError.ifPresent(errors::add);

            Optional<RrDisposalUsageDetail> rrDisposalUsageDetail = getLatestRecordByTag(dto.getTagReturn());
            if (rrDisposalUsageDetail.isPresent()) {
                Optional<RrDisposalUsageOrder> rrDisposalUsageOrder = rrDisposalUsageOrderRepository
                        .findByCodeAndStatusAndDeleted(rrDisposalUsageDetail.get().getCode(), 12, 0);
                if (rrDisposalUsageOrder.isPresent()) {
                    Optional<RrCommodityTypeCategory> commodityTypeCategory = rrCommodityTypeCategoryRepository
                            .findByCodeAndDeleted(rrDisposalUsageDetail.get().getCommodityCodeL2(), 0);
                    if (commodityTypeCategory.isEmpty()) {
                        errors.add("Không tìm thấy loại hàng hóa với mã: " + rrDisposalUsageDetail.get().getCommodityCodeL2());
                    } else {
                        entity.setCommodityTypeCategoryID(commodityTypeCategory.get().getId());
                        entity.setCommodityCode(rrDisposalUsageDetail.get().getCommodityCodeL2());
                    }

                    String printLocation = rrDisposalUsageDetail.get().getPrintLocation() != null
                            ? rrDisposalUsageDetail.get().getPrintLocation()
                            : "CM019.001";
                    entity.setPrintLocation(printLocation);

                    // GL code
                    if (dto.getGlCode() != null) {
                        Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(dto.getGlCode());
                        if (wareHouseId == null) {
                            errors.add("Không tìm thấy mã đơn vị tái nhập: " + dto.getGlCode());
                        } else {
                            entity.setGlCode(dto.getGlCode());
                            entity.setWareHouseId(dto.getWareHouseId());
                        }
                    } else {
                        String costReceivingUnitCode = rrDisposalUsageDetail.get().getCostReceivingUnitCode();
                        if (costReceivingUnitCode != null) {
                            Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(costReceivingUnitCode);
                            if (wareHouseId == null) {
                                errors.add("Đơn vị nhận chi phí không hợp lệ: " + costReceivingUnitCode);
                            } else {
                                entity.setGlCode(costReceivingUnitCode);
                                entity.setWareHouseId(dto.getWareHouseId());
                            }
                        } else {
                            errors.add("Đơn vị nhận chi phí không tồn tại trong chi tiết xuất dùng");
                        }
                    }

                    // Receiving GL code
                    if (dto.getReceivingGLCode() != null) {
                        Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(dto.getReceivingGLCode());
                        if (wareHouseId == null) {
                            errors.add("Không tìm thấy mã đơn vị nhận chi phí: " + dto.getReceivingGLCode());
                        } else {
                            entity.setReceivingGLCode(dto.getReceivingGLCode());
                        }
                    } else {
                        String costReceivingUnitCode = rrDisposalUsageDetail.get().getCostReceivingUnitCode();
                        if (costReceivingUnitCode != null) {
                            Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(costReceivingUnitCode);
                            if (wareHouseId == null) {
                                errors.add("Đơn vị nhận chi phí không hợp lệ: " + costReceivingUnitCode);
                            } else {
                                entity.setReceivingGLCode(costReceivingUnitCode);
                            }
                        } else {
                            errors.add("Đơn vị nhận chi phí không tồn tại trong chi tiết xuất dùng");
                        }
                    }

                    entity.setPrice(rrDisposalUsageDetail.get().getTotalAmount());
                    entity.setQuantityReturn(1);
                    entity.setDisposalUsageDetailsId(rrDisposalUsageDetail.get().getId());
                    entity.setDeleted(0);

                    entity.setUnitPrice(rrDisposalUsageDetail.get().getUnitPrice() != null
                            ? rrDisposalUsageDetail.get().getUnitPrice() : BigDecimal.ZERO);

                    entity.setUnitPublication(rrDisposalUsageDetail.get().getTotalUnitPricePublication() != null
                            ? rrDisposalUsageDetail.get().getTotalUnitPricePublication() : BigDecimal.ZERO);

                    entity.setPersonalizedPrice(rrDisposalUsageDetail.get().getPersonalizedPrice() != null
                            ? new BigDecimal(rrDisposalUsageDetail.get().getPersonalizedPrice()) : BigDecimal.ZERO);

                    if (dto.getReason() != null) {
                        entity.setReason(dto.getReason());
                    }
                } else {
                    if (dto.getNameCardPortal() == null || dto.getNameCardPortal().trim().isEmpty()) {
                        errors.add("ID thẻ " + dto.getTagReturn() +
                                " chưa được xuất dùng (hoặc phiếu xuất dùng không ở trạng thái hợp lệ), cần cung cấp Tên hàng hóa trên Card Portal");
                    }
                    if (dto.getPrintLocation() == null || dto.getPrintLocation().trim().isEmpty()) {
                        errors.add("ID thẻ " + dto.getTagReturn() +
                                " chưa được xuất dùng (hoặc phiếu xuất dùng không ở trạng thái hợp lệ), cần cung cấp Nơi in");
                    }

                    // GL code
                    if (dto.getGlCode() != null) {
                        Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(dto.getGlCode());
                        if (wareHouseId == null) {
                            errors.add("Không tìm thấy mã đơn vị tái nhập: " + dto.getGlCode());
                        } else {
                            entity.setGlCode(dto.getGlCode());
                            entity.setWareHouseId(dto.getWareHouseId());
                        }
                    }

                    // Receiving GL code
                    if (dto.getReceivingGLCode() != null) {
                        Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(dto.getReceivingGLCode());
                        if (wareHouseId == null) {
                            errors.add("Không tìm thấy mã đơn vị nhận chi phí: " + dto.getReceivingGLCode());
                        } else {
                            entity.setReceivingGLCode(dto.getReceivingGLCode());
                        }
                    }

                    if (dto.getNameCardPortal() != null && !dto.getNameCardPortal().trim().isEmpty()) {
                        RrCommodityTypeCategory commodityTypeCategory =
                                rrCommodityTypeCategoryRepository.findByNameCardPortal(dto.getNameCardPortal());
                        if (commodityTypeCategory == null) {
                            errors.add("Không tìm thấy loại hàng hóa với tên: " + dto.getNameCardPortal());
                        } else {
                            entity.setCommodityTypeCategoryID(commodityTypeCategory.getId());
                            entity.setCommodityCode(commodityTypeCategory.getCode());
                        }
                    }

                    if (dto.getPrintLocation() != null && !dto.getPrintLocation().trim().isEmpty()) {
                        entity.setPrintLocation(dto.getPrintLocation());
                    }

                    if (entity.getCommodityCode() != null) {
                        List<RrInventory> inventories = rrInventoryRepository
                                .findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc(entity.getCommodityCode(), 1);
                        if (inventories.isEmpty()) {
                            errors.add("Không tìm thấy thông tin phí thẻ cho mã hàng hóa: " + entity.getCommodityCode());
                        } else {
                            BigDecimal unitPrice = inventories.getFirst().getUnitPrice();
                            if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
                                errors.add("Không thể xác định phí thẻ từ kho. Vui lòng nhập thủ công");
                            } else {
                                entity.setUnitPrice(unitPrice);
                            }
                        }

                        Pair<BigDecimal, String> pubPricePair = getLatestUnitPublicationPrice1(
                                entity.getCommodityCode(), dto.getPrintLocation());
                        if (pubPricePair.getSecond() != null) {
                            errors.add(pubPricePair.getSecond());
                        } else {
                            entity.setUnitPublication(pubPricePair.getFirst());
                        }

                        if ("CM019.001".equalsIgnoreCase(dto.getPrintLocation())) {
                            entity.setPersonalizedPrice(BigDecimal.ZERO);
                        } else {
                            Pair<BigDecimal, String> persPricePair = getLatestPersonalizedPrice1(entity.getCommodityCode());
                            if (persPricePair.getSecond() != null) {
                                errors.add(persPricePair.getSecond());
                            } else {
                                entity.setPersonalizedPrice(persPricePair.getFirst());
                            }
                        }
                    }

                    if (dto.getReason() != null) {
                        entity.setReason(dto.getReason());
                    }

                    if (entity.getUnitPublication() != null && entity.getUnitPrice() != null && entity.getPersonalizedPrice() != null) {
                        BigDecimal price = entity.getUnitPublication()
                                .add(entity.getUnitPrice())
                                .add(entity.getPersonalizedPrice());
                        entity.setPrice(price);
                    }
                    entity.setQuantityReturn(1);
                    entity.setDeleted(0);
                }
            } else {
                if (dto.getNameCardPortal() == null || dto.getNameCardPortal().trim().isEmpty()) {
                    errors.add("ID thẻ " + dto.getTagReturn() +
                            " chưa được xuất dùng, cần cung cấp Tên hàng hóa trên Card Portal");
                }
                if (dto.getPrintLocation() == null || dto.getPrintLocation().trim().isEmpty()) {
                    errors.add("ID thẻ " + dto.getTagReturn() +
                            " chưa được xuất dùng, cần cung cấp Nơi in");
                }

                // GL code
                if (dto.getGlCode() != null) {
                    Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(dto.getGlCode());
                    if (wareHouseId == null) {
                        errors.add("Không tìm thấy mã đơn vị tái nhập: " + dto.getGlCode());
                    } else {
                        entity.setGlCode(dto.getGlCode());
                        entity.setWareHouseId(dto.getWareHouseId());
                    }
                }

                // Receiving GL code
                if (dto.getReceivingGLCode() != null) {
                    Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(dto.getReceivingGLCode());
                    if (wareHouseId == null) {
                        errors.add("Không tìm thấy mã đơn vị nhận chi phí: " + dto.getReceivingGLCode());
                    } else {
                        entity.setReceivingGLCode(dto.getReceivingGLCode());
                    }
                }

                if (dto.getNameCardPortal() != null && !dto.getNameCardPortal().trim().isEmpty()) {
                    RrCommodityTypeCategory commodityTypeCategory =
                            rrCommodityTypeCategoryRepository.findByNameCardPortal(dto.getNameCardPortal());
                    if (commodityTypeCategory == null) {
                        errors.add("Không tìm thấy loại hàng hóa với tên: " + dto.getNameCardPortal());
                    } else {
                        entity.setCommodityTypeCategoryID(commodityTypeCategory.getId());
                        entity.setCommodityCode(commodityTypeCategory.getCode());
                    }
                }

                if (dto.getPrintLocation() != null && !dto.getPrintLocation().trim().isEmpty()) {
                    entity.setPrintLocation(dto.getPrintLocation());
                }

                if (entity.getCommodityCode() != null) {
                    List<RrInventory> inventories = rrInventoryRepository
                            .findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc(entity.getCommodityCode(), 1);
                    if (inventories.isEmpty()) {
                        errors.add("Không tìm thấy thông tin phí thẻ cho mã hàng hóa: " + entity.getCommodityCode());
                    } else {
                        BigDecimal unitPrice = inventories.getFirst().getUnitPrice();
                        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
                            errors.add("Không thể xác định phí thẻ từ kho. Vui lòng nhập thủ công");
                        } else {
                            entity.setUnitPrice(unitPrice);
                        }
                    }

                    Pair<BigDecimal, String> pubPricePair = getLatestUnitPublicationPrice1(
                            entity.getCommodityCode(), dto.getPrintLocation());
                    if (pubPricePair.getSecond() != null) {
                        errors.add(pubPricePair.getSecond());
                    } else {
                        entity.setUnitPublication(pubPricePair.getFirst());
                    }

                    if ("CM019.001".equalsIgnoreCase(dto.getPrintLocation())) {
                        entity.setPersonalizedPrice(BigDecimal.ZERO);
                    } else {
                        Pair<BigDecimal, String> persPricePair = getLatestPersonalizedPrice1(entity.getCommodityCode());
                        if (persPricePair.getSecond() != null) {
                            errors.add(persPricePair.getSecond());
                        } else {
                            entity.setPersonalizedPrice(persPricePair.getFirst());
                        }
                    }
                }

                if (dto.getReason() != null) {
                    entity.setReason(dto.getReason());
                }

                if (entity.getUnitPublication() != null && entity.getUnitPrice() != null && entity.getPersonalizedPrice() != null) {
                    BigDecimal price = entity.getUnitPublication()
                            .add(entity.getUnitPrice())
                            .add(entity.getPersonalizedPrice());
                    entity.setPrice(price);
                }
                entity.setQuantityReturn(1);
                entity.setDeleted(0);
            }

            // Nếu có lỗi, trả về entity = null
            if (!errors.isEmpty()) {
                return new CreateResult(null, errors);
            }

            return new CreateResult(entity, errors);
        } catch (Exception e) {
            errors.add("Lỗi xử lý DTO: " + e.getMessage());
            return new CreateResult(null, errors);
        }
    }
    @Override
    public BigDecimal getLatestUnitPrice(String commodityCode) {
        // Sử dụng Inventory thay vì GoodsReceiptNoteDetail để lấy đơn giá
        List<RrInventory> inventories = rrInventoryRepository
                .findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc(commodityCode, 1);

        if (!inventories.isEmpty()) {
            BigDecimal price = inventories.getFirst().getUnitPrice();
            if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ApplicationException("Đơn giá không hợp lệ từ kho. Vui lòng nhập đơn giá thủ công");
            }
            return price;
        } else {
            throw new ApplicationException("Không tìm thấy thông tin giá mới nhất cho mã hàng hóa: " + commodityCode);
        }
    }
    //huydq - SSV - 12/05 - begin
    @Override
    public BigDecimal getLatestUnitPublicationPrice(String commodityCode, String printLocation) {
        // Lấy danh sách PMCommodityConfigDetailDto dựa trên commodityCode và printLocation
        List<PMCommodityConfigDetailDto> commodityConfigDetailDtos = printMaterialCommodityConfigDetailRepository
                .findByCommodityCode(commodityCode, printLocation);
        BigDecimal totalPrice = BigDecimal.ZERO;

        if (!commodityConfigDetailDtos.isEmpty()) {
            // Duyệt qua từng PMCommodityConfigDetailDto để tính giá
            for (PMCommodityConfigDetailDto configDetail : commodityConfigDetailDtos) {
                String commodityCode52 = configDetail.getCommodityCode52();
                BigDecimal ratio = configDetail.getRatio();

                if (commodityCode52 == null || ratio == null || ratio.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new ApplicationException("Dữ liệu không hợp lệ: commodityCode52 hoặc ratio không hợp lệ cho mã hàng hóa: " + commodityCode);
                }

                // Lấy giá từ RrInventory dựa trên commodityCode52
                List<RrInventory> inventories = rrInventoryRepository
                        .findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc(commodityCode52, 1);

                if (inventories.isEmpty()) {
                    return totalPrice;
                }

                BigDecimal price = inventories.getFirst().getUnitPrice();
                if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new ApplicationException("Đơn giá không hợp lệ từ kho cho mã hàng hóa: " + commodityCode52 +
                            ". Vui lòng nhập đơn giá thủ công");
                }

                // Tính giá nhân với ratio và cộng vào tổng
                totalPrice = totalPrice.add(price.multiply(ratio));
            }
        }
        return totalPrice;
    }

    @Override
    public Resource downloadTemplateCustom(Boolean hasTag) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Resource resource;
        if(hasTag){
            resource = new ClassPathResource("template/import/import_co_id_tai_nhap.xlsx"); // Hiện tại luôn có ID
        } else {
            resource = new ClassPathResource("template/import/import_khong_co_id_tai_nhap.xlsx");
        }
        try {
            Workbook workbook = new XSSFWorkbook(resource.getInputStream()); // Đọc file Excel
            //Generate Data Mã cấp 2
            Sheet sheetCodeL2 = workbook.getSheet(GlobalConstant.SHEET_HANG_HOA);
            if (Objects.isNull(sheetCodeL2)) {
                sheetCodeL2 = workbook.createSheet(GlobalConstant.SHEET_HANG_HOA);
            }
            // Lấy data mã cấp 2
            var commodityTypeCategory = disposalCommodityTypeCategoryRepository
                    .findByLevelAndStatusAndDeleted(GlobalConstant.COMMODITY_TYPE_CATEGORY_LEVEL_3,
                            GlobalConstant.PHE_DUYET_DANH_MUC_THE,GlobalConstant.NOT_DELETE);
            int currentRowCodeL2 = 1;
            Row row ;
            Cell cell;
            Cell cell1;
            Cell cell2;
            CellStyle cellStyleWrapText = getCellStyleWrapText(workbook);
            if (CollectionUtils.isNotEmpty(commodityTypeCategory)) {
                for (DisposalCommodityTypeCategory entity : commodityTypeCategory) {
                    row = sheetCodeL2.createRow(currentRowCodeL2);
                    cell = row.createCell(0);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getCode())) {
                        cell.setCellValue(entity.getCode());
                    }
                    cell.setCellStyle(cellStyleWrapText);

                    cell1 = row.createCell(1);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getName())) {
                        cell1.setCellValue(entity.getName());
                    }
                    cell1.setCellStyle(cellStyleWrapText);

                    cell2 = row.createCell(2);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getNameCardPortal())) {
                        cell2.setCellValue(entity.getNameCardPortal());
                    }
                    cell2.setCellStyle(cellStyleWrapText);
                    currentRowCodeL2++;
                }
            }

            // Lấy data Warehouse
            var warehouseData = rrWarehouseRepository.findAllByDeletedAndStatus(GlobalConstant.NOT_DELETE, Status.IS_ACTIVE);
//            var dataFilter = warehouseData.stream()
//                    .filter(Objects::nonNull)
//                    .filter(el->Strings.isNotBlank(el.getGLCode()))
//                    .filter(el->!el.getGLCode().trim().toUpperCase().contains(GlobalConstant.HO_GL_CODE)) /// CR_027
//                    .distinct()
//                    .toList();
            if (CollectionUtils.isNotEmpty(warehouseData)) {
                //Generate Data Chi nhánh nhận
                int currentRowChiNhanhNhan = 1;
                Sheet sheetChiNhanhNhan = workbook.getSheet(GlobalConstant.SHEET_DON_VI);
                if (Objects.isNull(sheetChiNhanhNhan)) {
                    sheetChiNhanhNhan = workbook.createSheet(GlobalConstant.SHEET_DON_VI);
                }
                for (var entity : warehouseData) {
                    row = sheetChiNhanhNhan.createRow(currentRowChiNhanhNhan);
                    cell = row.createCell(0);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getCode())) {
                        cell.setCellValue(entity.getCode());
                    }
                    cell.setCellStyle(cellStyleWrapText);

                    cell1 = row.createCell(1);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getName())) {
//                        var parts = entity.getName().split(GlobalConstant.TEXT_GACH_CHAN);
//                        cell1.setCellValue(parts.length >= 3 ? parts[1] :
//                                parts.length >= 1 ? parts[0] : entity.getName());
                        cell1.setCellValue(entity.getName());
                    }
                    cell1.setCellStyle(cellStyleWrapText);

                    cell2 = row.createCell(2);
                    if (Objects.nonNull(entity) && Strings.isNotBlank(entity.getGLCode())) {
                        cell2.setCellValue(entity.getGLCode());
                    }
                    cell2.setCellStyle(cellStyleWrapText);

                    currentRowChiNhanhNhan++;
                }
            }

            // 4. Tạo file tạm thời và ghi dữ liệu
            workbook.write(outputStream);
            workbook.close();
            return new ByteArrayResource(outputStream.toByteArray());
        } catch (Exception e) {
            e.printStackTrace();
            throw new ApplicationException("Lỗi lấy template");
        }
    }

    @Override
    public List<RrWarehouseDto> getWarehouseLst() {
        var lstEntity = rrWarehouseRepository.findAllByDeletedAndStatus(GlobalConstant.NOT_DELETE,
                Status.IS_ACTIVE);
        if (CollectionUtils.isNotEmpty(lstEntity)) {
            return RrWarehouseMapper.INSTANCE.toLstDto(lstEntity);
        }
        return new ArrayList<>();
    }

    //huydq - SSV - 12/05 - end
    @Override
    public BigDecimal getLatestPersonalizedPrice(String commodityCode) {
        BigDecimal personalizedPrice = BigDecimal.valueOf(0L);
        Optional<RrCommodityTypeCategory> rrCommodityTypeCategory =
                rrCommodityTypeCategoryRepository.findByCodeAndDeleted(commodityCode,0);
        if(rrCommodityTypeCategory.isPresent())
        {
            String commodityName = rrCommodityTypeCategory.get().getName();
            String comodityCodeL2 = "";

            if (commodityName != null && commodityName.contains("Stella")) {
                var lstStella = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                        GlobalConstant.ON_STELLA_LIKE,
                        GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                        GlobalConstant.NOT_DELETE);
                if (CollectionUtils.isNotEmpty(lstStella)) {
                    comodityCodeL2 = lstStella.stream()
                            .filter(Objects::nonNull)
                            .map(DisposalCommodityTypeCategory::getCode)
                            .filter(Strings::isNotBlank).findFirst().orElse("");
                }
//                comodityCodeL2 = "532008020";
            } else {
                var lstOffStella = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                        GlobalConstant.OFF_STELLA_LIKE,
                        GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                        GlobalConstant.NOT_DELETE);
                if (CollectionUtils.isNotEmpty(lstOffStella)) {
                    comodityCodeL2 = lstOffStella.stream()
                            .filter(Objects::nonNull)
                            .map(DisposalCommodityTypeCategory::getCode)
                            .filter(Strings::isNotBlank).findFirst().orElse("");
                }
//                comodityCodeL2 = "531008010";
            }
            // Sử dụng Inventory thay vì GoodsReceiptNoteDetail để lấy đơn giá
            List<RrInventory> inventories = rrInventoryRepository
                    .findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc(comodityCodeL2, 1);

            if (!inventories.isEmpty()) {
                personalizedPrice = inventories.getFirst().getUnitPrice();
                if (personalizedPrice == null || personalizedPrice.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new ApplicationException("Phí cá thể hóa không hợp lệ từ kho.");
                }
                return personalizedPrice;
            } else {
                throw new ApplicationException("Không tìm thấy thông tin phí cá thể hóa cho mã hàng hóa: " + commodityCode);
            }
        }
        return personalizedPrice;
    }
    //    private void checkDuplicateTagReturn(String tagReturn, Integer returnReceiptId, Integer currentDetailId) {
//        // Kiểm tra thẻ có trong cùng phiếu không (loại trừ bản ghi hiện tại)
//        List<RrReturnReceiptDetail> sameTags;
//        if (currentDetailId != null) {
//            sameTags = rrReturnReceiptDetailRepository
//                    .findByTagReturnAndReturnReceiptIDAndDeletedAndIdNot(
//                            tagReturn, returnReceiptId, 0, currentDetailId);
//        } else {
//            sameTags = rrReturnReceiptDetailRepository
//                    .findByTagReturnAndReturnReceiptIDAndDeleted(
//                            tagReturn, returnReceiptId, 0);
//        }
//
//        if (!sameTags.isEmpty()) {
//            throw new ApplicationException("ID thẻ " + tagReturn + " đã tồn tại trong phiếu hiện tại");
//        }
//
//        // Kiểm tra thẻ ở phiếu khác
//        List<RrReturnReceiptDetail> otherTags = rrReturnReceiptDetailRepository
//                .findByTagReturnAndDeletedAndReturnReceiptIDNot(tagReturn, 0, returnReceiptId);
//
//        if (!otherTags.isEmpty()) {
//            // Danh sách trạng thái cho phép
//            List<Integer> allowedStatuses = Arrays.asList(1, 3, 5, 7, 11, 13);
//
//            for (RrReturnReceiptDetail detail : otherTags) {
//                // Loại trừ bản ghi hiện tại nếu cần
//                if (currentDetailId != null && detail.getId().equals(currentDetailId)) {
//                    continue;
//                }
//
//                Optional<RrReturnReceipt> receipt = rrReturnReceiptRepository.findById(detail.getReturnReceiptID());
//                if (receipt.isPresent()) {
//                    Integer status = receipt.get().getStatus();
//
//                    // Nếu status là null hoặc không nằm trong danh sách trạng thái cho phép
//                    if (status == null || !allowedStatuses.contains(status)) {
//                        throw new ApplicationException("ID thẻ " + tagReturn +
//                                " đã tồn tại ở một phiếu có trạng thái không cho phép trùng lặp (mã phiếu: " +
//                                receipt.get().getCode() + ")");
//                    }
//                }
//            }
//        }
//    }
    private Optional<String> checkDuplicateTagReturn(String tagReturn, Integer returnReceiptId, Integer currentDetailId,
                                                     String dtoCommodityCode, List<String> codeTiepQuy) {
        log.info("Checking duplicate tagReturn: {} for returnReceiptId: {}", tagReturn, returnReceiptId);

        // Kiểm tra trạng thái của phiếu hiện tại
        Optional<RrReturnReceipt> currentReceipt = rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0);
        if (currentReceipt.isPresent()) {
            List<Integer> allowedStatuses = Arrays.asList(1, 3, 5, 7, 11, 13);
            Integer status = currentReceipt.get().getStatus();
            if (status == null || !allowedStatuses.contains(status)) {
                log.warn("Invalid status for returnReceiptId: {}, status: {}", returnReceiptId, status);
                return Optional.of("Phiếu tái nhập hiện tại có trạng thái không cho phép thêm/cập nhật chi tiết.");
            }
        } else {
            log.error("Return receipt not found for ID: {}", returnReceiptId);
            return Optional.of("Không tìm thấy phiếu tái nhập với ID: " + returnReceiptId);
        }

        // Kiểm tra tagReturn trong cùng phiếu tái nhập
        List<RrReturnReceiptDetail> sameTags;
        if (currentDetailId != null) {
            sameTags = rrReturnReceiptDetailRepository
                    .findByTagReturnAndReturnReceiptIDAndDeletedAndIdNotWithLock(
                            tagReturn, returnReceiptId, 0, currentDetailId);
        } else {
            sameTags = rrReturnReceiptDetailRepository
                    .findByTagReturnAndReturnReceiptIDAndDeletedWithLock(
                            tagReturn, returnReceiptId, 0);
        }

        if (!sameTags.isEmpty()) {
//            if (!"511008000".equals(dtoCommodityCode)) {
            if (!codeTiepQuy.contains(dtoCommodityCode)) {
                    log.warn("Duplicate tagReturn found in current receipt: {}", tagReturn);
                return Optional.of("ID thẻ " + tagReturn + " đã tồn tại trong phiếu hiện tại");
            }
        }

        // Kiểm tra tagReturn trên toàn hệ thống
        List<RrReturnReceiptDetail> existingTags = rrReturnReceiptDetailRepository
                .findByTagReturnAndDeletedWithLock(tagReturn, 0);

        if (!existingTags.isEmpty()) {
            List<Integer> allowedStatuses = Arrays.asList(1, 3, 5, 7, 11, 13);
            for (RrReturnReceiptDetail detail : existingTags) {
                if (currentDetailId != null && detail.getId().equals(currentDetailId)) {
                    continue;
                }

                String existingCommodityCode = detail.getCommodityCode();
//                if ("511008000".equals(existingCommodityCode) && "511008000".equals(dtoCommodityCode)) {
                if (codeTiepQuy.contains(existingCommodityCode) && codeTiepQuy.contains(dtoCommodityCode)) {
                        continue;
                }

                Optional<RrReturnReceipt> receipt = rrReturnReceiptRepository.findById(detail.getReturnReceiptID());
                if (receipt.isPresent()) {
                    Integer status = receipt.get().getStatus();
                    if (status == null || !allowedStatuses.contains(status)) {
                        log.warn("Duplicate tagReturn found in other receipt: {}, receipt code: {}", tagReturn, receipt.get().getCode());
                        return Optional.of("ID thẻ " + tagReturn +
                                " đã tồn tại ở một phiếu có trạng thái không cho phép trùng lặp (mã phiếu: " +
                                receipt.get().getCode() + ")");
                    }
                }
            }
        }

        return Optional.empty();
    }
    private ReturnReceiptDetailsDTO convertToDto(RrReturnReceiptDetail entity) {
        ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();

        dto.setReturnReceiptDetailId(entity.getId());
        dto.setTagReturn(entity.getTagReturn());
        dto.setCommodityCode(entity.getCommodityCode());
        dto.setContractNo(entity.getContractNo());
        dto.setQuantityReturn(entity.getQuantityReturn());
        dto.setQuantityExport(entity.getQuantity());
        dto.setPrice(entity.getPrice());
        dto.setGlCode(entity.getGlCode());
        dto.setWareHouseId(entity.getWareHouseId());
        dto.setOrderId(entity.getDisposalUsageDetailsId());
        dto.setReceivingGLCode(entity.getReceivingGLCode());
        if (entity.getCommodityTypeCategoryID() != null) {
            Optional<RrCommodityTypeCategory> commodityTypeCategory =
                    rrCommodityTypeCategoryRepository.findById(entity.getCommodityTypeCategoryID());
            if (commodityTypeCategory.isPresent()) {
                dto.setNameCardPortal(commodityTypeCategory.get().getName());
                dto.setName(commodityTypeCategory.get().getName());
            }
        }

        return dto;
    }
    private RrReturnReceiptDetail createNoTagReturnFromDto(ReturnReceiptDetailsDTO returnReceiptDetailsDTO) {
        RrReturnReceiptDetail rrReturnReceiptDetail = new RrReturnReceiptDetail();

        // Kiểm tra orderId bắt buộc phải có
        if (returnReceiptDetailsDTO.getOrderId() == null) {
            throw new ApplicationException("OrderId không được để trống khi tạo mới chi tiết không có ID thẻ");
        }

        // Kiểm tra các thông tin bắt buộc khác
        if (returnReceiptDetailsDTO.getQuantityExport() == null) {
            throw new ApplicationException("Số lượng đã xuất không được để trống");
        }

        if (returnReceiptDetailsDTO.getQuantityReturn() == null) {
            throw new ApplicationException("Số lượng tái nhập không được để trống");
        }

        if (returnReceiptDetailsDTO.getPrice() == null) {
            throw new ApplicationException("Đơn giá không được để trống");
        }

        // Lấy thông tin từ nameCardPortal
        RrCommodityTypeCategory rrCommodityTypeCategory =
                rrCommodityTypeCategoryRepository.findByNameCardPortal(returnReceiptDetailsDTO.getNameCardPortal());
        if (rrCommodityTypeCategory == null) {
            throw new ApplicationException("Không tìm thấy hàng hóa với tên: " + returnReceiptDetailsDTO.getNameCardPortal());
        }

        // Lấy warehouseId từ glCode
        Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(returnReceiptDetailsDTO.getGlCode());
        if (wareHouseId == null) {
            throw new ApplicationException("Không tìm thấy mã đơn vị tái nhập: " + returnReceiptDetailsDTO.getGlCode());
        }
        // Kiểm tra trùng lặp trong cùng phiếu
        List<RrReturnReceiptDetail> existingInSameReceipt = rrReturnReceiptDetailRepository
                .findByGlCodeAndCommodityTypeCategoryIDAndReturnReceiptIDAndDeleted(
                        returnReceiptDetailsDTO.getGlCode(),
                        rrCommodityTypeCategory.getId(),
                        returnReceiptDetailsDTO.getReturnReceiptId(),
                        0);
        if (!existingInSameReceipt.isEmpty()) {
            throw new ApplicationException("Mã đơn vị " + returnReceiptDetailsDTO.getGlCode() +
                    " và tên hàng hóa " + returnReceiptDetailsDTO.getNameCardPortal() +
                    " đã tồn tại trong phiếu hiện tại");
        }
        // Kiểm tra số lượng tái nhập
        if (returnReceiptDetailsDTO.getQuantityReturn() > returnReceiptDetailsDTO.getQuantityExport()) {
            throw new ApplicationException("Số lượng tái nhập chỉ có thể nhỏ hơn hoặc bằng số lượng đã xuất");
        }

        // Thiết lập thông tin cơ bản
        rrReturnReceiptDetail.setReturnReceiptID(returnReceiptDetailsDTO.getReturnReceiptId());
        rrReturnReceiptDetail.setWareHouseId(returnReceiptDetailsDTO.getWareHouseId());
        rrReturnReceiptDetail.setGlCode(returnReceiptDetailsDTO.getGlCode());
        rrReturnReceiptDetail.setCommodityTypeCategoryID(rrCommodityTypeCategory.getId());
        rrReturnReceiptDetail.setCommodityCode(rrCommodityTypeCategory.getCode());

        // Lấy thông tin trực tiếp từ DTO
        rrReturnReceiptDetail.setQuantity(returnReceiptDetailsDTO.getQuantityExport());
        rrReturnReceiptDetail.setPrice(returnReceiptDetailsDTO.getPrice());
        rrReturnReceiptDetail.setContractNo(returnReceiptDetailsDTO.getContractNo());
        rrReturnReceiptDetail.setQuantityReturn(returnReceiptDetailsDTO.getQuantityReturn());
        rrReturnReceiptDetail.setDeleted(0);
        rrReturnReceiptDetail.setDisposalUsageDetailsId(returnReceiptDetailsDTO.getOrderId());
        rrReturnReceiptDetail.setReceivingGLCode(returnReceiptDetailsDTO.getReceivingGLCode());
        //huydq - SSV - 05/05 - fix bug cr - begin
        if(returnReceiptDetailsDTO.getReason() != null){
            rrReturnReceiptDetail.setReason(returnReceiptDetailsDTO.getReason());
        }
        //huydq - SSV - 05/05 - fix bug cr - end
        //huydq - SSV - 22/04 -  begin
        //BUG-C0425-0245
        List<String> errors = validateReturnReceiptDetailsDTO(returnReceiptDetailsDTO, false);
        if (!errors.isEmpty()) {
            throw new ApplicationException("Dữ liệu không hợp lệ: " + String.join(", ", errors));
        }
        //huydq - SSV - 22/04 -  end
        return rrReturnReceiptDetail;
    }
    private RrReturnReceiptDetail updateNoTagReturnFromDto(ReturnReceiptDetailsDTO returnReceiptDetailsDTO) {
        // Kiểm tra bản ghi tồn tại
        Optional<RrReturnReceiptDetail> existingDetail = rrReturnReceiptDetailRepository
                .findById(returnReceiptDetailsDTO.getReturnReceiptDetailId());

        if (existingDetail.isEmpty()) {
            throw new ApplicationException("Không tìm thấy bản ghi nào với ID: " + returnReceiptDetailsDTO.getReturnReceiptDetailId());
        }

        RrReturnReceiptDetail rrReturnReceiptDetail = existingDetail.get();

        // Lấy thông tin commodityTypeCategoryId từ nameCardPortal nếu có thay đổi
        Integer commodityTypeCategoryId = rrReturnReceiptDetail.getCommodityTypeCategoryID();
        String updatedGlCode = rrReturnReceiptDetail.getGlCode();
        if (returnReceiptDetailsDTO.getNameCardPortal() != null) {
            RrCommodityTypeCategory rrCommodityTypeCategory =
                    rrCommodityTypeCategoryRepository.findByNameCardPortal(returnReceiptDetailsDTO.getNameCardPortal());
            if (rrCommodityTypeCategory == null) {
                throw new ApplicationException("Không tìm thấy loại hàng hóa với tên: " + returnReceiptDetailsDTO.getNameCardPortal());
            }
            commodityTypeCategoryId = rrCommodityTypeCategory.getId();
        }

        // Cập nhật glCode nếu thay đổi
        if (returnReceiptDetailsDTO.getGlCode() != null) {
            Integer wareHouseId = rrWarehouseRepository.findWarehouseIdByGlCode(returnReceiptDetailsDTO.getGlCode());
            if (wareHouseId == null) {
                throw new ApplicationException("Không tìm thấy mã đơn vị tái nhập: " + returnReceiptDetailsDTO.getGlCode());
            }
            updatedGlCode = returnReceiptDetailsDTO.getGlCode();
            rrReturnReceiptDetail.setWareHouseId(wareHouseId);
            rrReturnReceiptDetail.setGlCode(updatedGlCode);
        }

        // Kiểm tra trùng lặp trong cùng phiếu, loại trừ bản ghi hiện tại
        List<RrReturnReceiptDetail> existingInSameReceipt = rrReturnReceiptDetailRepository
                .findByGlCodeAndCommodityTypeCategoryIDAndReturnReceiptIDAndDeletedAndIdNot(
                        updatedGlCode,
                        commodityTypeCategoryId,
                        rrReturnReceiptDetail.getReturnReceiptID(),
                        0,
                        returnReceiptDetailsDTO.getReturnReceiptDetailId());
        if (!existingInSameReceipt.isEmpty()) {
            throw new ApplicationException("Mã đơn vị " + updatedGlCode +
                    " và tên hàng hóa " + returnReceiptDetailsDTO.getNameCardPortal() +
                    " đã tồn tại trong phiếu hiện tại");
        }

        // Cập nhật nameCardPortal nếu thay đổi
        if (returnReceiptDetailsDTO.getNameCardPortal() != null) {
            RrCommodityTypeCategory rrCommodityTypeCategory =
                    rrCommodityTypeCategoryRepository.findByNameCardPortal(returnReceiptDetailsDTO.getNameCardPortal());
            rrReturnReceiptDetail.setCommodityTypeCategoryID(rrCommodityTypeCategory.getId());
            rrReturnReceiptDetail.setCommodityCode(rrCommodityTypeCategory.getCode());
        }

        // Cập nhật thông tin từ DTO
        if (returnReceiptDetailsDTO.getQuantityExport() != null) {
            rrReturnReceiptDetail.setQuantity(returnReceiptDetailsDTO.getQuantityExport());
        }

        if (returnReceiptDetailsDTO.getPrice() != null) {
            rrReturnReceiptDetail.setPrice(returnReceiptDetailsDTO.getPrice());
        }

        if (returnReceiptDetailsDTO.getContractNo() != null) {
            rrReturnReceiptDetail.setContractNo(returnReceiptDetailsDTO.getContractNo());
        }

        // Cập nhật số lượng tái nhập nếu có
        if (returnReceiptDetailsDTO.getQuantityReturn() != null) {
            // Kiểm tra số lượng tái nhập
            if (returnReceiptDetailsDTO.getQuantityReturn() > rrReturnReceiptDetail.getQuantity()) {
                throw new ApplicationException("Số lượng tái nhập chỉ có thể nhỏ hơn hoặc bằng số lượng đã xuất");
            }
            rrReturnReceiptDetail.setQuantityReturn(returnReceiptDetailsDTO.getQuantityReturn());
        }

        if (returnReceiptDetailsDTO.getOrderId() != null) {
            rrReturnReceiptDetail.setDisposalUsageDetailsId(returnReceiptDetailsDTO.getOrderId());
        }
        if (returnReceiptDetailsDTO.getReceivingGLCode() != null) {
            rrReturnReceiptDetail.setReceivingGLCode(returnReceiptDetailsDTO.getReceivingGLCode());
        }
        rrReturnReceiptDetail.setDeleted(0);
        //huydq - SSV - 05/05 - fix bug cr - begin
        if(returnReceiptDetailsDTO.getReason() != null){
            rrReturnReceiptDetail.setReason(returnReceiptDetailsDTO.getReason());
        }
        //huydq - SSV - 05/05 - fix bug cr - end
        //huydq - SSV - 22/04 -  begin
        //BUG-C0425-0245
        List<String> errors = validateReturnReceiptDetailsDTO(returnReceiptDetailsDTO, false);
        if (!errors.isEmpty()) {
            throw new ApplicationException("Dữ liệu không hợp lệ: " + String.join(", ", errors));
        }
        //huydq - SSV - 22/04 -  end
        return rrReturnReceiptDetail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String importHasTagFromExcel(MultipartFile file, Integer returnReceiptId) {
        try {
            // Validate return receipt
            RrReturnReceipt returnReceipt = rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0)
                    .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu tái nhập"));
            List<Integer> allowedStatuses = Arrays.asList(1, 3, 5, 7, 11);
            if (!allowedStatuses.contains(returnReceipt.getStatus())) {
                throw new ApplicationException("Trạng thái phiếu tái nhập không được phép thêm mới, chỉnh sửa chi tiết");
            }

            // Lấy code TIẾP QUỸ
            List<String> codeTiepQuy = getTiepQuyCodes();

            List<ReturnReceiptDetailsDTO> dtoList = readHasTagExcelFile(file, codeTiepQuy);
            return saveReturnReceiptDetails(dtoList, returnReceiptId, codeTiepQuy);
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            throw new ApplicationException("Import thất bại. Đã có lỗi xảy ra: " + e.getMessage());
        }
    }

    private List<String> getTiepQuyCodes() {
        var lstTiepQuy = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                GlobalConstant.TIEP_QUY_LIKE, GlobalConstant.PHE_DUYET_DANH_MUC_THE, GlobalConstant.NOT_DELETE);
        return CollectionUtils.isNotEmpty(lstTiepQuy)
                ? lstTiepQuy.stream()
                .filter(Objects::nonNull)
                .map(DisposalCommodityTypeCategory::getCode)
                .filter(Strings::isNotBlank)
                .distinct()
                .toList()
                : Collections.emptyList();
    }


    @Transactional(rollbackFor = Exception.class)
    public String saveReturnReceiptDetails(List<ReturnReceiptDetailsDTO> dtoList, Integer returnReceiptId,
                                           List<String> codeTiepQuy) {
        if (returnReceiptId == null) {
            throw new ApplicationException("returnReceiptId không được để trống");
        }

        // VALIDATE
        RrReturnReceipt returnReceipt = rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu tái nhập"));
        List<Integer> allowedStatuses = Arrays.asList(1, 3, 5, 7, 11);
        if (!allowedStatuses.contains(returnReceipt.getStatus())) {
            throw new ApplicationException("Trạng thái phiếu tái nhập không được phép thêm mới, chỉnh sửa chi tiết");
        }
        if (dtoList.isEmpty()) {
            throw new ApplicationException("Không có dữ liệu để import");
        }



        // --- 1.1. Thu thập tất cả tagReturn ---
        Set<String> tagReturns = dtoList.stream()
                .map(ReturnReceiptDetailsDTO::getTagReturn)
                .filter(Strings::isNotBlank)
                .collect(Collectors.toSet());

        // --- 1.2. Thu thập tất cả glCode ---
        Set<String> glCodes = dtoList.stream()
                .map(dto -> Stream.of(dto.getGlCode(), dto.getReceivingGLCode()))
                .flatMap(Function.identity())
                .filter(Strings::isNotBlank).distinct()
                .collect(Collectors.toSet());

        // --- 1.3. Thu thập tất cả nameCardPortal để preload ---
        Set<String> nameCardPortals = dtoList.stream()
                .map(ReturnReceiptDetailsDTO::getNameCardPortal)
                .filter(Strings::isNotBlank)
                .map(String::trim)
                .map(String::toUpperCase)
                .collect(Collectors.toSet());

        // --- 1.4. Preload: nameCardPortal → CommodityTypeCategory ---
        Map<String, RrCommodityTypeCategory> nameCardPortalMap = new HashMap<>();
        if (!nameCardPortals.isEmpty()) {
            List<RrCommodityTypeCategory> cats = rrCommodityTypeCategoryRepository
                    .findByNameCardPortalInIgnoreCase(new ArrayList<>(nameCardPortals));
            nameCardPortalMap = cats.stream()
                    .collect(Collectors.toMap(
                            c -> c.getNameCardPortal().trim().toUpperCase(),
                            c -> c,
                            (a, b) -> a
                    ));
        }

        // --- 1.5. Tính commodityCodes từ DTO + preload ---
        Set<String> commodityCodes = new HashSet<>();
        for (ReturnReceiptDetailsDTO dto : dtoList) {
            if (Strings.isNotBlank(dto.getCommodityCode())) {
                commodityCodes.add(dto.getCommodityCode());
            } else if (Strings.isNotBlank(dto.getNameCardPortal())) {
                RrCommodityTypeCategory cat = nameCardPortalMap.get(dto.getNameCardPortal().trim().toUpperCase());
                if (cat != null) {
                    commodityCodes.add(cat.getCode());
                }
            }
        }

        // --- 1.6. Preload toàn bộ Master Data & Duplicate Cache ---
        MasterDataCache masterCache = preloadMasterData(commodityCodes, glCodes, tagReturns, dtoList);
        DuplicateCheckCache dupCache = preloadDuplicateCheckCache(dtoList, returnReceiptId);

        //CHECK DUPLICATE TAG IN FILE
        Map<String, List<ReturnReceiptDetailsDTO>> duplicateCheckMap = dtoList.stream()
                .filter(dto -> Strings.isNotBlank(dto.getTagReturn()))
                .collect(Collectors.groupingBy(ReturnReceiptDetailsDTO::getTagReturn));

        Map<Integer, List<String>> errorMap = new HashMap<>();

        for (Map.Entry<String, List<ReturnReceiptDetailsDTO>> entry : duplicateCheckMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                String resolvedCode = null;
                boolean inconsistent = false;
                boolean hasNullCode = false;

                for (ReturnReceiptDetailsDTO dto : entry.getValue()) {
                    String code = dto.getCommodityCode();
                    if (code == null) {
                        RrDisposalUsageDetail detail = masterCache.disposalDetailMap.get(dto.getTagReturn());
                        code = detail != null ? detail.getCommodityCodeL2() : null;
                    }
                    if (code != null) {
                        if (resolvedCode == null) resolvedCode = code;
                        else if (!resolvedCode.equals(code)) {
                            inconsistent = true;
                            break;
                        }
                    } else {
                        hasNullCode = true;
                    }
                }

                boolean allSpecialCode = !inconsistent && !hasNullCode && resolvedCode != null && codeTiepQuy.contains(resolvedCode);
                if (!allSpecialCode) {
                    List<Integer> indices = entry.getValue().stream()
                            .map(dto -> dto.getIndex() != null ? dto.getIndex() : dtoList.indexOf(dto) + 1)
                            .sorted()
                            .toList();
                    String errorMsg = "ID thẻ " + entry.getKey() + " bị trùng lặp tại các dòng: " +
                            String.join(", ", indices.stream().map(String::valueOf).toList()) +
                            ". Chỉ cho phép trùng id thẻ nếu là loại phôi TIẾP QUỸ'";
                    for (ReturnReceiptDetailsDTO dto : entry.getValue()) {
                        int idx = dto.getIndex() != null ? dto.getIndex() : dtoList.indexOf(dto) + 1;
                        errorMap.computeIfAbsent(idx, k -> new ArrayList<>()).add(errorMsg);
                    }
                }
            }
        }

        List<RrReturnReceiptDetail> detailsToSave = new ArrayList<>();
        AtomicInteger index = new AtomicInteger(0);

        for (ReturnReceiptDetailsDTO dto : dtoList) {
            int currentIndex = dto.getIndex() != null ? dto.getIndex() : index.getAndIncrement() + 1;

            // Validate
            List<String> valErrors = validateReturnReceiptDetailsDTO(dto, true);
            if (!valErrors.isEmpty()) {
                errorMap.computeIfAbsent(currentIndex, k -> new ArrayList<>()).addAll(valErrors);
                continue;
            }

            if (dto.getReason() != null && dto.getReason().length() > 195) {
                errorMap.computeIfAbsent(currentIndex, k -> new ArrayList<>())
                        .add("Lý do tại dòng " + currentIndex + " không được quá 195 ký tự");
                continue;
            }

            dto.setReturnReceiptId(returnReceiptId);

            // Check duplicate
            Optional<String> dupError = checkDuplicateTagReturn(
                    dto.getTagReturn(), returnReceiptId, dto.getReturnReceiptDetailId(),
                    dto.getCommodityCode(), codeTiepQuy, dupCache);
            if (dupError.isPresent()) {
                errorMap.computeIfAbsent(currentIndex, k -> new ArrayList<>()).add(dupError.get());
                continue;
            }

            // Create entity
            CreateResult result = createHasTagReturnFromDto(dto, masterCache);
            if (!result.getErrors().isEmpty()) {
                errorMap.computeIfAbsent(currentIndex, k -> new ArrayList<>()).addAll(result.getErrors());
                continue;
            }

            // Validate print location config
            if (Strings.isNotBlank(dto.getCommodityCode()) && Strings.isNotBlank(dto.getPrintLocation())) {
                var dataCheck = masterCache.configByCommodity.get(dto.getCommodityCode());
                if (CollectionUtils.isEmpty(dataCheck) ||
                        dataCheck.stream().noneMatch(el -> dto.getPrintLocation().equalsIgnoreCase(el.getPrintLocation()))) {
                    errorMap.computeIfAbsent(currentIndex, k -> new ArrayList<>())
                            .add("Tại dòng " + currentIndex + " hàng hóa chưa được cấu hình nơi cá thể hóa đã chọn");
                    continue;
                }
            }

            detailsToSave.add(result.getEntity());
        }

        if (!errorMap.isEmpty()) {
            byte[] errorFile = createErrorExcelFile(dtoList, errorMap);
            throw new ApplicationException("Import thất bại. Không lưu bản ghi nào. Kiểm tra file lỗi.", errorFile);
        }

        rrReturnReceiptDetailRepository.saveAll(detailsToSave);
        return "Import thành công " + detailsToSave.size() + " bản ghi.";
    }
    // load data vào cache
    @Getter
    @Setter
    private static class MasterDataCache {
        Map<String, RrCommodityTypeCategory> commodityByCode = new HashMap<>();
        Map<String, RrCommodityTypeCategory> commodityByNameCardPortal = new HashMap<>();
        Map<String, Integer> warehouseMap = new HashMap<>();
        Map<String, RrInventory> latestInventoryMap = new HashMap<>();
        Map<String, List<PrintMaterialCommodityConfigDetail>> configByCommodity = new HashMap<>();
        Map<String, RrDisposalUsageDetail> disposalDetailMap = new HashMap<>();
        Map<String, BigDecimal> publicationPriceMap = new HashMap<>();
        Map<String, BigDecimal> personalizedPriceMap = new HashMap<>();
    }

    private MasterDataCache preloadMasterData(Set<String> commodityCodes, Set<String> glCodes, Set<String> tagReturns,
                                              List<ReturnReceiptDetailsDTO> dtoList) {
        MasterDataCache cache = new MasterDataCache();

        // 1. Commodity – preload toàn bộ (không cần chia)
        List<RrCommodityTypeCategory> allCommodities = rrCommodityTypeCategoryRepository.findAllByDeleted(0);
        cache.commodityByCode = allCommodities.stream()
                .filter(c -> Strings.isNotBlank(c.getCode()))
                .collect(Collectors.toMap(RrCommodityTypeCategory::getCode, c -> c, (a, b) -> a));
        cache.commodityByNameCardPortal = allCommodities.stream()
                .filter(c -> Strings.isNotBlank(c.getNameCardPortal()))
                .collect(Collectors.toMap(c -> c.getNameCardPortal().trim().toUpperCase(), c -> c, (a, b) -> a));

        // 2. Warehouse – chia nhỏ
        if (!glCodes.isEmpty()) {
            Map<String, Integer> warehouseMap = new HashMap<>();
            int batchSize = 2000;
            List<String> glList = new ArrayList<>(glCodes);
            for (int i = 0; i < glList.size(); i += batchSize) {
                int end = Math.min(i + batchSize, glList.size());
                List<String> batch = glList.subList(i, end);
                List<Object[]> list = rrWarehouseRepository.findIdByGlCodeIn(batch);
                list.forEach(arr -> warehouseMap.put((String) arr[0], ((Number) arr[1]).intValue()));
            }
            cache.warehouseMap = warehouseMap;
        }

        // 3. Inventory – chia nhỏ + null-safe
        if (!commodityCodes.isEmpty()) {
            Map<String, RrInventory> inventoryMap = new HashMap<>();
            int batchSize = 2000;
            List<String> codeList = new ArrayList<>(commodityCodes);
            for (int i = 0; i < codeList.size(); i += batchSize) {
                int end = Math.min(i + batchSize, codeList.size());
                List<String> batch = codeList.subList(i, end);
                List<RrInventory> inventories = rrInventoryRepository.findLatestActiveByCommodityCodeL2In(batch, 1);
                inventories.forEach(inv -> inventoryMap.compute(inv.getCommodityCodeL2(), (k, existing) -> {
                    if (existing == null) return inv;
                    LocalDateTime newDtg = inv.getCreatedDTG();
                    LocalDateTime oldDtg = existing.getCreatedDTG();
                    if (newDtg == null && oldDtg == null) return existing;
                    if (newDtg == null) return existing;
                    if (oldDtg == null) return inv;
                    return newDtg.isAfter(oldDtg) ? inv : existing;
                }));
            }
            cache.latestInventoryMap = inventoryMap;
        }

        // 4. Config
        List<PrintMaterialCommodityConfigDetail> configDetails = printMaterialCommodityConfigDetailRepository.findAll();
        cache.configByCommodity = configDetails.stream()
                .filter(d -> Strings.isNotBlank(d.getCommodityCode()))
                .collect(Collectors.groupingBy(PrintMaterialCommodityConfigDetail::getCommodityCode));

        // 5. Disposal Detail – đã chia nhỏ
        cache.disposalDetailMap = batchLoadDisposalUsageDetails(tagReturns);

        // 6. Prices
        preloadCommodityPrices(cache, commodityCodes, dtoList);

        return cache;
    }

    private Map<String, RrDisposalUsageDetail> batchLoadDisposalUsageDetails(Set<String> tagReturns) {
        if (CollectionUtils.isEmpty(tagReturns)) return Collections.emptyMap();

        Map<String, RrDisposalUsageDetail> result = new HashMap<>();
        List<String> tagList = new ArrayList<>(tagReturns);

        var listTagPartition = ListUtils.partition(tagList, 2000);
        var details = listTagPartition.stream()
                .flatMap(tags ->
                        rrDisposalUsageDetailRepository.findLatestByTagReturnInAndOrderStatus(tags, 12, 0).stream())
                .toList();
        if (CollectionUtils.isNotEmpty(details)) {
            details.forEach(d -> result.compute(d.getTag(), (k, existing) -> {
                if (existing == null) return d;
                LocalDateTime newDtg = d.getCreatedDTG();
                LocalDateTime oldDtg = existing.getCreatedDTG();
                if (newDtg == null && oldDtg == null) return existing;
                if (newDtg == null) return existing;
                if (oldDtg == null) return d;
                return newDtg.isAfter(oldDtg) ? d : existing;
            }));
        }

        return result;
    }

    private void preloadCommodityPrices(MasterDataCache cache, Set<String> commodityCodes, List<ReturnReceiptDetailsDTO> dtoList) {
        if (commodityCodes.isEmpty()) return;
        Set<String> locations = dtoList.stream()
                .map(ReturnReceiptDetailsDTO::getPrintLocation)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        for (String code : commodityCodes) {
            for (String loc : locations) {
                Pair<BigDecimal, String> pair = getLatestUnitPublicationPrice1(code, loc);
                if (pair.getSecond() == null) {
                    cache.publicationPriceMap.put(code + "|" + loc, pair.getFirst());
                }
            }
            Pair<BigDecimal, String> pers = getLatestPersonalizedPrice1(code);
            if (pers.getSecond() == null) {
                cache.personalizedPriceMap.put(code, pers.getFirst());
            }
        }
    }

    // tổng hợp check id thẻ trùng
    @Getter
    private static class DuplicateCheckCache {
        Map<Integer, RrReturnReceipt> receiptMap = new HashMap<>();
        Map<String, List<RrReturnReceiptDetail>> detailsByTagAndReceipt = new HashMap<>();
        Map<String, List<RrReturnReceiptDetail>> allDetailsByTag = new HashMap<>();
    }

    private DuplicateCheckCache preloadDuplicateCheckCache(List<ReturnReceiptDetailsDTO> dtoList, Integer returnReceiptId) {
        DuplicateCheckCache cache = new DuplicateCheckCache();
        Set<String> tagReturns = dtoList.stream()
                .map(ReturnReceiptDetailsDTO::getTagReturn)
                .filter(Strings::isNotBlank)
                .collect(Collectors.toSet());
        if (tagReturns.isEmpty()) return cache;

        Map<String, List<RrReturnReceiptDetail>> allDetailsMap = new HashMap<>();
        int batchSize = 2000;
        List<String> tagList = new ArrayList<>(tagReturns);

        for (int i = 0; i < tagList.size(); i += batchSize) {
            int end = Math.min(i + batchSize, tagList.size());
            List<String> batch = tagList.subList(i, end);

            List<RrReturnReceiptDetail> details = rrReturnReceiptDetailRepository
                    .findByTagReturnInAndDeletedWithLock(batch, 0);
            details.forEach(d -> allDetailsMap.computeIfAbsent(d.getTagReturn(), k -> new ArrayList<>()).add(d));
        }

        Set<Integer> receiptIds = allDetailsMap.values().stream()
                .flatMap(List::stream)
                .map(RrReturnReceiptDetail::getReturnReceiptID)
                .collect(Collectors.toSet());
        receiptIds.add(returnReceiptId);

        List<RrReturnReceipt> receipts = rrReturnReceiptRepository.findByIdInAndDeleted(new ArrayList<>(receiptIds), 0);
        cache.receiptMap = receipts.stream()
                .collect(Collectors.toMap(RrReturnReceipt::getId, r -> r, (a, b) -> a));

        for (RrReturnReceiptDetail d : allDetailsMap.values().stream().flatMap(List::stream).toList()) {
            cache.allDetailsByTag.computeIfAbsent(d.getTagReturn(), k -> new ArrayList<>()).add(d);
            String key = d.getTagReturn() + "|" + d.getReturnReceiptID();
            cache.detailsByTagAndReceipt.computeIfAbsent(key, k -> new ArrayList<>()).add(d);
        }

        return cache;
    }

    // check id the trùng
    private Optional<String> checkDuplicateTagReturn(String tagReturn, Integer returnReceiptId, Integer currentDetailId,
                                                     String dtoCommodityCode, List<String> codeTiepQuy,
                                                     DuplicateCheckCache cache) {
        if (Strings.isBlank(tagReturn)) return Optional.empty();

        log.info("Checking duplicate tagReturn: {} for returnReceiptId: {}", tagReturn, returnReceiptId);

        RrReturnReceipt currentReceipt = cache.receiptMap.get(returnReceiptId);
        if (currentReceipt == null) {
            return Optional.of("Không tìm thấy phiếu tái nhập với ID: " + returnReceiptId);
        }

        List<Integer> allowedStatuses = Arrays.asList(1, 3, 5, 7, 11, 13);
        if (!allowedStatuses.contains(currentReceipt.getStatus())) {
            return Optional.of("Phiếu tái nhập hiện tại có trạng thái không cho phép thêm/cập nhật chi tiết.");
        }

        // Trong cùng phiếu
        List<RrReturnReceiptDetail> sameTags = cache.detailsByTagAndReceipt.getOrDefault(tagReturn + "|" + returnReceiptId, Collections.emptyList());
        if (!sameTags.isEmpty()) {
            boolean hasOther = sameTags.stream().anyMatch(d -> currentDetailId == null || !currentDetailId.equals(d.getId()));
            if (hasOther && (dtoCommodityCode == null || !codeTiepQuy.contains(dtoCommodityCode))) {
                return Optional.of("ID thẻ " + tagReturn + " đã tồn tại trong phiếu hiện tại");
            }
        }

        // Toàn hệ thống
        List<RrReturnReceiptDetail> allExisting = cache.allDetailsByTag.getOrDefault(tagReturn, Collections.emptyList());
        for (RrReturnReceiptDetail detail : allExisting) {
            if (currentDetailId != null && detail.getId().equals(currentDetailId)) continue;

            String existingCode = detail.getCommodityCode();
            if (codeTiepQuy.contains(existingCode) && codeTiepQuy.contains(dtoCommodityCode)) continue;

            RrReturnReceipt receipt = cache.receiptMap.get(detail.getReturnReceiptID());
            if (receipt != null && !allowedStatuses.contains(receipt.getStatus())) {
                return Optional.of("ID thẻ " + tagReturn +
                        " đã tồn tại ở một phiếu có trạng thái không cho phép trùng lặp (mã phiếu: " +
                        receipt.getCode() + ")");
            }
        }

        return Optional.empty();
    }

    // tạo entity từ dto
    private CreateResult createHasTagReturnFromDto(ReturnReceiptDetailsDTO dto,  MasterDataCache cache) {
        List<String> errors = new ArrayList<>();
        RrReturnReceiptDetail entity = new RrReturnReceiptDetail();

        try {
            entity.setReturnReceiptID(dto.getReturnReceiptId());
            entity.setTagReturn(dto.getTagReturn());

            RrDisposalUsageDetail disposalDetail = cache.disposalDetailMap.get(dto.getTagReturn());

            if (disposalDetail != null) {
                RrCommodityTypeCategory cat = cache.commodityByCode.get(disposalDetail.getCommodityCodeL2());
                if (cat == null) {
                    errors.add("Không tìm thấy loại hàng hóa với mã: " + disposalDetail.getCommodityCodeL2());
                } else {
                    entity.setCommodityTypeCategoryID(cat.getId());
                    entity.setCommodityCode(disposalDetail.getCommodityCodeL2());
                }

                entity.setPrintLocation(disposalDetail.getPrintLocation() != null ? disposalDetail.getPrintLocation() : "CM019.001");

                String glCode = dto.getGlCode() != null ? dto.getGlCode() : disposalDetail.getCostReceivingUnitCode();
                if (glCode != null && !cache.warehouseMap.containsKey(glCode)) {
                    errors.add("Không tìm thấy mã đơn vị tái nhập: " + glCode);
                } else {
                    entity.setGlCode(glCode);
                    entity.setWareHouseId(dto.getWareHouseId());
                }

                String recGlCode = dto.getReceivingGLCode() != null ? dto.getReceivingGLCode() : disposalDetail.getCostReceivingUnitCode();
                if (recGlCode != null && !cache.warehouseMap.containsKey(recGlCode)) {
                    errors.add("Không tìm thấy mã đơn vị nhận chi phí: " + recGlCode);
                } else {
                    entity.setReceivingGLCode(recGlCode);
                }

                entity.setPrice(disposalDetail.getTotalAmount());
                entity.setQuantityReturn(1);
                entity.setDisposalUsageDetailsId(disposalDetail.getId());
                entity.setDeleted(0);
                entity.setUnitPrice(disposalDetail.getUnitPrice() != null ? disposalDetail.getUnitPrice() : BigDecimal.ZERO);
                entity.setUnitPublication(disposalDetail.getTotalUnitPricePublication() != null ? disposalDetail.getTotalUnitPricePublication() : BigDecimal.ZERO);
                entity.setPersonalizedPrice(disposalDetail.getPersonalizedPrice() != null ? new BigDecimal(disposalDetail.getPersonalizedPrice()) : BigDecimal.ZERO);

            } else {
                if (Strings.isBlank(dto.getNameCardPortal())) {
                    errors.add("ID thẻ " + dto.getTagReturn() + " chưa được xuất dùng, cần cung cấp Tên hàng hóa trên Card Portal");
                }
                if (Strings.isBlank(dto.getPrintLocation())) {
                    errors.add("ID thẻ " + dto.getTagReturn() + " chưa được xuất dùng, cần cung cấp Nơi in");
                }

                if (Strings.isNotBlank(dto.getNameCardPortal())) {
                    RrCommodityTypeCategory cat = cache.commodityByNameCardPortal.get(dto.getNameCardPortal().trim().toUpperCase());
                    if (cat == null) {
                        errors.add("Không tìm thấy loại hàng hóa với tên: " + dto.getNameCardPortal());
                    } else {
                        entity.setCommodityTypeCategoryID(cat.getId());
                        entity.setCommodityCode(cat.getCode());
                    }
                }

                if (Strings.isNotBlank(dto.getPrintLocation())) {
                    entity.setPrintLocation(dto.getPrintLocation());
                }

                if (dto.getGlCode() != null && !cache.warehouseMap.containsKey(dto.getGlCode())) {
                    errors.add("Không tìm thấy mã đơn vị tái nhập: " + dto.getGlCode());
                } else {
                    entity.setGlCode(dto.getGlCode());
                    entity.setWareHouseId(dto.getWareHouseId());
                }

                if (dto.getReceivingGLCode() != null && !cache.warehouseMap.containsKey(dto.getReceivingGLCode())) {
                    errors.add("Không tìm thấy mã đơn vị nhận chi phí: " + dto.getReceivingGLCode());
                } else {
                    entity.setReceivingGLCode(dto.getReceivingGLCode());
                }

                if (Strings.isNotBlank(entity.getCommodityCode())) {
                    RrInventory inv = cache.latestInventoryMap.get(entity.getCommodityCode());
                    if (inv == null || inv.getUnitPrice() == null || inv.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
                        errors.add("Không thể xác định phí thẻ từ kho. Vui lòng nhập thủ công");
                    } else {
                        entity.setUnitPrice(inv.getUnitPrice());
                    }

                    String keyPub = entity.getCommodityCode() + "|" + dto.getPrintLocation();
                    BigDecimal pubPrice = cache.publicationPriceMap.get(keyPub);
                    if (pubPrice != null) entity.setUnitPublication(pubPrice);

                    if ("CM019.001".equalsIgnoreCase(dto.getPrintLocation())) {
                        entity.setPersonalizedPrice(BigDecimal.ZERO);
                    } else {
                        BigDecimal persPrice = cache.personalizedPriceMap.get(entity.getCommodityCode());
                        if (persPrice != null) entity.setPersonalizedPrice(persPrice);
                    }

                    if (entity.getUnitPublication() != null && entity.getUnitPrice() != null && entity.getPersonalizedPrice() != null) {
                        entity.setPrice(entity.getUnitPublication().add(entity.getUnitPrice()).add(entity.getPersonalizedPrice()));
                    }
                }

                entity.setQuantityReturn(1);
                entity.setDeleted(0);
            }

            if (dto.getReason() != null) {
                entity.setReason(dto.getReason());
            }

            return errors.isEmpty() ? new CreateResult(entity, errors) : new CreateResult(null, errors);
        } catch (Exception e) {
            errors.add("Lỗi xử lý DTO: " + e.getMessage());
            return new CreateResult(null, errors);
        }
    }

    private List<ReturnReceiptDetailsDTO> readHasTagExcelFile(MultipartFile file, List<String> codeTiepQuy) {
        if (file.getSize() > 3 * 1024 * 1024) {
            throw new ApplicationException("Dung lượng file không được quá 3MB");
        }
        String filename = file.getOriginalFilename();
        if (filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"))) {
            throw new ApplicationException("File import không đúng định dạng. Chỉ chấp nhận file .xlsx hoặc .xls");
        }

        List<ReturnReceiptDetailsDTO> results = new ArrayList<>();
        Map<Integer, List<String>> errorMap = new HashMap<>();

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            validateExcelTemplate(workbook);
            Sheet sheet = workbook.getSheetAt(0);
            Map<String, Integer> columnMap = getColumnIndexMap(sheet);
            validateRequiredColumns(columnMap);

            // === PRELOAD ALL DATA BEFORE LOOP ===
            Set<String> allTagReturns = new HashSet<>();
            Set<String> allNameCardPortals = new HashSet<>();

            for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                Row row = sheet.getRow(rowNum);
                if (isEmptyRow(row)) continue;

                String tag = getCellValueAsString(row.getCell(columnMap.get("ID THẺ*")));
                if (Strings.isNotBlank(tag)) allTagReturns.add(tag);

                String name = getCellValueAsString(row.getCell(columnMap.get("TÊN HÀNG HÓA TRÊN CARD PORTAL*")));
                if (Strings.isNotBlank(name)) allNameCardPortals.add(name.trim().toUpperCase());
            }

            ExcelReadCache excelCache = preloadForExcelRead(allTagReturns, allNameCardPortals);

            // === CHECK DUPLICATE IN FILE ===
            Map<String, List<RowInfo>> tagReturnsInFile = new HashMap<>();
            for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                Row row = sheet.getRow(rowNum);
                if (isEmptyRow(row)) continue;

                String tagReturn = getCellValueAsString(row.getCell(columnMap.get("ID THẺ*")));
                if (Strings.isNotBlank(tagReturn)) {
                    String commodityCode = null;
                    String nameCardPortal = getCellValueAsString(row.getCell(columnMap.get("TÊN HÀNG HÓA TRÊN CARD PORTAL*")));
                    if (Strings.isNotBlank(nameCardPortal)) {
                        RrCommodityTypeCategory cat = excelCache.commodityByNameCardPortal.get(nameCardPortal.trim().toUpperCase());
                        commodityCode = cat != null ? cat.getCode() : null;
                    } else {
                        RrDisposalUsageDetail detail = excelCache.disposalDetailMap.get(tagReturn);
                        commodityCode = detail != null ? detail.getCommodityCodeL2() : null;
                    }
                    tagReturnsInFile.computeIfAbsent(tagReturn, k -> new ArrayList<>())
                            .add(new RowInfo(rowNum, commodityCode));
                }
            }

            for (Map.Entry<String, List<RowInfo>> entry : tagReturnsInFile.entrySet()) {
                if (entry.getValue().size() > 1) {
                    boolean hasNullCode = entry.getValue().stream().anyMatch(r -> r.getCommodityCode() == null);
                    String resolvedCode = null;
                    boolean inconsistent = false;
                    for (RowInfo r : entry.getValue()) {
                        if (r.getCommodityCode() != null) {
                            if (resolvedCode == null) resolvedCode = r.getCommodityCode();
                            else if (!resolvedCode.equals(r.getCommodityCode())) {
                                inconsistent = true;
                                break;
                            }
                        }
                    }
                    boolean allSpecialCode = !hasNullCode && !inconsistent && resolvedCode != null && codeTiepQuy.contains(resolvedCode);
                    if (!allSpecialCode) {
                        String errorMsg = String.format("ID thẻ %s trùng lặp tại các dòng %s. Chỉ cho phép trùng id thẻ nếu là loại phôi TIẾP QUỸ.",
                                entry.getKey(), entry.getValue().stream().map(r -> String.valueOf(r.getIndex())).collect(Collectors.joining(", ")));
                        for (RowInfo r : entry.getValue()) {
                            errorMap.computeIfAbsent(r.getIndex(), k -> new ArrayList<>()).add(errorMsg);
                        }
                    }
                }
            }

            var warehouseLst = rrWarehouseRepository.findAllByDeletedAndStatus(GlobalConstant.NOT_DELETE,Status.IS_ACTIVE);
            Map<String,RrWarehouse> mappingWarehouseByCode = new HashMap();
            if (CollectionUtils.isNotEmpty(warehouseLst)) {
                mappingWarehouseByCode = warehouseLst.stream()
                        .filter(Objects::nonNull)
                        .filter(wh->Strings.isNotBlank(wh.getCode()))
                        .collect(Collectors.toMap(RrWarehouse::getCode,e->e,(e1,e2)->e1));
            }
            for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                Row row = sheet.getRow(rowNum);
                if (isEmptyRow(row)) continue;

                ReturnReceiptDetailsDTO dto = new ReturnReceiptDetailsDTO();
                dto.setIndex(rowNum);
                List<String> rowErrors = new ArrayList<>();

                String tagReturn = getCellValueAsString(row.getCell(columnMap.get("ID THẺ*")));
                dto.setTagReturn(tagReturn);
                if (Strings.isBlank(tagReturn)) rowErrors.add("ID thẻ là trường bắt buộc");

                String wareHouseCode = getCellValueAsString(row.getCell(columnMap.get("MÃ KHO*")));
                if (Strings.isBlank(wareHouseCode)) {
                    rowErrors.add("Mã kho là trường bắt buộc");
                } else {
                    if (Objects.nonNull(mappingWarehouseByCode.get(wareHouseCode))) {
                        dto.setWareHouseId(mappingWarehouseByCode.get(wareHouseCode).getWarehouseId());
                        dto.setGlCode(mappingWarehouseByCode.get(wareHouseCode).getGLCode());
                    }
                }

                String receivingGlCode = getCellValueAsString(row.getCell(columnMap.get("ĐƠN VỊ NHẬN CHI PHÍ*")));
                dto.setReceivingGLCode(receivingGlCode);
                if (Strings.isBlank(receivingGlCode)) rowErrors.add("Đơn vị nhận chi phí là trường bắt buộc");

                String reason = getCellValueAsString(row.getCell(columnMap.get("LÍ DO*")));
                dto.setReason(reason);
                if (Strings.isBlank(reason)) {
                    rowErrors.add("Lý do là trường bắt buộc");
                } else if (reason.length() > 195) {
                    rowErrors.add("Lý do không được quá 195 ký tự");
                }

                String nameCardPortal = getCellValueAsString(row.getCell(columnMap.get("TÊN HÀNG HÓA TRÊN CARD PORTAL*")));
                dto.setNameCardPortal(nameCardPortal);

                String printLocationInput = getCellValueAsString(row.getCell(columnMap.get("NƠI IN*")));
                dto.setPrintLocationInput(printLocationInput);
                String printLocation = Strings.isNotBlank(printLocationInput) ? mapPrintLocation(printLocationInput.trim()) : null;
                dto.setPrintLocation(printLocation);
                if (Strings.isNotBlank(printLocationInput) && printLocation == null) {
                    rowErrors.add("Nơi in không hợp lệ: " + printLocationInput);
                }

                String commodityCode = null;
                if (Strings.isNotBlank(nameCardPortal)) {
                    RrCommodityTypeCategory cat = excelCache.commodityByNameCardPortal.get(nameCardPortal.trim().toUpperCase());
                    commodityCode = cat != null ? cat.getCode() : null;
                    if (commodityCode == null) rowErrors.add("Không tìm thấy hàng hóa với tên: " + nameCardPortal);
                } else if (Strings.isNotBlank(tagReturn)) {
                    RrDisposalUsageDetail detail = excelCache.disposalDetailMap.get(tagReturn);
                    commodityCode = detail != null ? detail.getCommodityCodeL2() : null;
                }
                dto.setCommodityCode(commodityCode);

                if (!rowErrors.isEmpty()) {
                    errorMap.computeIfAbsent(rowNum, k -> new ArrayList<>()).addAll(rowErrors);
                }
                results.add(dto);
            }

            if (!errorMap.isEmpty()) {
                byte[] errorFile = createErrorExcelFile(results, errorMap);
                throw new ApplicationException("Lỗi trong file Excel. Không lưu bản ghi nào.", errorFile);
            }

            return results;
        } catch (IOException e) {
            throw new ApplicationException("Đã có lỗi xảy ra khi đọc file: " + e.getMessage());
        }
    }


    @Getter
    private static class ExcelReadCache {
        Map<String, RrDisposalUsageDetail> disposalDetailMap = new HashMap<>();
        Map<String, RrCommodityTypeCategory> commodityByNameCardPortal = new HashMap<>();
    }

    private ExcelReadCache preloadForExcelRead(Set<String> tagReturns, Set<String> nameCardPortals) {
        ExcelReadCache cache = new ExcelReadCache();

        // 1. Disposal Detail
        cache.disposalDetailMap = batchLoadDisposalUsageDetails(tagReturns);

        // 2. nameCardPortal
        if (!nameCardPortals.isEmpty()) {
            Map<String, RrCommodityTypeCategory> map = new HashMap<>();
            List<String> portalList = new ArrayList<>(nameCardPortals);

            var listPortalPartition = ListUtils.partition(portalList, 2000);
            var cats = listPortalPartition.stream()
                    .flatMap(portal ->
                            rrCommodityTypeCategoryRepository.findByNameCardPortalInIgnoreCase(portal).stream())
                    .toList();

            cats.forEach(c -> map.put(c.getNameCardPortal().trim().toUpperCase(), c));

            cache.commodityByNameCardPortal = map;
        }

        return cache;
    }

    private byte[] createErrorExcelFile(List<ReturnReceiptDetailsDTO> dtoList, Map<Integer, List<String>> errorMap) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Sheet1");
            CellStyle redFontStyle = workbook.createCellStyle();
            Font redFont = workbook.createFont();
            redFont.setColor(IndexedColors.RED.getIndex());
            redFontStyle.setFont(redFont);

            // Tạo header
            List<String> headers = Arrays.asList(
                    "STT",
                    "TÊN HÀNG HÓA TRÊN CARD PORTAL*",
                    "ID THẺ*",
                    "MÃ KHO*",
                    "ĐƠN VỊ NHẬN CHI PHÍ*",
                    "LÍ DO*",
                    "NƠI IN*",
                    "LỖI"
            );
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
            }

            // Ghi dữ liệu từ DTO list, sử dụng giá trị gốc
            int rowNum = 1;
            for (ReturnReceiptDetailsDTO dto : dtoList) {
                Row row = sheet.createRow(rowNum);
                row.createCell(0).setCellValue(rowNum);
                row.createCell(1).setCellValue(dto.getNameCardPortal() != null ? dto.getNameCardPortal() : "");
                row.createCell(2).setCellValue(dto.getTagReturn() != null ? dto.getTagReturn() : "");
                row.createCell(3).setCellValue(dto.getGlCode() != null ? dto.getGlCode() : "");
                row.createCell(4).setCellValue(dto.getReceivingGLCode() != null ? dto.getReceivingGLCode() : "");
                row.createCell(5).setCellValue(dto.getReason() != null ? dto.getReason() : "");
                row.createCell(6).setCellValue(dto.getPrintLocationInput() != null ? dto.getPrintLocationInput() : "");
                // Cột lỗi
                List<String> errors = errorMap.get((Objects.nonNull(dto.getIndex()) && (dto.getIndex() == rowNum)) ?
                        dto.getIndex() : rowNum);
                Cell cell7 = row.createCell(7);
                cell7.setCellValue(errors != null ? String.join("; ", errors) : "");
                if (errors != null && !errors.isEmpty()) {
                    cell7.setCellStyle(redFontStyle);
                }
                rowNum++;
            }

            // Auto-size columns
            for (int i = 0; i < headers.size(); i++) {
                sheet.autoSizeColumn(i);
            }
            sheet.setColumnWidth(6,100 * 256);

            // Ghi workbook vào byte array
            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                workbook.write(baos);
                return baos.toByteArray();
            }
        } catch (IOException e) {
            throw new ApplicationException("Không thể tạo file lỗi: " + e.getMessage());
        }
    }
    private String mapPrintLocation(String input) {
        switch (input.toUpperCase()) {
            case "IN HO":
                return "CM019.001";
            case "IN OUTSOURCE":
                return "CM019.002";
//            case "IN SMARTBANK":
//                return "CM019.003";
            default:
                return null; // Giá trị không hợp lệ
        }
    }
    //huydq - SSV - 12/05 - end
    private void enrichDTOsWithContractAndAssignment(List<ReturnReceiptDetailsDTO> dtoList) {
        for (ReturnReceiptDetailsDTO dto : dtoList) {
            try {
                // Lấy commodityTypeCategoryId từ nameCardPortal
                RrCommodityTypeCategory category = rrCommodityTypeCategoryRepository.findByNameCardPortal(dto.getNameCardPortal());
                if (category == null) {
                    throw new ApplicationException("Không tìm thấy hàng hóa với tên: " + dto.getNameCardPortal());
                }

                // Lấy warehouseId từ glCode
                Integer warehouseId = rrWarehouseRepository.findWarehouseIdByGlCode(dto.getGlCode());
                if (warehouseId == null) {
                    throw new ApplicationException("Không tìm thấy mã đơn vị tái nhập: " + dto.getGlCode());
                }

                // Tìm các bản ghi xuất kho theo mã hàng hóa và warehouseId
                List<ContractOrderDTO> contractOrders = rrDisposalUsageDetailRepository
                        .findContractOrdersByCommodityCodeAndWarehouse(category.getCode(), warehouseId);

                if (contractOrders.isEmpty()) {
                    throw new ApplicationException("Không tìm thấy thông tin xuất kho cho hàng hóa: " +
                            dto.getNameCardPortal() + " tại đơn vị: " + dto.getGlCode());
                }

                // Lấy thông tin từ bản ghi đầu tiên (có thể thêm tiêu chí sắp xếp nếu cần)
                ContractOrderDTO contractOrder = contractOrders.getFirst();

                // Thiết lập orderId là trường quan trọng nhất
                dto.setOrderId(contractOrder.getOrderId());
                // Lưu contractNo chỉ để hiển thị
                dto.setContractNo(contractOrder.getContractNo());

                // Lấy thông tin chi tiết xuất kho theo orderId
                Optional<RrDisposalUsageDetail> disposalDetail = rrDisposalUsageDetailRepository
                        .findById(contractOrder.getOrderId());

                if (disposalDetail.isPresent()) {
                    // Kiểm tra số lượng tái nhập
                    if (dto.getQuantityReturn() > disposalDetail.get().getTotalUsedQuantity()) {
                        throw new ApplicationException("Số lượng tái nhập (" + dto.getQuantityReturn() +
                                ") vượt quá số lượng đã xuất (" + disposalDetail.get().getTotalUsedQuantity() +
                                ") cho hàng hóa: " + dto.getNameCardPortal());
                    }

                    // Thêm thông tin số lượng đã xuất và đơn giá vào DTO
                    dto.setQuantityExport(disposalDetail.get().getTotalUsedQuantity());
                    dto.setPrice(disposalDetail.get().getTotalAmount());
                } else {
                    throw new ApplicationException("Không tìm thấy chi tiết xuất kho với ID: " + contractOrder.getOrderId());
                }

            } catch (Exception e) {
                throw new ApplicationException("Lỗi khi xử lý dữ liệu cho hàng hóa " + dto.getNameCardPortal() + ": " + e.getMessage());
            }
        }
    }
    private Map<String, Integer> getColumnIndexMap(Sheet sheet) {
        Map<String, Integer> columnMap = new HashMap<>();
        Row headerRow = sheet.getRow(0);

        if (headerRow == null) {
            throw new ApplicationException("File không có dòng header");
        }

        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            if (cell != null) {
                String headerName = cell.getStringCellValue().trim();
                columnMap.put(headerName, i);
            }
        }

        return columnMap;
    }
    //huydq - SSV - 12/05 - begin
    private void validateRequiredColumns(Map<String, Integer> columnMap) {
        List<String> requiredColumns = Arrays.asList(
                "ID THẺ*",
                "MÃ KHO*",
                "ĐƠN VỊ NHẬN CHI PHÍ*",
                "LÍ DO*"
        );
        List<String> missingColumns = new ArrayList<>();

        for (String column : requiredColumns) {
            if (!columnMap.containsKey(column)) {
                missingColumns.add(column);
            }
        }

        if (!missingColumns.isEmpty()) {
            throw new ApplicationException("File thiếu các cột bắt buộc: " + String.join(", ", missingColumns));
        }
    }
    private void validateExcelTemplate(Workbook workbook) {
        Sheet sheet = workbook.getSheetAt(0);
        Row headerRow = sheet.getRow(0);

        if (headerRow == null) {
            throw new ApplicationException("File import không có tiêu đề cột");
        }

        List<String> expectedHeaders = Arrays.asList(
                "STT",
                "TÊN HÀNG HÓA TRÊN CARD PORTAL*",
                "ID THẺ*",
                "MÃ KHO*",
                "ĐƠN VỊ NHẬN CHI PHÍ*",
                "LÍ DO*",
                "NƠI IN*"
        );

        List<String> actualHeaders = new ArrayList<>();
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            if (cell != null) {
                actualHeaders.add(cell.getStringCellValue().trim());
            }
        }

        List<String> missingHeaders = new ArrayList<>();
        for (String header : expectedHeaders) {
            if (!actualHeaders.contains(header)) {
                missingHeaders.add(header);
            }
        }

        if (!missingHeaders.isEmpty()) {
            throw new ApplicationException("File import không đúng định dạng. Thiếu các cột: " + String.join(", ", missingHeaders));
        }
    }
    //huydq - SSV - 12/05 - end

    private boolean isEmptyRow(Row row) {
        if (row == null) return true;

        for (int i = 0; i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }

        return true;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return null;

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toString();
                } else {
                    // Xử lý số nguyên và số thực
                    double numericValue = cell.getNumericCellValue();
                    if (numericValue == Math.floor(numericValue)) {
                        return String.valueOf((long) numericValue);
                    } else {
                        return String.valueOf(numericValue);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    try {
                        return String.valueOf(cell.getNumericCellValue());
                    } catch (Exception ex) {
                        return null;
                    }
                }
            default:
                return null;
        }
    }
    //huydq - SSV - 22/04 - begin
    //BUG-C0425-0242
    @Override
    public Page<ReturnReceiptDetailsDTO> getReturnReceiptDetails(ReturnReceiptDetailSearchRequest searchRequest, Pageable pageable) {
        log.info("Getting return receipt details for receipt ID: {}", searchRequest.getReturnReceiptId());
        Optional<RrReturnReceipt> returnReceipt = rrReturnReceiptRepository.
                findByIdAndDeleted(searchRequest.getReturnReceiptId(),0);
        if(returnReceipt.isEmpty()){
            throw new ApplicationException("Không tìm thấy phiếu tái nhập");
        }
        return rrReturnReceiptDetailRepository.findDetailsByReturnReceiptId(
                searchRequest.getReturnReceiptId(),
                searchRequest.getSearchText(),
                pageable
        );
    }
    //huydq - SSV - 22/04 - end
    //huydq - SSV - 24/04 -begin
    @Override
    @Transactional
    public void deleteReturnReceiptDetail(Integer detailId) {
        log.info("Deleting return receipt detail with ID: {}", detailId);
        if (detailId == null) {
            throw new ApplicationException("detailId không được để trống");
        }

        Optional<RrReturnReceiptDetail> detail = rrReturnReceiptDetailRepository.findById(detailId);
        if (detail.isEmpty()) {
            throw new ApplicationException("Không tìm thấy chi tiết phiếu tái nhập với ID: " + detailId);
        }
        else{
            RrReturnReceipt returnReceipt = rrReturnReceiptRepository.findByIdAndDeleted(
                    detail.get().getReturnReceiptID(),0).orElseThrow(()
                    -> new ApplicationException("Không tìm thấy phiếu tái nhập"));
            List<Integer> allowedStatuses = Arrays.asList(1, 3, 5, 7, 11);
            if (!allowedStatuses.contains(returnReceipt.getStatus())) {
                throw new ApplicationException("Trạng thái phiếu tái nhập không được phép xóa chi tiết");
            }
            int updated = rrReturnReceiptDetailRepository.updateDetailDeleted(detailId, 1);

            if (updated > 0) {
                log.info("Successfully deleted return receipt detail with ID: {}", detailId);
            } else {
                log.warn("Failed to delete return receipt detail with ID: {}", detailId);
                throw new ApplicationException("Không thể xóa chi tiết phiếu tái nhập");
            }
        }
    }
    @Override
    @Transactional
    public void deleteAllReturnReceiptDetails(Integer returnReceiptId) {
        log.info("Deleting all details for return receipt ID: {}", returnReceiptId);
        if (returnReceiptId == null) {
            throw new ApplicationException("returnReceiptId không được để trống");
        }
        RrReturnReceipt returnReceipt = rrReturnReceiptRepository.findByIdAndDeleted(
                returnReceiptId,0).orElseThrow(()
                -> new ApplicationException("Không tìm thấy phiếu tái nhập"));
        List<Integer> allowedStatuses = Arrays.asList(1, 3, 5, 7, 11);
        if (!allowedStatuses.contains(returnReceipt.getStatus())) {
            throw new ApplicationException("Trạng thái phiếu tái nhập không được phép xóa chi tiết");
        }
        int updated = rrReturnReceiptDetailRepository.updateAllDetailsDeletedByReceiptId(returnReceiptId, 1);

        log.info("Successfully deleted {} details for return receipt ID: {}", updated, returnReceiptId);
    }
    //huydq - SSV - 24/04 - end

    //huydq - SSV - 28/05 - begin
    @Override
    public Map<String, Object> checkTagExist(String tagId) {
        Map<String, Object> result = new HashMap<>();
        result.put("exists", false);
        result.put("inInventory", false);

        // Kiểm tra tất cả các bản ghi trong wh_disposal_usage_details với tagId
        Pageable pageable = PageRequest.of(0, 1);
        List<RrDisposalUsageDetail> rrDisposalUsageDetails = rrDisposalUsageDetailRepository.findByTagReturn(tagId, pageable);
        // Nếu tìm thấy bản ghi trong disposal usage details
        if (!rrDisposalUsageDetails.isEmpty()) {
            // Lọc các bản ghi có đơn hàng với trạng thái 12
            List<RrDisposalUsageDetail> validDetails = new ArrayList<>();
            for (RrDisposalUsageDetail detail : rrDisposalUsageDetails) {
                Optional<RrDisposalUsageOrder> rrDisposalUsageOrder = rrDisposalUsageOrderRepository
                        .findByCodeAndStatusAndDeleted(detail.getCode(), 12, 0);
                if (rrDisposalUsageOrder.isPresent()) {
                    validDetails.add(detail);
                }
            }

            // Kiểm tra số lượng bản ghi hợp lệ
            if (validDetails.size() > 1) {
                throw new ApplicationException("Tồn tại nhiều hơn một bản ghi với ID thẻ " + tagId + " trong đơn hàng trạng thái 12");
            } else if (validDetails.size() == 1) {
                // Xử lý bản ghi hợp lệ duy nhất
                RrDisposalUsageDetail rrDisposalUsageDetail = validDetails.get(0);
                result.put("exists", true);

                // Lấy GlCode từ CostReceivingUnitCode
                String costReceivingUnitCode = rrDisposalUsageDetail.getCostReceivingUnitCode();
                if (costReceivingUnitCode != null) {
                    // Kiểm tra CostReceivingUnitCode có hợp lệ trong rr_warehouse không
                    Integer warehouseId = rrWarehouseRepository.findWarehouseIdByGlCode(costReceivingUnitCode);
                    if (warehouseId != null) {
                        result.put("glCode", costReceivingUnitCode);
                    } else {
                        throw new ApplicationException("CostReceivingUnitCode '" + costReceivingUnitCode + "' không hợp lệ trong kho");
                    }
                } else {
                    throw new ApplicationException("Đơn vị nhận chi phí không tồn tại cho ID thẻ " + tagId);
                }

                // Lấy thông tin commodity type category
                Optional<RrCommodityTypeCategory> commodityTypeCategory = rrCommodityTypeCategoryRepository
                        .findById(Math.toIntExact(rrDisposalUsageDetail.getCommodityTypeCategoryID()));

                if (commodityTypeCategory.isPresent()) {
                    result.put("commodityTypeCategoryId", commodityTypeCategory.get().getId());
                    result.put("nameCardPortal", commodityTypeCategory.get().getNameCardPortal());
                    result.put("commodityCode", rrDisposalUsageDetail.getCommodityCodeL2());
                    result.put("commodityName", commodityTypeCategory.get().getName());
                }

                // Thêm các thông tin giá
                result.put("unitPrice", (rrDisposalUsageDetail.getUnitPrice() != null
                        ? rrDisposalUsageDetail.getUnitPrice() : BigDecimal.ZERO));
                result.put("UnitPublication", (rrDisposalUsageDetail.getTotalUnitPricePublication() != null
                        ? rrDisposalUsageDetail.getTotalUnitPricePublication() : BigDecimal.ZERO));
                result.put("PersonalizedPrice", (rrDisposalUsageDetail.getPersonalizedPrice() != null
                        ? new BigDecimal(rrDisposalUsageDetail.getPersonalizedPrice()) : BigDecimal.ZERO));
                result.put("price", (rrDisposalUsageDetail.getTotalAmount() != null
                        ? rrDisposalUsageDetail.getTotalAmount() : BigDecimal.ZERO));
                result.put("printLocation", (rrDisposalUsageDetail.getPrintLocation() != null
                        ? rrDisposalUsageDetail.getPrintLocation() : ""));

                return result;
            }
        }

        // Nếu không tìm thấy trong disposal, kiểm tra trong inventorytag
        List<RrInventoryTag> inventoryTag = rrInventoryTagRepository.findByTagAndStatusAndDeleted(tagId, "1", 0);
        if (!inventoryTag.isEmpty()) {
            // Nếu tìm thấy trong inventorytag
            result.put("inInventory", true);
            throw new ApplicationException("ID thẻ " + tagId + " chưa từng xuất");
        }

        return result;
    }
    //huydq - SSV - 28/05 - end

    @Override
    public CommodityInfoDTO getCommodityInfoByName(String nameCardPortal) {
        RrCommodityTypeCategory commodityTypeCategory = rrCommodityTypeCategoryRepository.findByNameCardPortal(nameCardPortal);
        if (commodityTypeCategory == null) {
            throw new ApplicationException("Không tìm thấy loại hàng hóa với tên: " + nameCardPortal);
        }

        return new CommodityInfoDTO(
                commodityTypeCategory.getCode(),
                commodityTypeCategory.getName(),
                commodityTypeCategory.getNameCardPortal()
        );
    }


    @Override
    public List<ContractOrderDTO> findContractNosByNameCardPortal(
            String nameCardPortal,
            Integer warehouseId) {

        RrCommodityTypeCategory commodityTypeCategory = rrCommodityTypeCategoryRepository.findByNameCardPortal(nameCardPortal);
        if (commodityTypeCategory == null) {
            throw new ApplicationException("Không tìm thấy loại hàng hóa với tên: " + nameCardPortal);
        }

        return rrDisposalUsageDetailRepository.findContractOrdersByCommodityCodeAndWarehouse(
                commodityTypeCategory.getCode(),
                warehouseId);
    }

    @Override
    public Map<String, Object> getExportInfo(Integer orderId) {
        Map<String, Object> result = new HashMap<>();

        // Tìm kiếm theo orderId
        Optional<RrDisposalUsageDetail> rrDisposalUsageDetail = rrDisposalUsageDetailRepository
                .findByIdAndDeleted(orderId,0);

        if (rrDisposalUsageDetail.isEmpty()) {
            throw new ApplicationException("Không tìm thấy chi tiết xuất với ID: " + orderId);
        }

        // Lấy thông tin số lượng đã xuất
        result.put("exportQuantity", rrDisposalUsageDetail.get().getTotalUsedQuantity());

        // Lấy thông tin đơn giá
        result.put("totalAmount", rrDisposalUsageDetail.get().getTotalAmount());

        // Thêm thông tin hợp đồng
        result.put("contractNo", rrDisposalUsageDetail.get().getContractNo());

        return result;
    }
    //BUG-C0425-0242
    //huydq - SSV - 24/04 - BEGIN
    @Override
    public byte[] exportToExcelForAccountingRequest(AccountingRequest request) {
        Integer returnReceiptId = request.getReturnReceiptId();
        try {
            log.info("Bắt đầu xuất phiếu tái nhập ra Excel cho returnReceiptId: {}", returnReceiptId);

            // Kiểm tra tồn tại của phiếu tái nhập
            RrReturnReceipt receipt = rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId,0)
                    .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu tái nhập với ID: " + returnReceiptId));

            // Tính tổng tiền: sum(quantityReturn * price)
            BigDecimal totalNumber = rrReturnReceiptDetailRepository.calculateTotalAmount(returnReceiptId);
            if (totalNumber == null) {
                totalNumber = BigDecimal.ZERO;
            }

            // Chuyển số tiền thành chữ
            String totalInWords = convertNumberToWords(totalNumber);

            // Lấy ngày hiện tại cho placeholders
            LocalDateTime now = LocalDateTime.now();
            String day = String.valueOf(now.getDayOfMonth());
            String month = String.valueOf(now.getMonthValue());
            String year = String.valueOf(now.getYear());

            String monthContent = month + "/" + year;


            // Tạo placeholder map
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("{total}", totalInWords);
            placeholders.put("{day}", day);
            placeholders.put("{month}", month);
            placeholders.put("{year}", year);
            placeholders.put("{code}", receipt.getCode());
            placeholders.put("{monthContent}", monthContent);


            // Thêm thông tin người ký - ưu tiên từ DB
            String proposer = (receipt.getProposerName() != null && !receipt.getProposerName().isEmpty()) 
                ? receipt.getProposerName() 
                : (request.getProposerName() != null ? request.getProposerName() : "");
            String unitHead = (receipt.getUnitHeadName() != null && !receipt.getUnitHeadName().isEmpty()) 
                ? receipt.getUnitHeadName() 
                : (request.getUnitHeadName() != null ? request.getUnitHeadName() : "");
            String director = (receipt.getDirectorName() != null && !receipt.getDirectorName().isEmpty()) 
                ? receipt.getDirectorName() 
                : (request.getDirectorName() != null ? request.getDirectorName() : "");
            
            placeholders.put("{proposer}", proposer);
            placeholders.put("{unitHead}", unitHead);
            placeholders.put("{director}", director);
            placeholders.put("{currentUserName}", getCurrentUserFullName());

            // Debug thông tin
            log.info("Placeholders: {}", placeholders);

            //  Excel tối ưu cho PDF
            byte[] excelForPdf = generateExcelFromTemplate(placeholders, totalNumber, true);

            //  Convert PDF
            byte[] pdfBytes;
            try (ByteArrayInputStream in = new ByteArrayInputStream(excelForPdf)) {
                pdfBytes = xlsx2PdfService.convert(in);
            }

            //  Save PDF
            saveFilePdf("De_Nghi_Hach_Toan_Tai_Nhap_" + receipt.getCode() + ".pdf", receipt.getCode(), returnReceiptId, pdfBytes);

            //  Excel để lưu
            byte[] excelForSave = generateExcelFromTemplate(placeholders, totalNumber, false);



            saveExcelFile("De_Nghi_Hach_Toan_Tai_Nhap_" + receipt.getCode() + ".xlsx", receipt.getCode(), returnReceiptId, excelForSave);

            log.info("Hoàn thành xuất Excel + PDF: {}", returnReceiptId);

            return excelForSave;

        } catch (Exception e) {
            log.error("Lỗi khi xuất phiếu tái nhập ra Excel", e);
            throw new ApplicationException("Lỗi khi xuất phiếu tái nhập ra Excel: " + e.getMessage());
        }
    }
    //huydq - SSV - 24/04 - END
    private byte[] generateExcelFromTemplate(Map<String, String> placeholders, BigDecimal totalNumber,  boolean forPdf) throws IOException {
        ClassPathResource resource =
                new ClassPathResource("template/export/de_nghi_hach_toan_tai_nhap.xlsx");

        try (InputStream is = resource.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {

            Font timesNewRomanFont = workbook.createFont();
            timesNewRomanFont.setFontName("Times New Roman");
            timesNewRomanFont.setFontHeightInPoints((short) 12);

            Font boldTimesNewRoman = workbook.createFont();
            boldTimesNewRoman.setFontName("Times New Roman");
            boldTimesNewRoman.setFontHeightInPoints((short) 12);
            boldTimesNewRoman.setBold(true);

            Sheet sheet = workbook.getSheetAt(0);

            replaceAllPlaceholders(sheet, placeholders);
            replaceTotalNumberPlaceholder(sheet, totalNumber, workbook);

            // Chỉ giữ 1 sheet
            while (workbook.getNumberOfSheets() > 1) {
                workbook.removeSheetAt(workbook.getNumberOfSheets() - 1);
            }

            if (forPdf) {
                optimizeForPdf(workbook, sheet);
            }


            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    private void optimizeForPdf(Workbook workbook, Sheet sheet) {
        int lastRow = -1;
        int lastCol = 0;


        for (int i = sheet.getLastRowNum(); i >= 0; i--) {
            Row row = sheet.getRow(i);
            if (row != null && !isRowEmpty(row)) {
                lastRow = i;
                break;
            }
        }
        if (lastRow < 0) lastRow = 0;


        for (Row row : sheet) {
            if (row == null) continue;
            for (Cell cell : row) {
                if (cell != null &&
                        cell.getCellType() != CellType.BLANK &&
                        !cell.toString().trim().isEmpty()) {

                    lastCol = Math.max(lastCol, cell.getColumnIndex() + 1);
                }
            }
        }
        if (lastCol <= 0) lastCol = 1;


        Row header = sheet.getRow(0);
        int maxCol = header != null ? header.getLastCellNum() : lastCol;

        for (int c = lastCol; c < maxCol; c++) {
            sheet.setColumnHidden(c, true);
            sheet.setColumnWidth(c, sheet.getDefaultColumnWidth() * 256);
        }

        for (int r = 0; r <= lastRow; r++) {
            Row row = sheet.getRow(r);
            if (row == null) continue;

            for (int c = lastCol; c < row.getLastCellNum(); c++) {
                Cell cell = row.getCell(c);
                if (cell != null) {
                    row.removeCell(cell);
                }
            }
        }


        // 4. Print area
        workbook.setPrintArea(0, 0, lastCol - 1, 0, lastRow);

        // 5. Page setup
        PrintSetup ps = sheet.getPrintSetup();
        ps.setPaperSize(PrintSetup.A4_PAPERSIZE);
        ps.setLandscape(false);
        ps.setFitWidth((short) 1);
        ps.setFitHeight((short) 1);

        sheet.setFitToPage(true);
        sheet.setAutobreaks(false);


        // 6. Reset row height
        for (int i = 0; i <= lastRow; i++) {
            Row row = sheet.getRow(i);
            if (row != null) row.setHeight((short) -1);
        }

        // 7. Margin
        sheet.setMargin(Sheet.TopMargin, 0.25);
        sheet.setMargin(Sheet.BottomMargin, 0.25);
        sheet.setMargin(Sheet.LeftMargin, 0.25);
        sheet.setMargin(Sheet.RightMargin, 0.25);
    }


    private boolean isRowEmpty(Row row) {
        for (Cell cell : row) {
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                if (!cell.toString().trim().isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    private void replaceTotalNumberPlaceholder(Sheet sheet, BigDecimal totalNumber, Workbook workbook) {
        Font boldTimesNewRoman = workbook.createFont();
        boldTimesNewRoman.setFontName("Times New Roman");
        boldTimesNewRoman.setFontHeightInPoints((short) 12);
        boldTimesNewRoman.setBold(false);

        if (totalNumber == null) totalNumber = BigDecimal.ZERO;

        for (Row row : sheet) {
            if (row == null) continue;
            for (Cell cell : row) {
                if (cell == null || cell.getCellType() != CellType.STRING) continue;

                String value = cell.getStringCellValue();
                if (value == null || !value.contains("{totalNumber}")) continue;

                cell.setCellValue("Đề nghị hạch toán số tiền: " + String.format("%,.0f", totalNumber) + " VNĐ");

                CellStyle style = createTotalStyle1(workbook, sheet);


                style.setFont(boldTimesNewRoman);
                style.setAlignment(HorizontalAlignment.LEFT);

                cell.setCellStyle(style);

                log.info("Replaced {totalNumber} with {}", totalNumber);
                return;
            }
        }
    }


    /**
     * Lấy full name của user hiện tại
     */
    private String getCurrentUserFullName() {
        try {
            String username = Utils.getUserName();
            if (userUtils != null) {
                AdmEmpDTO userInfo = userUtils.getUser(username);
                if (userInfo != null && Strings.isNotBlank(userInfo.getFullName())) {
                    return userInfo.getFullName();
                }
            }
            return username;
        } catch (Exception e) {
            log.warn("Không thể lấy thông tin user hiện tại: {}", e.getMessage());
            try {
                return Utils.getUserName();
            } catch (Exception ex) {
                return "";
            }
        }
    }
    private void replaceAllPlaceholders(Sheet sheet, Map<String, String> placeholders) {


        Workbook workbook = sheet.getWorkbook();
        Font timesNewRomanFont = workbook.createFont();
        timesNewRomanFont.setFontName("Times New Roman");
        timesNewRomanFont.setFontHeightInPoints((short) 12);

        for (int i = 0; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            for (int j = 0; j < row.getLastCellNum(); j++) {
                Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                if (cell == null) continue;

                if (cell.getCellType() == CellType.STRING) {
                    String cellValue = cell.getStringCellValue();
                    boolean valueChanged = false;

                    if (cellValue != null && cellValue.contains("{")) {
                        log.info("Found cell with placeholder: [{}] at row: {}, col: {}", cellValue, i, j);
                    }

                    for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                        String placeholder = entry.getKey();
                        String value = entry.getValue();

                        if (cellValue != null && cellValue.contains(placeholder)) {
                            cellValue = cellValue.replace(placeholder, value);
                            valueChanged = true;
                            log.info("Replaced placeholder {} with {} in cell at row: {}, col: {}",
                                    placeholder, value, i, j);
                        }
                    }

                    if (valueChanged) {
                        cell.setCellValue(cellValue);

                        CellStyle style = workbook.createCellStyle();
                        style.cloneStyleFrom(cell.getCellStyle());
                        style.setFont(timesNewRomanFont);   // ← font đã có sẵn
                        cell.setCellStyle(style);
                    }
                }
            }
        }

        findAndReplaceDatePlaceholders(sheet, placeholders);
    }

    private void findAndReplaceDatePlaceholders(Sheet sheet, Map<String, String> placeholders) {
        Pattern pattern = Pattern.compile("\\{(day|month|year)\\}");

        for (int i = 0; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            for (int j = 0; j < row.getLastCellNum(); j++) {
                Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                if (cell == null) continue;

                if (cell.getCellType() == CellType.STRING) {
                    String cellValue = cell.getStringCellValue();
                    if (cellValue == null) continue;

                    Matcher matcher = pattern.matcher(cellValue);
                    StringBuffer sb = new StringBuffer();
                    boolean found = false;

                    while (matcher.find()) {
                        found = true;
                        String placeholder = matcher.group(0);
                        String value = placeholders.get(placeholder);

                        if (value != null) {
                            matcher.appendReplacement(sb, value);
                            log.info("RegEx replaced {} with {} in cell at row: {}, col: {}",
                                    placeholder, value, i, j);
                        }
                    }

                    if (found) {
                        matcher.appendTail(sb);
                        cell.setCellValue(sb.toString());
                    }
                }
            }
        }

        for (int i = 0; i < 10; i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            for (int j = 0; j < row.getLastCellNum(); j++) {
                Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                if (cell == null) continue;

                if (cell.getCellType() == CellType.STRING) {
                    String cellValue = cell.getStringCellValue();
                    if (cellValue == null) continue;

                    if (cellValue.contains("Ngày") || cellValue.contains("ngày")) {
                        String newValue = cellValue
                                .replace("{day}", placeholders.get("{day}"))
                                .replace("{month}", placeholders.get("{month}"))
                                .replace("{year}", placeholders.get("{year}"));

                        if (!newValue.equals(cellValue)) {
                            cell.setCellValue(newValue);
                            log.info("Direct date replacement in cell at row: {}, col: {}, old: {}, new: {}",
                                    i, j, cellValue, newValue);
                        }
                    }
                }
            }
        }
    }


    private String convertNumberToWords(BigDecimal number) {
        if (number == null || number.compareTo(BigDecimal.ZERO) == 0) {
            return "Không đồng";
        }

        long num = number.setScale(0, RoundingMode.HALF_UP).longValue();

        // Mảng chứa tên các chữ số
        final String[] units = {
                "", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín", "mười",
                "mười một", "mười hai", "mười ba", "mười bốn", "mười lăm", "mười sáu", "mười bảy", "mười tám", "mười chín"
        };

//        final String[] tens = {
//                "", // 0
//                "", // 1
//                "hai mươi", // 2
//                "ba mươi", // 3
//                "bốn mươi", // 4
//                "năm mươi", // 5
//                "sáu mươi", // 6
//                "bảy mươi", // 7
//                "tám mươi", // 8
//                "chín mươi" // 9
//        };

        if (num == 0) {
            return "không đồng";
        }

        // Xử lý riêng cho số nhỏ hơn 20
        if (num < 20) {
            return units[(int) num] + " đồng";
        }

        // Convert to string for easier manipulation
        String numStr = String.valueOf(num);
        StringBuilder result = new StringBuilder();

        // Process each group of 3 digits from right to left
        int length = numStr.length();
        for (int i = 0; i < length; i += 3) {
            int startIndex = Math.max(0, length - i - 3);
            String chunk = numStr.substring(startIndex, length - i);
            int chunkValue = Integer.parseInt(chunk);

            if (chunkValue > 0) {
                // Process the chunk and add the appropriate scale (tỷ, triệu, nghìn)
                String chunkText = convertChunk(chunkValue);

                // Add scale based on position
                if (i == 0) {
                    result.insert(0, chunkText);
                } else if (i == 3) {
                    result.insert(0, chunkText + " nghìn ");
                } else if (i == 6) {
                    result.insert(0, chunkText + " triệu ");
                } else if (i == 9) {
                    result.insert(0, chunkText + " tỷ ");
                }
            }
        }

        // Capitalize first letter and add đồng
        String finalResult = result.toString().trim();
        if (!finalResult.isEmpty()) {
            finalResult = Character.toUpperCase(finalResult.charAt(0)) + finalResult.substring(1) + " đồng";
        }

        return finalResult;
    }

    private String convertChunk(int number) {
        if (number == 0) {
            return "";
        }

        StringBuilder result = new StringBuilder();

        // Hundreds
        int hundreds = number / 100;
        if (hundreds > 0) {
            switch (hundreds) {
                case 1: result.append("một trăm "); break;
                case 2: result.append("hai trăm "); break;
                case 3: result.append("ba trăm "); break;
                case 4: result.append("bốn trăm "); break;
                case 5: result.append("năm trăm "); break;
                case 6: result.append("sáu trăm "); break;
                case 7: result.append("bảy trăm "); break;
                case 8: result.append("tám trăm "); break;
                case 9: result.append("chín trăm "); break;
            }
        }

        // Get the tens and units digits
        int tensUnits = number % 100;

        // If tensUnits is 0 and we have hundreds
        if (tensUnits == 0 && hundreds > 0) {
            return result.toString().trim();
        }

        // If tensUnits is less than 10 and we have hundreds
        if (tensUnits < 10 && hundreds > 0) {
            result.append("lẻ ");
        }

        // Handle tens and units
        if (tensUnits < 20) {
            switch (tensUnits) {
                case 1: result.append("một"); break;
                case 2: result.append("hai"); break;
                case 3: result.append("ba"); break;
                case 4: result.append("bốn"); break;
                case 5: result.append("năm"); break;
                case 6: result.append("sáu"); break;
                case 7: result.append("bảy"); break;
                case 8: result.append("tám"); break;
                case 9: result.append("chín"); break;
                case 10: result.append("mười"); break;
                case 11: result.append("mười một"); break;
                case 12: result.append("mười hai"); break;
                case 13: result.append("mười ba"); break;
                case 14: result.append("mười bốn"); break;
                case 15: result.append("mười lăm"); break;
                case 16: result.append("mười sáu"); break;
                case 17: result.append("mười bảy"); break;
                case 18: result.append("mười tám"); break;
                case 19: result.append("mười chín"); break;
            }
        } else {
            int tens = tensUnits / 10;
            int units = tensUnits % 10;

            // Tens
            switch (tens) {
                case 2: result.append("hai mươi"); break;
                case 3: result.append("ba mươi"); break;
                case 4: result.append("bốn mươi"); break;
                case 5: result.append("năm mươi"); break;
                case 6: result.append("sáu mươi"); break;
                case 7: result.append("bảy mươi"); break;
                case 8: result.append("tám mươi"); break;
                case 9: result.append("chín mươi"); break;
            }

            // Units
            if (units > 0) {
                result.append(" ");
                switch (units) {
                    case 1: result.append("mốt"); break;
                    case 5: result.append("lăm"); break;
                    case 2: result.append("hai"); break;
                    case 3: result.append("ba"); break;
                    case 4: result.append("bốn"); break;
                    case 6: result.append("sáu"); break;
                    case 7: result.append("bảy"); break;
                    case 8: result.append("tám"); break;
                    case 9: result.append("chín"); break;
                }
            }
        }

        return result.toString();
    }
    //BUG-C0425-0242
    //huydq - SSV - 24/04 - BEGIN
    @Override
    public byte[] exportToExcelForReturnReport(Integer returnReceiptId) {
        try {
            log.info("Bắt đầu xuất báo cáo tái nhập ra Excel cho returnReceiptId: {}", returnReceiptId);

            RrReturnReceipt receipt = rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId,0)
                    .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu tái nhập với ID: " + returnReceiptId));

            List<ReturnReceiptReportDTO> reportData = rrReturnReceiptDetailRepository.getReturnQuantitiesByNameCardPortal(returnReceiptId);

            if (reportData.isEmpty()) {
                throw new ApplicationException("Không có dữ liệu để xuất báo cáo");
            }

            byte[] excelBytes = generateReportExcelFromTemplate(reportData);

            String fileName = "Bao_Cao_Tai_Nhap_" + receipt.getCode() + ".xlsx";

            saveExcelFile(fileName, receipt.getCode(), returnReceiptId, excelBytes);

            log.info("Hoàn thành xuất báo cáo tái nhập ra Excel cho returnReceiptId: {}", returnReceiptId);
            return excelBytes;

        } catch (Exception e) {
            log.error("Lỗi khi xuất báo cáo tái nhập ra Excel", e);
            throw new ApplicationException("Lỗi khi xuất báo cáo tái nhập ra Excel: " + e.getMessage());
        }
    }
    //huydq - SSV - 24/04 - END
    //huydq - SSV - 05/05 - fix bug cr - begin
    private byte[] generateReportExcelFromTemplate(List<ReturnReceiptReportDTO> reportData) throws IOException {
        ClassPathResource resource = new ClassPathResource("template/export/bao_cao_tai_nhap.xlsx");

        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            sheet.setColumnWidth(0, 1280); // Cột A (STT)
            sheet.setColumnWidth(1, 7680); // Cột B (TÊN HH)
            sheet.setColumnWidth(2, 2560); // Cột C (SỐ LƯỢNG)

            // Tạo CellStyle với viền cho các ô
            Font timesNewRomanFont = workbook.createFont();
            timesNewRomanFont.setFontName("Times New Roman");
            timesNewRomanFont.setFontHeightInPoints((short) 11);

            CellStyle borderedStyle = workbook.createCellStyle();
            borderedStyle.setFont(timesNewRomanFont);
            borderedStyle.setBorderTop(BorderStyle.THIN);
            borderedStyle.setBorderBottom(BorderStyle.THIN);
            borderedStyle.setBorderLeft(BorderStyle.THIN);
            borderedStyle.setBorderRight(BorderStyle.THIN);

            // Sắp xếp reportData theo nameCardPortal để báo cáo có thứ tự
            List<ReturnReceiptReportDTO> sortedData = new ArrayList<>(reportData);
            sortedData.sort(Comparator.comparing(ReturnReceiptReportDTO::getNameCardPortal, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));

            // Bắt đầu điền dữ liệu từ dòng 1 (dòng 0 là header)
            int startRow = 1;
            int dataIndex = 0;

            // Đếm số dòng hiện có trong template (bỏ qua header)
            int existingRows = sheet.getLastRowNum() - startRow + 1;
            if (existingRows < 0) existingRows = 0; // Nếu template chỉ có header

            // Điền dữ liệu từ reportData
            for (dataIndex = 0; dataIndex < sortedData.size(); dataIndex++) {
                ReturnReceiptReportDTO reportDTO = sortedData.get(dataIndex);
                int rowIndex = startRow + dataIndex;

                // Tạo dòng mới nếu cần
                Row row = sheet.getRow(rowIndex);
                if (row == null) {
                    row = sheet.createRow(rowIndex);
                    log.info("Tạo dòng mới tại rowIndex={}", rowIndex);
                }

                // Điền STT (cột A)
                Cell sttCell = row.createCell(0);
                sttCell.setCellValue(dataIndex + 1); // STT tăng dần từ 1
                sttCell.setCellStyle(borderedStyle); // Áp dụng viền

                // Điền TÊN HH (cột B)
                Cell nameCell = row.createCell(1);
                String nameCardPortal = reportDTO.getNameCardPortal() != null ? reportDTO.getNameCardPortal().trim() : "";
                nameCell.setCellValue(nameCardPortal);
                nameCell.setCellStyle(borderedStyle); // Áp dụng viền

                // Điền SỐ LƯỢNG (cột C)
                Cell quantityCell = row.createCell(2);
                Long quantity = reportDTO.getQuantity() != null ? reportDTO.getQuantity() : 0L;
                quantityCell.setCellValue(quantity);
                quantityCell.setCellStyle(borderedStyle); // Áp dụng viền

                log.info("Đã điền dữ liệu tại dòng {}: STT={}, TÊN HH={}, SỐ LƯỢNG={}",
                        rowIndex, dataIndex + 1, nameCardPortal, quantity);
            }

            // Xóa các dòng thừa trong template nếu có
            int rowsToKeep = sortedData.size();
            for (int i = startRow + rowsToKeep; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    sheet.removeRow(row);
                }
            }

            // Dịch chuyển các dòng để xóa khoảng trống nếu có
            if (startRow + rowsToKeep <= sheet.getLastRowNum()) {
                sheet.shiftRows(startRow + rowsToKeep, sheet.getLastRowNum(), -(sheet.getLastRowNum() - (startRow + rowsToKeep) + 1));
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }



    //huydq - SSV - 05/05 - fix bug cr - end
    //BUG-C0425-0242
    //huydq - SSV - 24/04 - BEGIN
    @Override
    public byte[] exportToExcelForWarehouseReport(Integer returnReceiptId) {
        try {
            log.info("Bắt đầu xuất báo cáo tái nhập theo đơn vị ra Excel cho returnReceiptId: {}", returnReceiptId);

            // Lấy thông tin tháng, năm hiện tại
            LocalDateTime now = LocalDateTime.now();
            String month = String.valueOf(now.getMonthValue());
            String year = String.valueOf(now.getYear());

            // Kiểm tra tồn tại của phiếu tái nhập
            RrReturnReceipt receipt = rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId,0)
                    .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu tái nhập với ID: " + returnReceiptId));

            // Người lập bảng
            String feeCreatorName = (receipt.getFeeCreatorName() != null && !receipt.getFeeCreatorName().isBlank()) ? receipt.getFeeCreatorName().trim() : "";

            // Phó phòng
            String deputyHead = (receipt.getDeputyName() != null && !receipt.getDeputyName().isBlank()) ? receipt.getDeputyName().trim() : "";

            // Lấy danh sách số lượng tái nhập theo đơn vị và sản phẩm
            List<WarehouseReturnReportDTO> detailData = rrReturnReceiptDetailRepository.getReturnQuantitiesByWarehouseAndProduct(returnReceiptId);

            // Lấy tổng theo đơn vị
            List<WarehouseReturnReportDTO> warehouseTotals = rrReturnReceiptDetailRepository.getReturnQuantitiesByWarehouse(returnReceiptId);

            // Lấy tổng theo sản phẩm
            List<WarehouseReturnReportDTO> productTotals = rrReturnReceiptDetailRepository.getReturnQuantitiesByProduct(returnReceiptId);

            // Lấy tổng số lượng
            WarehouseReturnReportDTO grandTotal = rrReturnReceiptDetailRepository.getTotalReturnQuantity(returnReceiptId);

            if (detailData.isEmpty()) {
                throw new ApplicationException("Không có dữ liệu để xuất báo cáo");
            }

            // Tạo file Excel từ template
            byte[] excelBytes = generateWarehouseReportExcel(detailData, warehouseTotals, productTotals, grandTotal, month, year,feeCreatorName,deputyHead);

            // Tạo tên file
            String fileName = "So_Luong_The_Tai_Nhap_Theo_Chi_Nhanh_" + receipt.getCode() + ".xlsx";

            // Lưu file
            saveExcelFile(fileName, receipt.getCode(), returnReceiptId, excelBytes);

            log.info("Hoàn thành xuất báo cáo tái nhập theo đơn vị ra Excel cho returnReceiptId: {}", returnReceiptId);
            return excelBytes;

        } catch (Exception e) {
            log.error("Lỗi khi xuất báo cáo tái nhập theo đơn vị ra Excel", e);
            throw new ApplicationException("Lỗi khi xuất báo cáo tái nhập theo đơn vị ra Excel: " + e.getMessage());
        }
    }
    //huydq - SSV - 24/04 - END
    private byte[] generateWarehouseReportExcel(List<WarehouseReturnReportDTO> detailData,
                                                List<WarehouseReturnReportDTO> warehouseTotals,
                                                List<WarehouseReturnReportDTO> productTotals,
                                                WarehouseReturnReportDTO grandTotal,
                                                String month, String year,String feeCreatorName ,String deputyHead
                                               ) throws IOException {
        // Tải template Excel
        ClassPathResource resource = new ClassPathResource("template/export/so_luong_the_tai_nhap_theo_chi_nhanh.xlsx");

        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {


            Sheet sheet = workbook.getSheetAt(0);

            // Cập nhật tiêu đề báo cáo
            updateReportTitle(sheet, month, year);

            Font timesNewRomanFont = workbook.createFont();
            timesNewRomanFont.setFontName("Times New Roman");
            timesNewRomanFont.setFontHeightInPoints((short) 11);
            CellStyle timesNewRomanStyle = workbook.createCellStyle();
            timesNewRomanStyle.setFont(timesNewRomanFont);


            Cell templateHeaderCell = sheet.getRow(2).getCell(0);
            templateHeaderCell.setCellStyle(timesNewRomanStyle);
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.cloneStyleFrom(templateHeaderCell.getCellStyle());


            Font headerFont = workbook.createFont();
            headerFont.setFontName("Times New Roman");
            headerFont.setBold(true);

            headerStyle.setFont(headerFont);


            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);


            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            CellStyle totalStyle = workbook.createCellStyle();
            Font totalFont = workbook.createFont();
            totalFont.setFontName("Times New Roman");
            totalFont.setBold(true);
            totalStyle.setFont(totalFont);
            totalStyle.setBorderTop(BorderStyle.THIN);
            totalStyle.setBorderBottom(BorderStyle.THIN);
            totalStyle.setBorderLeft(BorderStyle.THIN);
            totalStyle.setBorderRight(BorderStyle.THIN);

            CellStyle normalStyle = workbook.createCellStyle();
            normalStyle.setFont(timesNewRomanFont);
            normalStyle.setBorderTop(BorderStyle.THIN);
            normalStyle.setBorderBottom(BorderStyle.THIN);
            normalStyle.setBorderLeft(BorderStyle.THIN);
            normalStyle.setBorderRight(BorderStyle.THIN);

            // Lấy danh sách tất cả các nameCardPortal từ dữ liệu
            Set<String> uniqueProducts = new LinkedHashSet<>();
            for (WarehouseReturnReportDTO dto : detailData) {
                if (dto.getNameCardPortal() != null) {
                    uniqueProducts.add(dto.getNameCardPortal().trim());
                }
            }
            List<String> allProducts = new ArrayList<>(uniqueProducts);

            // Sắp xếp danh sách sản phẩm (nếu cần)
            Collections.sort(allProducts);

            log.info("Tìm thấy {} sản phẩm khác nhau: {}", allProducts.size(), allProducts);

            // Tạo header cho các cột sản phẩm
            Row headerRow = sheet.getRow(2); // Dòng header
            if (headerRow == null) {
                headerRow = sheet.createRow(2);
            }

            // Tạo các cột cố định đầu: STT, MÃ CN/PGD, CHI NHÁNH/PGD
            Cell cellSTTHeader = headerRow.createCell(0);
            cellSTTHeader.setCellValue("TT");
            cellSTTHeader.setCellStyle(headerStyle);

            Cell cellMaCNHeader = headerRow.createCell(1);
            cellMaCNHeader.setCellValue("MÃ CN/PGD");
            cellMaCNHeader.setCellStyle(headerStyle);

            Cell cellChiNhanhHeader = headerRow.createCell(2);
            cellChiNhanhHeader.setCellValue("CHI NHÁNH/PGD");
            cellChiNhanhHeader.setCellStyle(headerStyle);

            // Tạo các cột động theo danh sách sản phẩm
            Map<String, Integer> productColumnMap = new HashMap<>();
            for (int i = 0; i < allProducts.size(); i++) {
                String product = allProducts.get(i);
                int colIndex = i + 3; // Bắt đầu từ cột thứ 3 (sau STT, MÃ CN/PGD, CHI NHÁNH/PGD)
                Cell cell = headerRow.createCell(colIndex);
                cell.setCellValue(product.toUpperCase()); // Chuyển tên sản phẩm thành chữ hoa
                cell.setCellStyle(headerStyle);
                productColumnMap.put(product, colIndex);
                log.info("Tạo cột sản phẩm '{}' ở vị trí {}", product, colIndex);
            }

            // Tạo cột Tổng ở cuối
            int totalColIndex = allProducts.size() + 3;
            Cell cellTongHeader = headerRow.createCell(totalColIndex);
            cellTongHeader.setCellValue("TỔNG");
            cellTongHeader.setCellStyle(headerStyle);

            // Map dữ liệu đã nhóm theo receivingGLCode (đổi từ glCode)
            Map<String, Map<String, Long>> dataByReceivingGLCode = new HashMap<>();
            Map<String, String> warehouseNames = new HashMap<>();

            // Xử lý dữ liệu chi tiết (sửa dùng receivingGLCode)
            for (WarehouseReturnReportDTO dto : detailData) {
                log.info("Chi tiết bản ghi: ReceivingGLCode={}, WarehouseName={}, NameCardPortal={}, Quantity={}",
                        dto.getReceivingGLCode(),
                        dto.getWarehouseName(),
                        dto.getNameCardPortal(),
                        dto.getQuantity()
                );
                if (dto.getReceivingGLCode() == null || dto.getNameCardPortal() == null) continue;

                String receivingGLCode = dto.getReceivingGLCode();
                String nameCardPortal = dto.getNameCardPortal().trim();
                Long quantity = dto.getQuantity() != null ? dto.getQuantity() : 0L;

                // Lưu tên đơn vị
                if (dto.getWarehouseName() != null) {
                    warehouseNames.put(receivingGLCode, dto.getWarehouseName());
                }

                // Lưu số lượng theo đơn vị và sản phẩm
                if (!dataByReceivingGLCode.containsKey(receivingGLCode)) {
                    dataByReceivingGLCode.put(receivingGLCode, new HashMap<>());
                }

                Map<String, Long> productMap = dataByReceivingGLCode.get(receivingGLCode);
                productMap.put(nameCardPortal, productMap.getOrDefault(nameCardPortal, 0L) + quantity);
            }

            // Thêm dữ liệu vào Excel - bắt đầu từ dòng 3
            int currentRow = 3;

            for (Map.Entry<String, Map<String, Long>> entry : dataByReceivingGLCode.entrySet()) {
                String receivingGLCode = entry.getKey();
                Map<String, Long> productData = entry.getValue();
                String warehouseName = warehouseNames.getOrDefault(receivingGLCode, "");

                // Tạo dòng mới hoặc lấy dòng hiện có nếu có
                Row row = sheet.getRow(currentRow);
                if (row == null) {
                    row = sheet.createRow(currentRow);
                }
                currentRow++;

                // Cột STT (A)
                Cell cellSTT = row.createCell(0);
                cellSTT.setCellValue(currentRow - 3);  // STT bắt đầu từ 1
                cellSTT.setCellStyle(normalStyle);

                // Cột Mã CN/PGD (B) - sửa dùng receivingGLCode
                Cell cellMaCN = row.createCell(1);
                cellMaCN.setCellValue(receivingGLCode);
                cellMaCN.setCellStyle(normalStyle);

                // Cột Chi nhánh/PGD (C)
                Cell cellChiNhanh = row.createCell(2);
                cellChiNhanh.setCellValue(extractShortWarehouseName(warehouseName));
                cellChiNhanh.setCellStyle(normalStyle);

                // Thêm số lượng cho từng sản phẩm
                long totalForRow = 0;
                for (String product : allProducts) {
                    if (productColumnMap.containsKey(product)) {
                        int colIndex = productColumnMap.get(product);

                        Cell productCell = row.createCell(colIndex);
                        productCell.setCellStyle(normalStyle);
                        Long quantity = productData.getOrDefault(product, 0L);

                        if (quantity > 0) {
                            productCell.setCellValue(quantity);
                            totalForRow += quantity;
                        }
                        // Nếu quantity = 0, không set giá trị (để trống)
                    }
                }

                // Cột Tổng (cuối cùng)
                Cell totalCell = row.createCell(totalColIndex);
                totalCell.setCellStyle(normalStyle);
                if (totalForRow > 0) {
                    totalCell.setCellValue(totalForRow);
                }
            }

            // Thêm dòng tổng cộng (TỔNG)
            int totalRowIndex = currentRow;
            Row totalRow = sheet.getRow(totalRowIndex);
            if (totalRow == null) {
                totalRow = sheet.createRow(totalRowIndex);
            }

            // Cột "TỔNG" (A)
            Cell totalLabelCell = totalRow.createCell(0);
            totalLabelCell.setCellValue("TỔNG");
            totalLabelCell.setCellStyle(totalStyle);

            // Map lưu tổng theo sản phẩm
            Map<String, Long> productTotalMap = new HashMap<>();
            for (WarehouseReturnReportDTO dto : productTotals) {
                if (dto.getNameCardPortal() != null) {
                    String product = dto.getNameCardPortal().trim();
                    productTotalMap.put(product, dto.getQuantity() != null ? dto.getQuantity() : 0L);
                }
            }

            // Điền tổng theo sản phẩm
            long grandTotalSum = 0;
            for (String product : allProducts) {
                if (productColumnMap.containsKey(product)) {
                    int colIndex = productColumnMap.get(product);
                    Cell productTotalCell = totalRow.createCell(colIndex);
                    productTotalCell.setCellStyle(totalStyle);

                    Long quantity = productTotalMap.getOrDefault(product, 0L);
                    if (quantity > 0) {
                        productTotalCell.setCellValue(quantity);
                        grandTotalSum += quantity;
                    }
                    // Nếu quantity = 0, không set giá trị (để trống)
                }
            }

            // Cột tổng chung
            Cell grandTotalCell = totalRow.createCell(totalColIndex);
            grandTotalCell.setCellStyle(totalStyle);
            if (grandTotalSum > 0) {
                grandTotalCell.setCellValue(grandTotalSum);
            }

            for (int i = 1; i < 3; i++) {
                Cell cell = totalRow.createCell(i);
                cell.setCellStyle(totalStyle);
            }

            for (int i = 0; i <= totalColIndex; i++) {
                sheet.autoSizeColumn(i);
            }
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("{month}", month);
            placeholders.put("{year}", year);


            placeholders.put("{feeCreatorName}", feeCreatorName.trim());
            placeholders.put("{deputyHead}", deputyHead.trim());


            replaceAllPlaceholders(sheet, placeholders);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
    private void updateReportTitle(Sheet sheet, String month, String year) {
        // Tìm dòng tiêu đề và cập nhật thông tin tháng, năm
        for (int i = 0; i < 5; i++) {
            Row row = sheet.getRow(i);
            if (row != null) {
                for (int j = 0; j < row.getLastCellNum(); j++) {
                    Cell cell = row.getCell(j);
                    if (cell != null && cell.getCellType() == CellType.STRING) {
                        String value = cell.getStringCellValue();
                        if (value.contains("TỔNG HỢP SỐ LIỆU THẺ TÁI NHẬP KHO THÁNG")) {
                            String newTitle = "TỔNG HỢP SỐ LIỆU THẺ TÁI NHẬP KHO THÁNG " + month + " NĂM " + year;
                            cell.setCellValue(newTitle);
                            return;
                        }
                        if (value.contains("TỔNG HỢP SỐ LIỆU HOÀN PHÍ THẺ TÁI NHẬP KHO THÁNG")) {
                            String newTitle = "TỔNG HỢP SỐ LIỆU HOÀN PHÍ THẺ TÁI NHẬP KHO THÁNG " + month + " NĂM " + year;
                            cell.setCellValue(newTitle);
                            return;
                        }
                    }
                }
            }
        }
    }
    //BUG-C0425-0242
//huydq - SSV - 05/05 - fix bug cr - begin
    @Override
    public byte[] exportToExcelForFeeReport(FeeReportRequest request) {
        Integer returnReceiptId = request.getReturnReceiptId();
        try {
            log.info("Bắt đầu xuất báo cáo hoàn phí tái nhập ra Excel cho returnReceiptId: {}", returnReceiptId);

            LocalDateTime now = LocalDateTime.now();
            String month = String.valueOf(now.getMonthValue());
            String year = String.valueOf(now.getYear());

            RrReturnReceipt receipt = rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0)
                    .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu tái nhập với ID: " + returnReceiptId));

            List<WarehouseReturnReportDTO> detailData = rrReturnReceiptDetailRepository.getReturnTotalAmountWithDepartmentAndFeeCode(returnReceiptId);

            for (WarehouseReturnReportDTO dto : detailData) {
                log.info("Dữ liệu đầu vào: glCode={}, receivingGLCode={}, warehouseName={}, nameCardPortal={}, totalAmount={}",
                        dto.getGlCode(), dto.getReceivingGLCode(), dto.getWarehouseName(), dto.getNameCardPortal(), dto.getTotalAmount());
                if (dto.getDepartment() != null) {
                    RrCommon departmentCommon = rrCommonRepository.findByCommonTypeAndCommonCode("DEPARTMENT", dto.getDepartment());
                    if (departmentCommon != null) {
                        dto.setDepartmentName(departmentCommon.getCommonName());
                    }
                }
            }

            List<WarehouseReturnReportDTO> warehouseTotals = rrReturnReceiptDetailRepository.getReturnTotalAmountByWarehouse(returnReceiptId);
            List<WarehouseReturnReportDTO> productTotals = rrReturnReceiptDetailRepository.getReturnTotalAmountByProduct(returnReceiptId);
            List<WarehouseReturnReportDTO> productQuantities = rrReturnReceiptDetailRepository.getReturnQuantitiesByProduct(returnReceiptId);
            WarehouseReturnReportDTO grandTotal = rrReturnReceiptDetailRepository.getReturnTotalAmount(returnReceiptId);

            if (detailData.isEmpty()) {
                throw new ApplicationException("Không có dữ liệu để xuất báo cáo");
            }

            // Lấy thông tin người ký - ưu tiên từ DB, nếu không có thì lấy từ request
            String creatorName = (receipt.getFeeCreatorName() != null && !receipt.getFeeCreatorName().isEmpty()) 
                ? receipt.getFeeCreatorName() 
                : (request.getCreatorName() != null ? request.getCreatorName() : "");
            String deputyName = (receipt.getDeputyName() != null && !receipt.getDeputyName().isEmpty()) 
                ? receipt.getDeputyName() 
                : (request.getDeputyName() != null ? request.getDeputyName() : "");
            
            byte[] excelBytes = generateFeeReportExcel(detailData, warehouseTotals, productTotals, productQuantities, grandTotal, month, year, returnReceiptId, creatorName, deputyName);

            String fileName = "Bang_Ke_Hoan_Phi_Tai_Nhap_" + receipt.getCode() + ".xlsx";
            String fileNamePdf = "Bang_Ke_Hoan_Phi_Tai_Nhap_" + receipt.getCode() + ".pdf";
            saveExcelFile(fileName, receipt.getCode(), returnReceiptId, excelBytes);
            try (ByteArrayInputStream excelInputStream = new ByteArrayInputStream(excelBytes)) {
                var pdfBytes = xlsx2PdfService.convert(excelInputStream);
                if (Objects.nonNull(pdfBytes) && pdfBytes.length > 0) {
                    fileSevices.saveFilePdf(fileNamePdf,
                            GlobalConstant.CONNTENT_TYPE_PDF,
                            pdfBytes,
                            returnReceiptId, receipt.getCode(),
                            (long) ApprovalType.RETURN.getRefType());
                } else {
                    log.info("Lỗi khi chuyển file sang dạng pdf");
                }
            } catch (IOException e) {
                throw new ApplicationException("Lỗi khi chuyển file sang dạng pdf");
            }

            log.info("Hoàn thành xuất báo cáo hoàn phí tái nhập ra Excel cho returnReceiptId: {}", returnReceiptId);
            return excelBytes;

        } catch (Exception e) {
            log.error("Lỗi khi xuất báo cáo hoàn phí tái nhập ra Excel", e);
            throw new ApplicationException("Lỗi khi xuất báo cáo hoàn phí tái nhập ra Excel: " + e.getMessage());
        }
    }
    private byte[] generateFeeReportExcel(List<WarehouseReturnReportDTO> detailData,
                                          List<WarehouseReturnReportDTO> warehouseTotals,
                                          List<WarehouseReturnReportDTO> productTotals,
                                          List<WarehouseReturnReportDTO> productQuantities,
                                          WarehouseReturnReportDTO grandTotal,
                                          String month, String year, Integer returnReceiptId,
                                          String creatorName, String deputyName) throws IOException {
        ClassPathResource resource = new ClassPathResource("template/export/bang_ke_hoan_phi_tai_nhap.xlsx");

        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            updateReportTitle(sheet, month, year);

            // === TẠO CÁC CELLSTYLE ===

            // Tạo font Times New Roman
            Font timesNewRomanFont = workbook.createFont();
            timesNewRomanFont.setFontName("Times New Roman");
            timesNewRomanFont.setFontHeightInPoints((short) 11);

            CellStyle headerStyle = createHeaderStyle(workbook);
            headerStyle.setFont(timesNewRomanFont);
            headerStyle.setWrapText(false);
            CellStyle normalStyle = createNormalStyle(workbook);
            normalStyle.setFont(timesNewRomanFont);
            CellStyle numberStyle = getNumberStyle(sheet, workbook);
            numberStyle.setFont(timesNewRomanFont);
            CellStyle totalStyle = createTotalStyle(workbook, sheet);
            totalStyle.setFont(timesNewRomanFont);

            // === LẤY DANH SÁCH SẢN PHẨM & ĐƠN VỊ ===
            Set<String> uniqueProducts = detailData.stream()
                    .map(WarehouseReturnReportDTO::getNameCardPortal)
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            List<String> allProducts = new ArrayList<>(uniqueProducts);
            Collections.sort(allProducts);

            Set<String> uniqueReceivingGLCodes = detailData.stream()
                    .map(WarehouseReturnReportDTO::getReceivingGLCode)
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            List<String> allReceivingGLCodes = new ArrayList<>(uniqueReceivingGLCodes);
            Collections.sort(allReceivingGLCodes);

            log.info("Tìm thấy {} sản phẩm: {}", allProducts.size(), allProducts);
            log.info("Tìm thấy {} đơn vị: {}", allReceivingGLCodes.size(), allReceivingGLCodes);

            // === HEADER ===
            Row headerRow = getOrCreateRow(sheet, 2);
            createHeaderCell(headerRow, 0, "TT", headerStyle);
            createHeaderCell(headerRow, 1, "MÃ CN/PGD", headerStyle);
            createHeaderCell(headerRow, 2, "CHI NHÁNH/PGD", headerStyle);
            sheet.setColumnWidth(2, 25 * 256);

            // Clear merged regions cũ (nếu có)
            for (int i = sheet.getNumMergedRegions() - 1; i >= 0; i--) {
                CellRangeAddress region = sheet.getMergedRegion(i);
                if (region.getFirstRow() >= 2 && region.getFirstRow() <= 4
                        && region.getFirstColumn() <= 2) {
                    sheet.removeMergedRegion(i);
                }
            }

            // Tạo mới merged regions với style đúng
            for (int col = 0; col <= 2; col++) {
                // Set style cho tất cả 3 rows
                for (int row = 2; row <= 4; row++) {
                    Row r = getOrCreateRow(sheet, row);
                    r.setHeightInPoints(25);
                    Cell cell = r.getCell(col);
                    if (cell == null) cell = r.createCell(col);
                    cell.setCellStyle(headerStyle);
                }
                // Merge
                sheet.addMergedRegion(new CellRangeAddress(2, 4, col, col));
            }

            Map<String, Integer> productColumnMap = new HashMap<>();
            int colIndex = 3;
            for (String product : allProducts) {
                createHeaderCell(headerRow, colIndex, product.toUpperCase(), headerStyle);
                productColumnMap.put(product, colIndex++);
            }
            int totalColIndex = colIndex;
            createHeaderCell(headerRow, totalColIndex, "TỔNG", headerStyle);

            // === KHCN (BLOC) ===
            Row blocRow = getOrCreateRow(sheet, 3);
            createHeaderCell(blocRow, 0, "KHCN", headerStyle);
            Map<String, String> productDeptMap = detailData.stream()
                    .filter(dto -> dto.getNameCardPortal() != null && dto.getDepartment() != null)
                    .collect(Collectors.toMap(
                            dto -> dto.getNameCardPortal().trim(),
                            dto -> dto.getDepartment(),
                            (v1, v2) -> v1));
            for (String product : allProducts) {
                String dept = productDeptMap.getOrDefault(product, "");
                createHeaderCell(blocRow, productColumnMap.get(product), dept, headerStyle);
            }
            fillHeaderRow(blocRow, 0, totalColIndex, headerStyle);
//            blocRow.createCell(totalColIndex).setCellStyle(headerStyle);

            // === MÃ PHÍ ===
            Row feeRow = getOrCreateRow(sheet, 4);
            createHeaderCell(feeRow, 0, "THEHBPAP", headerStyle);
            Map<String, String> productFeeMap = detailData.stream()
                    .filter(dto -> dto.getNameCardPortal() != null && dto.getFeeCode() != null)
                    .collect(Collectors.toMap(
                            dto -> dto.getNameCardPortal().trim(),
                            dto -> dto.getFeeCode(),
                            (v1, v2) -> v1));
            for (String product : allProducts) {
                String fee = productFeeMap.getOrDefault(product, "THEHBPAP");
                if (fee.length() > 25) fee = fee.substring(0, 22) + "...";
                createHeaderCell(feeRow, productColumnMap.get(product), fee, headerStyle);
            }
            fillHeaderRow(feeRow, 0, totalColIndex, headerStyle);
//            feeRow.createCell(totalColIndex).setCellStyle(headerStyle);


            // === ĐƠN GIÁ TRUNG BÌNH (làm tròn 2 chữ số, nhưng hiển thị nguyên) ===
            List<WarehouseReturnReportDTO> avgPrices = rrReturnReceiptDetailRepository.getAverageUnitPriceByProduct(returnReceiptId);
            Map<String, BigDecimal> avgUnitPriceMap = avgPrices.stream()
                    .filter(dto -> dto.getNameCardPortal() != null && dto.getTotalAmount() != null)
                    .collect(Collectors.toMap(
                            dto -> dto.getNameCardPortal().trim(),
                            dto -> dto.getTotalAmount().setScale(2, RoundingMode.HALF_UP),
                            (v1, v2) -> v1));

            CellStyle unitPriceStyle = workbook.createCellStyle();

            unitPriceStyle.cloneStyleFrom(totalStyle);
            unitPriceStyle.setAlignment(HorizontalAlignment.RIGHT);
            unitPriceStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            Font unitPriceFont = workbook.createFont();
            unitPriceFont.setFontName("Times New Roman");
            unitPriceFont.setBold(true);
            unitPriceFont.setFontHeightInPoints((short) 11);
            unitPriceStyle.setFont(unitPriceFont);

            DataFormat df = workbook.createDataFormat();
            unitPriceStyle.setDataFormat(df.getFormat("#,##0"));

            Row unitPriceRow = getOrCreateRow(sheet, 5);
            createHeaderCell(unitPriceRow, 0, "ĐƠN GIÁ", unitPriceStyle);
            for (int i = 1; i < 3; i++) unitPriceRow.createCell(i).setCellStyle(totalStyle);


            for (String product : allProducts) {
                Integer col = productColumnMap.get(product);
                Cell cell = unitPriceRow.createCell(col);
                cell.setCellStyle(numberStyle);
                BigDecimal price = avgUnitPriceMap.getOrDefault(product, BigDecimal.ZERO);
                if (price.compareTo(BigDecimal.ZERO) > 0) {
                    cell.setCellValue(price.setScale(2, RoundingMode.HALF_UP).longValue());
                }
            }

            fillHeaderRow(unitPriceRow, 0, totalColIndex, unitPriceStyle);
//            unitPriceRow.createCell(totalColIndex).setCellStyle(totalStyle);


            // === NHÓM DỮ LIỆU THEO ĐƠN VỊ ===
            Map<String, Map<String, BigDecimal>> dataByGLCode = new HashMap<>();
            Map<String, String> warehouseNames = new HashMap<>();

            for (WarehouseReturnReportDTO dto : detailData) {
                if (dto.getReceivingGLCode() == null || dto.getNameCardPortal() == null) continue;
                String glCode = dto.getReceivingGLCode().trim();
                String product = dto.getNameCardPortal().trim();
                BigDecimal amount = dto.getTotalAmount() != null ? dto.getTotalAmount() : BigDecimal.ZERO;

                warehouseNames.putIfAbsent(glCode, dto.getWarehouseName() != null ? dto.getWarehouseName() : "");
                dataByGLCode.computeIfAbsent(glCode, k -> new HashMap<>())
                        .merge(product, amount, BigDecimal::add);
            }
            allReceivingGLCodes.forEach(gl -> dataByGLCode.putIfAbsent(gl, new HashMap<>()));

            // === GHI DỮ LIỆU CHI TIẾT ===
            int currentRow = 6;
            for (String glCode : allReceivingGLCodes) {
                Map<String, BigDecimal> productData = dataByGLCode.get(glCode);
                String warehouseName = warehouseNames.getOrDefault(glCode, "");

                Row row = getOrCreateRow(sheet, currentRow++);
                createCell(row, 0, currentRow - 6, normalStyle);
                createCell(row, 1, glCode, normalStyle);
                createCell(row, 2, extractShortWarehouseName(warehouseName), normalStyle);

                BigDecimal rowTotal = BigDecimal.ZERO;
                for (String product : allProducts) {
                    Integer col = productColumnMap.get(product);
                    Cell cell = row.createCell(col);
                    cell.setCellStyle(numberStyle);
                    BigDecimal amount = productData.getOrDefault(product, BigDecimal.ZERO);
                    if (amount.compareTo(BigDecimal.ZERO) > 0) {
                        cell.setCellValue(amount.setScale(2, RoundingMode.HALF_UP).doubleValue());
                        rowTotal = rowTotal.add(amount);
                    }
                }
                Cell totalCell = row.createCell(totalColIndex);
                totalCell.setCellStyle(numberStyle);
                if (rowTotal.compareTo(BigDecimal.ZERO) > 0) {
                    totalCell.setCellValue(rowTotal.setScale(2, RoundingMode.HALF_UP).doubleValue());
                }
            }


            int totalRowIndex = currentRow;
            Row totalRow = getOrCreateRow(sheet, totalRowIndex);


            sheet.addMergedRegion(new CellRangeAddress(
                    totalRowIndex, totalRowIndex,
                    0, 2
            ));


            Cell totalLabelCell = totalRow.createCell(0);
            totalLabelCell.setCellValue("TỔNG");
            totalLabelCell.setCellStyle(headerStyle);


            for (int c = 0; c <= 2; c++) {
                Cell cell = totalRow.getCell(c);
                if (cell == null) cell = totalRow.createCell(c);
                cell.setCellStyle(headerStyle);
            }

            Map<String, BigDecimal> productTotalMap = productTotals.stream()
                    .filter(dto -> dto.getNameCardPortal() != null)
                    .collect(Collectors.toMap(
                            dto -> dto.getNameCardPortal().trim(),
                            dto -> dto.getTotalAmount() != null ? dto.getTotalAmount() : BigDecimal.ZERO,
                            (v1, v2) -> v1
                    ));

            BigDecimal grandTotalSum = BigDecimal.ZERO;

            for (String product : allProducts) {
                Integer col = productColumnMap.get(product);
                Cell cell = totalRow.createCell(col);
                cell.setCellStyle(totalStyle);

                BigDecimal amount = productTotalMap.getOrDefault(product, BigDecimal.ZERO);
                if (amount.compareTo(BigDecimal.ZERO) > 0) {
                    cell.setCellValue(amount.doubleValue());
                    grandTotalSum = grandTotalSum.add(amount);
                }
            }


            CellStyle totalRightStyle = workbook.createCellStyle();
            totalRightStyle.cloneStyleFrom(totalStyle);
            totalRightStyle.setAlignment(HorizontalAlignment.RIGHT);
            totalRightStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            Cell grandTotalCell = totalRow.createCell(totalColIndex);
            grandTotalCell.setCellStyle(totalRightStyle);
            if (grandTotalSum.compareTo(BigDecimal.ZERO) > 0) {
                grandTotalCell.setCellValue(grandTotalSum.doubleValue());
            }

            for (int c = 0; c <= totalColIndex; c++) {
                Cell cell = totalRow.getCell(c);
                if (cell == null) cell = totalRow.createCell(c);

                if (c <= 2) {
                    cell.setCellStyle(headerStyle);
                } else {
                    cell.setCellStyle(totalRightStyle);
                }
            }


            //  CHỮ KÝ
            CellStyle signatureStyle = workbook.createCellStyle();
            Font signatureFont = workbook.createFont();
            signatureFont.setFontName("Times New Roman");
            signatureFont.setFontHeightInPoints((short) 11);
            signatureFont.setBold(true);
            signatureStyle.setFont(signatureFont);
            signatureStyle.setAlignment(HorizontalAlignment.CENTER);
            signatureStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            // dòng chữ chức danh
            int signatureRow = totalRowIndex + 3;
            Row lapBieuRow = sheet.getRow(signatureRow);
            if (lapBieuRow == null) {
                lapBieuRow = sheet.createRow(signatureRow);
            }

            // LẬP BẢNG
            Cell lapBieuCell = lapBieuRow.createCell(1);
            lapBieuCell.setCellValue("LẬP BẢNG");
            lapBieuCell.setCellStyle(signatureStyle);

            // PHÓ PHÒNG
            Cell phoPhongCell = lapBieuRow.createCell(6);
            phoPhongCell.setCellValue("CÁN BỘ QUẢN LÝ");
            phoPhongCell.setCellStyle(signatureStyle);


            int nameRow = signatureRow + 9;
            Row nameRowObj = sheet.getRow(nameRow);
            if (nameRowObj == null) {
                nameRowObj = sheet.createRow(nameRow);
            }

            // tên người lập bảng
            Cell creatorCell = nameRowObj.createCell(1);
            creatorCell.setCellValue(creatorName != null ? creatorName : "");
            creatorCell.setCellStyle(signatureStyle);

            // tên phó phòng
            Cell deputyCell = nameRowObj.createCell(6);
            deputyCell.setCellValue(deputyName != null ? deputyName : "");
            deputyCell.setCellStyle(signatureStyle);


            for (int i = 0; i <= totalColIndex; i++) {
                sheet.autoSizeColumn(i);
                int w = sheet.getColumnWidth(i);
                sheet.setColumnWidth(i, Math.min(w, 20 * 256));
            }


            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("{month}", month);
            placeholders.put("{year}", year);
            placeholders.put("{creator}", creatorName != null ? creatorName : "");
            placeholders.put("{deputy}", deputyName != null ? deputyName : "");
            replaceAllPlaceholders(sheet, placeholders);


            // === XUẤT FILE ===
            ByteArrayOutputStream out = new ByteArrayOutputStream();

            for (int col = 0; col <= 2; col++) {
                Cell cell = headerRow.getCell(col);
                if (cell != null) {
                    CellStyle style = cell.getCellStyle();
                    log.info("Col {}: Alignment={}, VerticalAlignment={}, Value={}",
                            col,
                            style.getAlignment(),
                            style.getVerticalAlignment(),
                            cell.getStringCellValue());
                }
            }

            optimizeForPdfFeeReport(workbook, sheet, 2);


            workbook.write(out);
            return out.toByteArray();
        }
    }

    private void fillHeaderRow(Row row, int fromCol, int toCol, CellStyle style) {
        for (int i = fromCol; i <= toCol; i++) {
            Cell cell = row.getCell(i);
            if (cell == null) {
                cell = row.createCell(i);
            }
            cell.setCellStyle(style);
        }
    }

    private void optimizeForPdfFeeReport(Workbook workbook, Sheet sheet, int headerRowIndex) {

        for (int rowIdx = 2; rowIdx <= 5; rowIdx++) {
            Row row = sheet.getRow(rowIdx);
            if (row == null) continue;

            row.setHeightInPoints(35);

            for (int col = 0; col <= 2; col++) {
                Cell cell = row.getCell(col);
                if (cell == null) {
                    cell = row.createCell(col);
                }

                CellStyle forcedStyle = workbook.createCellStyle();

                Font font = workbook.createFont();
                font.setFontName("Times New Roman");
                font.setFontHeightInPoints((short) 11);
                font.setBold(true);
                forcedStyle.setFont(font);

                forcedStyle.setAlignment(HorizontalAlignment.CENTER);
                forcedStyle.setVerticalAlignment(VerticalAlignment.CENTER);
                forcedStyle.setIndention((short) 0);

                forcedStyle.setBorderTop(BorderStyle.THIN);
                forcedStyle.setBorderBottom(BorderStyle.THIN);
                forcedStyle.setBorderLeft(BorderStyle.THIN);
                forcedStyle.setBorderRight(BorderStyle.THIN);

                forcedStyle.setWrapText(true);

                String oldValue = null;
                try {
                    if (cell.getCellType() == CellType.STRING) {
                        oldValue = cell.getStringCellValue();
                    }
                } catch (Exception ignored) {
                }

                cell.setCellStyle(forcedStyle);

                if (oldValue != null && !oldValue.isEmpty()) {
                    cell.setCellValue(oldValue);
                }
            }
        }

        Row headerRow = sheet.getRow(headerRowIndex);
        if (headerRow == null) {
            return;
        }
        int lastUsedColumn = headerRow.getLastCellNum();

        int lastUsedRow = sheet.getLastRowNum();
        for (int i = lastUsedRow; i >= 0; i--) {
            Row r = sheet.getRow(i);
            if (r != null && !isRowEmpty(r)) {
                lastUsedRow = i;
                break;
            }
        }

        int maxColumnInSheet = lastUsedColumn;
        for (Row row : sheet) {
            if (row == null) continue;
            maxColumnInSheet = Math.max(maxColumnInSheet, row.getLastCellNum());

            for (int c = lastUsedColumn; c < row.getLastCellNum(); c++) {
                Cell cell = row.getCell(c);
                if (cell != null) {
                    row.removeCell(cell);
                }
            }
        }

        for (int c = lastUsedColumn; c < maxColumnInSheet; c++) {
            sheet.setColumnHidden(c, true);
            sheet.setColumnWidth(c, sheet.getDefaultColumnWidth() * 256);
        }

        for (int c = 0; c < lastUsedColumn; c++) {
            if (c == 0) {
                sheet.setColumnWidth(c, 8 * 256);
            } else if (c == 1) {
                sheet.setColumnWidth(c, 15 * 256);
            } else if (c == 2) {
                sheet.setColumnWidth(c, 25 * 256);
            } else {
                int currentWidth = sheet.getColumnWidth(c);
                int newWidth = Math.min(currentWidth, 14 * 256);
                newWidth = Math.max(newWidth, 10 * 256);
                sheet.setColumnWidth(c, newWidth);
            }
        }

        workbook.setPrintArea(
                workbook.getSheetIndex(sheet),
                0,
                lastUsedColumn - 1,
                0,
                lastUsedRow
        );

        PrintSetup printSetup = sheet.getPrintSetup();
        printSetup.setPaperSize(PrintSetup.A4_PAPERSIZE);
        printSetup.setLandscape(true);
        printSetup.setFitWidth((short) 0);
        printSetup.setFitHeight((short) 0);
        printSetup.setScale((short) 85);

        sheet.setFitToPage(true);
        sheet.setAutobreaks(false);

        sheet.setMargin(Sheet.TopMargin, 0.4);
        sheet.setMargin(Sheet.BottomMargin, 0.4);
        sheet.setMargin(Sheet.LeftMargin, 0.5);
        sheet.setMargin(Sheet.RightMargin, 0.5);
    }



    private Row getOrCreateRow(Sheet sheet, int rowIndex) {
        Row row = sheet.getRow(rowIndex);
        return row != null ? row : sheet.createRow(rowIndex);
    }

    private void createHeaderCell(Row row, int col, String value, CellStyle style) {

        Cell cell = row.createCell(col);

        cell.setCellValue(value);
        cell.setCellStyle(style);
        style.setWrapText(true);               // ← BẬT WRAP TEXT
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setAlignment(HorizontalAlignment.CENTER);    }

    private void createCell(Row row, int col, Object value, CellStyle style) {
        Cell cell = row.createCell(col);
        if (value instanceof String) cell.setCellValue((String) value);
        else if (value instanceof Number) cell.setCellValue(((Number) value).doubleValue());
        cell.setCellStyle(style);
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontName("Times New Roman");
        font.setFontHeightInPoints((short) 11);
        font.setBold(true);

        style.setFont(font);

        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);


        style.setWrapText(true);

        return style;
    }

    private CellStyle createNormalStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setWrapText(true);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle createSignatureStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    @NotNull
    private static CellStyle getNumberStyle1(Sheet sheet, Workbook workbook) {
        CellStyle numberStyle = workbook.createCellStyle();
        DataFormat format = workbook.createDataFormat();

        // Chỉ hiển thị phần nguyên, phân cách hàng nghìn
        numberStyle.setDataFormat(format.getFormat("#,##0"));


        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 12);
        font.setFontName("Times New Roman");
        numberStyle.setFont(font);
        return numberStyle;
    }

    @NotNull
    private static CellStyle getNumberStyle(Sheet sheet, Workbook workbook) {
        CellStyle numberStyle = workbook.createCellStyle();
        DataFormat format = workbook.createDataFormat();

        numberStyle.setDataFormat(format.getFormat("#,##0"));


        numberStyle.setBorderTop(BorderStyle.THIN);
        numberStyle.setBorderBottom(BorderStyle.THIN);
        numberStyle.setBorderLeft(BorderStyle.THIN);
        numberStyle.setBorderRight(BorderStyle.THIN);

        numberStyle.setAlignment(HorizontalAlignment.RIGHT);
        numberStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        numberStyle.setWrapText(true);


        Font font = workbook.createFont();
        font.setFontName("Times New Roman");
        font.setFontHeightInPoints((short) 12);
        numberStyle.setFont(font);

        return numberStyle;
    }

    private CellStyle createTotalStyle1(Workbook workbook, Sheet sheet) {
        CellStyle style = workbook.createCellStyle();

        Font font = workbook.createFont();
        font.setFontName("Times New Roman");
        font.setFontHeightInPoints((short) 12);
        font.setBold(false);

        style.setFont(font);

        DataFormat dataFormat = workbook.createDataFormat();
        style.setDataFormat(dataFormat.getFormat("#,##0"));


        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        return style;
    }



    private CellStyle createTotalStyle(Workbook workbook, Sheet sheet) {
        CellStyle style = workbook.createCellStyle();

        Font font = workbook.createFont();
        font.setFontName("Times New Roman");
        font.setFontHeightInPoints((short) 11);
        font.setBold(true);
        style.setFont(font);

        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);


        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        DataFormat df = workbook.createDataFormat();
        style.setDataFormat(df.getFormat("#,##0"));

        return style;
    }
    //huydq - SSV - 05/05 - fix bug cr - end
    private void saveExcelFile(String fileName, String code, Integer returnReceiptId, byte[] excelBytes) {
        MultipartFile fileSave = new MockMultipartFile(fileName,
                fileName,
                GlobalConstant.CONNTENT_TYPE_XLSX,
                excelBytes);

        AttachmentRequest request = AttachmentRequest.builder()
                .refId(returnReceiptId.longValue())
                .type(AttachmentType.APPROVAL_DOCUMENT)
                .file(fileSave)
                .build();

        fileSevices.saveAttachment(code, null,
                (long) ApprovalType.RETURN.getRefType(),
                Status.SYSTEM_FILE, request);
    }
    private void saveFilePdf(String fileName, String code, Integer returnReceiptId, byte[] excelBytes) {
        MultipartFile fileSave = new MockMultipartFile(fileName,
                fileName,
                GlobalConstant.CONNTENT_TYPE_PDF,
                excelBytes);

        AttachmentRequest request = AttachmentRequest.builder()
                .refId(returnReceiptId.longValue())
                .type(AttachmentType.APPROVAL_REQUIRED_DOCUMENT)
                .file(fileSave)
                .build();

        fileSevices.saveAttachment(code, null,
                (long) ApprovalType.RETURN.getRefType(),
                Status.SYSTEM_FILE, request);
    }
    private String extractShortWarehouseName(String fullWarehouseName) {
        if (fullWarehouseName == null) {
            return "";
        }

        String shortName = fullWarehouseName;

        // Trường hợp bắt đầu với "Kho Vật Tư Thẻ_"
        String prefix = "Kho Vật Tư Thẻ_";
        if (shortName.startsWith(prefix)) {
            shortName = shortName.substring(prefix.length());

            // Cắt phần sau dấu "_" đầu tiên (nếu có)
            int underscoreIndex = shortName.indexOf('_');
            if (underscoreIndex != -1) {
                shortName = shortName.substring(0, underscoreIndex);
            }

            return shortName;
        }

        // Trường hợp "Kho Vật Tư Thẻ_CN. ..."
        String branchPrefix = "Kho Vật Tư Thẻ_CN. ";
        if (shortName.startsWith(branchPrefix)) {
            shortName = shortName.substring(branchPrefix.length());

            int underscoreIndex = shortName.indexOf('_');
            if (underscoreIndex != -1) {
                shortName = shortName.substring(0, underscoreIndex);
            }

            return shortName;
        }

        // Trường hợp "Kho vật tư thẻ_"
        String normalPrefix = "Kho vật tư thẻ_";
        if (shortName.startsWith(normalPrefix)) {
            shortName = shortName.substring(normalPrefix.length());

            int underscoreIndex = shortName.indexOf('_');
            if (underscoreIndex != -1) {
                shortName = shortName.substring(0, underscoreIndex);
            }

            return shortName;
        }

        // Nếu có dấu ngoặc
        int bracketIndex = shortName.indexOf(" (");
        if (bracketIndex != -1) {
            shortName = shortName.substring(0, bracketIndex);
        }

        return shortName;
    }

    //huydq - SSV - 22/04 -  begin
    private List<String> validateReturnReceiptDetailsDTO(ReturnReceiptDetailsDTO dto, boolean isHasTagReturn) {
        List<String> errors = new ArrayList<>();

        // Kiểm tra glCode theo DB (varchar(50))
        if (dto.getGlCode() == null || dto.getGlCode().trim().isEmpty()) {
            errors.add("Mã khokhông được để trống");
        } else if (dto.getGlCode().length() > 50) {
            errors.add("Mã khokhông được vượt quá 50 ký tự");
        }

        // Kiểm tra nameCardPortal (bắt buộc)
//        if (dto.getNameCardPortal() == null || dto.getNameCardPortal().trim().isEmpty()) {
//            errors.add("Tên hàng hóa không được để trống");
//        }

        // Kiểm tra receivingGLCode theo DB (varchar(200))
        if (dto.getReceivingGLCode() == null || dto.getReceivingGLCode().trim().isEmpty()) {
            errors.add("Đơn vị nhận chi phí không được để trống");
        } else if (dto.getReceivingGLCode().length() > 200) {
            errors.add("Đơn vị nhận chi phí không được vượt quá 200 ký tự");
        }

        // Kiểm tra tagReturn theo yêu cầu (nếu có)
        if (isHasTagReturn) {
            if (dto.getTagReturn() == null || dto.getTagReturn().trim().isEmpty()) {
                errors.add("ID thẻ không được để trống");
            } else {
                if (dto.getTagReturn().length() > 200) {
                    errors.add("ID thẻ không được vượt quá 200 ký tự");
                }

                // Kiểm tra là chuỗi số nguyên dương
                if (!isPositiveInteger(dto.getTagReturn())) {
                    errors.add("ID thẻ phải là chuỗi số nguyên dương");
                }
            }
        } else {
            // Nếu không có tagReturn, kiểm tra các trường bắt buộc khác
            if (dto.getOrderId() == null) {
                errors.add("OrderId không được để trống khi không có ID thẻ");
            }
            //huydq - SSV - 24/04
            if (dto.getQuantityExport() == null) {
                errors.add("Số lượng đã xuất không được để trống");
            }else if (dto.getQuantityExport() < 0) {
                errors.add("Số lượng đã xuất không được âm");
            }

            if (dto.getQuantityReturn() == null) {
                errors.add("Số lượng tái nhập không được để trống");
            } else if (dto.getQuantityReturn() < 0) {
                errors.add("Số lượng tái nhập không được âm");
            }
//huydq - SSV - 24/04
            if (dto.getPrice() == null) {
                errors.add("Đơn giá không được để trống");
            }

        }

        // Kiểm tra commodityCode theo DB (nvarchar(256))
        if (dto.getCommodityCode() != null && dto.getCommodityCode().length() > 256) {
            errors.add("Mã hàng hóa không được vượt quá 256 ký tự");
        }

        // Kiểm tra contractNo theo DB (varchar(128))
        if (dto.getContractNo() != null && dto.getContractNo().length() > 128) {
            errors.add("Số hợp đồng không được vượt quá 128 ký tự");
        }

        // Kiểm tra printLocation theo DB (nvarchar(250))
        if (dto.getPrintLocation() != null && dto.getPrintLocation().length() > 250) {
            errors.add("Nơi cá thể hóa không được vượt quá 250 ký tự");
        }

        // Kiểm tra các giá trị tiền tệ không được âm
        if (dto.getPrice() != null && dto.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            errors.add("Đơn giá không được âm");
        }

        if (dto.getUnitPrice() != null && dto.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
            errors.add("Phí thẻ không được âm");
        }

        if (dto.getUnitPublication() != null && dto.getUnitPublication().compareTo(BigDecimal.ZERO) < 0) {
            errors.add("Phí ấn phẩm không được âm");
        }

        if (dto.getPersonalizedPrice() != null && dto.getPersonalizedPrice().compareTo(BigDecimal.ZERO) < 0) {
            errors.add("Phí cá thể hóa không được âm");
        }

        return errors;
    }
    private Pair<BigDecimal, String> getLatestUnitPublicationPrice1(String commodityCode, String printLocation) {
        try {
            List<PMCommodityConfigDetailDto> commodityConfigDetailDtos = printMaterialCommodityConfigDetailRepository
                    .findByCommodityCode(commodityCode, printLocation);
            BigDecimal totalPrice = BigDecimal.ZERO;

            if (!commodityConfigDetailDtos.isEmpty()) {
                for (PMCommodityConfigDetailDto configDetail : commodityConfigDetailDtos) {
                    String commodityCode52 = configDetail.getCommodityCode52();
                    BigDecimal ratio = configDetail.getRatio();

                    if (commodityCode52 == null || ratio == null || ratio.compareTo(BigDecimal.ZERO) <= 0) {
                        return new Pair<>(null, "Dữ liệu không hợp lệ: commodityCode52 hoặc ratio không hợp lệ cho mã hàng hóa: " + commodityCode);
                    }

                    List<RrInventory> inventories = rrInventoryRepository
                            .findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc(commodityCode52, 1);

                    if (inventories.isEmpty()) {
                        return new Pair<>(totalPrice, null); // Return totalPrice hiện tại, không lỗi
                    }

                    BigDecimal price = inventories.getFirst().getUnitPrice();
                    if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
                        return new Pair<>(null, "Đơn giá không hợp lệ từ kho cho mã hàng hóa: " + commodityCode52 +
                                ". Vui lòng nhập đơn giá thủ công");
                    }

                    totalPrice = totalPrice.add(price.multiply(ratio));
                }
            }
            return new Pair<>(totalPrice, null);
        } catch (Exception e) {
            return new Pair<>(null, "Lỗi khi lấy phí ấn phẩm: " + e.getMessage());
        }
    }
    private Pair<BigDecimal, String> getLatestPersonalizedPrice1(String commodityCode) {
        try {
            BigDecimal personalizedPrice = BigDecimal.ZERO;
            Optional<RrCommodityTypeCategory> rrCommodityTypeCategory =
                    rrCommodityTypeCategoryRepository.findByCodeAndDeleted(commodityCode, 0);
            if (rrCommodityTypeCategory.isPresent()) {
                String commodityName = rrCommodityTypeCategory.get().getName();
                String comodityCodeL2 = "";

                if (commodityName != null && commodityName.contains("Stella")) {
                    var lstStella = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                            GlobalConstant.ON_STELLA_LIKE,
                            GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                            GlobalConstant.NOT_DELETE);
                    if (CollectionUtils.isNotEmpty(lstStella)) {
                        comodityCodeL2 = lstStella.stream()
                                .filter(Objects::nonNull)
                                .map(DisposalCommodityTypeCategory::getCode)
                                .filter(Strings::isNotBlank).findFirst().orElse("");
                    }
//                comodityCodeL2 = "532008020";
                } else {
                    var lstOffStella = disposalCommodityTypeCategoryRepository.findByKeyRuleIgnoreCaseLike(
                            GlobalConstant.OFF_STELLA_LIKE,
                            GlobalConstant.PHE_DUYET_DANH_MUC_THE,
                            GlobalConstant.NOT_DELETE);
                    if (CollectionUtils.isNotEmpty(lstOffStella)) {
                        comodityCodeL2 = lstOffStella.stream()
                                .filter(Objects::nonNull)
                                .map(DisposalCommodityTypeCategory::getCode)
                                .filter(Strings::isNotBlank).findFirst().orElse("");
                    }
//                comodityCodeL2 = "531008010";
                }
                List<RrInventory> inventories = rrInventoryRepository
                        .findByCommodityCodeL2AndActiveOrderByCreatedDTGDesc(comodityCodeL2, 1);

                if (!inventories.isEmpty()) {
                    personalizedPrice = inventories.getFirst().getUnitPrice();
                    if (personalizedPrice == null || personalizedPrice.compareTo(BigDecimal.ZERO) <= 0) {
                        return new Pair<>(null, "Phí cá thể hóa không hợp lệ từ kho.");
                    }
                    return new Pair<>(personalizedPrice, null);
                } else {
                    return new Pair<>(null, "Không tìm thấy thông tin phí cá thể hóa cho mã hàng hóa: " + commodityCode);
                }
            }
            return new Pair<>(BigDecimal.ZERO, null);
        } catch (Exception e) {
            return new Pair<>(null, "Lỗi khi lấy phí cá thể hóa: " + e.getMessage());
        }
    }
    private boolean isPositiveInteger(String str) {
        if (str == null || str.trim().isEmpty()) {
            return false;
        }

        try {
            long value = Long.parseLong(str.trim());
            return value > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    private String formatBigDecimal(BigDecimal number) {
        if (number == null) return "0";
        DecimalFormat df = number.stripTrailingZeros().scale() <= 0
                ? new DecimalFormat("#,###")
                : new DecimalFormat("#,##0.00");
        return df.format(number);
    }
    //huydq - SSV - 22/04 -  end
    @Override
    public byte[] exportDetailToExcel(Integer returnReceiptId) {
        log.info("Bắt đầu xuất phôi thẻ ra Excel cho phiếu tái nhập: {}", returnReceiptId);
        RrReturnReceipt returnReceipt = rrReturnReceiptRepository.findByIdAndDeleted(returnReceiptId, 0)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu tái nhập"));

        List<ReturnReceiptDetailsDTO> rrReturnReceiptDetails = rrReturnReceiptDetailRepository
                .getDetailForExcel(returnReceiptId);
        if (rrReturnReceiptDetails.isEmpty()) {
            throw new ApplicationException("Không có dữ liệu hàng hóa để xuất");
        }

        ClassPathResource resource = new ClassPathResource("template/export/Chi_Tiet_De_Nghi.xlsx");
        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);

            // === TẠO STYLE ===
            Font font = workbook.createFont();
            font.setFontName("Times New Roman");
            font.setFontHeightInPoints((short) 11);

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(font);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setWrapText(true);

            CellStyle numberStyle = getNumberStyle(workbook); // DÙNG CHUNG

            // === HEADER ===
            Row headerRow = sheet.createRow(0);
            List<String> headers = RrExcelHeaderConstants.ReturnReceiptHeader.getHeaders();
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(headerStyle);
            }

            // === DỮ LIỆU ===
            int rowNum = 1;
            for (ReturnReceiptDetailsDTO dto : rrReturnReceiptDetails) {
                Row row = sheet.createRow(rowNum++);

                // STT
                row.createCell(0).setCellValue(rowNum - 1);
                row.createCell(0).setCellStyle(headerStyle);

                // Text columns
                setStringCell(row, 1, dto.getTagReturn(), headerStyle);
                setStringCell(row, 2, dto.getGlCode(), headerStyle);
                setStringCell(row, 3, dto.getNameCardPortal(), headerStyle);
                setStringCell(row, 4, dto.getCommodityCode(), headerStyle);
                setStringCell(row, 5, dto.getName(), headerStyle);
                setStringCell(row, 6, dto.getPrintLocation(), headerStyle);
                setStringCell(row, 11, dto.getReceivingGLCode(), headerStyle);
                setStringCell(row, 12, dto.getReason(), headerStyle);

                // === TIỀN: LÀM TRÒN 2 CHỮ SỐ + DÙNG getNumberStyle ===
                setMoneyCell(row, 7, dto.getUnitPrice(), numberStyle);
                setMoneyCell(row, 8, dto.getUnitPublication(), numberStyle);
                setMoneyCell(row, 9, dto.getPersonalizedPrice(), numberStyle);
                setMoneyCell(row, 10, dto.getPrice(), numberStyle);
            }

            // === AUTO SIZE CỘT ===
            for (int i = 0; i < headers.size(); i++) {
                sheet.autoSizeColumn(i);
            }

            // === XUẤT FILE ===
            try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                workbook.write(out);
                String fileName = "Chi_Tiet_Tai_Nhap_" + returnReceipt.getCode() + ".xlsx";
                saveExcelFile(fileName, returnReceipt.getCode(), returnReceiptId, out.toByteArray());
                return out.toByteArray();
            }

        } catch (Exception e) {
            log.error("Lỗi khi xuất chi tiết thẻ Hi ra Excel: ", e);
            throw new ApplicationException("Lỗi khi xuất dữ liệu: " + e.getMessage());
        }
    }
    @NotNull
    private static CellStyle getNumberStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        DataFormat format = workbook.createDataFormat();
        style.setDataFormat(format.getFormat("#,##0")); // Chỉ hiện phần nguyên

        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setWrapText(true);
        style.setAlignment(HorizontalAlignment.RIGHT);

        Font font = workbook.createFont();
        font.setFontName("Times New Roman");
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        return style;
    }
    private void setStringCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }

    private void setMoneyCell(Row row, int col, BigDecimal value, CellStyle numberStyle) {
        Cell cell = row.createCell(col);
        if (value != null) {
            // Làm tròn 2 chữ số thập phân
            BigDecimal rounded = value.setScale(2, RoundingMode.HALF_UP);
            cell.setCellValue(rounded.doubleValue());
        } else {
            cell.setCellValue("");
        }
        cell.setCellStyle(numberStyle);
    }
    public static CellStyle getCellStyleWrapText(Workbook workbook) {
        CellStyle wrapText = workbook.createCellStyle();
        wrapText.setWrapText(true); // Bật wrap text
        wrapText.setAlignment(HorizontalAlignment.LEFT);    // Căn trái
        wrapText.setBorderTop(BorderStyle.THIN); // Đường viền mỏng
        wrapText.setBorderBottom(BorderStyle.THIN);
        wrapText.setBorderLeft(BorderStyle.THIN);
        wrapText.setBorderRight(BorderStyle.THIN);
        wrapText.setTopBorderColor(IndexedColors.BLACK.getIndex());
        wrapText.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        wrapText.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        wrapText.setRightBorderColor(IndexedColors.BLACK.getIndex());
        Font font = workbook.createFont();
        font.setFontName("Times New Roman");
        wrapText.setFont(font);
        return wrapText;
    }

}