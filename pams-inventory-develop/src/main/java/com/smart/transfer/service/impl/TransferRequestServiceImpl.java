package com.smart.transfer.service.impl;

import com.microsoft.sqlserver.jdbc.SQLServerException;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.client.utils.Utils;
import com.smart.common.approval_process.enums.ApprovalType;
import com.smart.common.enums.AttachmentType;
import com.smart.common.enums.Status;
import com.smart.common.print_material.entity.PrintMaterialCommodityConfigDetail;
import com.smart.common.print_material.repository.PrintMaterialCommodityConfigDetailRepository;
import com.smart.common.rest_client.model.response.AdmEmpDTO;
import com.smart.common.utils.FileSevices;
import com.smart.common.utils.RepositoryUtil;
import com.smart.common.utils.UserUtils;
import com.smart.common.utils.docx2Pdf.Docx2PdfService;
import com.smart.common.utils.xlsx2pdf.Xlsx2PdfService;
import com.smart.constants.Constant;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.entity.DisposalCommodityTypeCategory;
import com.smart.disposal_usage.repository.DisposalCommodityTypeCategoryRepository;
import com.smart.disposal_usage.repository.NativeQueryRepository;
import com.smart.transfer.entity.*;
import com.smart.transfer.mapper.TransferOrderMapper;
import com.smart.transfer.mapper.TransferOrderRequestMapper;
import com.smart.transfer.model.constant.ExcelHeaderConstants;
import com.smart.transfer.model.dto.*;
import com.smart.transfer.model.request.FindTE66Request;
import com.smart.transfer.model.request.TransferDetailSearchRequest;
import com.smart.transfer.model.response.WhCommodityTypeCategoryProjection;
import com.smart.transfer.repository.*;
import com.smart.transfer.repository.request.TransferDetailRepository;
import com.smart.transfer.repository.request.TransferInfoRepository;
import com.smart.transfer.repository.request.TransferOrderRequestRepository;
import com.smart.transfer.repository.request.TransferWarehouseRepository;
import com.smart.transfer.service.TransferRequestService;
import com.smart.warehouse.model.dto.AttachmentDTO;
import com.smart.warehouse.model.request.AttachmentRequest;
import com.smart.warehouse.services.AttachmentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TransferRequestServiceImpl implements TransferRequestService {
    final TransferOrderRequestRepository transferOrderRequestRepository;
    final TransferOrderRequestMapper transferOrderRequestMapper;
    final TransferWarehouseRepository transferWarehouseRepository;
    final TransferDetailRepository transferDetailRepository;
    final TransferInfoRepository transferInfoRepository;
    final AttachmentService attachmentService;
    final TransferCommodityTypeCategoryRepository transferCommodityTypeCategoryRepository;
    final TransferCommonRepository transferCommonRepository;
    final TransferHistoryRepository transferHistoryRepository;
    final FileSevices fileSevices;
    final PrintMaterialCommodityConfigDetailRepository printMaterialCommodityConfigDetailRepository;
    final TransferOrderRepository transferOrderRepository;
    final Xlsx2PdfService xlsx2PdfService;
    final UserUtils userUtils;     //huydq - SSV - 21/05
    final TransferInventoryRepository transferInventoryRepository;
    private final Docx2PdfService docx2PdfService;     //huydq - SSV - 18/06 - begin
    final DisposalCommodityTypeCategoryRepository disposalCommodityTypeCategoryRepository;
    //Opimizing bulk insert
//    private final RepositoryUtil<TransferInfo> repositoryUtil;
    private final NativeQueryRepository nativeQueryRepository;
    //Opimizing bulk insert - Size to insert
    @Value("${app.jdbc.batch-size}")
    private int batchSize;

    private static final Logger logger = LoggerFactory.getLogger(TransferRequestServiceImpl.class);
    ConcurrentHashMap<Integer, Long> LAST_PROCESSED_TIMES = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Integer, Object> LOCKS = new ConcurrentHashMap<>();

    ConcurrentHashMap<Integer, Long> LAST_PROCESSED_TIMES_HI = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Integer, Object> LOCKS_HI = new ConcurrentHashMap<>();
    //huydq - SSV - 12/05 - begin
    final TransferFacadeService transferFacadeService;
    @Override
    public String findCommodityCodeByNameCardPortal(String nameCardPortal){
        return transferCommodityTypeCategoryRepository.findCommodityCodeByNameCardPortal(nameCardPortal);
    }
    //huydq - SSV - 12/05 - end
    ////huydq - SSV - 25/04 - fix theo logic pentest - begin
    @Override
    @Transactional
    public TransferOrderDTO createOrUpdateTransferOrder(TransferOrderDTO transferOrderDTO) {
        TransferTransferOrder transferOrder;
        TransferTransferOrder savedTransferOrder;
        String username = Utils.getUserName();
        AdmEmpDTO admEmployeeDetailsDTO = userUtils.getUser(username);
        if (Objects.isNull(transferOrderDTO.getFromWarehouseId())) {
            throw new ApplicationException("Kho đi không được để trống");
        } else if (Objects.isNull(transferOrderDTO.getToWarehouseId())) {
            throw new ApplicationException("Kho đến không được để trống");
        } else if(transferOrderDTO.getFromWarehouseId().equals(transferOrderDTO.getToWarehouseId())) {
            throw new ApplicationException("Kho đi không được trùng với kho đến");
        }
        var toWarehouse = transferWarehouseRepository.findByIdAndDeletedIs(transferOrderDTO.getToWarehouseId()
                ,GlobalConstant.NOT_DELETE).orElse(null);
        var fromWarehouse = transferWarehouseRepository.findByIdAndDeletedIs(transferOrderDTO.getFromWarehouseId()
                ,GlobalConstant.NOT_DELETE).orElse(null);
        if (Objects.isNull(toWarehouse)) {
            throw new ApplicationException("Không tìm thấy kho đến " +
                    transferOrderDTO.getToOrganization() + " trong hệ thống");
        } else if (Objects.isNull(fromWarehouse)) {
            throw new ApplicationException("Không tìm thấy kho đi " +
                    transferOrderDTO.getToOrganization() + " trong hệ thống");
        }
        var donViDi = fromWarehouse.getGlCode().split("\\.")[0];
        var donViDen = toWarehouse.getGlCode().split("\\.")[0];

        /// VALIDATE MAX LENGTHHHHHHHHHHHHHHHHHHHH
        if(transferOrderDTO.getTransferReason() != null && transferOrderDTO.getTransferReason().length() > 495) {
            throw new ApplicationException("Lý do điều chuyển không được quá 495 ký tự");
        }

        String fullName = Optional.ofNullable(admEmployeeDetailsDTO)
                .map(AdmEmpDTO::getFullName)
                .filter(StringUtils::isNotEmpty)
                .orElse("Lỗi khi lấy từ api admin");

        if (transferOrderDTO.getTransferOrderId() != null) {
            transferOrder = transferOrderRequestRepository.findByTransferOrderIdAndDeleted(transferOrderDTO.getTransferOrderId(),0)
                    .orElseThrow(() -> new ApplicationException("Transfer order not found with ID: " + transferOrderDTO.getTransferOrderId()));

            if(transferOrder.getStatus() != 1
                    && transferOrder.getStatus() != 3) {
                throw new ApplicationException("Trạng thái bản ghi không được thêm/sửa");
            }

            transferOrder.setToOrganization(transferOrderDTO.getToOrganization());
            transferOrder.setTransferBase(transferOrderDTO.getTransferBase());
            transferOrder.setTransferReason(transferOrderDTO.getTransferReason());
            transferOrder.setTransferCardType(transferOrderDTO.getTransferCardType());
            transferOrder.setCreatedFullName(fullName);
            transferOrder.setUpdatedBy(username);
            transferOrder.setToWarehouseId(transferOrderDTO.getToWarehouseId());
            transferOrder.setFromWarehouseId(transferOrderDTO.getFromWarehouseId());
            transferOrder.setToOrganization(transferOrderDTO.getToOrganization());
            transferOrder.setFromOrganization(transferOrderDTO.getFromOrganization());
            transferOrder.setTransferType(transferOrderDTO.getTransferType());
            if (GlobalConstant.COMMON_CODE_DC_TRONG_DON_VI.equalsIgnoreCase(transferOrder.getTransferType())
                && !donViDi.trim().equalsIgnoreCase(donViDen.trim())) {
                throw new ApplicationException("Kho đi và kho đến khác đơn vị.");
            } else if (GlobalConstant.COMMON_CODE_DC_NGOAI_DON_VI.equalsIgnoreCase(transferOrder.getTransferType())
                    && donViDi.trim().equalsIgnoreCase(donViDen.trim())) {
                throw new ApplicationException("Kho đi và kho đến cùng đơn vị.");
            }
            transferOrder.setRequestForIssuanceUser(transferOrderDTO.getRequestForIssuanceUser());
            transferOrder.setControlledByUser(transferOrderDTO.getControlledByUser());
            transferOrder.setDeptManagerOperationsSupportUser(transferOrderDTO.getDeptManagerOperationsSupportUser());
            transferOrder.setIssuingPartyUser(transferOrderDTO.getIssuingPartyUser());
            transferOrder.setReceivingPartyUser(transferOrderDTO.getReceivingPartyUser());
            transferOrder.setPlatformMerchantManagerUser(transferOrderDTO.getPlatformMerchantManagerUser());
            transferOrder.setExecutiveBoardDigitalOpsCardCenterUser(transferOrderDTO.getExecutiveBoardDigitalOpsCardCenterUser());
            savedTransferOrder = transferOrderRequestRepository.save(transferOrder);
        } else {
            transferOrder = transferOrderRequestMapper.toEntity(transferOrderDTO);
            transferOrder.setCreatedFullName(fullName);
            transferOrder.setStatus(1);
            transferOrder.setSaveDraft(1);
            transferOrder.setCreatedBy(username);
            transferOrder.setCode(generateTransferOrderCode(transferOrder.getToWarehouseId()));
            transferOrder.setDeleted(0);
            transferOrder.setTransferBase(transferOrderDTO.getTransferBase());
            transferOrder.setTransferReason(transferOrderDTO.getTransferReason());
            transferOrder.setTransferCardType(transferOrderDTO.getTransferCardType());
            transferOrder.setToWarehouseId(transferOrderDTO.getToWarehouseId());
            transferOrder.setFromWarehouseId(transferOrderDTO.getFromWarehouseId());
            transferOrder.setToOrganization(transferOrderDTO.getToOrganization());
            transferOrder.setFromOrganization(transferOrderDTO.getFromOrganization());
            transferOrder.setTransferType(transferOrderDTO.getTransferType());
            if (GlobalConstant.COMMON_CODE_DC_TRONG_DON_VI.equalsIgnoreCase(transferOrder.getTransferType())
                    && !donViDi.trim().equalsIgnoreCase(donViDen.trim())) {
                throw new ApplicationException("Kho đi và kho đến khác đơn vị.");
            } else if (GlobalConstant.COMMON_CODE_DC_NGOAI_DON_VI.equalsIgnoreCase(transferOrder.getTransferType())
                    && donViDi.trim().equalsIgnoreCase(donViDen.trim())) {
                throw new ApplicationException("Kho đi và kho đến cùng đơn vị.");
            }
            transferOrder.setRequestForIssuanceUser(transferOrderDTO.getRequestForIssuanceUser());
            transferOrder.setControlledByUser(transferOrderDTO.getControlledByUser());
            transferOrder.setDeptManagerOperationsSupportUser(transferOrderDTO.getDeptManagerOperationsSupportUser());
            transferOrder.setIssuingPartyUser(transferOrderDTO.getIssuingPartyUser());
            transferOrder.setReceivingPartyUser(transferOrderDTO.getReceivingPartyUser());
            transferOrder.setPlatformMerchantManagerUser(transferOrderDTO.getPlatformMerchantManagerUser());
            transferOrder.setExecutiveBoardDigitalOpsCardCenterUser(transferOrderDTO.getExecutiveBoardDigitalOpsCardCenterUser());
            savedTransferOrder = transferOrderRequestRepository.save(transferOrder);
        }
        var result = transferOrderRequestMapper.toDto(savedTransferOrder);
        return result;
    }
    ////huydq - SSV - 25/04 - fix theo logic pentest - end
    private void createTransferHistory(String code, String description,Integer status) {
        createTransferHistory(code, description,status, transferHistoryRepository);
    }

    static void createTransferHistory(String code, String description,Integer status, TransferHistoryRepository transferHistoryRepository) {
        TransferHistory transferHistory = new TransferHistory();
        transferHistory.setRecordId(code);
        transferHistory.setChangeBy(Utils.currentUserId());
        transferHistory.setChangeDate(LocalDateTime.now());
        transferHistory.setDescription(description);
        transferHistory.setStatus(status);
        transferHistoryRepository.save(transferHistory);
    }

    @Override
    @Transactional
    public void deleteAllDetailsForTransferOrder(Integer transferOrderId) {
        log.info("Deleting all details for transfer order ID: {}", transferOrderId);

        // Find all details associated with the transfer order
        List<TransferTransferDetail> details = transferDetailRepository.findByTransferOrderIdAndDeleted(transferOrderId, GlobalConstant.NOT_DELETE);

        if (details.isEmpty()) {
            log.warn("No details found for transfer order ID: {}", transferOrderId);
            return;
        }
        var result = nativeQueryRepository.deleteTransferInfoByTransferOrderId(transferOrderId);
        log.warn("Đã xóa "+result+" bản ghi transfer infos");
        transferDetailRepository.deleteByTransferOrderId(transferOrderId);

        // Extract detail IDs
//        List<Integer> detailIds = details.stream()
//                .map(TransferTransferDetail::getTransferDetailsId)
//                .distinct()
//                .collect(Collectors.toList());
//        var detailIdsPartition = ListUtils.partition(detailIds,1000);
//        detailIdsPartition.forEach(lstId -> {
////            transferDetailRepository.updateAllDetailDeleted(lstId, 1);
//            transferInfoRepository.updateAllInfoDeleted(lstId, 1);
//        });

//        log.info("Successfully deleted {} details for transfer order ID: {}", detailIds.size(), transferOrderId);
    }
    @Override
    public Map<String, List<String>> getAllCardRanksForHi() {
        // Lấy tất cả các blankType duy nhất
        List<String> blankTypes = transferCommodityTypeCategoryRepository.findAllByDistinctNameCardPortal();
        Map<String, List<String>> cardRanksByBlankType = new HashMap<>();

        for (String blankType : blankTypes) {
            List<String> cardRanks = transferCommonRepository.findCardRanksByBlankType(blankType);
            cardRanksByBlankType.put(blankType, cardRanks);
        }

        return cardRanksByBlankType;
    }
    private String generateTransferOrderCode(Integer toWarehouseId) {
        TransferWarehouse warehouse = transferWarehouseRepository.findByIdAndDeletedIs(toWarehouseId, 0)
                .orElseThrow(() -> new ApplicationException("Warehouse not found with ID: " + toWarehouseId));

        String glCode = warehouse.getGlCode();
        LocalDateTime now = LocalDateTime.now();
        String month = String.format("%02d", now.getMonthValue());
        String year = String.valueOf(now.getYear());
        String prefix = "DN." + month + "." + year + "." + glCode + ".";

        Optional<TransferTransferOrder> lastOrder = transferOrderRequestRepository
                .findFirstByCodeStartingWithOrderByCodeDesc(prefix);
        int sequenceNumber = lastOrder.map(order -> Integer.parseInt(order.getCode().substring(order.getCode().lastIndexOf(".") + 1)) + 1).orElse(1);
        String sequence = String.format("%05d", sequenceNumber);

        return prefix + sequence;
    }


    long MINIMUM_INTERVAL_MS = 150; // 0.1 giây = 100ms
    private String normalizePrintLocation(String location) {
        if (location == null) return "";
        return location.toUpperCase().replace(" ", "");
    }
    private static final Map<String, String> PRINT_LOCATION_MAP = new HashMap<>();
    static {
        PRINT_LOCATION_MAP.put("In HO", "CM019.001");
        PRINT_LOCATION_MAP.put("In OUTSOURCE", "CM019.002");
        PRINT_LOCATION_MAP.put("In Smartbank", "CM019.003");
    }
    @Override
    @Transactional
    public List<NormalCardImportDTO> saveManualTransferRequest(List<NormalCardImportDTO> dtos, Integer transferOrderId) {
        Object lock = LOCKS.computeIfAbsent(transferOrderId, k -> new Object());

        /// VALIDATE MAX LENGTHHHHHHHHHHHHHHHHHHHH
        validateMaxLength(dtos);
        synchronized (lock) {
            long currentTime = System.currentTimeMillis();
            Long lastProcessed = LAST_PROCESSED_TIMES.get(transferOrderId);
            if (lastProcessed != null && (currentTime - lastProcessed) < MINIMUM_INTERVAL_MS) {
                logger.warn("Rate limit exceeded for transferOrderId {}: Request too close to previous ({}ms)",
                        transferOrderId, currentTime - lastProcessed);
                throw new ApplicationException("Yêu cầu cho id phiếu " + transferOrderId +
                        " quá gần nhau, cần cách ít nhất 0.15 giây");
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
            List<String> finalCodeTiepQuy = codeTiepQuy;

            try {
                if (dtos.isEmpty()) {
                    return new ArrayList<>();
                }

                Optional<TransferTransferOrder> transferOrderOpt = transferOrderRepository.findByTransferOrderIdWithLock(transferOrderId);
                if (transferOrderOpt.isEmpty()) {
                    throw new ApplicationException("Transfer order not found with ID: " + transferOrderId);
                }
                TransferTransferOrder transferOrder = transferOrderOpt.get();

                if (transferOrder.getStatus() != 1 && transferOrder.getStatus() != 3) {
                    throw new ApplicationException("Trạng thái bản ghi không được thêm/sửa");
                }
                Integer fromWarehouseId = transferOrder.getFromWarehouseId();
                if (fromWarehouseId == null) {
                    throw new ApplicationException("Không tìm thấy thông tin kho nguồn (fromWarehouseId)");
                }

                // Loop 1: Validate và build net change maps
                Map<String, Long> categoryNetChange = new HashMap<>();
                Map<String, Long> groupNetChange = new HashMap<>();
                Map<String, List<PrintMaterialCommodityConfigDetail>> groupPrintMaterials = new HashMap<>();
                Set<String> validPrintLocations = Set.of("In HO", "In OUTSOURCE", "In Smartbank");
                record CardIdInfo(int index, String categoryCode) {}
                // Lưu thông tin cardId để kiểm tra trùng trong file
                Map<String, List<CardIdInfo>> cardIdInfos = new HashMap<>();

                // Lớp phụ để lưu thông tin cardId

                for (NormalCardImportDTO dto : dtos) {
                    // Validate DTO
                    if (dto.getCardId() == null || dto.getCardId().isEmpty() || dto.getCardId().isBlank()) {
                        throw new ApplicationException("ID thẻ không được để trống tại dòng " + dto.getIndex());
                    } else if (!dto.getCardId().matches("\\d+")) {
                        throw new ApplicationException("ID thẻ chỉ được chứa ký tự số tại dòng " + dto.getIndex());
                    }
                    if (dto.getPrintLocation() == null || dto.getPrintLocation().isEmpty() || dto.getPrintLocation().isBlank()) {
                        throw new ApplicationException("Nơi in không được để trống tại dòng " + dto.getIndex());
                    }
                    String newPrintLocation = dto.getPrintLocation();
                    if (!validPrintLocations.contains(newPrintLocation)) {
                        throw new ApplicationException("Nơi in không hợp lệ: " + newPrintLocation + " tại dòng " + dto.getIndex());
                    }
                    if (dto.getIssuingBranchCode() == null || dto.getIssuingBranchCode().isEmpty() || dto.getIssuingBranchCode().isBlank()) {
                        throw new ApplicationException("Tên CNPH không được để trống tại dòng " + dto.getIndex());
                    }
                    if (dto.getAnnualFee() == null) {
                        dto.setAnnualFee("");
                    }
                    if (dto.getLimitAmount() == null) {
                        dto.setLimitAmount(BigDecimal.ZERO);
                    }
                    if (dto.getIssuanceFee() == null) {
                        dto.setIssuanceFee("");
                    }
                    if (dto.getOriginalCardPrice() == null) {
                        dto.setOriginalCardPrice(BigDecimal.ZERO);
                    }
                    if (dto.getNewCardPrice() == null) {
                        dto.setNewCardPrice(BigDecimal.ZERO);
                    }
                    if (dto.getLimitAmount().compareTo(BigDecimal.ZERO) < 0 ||
                            dto.getOriginalCardPrice().compareTo(BigDecimal.ZERO) < 0 ||
                            dto.getNewCardPrice().compareTo(BigDecimal.ZERO) < 0) {
                        throw new ApplicationException("Các trường hạn mức, phí phát hành, phí thường niên, giá bán thẻ gốc, giá bán thẻ mới không được nhỏ hơn 0 tại dòng " + dto.getIndex());
                    }
                    // Kiểm tra TE66
                    WhCommodityTypeCategoryProjection projection = findByTE66(convertDtoToRequest(dto));
                    if (projection == null) {
                        throw new ApplicationException("Không tìm thấy danh mục hàng hóa tại dòng: " + dto.getIndex());
                    }
                    String newCategoryCode = projection.getCode();

                    // Lưu thông tin cardId để kiểm tra trùng trong file
                    String cardId = dto.getCardId();
                    cardIdInfos.computeIfAbsent(cardId, k -> new ArrayList<>())
                            .add(new CardIdInfo(dto.getIndex(), newCategoryCode));

                    // Check duplicate tempTag in database
                    List<TransferTransferDetail> existingDetails = transferDetailRepository.findByTempTagAndDeleted(cardId, 0);
                    if (!existingDetails.isEmpty()) {
                        for (TransferTransferDetail existing : existingDetails) {
                            if (Objects.equals(existing.getTransferDetailsId(), dto.getTransferDetailId())) {
                                continue;
                            }
//                            if (!Objects.equals(newCategoryCode, TIEP_QUY) || !Objects.equals(existing.getCode(), TIEP_QUY)) {
                            if (!finalCodeTiepQuy.contains(newCategoryCode) || !finalCodeTiepQuy.contains(existing.getCode())) {
                                Optional<TransferTransferOrder> transferOrderOpt1 = transferOrderRepository.findByTransferOrderIdWithLock(existing.getTransferOrderId());
                                TransferTransferOrder transferOrder1 = transferOrderOpt1.get();
                                throw new ApplicationException("Id thẻ " + cardId + " đã tồn tại cho mã phiếu: " + transferOrder1.getCode() + " tại dòng " + dto.getIndex());
                            }
                        }
                    }

                    String newDbPrintLocation = PRINT_LOCATION_MAP.get(newPrintLocation);
                    if (newDbPrintLocation == null) {
                        throw new ApplicationException("Nơi in không hợp lệ trong ánh xạ: " + newPrintLocation + " tại dòng " + dto.getIndex());
                    }
                    String newGroupKey = newCategoryCode + "|" + newDbPrintLocation;

                    if (dto.getTransferDetailId() == null) {
                        // Create: +1 cho new category và new group
                        categoryNetChange.merge(newCategoryCode, 1L, Long::sum);
                        groupNetChange.merge(newGroupKey, 1L, Long::sum);
                    } else {
                        // Update: Lấy old detail
                        TransferTransferDetail existingDetail = transferDetailRepository
                                .findById(dto.getTransferDetailId())
                                .orElseThrow(() -> new ApplicationException("Không tìm thấy chi tiết : " + dto.getTransferDetailId() + " tại dòng " + dto.getIndex()));
                        String oldCategoryCode = existingDetail.getCode();
                        String oldPrintLocation = existingDetail.getLocation() != null ? existingDetail.getLocation() : "";
                        String oldDbPrintLocation = PRINT_LOCATION_MAP.getOrDefault(oldPrintLocation, "");
                        if (oldDbPrintLocation.isEmpty() && !oldPrintLocation.isEmpty()) {
                            throw new ApplicationException("Nơi in trong DB không hợp lệ: " + oldPrintLocation + " cho transferDetailId: " + dto.getTransferDetailId() + " tại dòng " + dto.getIndex());
                        }
                        String oldGroupKey = oldDbPrintLocation.isEmpty() ? oldCategoryCode : oldCategoryCode + "|" + oldDbPrintLocation;

                        // -1 từ old, +1 vào new
                        categoryNetChange.merge(oldCategoryCode, -1L, Long::sum);
                        categoryNetChange.merge(newCategoryCode, 1L, Long::sum);
                        if (!oldDbPrintLocation.isEmpty()) {
                            groupNetChange.merge(oldGroupKey, -1L, Long::sum);
                        }
                        groupNetChange.merge(newGroupKey, 1L, Long::sum);
                    }

                    // Lưu print materials cho group
                    if (!groupPrintMaterials.containsKey(newGroupKey)) {
                        List<PrintMaterialCommodityConfigDetail> pms = printMaterialCommodityConfigDetailRepository
                                .findByCommodityCodeAndPrintLocation(newCategoryCode, newDbPrintLocation);
                        if (pms.isEmpty()) {
                            logger.warn("No print materials found for groupKey: {} (categoryCode: {}, dbPrintLocation: {})",
                                    newGroupKey, newCategoryCode, newDbPrintLocation);
                        }
                        groupPrintMaterials.put(newGroupKey, pms);
                    }
                }

                // Kiểm tra trùng cardId trong file
                List<String> duplicates = new ArrayList<>();
                for (Map.Entry<String, List<CardIdInfo>> entry : cardIdInfos.entrySet()) {
                    List<CardIdInfo> infos = entry.getValue();
                    if (infos.size() > 1) {
                        boolean allTiepQuy = infos.stream().allMatch(info -> finalCodeTiepQuy.contains(info.categoryCode()));
                        if (!allTiepQuy) {
                            CardIdInfo firstInfo = infos.get(0);

                            List<Integer> duplicateIndexes = infos.stream()
                                    .map(CardIdInfo::index)
                                    .filter(idx -> !idx.equals(firstInfo.index()))
                                    .toList();

                            if (!duplicateIndexes.isEmpty()) {
                                String log = "ID thẻ " + entry.getKey() +
                                        " tại dòng " + firstInfo.index() +
                                        " trùng với dòng " + duplicateIndexes;
                                duplicates.add(log);
                            }
                        }

                    }
                }
                if (CollectionUtils.isNotEmpty(duplicates)) {
                    throw new ApplicationException(Strings.join(duplicates,';'));
                }

                // Kiểm tra tồn kho hàng hóa chính
                for (Map.Entry<String, Long> entry : categoryNetChange.entrySet()) {
                    String categoryCode = entry.getKey();
                    Long netChange = entry.getValue();
                    Long totalRequestedQuantity = transferDetailRepository.calcQuantityByTransfer(Long.valueOf(transferOrderId), categoryCode);
                    if (totalRequestedQuantity == null) totalRequestedQuantity = 0L;
                    Long remainingInventory = transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, categoryCode);
                    if (remainingInventory == null) remainingInventory = 0L;

                    Long newTotal = totalRequestedQuantity + netChange;
                    if (newTotal < 0) {
                        throw new ApplicationException("Số lượng âm không hợp lệ cho mã hàng hóa: " + categoryCode);
                    }
                    if (newTotal > remainingInventory) {
                        throw new ApplicationException("Tổng số lượng yêu cầu mới (" + newTotal +
                                ") vượt quá số lượng tồn kho (" + remainingInventory + ") cho  hàng hóa: "
                                + getNameByCode(categoryCode) + "(" + categoryCode + ")" )  ;
                    }
                }

                // Kiểm tra tồn kho ấn phẩm
                Map<String, Long> printMaterialTotalDemand = new HashMap<>();
                for (Map.Entry<String, Long> entry : groupNetChange.entrySet()) {
                    String groupKey = entry.getKey();
                    Long netChange = entry.getValue();
                    String[] parts = groupKey.split("\\|");
                    String categoryCode = parts[0];
                    String dbPrintLocation = parts.length > 1 ? parts[1] : "";
                    String printLocation = null;
                    for (Map.Entry<String, String> mapEntry : PRINT_LOCATION_MAP.entrySet()) {
                        if (mapEntry.getValue().equals(dbPrintLocation)) {
                            printLocation = mapEntry.getKey();
                            break;
                        }
                    }

                    if (dbPrintLocation.isEmpty() || printLocation == null) {
                        logger.warn("Skipping print material check for groupKey: {} due to missing or invalid dbPrintLocation", groupKey);
                        continue;
                    }

                    Long totalGroupQuantity = transferDetailRepository.calcQuantityByTransferAndCategoryAndPrintLocation(
                            Long.valueOf(transferOrderId), categoryCode, printLocation);
                    if (totalGroupQuantity == null) totalGroupQuantity = 0L;
                    Long newTotalGroup = totalGroupQuantity + netChange;
                    if (newTotalGroup < 0) {
                        throw new ApplicationException("Số lượng âm không hợp lệ cho group: " + groupKey);
                    }

                    List<PrintMaterialCommodityConfigDetail> pms = groupPrintMaterials.getOrDefault(groupKey, Collections.emptyList());
                    if (pms.isEmpty()) {
                        logger.warn("No print materials configured for groupKey: {} (categoryCode: {}, dbPrintLocation: {})",
                                groupKey, categoryCode, dbPrintLocation);
                        continue;
                    }

                    for (PrintMaterialCommodityConfigDetail pm : pms) {
                        BigDecimal newTotalPMBD = BigDecimal.valueOf(newTotalGroup).multiply(pm.getRatio()).setScale(0, RoundingMode.HALF_UP);
                        Long newTotalPM = newTotalPMBD.longValue();
                        printMaterialTotalDemand.merge(pm.getCommodityCode52(), newTotalPM, Long::sum);
                    }
                }

                // Kiểm tra tổng số lượng ấn phẩm so với tồn kho
                for (Map.Entry<String, Long> entry : printMaterialTotalDemand.entrySet()) {
                    String commodityCode52 = entry.getKey();
                    Long totalDemand = entry.getValue();
                    Long remainingInventoryPM = transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, commodityCode52);
                    if (remainingInventoryPM == null) remainingInventoryPM = 0L;

                    if (totalDemand > remainingInventoryPM) {
                        // Tìm danh sách hàng hóa (categoryCode) có sử dụng ấn phẩm này
                        List<String> linkedCategoryCodes = groupPrintMaterials.entrySet().stream()
                                .filter(e -> e.getValue().stream().anyMatch(pm -> pm.getCommodityCode52().equals(commodityCode52)))
                                .map(e -> e.getKey().split("\\|")[0]) // lấy categoryCode từ groupKey
                                .distinct()
                                .toList();

                        String categoryInfo = linkedCategoryCodes.isEmpty()
                                ? ""
                                : " thuộc hàng hóa: " + linkedCategoryCodes.stream()
                                .map(code -> getNameByCode(code) + "(" + code + ")")
                                .collect(Collectors.joining(", "));

                        throw new ApplicationException("Tổng số lượng yêu cầu mới (" + totalDemand +
                                ") vượt quá số lượng tồn kho (" + remainingInventoryPM + ") cho ấn phẩm đi kèm: "
                                + getNameByCode(commodityCode52) + "(" + commodityCode52 + ")" + categoryInfo);
                    }
                }


                // Loop 2: Create/update
                List<TransferTransferDetail> detailsToSave = new ArrayList<>();
                List<TransferInfo> infosToSave = new ArrayList<>();
                List<NormalCardImportDTO> savedDtos = new ArrayList<>();

                for (NormalCardImportDTO dto : dtos) {
                    TransferTransferDetail detail;
                    TransferInfo info;

                    WhCommodityTypeCategoryProjection projection = findByTE66(convertDtoToRequest(dto));
                    String printLocation = dto.getPrintLocation();

                    if (dto.getTransferDetailId() != null) {
                        detail = transferDetailRepository.findById(dto.getTransferDetailId())
                                .orElseThrow(() -> new ApplicationException("Không tìm thấy chi tiết với ID: " + dto.getTransferDetailId() + " tại dòng " + dto.getIndex()));
                        updateDetailFromDto(detail, dto, projection);
                        detail.setCode(projection.getCode());
                        detail.setLocation(printLocation);

                        info = transferInfoRepository.findByTransferDetailsID(dto.getTransferDetailId())
                                .orElseThrow(() -> new ApplicationException("Không tìm thấy info với ID: " + dto.getTransferDetailId() + " tại dòng " + dto.getIndex()));
                        updateInfoFromDto(info, dto);
                    } else {
                        detail = createDetailFromDto(dto, transferOrderId, projection);
                        detail.setCode(projection.getCode());
                        detail.setLocation(printLocation);
                        info = createInfoFromDto(dto, null);
                    }

                    detailsToSave.add(detail);
                    infosToSave.add(info);
                    savedDtos.add(dto);
                }

                if (!detailsToSave.isEmpty()) {
                    List<TransferTransferDetail> savedDetails = transferDetailRepository.saveAll(detailsToSave);
                    for (int i = 0; i < savedDetails.size(); i++) {
                        if (infosToSave.get(i).getTransferDetailsID() == null) {
                            infosToSave.get(i).setTransferDetailsID(savedDetails.get(i).getTransferDetailsId());
                        }
                        savedDtos.get(i).setTransferDetailId(savedDetails.get(i).getTransferDetailsId());
                    }
                    transferInfoRepository.saveAll(infosToSave);

                    TransferTransferOrder order = transferOrderRequestRepository
                            .findByTransferOrderId(transferOrderId)
                            .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu đề nghị"));
                }

                return savedDtos;
            } finally {
                LAST_PROCESSED_TIMES.put(transferOrderId, System.currentTimeMillis());
            }
        }
    }
    @Override
    @Transactional
    public List<HiCardImportDTO> saveManualHiCardRequest(List<HiCardImportDTO> dtos, Integer transferOrderId) {
        // Lấy hoặc tạo khóa đồng bộ cho transferOrderId
        Object lock = LOCKS_HI.computeIfAbsent(transferOrderId, k -> new Object());

        /// VALIDATE MAX LENGTHHHHHHHHHHHHHHHHHHHH
        validateMaxLengthHiCard(dtos);
        synchronized (lock) {
            // Rate limiting: Kiểm tra thời gian xử lý cuối cùng
            long currentTime = System.currentTimeMillis();
            Long lastProcessed = LAST_PROCESSED_TIMES_HI.get(transferOrderId);
            if (lastProcessed != null && (currentTime - lastProcessed) < MINIMUM_INTERVAL_MS) {
                logger.warn("Rate limit exceeded for transferOrderId {}: Request too close to previous ({}ms)",
                        transferOrderId, currentTime - lastProcessed);
                throw new ApplicationException("Yêu cầu cho id phiếu " + transferOrderId +
                        " quá gần nhau, cần cách ít nhất 0.1 giây");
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
            List<String> finalCodeTiepQuy = codeTiepQuy;

            try {
                if (dtos.isEmpty()) {
                    return new ArrayList<>();
                }

                Optional<TransferTransferOrder> transferOrder = transferOrderRepository.findByTransferOrderIdAndDeleted(transferOrderId, 0);
                Integer fromWarehouseId = 0;
                if (transferOrder.isPresent()) {
                    fromWarehouseId = transferOrder.get().getFromWarehouseId();
                }
                if (fromWarehouseId == 0) {
                    throw new ApplicationException("Không tìm thấy thông tin kho nguồn (fromWarehouseId)");
                }

                if (transferOrder.get().getStatus() != 1 && transferOrder.get().getStatus() != 3) {
                    throw new ApplicationException("Trạng thái bản ghi không được thêm/sửa");
                }
                record CardIdInfo(int index, String sheetName, String categoryCode) {}

                // Loop 1: Validate và build net change maps
                Map<String, Long> categoryNetChange = new HashMap<>();
                Map<String, Long> groupNetChange = new HashMap<>();
                Map<String, List<PrintMaterialCommodityConfigDetail>> groupPrintMaterials = new HashMap<>();
                Set<String> validPrintLocations = Set.of("In HO", "In OUTSOURCE", "In Smartbank");
                // Lưu thông tin cardId để kiểm tra trùng trong file
                Map<String, List<CardIdInfo>> cardIdInfos = new HashMap<>();

                // Lớp phụ để lưu thông tin cardId

                for (HiCardImportDTO dto : dtos) {
                    // Validate DTO
                    if (dto.getCardId() == null || dto.getCardId().isEmpty() || dto.getCardId().isBlank()) {
                        throw new ApplicationException("ID thẻ không được để trống tại dòng " + dto.getIndex());
                    }
                    if (!dto.getCardId().matches("\\d+")) {
                        throw new ApplicationException("ID thẻ chỉ được chứa ký tự số tại dòng " + dto.getIndex());
                    }
                    if (dto.getBlankType() == null || dto.getBlankType().isEmpty() || dto.getBlankType().isBlank()) {
                        throw new ApplicationException("Phôi thẻ không được để trống tại dòng " + dto.getIndex());
                    }
                    if (dto.getPrintLocation() == null || dto.getPrintLocation().isEmpty() || dto.getPrintLocation().isBlank()) {
                        throw new ApplicationException("Nơi in không được để trống tại dòng " + dto.getIndex());
                    }
                    String newPrintLocation = dto.getPrintLocation();
                    if (!validPrintLocations.contains(newPrintLocation)) {
                        throw new ApplicationException("Nơi in không hợp lệ: " + newPrintLocation + " tại dòng " + dto.getIndex());
                    }

                    // Kiểm tra danh mục hàng hóa
                    TransferCommodityTypeCategory category = findCommodityTypeByNameCardPortal(dto.getBlankType());
                    if (category == null) {
                        throw new ApplicationException("Không tìm thấy danh mục hàng hóa với NameCardPortal='" + dto.getBlankType() + "' tại dòng " + dto.getIndex());
                    }
                    String newCategoryCode = category.getCode();

                    // Lưu thông tin cardId để kiểm tra trùng trong file
                    String cardId = dto.getCardId();
                    cardIdInfos.computeIfAbsent(cardId, k -> new ArrayList<>())
                            .add(new CardIdInfo(dto.getIndex(), dto.getSheetName(), newCategoryCode));

                    // Check duplicate tempTag in database
                    List<TransferTransferDetail> existingDetails = transferDetailRepository.findByTempTagAndDeleted(cardId, 0);
                    if (!existingDetails.isEmpty()) {
                        for (TransferTransferDetail existing : existingDetails) {
                            if (Objects.equals(existing.getTransferDetailsId(), dto.getTransferDetailId())) {
                                continue;
                            }
//                            if (!Objects.equals(newCategoryCode, TIEP_QUY) || !Objects.equals(existing.getCode(), TIEP_QUY)) {
                            if (!finalCodeTiepQuy.contains(newCategoryCode) || !finalCodeTiepQuy.contains(existing.getCode())) {
                                Optional<TransferTransferOrder> transferOrderOpt1 = transferOrderRepository.findByTransferOrderIdWithLock(existingDetails.getFirst().getTransferOrderId());
                                TransferTransferOrder transferOrder1 = transferOrderOpt1.get();
                                throw new ApplicationException("Id thẻ " + cardId + " đã tồn tại cho mã phiếu: " + transferOrder1.getCode()  + " tại dòng " + dto.getIndex());
                            }
                        }
                    }

                    String newDbPrintLocation = PRINT_LOCATION_MAP.get(newPrintLocation);
                    if (newDbPrintLocation == null) {
                        throw new ApplicationException("Nơi in không hợp lệ trong ánh xạ: " + newPrintLocation + " tại dòng " + dto.getIndex());
                    }
                    String newGroupKey = newCategoryCode + "|" + newDbPrintLocation;

                    if (dto.getTransferDetailId() == null) {
                        // Create: +1 cho new category và new group
                        categoryNetChange.merge(newCategoryCode, 1L, Long::sum);
                        groupNetChange.merge(newGroupKey, 1L, Long::sum);
                    } else {
                        // Update: Lấy old detail
                        TransferTransferDetail existingDetail = transferDetailRepository
                                .findById(dto.getTransferDetailId())
                                .orElseThrow(() -> new ApplicationException("Transfer detail not found with ID: " + dto.getTransferDetailId() + " tại dòng " + dto.getIndex()));
                        String oldCategoryCode = existingDetail.getCode();
                        String oldPrintLocation = existingDetail.getLocation() != null ? existingDetail.getLocation() : "";
                        String oldDbPrintLocation = PRINT_LOCATION_MAP.getOrDefault(oldPrintLocation, "");
                        if (oldDbPrintLocation.isEmpty() && !oldPrintLocation.isEmpty()) {
                            throw new ApplicationException("Nơi in trong DB không hợp lệ: " + oldPrintLocation + " cho transferDetailId: " + dto.getTransferDetailId() + " tại dòng " + dto.getIndex());
                        }
                        String oldGroupKey = oldDbPrintLocation.isEmpty() ? oldCategoryCode : oldCategoryCode + "|" + oldDbPrintLocation;

                        // -1 từ old, +1 vào new
                        categoryNetChange.merge(oldCategoryCode, -1L, Long::sum);
                        categoryNetChange.merge(newCategoryCode, 1L, Long::sum);
                        if (!oldDbPrintLocation.isEmpty()) {
                            groupNetChange.merge(oldGroupKey, -1L, Long::sum);
                        }
                        groupNetChange.merge(newGroupKey, 1L, Long::sum);
                    }

                    // Lưu print materials cho group
                    if (!groupPrintMaterials.containsKey(newGroupKey)) {
                        List<PrintMaterialCommodityConfigDetail> pms = printMaterialCommodityConfigDetailRepository
                                .findByCommodityCodeAndPrintLocation(newCategoryCode, newDbPrintLocation);
                        if (pms.isEmpty()) {
                            logger.warn("No print materials found for groupKey: {} (categoryCode: {}, dbPrintLocation: {})",
                                    newGroupKey, newCategoryCode, newDbPrintLocation);
                        }
                        groupPrintMaterials.put(newGroupKey, pms);
                    }
                }

                // Kiểm tra trùng cardId trong file
                List<String> duplicates = new ArrayList<>();
                for (Map.Entry<String, List<CardIdInfo>> entry : cardIdInfos.entrySet()) {
                    List<CardIdInfo> infos = entry.getValue();
                    if (infos.size() > 1) {
                        boolean allTiepQuy = infos.stream().allMatch(info -> finalCodeTiepQuy.contains(info.categoryCode()));
                        if (!allTiepQuy) {
                            CardIdInfo firstInfo = infos.get(0);
                            StringBuilder log = new StringBuilder("ID thẻ " + entry.getKey() +
                                    " tại dòng " + firstInfo.index() + " trùng với dòng ");
                            for (int i = 1; i < infos.size(); i++) {
                                CardIdInfo duplicateInfo = infos.get(i);
                                log.append(duplicateInfo.index()).append(", ");
                            }
                            duplicates.add(log.toString());
                        }
                    }
                }
                if (CollectionUtils.isNotEmpty(duplicates)) {
                    throw new ApplicationException(Strings.join(duplicates,';'));
                }

                // Kiểm tra tồn kho hàng hóa chính
                for (Map.Entry<String, Long> entry : categoryNetChange.entrySet()) {
                    String categoryCode = entry.getKey();
                    Long netChange = entry.getValue();
                    Long totalRequestedQuantity = transferDetailRepository.calcQuantityByTransfer(Long.valueOf(transferOrderId), categoryCode);
                    if (totalRequestedQuantity == null) totalRequestedQuantity = 0L;
                    Long remainingInventory = transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, categoryCode);
                    if (remainingInventory == null) remainingInventory = 0L;

                    Long newTotal = totalRequestedQuantity + netChange;
                    if (newTotal < 0) {
                        throw new ApplicationException("Số lượng âm không hợp lệ cho mã hàng hóa: " + categoryCode);
                    }
                    if (newTotal > remainingInventory) {
                        throw new ApplicationException("Tổng số lượng yêu cầu mới (" + newTotal +
                                ") vượt quá số lượng tồn kho (" + remainingInventory + ") cho  hàng hóa: "
                                + getNameByCode(categoryCode) + "(" + categoryCode + ")" )  ;
                    }
                }

                // Kiểm tra tồn kho ấn phẩm
                Map<String, Long> printMaterialTotalDemand = new HashMap<>();
                for (Map.Entry<String, Long> entry : groupNetChange.entrySet()) {
                    String groupKey = entry.getKey();
                    Long netChange = entry.getValue();
                    String[] parts = groupKey.split("\\|");
                    String categoryCode = parts[0];
                    String dbPrintLocation = parts.length > 1 ? parts[1] : "";
                    String printLocation = null;
                    for (Map.Entry<String, String> mapEntry : PRINT_LOCATION_MAP.entrySet()) {
                        if (mapEntry.getValue().equals(dbPrintLocation)) {
                            printLocation = mapEntry.getKey();
                            break;
                        }
                    }

                    if (dbPrintLocation.isEmpty() || printLocation == null) {
                        logger.warn("Skipping print material check for groupKey: {} due to missing or invalid dbPrintLocation", groupKey);
                        continue;
                    }

                    Long totalGroupQuantity = transferDetailRepository.calcQuantityByTransferAndCategoryAndPrintLocation(
                            Long.valueOf(transferOrderId), categoryCode, printLocation);
                    if (totalGroupQuantity == null) totalGroupQuantity = 0L;
                    Long newTotalGroup = totalGroupQuantity + netChange;
                    if (newTotalGroup < 0) {
                        throw new ApplicationException("Số lượng âm không hợp lệ cho group: " + groupKey);
                    }

                    List<PrintMaterialCommodityConfigDetail> pms = groupPrintMaterials.getOrDefault(groupKey, Collections.emptyList());
                    if (pms.isEmpty()) {
                        logger.warn("No print materials configured for groupKey: {} (categoryCode: {}, dbPrintLocation: {})",
                                groupKey, categoryCode, dbPrintLocation);
                        continue;
                    }

                    for (PrintMaterialCommodityConfigDetail pm : pms) {
                        BigDecimal newTotalPMBD = BigDecimal.valueOf(newTotalGroup).multiply(pm.getRatio()).setScale(0, RoundingMode.HALF_UP);
                        Long newTotalPM = newTotalPMBD.longValue();
                        printMaterialTotalDemand.merge(pm.getCommodityCode52(), newTotalPM, Long::sum);
                    }
                }

                // Kiểm tra tổng số lượng ấn phẩm so với tồn kho
                for (Map.Entry<String, Long> entry : printMaterialTotalDemand.entrySet()) {
                    String commodityCode52 = entry.getKey();
                    Long totalDemand = entry.getValue();
                    Long remainingInventoryPM = transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, commodityCode52);
                    if (remainingInventoryPM == null) remainingInventoryPM = 0L;

                    if (totalDemand > remainingInventoryPM) {
                        // Tìm danh sách hàng hóa (categoryCode) có sử dụng ấn phẩm này
                        List<String> linkedCategoryCodes = groupPrintMaterials.entrySet().stream()
                                .filter(e -> e.getValue().stream().anyMatch(pm -> pm.getCommodityCode52().equals(commodityCode52)))
                                .map(e -> e.getKey().split("\\|")[0]) // lấy categoryCode từ groupKey
                                .distinct()
                                .collect(Collectors.toList());

                        String categoryInfo = linkedCategoryCodes.isEmpty()
                                ? ""
                                : " thuộc hàng hóa: " + linkedCategoryCodes.stream()
                                .map(code -> getNameByCode(code) + "(" + code + ")")
                                .collect(Collectors.joining(", "));

                        throw new ApplicationException("Tổng số lượng yêu cầu mới (" + totalDemand +
                                ") vượt quá số lượng tồn kho (" + remainingInventoryPM + ") cho ấn phẩm đi kèm: "
                                + getNameByCode(commodityCode52) + "(" + commodityCode52 + ")" + categoryInfo);
                    }
                }


                // Loop 2: Create/update
                List<TransferTransferDetail> detailsToSave = new ArrayList<>();
                List<TransferInfo> infosToSave = new ArrayList<>();
                List<HiCardImportDTO> savedDtos = new ArrayList<>();

                for (HiCardImportDTO dto : dtos) {
                    TransferTransferDetail detail;
                    TransferInfo info;

                    TransferCommodityTypeCategory category = findCommodityTypeByNameCardPortal(dto.getBlankType());
                    if(category == null){
                        throw new ApplicationException("Không tìm thấy hàng hóa với loại phôi: " +dto.getBlankType() );
                    }
                    String printLocation = dto.getPrintLocation();

                    if (dto.getTransferDetailId() != null) {
                        detail = transferDetailRepository.findById(dto.getTransferDetailId())
                                .orElseThrow(() -> new ApplicationException("Transfer detail not found with ID: " + dto.getTransferDetailId() + " tại dòng " + dto.getIndex()));
                        updateDetailFromHiCardDto(detail, dto, category);
                        detail.setCode(category.getCode());
                        detail.setLocation(printLocation);

                        info = transferInfoRepository.findByTransferDetailsID(dto.getTransferDetailId())
                                .orElseThrow(() -> new ApplicationException("Transfer info not found for detail ID: " + dto.getTransferDetailId() + " tại dòng " + dto.getIndex()));
                        updateInfoFromHiCardDto(info, dto);
                    } else {
                        detail = createDetailFromHiCardDto(dto, transferOrderId, category);
                        detail.setCode(category.getCode());
                        detail.setLocation(printLocation);
                        info = createInfoFromHiCardDto(dto, null);
                    }

                    detailsToSave.add(detail);
                    infosToSave.add(info);
                    savedDtos.add(dto);
                }

                if (!detailsToSave.isEmpty()) {
                    List<TransferTransferDetail> savedDetails = transferDetailRepository.saveAll(detailsToSave);
                    for (int i = 0; i < savedDetails.size(); i++) {
                        if (infosToSave.get(i).getTransferDetailsID() == null) {
                            infosToSave.get(i).setTransferDetailsID(savedDetails.get(i).getTransferDetailsId());
                            savedDtos.get(i).setTransferDetailId(savedDetails.get(i).getTransferDetailsId());
                        }
                    }
                    transferInfoRepository.saveAll(infosToSave);
                    TransferTransferOrder order = transferOrderRequestRepository
                            .findByTransferOrderId(transferOrderId)
                            .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu đề nghị"));
                }

                return savedDtos;
            } finally {
                LAST_PROCESSED_TIMES_HI.put(transferOrderId, System.currentTimeMillis());
                if (LAST_PROCESSED_TIMES_HI.containsKey(transferOrderId)) {
                    LOCKS_HI.remove(transferOrderId, lock);
                }
            }
        }
    }


    //huydq
    @Override
    public WhCommodityTypeCategoryProjection findByTE66(FindTE66Request findTE66Request) {
        WhCommodityTypeCategoryProjection projection = transferDetailRepository.findByTE66(
                findTE66Request.getProductType(),
                findTE66Request.getCardRank(),
                findTE66Request.getCardBlank(),
                findTE66Request.getBlankType()
        );

        if (projection == null) {
            log.warn("Không tìm thấy danh mục hàng hóa với ProductTypeTE66='{}', CardRankTE66='{}', CardBlankTE66='{}', BlankTypeTE66='{}'",
                    findTE66Request.getProductType(), findTE66Request.getCardRank(), findTE66Request.getCardBlank(), findTE66Request.getBlankType());
            return null;
        }
        return projection;
    }

    //huydq
    private FindTE66Request convertDtoToRequest(NormalCardImportDTO dto){
        FindTE66Request findTE66Request = new FindTE66Request();
        findTE66Request.setProductType(dto.getProductType());
        findTE66Request.setCardRank(dto.getCardRank());
        findTE66Request.setCardBlank(dto.getCardBlank());
        findTE66Request.setBlankType(dto.getBlankType());
        return findTE66Request;
    }
    private void updateDetailFromDto(TransferTransferDetail detail, NormalCardImportDTO dto,
                                     WhCommodityTypeCategoryProjection projection) {

        detail.setCommodityTypeCategoryId(projection.getCommodityTypeCategoryID());
        detail.setCode(projection.getCode());
        detail.setName(projection.getName());
        detail.setNameCardPortal(projection.getNameCardPortal());
        detail.setTempTag(dto.getCardId());
        detail.setQuantityOrder(1);
        detail.setReceivingUnits(dto.getReceivingBranch());
        detail.setIssuingUnits(dto.getIssuingBranch());
        detail.setCodeReceivingUnits(dto.getReceivingBranchCode());
        detail.setCodeIssuingUnits(dto.getIssuingBranchCode());
        detail.setLocation(dto.getPrintLocation());
    }

    private void updateInfoFromDto(TransferInfo info, NormalCardImportDTO dto) {
        info.setCustomerName(dto.getCustomerName());
        info.setLevelPID(dto.getDocId());
        info.setCustomerCode(dto.getCustomerCode());
        info.setEmbossedName(dto.getEmbossedName());
        info.setCardNumber(dto.getCardNumber());
        info.setLimitAmount(dto.getLimitAmount());
        info.setIssuanceMethod(dto.getIssuanceMethod());
        info.setIssuanceFee(dto.getIssuanceFee());
        info.setAnnualFee(dto.getAnnualFee());
        info.setIssuanceDate(dto.getIssuanceDate());
        info.setEncryptionDate(dto.getEncryptionDate());
        info.setCardDeliveryAddress(dto.getCardDeliveryAddress());
        info.setStatus(dto.getStatus());
        info.setIssuanceChannel(dto.getIssuanceChannel());
        info.setBusinessProgram(dto.getBusinessProgram());
        info.setProfileStatus(dto.getProfileStatus());
        info.setCardType(dto.getCardType());
        info.setLinkedCardMHV(dto.getLinkedCardMHV());
        info.setLinkedCardNHL(dto.getLinkedCardNHL());
        info.setCaseID(dto.getCaseId());
        info.setOriginalCardPrice(dto.getOriginalCardPrice());
        info.setNewCardPrice(dto.getNewCardPrice());
        info.setCardSerial(dto.getSerialNumber());
    }

    private TransferTransferDetail createDetailFromDto(NormalCardImportDTO dto, Integer transferOrderId
    ,WhCommodityTypeCategoryProjection projection ) {
        if (projection == null) {
            throw new ApplicationException("Không tìm thấy danh mục hàng hóa cho bản ghi mới");
        }
        String location = dto.getPrintLocation() == null ? "In Ho": dto.getPrintLocation();
        return TransferTransferDetail.builder()
                .transferOrderId(transferOrderId)
                .commodityTypeCategoryId(projection.getCommodityTypeCategoryID())
                .code(projection.getCode())
                .name(projection.getName())
                .nameCardPortal(projection.getNameCardPortal())
                .tempTag(dto.getCardId())
                .quantityOrder(1)
                .receivingUnits(dto.getReceivingBranch())
                .issuingUnits(dto.getIssuingBranch())
                .codeReceivingUnits(dto.getReceivingBranchCode())
                .codeIssuingUnits(dto.getIssuingBranchCode())
                .location(location)
                .deleted(0)
                .transfer(false)
                .quantityTransfer(0)
                .build();
    }

    private TransferInfo createInfoFromDto(NormalCardImportDTO dto, Integer transferDetailsId) {
        return TransferInfo.builder()
                .transferDetailsID(transferDetailsId)
                .customerName(dto.getCustomerName())
                .levelPID(dto.getDocId())
                .customerCode(dto.getCustomerCode())
                .embossedName(dto.getEmbossedName())
                .cardNumber(dto.getCardNumber())
                .limitAmount(dto.getLimitAmount())
                .issuanceMethod(dto.getIssuanceMethod())
                .issuanceFee(dto.getIssuanceFee())
                .annualFee(dto.getAnnualFee())
                .issuanceDate(dto.getIssuanceDate())
                .encryptionDate(dto.getEncryptionDate())
                .cardDeliveryAddress(dto.getCardDeliveryAddress())
                .status(dto.getStatus())
                .issuanceChannel(dto.getIssuanceChannel())
                .businessProgram(dto.getBusinessProgram())
                .profileStatus(dto.getProfileStatus())
                .cardType(dto.getCardType())
                .linkedCardMHV(dto.getLinkedCardMHV())
                .linkedCardNHL(dto.getLinkedCardNHL())
                .caseID(dto.getCaseId())
                .originalCardPrice(dto.getOriginalCardPrice())
                .newCardPrice(dto.getNewCardPrice())
                .cardSerial(dto.getSerialNumber())
                .deleted(0)
                .build();
    }
//    public record FileResult(byte[] bytes, long totalRows) {}
//    public FileResult readExcel(MultipartFile file) throws IOException {
//        byte[] bytes = file.getBytes(); // đọc 1 lần duy nhất
//
//        long totalRows = 0;
//        try (InputStream is = new ByteArrayInputStream(bytes);
//             Workbook workbook = WorkbookFactory.create(is)) {
//
//            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
//                Sheet sheet = workbook.getSheetAt(i);
//                totalRows += sheet.getPhysicalNumberOfRows();
//            }
//        }
//
//        return new FileResult(bytes, totalRows);
//    }

    @Override
    @Transactional
    public ImportResultWithFile importNormalCard(MultipartFile file, Integer transferOrderId, HttpServletRequest request) throws IOException {
        Map<Integer, List<String>> rowErrorsMap = new HashMap<>();
        String clientMessageId = request.getHeader("clientMessageId");
        Utils.logMemory("ImportNormalCard - nhận request",clientMessageId);
        try {
            ExcelRowCounterStreaming.FileResult fileResult = ExcelRowCounterStreaming.readExcelStreaming(file);
            String fileName = file.getOriginalFilename();
            String token = request.getHeader("Authorization");
            String resourceCode = request.getHeader("resourceCode");
            String resourceId = request.getHeader("resourceId");
            TransferTransferOrder order = transferOrderRequestRepository
                    .findByTransferOrderId(transferOrderId)
                    .orElse(null);
            if (order == null) {
                rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("Không tìm thấy phiếu đề nghị");
                return new ImportResultWithFile("Không tìm thấy phiếu đề nghị", generateErrorFile(file, rowErrorsMap), rowErrorsMap);
            }
            Utils.logMemory("ImportNormalCard - Trước khi vào luồng ngầm",clientMessageId);
            log.info("ImportNormalCard : Chạy Import file với ID lệnh Đề nghị: " + transferOrderId
                    +" file " + file.getName()
                    +" với FILE SIZE  " + fileResult.bytes().length + " byte/"+file.getSize()/ (1024.0 * 1024.0)+" MB");
            if(fileResult.totalRows() > 101000){
                throw new ApplicationException("Hệ thống giới hạn xử lý file trên 100.000 dòng");
            }
            if(fileResult.totalRows() > 5000){
                order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_INPROCESS);
                order.setLogError(null);
                transferOrderRequestRepository.saveAndFlush(order);
                InvTransferOrderDTO dto = TransferOrderMapper.INSTANCE.toDto(order);
                // Lưu tempFile
//                Path tempFile = Files.createTempFile(clientMessageId+"import-", ".xlsx");
//                file.transferTo(tempFile.toFile());
                // truyền path
                transferFacadeService.startImportNormalCard(fileResult.bytes(),transferOrderId,
                        Utils.getCurrentUserName(), fileName, token, resourceCode, resourceId, clientMessageId);
                return new ImportResultWithFile("File đang đươc xử lý ngầm.", null, new HashMap<>(),dto);
            }
            ImportResult<NormalCardImportDTO> importResult = readExcelFileForNormalCard(file);
            validateExcelData(importResult, rowErrorsMap);
            List<NormalCardImportDTO> normalCardImportDTOS = importResult.getResults();
            rowErrorsMap.putAll(importResult.getRowErrors());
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
            List<String> finalCodeTiepQuy = codeTiepQuy;
            if (order == null) {
                rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("Không tìm thấy phiếu đề nghị");
                return new ImportResultWithFile("Không có dữ liệu hợp lệ để lưu.", generateErrorFile(file, rowErrorsMap), rowErrorsMap);
            }

            if (order.getStatus() != 1 && order.getStatus() != 3) {
                order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_FILE_ERROR);
                order.setLogError(null);
                transferOrderRequestRepository.save(order);
                rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("Trạng thái bản ghi không được import");
                return new ImportResultWithFile("Không có dữ liệu hợp lệ để lưu.", generateErrorFile(file, rowErrorsMap), rowErrorsMap);
            }

            if (!rowErrorsMap.isEmpty()) {
                order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_FILE_ERROR);
                order.setLogError(null);
                transferOrderRequestRepository.save(order);
                return new ImportResultWithFile("Import thẻ Thường thất bại.", generateErrorFile(file, rowErrorsMap), rowErrorsMap);
            }
            String result = saveTransferRequestForNormalCard(normalCardImportDTOS, transferOrderId, rowErrorsMap,
                    finalCodeTiepQuy);

            if (!rowErrorsMap.isEmpty()) {
                order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_FILE_ERROR);
                order.setLogError(null);
                transferOrderRequestRepository.save(order);
                return new ImportResultWithFile(result, generateErrorFile(file, rowErrorsMap), rowErrorsMap);
            }
            order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_DONE);
            order.setLogError(null);
            transferOrderRequestRepository.save(order);
            return new ImportResultWithFile(result, null, new HashMap<>());
        } catch (Exception e) {
            logger.error("Lỗi không mong muốn khi nhập thẻ Thường: ", e);
            rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("Lỗi hệ thống: " + e.getMessage());
            return new ImportResultWithFile("Import thẻ Thường thất bại.", generateErrorFile(file, rowErrorsMap), rowErrorsMap);
        }
    }

    @Transactional
    public String saveTransferRequestForNormalCard(List<NormalCardImportDTO> dtoList, Integer transferOrderId,
                                                   Map<Integer, List<String>> rowErrorsMap, List<String> codeTiepQuy) {

        TransferTransferOrder order = transferOrderRequestRepository
                .findByTransferOrderId(transferOrderId)
                .orElse(null);
        if (order == null) {
            rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>())
                    .add("Không tìm thấy đơn điều chuyển với ID: " + transferOrderId);
            return "Không có dữ liệu hợp lệ để lưu.";
        }

        Integer fromWarehouseId = order.getFromWarehouseId();
        if (fromWarehouseId == null) {
            rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>())
                    .add("Không tìm thấy thông tin kho nguồn (fromWarehouseId)");
            return "Không có dữ liệu hợp lệ để lưu.";
        }

        if (dtoList.isEmpty()) {
            return "Import thành công 0 bản ghi.";
        }

        Set<String> validPrintLocations = Set.of("In HO", "In OUTSOURCE", "In Smartbank");

        record CardIdInfo(int index, String categoryCode) {}

        Map<String, Long> categoryNetChange = new HashMap<>();
        Map<String, Long> groupNetChange = new HashMap<>();
        Map<String, List<CardIdInfo>> cardIdInfos = new HashMap<>();
        Map<String, List<Integer>> categoryToRows = new HashMap<>();
        Map<String, List<Integer>> groupToRows = new HashMap<>();

        List<TransferTransferDetail> detailsToSave = new ArrayList<>();
        List<TransferInfo> infosToSave = new ArrayList<>();


        List<FindTE66Request> distinctTe66Requests = new ArrayList<>();
        Set<String> existedKeys = new HashSet<>();
        for (var dto : dtoList) {
            String key = dto.getProductType()+dto.getCardRank()+dto.getCardBlank()+dto.getBlankType();;
            if (existedKeys.add(key)) { // add trả về false nếu đã tồn tại
                distinctTe66Requests.add(
                        FindTE66Request.builder()
                                .productType(dto.getProductType())
                                .cardRank(dto.getCardRank())
                                .cardBlank(dto.getCardBlank())
                                .blankType(dto.getBlankType())
                                .build()
                );
            }
        }

        Map<String, WhCommodityTypeCategoryProjection> te66Map = findByTE66Batch(distinctTe66Requests);

        List<String> allCardIds = dtoList.stream()
                .map(NormalCardImportDTO::getCardId)
                .filter(StringUtils::isNotBlank)
                .toList();
        long startCheckTag = System.nanoTime();
        Map<String, List<TransferTransferDetail>> existingDetailsByCardId = getExistingDetailsByTempTagBatch(allCardIds, codeTiepQuy);
        long endCheckTag = System.nanoTime();
        log.info("Method getExistingDetailsByTempTagBatch executed in {} ms",(endCheckTag - startCheckTag) / 1_000_000);
        System.out.println("Method getExistingDetailsByTempTagBatch executed in " + (endCheckTag - startCheckTag) / 1_000_000);
        List<Integer> allDetailIds = dtoList.stream()
                .map(NormalCardImportDTO::getTransferDetailId)
                .filter(Objects::nonNull)
                .toList();

        Map<Integer, TransferTransferDetail> existingDetailsById = getExistingDetailsByIdBatch(allDetailIds);

        Set<String> possibleCommodityCodes = te66Map.values().stream()
                .map(WhCommodityTypeCategoryProjection::getCode)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());

        Set<String> possibleDbPrintLocations = PRINT_LOCATION_MAP.values().stream()
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());

        Map<String, List<PrintMaterialCommodityConfigDetail>> printMaterialMap = getPrintMaterialConfigsBatch(
                possibleCommodityCodes, possibleDbPrintLocations);

        Set<String> allRelevantCodes = new HashSet<>(possibleCommodityCodes);
        printMaterialMap.values().stream()
                .flatMap(List::stream)
                .map(PrintMaterialCommodityConfigDetail::getCommodityCode52)
                .filter(StringUtils::isNotBlank)
                .forEach(allRelevantCodes::add);

        Map<String, String> codeToNameMap = getNameByCodeMap(allRelevantCodes);

        // validate
        //Optimizing by declare (memory)
        WhCommodityTypeCategoryProjection projection;
        List<String> rowErrors = new ArrayList<>();
        int rowIndex = 0;
        for (NormalCardImportDTO dto : dtoList) {
            rowIndex = dto.getIndex();
            rowErrors = new ArrayList<>();

            if (StringUtils.isBlank(dto.getCardId())) {
                rowErrors.add("ID thẻ không được để trống");
            } else if (!dto.getCardId().matches("\\d+")) {
                rowErrors.add("ID thẻ chỉ được chứa ký tự số");
            }

            if (StringUtils.isBlank(dto.getPrintLocation())) {
                rowErrors.add("Nơi in không được để trống");
            } else if (!validPrintLocations.contains(dto.getPrintLocation())) {
                rowErrors.add("Nơi in không hợp lệ: " + dto.getPrintLocation());
            }

            if (StringUtils.isBlank(dto.getIssuingBranchCode())) {
                rowErrors.add("Tên CNPH không được để trống");
            }

            dto.setAnnualFee(StringUtils.defaultString(dto.getAnnualFee(), ""));
            dto.setIssuanceFee(StringUtils.defaultString(dto.getIssuanceFee(), ""));
            dto.setLimitAmount(ObjectUtils.defaultIfNull(dto.getLimitAmount(), BigDecimal.ZERO));
            dto.setOriginalCardPrice(ObjectUtils.defaultIfNull(dto.getOriginalCardPrice(), BigDecimal.ZERO));
            dto.setNewCardPrice(ObjectUtils.defaultIfNull(dto.getNewCardPrice(), BigDecimal.ZERO));

            if (dto.getLimitAmount().compareTo(BigDecimal.ZERO) < 0 ||
                    dto.getOriginalCardPrice().compareTo(BigDecimal.ZERO) < 0 ||
                    dto.getNewCardPrice().compareTo(BigDecimal.ZERO) < 0) {
                rowErrors.add("Các trường hạn mức, giá bán thẻ gốc, giá bán thẻ mới không được nhỏ hơn 0");
            }

            projection = findByTE66FromMap(convertDtoToRequest(dto), te66Map);
            if (projection == null) {
                rowErrors.add("Không tìm thấy danh mục hàng hóa");
            } else {
                String newCategoryCode = projection.getCode();
                String cardId = dto.getCardId();

                cardIdInfos.computeIfAbsent(cardId, k -> new ArrayList<>())
                        .add(new CardIdInfo(rowIndex, newCategoryCode));
                categoryToRows.computeIfAbsent(newCategoryCode, k -> new ArrayList<>()).add(rowIndex);

                String newDbPrintLocation = PRINT_LOCATION_MAP.get(dto.getPrintLocation());
                if (newDbPrintLocation == null) {
                    rowErrors.add("Nơi in không hợp lệ trong ánh xạ: " + dto.getPrintLocation());
                } else {
                    String newGroupKey = newCategoryCode + "|" + newDbPrintLocation;
                    groupToRows.computeIfAbsent(newGroupKey, k -> new ArrayList<>()).add(rowIndex);

                    if (dto.getTransferDetailId() == null) {
                        categoryNetChange.merge(newCategoryCode, 1L, Long::sum);
                        groupNetChange.merge(newGroupKey, 1L, Long::sum);
                    } else {
                        TransferTransferDetail existingDetail = existingDetailsById.get(dto.getTransferDetailId());
                        if (existingDetail == null) {
                            rowErrors.add("Không tìm thấy chi tiết điều chuyển với ID: " + dto.getTransferDetailId());
                        } else {
                            String oldCategoryCode = StringUtils.defaultString(existingDetail.getCode());
                            String oldLocation = StringUtils.defaultString(existingDetail.getLocation());
                            String oldDbPrintLocation = PRINT_LOCATION_MAP.getOrDefault(oldLocation, "");

                            String oldGroupKey = StringUtils.isEmpty(oldDbPrintLocation)
                                    ? oldCategoryCode
                                    : oldCategoryCode + "|" + oldDbPrintLocation;

                            categoryNetChange.merge(oldCategoryCode, -1L, Long::sum);
                            categoryNetChange.merge(newCategoryCode, 1L, Long::sum);

                            if (StringUtils.isNotEmpty(oldDbPrintLocation)) {
                                groupNetChange.merge(oldGroupKey, -1L, Long::sum);
                            }
                            groupNetChange.merge(newGroupKey, 1L, Long::sum);
                        }
                    }
                }
            }

            if (rowErrors.isEmpty() && StringUtils.isNotBlank(dto.getCardId())) {
                List<TransferTransferDetail> duplicatesInDb = existingDetailsByCardId.get(dto.getCardId());

                if (CollectionUtils.isNotEmpty(duplicatesInDb)) {
                    boolean hasNonTiepQuyInDb = duplicatesInDb.stream()
                            .anyMatch(d -> !codeTiepQuy.contains(d.getCode()));

                    boolean isEditingSelf = dto.getTransferDetailId() != null &&
                            duplicatesInDb.stream()
                                    .anyMatch(d -> Objects.equals(d.getTransferDetailsId(), dto.getTransferDetailId()));

                    if (hasNonTiepQuyInDb && !isEditingSelf) {
                        rowErrors.add("ID thẻ " + dto.getCardId() + " đã tồn tại trong hệ thống");
                    }
                }
            }

            if (!rowErrors.isEmpty()) {
                rowErrorsMap.computeIfAbsent(rowIndex, k -> new ArrayList<>()).addAll(rowErrors);
            }
        }

        //check trùng id
        for (Map.Entry<String, List<CardIdInfo>> entry : cardIdInfos.entrySet()) {
            List<CardIdInfo> infosList = entry.getValue();
            if (infosList.size() > 1) {
                List<CardIdInfo> nonTiepQuyInfos = infosList.stream()
                        .filter(info -> !codeTiepQuy.contains(info.categoryCode()))
                        .toList();

                if (nonTiepQuyInfos.isEmpty()) {
                    continue;
                }

                CardIdInfo referenceInfo = infosList.stream()
                        .filter(info -> codeTiepQuy.contains(info.categoryCode()))
                        .findFirst()
                        .orElse(infosList.get(0));

                for (CardIdInfo duplicateInfo : nonTiepQuyInfos) {
                    if(duplicateInfo.index() != referenceInfo.index()){
                        String errorMsg = String.format("ID thẻ %s tại dòng %d trùng với dòng %d",
                                entry.getKey(), duplicateInfo.index(), referenceInfo.index());
                        rowErrorsMap.computeIfAbsent(duplicateInfo.index(), k -> new ArrayList<>())
                                .add(errorMsg);
                    }

                }
            }
        }
        //check tồn kho
        for (Map.Entry<String, Long> entry : categoryNetChange.entrySet()) {
            String categoryCode = entry.getKey();
            Long netChange = entry.getValue();

            Long totalRequestedQuantity = transferDetailRepository.calcQuantityByTransfer(transferOrderId.longValue(), categoryCode);
            totalRequestedQuantity = ObjectUtils.defaultIfNull(totalRequestedQuantity, 0L);

            Long remainingInventory = transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, categoryCode);
            remainingInventory = ObjectUtils.defaultIfNull(remainingInventory, 0L);

            Long newTotal = totalRequestedQuantity + netChange;

            if (newTotal < 0) {
                addErrorToAffectedRows(categoryToRows.getOrDefault(categoryCode, List.of()),
                        "Tổng số lượng âm không hợp lệ cho mã hàng hóa: " + categoryCode, rowErrorsMap);
            } else if (newTotal > remainingInventory) {
                String name = codeToNameMap.getOrDefault(categoryCode, categoryCode);
                String errorMsg = String.format("Tổng số lượng yêu cầu mới (%d) vượt quá số lượng tồn kho (%d) cho hàng hóa: %s (%s)",
                        newTotal, remainingInventory, name, categoryCode);
                addErrorToAffectedRows(categoryToRows.getOrDefault(categoryCode, List.of()), errorMsg, rowErrorsMap);
            }
        }

        Map<String, Long> printMaterialTotalDemand = new HashMap<>();
        // check ấn phẩm
        for (Map.Entry<String, Long> entry : groupNetChange.entrySet()) {
            String groupKey = entry.getKey();
            Long netChange = entry.getValue();

            String[] parts = groupKey.split("\\|", 2);
            String categoryCode = parts[0];
            String dbPrintLocation = parts.length > 1 ? parts[1] : "";

            String printLocation = PRINT_LOCATION_MAP.entrySet().stream()
                    .filter(e -> e.getValue().equals(dbPrintLocation))
                    .map(Map.Entry::getKey)
                    .findFirst()
                    .orElse(null);

            if (StringUtils.isEmpty(dbPrintLocation) || printLocation == null) {
                logger.warn("Skipping print material check for groupKey: {}", groupKey);
                continue;
            }

            Long totalGroupQuantity = transferDetailRepository.calcQuantityByTransferAndCategoryAndPrintLocation(
                    transferOrderId.longValue(), categoryCode, printLocation);
            totalGroupQuantity = ObjectUtils.defaultIfNull(totalGroupQuantity, 0L);

            Long newTotalGroup = totalGroupQuantity + netChange;

            if (newTotalGroup < 0) {
                addErrorToAffectedRows(groupToRows.getOrDefault(groupKey, List.of()),
                        "Tổng số lượng âm không hợp lệ cho group: " + groupKey, rowErrorsMap);
            } else {
                List<PrintMaterialCommodityConfigDetail> pms = printMaterialMap.getOrDefault(groupKey, List.of());
                for (PrintMaterialCommodityConfigDetail pm : pms) {
                    Long demand = BigDecimal.valueOf(newTotalGroup)
                            .multiply(pm.getRatio())
                            .setScale(0, RoundingMode.HALF_UP)
                            .longValue();
                    printMaterialTotalDemand.merge(pm.getCommodityCode52(), demand, Long::sum);
                }
            }
        }
        //check ấn phẩm 52
        for (Map.Entry<String, Long> entry : printMaterialTotalDemand.entrySet()) {
            String commodityCode52 = entry.getKey();
            Long totalDemand = entry.getValue();

            Long remainingPM = ObjectUtils.defaultIfNull(
                    transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, commodityCode52), 0L);

            if (totalDemand > remainingPM) {
                List<String> linkedCategories = printMaterialMap.entrySet().stream()
                        .filter(e -> e.getValue().stream().anyMatch(pm -> pm.getCommodityCode52().equals(commodityCode52)))
                        .map(e -> e.getKey().split("\\|", 2)[0])
                        .distinct()
                        .toList();

                String name = codeToNameMap.getOrDefault(commodityCode52, commodityCode52);
                String errorMsg = String.format("Tổng số lượng yêu cầu mới (%d) vượt quá số lượng tồn kho (%d) cho ấn phẩm đi kèm: %s (%s)",
                        totalDemand, remainingPM, name, commodityCode52);

                for (String catCode : linkedCategories) {
                    addErrorToAffectedRows(categoryToRows.getOrDefault(catCode, List.of()), errorMsg, rowErrorsMap);
                }
            }
        }

        if (!rowErrorsMap.isEmpty()) {
            return "Không có dữ liệu hợp lệ để lưu do có lỗi trong các bản ghi.";
        }

        int successCount = 0;
        for (NormalCardImportDTO dto : dtoList) {
            projection = findByTE66FromMap(convertDtoToRequest(dto), te66Map);
            if (projection == null) continue;

            String printLocation = dto.getPrintLocation();
            TransferTransferDetail detail;
            TransferInfo info;

            if (dto.getTransferDetailId() != null) {
                detail = existingDetailsById.get(dto.getTransferDetailId());
                if (detail == null) continue;

                updateDetailFromDto(detail, dto, projection);

                info = transferInfoRepository.findByTransferDetailsID(dto.getTransferDetailId()).orElse(null);
                if (info == null) continue;

                updateInfoFromDto(info, dto);
            } else {
                detail = createDetailFromDto(dto, transferOrderId, projection);
                info = createInfoFromDto(dto, null);
            }

            detail.setCode(projection.getCode());
            detail.setLocation(printLocation);
            // lưu lại key map để map lại id sau khi luu
            detail.setKeyMapping(successCount+"_"+transferOrderId);
            info.setKeyMapping(successCount+"_"+transferOrderId);
            detailsToSave.add(detail);
            infosToSave.add(info);
            successCount++;
        }

        if (!detailsToSave.isEmpty()) {
            long startSave = System.nanoTime();
            // xóa da ta cũ
            //List<TransferTransferDetail> savedDetails = transferDetailRepository.saveAll(detailsToSave);
            var resultTransferDetail = nativeQueryRepository.insertTransferDetailTuLenhDeNghiDieuChuyen(detailsToSave);
            log.info("Đã insert "+resultTransferDetail+" bản ghi TransferDetail vào db");
            //Lấy lên mapping lại vs info
            List<TransferTransferDetail> savedDetails = transferDetailRepository.findByTransferOrderIdAndDeleted(transferOrderId,
                    GlobalConstant.NOT_DELETE);
            if (CollectionUtils.isNotEmpty(savedDetails)) {
                log.info("Lấy lên "+savedDetails.size()+" bản ghi TransferDetail đã insert vào db");
                var mappingByKey = savedDetails.stream()
                        .filter(el->Strings.isNotBlank(el.getKeyMapping()))
                        .collect(Collectors.toMap(TransferTransferDetail::getKeyMapping,e->e,(e1,e2)->e1));
                for (var info : infosToSave) {
                    if (Objects.nonNull(mappingByKey.get(info.getKeyMapping()))) {
                        info.setTransferDetailsID(mappingByKey.get(info.getKeyMapping()).getTransferDetailsId());
                    }
                }
//                for (int i = 0; i < savedDetails.size(); i++) {
//                    TransferInfo info = infosToSave.get(i);
//                    if (info.getTransferDetailsID() == null) {
//                        info.setTransferDetailsID(savedDetails.get(i).getTransferDetailsId());
//                    }
//                }
                var resultInfo = nativeQueryRepository.insertTransferInfoTuLenhDeNghiDieuChuyen(infosToSave);
                log.info("Đã insert "+resultInfo+" bản ghi infos vào db");
                long endSave = System.nanoTime();
                log.info("Insert DB executed in {} ms",(endSave - startSave) / 1_000_000);
            }
        }

        return "Import thành công " + successCount + " bản ghi.";
    }
    @Override
    @Transactional
    public AttachmentDTO uploadSupplementaryDocument(Long refId, MultipartFile file) {
        TransferTransferOrder response = transferOrderRepository.findById(Math.toIntExact(refId))
                .orElseThrow(() -> new ApplicationException("Transfer order not found with ID: " + refId));
        ///  24/04/2025 BUG-C0425-0249 BEGINNNNN
        if(!Objects.equals(response.getStatus(), Constant.TransferStatus.NEW.getId())
                && response.getStatus() != 3 && response.getStatus() != 7
        ) {
            throw new ApplicationException("Trạng thái bản ghi không được phép thêm tài liệu");
        }
        ///  24/04/2025 BUG-C0425-0249 ENDDDDDDD
        return attachmentService.uploadSupplementaryDocument(2, refId, file);
    }


    ////huydq - SSV - 25/04 - fix theo logic pentest - begin
    @Override
    @Transactional
    public void updateOrderSaveDraft(Integer transferOrderId, Integer saveDraft) {
        if (transferOrderId == null || transferOrderId <= 0) {
            throw new ApplicationException("Invalid transferOrderId");
        }
        TransferTransferOrder order = transferOrderRequestRepository
                .findByTransferOrderId(transferOrderId)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu đề nghị"));
        if(order.getSaveDraft() == 1 ){
            String action =  "Tạo mới đơn đề nghị";
            Integer status = 1;
            createTransferHistory(order.getCode(), action, status);
        }
        order.setSaveDraft(saveDraft);
        transferOrderRequestRepository.save(order);
    }
    ////huydq - SSV - 25/04 - fix theo logic pentest - end


    @Override
    @Transactional
    public void deleteTransferDetail(Integer detailId) {
        TransferTransferDetail transferTransferDetail = transferDetailRepository.findByTransferDetailsId(detailId)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy chi tiết phiếu đề nghị"));
        Optional<TransferTransferOrder> transferOrder = transferOrderRepository.findByTransferOrderIdAndDeleted(transferTransferDetail.getTransferOrderId(), 0);
        if(transferOrder.isEmpty()) throw new ApplicationException("Không tìm thấy chi tiết phiếu đề nghị");
        if(transferOrder.get().getStatus() != GlobalConstant.STATUS_TAO_MOI) {
            throw new ApplicationException("Không được xóa chi tiết phiếu đề nghị");

        }

        log.info("Deleting transfer detail with ID: {}", detailId);
        transferInfoRepository.updateInfoDeleted(detailId,1);
        transferDetailRepository.updateDetailDeleted(detailId,1);
        log.info("Successfully deleted transfer detail with ID: {}", detailId);
        transferOrderRequestRepository
                .findByTransferOrderId(transferTransferDetail.getTransferOrderId())
                .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu đề nghị"));
    }

    @Override
    public Page<NormalCardImportDTO> getDetails(TransferDetailSearchRequest transferDetailSearchRequest, Pageable pageable) {
        log.info("Getting details for transfer order: {}", transferDetailSearchRequest.getTransferOrderId());

        ///  24/04/2025 BUG-C0425-0248 BEGINNNNN
        Optional<TransferTransferOrder> transferOrder = transferOrderRepository.findByTransferOrderIdAndDeleted(transferDetailSearchRequest.getTransferOrderId(), 0);
        if(transferOrder.isEmpty()) {
            throw new ApplicationException(I18n.RECORD_NOT_EXITS);
        }
        ///  24/04/2025 BUG-C0425-0248 ENDDDDDDD
        return transferInfoRepository.findDetailsByTransferOrderId(
                transferDetailSearchRequest.getTransferOrderId(),
                transferDetailSearchRequest.getSearchText(),
                pageable
        );
    }

    @Override
    public Page<HiCardImportDTO> getHiDetails(TransferDetailSearchRequest transferDetailSearchRequest, Pageable pageable) {
        log.info("Getting Hi card details for transfer order: {}", transferDetailSearchRequest.getTransferOrderId());
        ///  24/04/2025 BUG-C0425-0248 BEGINNNNN
        Optional<TransferTransferOrder> response = transferOrderRepository.findByTransferOrderIdAndDeleted(Math.toIntExact(transferDetailSearchRequest.getTransferOrderId()), 0);
        if (response.isEmpty()) {
            throw new ApplicationException(I18n.RECORD_NOT_EXITS);
        }
        ///  24/04/2025 BUG-C0425-0248 ENDDDDDDDD
        return transferInfoRepository.findHiDetailsByTransferOrderId(
                transferDetailSearchRequest.getTransferOrderId(),
                transferDetailSearchRequest.getSearchText(),
                pageable
        );
    }


    @Override
    public List<String> findAllByDistinctBlankTypeTE66() {
        return transferCommodityTypeCategoryRepository.findAllByDistinctBlankTypeTE66();
    }

    @Override
    public List<String> findAllByDistinctProductTypeTE66() {
        return transferCommodityTypeCategoryRepository.findAllByDistinctProductTypeTE66();
    }

    @Override
    public List<String> findAllByDistinctCardBlankTE66() {
        return transferCommodityTypeCategoryRepository.findAllByDistinctCardBlankTE66();
    }

    @Override
    public List<String> findAllByDistinctCardRankTE66() {
        return transferCommodityTypeCategoryRepository.findAllByDistinctCardRankTE66();
    }
    @Override
    public List<String> findAllByDistinctNameCardPortal() {
        return transferCommodityTypeCategoryRepository.findAllByDistinctNameCardPortal();
    }
    @Override
    public List<String> findAllByDistinctGlCode() {
        return transferWarehouseRepository.findAllByDistinctGlCode();
    }
    @Override
    public List<String> findAllByDistinctName() {
        return transferCommodityTypeCategoryRepository.findAllByDistinctName();
    }
    private byte[] generateErrorFile(MultipartFile originalFile, Map<Integer, List<String>> rowErrorsMap) throws IOException {
        try (Workbook workbook = WorkbookFactory.create(originalFile.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            int errorColumnIndex = NORMAL_CARD_HEADERS.size();
            // Tạo CellStyle cho lỗi (font đỏ)
            CellStyle errorCellStyle = workbook.createCellStyle();
            Font errorFont = workbook.createFont();
            errorFont.setColor(IndexedColors.RED.getIndex()); // Màu đỏ
            errorCellStyle.setFont(errorFont);

            CellStyle errorHeaderStyle = workbook.createCellStyle();
            Font errorHeaderFont = workbook.createFont();
            errorHeaderFont.setColor(IndexedColors.RED.getIndex());
            errorHeaderFont.setBold(true);
            errorHeaderStyle.setFont(errorHeaderFont);

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                headerRow = sheet.createRow(0);
            }
            Cell errorHeaderCell = headerRow.createCell(errorColumnIndex);
            errorHeaderCell.setCellValue("Lỗi");
            errorHeaderCell.setCellStyle(errorHeaderStyle);

            int maxRowNum = sheet.getLastRowNum();
            for (int rowNum = 0; rowNum <= maxRowNum; rowNum++) {
                Row row = sheet.getRow(rowNum);
                if (row == null || isEmptyRow(row)) continue;
                Cell errorCell = row.createCell(errorColumnIndex);
                List<String> rowErrors = rowErrorsMap.getOrDefault(rowNum , Collections.emptyList());
                if (!rowErrors.isEmpty()) {
                    errorCell.setCellValue(String.join("; ", rowErrors));
                    errorCell.setCellStyle(errorCellStyle);
                }
            }

            sheet.autoSizeColumn(errorColumnIndex);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);
            return baos.toByteArray();
        }
    }
    @Override
    public ImportResult<NormalCardImportDTO> readExcelFileForNormalCard(MultipartFile file) {

        if (isFileSizeValid(file)) {
            return new ImportResult<>(Collections.emptyList(), new HashMap<>());
        }
        if (isFileFormatValid(file)) {
            return new ImportResult<>(Collections.emptyList(), new HashMap<>());
        }

        List<NormalCardImportDTO> results = new ArrayList<>();
        Map<Integer, List<String>> rowErrorsMap = new HashMap<>();

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {

            try {
                validateExcelTemplate(file, NORMAL_CARD_HEADERS, null);
            } catch (ApplicationException e) {
                Map<Integer, List<String>> errorMap = new HashMap<>();
                errorMap.computeIfAbsent(0, k -> new ArrayList<>()).add(e.getMessage());
                return new ImportResult<>(Collections.emptyList(), errorMap);
            }

            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();

            if (sheet.getLastRowNum() < 1) {
                rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>())
                        .add("File không chứa dữ liệu.");
                return new ImportResult<>(Collections.emptyList(), rowErrorsMap);
            }

//            List<String> importCodes = new ArrayList<>();
            Row row = sheet.getRow(0);
//            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
//                row = sheet.getRow(i);
//                if (row == null) continue;
//
//                String cnph = getCellValueAsString(row.getCell(12));
//                String cnyc = getCellValueAsString(row.getCell(13));
//
//                if (StringUtils.isNotBlank(cnph)) importCodes.add(cnph);
//                if (StringUtils.isNotBlank(cnyc)) importCodes.add(cnyc);
//            }

            List<TransferWarehouse> warehouses = transferWarehouseRepository.findAllByDeleted(GlobalConstant.NOT_DELETE);

            Map<String, TransferWarehouse> transferWarehouseMap = warehouses.stream()
                    .filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getGlCode()))
                    .collect(Collectors.toMap(TransferWarehouse::getGlCode,e->e,(e1,e2)->e1));
            Map<String, TransferWarehouse> transferWarehouseMapPrefix = warehouses.stream()
                    .filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getGlCode()) && el.getGlCode().length() >=3)
                    .collect(Collectors.toMap(wh->wh.getGlCode().substring(wh.getGlCode().length() - 3),
                            e->e,(e1,e2)->e1));

            Set<String> existedKeys = new HashSet<>();

            List<String> rowErrors = new ArrayList<>();

            List<FindTE66Request> te66Requests = new ArrayList<>();
            int[] rowRequired = {6,7, 12,13,16,26,31};
            for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {

                row = sheet.getRow(rowNum);
                if (row == null || isEmptyRowDnTheThuong(row,rowRequired)) continue;

                rowErrors = new ArrayList<>();

                var checkRowNull = validateRequiredFieldsForNormalCard(row, formatter, rowNum, rowErrors);
                if (!checkRowNull) {
                    rowErrorsMap.computeIfAbsent(rowNum, k -> new ArrayList<>())
                            .addAll(rowErrors);
                    continue;
                }

                var customerName = getCellValueAsString(row.getCell(1));
                var docId = getCellValueAsString(row.getCell(2));
                var customerCode = getCellValueAsString(row.getCell(3));
                var embossedName = getCellValueAsString(row.getCell(4));
                var cardNumber = getCellValueAsString(row.getCell(5));
                var productType = getCellValueAsString(row.getCell(6));
                var cardRank = getCellValueAsString(row.getCell(7));
                var limitAmount = getCellValueAsBigDecimal(row.getCell(8));
                var issuanceMethod = getCellValueAsString(row.getCell(9));
                var issuanceFee = getCellValueAsString(row.getCell(10));
                var annualFee = getCellValueAsString(row.getCell(11));
                var issuingBranchCode = getCellValueAsString(row.getCell(12));
                var receivingBranchCode = getCellValueAsString(row.getCell(13));
                var issuanceDate = getCellValueAsLocalDateTime(row.getCell(14));
                var encryptionDate = getCellValueAsLocalDateTime(row.getCell(15));
                var cardId = getCellValueAsString(row.getCell(16)) ;
                var cardDeliveryAddress = getCellValueAsString(row.getCell(17));
                var status = getCellValueAsString(row.getCell(18));
                var issuanceChannel = getCellValueAsString(row.getCell(19));
                var businessProgram = getCellValueAsString(row.getCell(20));
                var profileStatus = getCellValueAsString(row.getCell(21));
                var cardType = getCellValueAsString(row.getCell(22));
                var linkedCardMHV = getCellValueAsString(row.getCell(23));
                var linkedCardNHL = getCellValueAsString(row.getCell(24));
                var caseId = getCellValueAsString(row.getCell(25));
                var cardBlank = getCellValueAsString(row.getCell(26));
                var originalCardPrice = getCellValueAsBigDecimal(row.getCell(27));
                var newCardPrice = getCellValueAsBigDecimal(row.getCell(28));
                var serialNumber = getCellValueAsString(row.getCell(29));
                var blankType = getCellValueAsString(row.getCell(30));
                String printLocation = getCellValueAsString(row.getCell(31));

                // Validate cardId
                if (StringUtils.isBlank(cardId)) {
                    rowErrors.add("ID thẻ là trường bắt buộc");
                } else if (!StringUtils.isNumeric(cardId)) { // validate nhanh trước hạn chế try/catch
                    rowErrors.add("ID thẻ phải là số");
                } else {
                    try {
                        Long.parseLong(cardId);
                    } catch (NumberFormatException e) {
                        rowErrors.add("ID thẻ phải là số");
                    }
                }

                // CNPH
                if (StringUtils.isBlank(issuingBranchCode)) {
                    rowErrors.add("Tên CNPH là trường bắt buộc");
                } else {
                    var issuingBranchCheck = issuingBranchCode.length() >= 3 ?
                            issuingBranchCode.substring(0, 3) : issuingBranchCode;
                    if (!transferWarehouseMap.containsKey(issuingBranchCode)
                        && !transferWarehouseMapPrefix.containsKey(issuingBranchCheck)) {
                        rowErrors.add("Tên CNPH '" + issuingBranchCode + "' không tồn tại");
                    } else {
                        if (transferWarehouseMap.containsKey(issuingBranchCode)) {
                            issuingBranchCode = issuingBranchCode;
                        } else {
                            issuingBranchCode = transferWarehouseMapPrefix.get(issuingBranchCheck).getGlCode();
                        }
                    }
                }

                // CNYC
                if (StringUtils.isBlank(receivingBranchCode)) {
                    rowErrors.add("Tên CNYC là trường bắt buộc");
                } else {
                    var receivingBranchCheck = receivingBranchCode.length() >= 3 ?
                            receivingBranchCode.substring(0, 3) : receivingBranchCode;
                    if (!transferWarehouseMap.containsKey(receivingBranchCode)
                            && !transferWarehouseMapPrefix.containsKey(receivingBranchCheck)) {
                        rowErrors.add("Tên CNPH '" + receivingBranchCode + "' không tồn tại");
                    } else {
                        if (transferWarehouseMap.containsKey(receivingBranchCode)) {
                            receivingBranchCode = receivingBranchCode;
                        } else {
                            receivingBranchCode = transferWarehouseMapPrefix.get(receivingBranchCheck).getGlCode();
                        }
                    }
                }

                if (StringUtils.isBlank(printLocation)) {
                    printLocation = "In HO";
                }

                String key =  productType + cardRank + cardBlank + blankType;
                if (existedKeys.add(key)) { // add trả về false nếu đã tồn tại
                    te66Requests.add(
                            FindTE66Request.builder()
                                    .productType(productType)
                                    .cardRank(cardRank)
                                    .cardBlank(cardBlank)
                                    .blankType(blankType)
                                    .build()
                    );
                }
                if (rowErrors.isEmpty()) {
                    NormalCardImportDTO dto = NormalCardImportDTO.builder()
                            .index(rowNum)
                            .customerName(customerName)
                            .docId(docId)
                            .customerCode(customerCode)
                            .embossedName(embossedName)
                            .cardNumber(cardNumber)
                            .productType(productType)
                            .cardRank(cardRank)
                            .limitAmount(limitAmount)
                            .issuanceMethod(issuanceMethod)
                            .issuanceFee(issuanceFee)
                            .annualFee(annualFee)
                            .issuingBranchCode(issuingBranchCode)
                            .receivingBranchCode(receivingBranchCode)
                            .issuanceDate(issuanceDate)
                            .encryptionDate(encryptionDate)
                            .cardId(cardId)
                            .cardDeliveryAddress(cardDeliveryAddress)
                            .status(status)
                            .issuanceChannel(issuanceChannel)
                            .businessProgram(businessProgram)
                            .profileStatus(profileStatus)
                            .cardType(cardType)
                            .linkedCardMHV(linkedCardMHV)
                            .linkedCardNHL(linkedCardNHL)
                            .caseId(caseId)
                            .cardBlank(cardBlank)
                            .originalCardPrice(originalCardPrice)
                            .newCardPrice(newCardPrice)
                            .serialNumber(serialNumber)
                            .blankType(blankType)
                            .printLocation(printLocation)
                            .build();
                    results.add(dto);
                } else {
                    rowErrorsMap.computeIfAbsent(rowNum, k -> new ArrayList<>())
                            .addAll(rowErrors);
                }
            }
            Map<String, WhCommodityTypeCategoryProjection> te66Map =
                    findByTE66Batch(te66Requests);

            Map<String, Set<String>> validPrintLocationMap =
                    buildPrintLocationMap(te66Map.values().stream().toList());
            List<NormalCardImportDTO> listHopLe = new ArrayList<>();
            for (var dto : results) {
                /* ================= TE66 VALIDATION ================= */
                rowErrors = new ArrayList<>();
                String te66Key =  dto.getProductType()+dto.getCardRank()+dto.getCardBlank()+dto.getBlankType();

                WhCommodityTypeCategoryProjection projection = te66Map.get(te66Key);

                if (projection == null) {
                    rowErrors.add(String.format(
                            "Không tìm thấy danh mục hàng hóa với ProductTypeTE66='%s', CardRankTE66='%s', CardBlankTE66='%s', BlankTypeTE66='%s'",
                            dto.getProductType(),
                            dto.getCardRank(),
                            dto.getCardBlank(),
                            dto.getBlankType()
                    ));
                } else {
                    String printLocationCode = PRINT_LOCATION_MAP.get(dto.getPrintLocation());

                    Set<String> validLocations =
                            validPrintLocationMap.getOrDefault(
                                    projection.getCode(), Set.of());

                    if (!validLocations.contains(printLocationCode)) {
                        rowErrors.add(String.format(
                                "Nơi in '%s' không đúng cấu hình cho mã hàng hóa '%s'",
                                dto.getPrintLocation(),
                                projection.getName()
                        ));
                        dto.setPrintLocation("");
                    }

                }

                if (rowErrors.isEmpty()) {
                    listHopLe.add(dto);
                } else {
                    rowErrorsMap.computeIfAbsent(dto.getIndex(), k -> new ArrayList<>())
                            .addAll(rowErrors);
                }
            }

            return new ImportResult<>(listHopLe, rowErrorsMap);

        } catch (Exception e) {
            logger.error("Lỗi đọc file Excel", e);
            rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>())
                    .add("Đã có lỗi xảy ra khi đọc file: " + e.getMessage());
            return new ImportResult<>(Collections.emptyList(), rowErrorsMap);
        }
    }


    private volatile Map<String, WhCommodityTypeCategoryProjection> te66CacheMap;

    private WhCommodityTypeCategoryProjection mapToProjection(TransferCommodityTypeCategory entity) {
        return new WhCommodityTypeCategoryProjection() {
            @Override public Integer getCommodityTypeCategoryID() { return entity.getCommodityTypeCategoryId(); }
            @Override public String getNameCardPortal() { return entity.getNameCardPortal(); }
            @Override public String getCode() { return entity.getCode(); }
            @Override public String getName() { return entity.getName(); }
            @Override public String getProductTypeTE66() { return entity.getProductTypeTE66(); }
            @Override public String getCardRankTE66() { return entity.getCardRankTE66(); }
            @Override public String getCardBlankTE66() { return entity.getCardBlankTE66(); }
            @Override public String getBlankTypeTE66() { return entity.getBlankTypeTE66(); }
        };
    }

    private Map<String, WhCommodityTypeCategoryProjection> findByTE66Batch(List<FindTE66Request> requests) {
        if (CollectionUtils.isEmpty(requests)) {
            return Collections.emptyMap();
        }

        // Lazy load cache
        if (te66CacheMap == null || te66CacheMap.isEmpty()) {
            synchronized (this) {
                if (te66CacheMap == null || te66CacheMap.isEmpty()) {
                    List<TransferCommodityTypeCategory> allActive = transferCommodityTypeCategoryRepository
                            .findAllCategoryActive();

                    te66CacheMap = allActive.stream()
                            .collect(Collectors.toMap(
                                    c ->  c.getProductTypeTE66()+c.getCardRankTE66()
                                            +c.getCardBlankTE66()+c.getBlankTypeTE66(),
                                    this::mapToProjection,
                                    (e1, e2) -> e1
                            ));
                }
            }
        }

        // Distinct requests + map từ cache
        try {
            Map<String, WhCommodityTypeCategoryProjection> result = requests.stream()
                    .filter(Objects::nonNull)
                    .distinct()
                    .filter(req -> te66CacheMap.containsKey(buildTE66Key(req)))
                    .collect(Collectors.toMap(
                            this::buildTE66Key,
                            req -> te66CacheMap.get(buildTE66Key(req)),
                            (e1, e2) -> e1,
                            HashMap::new
                    ));
            return result;
        }catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private String buildTE66Key(FindTE66Request req) {
        return req.getProductType()+req.getCardRank()+req.getCardBlank()+req.getBlankType();
    }

    private WhCommodityTypeCategoryProjection findByTE66FromMap(FindTE66Request req,
                                                                Map<String, WhCommodityTypeCategoryProjection> te66Map) {
        if (te66Map == null || te66Map.isEmpty()) {
            return null;
        }
        String key = buildTE66Key(req);
        return te66Map.get(key);
    }

    private Map<String, Set<String>> buildPrintLocationMap(Collection<WhCommodityTypeCategoryProjection> projections) {
        if (CollectionUtils.isEmpty(projections)) {
            return Collections.emptyMap();
        }

        List<String> distinctCodes = projections.stream()
                .map(WhCommodityTypeCategoryProjection::getCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .toList();

        if (distinctCodes.isEmpty()) {
            return Collections.emptyMap();
        }

        // Partition 2000 codes/query
        List<List<String>> partitions = ListUtils.partition(distinctCodes, 2000);
        Map<String, Set<String>> resultMap = new HashMap<>();

        for (List<String> partition : partitions) {
            List<Object[]> rows = printMaterialCommodityConfigDetailRepository
                    .findPrintLocationByCommodityCodes(partition);

            for (Object[] row : rows) {
                String commodityCode = (String) row[0];
                String printLocation = (String) row[1];

                resultMap.computeIfAbsent(commodityCode, k -> new HashSet<>())
                        .add(printLocation);
            }
        }

        for (String code : distinctCodes) {
            resultMap.computeIfAbsent(code, k -> new HashSet<>(
                    Arrays.asList("CM019.001", "CM019.002", "CM019.003")
            ));
        }

        return resultMap;
    }

    private Map<String, List<TransferTransferDetail>> getExistingDetailsByTempTagBatch(
            List<String> cardIds, List<String> codeTiepQuy) {

        if (CollectionUtils.isEmpty(cardIds)) {
            return Collections.emptyMap();
        }

        List<String> distinctCardIds = cardIds.stream()
                .filter(StringUtils::isNotBlank)
                .distinct()
                .toList();

//        List<List<String>> partitions = ListUtils.partition(distinctCardIds, 2000);
        Map<String, List<TransferTransferDetail>> result = new HashMap<>();
        //Lấy lên danh sách chi tiết hàng ho trong lên (List<TransferTransferDetail> details)

        //B1: Lọc danh sách tồn tại

        //B2: Lọc danh sách không tồn tại

        //Concat  B1 + B2
        //Mục ích
        List<TransferTransferDetail> details = new ArrayList<>();
        try {
            long startCallProc = System.nanoTime();
            details = nativeQueryRepository
                    .getTransferDetailExistTemTag(distinctCardIds);
            long endCallProc = System.nanoTime();
            log.info("Method getTransferDetailExistTemTag executed in {} ms",(endCallProc - startCallProc) / 1_000_000);
            System.out.println("Method getTransferDetailExistTemTag executed in: "
                    +(endCallProc - startCallProc) / 1_000_000+" ms");
        } catch (SQLServerException sqlE) {
            log.error("Call PROC lỗi: {}",sqlE.getSQLServerError().getErrorMessage());
            return result;
        }
        details.stream()
                .filter(d -> d.getCode() != null && !codeTiepQuy.contains(d.getCode()))
                .forEach(d -> result.computeIfAbsent(d.getTempTag(), k -> new ArrayList<>()).add(d));
//        for (List<String> partition : partitions) {
//            List<TransferTransferDetail> details = transferDetailRepository
//                    .findByTempTagInAndDeleted(partition, 0);
//
//            details.stream()
//                    .filter(d -> d.getCode() != null && !codeTiepQuy.contains(d.getCode()))
//                    .forEach(d -> result.computeIfAbsent(d.getTempTag(), k -> new ArrayList<>()).add(d));
//        }

        return result;
    }

    private Map<Integer, TransferTransferDetail> getExistingDetailsByIdBatch(List<Integer> detailIds) {
        if (CollectionUtils.isEmpty(detailIds)) {
            return Collections.emptyMap();
        }

        List<Integer> distinctIds = detailIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        List<List<Integer>> partitions = ListUtils.partition(distinctIds, 2000);
        Map<Integer, TransferTransferDetail> result = new HashMap<>();

        for (List<Integer> partition : partitions) {
            List<TransferTransferDetail> details = transferDetailRepository
                    .findByTransferDetailsIdIn(partition);

            details.forEach(d -> result.put(d.getTransferDetailsId(), d));
        }

        return result;
    }

    private Map<String, List<PrintMaterialCommodityConfigDetail>> getPrintMaterialConfigsBatch(
            Set<String> commodityCodes, Set<String> dbPrintLocations) {

        if (CollectionUtils.isEmpty(commodityCodes) || CollectionUtils.isEmpty(dbPrintLocations)) {
            return Collections.emptyMap();
        }

        List<String> distinctCodes = commodityCodes.stream().distinct().toList();
        List<String> distinctLocations = dbPrintLocations.stream().distinct().toList();

        List<List<String>> codePartitions = ListUtils.partition(distinctCodes, 1000); // giảm xuống vì 2 điều kiện
        Map<String, List<PrintMaterialCommodityConfigDetail>> result = new HashMap<>();

        for (List<String> codePartition : codePartitions) {
            List<PrintMaterialCommodityConfigDetail> configs = printMaterialCommodityConfigDetailRepository
                    .findByCommodityCodeInAndPrintLocationIn(codePartition, distinctLocations);

            configs.forEach(config -> {
                String key = config.getCommodityCode() + "|" +
                        StringUtils.defaultString(config.getPrintLocation());
                result.computeIfAbsent(key, k -> new ArrayList<>()).add(config);
            });
        }

        return result;
    }

    private Map<String, String> getNameByCodeMap(Set<String> codes) {
        if (ObjectUtils.isEmpty(codes)) {
            return Collections.emptyMap();
        }

        List<String> distinctCodes = codes.stream()
                .filter(StringUtils::isNotBlank)
                .distinct()
                .toList();

        List<List<String>> partitions = ListUtils.partition(distinctCodes, 2000);
        Map<String, String> result = new HashMap<>();
        for (List<String> partition : partitions) {
            List<TransferCommodityTypeCategory> categories = transferCommodityTypeCategoryRepository
                    .findByCodeInAndDeleted(partition, GlobalConstant.NOT_DELETE);

            categories.forEach(c -> result.put(c.getCode(), c.getName()));
        }

        return result;
    }
    private void addErrorToAffectedRows(List<Integer> rows, String message, Map<Integer, List<String>> errorMap) {
        for (Integer row : rows) {
            errorMap.computeIfAbsent(row, k -> new ArrayList<>()).add(message);
        }
    }
    //the HI
    @Override
    @Transactional
    public ImportResultWithFile importHiCardFromFile(MultipartFile file, Integer transferOrderId) throws IOException {
        try {
            ImportResult<HiCardImportDTO> importResult = readExcelFileForHiCard(file);
            Map<Integer, List<String>> rowErrorsMap = new HashMap<>();
            validateExcelDataHi(importResult, rowErrorsMap);

            System.out.println("DEBUG: After read and validate, results size: " + importResult.getResults().size());
            System.out.println("DEBUG: rowErrorsMap keys after validate: " + rowErrorsMap.keySet());

            TransferTransferOrder order = transferOrderRequestRepository
                    .findByTransferOrderId(transferOrderId)
                    .orElse(null);
            if (order == null) {
                rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("Không tìm thấy phiếu đề nghị");
                byte[] errorFile = generateErrorFileHi(importResult.getResults(), rowErrorsMap);
                return new ImportResultWithFile("Không có dữ liệu hợp lệ để lưu.", errorFile, rowErrorsMap);
            }

            if (order.getStatus() != 1 && order.getStatus() != 3 && order.getStatus() != 7) {
                rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("Trạng thái bản ghi không được import");
                byte[] errorFile = generateErrorFileHi(importResult.getResults(), rowErrorsMap);
                return new ImportResultWithFile("Không có dữ liệu hợp lệ để lưu.", errorFile, rowErrorsMap);
            }

            List<HiCardImportDTO> hiCardDtos = importResult.getResults();
            System.out.println("DEBUG: hiCardDtos size: " + hiCardDtos.size());

            List<HiCardImportDTO> validDtos = hiCardDtos.stream()
                    .filter(dto -> !rowErrorsMap.containsKey(dto.getIndex()))
                    .collect(Collectors.toList());
            System.out.println("DEBUG: validDtos size: " + validDtos.size());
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
            List<String> finalCodeTiepQuy = codeTiepQuy;

            ImportResultWithFile saveResult;
            if (!validDtos.isEmpty()) {
                saveResult = saveTransferRequestForHiCard(validDtos, transferOrderId, rowErrorsMap, finalCodeTiepQuy);
            } else {
                saveResult = new ImportResultWithFile("Không có dữ liệu hợp lệ để lưu.", null, rowErrorsMap);
            }

            byte[] errorFile = null;
            if (!rowErrorsMap.isEmpty()) {
                try {
                    errorFile = generateErrorFileHi(hiCardDtos, rowErrorsMap);
                    System.out.println("DEBUG: Generated errorFile with hiCardDtos size: " + hiCardDtos.size());
                } catch (IOException e) {
                    log.error("Lỗi khi tạo file lỗi: ", e);
                    rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("Lỗi khi tạo file lỗi: " + e.getMessage());
                }
            }

            return new ImportResultWithFile(saveResult.getResultMessage(), errorFile, rowErrorsMap);
        } catch (ApplicationException e) {
            log.error("Lỗi khi nhập thẻ Hi: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Lỗi không mong muốn khi nhập thẻ Hi: ", e);
            throw new ApplicationException("Import thẻ Hi thất bại: " + e.getMessage());
        }
    }

    @Transactional
    public ImportResultWithFile saveTransferRequestForHiCard(List<HiCardImportDTO> dtoList, Integer transferOrderId,
                                                             Map<Integer, List<String>> rowErrorsMap,
                                                             List<String> codeTiepQuy) {

        System.out.println("DEBUG: Entering saveTransferRequestForHiCard, dtoList size: " + dtoList.size());

        TransferTransferOrder order = transferOrderRequestRepository.findByTransferOrderId(transferOrderId).orElse(null);
        if (order == null) {
            rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("Không tìm thấy đơn điều chuyển với ID: " + transferOrderId);
            return new ImportResultWithFile("Không có dữ liệu hợp lệ để lưu.", null, rowErrorsMap);
        }

        Integer fromWarehouseId = order.getFromWarehouseId();
        if (fromWarehouseId == null) {
            rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("Không tìm thấy thông tin kho nguồn (fromWarehouseId)");
            return new ImportResultWithFile("Không có dữ liệu hợp lệ để lưu.", null, rowErrorsMap);
        }

        if (dtoList.isEmpty()) {
            return new ImportResultWithFile("Import thành công 0 bản ghi.", null, rowErrorsMap);
        }

        record CardIdInfo(int index, String sheetName, String categoryCode) {}

        Map<String, Long> categoryNetChange = new HashMap<>();
        Map<String, Long> groupNetChange = new HashMap<>();
        Map<String, List<CardIdInfo>> cardIdInfos = new HashMap<>();
        Map<String, List<Integer>> categoryToRows = new HashMap<>();
        Map<String, List<Integer>> groupToRows = new HashMap<>();
        Set<String> validPrintLocations = Set.of("In HO", "In OUTSOURCE", "In Smartbank");

        List<TransferTransferDetail> detailsToSave = new ArrayList<>();
        List<TransferInfo> infosToSave = new ArrayList<>();


        // Lấy blankType (NameCardPortal) và cardId
        Set<String> allBlankTypes = new HashSet<>();
        Set<String> allCardIds = new HashSet<>();
        Set<String> allDetailIds = new HashSet<>();
        Set<String> allCommodityCodes = new HashSet<>();
        Set<String> allDbPrintLocations = new HashSet<>();

        for (HiCardImportDTO dto : dtoList) {
            if (StringUtils.isNotBlank(dto.getBlankType())) {
                allBlankTypes.add(dto.getBlankType().trim());
            }
            if (StringUtils.isNotBlank(dto.getCardId())) {
                allCardIds.add(dto.getCardId());
            }
            if (dto.getTransferDetailId() != null) {
                allDetailIds.add(dto.getTransferDetailId().toString());
            }
            if (StringUtils.isNotBlank(dto.getPrintLocation())) {
                String dbLoc = PRINT_LOCATION_MAP.get(dto.getPrintLocation());
                if (dbLoc != null) allDbPrintLocations.add(dbLoc);
            }
        }

        //  category entity map theo NameCardPortal
        Map<String, TransferCommodityTypeCategory> categoryEntityMap = getNameCardPortalEntityMap(new ArrayList<>(allBlankTypes));

        // existing details theo cardId (tempTag) để check duplicate
        Map<String, List<TransferTransferDetail>> existingByCardId = getExistingDetailsByTempTagBatch(new ArrayList<>(allCardIds), codeTiepQuy);

        //existing details theo ID để edit
        List<Integer> detailIdList = allDetailIds.stream().map(Integer::valueOf).toList();
        Map<Integer, TransferTransferDetail> existingById = getExistingDetailsByIdBatch(detailIdList);

        //  print material configs
        allCommodityCodes = categoryEntityMap.values().stream()
                .map(TransferCommodityTypeCategory::getCode)
                .collect(Collectors.toSet());

        Map<String, List<PrintMaterialCommodityConfigDetail>> printMaterialMap = getPrintMaterialConfigsBatch(
                allCommodityCodes, allDbPrintLocations);

        //  name map cho hiển thị lỗi
        Set<String> allCodesForName = new HashSet<>(allCommodityCodes);
        printMaterialMap.values().stream()
                .flatMap(List::stream)
                .map(PrintMaterialCommodityConfigDetail::getCommodityCode52)
                .forEach(allCodesForName::add);

        Map<String, String> codeToNameMap = getNameByCodeMapForHi(allCodesForName);

        // validate
        for (HiCardImportDTO dto : dtoList) {
            int rowIndex = dto.getIndex();
            List<String> rowErrorsList = new ArrayList<>();

            // Validate cơ bản
            if (StringUtils.isBlank(dto.getCardId())) {
                rowErrorsList.add("ID thẻ không được để trống");
            } else if (!dto.getCardId().matches("\\d+")) {
                rowErrorsList.add("ID thẻ chỉ được chứa ký tự số");
            }

            if (StringUtils.isBlank(dto.getBlankType())) {
                rowErrorsList.add("Phôi thẻ không được để trống");
            }

            if (StringUtils.isBlank(dto.getPrintLocation())) {
                rowErrorsList.add("Nơi in không được để trống");
            } else if (!validPrintLocations.contains(dto.getPrintLocation())) {
                rowErrorsList.add("Nơi in không hợp lệ: " + dto.getPrintLocation());
            }

            // Lookup category từ cache
            TransferCommodityTypeCategory category = findCommodityTypeByNameCardPortal(dto.getBlankType());
            if (category == null) {
                rowErrorsList.add("Không tìm thấy danh mục hàng hóa với NameCardPortal='" + dto.getBlankType() + "'");
            } else {
                String newCategoryCode = category.getCode();
                String cardId = dto.getCardId();

                cardIdInfos.computeIfAbsent(cardId, k -> new ArrayList<>())
                        .add(new CardIdInfo(rowIndex, dto.getSheetName(), newCategoryCode));
                categoryToRows.computeIfAbsent(newCategoryCode, k -> new ArrayList<>()).add(rowIndex);

                // Check duplicate với DB từ map
                List<TransferTransferDetail> duplicatesInDb = existingByCardId.getOrDefault(cardId, List.of());
                if (!duplicatesInDb.isEmpty()) {
                    boolean hasInvalidDuplicate = duplicatesInDb.stream()
                            .anyMatch(existing -> !Objects.equals(existing.getTransferDetailsId(), dto.getTransferDetailId()) &&
                                    (!codeTiepQuy.contains(newCategoryCode) || !codeTiepQuy.contains(existing.getCode())));

                    if (hasInvalidDuplicate) {
                        rowErrorsList.add("ID thẻ " + cardId + " đã tồn tại trong hệ thống");
                    }
                }

                String newDbPrintLocation = PRINT_LOCATION_MAP.get(dto.getPrintLocation());
                if (newDbPrintLocation == null) {
                    rowErrorsList.add("Nơi in không hợp lệ trong ánh xạ: " + dto.getPrintLocation());
                } else {
                    String newGroupKey = newCategoryCode + "|" + newDbPrintLocation;
                    groupToRows.computeIfAbsent(newGroupKey, k -> new ArrayList<>()).add(rowIndex);

                    // Net change
                    if (dto.getTransferDetailId() == null) {
                        categoryNetChange.merge(newCategoryCode, 1L, Long::sum);
                        groupNetChange.merge(newGroupKey, 1L, Long::sum);
                    } else {
                        TransferTransferDetail existingDetail = existingById.get(dto.getTransferDetailId());
                        if (existingDetail == null) {
                            rowErrorsList.add("Không tìm thấy chi tiết điều chuyển với ID: " + dto.getTransferDetailId());
                        } else {
                            String oldCategoryCode = StringUtils.defaultString(existingDetail.getCode());
                            String oldLocation = StringUtils.defaultString(existingDetail.getLocation());
                            String oldDbPrintLocation = PRINT_LOCATION_MAP.getOrDefault(oldLocation, "");

                            String oldGroupKey = StringUtils.isEmpty(oldDbPrintLocation)
                                    ? oldCategoryCode : oldCategoryCode + "|" + oldDbPrintLocation;

                            categoryNetChange.merge(oldCategoryCode, -1L, Long::sum);
                            categoryNetChange.merge(newCategoryCode, 1L, Long::sum);

                            if (StringUtils.isNotEmpty(oldDbPrintLocation)) {
                                groupNetChange.merge(oldGroupKey, -1L, Long::sum);
                            }
                            groupNetChange.merge(newGroupKey, 1L, Long::sum);
                        }
                    }
                }
            }

            if (!rowErrorsList.isEmpty()) {
                rowErrorsMap.computeIfAbsent(rowIndex, k -> new ArrayList<>()).addAll(rowErrorsList);
            }
        }

        // Check duplicate trong file
        for (Map.Entry<String, List<CardIdInfo>> entry : cardIdInfos.entrySet()) {
            List<CardIdInfo> infos1 = entry.getValue();
            if (infos1.size() > 1) {
                List<CardIdInfo> nonTiepQuyInfos = infos1.stream()
                        .filter(info -> !codeTiepQuy.contains(info.categoryCode()))
                        .toList();

                if (nonTiepQuyInfos.isEmpty()) continue;

                CardIdInfo referenceInfo = infos1.stream()
                        .filter(info -> codeTiepQuy.contains(info.categoryCode()))
                        .findFirst()
                        .orElse(infos1.get(0));

                for (CardIdInfo duplicateInfo : nonTiepQuyInfos) {
                    if(duplicateInfo.index() != referenceInfo.index()) {
                        String errorMsg = String.format("ID thẻ %s tại dòng %d trong sheet %s trùng với dòng %d trong sheet %s",
                                entry.getKey(), duplicateInfo.index(), duplicateInfo.sheetName(),
                                referenceInfo.index(), referenceInfo.sheetName());
                        rowErrorsMap.computeIfAbsent(duplicateInfo.index(), k -> new ArrayList<>())
                                .add(errorMsg);
                    }
                }
            }
        }

        // Kiểm tra tồn kho
        for (Map.Entry<String, Long> entry : categoryNetChange.entrySet()) {
            String categoryCode = entry.getKey();
            Long netChange = entry.getValue();

            Long totalRequested = ObjectUtils.defaultIfNull(
                    transferDetailRepository.calcQuantityByTransfer(transferOrderId.longValue(), categoryCode), 0L);
            Long remaining = ObjectUtils.defaultIfNull(
                    transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, categoryCode), 0L);

            Long newTotal = totalRequested + netChange;

            if (newTotal < 0) {
                String errorMsg = "Tổng số lượng âm không hợp lệ cho mã hàng hóa: " + categoryCode;
                addErrorToRows(categoryToRows.getOrDefault(categoryCode, List.of()), errorMsg, rowErrorsMap);
            } else if (newTotal > remaining) {
                String name = codeToNameMap.getOrDefault(categoryCode, categoryCode);
                String errorMsg = String.format("Tổng số lượng yêu cầu mới (%d) vượt quá số lượng tồn kho (%d) cho hàng hóa: %s (%s)",
                        newTotal, remaining, name, categoryCode);
                addErrorToRows(categoryToRows.getOrDefault(categoryCode, List.of()), errorMsg, rowErrorsMap);
            }
        }

        // Kiểm tra ấn phẩm đi kèm
        Map<String, Long> printMaterialDemand = new HashMap<>();
        for (Map.Entry<String, Long> entry : groupNetChange.entrySet()) {
            String groupKey = entry.getKey();
            Long netChange = entry.getValue();

            String[] parts = groupKey.split("\\|", 2);
            String categoryCode = parts[0];
            String dbPrintLocation = parts.length > 1 ? parts[1] : "";

            String printLocation = PRINT_LOCATION_MAP.entrySet().stream()
                    .filter(e -> e.getValue().equals(dbPrintLocation))
                    .map(Map.Entry::getKey)
                    .findFirst()
                    .orElse(null);

            if (StringUtils.isEmpty(dbPrintLocation) || printLocation == null) continue;

            Long totalGroup = ObjectUtils.defaultIfNull(
                    transferDetailRepository.calcQuantityByTransferAndCategoryAndPrintLocation(
                            transferOrderId.longValue(), categoryCode, printLocation), 0L);

            Long newTotalGroup = totalGroup + netChange;
            if (newTotalGroup < 0) {
                String errorMsg = "Tổng số lượng âm không hợp lệ cho group: " + groupKey;
                addErrorToRows(groupToRows.getOrDefault(groupKey, List.of()), errorMsg, rowErrorsMap);
            } else {
                List<PrintMaterialCommodityConfigDetail> pms = printMaterialMap.getOrDefault(groupKey, List.of());
                for (PrintMaterialCommodityConfigDetail pm : pms) {
                    Long demand = BigDecimal.valueOf(newTotalGroup)
                            .multiply(pm.getRatio())
                            .setScale(0, RoundingMode.HALF_UP)
                            .longValue();
                    printMaterialDemand.merge(pm.getCommodityCode52(), demand, Long::sum);
                }
            }
        }
        //kiểm tra ấn phẩm 52
        for (Map.Entry<String, Long> entry : printMaterialDemand.entrySet()) {
            String code52 = entry.getKey();
            Long demand = entry.getValue();
            Long remaining = ObjectUtils.defaultIfNull(
                    transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, code52), 0L);

            if (demand > remaining) {
                List<String> linkedCategories = printMaterialMap.entrySet().stream()
                        .filter(e -> e.getValue().stream().anyMatch(pm -> pm.getCommodityCode52().equals(code52)))
                        .map(e -> e.getKey().split("\\|", 2)[0])
                        .distinct()
                        .toList();

                String name = codeToNameMap.getOrDefault(code52, code52);
                String categoryInfo = linkedCategories.isEmpty() ? "" :
                        " thuộc hàng hóa: " + linkedCategories.stream()
                                .map(c -> codeToNameMap.getOrDefault(c, c) + "(" + c + ")")
                                .collect(Collectors.joining(", "));

                String errorMsg = String.format("Tổng số lượng yêu cầu mới (%d) vượt quá số lượng tồn kho (%d) cho ấn phẩm đi kèm: %s (%s)%s",
                        demand, remaining, name, code52, categoryInfo);

                for (String catCode : linkedCategories) {
                    addErrorToRows(categoryToRows.getOrDefault(catCode, List.of()), errorMsg, rowErrorsMap);
                }
            }
        }

        if (!rowErrorsMap.isEmpty()) {
            return new ImportResultWithFile("Không có dữ liệu hợp lệ để lưu do có lỗi trong các bản ghi.", null, rowErrorsMap);
        }

        // Lưu
        int successCount = 0;
        for (HiCardImportDTO dto : dtoList) {
            TransferCommodityTypeCategory category = findCommodityTypeByNameCardPortal(dto.getBlankType());
            if (category == null) continue;

            String printLocation = dto.getPrintLocation();
            TransferTransferDetail detail;
            TransferInfo info;

            if (dto.getTransferDetailId() != null) {
                detail = existingById.get(dto.getTransferDetailId());
                if (detail == null) continue;

                updateDetailFromHiCardDto(detail, dto, category);
                info = transferInfoRepository.findByTransferDetailsID(dto.getTransferDetailId()).orElse(null);
                if (info == null) continue;
                updateInfoFromHiCardDto(info, dto);
            } else {
                detail = createDetailFromHiCardDto(dto, transferOrderId, category);
                info = createInfoFromHiCardDto(dto, null);
            }

            detail.setCode(category.getCode());
            detail.setLocation(printLocation);

            detailsToSave.add(detail);
            infosToSave.add(info);
            successCount++;
        }

        if (!detailsToSave.isEmpty()) {
            List<TransferTransferDetail> saved = transferDetailRepository.saveAll(detailsToSave);
            for (int i = 0; i < saved.size(); i++) {
                if (infosToSave.get(i).getTransferDetailsID() == null) {
                    infosToSave.get(i).setTransferDetailsID(saved.get(i).getTransferDetailsId());
                }
            }
//            transferInfoRepository.saveAll(infosToSave);
            var resultInfo = nativeQueryRepository.insertTransferInfoTuLenhDeNghiDieuChuyen(infosToSave);
            log.info("Đã insert "+resultInfo+" bản ghi infos vào db");
        }

        return new ImportResultWithFile("Import thành công " + successCount + " bản ghi.", null, rowErrorsMap);
    }
    private volatile Map<String, String> codeToNameCacheMap;

    private Map<String, String> getNameByCodeMapForHi(Set<String> codes) {
        if (CollectionUtils.isEmpty(codes)) {
            return Collections.emptyMap();
        }

        List<String> distinctCodes = codes.stream()
                .filter(StringUtils::isNotBlank)
                .distinct()
                .toList();

        // Lazy load toàn bộ cache nếu chưa có
        if (codeToNameCacheMap == null) {
            synchronized (this) {
                if (codeToNameCacheMap == null) {
                    List<TransferCommodityTypeCategory> allActive = transferCommodityTypeCategoryRepository
                            .findAllCategoryActive();

                    codeToNameCacheMap = allActive.stream()
                            .filter(c -> StringUtils.isNotBlank(c.getCode()))
                            .collect(Collectors.toMap(
                                    TransferCommodityTypeCategory::getCode,
                                    TransferCommodityTypeCategory::getName,
                                    (existing, replacement) -> existing
                            ));
                }
            }
        }

        Map<String, String> result = new HashMap<>();
        for (String code : distinctCodes) {
            String name = codeToNameCacheMap.getOrDefault(code, code);
            result.put(code, name);
        }

        return result;
    }

    private String getNameByCode(String code) {
        if (StringUtils.isBlank(code)) {
            return code;
        }

        // Trigger load cache nếu chưa có
        if (codeToNameCacheMap == null) {
            getNameByCodeMapForHi(Set.of(code));
        }

        return codeToNameCacheMap.getOrDefault(code, code);
    }
    private void addErrorToRows(List<Integer> rows, String msg, Map<Integer, List<String>> errorMap) {
        for (Integer row : rows) {
            errorMap.computeIfAbsent(row, k -> new ArrayList<>()).add(msg);
        }
    }
    @Override
    public ImportResult<HiCardImportDTO> readExcelFileForHiCard(MultipartFile file) {
        Map<Integer, List<String>> rowErrors = new HashMap<>();

        // Kiểm tra file size và format
        if (isFileSizeValid(file)) {
            rowErrors.computeIfAbsent(0, k -> new ArrayList<>()).add("Dung lượng file không quá 10MB");
            return new ImportResult<>(Collections.emptyList(), rowErrors);
        }
        if (isFileFormatValid(file)) {
            rowErrors.computeIfAbsent(0, k -> new ArrayList<>()).add("File import không đúng format");
            return new ImportResult<>(Collections.emptyList(), rowErrors);
        }

        List<HiCardImportDTO> results = new ArrayList<>();

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            DataFormatter formatter = new DataFormatter();
            boolean hasData = false;

            // Validate template - thu thập lỗi thay vì throw exception
            boolean isValid = false;
            List<String> templateErrors = new ArrayList<>();
            try {
                validateExcelTemplate(file, HI_CARD_HEADERS_1, "Mẫu 1");
                isValid = true;
            } catch (ApplicationException e) {
                templateErrors.add("Sheet 'Mẫu 1' không hợp lệ: " + e.getMessage());
            }

            if (!isValid) {
                try {
                    validateExcelTemplate(file, HI_CARD_HEADERS_2, "Mẫu 2");
                    isValid = true;
                } catch (ApplicationException e) {
                    templateErrors.add("Sheet 'Mẫu 2' không hợp lệ: " + e.getMessage());
                }
            }

            if (!isValid) {
                templateErrors.add("File import không đúng định dạng. Cần nhập đúng mẫu 'Mẫu 1' hoặc 'Mẫu 2'.");
                rowErrors.computeIfAbsent(0, k -> new ArrayList<>()).addAll(templateErrors);
                return new ImportResult<>(results, rowErrors);
            }

            Set<String> allNameCardPortals = new HashSet<>();
            Set<String> allGlCodes = new HashSet<>();

            for (String sheetName : new String[]{"Mẫu 1", "Mẫu 2"}) {
                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null || sheet.getLastRowNum() < 1) continue;

                Row headerRow = sheet.getRow(0);
                if (headerRow == null) continue;

                Map<String, Integer> tempColumnMap = new HashMap<>();
                for (int i = 0; i < headerRow.getPhysicalNumberOfCells(); i++) {
                    Cell cell = headerRow.getCell(i);
                    if (cell == null) continue;
                    String header = formatter.formatCellValue(cell).trim().toLowerCase();
                    if ("loại phôi thẻ".equals(header)) tempColumnMap.put("blankType", i);
                    if ("cnyc".equals(header)) tempColumnMap.put("receivingBranch", i);
                    if ("cn hiện tại".equals(header)) tempColumnMap.put("currentUnits", i);
                }

                for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                    Row row = sheet.getRow(rowNum);
                    if (isEmptyRow(row)) continue;

                    if (tempColumnMap.containsKey("blankType")) {
                        String blankType = formatter.formatCellValue(row.getCell(tempColumnMap.get("blankType"))).trim();
                        if (StringUtils.isNotBlank(blankType)) {
                            allNameCardPortals.add(blankType);
                        }
                    }
                }
            }

            Map<String, TransferCommodityTypeCategory> categoryEntityMap = getNameCardPortalEntityMap(new ArrayList<>(allNameCardPortals));


            List<TransferWarehouse> warehouses = transferWarehouseRepository.findAllByDeleted(GlobalConstant.NOT_DELETE);
            Map<String, String> glCodeMap = warehouses.stream()
                    .filter(Objects::nonNull)
                    .filter(el->Strings.isNotBlank(el.getGlCode()))
                    .collect(Collectors.toMap(TransferWarehouse::getGlCode,TransferWarehouse::getGlCode,(e1,e2)->e1));

            List<WhCommodityTypeCategoryProjection> projections = categoryEntityMap.values().stream()
                    .map(this::mapToProjection)
                    .toList();

            Map<String, Set<String>> validPrintLocationsMap = buildPrintLocationMap(projections);

            for (String sheetName : new String[]{"Mẫu 1", "Mẫu 2"}) {
                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) continue;

                System.out.println("DEBUG: Processing sheet: " + sheetName);

                Row headerRow = sheet.getRow(0);
                if (headerRow == null) {
                    rowErrors.computeIfAbsent(0, k -> new ArrayList<>()).add("Sheet " + sheetName + " không có tiêu đề cột.");
                    continue;
                }

                // Map columns
                Map<String, Integer> columnMap = new HashMap<>();
                for (int i = 0; i < headerRow.getPhysicalNumberOfCells(); i++) {
                    Cell cell = headerRow.getCell(i);
                    if (cell != null) {
                        String header = formatter.formatCellValue(cell).trim().toLowerCase();
                        switch (header) {
                            case "id thẻ": columnMap.put("cardId", i); break;
                            case "mã đơn hàng": columnMap.put("orderCode", i); break;
                            case "kênh bán": columnMap.put("salesChannel", i); break;
                            case "loại phôi thẻ": columnMap.put("blankType", i); break;
                            case "hạng thẻ": columnMap.put("cardRank", i); break;
                            case "cn hiện tại": columnMap.put("currentUnits", i); break;
                            case "cnyc": columnMap.put("receivingBranch", i); break;
                            case "trạng thái cũ": columnMap.put("oldStatus", i); break;
                            case "trạng thái mới": columnMap.put("newStatus", i); break;
                            case "ngày tạo": columnMap.put("createdDate", i); break;
                            case "lý do": columnMap.put("reason", i); break;
                            case "trạng thái xử lý": columnMap.put("processingStatus", i); break;
                            case "mô tả": columnMap.put("description", i); break;
                            case "người thực hiện": columnMap.put("executor", i); break;
                            case "nơi in": columnMap.put("printLocation", i); break;
                            default: continue;
                        }
                    }
                }

                // Kiểm tra các cột bắt buộc
                if (!columnMap.containsKey("cardId") || !columnMap.containsKey("blankType") || !columnMap.containsKey("receivingBranch")) {
                    rowErrors.computeIfAbsent(0, k -> new ArrayList<>())
                            .add("Sheet " + sheetName + " thiếu các trường bắt buộc: ID Thẻ, Loại Phôi Thẻ, hoặc CNYC.");
                    continue;
                }

                if (sheet.getLastRowNum() < 1) {
                    rowErrors.computeIfAbsent(0, k -> new ArrayList<>()).add("Sheet " + sheetName + " không chứa dữ liệu.");
                    continue;
                }

                // Xử lý từng row dữ liệu
                for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                    Row row = sheet.getRow(rowNum);
                    if (isEmptyRow(row)) continue;

                    hasData = true;
                    List<String> rowErrorsList = new ArrayList<>();
                    int excelRowIndex = rowNum + 1;

                    System.out.println("DEBUG: Processing row " + excelRowIndex + " in sheet " + sheetName);

                    // Lấy các cell bắt buộc
                    Cell cardIdCell = row.getCell(columnMap.get("cardId"));
                    Cell blankTypeCell = row.getCell(columnMap.get("blankType"));
                    Cell receivingBranchCell = row.getCell(columnMap.get("receivingBranch"));

                    // Validate required fields
                    validateRequiredFieldsForHiCard(cardIdCell, blankTypeCell, receivingBranchCell, formatter, excelRowIndex, sheetName, rowErrorsList);

                    // Validate cardId
                    String cardId = formatter.formatCellValue(cardIdCell).trim();
                    try {
                        Long.parseLong(cardId);
                        if (Long.parseLong(cardId) <= 0) {
                            rowErrorsList.add("ID thẻ tại dòng " + excelRowIndex + " trong sheet " + sheetName + " phải là số nguyên dương");
                        }
                    } catch (NumberFormatException e) {
                        rowErrorsList.add("ID thẻ tại dòng " + excelRowIndex + " trong sheet " + sheetName + " phải là số nguyên dương");
                    }

                    // Lookup category từ cache entity map
                    String blankType = formatter.formatCellValue(blankTypeCell).trim();
                    TransferCommodityTypeCategory category = findCommodityTypeByNameCardPortal(blankType);

                    if (category == null) {
                        rowErrorsList.add(String.format("Không tìm thấy danh mục hàng hóa cho loại phôi thẻ '%s' tại dòng %d trong sheet %s",
                                blankType, excelRowIndex, sheetName));
                    }

                    // Validate receiving branch từ glCodeMap
                    String receivingBranchInput = formatter.formatCellValue(receivingBranchCell).trim();
                    String receivingBranchGl = glCodeMap.getOrDefault(receivingBranchInput, receivingBranchInput);
                    if (!glCodeMap.containsKey(receivingBranchInput)) {
                        rowErrorsList.add("CNYC '" + receivingBranchInput + "' tại dòng " + excelRowIndex + " trong sheet " + sheetName + " không tồn tại trong hệ thống");
                    }

                    // Validate current units nếu có
                    String currentUnitsInput = getCellValueAsString(row.getCell(columnMap.getOrDefault("currentUnits", -1)));
                    if (StringUtils.isNotBlank(currentUnitsInput)) {
                        String currentUnitsGl = glCodeMap.getOrDefault(currentUnitsInput, currentUnitsInput);
                        if (!glCodeMap.containsKey(currentUnitsInput)) {
                            rowErrorsList.add("CN Hiện Tại '" + currentUnitsInput + "' tại dòng " + excelRowIndex + " trong sheet " + sheetName + " không tồn tại trong hệ thống");
                        }
                    }

                    // Xử lý print location
                    String printLocation = getCellValueAsString(row.getCell(columnMap.getOrDefault("printLocation", -1)));
                    if (StringUtils.isBlank(printLocation)) {
                        printLocation = "In HO";
                    }

                    // Validate print location
                    if (category != null) {
                        Set<String> validLocations = validPrintLocationsMap.getOrDefault(category.getCode(),
                                Set.of("CM019.001", "CM019.002", "CM019.003"));
                        String printLocationCode = PRINT_LOCATION_MAP.getOrDefault(printLocation,"CM019.001");
                        if (!validLocations.contains(printLocationCode)) {
                            rowErrorsList.add(String.format("Nơi in '%s' không đúng cấu hình cho mã hàng hóa '%s' tại dòng %d trong sheet %s",
                                    printLocation, category.getName(), excelRowIndex, sheetName));
                            printLocation = "";
                        }
                    }

                    // Tạo DTO
                    HiCardImportDTO dto;
                    if (sheetName.equals("Mẫu 1")) {
                        dto = HiCardImportDTO.builder()
                                .cardId(cardId)
                                .blankType(blankType)
                                .cardRank(getCellValueAsString(row.getCell(columnMap.getOrDefault("cardRank", -1))))
                                .oldStatus(getCellValueAsString(row.getCell(columnMap.getOrDefault("oldStatus", -1))))
                                .newStatus(getCellValueAsString(row.getCell(columnMap.getOrDefault("newStatus", -1))))
                                .codeCurrentUnits(StringUtils.isNotBlank(currentUnitsInput) ? glCodeMap.getOrDefault(currentUnitsInput, currentUnitsInput) : null)
                                .codeReceivingUnits(receivingBranchGl)
                                .createdDate(getCellValueAsLocalDateTime(row.getCell(columnMap.getOrDefault("createdDate", -1))))
                                .reason(getCellValueAsString(row.getCell(columnMap.getOrDefault("reason", -1))))
                                .processingStatus(getCellValueAsString(row.getCell(columnMap.getOrDefault("processingStatus", -1))))
                                .description(getCellValueAsString(row.getCell(columnMap.getOrDefault("description", -1))))
                                .executor(getCellValueAsString(row.getCell(columnMap.getOrDefault("executor", -1))))
                                .printLocation(printLocation)
                                .orderCode(null)
                                .salesChannel(null)
                                .currentUnits(null)
                                .receivingBranch(null)
                                .sheetName(sheetName)
                                .index(excelRowIndex)
                                .build();
                    } else {
                        dto = HiCardImportDTO.builder()
                                .cardId(cardId)
                                .orderCode(getCellValueAsString(row.getCell(columnMap.getOrDefault("orderCode", -1))))
                                .salesChannel(getCellValueAsString(row.getCell(columnMap.getOrDefault("salesChannel", -1))))
                                .blankType(blankType)
                                .newStatus(getCellValueAsString(row.getCell(columnMap.get("newStatus"))))
                                .createdDate(getCellValueAsLocalDateTime(row.getCell(columnMap.getOrDefault("createdDate", -1))))
                                .reason(getCellValueAsString(row.getCell(columnMap.getOrDefault("reason", -1))))
                                .processingStatus(getCellValueAsString(row.getCell(columnMap.getOrDefault("processingStatus", -1))))
                                .description(getCellValueAsString(row.getCell(columnMap.getOrDefault("description", -1))))
                                .executor(getCellValueAsString(row.getCell(columnMap.getOrDefault("executor", -1))))
                                .codeReceivingUnits(receivingBranchGl)
                                .printLocation(printLocation)
                                .cardRank(null)
                                .currentUnits(null)
                                .oldStatus(null)
                                .codeCurrentUnits(null)
                                .receivingBranch(null)
                                .sheetName(sheetName)
                                .index(excelRowIndex)
                                .build();
                    }

                    System.out.println("DEBUG: Created DTO for row " + excelRowIndex + " in sheet " + sheetName);

                    results.add(dto);

                    if (!rowErrorsList.isEmpty()) {
                        rowErrors.computeIfAbsent(excelRowIndex, k -> new ArrayList<>()).addAll(rowErrorsList);
                    }
                }
            }

            if (!hasData && rowErrors.isEmpty()) {
                rowErrors.computeIfAbsent(0, k -> new ArrayList<>()).add("File không chứa dữ liệu hợp lệ.");
            }

            return new ImportResult<>(results, rowErrors);
        } catch (IOException e) {
            log.error("Unexpected error reading Excel file: ", e);
            rowErrors.computeIfAbsent(0, k -> new ArrayList<>()).add("Đã có lỗi xảy ra khi đọc file: " + e.getMessage());
            return new ImportResult<>(Collections.emptyList(), rowErrors);
        }
    }

    // Cache entity map theo NameCardPortal
    private volatile Map<String, TransferCommodityTypeCategory> nameCardPortalEntityCacheMap;

    // Batch preload + cache entity theo NameCardPortal
    private Map<String, TransferCommodityTypeCategory> getNameCardPortalEntityMap(List<String> nameCardPortals) {
        if (CollectionUtils.isEmpty(nameCardPortals)) {
            return Collections.emptyMap();
        }

        List<String> distinctPortals = nameCardPortals.stream()
                .filter(StringUtils::isNotBlank)
                .map(String::trim)
                .distinct()
                .toList();

        // Lazy load toàn bộ entity active nếu chưa có cache
        if (nameCardPortalEntityCacheMap == null) {
            synchronized (this) {
                if (nameCardPortalEntityCacheMap == null) {
                    List<TransferCommodityTypeCategory> allActive = transferCommodityTypeCategoryRepository
                            .findAllCategoryActive();

                    nameCardPortalEntityCacheMap = allActive.stream()
                            .filter(entity -> StringUtils.isNotBlank(entity.getNameCardPortal()))
                            .collect(Collectors.toMap(
                                    entity -> entity.getNameCardPortal().trim(),
                                    Function.identity(),
                                    (e1, e2) -> e1
                            ));
                }
            }
        }

        // Trả về chỉ những cái có trong request
        Map<String, TransferCommodityTypeCategory> result = new HashMap<>();
        for (String portal : distinctPortals) {
            TransferCommodityTypeCategory entity = nameCardPortalEntityCacheMap.get(portal);
            if (entity != null) {
                result.put(portal, entity);
            }
        }

        return result;
    }

    // Hàm lookup mới – dùng cache entity
    private TransferCommodityTypeCategory findCommodityTypeByNameCardPortal(String blankType) {
        if (StringUtils.isBlank(blankType)) {
            return null;
        }
        String trimmed = blankType.trim();

        if (nameCardPortalEntityCacheMap == null) {
            getNameCardPortalEntityMap(List.of(trimmed));
        }

        return nameCardPortalEntityCacheMap.get(trimmed);
    }

    private byte[] generateErrorFileHi(List<HiCardImportDTO> dtoList, Map<Integer, List<String>> rowErrorsMap) throws IOException {
        System.out.println("DEBUG: Starting generateErrorFileHi, dtoList size: " + (dtoList != null ? dtoList.size() : "null"));
        System.out.println("DEBUG: dtoList indices: " + dtoList.stream().map(HiCardImportDTO::getIndex).collect(Collectors.toList()));
        System.out.println("DEBUG: rowErrorsMap keys: " + rowErrorsMap.keySet());

        if (dtoList.isEmpty()) {
            System.out.println("DEBUG: dtoList empty, return empty byte[]");
            return new byte[0];
        }

        try (Workbook workbook = new XSSFWorkbook()) {
            // Xác định template từ DTO đầu tiên
            String firstSheetName = dtoList.get(0).getSheetName();
            String[] headers = firstSheetName.equals("Mẫu 1") ? HI_CARD_HEADERS_1.toArray(new String[0]) : HI_CARD_HEADERS_2.toArray(new String[0]);
            System.out.println("DEBUG: Using template: " + firstSheetName + ", headers length: " + headers.length);

            Sheet sheet = workbook.createSheet(firstSheetName);
            Row headerRow = sheet.createRow(0);
            CellStyle errorCellStyle = workbook.createCellStyle();
            Font errorFont = workbook.createFont();
            errorFont.setColor(IndexedColors.RED.getIndex()); // Màu đỏ
            errorCellStyle.setFont(errorFont);

            CellStyle errorHeaderStyle = workbook.createCellStyle();
            Font errorHeaderFont = workbook.createFont();
            errorHeaderFont.setColor(IndexedColors.RED.getIndex());
            errorHeaderFont.setBold(true);
            errorHeaderStyle.setFont(errorHeaderFont);
            // Tạo header
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }
            int errorColumnIndex = headers.length;
            Cell errorHeaderCell = headerRow.createCell(errorColumnIndex);
            errorHeaderCell.setCellValue("Lỗi");
            errorHeaderCell.setCellStyle(errorHeaderStyle);
            int rowNum = 1;
            System.out.println("DEBUG: Starting data rows loop for " + dtoList.size() + " DTOs");
            for (HiCardImportDTO dto : dtoList) {
                System.out.println("DEBUG: Processing DTO - sheetName: " + dto.getSheetName() + ", index: " + dto.getIndex() + ", cardId: " + dto.getCardId());

                Row row = sheet.createRow(rowNum);
                boolean isMau1 = dto.getSheetName().equals("Mẫu 1");
                int maxDataColumns = isMau1 ? 12 : 11;  // Giả sử Mẫu 1 có 13 cột (0-12), Mẫu 2 có 12 (0-11) - adjust theo HI_CARD_HEADERS_X.length - 1

                try {
                    if (isMau1) {
                        System.out.println("DEBUG: Filling Mẫu 1 columns (up to " + maxDataColumns + ")");
                        safeSetCell(row, 0, dto.getCardId());
                        safeSetCell(row, 1, dto.getBlankType());
                        safeSetCell(row, 2, dto.getCardRank());
                        safeSetCell(row, 3, dto.getOldStatus());
                        safeSetCell(row, 4, dto.getNewStatus());
                        safeSetCell(row, 5, dto.getCodeCurrentUnits());
                        safeSetCell(row, 6, dto.getCodeReceivingUnits());
                        safeSetDateCell(row, 7, dto.getCreatedDate());
                        safeSetCell(row, 8, dto.getReason());
                        safeSetCell(row, 9, dto.getProcessingStatus());
                        safeSetCell(row, 10, dto.getDescription());
                        safeSetCell(row, 11, dto.getExecutor());
                        safeSetCell(row, 12, dto.getPrintLocation());
                    } else {
                        System.out.println("DEBUG: Filling Mẫu 2 columns (up to " + maxDataColumns + ")");
                        safeSetCell(row, 0, dto.getCardId());
                        safeSetCell(row, 1, dto.getOrderCode());
                        safeSetCell(row, 2, dto.getSalesChannel());
                        safeSetCell(row, 3, dto.getBlankType());
                        safeSetCell(row, 4, dto.getNewStatus());
                        safeSetDateCell(row, 5, dto.getCreatedDate());
                        safeSetCell(row, 6, dto.getReason());
                        safeSetCell(row, 7, dto.getProcessingStatus());
                        safeSetCell(row, 8, dto.getDescription());
                        safeSetCell(row, 9, dto.getExecutor());
                        safeSetCell(row, 10, dto.getCodeReceivingUnits());
                        safeSetCell(row, 11, dto.getPrintLocation());
                    }
                } catch (Exception e) {
                    System.out.println("DEBUG: Error filling row for index " + dto.getIndex() + ": " + e.getMessage());
                    // Skip row nếu crash, nhưng log
                }

                List<String> rowErrors = rowErrorsMap.getOrDefault(dto.getIndex(), Collections.emptyList());
                System.out.println("DEBUG: For index " + dto.getIndex() + ", errors count: " + rowErrors.size());
                Cell errorCell = row.createCell(errorColumnIndex);
                if (!rowErrors.isEmpty()) {
                    String errorText = String.join("; ", rowErrors);
                    errorCell.setCellValue(errorText);
                    errorCell.setCellStyle(errorCellStyle);
                    System.out.println("DEBUG: Added error text: " + errorText.substring(0, Math.min(100, errorText.length())) + "...");
                } else {
                    errorCell.setCellValue("");
                    errorCell.setCellStyle(errorCellStyle);
                    System.out.println("DEBUG: No errors, set empty cell");
                }
                rowNum++;
            }

            System.out.println("DEBUG: Total rows created: " + (rowNum - 1));

            // Auto size tất cả columns
            for (int i = 0; i <= errorColumnIndex; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);
            System.out.println("DEBUG: Workbook written, BAOS size: " + baos.size());
            return baos.toByteArray();
        }
    }
    private void safeSetCell(Row row, int colIndex, String value) {
        if (value == null) value = "";
        row.createCell(colIndex).setCellValue(value);
    }

    private void safeSetDateCell(Row row, int colIndex, LocalDateTime date) {
        Cell cell = row.createCell(colIndex);
        if (date != null) {
            cell.setCellValue(date);
        } else {
            cell.setCellValue("");
        }
    }


    private void updateDetailFromHiCardDto(TransferTransferDetail detail, HiCardImportDTO dto, TransferCommodityTypeCategory category) {
        detail.setCommodityTypeCategoryId(category.getCommodityTypeCategoryId());
        detail.setCode(category.getCode());
        detail.setName(category.getName());
        detail.setNameCardPortal(category.getNameCardPortal());
        detail.setTempTag(dto.getCardId());
        detail.setQuantityOrder(1);
        detail.setCodeCurrentUnits(dto.getCodeCurrentUnits()); // Lưu code chi nhánh
        detail.setReceivingUnits(null); // Không cần lưu tên chi nhánh
        detail.setCodeReceivingUnits(dto.getCodeReceivingUnits()); // Lưu code chi nhánh
        detail.setLocation(dto.getPrintLocation());
    }

    private void updateInfoFromHiCardDto(TransferInfo info, HiCardImportDTO dto) {
        info.setOrderCode(dto.getOrderCode());
        info.setSalesChannel(dto.getSalesChannel());
        info.setOldStatus(dto.getOldStatus());
        info.setNewStatus(dto.getNewStatus());
        info.setCreatedDate(dto.getCreatedDate() != null ? dto.getCreatedDate() : LocalDateTime.now());
        info.setReason(dto.getReason());
        info.setProcessingStatus(dto.getProcessingStatus());
        info.setDescription(dto.getDescription());
        info.setExecutor(dto.getExecutor());
    }

    private TransferTransferDetail createDetailFromHiCardDto(HiCardImportDTO dto, Integer transferOrderId, TransferCommodityTypeCategory category) {
        return TransferTransferDetail.builder()
                .transferOrderId(transferOrderId)
                .commodityTypeCategoryId(category.getCommodityTypeCategoryId())
                .code(category.getCode())
                .name(category.getName())
                .nameCardPortal(category.getNameCardPortal())
                .tempTag(dto.getCardId())
                .quantityOrder(1)
                .codeCurrentUnits(dto.getCodeCurrentUnits()) // Lưu code chi nhánh
                .receivingUnits(null) // Không cần lưu tên chi nhánh
                .codeReceivingUnits(dto.getCodeReceivingUnits()) // Lưu code chi nhánh
                .location(dto.getPrintLocation())
                .deleted(0)
                .transfer(false)
                .quantityTransfer(0)
                .build();
    }

    private TransferInfo createInfoFromHiCardDto(HiCardImportDTO dto, Integer transferDetailsId) {
        return TransferInfo.builder()
                .transferDetailsID(transferDetailsId)
                .orderCode(dto.getOrderCode())
                .salesChannel(dto.getSalesChannel())
                .oldStatus(dto.getOldStatus())
                .newStatus(dto.getNewStatus())
                .createdDate(dto.getCreatedDate() != null ? dto.getCreatedDate() : LocalDateTime.now())
                .reason(dto.getReason())
                .processingStatus(dto.getProcessingStatus())
                .description(dto.getDescription())
                .executor(dto.getExecutor())
                .deleted(0)
                .build();
    }

    @Transactional
    public void validateTransferDetailDuplicate(Integer transferOrderId, SmbCardImportDTO dto) {
        Optional<TransferTransferDetail> existingDetail = transferDetailRepository
                .findByTransferOrderIdAndCodeWithLock(Long.valueOf(transferOrderId), dto.getCode());

        if (existingDetail.isPresent()) {
            // Nếu bản ghi tồn tại và không phải là bản ghi đang được cập nhật
            if (!Objects.equals(existingDetail.get().getTransferDetailsId(), dto.getTransferDetailId())) {
                throw new ApplicationException(
                        "Mã hàng hóa '" + dto.getCode() + "' đã tồn tại trong phiếu với id phiếu: " +
                                transferOrderId + " và loại điều chuyển là: Phôi vật tư in phân tán tại CN");
            }
        }
    }
    // thẻ smb
    @Override
    @Transactional
    public List<SmbCardImportDTO> saveManualSmbCardRequest(List<SmbCardImportDTO> dtos, Integer transferOrderId) {
        List<TransferTransferDetail> detailsToSave = new ArrayList<>();
        List<SmbCardImportDTO> savedDtos = new ArrayList<>();

        // Kiểm tra trùng lặp code trong danh sách dtos
        Set<String> codeSet = new HashSet<>();
        for (SmbCardImportDTO dto : dtos) {
            if (!codeSet.add(dto.getCode())) {
                throw new ApplicationException(
                        "Hàng hóa " + dto.getName() + "("+dto.getCode()+")" +
                                " bị trùng lặp trong danh sách đầu vào cho transferOrderId: " + transferOrderId);
            }
        }

        // Kiểm tra phiếu đề nghị
        TransferTransferOrder order = transferOrderRequestRepository
                .findByTransferOrderIdAndDeleted(transferOrderId, 0)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu đề nghị"));
        if (order.getStatus() != 1 && order.getStatus() != 3) {
            throw new ApplicationException("Trạng thái bản ghi không được thêm/sửa");
        }

        // Lấy fromWarehouseId từ TransferTransferOrder
        Integer fromWarehouseId = order.getFromWarehouseId();
        if (fromWarehouseId == null) {
            throw new ApplicationException("Không tìm thấy thông tin kho nguồn (fromWarehouseId)");
        }

        for (SmbCardImportDTO dto : dtos) {
            TransferTransferDetail detail;
            TransferInfo info;

            // Kiểm tra số lượng âm
            if (dto.getQuantityOrder() < 0) {
                throw new ApplicationException("Số lượng không được nhỏ hơn 0");
            }

            // Kiểm tra trùng lặp mã hàng hóa với cơ sở dữ liệu
            validateTransferDetailDuplicate(transferOrderId, dto);

            // Tìm commodityTypeCategoryId dựa trên tên hàng hóa
            TransferCommodityTypeCategoryDTO category = findCommodityTypeByNameSMB(dto.getName());
            if (category == null) {
                throw new ApplicationException("Không tìm thấy danh mục hàng hóa với Tên hàng hóa='" + dto.getName() + "'");
            }

            Integer commodityTypeCategoryId = category.getCommodityTypeCategoryId().intValue();

            // Kiểm tra số lượng tồn kho
            Long remainingInventory = transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, category.getCode());
            Long totalRequestedQuantity = transferDetailRepository
                    .calcQuantityByTransfer(Long.valueOf(transferOrderId), category.getCode());

            Long currentDetailQuantity = 0L;
            if (dto.getTransferDetailId() != null) {
                TransferTransferDetail existingDetail = transferDetailRepository
                        .findById(dto.getTransferDetailId())
                        .orElseThrow(() -> new ApplicationException("Transfer detail not found with ID: " + dto.getTransferDetailId()));
                currentDetailQuantity = existingDetail.getQuantityOrder() != null ? existingDetail.getQuantityOrder().longValue() : 0L;
            }

            Long newTotalRequestedQuantity = totalRequestedQuantity - currentDetailQuantity + dto.getQuantityOrder();

            if (newTotalRequestedQuantity > remainingInventory) {
                throw new ApplicationException("Tổng số lượng yêu cầu mới (" + newTotalRequestedQuantity +
                        ") vượt quá số lượng tồn kho (" + remainingInventory + ") cho hàng hóa: " +
                        category.getName() + " (" + category.getCode() + ")");
            }

            // Kiểm tra trùng lặp commodityTypeCategoryId
            checkCommodityTypeCategoryIdExists(transferOrderId, commodityTypeCategoryId, dto.getTransferDetailId());

            if (dto.getTransferDetailId() != null) {
                // Cập nhật bản ghi hiện có
                detail = transferDetailRepository.findById(dto.getTransferDetailId())
                        .orElseThrow(() -> new ApplicationException("Transfer detail not found with ID: " + dto.getTransferDetailId()));
                updateDetailFromSmbCardDto(detail, dto, category);
            } else {
                // Tạo mới bản ghi
                detail = createDetailFromSmbCardDto(dto, transferOrderId, category);
            }

            info = new TransferInfo();
            info.setTransferDetailsID(detail.getTransferDetailsId());
            info.setDeleted(0);

            detailsToSave.add(detail);
            savedDtos.add(dto);
        }

        List<TransferTransferDetail> savedDetails = transferDetailRepository.saveAll(detailsToSave);

        // Cập nhật transferDetailId vào DTO để trả về
        for (int i = 0; i < savedDetails.size(); i++) {
            savedDtos.get(i).setTransferDetailId(savedDetails.get(i).getTransferDetailsId());
        }

        return savedDtos;
    }


    @Override
    @Transactional
    public ImportResultWithFile importSmbCardFromFile(MultipartFile file, Integer transferOrderId) throws IOException {
        try {
            // BUG-C0425-0258
            TransferTransferOrder order = transferOrderRequestRepository
                    .findByTransferOrderIdAndDeleted(transferOrderId, 0)
                    .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu đề nghị"));
            if (order.getStatus() != 1 && order.getStatus() != 3) {
                throw new ApplicationException("Trạng thái bản ghi không được thêm/sửa");
            }
            // END BUG-C0425-0258

            // BUG-C0425-0259: Có thể giữ delete nếu cần, nhưng giờ handle aggregate
            // deleteAllDetailsForTransferOrder(transferOrderId);  // Uncomment nếu cần

            ImportResult<SmbCardImportDTO> importResult = readExcelFileForSmbCard(file);
            Map<Integer, List<String>> rowErrorsMap = new HashMap<>();
            validateExcelDataSMB(importResult, rowErrorsMap);

            List<SmbCardImportDTO> smbCardDtos = importResult.getResults();
            ImportResultWithFile saveResult;
            if (!smbCardDtos.isEmpty()) {
                // Filter valid DTOs (no errors from read/validate)
                List<SmbCardImportDTO> validDtos = smbCardDtos.stream()
                        .filter(dto -> !rowErrorsMap.containsKey(dto.getIndex()))
                        .collect(Collectors.toList());
                saveResult = saveTransferRequestForSmbCard(validDtos, transferOrderId, rowErrorsMap);
            } else {
                saveResult = new ImportResultWithFile("Không có dữ liệu hợp lệ để lưu.", null, rowErrorsMap);
            }

            byte[] errorFile = null;
            if (!rowErrorsMap.isEmpty()) {
                try {
                    errorFile = generateErrorFileSmb(smbCardDtos, rowErrorsMap);
                } catch (IOException e) {
                    log.error("Error generating error file: ", e);
                    rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("Lỗi khi tạo file lỗi: " + e.getMessage());
                }
            }

            return new ImportResultWithFile(saveResult.getResultMessage(), errorFile, rowErrorsMap);
        } catch (ApplicationException e) {
            log.error("Lỗi khi nhập thẻ SMB: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Lỗi không mong muốn khi nhập thẻ SMB: ", e);
            throw new ApplicationException("Import thẻ SMB thất bại: " + e.getMessage());
        }
    }

    @Override
    public Page<SmbCardImportDTO> getSmbDetails(TransferDetailSearchRequest transferDetailSearchRequest, Pageable pageable) {
        log.info("Getting SMB card details for transfer order: {}", transferDetailSearchRequest.getTransferOrderId());
        ///  24/04/2025 BUG-C0425-0248 BEGINNNNN
        Optional<TransferTransferOrder> response = transferOrderRepository.findByTransferOrderIdAndDeleted(Math.toIntExact(transferDetailSearchRequest.getTransferOrderId()), 0);
        if (response.isEmpty()) {
            throw new ApplicationException(I18n.RECORD_NOT_EXITS);
        }
        ///  24/04/2025 BUG-C0425-0248 ENDDDDDDDD
        return transferDetailRepository.findSmbDetailsByTransferOrderId(
                transferDetailSearchRequest.getTransferOrderId(),
                transferDetailSearchRequest.getSearchText(),
                pageable
        );
    }

    private void updateDetailFromSmbCardDto(TransferTransferDetail detail, SmbCardImportDTO dto, TransferCommodityTypeCategoryDTO category) {
        detail.setCommodityTypeCategoryId(category.getCommodityTypeCategoryId().intValue());
        detail.setCode(category.getCode()); // Mã hàng hóa
        detail.setName(category.getName()); // Tên hàng hóa
        detail.setQuantityOrder(dto.getQuantityOrder()); // Số lượng
        detail.setQuantityTransfer(dto.getQuantityTransfer() != null ? dto.getQuantityTransfer() : 0); // Số lượng đã điều chuyển, mặc định 0
    }

    private TransferTransferDetail createDetailFromSmbCardDto(SmbCardImportDTO dto, Integer transferOrderId, TransferCommodityTypeCategoryDTO category) {
        return TransferTransferDetail.builder()
                .transferOrderId(transferOrderId)
                .commodityTypeCategoryId(category.getCommodityTypeCategoryId().intValue())
                .code(category.getCode()) // Mã hàng hóa
                .name(category.getName()) // Tên hàng hóa
                .quantityOrder(dto.getQuantityOrder()) // Số lượng
                .quantityTransfer(0) // Số lượng đã điều chuyển mặc định là 0
                .deleted(0)
                .transfer(false)
                .build();
    }

    @Override
    public ImportResult<SmbCardImportDTO> readExcelFileForSmbCard(MultipartFile file) {
        Map<Integer, List<String>> rowErrors = new HashMap<>();

        if (isFileSizeValid(file)) {
            rowErrors.computeIfAbsent(0, k -> new ArrayList<>()).add("Dung lượng file không quá 10MB");
            return new ImportResult<>(Collections.emptyList(), rowErrors);
        }
        if (isFileFormatValid(file)) {
            rowErrors.computeIfAbsent(0, k -> new ArrayList<>()).add("File import không đúng format");
            return new ImportResult<>(Collections.emptyList(), rowErrors);
        }

        List<SmbCardImportDTO> results = new ArrayList<>();

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            try {
                validateExcelTemplate(file, SMB_CARD_HEADERS, null);
            } catch (ApplicationException e) {
                log.error("Validation error: {}", e.getMessage());
                rowErrors.computeIfAbsent(0, k -> new ArrayList<>()).add(e.getMessage());
                return new ImportResult<>(Collections.emptyList(), rowErrors);
            }

            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();

            if (sheet.getLastRowNum() < 1) {
                rowErrors.computeIfAbsent(0, k -> new ArrayList<>()).add("File không chứa dữ liệu.");
                return new ImportResult<>(Collections.emptyList(), rowErrors);
            }

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                rowErrors.computeIfAbsent(0, k -> new ArrayList<>()).add("Sheet không có tiêu đề cột.");
                return new ImportResult<>(Collections.emptyList(), rowErrors);
            }

            Set<String> allProductNames = new HashSet<>();

            // Duyệt nhanh để thu thập tất cả tên sản phẩm
            for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                Row row = sheet.getRow(rowNum);
                if (isEmptyRow(row)) continue;

                Cell nameCell = row.getCell(getColumnIndex(headerRow, formatter, "tên sản phẩm"));
                if (nameCell != null) {
                    String name = formatter.formatCellValue(nameCell).trim();
                    if (StringUtils.isNotBlank(name)) {
                        allProductNames.add(name.toLowerCase());
                    }
                }
            }

            Map<String, TransferCommodityTypeCategoryDTO> smbCategoryMap = getSmbCategoryMap(new ArrayList<>(allProductNames));

            Map<String, Integer> columnMap = new HashMap<>();
            for (int i = 0; i < headerRow.getPhysicalNumberOfCells(); i++) {
                Cell cell = headerRow.getCell(i);
                if (cell != null) {
                    String header = formatter.formatCellValue(cell).trim().toLowerCase();
                    switch (header) {
                        case "stt": columnMap.put("index", i); break;
                        case "tên sản phẩm": columnMap.put("name", i); break;
                        case "số lượng": columnMap.put("quantityOrder", i); break;
                        default: continue;
                    }
                }
            }

            if (!columnMap.containsKey("name") || !columnMap.containsKey("quantityOrder")) {
                rowErrors.computeIfAbsent(0, k -> new ArrayList<>()).add("Thiếu các trường bắt buộc (Tên sản phẩm, Số lượng)");
                return new ImportResult<>(Collections.emptyList(), rowErrors);
            }

            boolean hasData = false;
            Set<String> productNamesInFile = new HashSet<>();

            for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                Row row = sheet.getRow(rowNum);
                if (isEmptyRow(row)) continue;

                hasData = true;
                List<String> rowErrorsList = new ArrayList<>();
                int excelRowIndex = rowNum + 1;

                Cell nameCell = row.getCell(columnMap.get("name"));
                Cell quantityCell = row.getCell(columnMap.get("quantityOrder"));

                validateRequiredFieldsForSmbCard(nameCell, quantityCell, formatter, excelRowIndex, rowErrorsList);

                String name = formatter.formatCellValue(nameCell).trim();
                String nameLower = name.toLowerCase();

                // Check trùng tên sản phẩm trong file
                if (StringUtils.isNotBlank(name)) {
                    if (!productNamesInFile.add(nameLower)) {
                        rowErrorsList.add("Tên sản phẩm '" + name + "' tại dòng " + excelRowIndex + " đã bị trùng");
                    }
                }

                String quantityStr = formatter.formatCellValue(quantityCell).trim();
                Integer quantityOrder = parseQuantity(quantityStr, excelRowIndex, rowErrorsList);
                if (quantityOrder == null) {
                    quantityOrder = 0;
                }

                TransferCommodityTypeCategoryDTO category = smbCategoryMap.get(nameLower);

                if (StringUtils.isNotBlank(name) && category == null) {
                    rowErrorsList.add("Không tìm thấy danh mục hàng hóa với Tên hàng hóa='" + name + "' tại dòng " + excelRowIndex);
                }

                SmbCardImportDTO dto = SmbCardImportDTO.builder()
                        .name(name)
                        .code(category != null ? category.getCode() : null)
                        .quantityOrder(quantityOrder)
                        .quantityTransfer(0)
                        .remainingQuantity(quantityOrder)
                        .index(excelRowIndex)
                        .build();

                results.add(dto);

                if (!rowErrorsList.isEmpty()) {
                    rowErrors.computeIfAbsent(excelRowIndex, k -> new ArrayList<>()).addAll(rowErrorsList);
                }
            }

            if (!hasData && rowErrors.isEmpty()) {
                rowErrors.computeIfAbsent(0, k -> new ArrayList<>()).add("File không chứa dữ liệu hợp lệ.");
            }

            return new ImportResult<>(results, rowErrors);

        } catch (IOException e) {
            log.error("Unexpected error reading Excel file: ", e);
            rowErrors.computeIfAbsent(0, k -> new ArrayList<>()).add("Đã có lỗi xảy ra khi đọc file: " + e.getMessage());
            return new ImportResult<>(Collections.emptyList(), rowErrors);
        }
    }
    private int getColumnIndex(Row headerRow, DataFormatter formatter, String headerName) {
        if (headerRow == null) return -1;

        String lowerHeaderName = headerName.trim().toLowerCase();

        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            if (cell == null) continue;

            String cellValue = formatter.formatCellValue(cell).trim().toLowerCase();
            if (cellValue.equals(lowerHeaderName)) {
                return i;
            }
        }

        return -1; // không tìm thấy
    }
    private volatile Map<String, TransferCommodityTypeCategoryDTO> smbCategoryCacheMap;

    private Map<String, TransferCommodityTypeCategoryDTO> getSmbCategoryMap(List<String> productNames) {
        if (CollectionUtils.isEmpty(productNames)) {
            return Collections.emptyMap();
        }

        List<String> distinctNames = productNames.stream()
                .filter(StringUtils::isNotBlank)
                .map(String::toLowerCase)
                .distinct()
                .toList();

        if (smbCategoryCacheMap == null) {
            synchronized (this) {
                if (smbCategoryCacheMap == null) {
                    List<TransferCommodityTypeCategory> allSmb = transferCommodityTypeCategoryRepository
                            .findAllSmbCategories();

                    smbCategoryCacheMap = allSmb.stream()
                            .filter(c -> StringUtils.isNotBlank(c.getName()))
                            .collect(Collectors.toMap(
                                    c -> c.getName().trim().toLowerCase(),
                                    this::convertToDTO,
                                    (e1, e2) -> e1
                            ));
                }
            }
        }

        Map<String, TransferCommodityTypeCategoryDTO> result = new HashMap<>();
        for (String nameLower : distinctNames) {
            TransferCommodityTypeCategoryDTO dto = smbCategoryCacheMap.get(nameLower);
            if (dto != null) {
                result.put(nameLower, dto);
            }
        }

        return result;
    }
    @Transactional
    public ImportResultWithFile saveTransferRequestForSmbCard(List<SmbCardImportDTO> dtoList, Integer transferOrderId, Map<Integer, List<String>> rowErrorsMap) {
        TransferTransferOrder order = transferOrderRequestRepository
                .findByTransferOrderId(transferOrderId)
                .orElse(null);
        if (order == null) {
            rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("Không tìm thấy đơn điều chuyển với ID: " + transferOrderId);
            return new ImportResultWithFile("Không có dữ liệu hợp lệ để lưu.", null, rowErrorsMap);
        }

        Integer fromWarehouseId = order.getFromWarehouseId();
        if (fromWarehouseId == null) {
            rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("Không tìm thấy thông tin kho nguồn (fromWarehouseId)");
            return new ImportResultWithFile("Không có dữ liệu hợp lệ để lưu.", null, rowErrorsMap);
        }

        if (dtoList.isEmpty()) {
            return new ImportResultWithFile("Import thành công 0 bản ghi.", null, rowErrorsMap);
        }

        Map<String, Long> categoryNetChange = new HashMap<>();
        Map<String, List<Integer>> categoryToRows = new HashMap<>();
        List<TransferTransferDetail> details = new ArrayList<>();
        int successCount = 0;
        boolean hasInventoryError = false;

        // Loop 1: Validate per-row và build net change (không save ở đây)
        for (SmbCardImportDTO dto : dtoList) {
            int rowIndex = dto.getIndex();
            List<String> rowErrors = new ArrayList<>();

            // Validation cơ bản
            if (StringUtils.isBlank(dto.getName())) {
                rowErrors.add("Tên hàng hóa không được để trống");
            } else if (dto.getQuantityOrder() == null || dto.getQuantityOrder() <= 0) {
                rowErrors.add("Số lượng phải là số nguyên dương");
            }

            TransferCommodityTypeCategoryDTO category = null;
            if (StringUtils.isNotBlank(dto.getName())) {
                category = findCommodityTypeByName(dto.getName());
                if (category == null) {
                    rowErrors.add("Không tìm thấy danh mục hàng hóa với Tên hàng hóa='" + dto.getName() + "'");
                } else {
                    String categoryCode = category.getCode();
                    categoryToRows.computeIfAbsent(categoryCode, k -> new ArrayList<>()).add(rowIndex);

                    // Check existing detail (BUG-C0425-0259)
                    Optional<TransferTransferDetail> existingDetail = transferDetailRepository
                            .findByTransferOrderIdAndCodeWithLock(Long.valueOf(transferOrderId), categoryCode);
                    if (existingDetail.isPresent() && !Objects.equals(existingDetail.get().getTransferDetailsId(), dto.getTransferDetailId())) {
                        rowErrors.add("Mã hàng hóa " + categoryCode + " đã tồn tại cho transferOrderId: " + transferOrderId);
                    }

                    // Net change for inventory (luôn tính, dù có lỗi hay không, để aggregate check)
                    Long currentDetailQuantity = 0L;
                    if (dto.getTransferDetailId() != null) {
                        TransferTransferDetail existingDetail1 = transferDetailRepository
                                .findById(dto.getTransferDetailId())
                                .orElse(null);
                        if (existingDetail1 == null) {
                            rowErrors.add("Transfer detail not found with ID: " + dto.getTransferDetailId());
                        } else {
                            currentDetailQuantity = existingDetail1.getQuantityOrder() != null ? existingDetail1.getQuantityOrder().longValue() : 0L;
                        }
                    }
                    Long netChange = dto.getQuantityOrder().longValue() - currentDetailQuantity;
                    categoryNetChange.merge(categoryCode, netChange, Long::sum);
                }
            }

            // Nếu có lỗi per-row, add vào map (không save)
            if (!rowErrors.isEmpty()) {
                List<String> existing = rowErrorsMap.computeIfAbsent(rowIndex, k -> new ArrayList<>());
                for (String error : rowErrors) {
                    if (!existing.contains(error)) {
                        existing.add(error);
                    }
                }
            }
        }

        // Aggregate inventory check (sau khi validate tất cả row)
        for (Map.Entry<String, Long> entry : categoryNetChange.entrySet()) {
            String categoryCode = entry.getKey();
            Long netChange = entry.getValue();
            Long totalRequestedQuantity = transferDetailRepository.calcQuantityByTransfer(Long.valueOf(transferOrderId), categoryCode);
            if (totalRequestedQuantity == null) totalRequestedQuantity = 0L;
            Long remainingInventory = transferInventoryRepository.calcInventoryRemaining(fromWarehouseId, categoryCode);
            if (remainingInventory == null) remainingInventory = 0L;

            Long newTotal = totalRequestedQuantity + netChange;
            if (newTotal < 0) {
                String errorMsg = "Tổng số lượng âm không hợp lệ cho mã hàng hóa: " + categoryCode;
                List<Integer> affectedRows = categoryToRows.getOrDefault(categoryCode, Collections.emptyList());
                for (Integer rowIndex : affectedRows) {
                    List<String> rowErrors = rowErrorsMap.computeIfAbsent(rowIndex, k -> new ArrayList<>());
                    if (!rowErrors.contains(errorMsg)) {
                        rowErrors.add(errorMsg);
                    }
                }
                hasInventoryError = true;
            } else if (newTotal > remainingInventory) {
                String errorMsg = String.format("Tổng số lượng yêu cầu mới (%d) vượt quá số lượng tồn kho (%d) cho hàng hóa: %s (%s)",
                        newTotal, remainingInventory, getNameByCode(categoryCode), categoryCode);
                List<Integer> affectedRows = categoryToRows.getOrDefault(categoryCode, Collections.emptyList());
                for (Integer rowIndex : affectedRows) {
                    List<String> rowErrors = rowErrorsMap.computeIfAbsent(rowIndex, k -> new ArrayList<>());
                    if (!rowErrors.contains(errorMsg)) {
                        rowErrors.add(errorMsg);
                    }
                }
                hasInventoryError = true;
            }
        }

        // SỬA: Chỉ save nếu KHÔNG có lỗi per-row VÀ KHÔNG có inventory error
        boolean hasAnyError = !rowErrorsMap.isEmpty() || hasInventoryError;
        if (!hasAnyError && !dtoList.isEmpty()) {
            // Build details từ tất cả DTO (vì đã validate hết, không có lỗi)
            for (SmbCardImportDTO dto : dtoList) {
                TransferCommodityTypeCategoryDTO category = findCommodityTypeByName(dto.getName());  // Re-find (đã validate OK)
                TransferTransferDetail detail = createDetailFromSmbCardDto(dto, transferOrderId, category);
                details.add(detail);
                successCount++;
            }
            transferDetailRepository.saveAll(details);
        } else {
            successCount = 0;  // Không lưu gì nếu có lỗi
        }

        String resultMessage;
        if (hasAnyError) {
            resultMessage = "Import thất bại do có lỗi.";  // SỬA: Message rõ ràng
        } else {
            resultMessage = "Import thành công " + successCount + " bản ghi.";
        }

        byte[] errorFile = null;
        if (hasAnyError) {  // SỬA: Chỉ generate file nếu có lỗi (per-row hoặc inventory)
            try {
                errorFile = generateErrorFileSmb(dtoList, rowErrorsMap);
            } catch (IOException e) {
                log.error("Error generating error file: ", e);
                rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("Lỗi khi tạo file lỗi: " + e.getMessage());
            }
        }

        return new ImportResultWithFile(resultMessage, errorFile, rowErrorsMap);
    }



    private byte[] generateErrorFileSmb(List<SmbCardImportDTO> dtoList, Map<Integer, List<String>> rowErrorsMap) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("SMB Import Errors");
            Row headerRow = sheet.createRow(0);
            String[] headers = {"STT", "Tên sản phẩm", "Số lượng", "Lỗi"};  // Dựa trên SMB_CARD_HEADERS

            CellStyle errorHeaderStyle = workbook.createCellStyle();
            Font errorFont = workbook.createFont();
            errorFont.setBold(true);
            errorFont.setColor(IndexedColors.RED.getIndex()); // Chữ màu đỏ
            errorHeaderStyle.setFont(errorFont);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);

                // Nếu là cột "Lỗi" thì áp dụng style màu đỏ in đậm
                if ("Lỗi".equalsIgnoreCase(headers[i])) {
                    cell.setCellStyle(errorHeaderStyle);
                }
            }

            int errorColumnIndex = headers.length - 1;
            CellStyle errorCellStyle = workbook.createCellStyle();
            Font errorFont1 = workbook.createFont();
            errorFont1.setColor(IndexedColors.RED.getIndex()); // Màu đỏ
            errorCellStyle.setFont(errorFont1);


            int rowNum = 1;
            for (SmbCardImportDTO dto : dtoList) {
                Row row = sheet.createRow(rowNum);
                row.createCell(0).setCellValue(dto.getIndex() != null ? dto.getIndex().toString() : "");
                row.createCell(1).setCellValue(dto.getName() != null ? dto.getName() : "");
                row.createCell(2).setCellValue(dto.getQuantityOrder() != null ? dto.getQuantityOrder().toString() : "");

                List<String> rowErrors = rowErrorsMap.getOrDefault(dto.getIndex(), Collections.emptyList());
                Cell errorCell = row.createCell(errorColumnIndex);
                if (!rowErrors.isEmpty()) {
                    // Join distinct để tránh lặp
                    String errorText = rowErrors.stream().distinct().collect(Collectors.joining("; "));
                    errorCell.setCellValue(errorText);
                } else {
                    errorCell.setCellValue("");
                    errorCell.setCellStyle(errorCellStyle);
                }
                rowNum++;
            }

            for (int i = 0; i <= errorColumnIndex; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);
            return baos.toByteArray();
        }
    }
    @Override
    public TransferCommodityTypeCategoryDTO findCommodityTypeByName(String name) {
        try {
            TransferCommodityTypeCategory category = transferCommodityTypeCategoryRepository
                    .findByName(name.trim().toLowerCase());
            if (category == null) {
                throw new ApplicationException("Không tìm thấy loại hàng hóa với tên: " + name);
            }
            return convertToDTO(category);
        } catch (Exception e) {
            throw new ApplicationException("Lỗi khi tìm kiếm loại hàng hóa: " + e.getMessage());
        }
    }
    public TransferCommodityTypeCategoryDTO findCommodityTypeByNameSMB(String name) {
        try {
            TransferCommodityTypeCategory category = transferCommodityTypeCategoryRepository
                    .findByNameSMB(name.trim().toLowerCase());
            return convertToDTO(category);
        } catch (Exception e) {
            return null;
        }
    }
    //huydq
    private TransferCommodityTypeCategoryDTO convertToDTO(TransferCommodityTypeCategory entity) {
        if (entity == null) return null;

        return new TransferCommodityTypeCategoryDTO(
                entity.getCommodityTypeCategoryId().longValue(),
                entity.getName(),
                entity.getCode(),
                entity.getNameCardPortal(),
                entity.getDeleted(),
                null
        );
    }
    // Các phương thức hỗ trợ đọc Excel
    private boolean isFileSizeValid(MultipartFile file) {
        return file.getSize() > 10 * 1024 * 1024;  // 3MB
    }

    private boolean isFileFormatValid(MultipartFile file) {
        String filename = file.getOriginalFilename();
        return filename == null || (!filename.endsWith(".xlsx") && !filename.endsWith(".xls"));
    }

    private boolean isEmptyRow(Row row) {
        if (row == null) return true;
        for (int i = 0; i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String cellValue = new DataFormatter().formatCellValue(cell).trim();
                if (!cellValue.isEmpty()) {
                    return false;
                }
            }
        }

        return true;
    }
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return null;

        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getLocalDateTimeCellValue().toString();
                } else {
                    double numericValue = cell.getNumericCellValue();
                    if (numericValue == Math.floor(numericValue)) {
                        yield String.valueOf((long) numericValue);
                    } else {
                        yield String.valueOf(numericValue);
                    }
                }
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> null;
        };
    }

    private BigDecimal getCellValueAsBigDecimal(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case NUMERIC:
                return BigDecimal.valueOf(cell.getNumericCellValue());
            case STRING:
                String cellValue = cell.getStringCellValue().trim();
                if ("N".equalsIgnoreCase(cellValue)) return BigDecimal.ZERO;
                try {
                    return new BigDecimal(cellValue);
                } catch (NumberFormatException e) {
                    return null;
                }
            default:
                return null;
        }
    }

    private LocalDateTime getCellValueAsLocalDateTime(Cell cell) {
        if (cell == null) return null;

        try {
            // Nếu là kiểu ngày tháng Excel
            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
                return cell.getLocalDateTimeCellValue();
            }
            // Nếu là kiểu chuỗi, thử phân tích với nhiều định dạng
            else if (cell.getCellType() == CellType.STRING) {
                String dateStr = cell.getStringCellValue().trim();
                if (dateStr.isEmpty()) return null;

                // Thử với nhiều mẫu ngày tháng và thời gian khác nhau
                List<String> patterns = Arrays.asList(
                        "dd/MM/yyyy h:mm:ss a", // Định dạng 24/11/2024 5:04:26 PM
                        "dd/MM/yyyy HH:mm:ss",  // Định dạng 24/11/2024 17:04:26
                        "MM/dd/yyyy h:mm:ss a", // Định dạng 11/24/2024 5:04:26 PM
                        "MM/dd/yyyy HH:mm:ss",  // Định dạng 11/24/2024 17:04:26
                        "dd/MM/yyyy",           // Chỉ ngày tháng
                        "MM/dd/yyyy",           // Chỉ ngày tháng (kiểu US)
                        "yyyy-MM-dd HH:mm:ss",  // ISO format với thời gian
                        "yyyy-MM-dd"            // ISO format không có thời gian
                );

                for (String pattern : patterns) {
                    try {
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);

                        // Thử parse dạng LocalDateTime trước
                        try {
                            return LocalDateTime.parse(dateStr, formatter);
                        } catch (Exception e) {
                            // Nếu không phải LocalDateTime, thử LocalDate
                            try {
                                LocalDate date = LocalDate.parse(dateStr, formatter);
                                return date.atStartOfDay();
                            } catch (Exception ex) {
                                // Tiếp tục với pattern tiếp theo
                            }
                        }
                    } catch (Exception e) {
                        // Tiếp tục thử với pattern khác
                        continue;
                    }
                }

                // Nếu không có pattern nào khớp, thử với regex
                if (dateStr.matches("\\d{1,2}/\\d{1,2}/\\d{4}")) {
                    String[] parts = dateStr.split("/");
                    int part1 = Integer.parseInt(parts[0]);
                    int part2 = Integer.parseInt(parts[1]);
                    int year = Integer.parseInt(parts[2]);

                    // Phân tích dd/MM hay MM/dd
                    if (part1 > 12 && part2 <= 12) {
                        // Chắc chắn là dd/MM/yyyy
                        return LocalDateTime.of(year, part2, part1, 0, 0);
                    } else if (part1 <= 12 && part2 > 12 && part2 <= 31) {
                        // Chắc chắn là MM/dd/yyyy
                        return LocalDateTime.of(year, part1, part2, 0, 0);
                    } else if (part1 <= 12 && part2 <= 12) {
                        // Trường hợp không rõ ràng - mặc định là dd/MM/yyyy (định dạng Việt Nam)
                        return LocalDateTime.of(year, part2, part1, 0, 0);
                    }
                }

                // Thử xử lý các định dạng phức tạp hơn với hỗ trợ thủ công
                // Ví dụ: "24/11/2024  5:04:26 PM"
                if (dateStr.matches("\\d{1,2}/\\d{1,2}/\\d{4}\\s+\\d{1,2}:\\d{2}:\\d{2}\\s+(AM|PM)")) {
                    try {
                        // Tách phần ngày và phần thời gian
                        String[] mainParts = dateStr.trim().split("\\s+");
                        String datePart = mainParts[0]; // "24/11/2024"
                        String timePart = mainParts[1]; // "5:04:26"
                        String amPm = mainParts[2];     // "PM"

                        // Tách phần ngày
                        String[] dateParts = datePart.split("/");
                        int day = Integer.parseInt(dateParts[0]);
                        int month = Integer.parseInt(dateParts[1]);
                        int year = Integer.parseInt(dateParts[2]);

                        // Tách phần thời gian
                        String[] timeParts = timePart.split(":");
                        int hour = Integer.parseInt(timeParts[0]);
                        int minute = Integer.parseInt(timeParts[1]);
                        int second = Integer.parseInt(timeParts[2]);

                        // Xử lý AM/PM
                        if (amPm.equalsIgnoreCase("PM") && hour < 12) {
                            hour += 12;
                        } else if (amPm.equalsIgnoreCase("AM") && hour == 12) {
                            hour = 0;
                        }

                        return LocalDateTime.of(year, month, day, hour, minute, second);
                    } catch (Exception e) {
                        log.debug("Không thể phân tích định dạng ngày tháng phức tạp: {}", dateStr);
                    }
                }
            }

            return null;
        } catch (Exception e) {
            log.error("Lỗi chuyển đổi ô thành LocalDateTime: {}", e.getMessage());
            return null;
        }
    }
    private Integer parseQuantity(String quantityStr, int excelRowIndex, List<String> rowErrorsList) {
        if (StringUtils.isBlank(quantityStr)) {
            if (rowErrorsList != null) {
                rowErrorsList.add("Số lượng tại dòng " + excelRowIndex + " không được để trống");
            }
            return null;
        }
        try {
            Integer quantity = Integer.parseInt(quantityStr);
            if (quantity <= 0) {
                if (rowErrorsList != null) {
                    rowErrorsList.add("Số lượng tại dòng " + excelRowIndex + " phải là số nguyên dương");
                }
                return null;
            }
            return quantity;
        } catch (NumberFormatException e) {
            if (rowErrorsList != null) {
                rowErrorsList.add("Số lượng tại dòng " + excelRowIndex + " phải là số nguyên dương");
            }
            return null;
        }
    }
    private Boolean validateRequiredFieldsForNormalCard(Row row, DataFormatter formatter, int rowNum, List<String> errorMessages) {
        if (Objects.isNull(row)) {
            errorMessages.add("Dòng " + (rowNum + 1) + " trống hoàn toàn");
            return false;
        }
        Map<Integer, String> requiredFields = Map.of(
                6, "Loại sản phẩm",
                7, "Hạng thẻ",
                12, "Tên CNPH",
                13, "Tên CNYC",
                16, "ID thẻ",
                26, "Phôi thẻ",
                31,"Nơi in"
        );

        List<String> missingFields = new ArrayList<>();
        for (Map.Entry<Integer, String> field : requiredFields.entrySet()) {
            Cell cell = row.getCell(field.getKey());
            if (Objects.isNull(cell)) {
                missingFields.add(field.getValue());
                continue;
            }
            String value = formatter.formatCellValue(cell).trim();
            if (value.isEmpty()) {
                missingFields.add(field.getValue());
            }
        }

        if (!missingFields.isEmpty()) {
            errorMessages.add(String.format("Dòng %d: Các trường sau không được để trống: %s",
                    rowNum + 1, String.join(", ", missingFields)));
            return false;
        }
        return true;
    }
    private void validateRequiredFieldsForHiCard(Cell cardIdCell, Cell blankTypeCell, Cell receivingBranchCell,
                                                 DataFormatter formatter, int rowNum, String sheetName, List<String> errorMessages) {

        List<String> missingFields = new ArrayList<>();

        // Kiểm tra ID thẻ
        String cardId = formatter.formatCellValue(cardIdCell).trim();
        if (cardId.isEmpty()) {
            missingFields.add("ID thẻ");
        }

        // Kiểm tra Loại phôi thẻ
        String blankType = formatter.formatCellValue(blankTypeCell).trim();
        if (blankType.isEmpty()) {
            missingFields.add("Loại phôi thẻ");
        }

        // Kiểm tra CNYC
        String receivingBranch = formatter.formatCellValue(receivingBranchCell).trim();
        if (receivingBranch.isEmpty()) {
            missingFields.add("CNYC");
        }

        if (!missingFields.isEmpty()) {
            errorMessages.add(String.format("Dòng %d trong sheet %s: Các trường sau không được để trống: %s",
                    rowNum + 1, sheetName, String.join(", ", missingFields)));
        }
    }
    private void validateRequiredFieldsForSmbCard(Cell nameCell, Cell quantityCell, DataFormatter formatter, int excelRowIndex, List<String> rowErrorsList) {
        String name = formatter.formatCellValue(nameCell).trim();
        if (StringUtils.isBlank(name)) {
            rowErrorsList.add("Tên sản phẩm là trường bắt buộc tại dòng " + excelRowIndex);
        }

        // Chỉ check blank cho quantity ở đây, format/positive ở parseQuantity
        String quantityStr = formatter.formatCellValue(quantityCell).trim();
        if (StringUtils.isBlank(quantityStr)) {
            rowErrorsList.add("Số lượng là trường bắt buộc tại dòng " + excelRowIndex);
        }
        // Không parse ở đây nữa, tránh lặp
    }
    private void checkCommodityTypeCategoryIdExists(Integer transferOrderId, Integer commodityTypeCategoryId, Integer transferDetailId) {
        // Nếu không phải cập nhật (transferDetailId là null), kiểm tra bình thường
        if (transferDetailId == null) {
            List<TransferTransferDetail> existingDetails = transferDetailRepository.findByTransferOrderIdAndCommodityTypeCategoryIdAndDeleted(
                    transferOrderId, commodityTypeCategoryId, 0);

            if (!existingDetails.isEmpty()) {
                throw new ApplicationException("Hàng hóa đã tồn tại trong danh sách chi tiết của phiếu!");
            }
        } else {
            // Nếu là cập nhật, loại trừ bản ghi hiện tại (transferDetailId) khỏi kiểm tra
            List<TransferTransferDetail> existingDetails = transferDetailRepository.findByTransferOrderIdAndCommodityTypeCategoryIdAndDeletedAndTransferDetailsIdNot(
                    transferOrderId, commodityTypeCategoryId, 0, transferDetailId);

            if (!existingDetails.isEmpty()) {
                throw new ApplicationException("Hàng hóa đã tồn tại trong danh sách chi tiết của phiếu!");
            }
        }
    }
    @Override
    @Transactional
    public String updateTransferStatus(Integer transferDetailId, boolean transfer) {
        try {
            // Kiểm tra xem transferDetailId có tồn tại không
            TransferTransferDetail detail = transferDetailRepository.findById(transferDetailId)
                    .orElseThrow(() -> new ApplicationException("Transfer detail not found with ID: " + transferDetailId));

            // Cập nhật trường transfer
            detail.setTransfer(transfer);
            transferDetailRepository.save(detail);
            String message = "Cập nhật trạng thái transfer thành công";
            log.info("Successfully updated transfer status to {} for transferDetailId: {}", transfer, transferDetailId);
            return message;
        } catch (ApplicationException e) {
            log.error("Error updating transfer status: {}", e.getMessage());
            throw  new ApplicationException(e.getMessage());
        }
    }
    private TransferOrderDTO findTransferOrderById(Integer transferOrderId) {
        TransferTransferOrder transferOrder = transferOrderRequestRepository.findByTransferOrderIdAndDeleted(transferOrderId, 0)
                .orElseThrow(() -> new ApplicationException("Transfer order not found with ID: " + transferOrderId));
        return transferOrderRequestMapper.toDto(transferOrder);
    }

    private List<SmbCardExportDTO> prepareExportData(Integer transferOrderId) {
        // Kiểm tra transferOrderId
        if (transferOrderId == null) {
            throw new ApplicationException("id phiếu không được để trống!");
        }

        List<SmbCardExportDTO> exportData = transferDetailRepository.findExportDataByTransferOrderId(transferOrderId);

        if (exportData == null || exportData.isEmpty()) {
            log.warn("Không có dữ liệu để export cho transferOrderId: {}", transferOrderId);
            return new ArrayList<>();
        }

        return exportData;
    }
    // <!--    CR_059 bg-->

    private byte[] generateExportWord(Integer transferOrderId) throws IOException {
        // Đọc file mẫu từ resources
        ClassPathResource resource = new ClassPathResource("template/export/export_smb.docx");
        try (InputStream inputStream = resource.getInputStream();
             XWPFDocument document = new XWPFDocument(inputStream)) {

            // Lấy thông tin từ TransferOrder
            TransferOrderDTO transferOrder = findTransferOrderById(transferOrderId);
            String code = transferOrder.getCode();
            Integer toWarehouseId = transferOrder.getToWarehouseId();
            String toOrganization = transferOrder.getToOrganization();

            // Lấy tên kho từ toWarehouseId
            TransferWarehouse warehouse = transferWarehouseRepository.findByIdAndDeletedIs(toWarehouseId, 0)
                    .orElseThrow(() -> new ApplicationException("Warehouse not found with ID: " + toWarehouseId));
            String warehouseName = warehouse.getName();

            // Lấy ngày tháng năm hiện tại
            LocalDateTime now = LocalDateTime.now();
            String date = now.getDayOfMonth() + " tháng " + now.getMonthValue() + " năm " + now.getYear();

            // Định nghĩa các placeholder cần thay thế
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("${organization}", toOrganization);
            placeholders.put("${code}", code);
            placeholders.put("${date}", date);
            placeholders.put("${warehouse}", warehouseName);

            log.info("Placeholders to replace: {}", placeholders);

            // Thay thế trong tất cả các đoạn văn
            replaceInAllParagraphs(document, placeholders);

            // Thay thế trong tất cả các bảng
            replaceInAllTables(document, placeholders);

            // Thay thế trong header/footer
            replaceInHeadersAndFooters(document, placeholders);

            // Xử lý bảng dữ liệu
            processDataTable(document, transferOrderId);
            //Bổ sung phần chữ ký
            List<XWPFTable> tables = document.getTables();


            if (!tables.isEmpty()) {
                if (Strings.isNotBlank(transferOrder.getRequestForIssuanceUser())) {
                    tables.get(2).getRow(5).getCell(0).setText(transferOrder.getRequestForIssuanceUser());
                }
                if (Strings.isNotBlank(transferOrder.getExecutiveBoardDigitalOpsCardCenterUser())) {
                    tables.get(2).getRow(5).getCell(1).setText(transferOrder.getExecutiveBoardDigitalOpsCardCenterUser());
                }
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.write(out);
            byte[] wordContent = out.toByteArray();
            byte[] pdfBytes;
            try (ByteArrayInputStream wordInputStream = new ByteArrayInputStream(wordContent)) {
                pdfBytes = docx2PdfService.convertToPdf(wordInputStream);
            } catch (Exception e) {
                throw new ApplicationException(e.getMessage());
            }
            saveFilePdf("Tài liệu smb_" + transferOrder.getCode() + ".pdf", GlobalConstant.CONNTENT_TYPE_PDF,
                    pdfBytes, transferOrderId, transferOrder.getCode());
            return pdfBytes;
        }
    }
    // <!--    CR_059 end-->

    private void replaceInAllParagraphs(XWPFDocument document, Map<String, String> placeholders) {
        for (XWPFParagraph paragraph : document.getParagraphs()) {
            replaceInParagraph(paragraph, placeholders);
        }
    }

    private void replaceInParagraph(XWPFParagraph paragraph, Map<String, String> placeholders) {
        String paragraphText = paragraph.getText();
        log.info("Checking paragraph: '{}'", paragraphText);

        boolean containsPlaceholder = false;
        for (String placeholder : placeholders.keySet()) {
            if (paragraphText.contains(placeholder)) {
                containsPlaceholder = true;
                log.info("Found placeholder '{}' in paragraph: '{}'", placeholder, paragraphText);
                break;
            }
        }

        if (containsPlaceholder) {
            List<XWPFRun> runs = paragraph.getRuns();
            for (int i = 0; i < runs.size(); i++) {
                XWPFRun run = runs.get(i);
                String text = run.getText(0);
                if (text != null) {
                    log.info("  Run {}: '{}'", i, text);
                    String originalText = text;

                    for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                        if (text.contains(entry.getKey())) {
                            text = text.replace(entry.getKey(), entry.getValue());
                            log.info("  Replacing '{}' with '{}' in run {}", entry.getKey(), entry.getValue(), i);
                        }
                    }

                    if (!originalText.equals(text)) {
                        run.setText(text, 0);
                    }
                }
            }
        }
    }

    private void replaceInAllTables(XWPFDocument document, Map<String, String> placeholders) {
        for (XWPFTable table : document.getTables()) {
            for (XWPFTableRow row : table.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    for (XWPFParagraph paragraph : cell.getParagraphs()) {
                        replaceInParagraph(paragraph, placeholders);
                    }
                }
            }
        }
    }

    private void replaceInHeadersAndFooters(XWPFDocument document, Map<String, String> placeholders) {
        // Xử lý headers
        for (XWPFHeader header : document.getHeaderList()) {
            for (XWPFParagraph paragraph : header.getParagraphs()) {
                replaceInParagraph(paragraph, placeholders);
            }
            for (XWPFTable table : header.getTables()) {
                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        for (XWPFParagraph paragraph : cell.getParagraphs()) {
                            replaceInParagraph(paragraph, placeholders);
                        }
                    }
                }
            }
        }

        for (XWPFFooter footer : document.getFooterList()) {
            for (XWPFParagraph paragraph : footer.getParagraphs()) {
                replaceInParagraph(paragraph, placeholders);
            }
            for (XWPFTable table : footer.getTables()) {
                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        for (XWPFParagraph paragraph : cell.getParagraphs()) {
                            replaceInParagraph(paragraph, placeholders);
                        }
                    }
                }
            }
        }
    }

    private void processDataTable(XWPFDocument document, Integer transferOrderId) {
        // Lấy dữ liệu
        List<SmbCardExportDTO> exportData = prepareExportData(transferOrderId);

        XWPFTable table = document.getTables().size() > 1 ? document.getTables().get(1) : null;
        if (table != null) {
            // Lấy số cột từ header row (hàng đầu tiên)
            XWPFTableRow headerRow = table.getRow(0);
            int numColumns = headerRow.getTableCells().size();
            log.info("Number of columns in table: {}", numColumns); // Debug số cột

            // Lặp qua từng ô trong header để kiểm tra nội dung
            for (int i = 0; i < headerRow.getTableCells().size(); i++) {
                XWPFTableCell cell = headerRow.getTableCells().get(i);
                String cellText = cell.getText().trim();
                log.info("Column {}: Text = '{}'", i, cellText);
            }

            // Kiểm tra số cột
            if (numColumns < 7) {
                throw new ApplicationException("Bảng trong file Word chỉ có " + numColumns + " cột, yêu cầu ít nhất 7 cột (STT, Loại vật tư, Mã hàng, Tên sản phẩm, ĐVT, Số lượng, Ghi chú). Vui lòng kiểm tra merge cell hoặc định dạng bảng.");
            }

            // Xóa các hàng hiện có (giữ header)
            while (table.getNumberOfRows() > 1) {
                table.removeRow(1);
            }

            // Thêm dữ liệu từ exportData
            int rowNum = 1;
            for (SmbCardExportDTO dto : exportData) {
                XWPFTableRow row = table.createRow();
                // Kiểm tra và tạo đủ số cột
                while (row.getTableCells().size() < numColumns) {
                    row.createCell();
                }
                // Ghi dữ liệu vào các cột
                row.getCell(0).setText(String.valueOf(rowNum++)); // STT
                row.getCell(1).setText(dto.getMaterialType() != null ? dto.getMaterialType() : ""); // Loại vật tư
                row.getCell(2).setText(dto.getProductCode() != null ? dto.getProductCode() : ""); // Mã hàng
                row.getCell(3).setText(dto.getProductName() != null ? dto.getProductName() : ""); // Tên sản phẩm
                row.getCell(4).setText("Chiếc"); // ĐVT
                row.getCell(5).setText(dto.getQuantity() != null ? formatBigDecimal(BigDecimal.valueOf(dto.getQuantity())) : ""); // Số lượng
                row.getCell(6).setText(""); // Ghi chú (để trống theo mẫu)
            }
        }

    }
    private void saveFile(String fileName, String contentType, byte[] content, long refId, String code) {
        MultipartFile fileSave = new MockMultipartFile(fileName,
                fileName,
                contentType,
                content);
        AttachmentRequest request = AttachmentRequest.builder()
                .refId(refId)
                .type(AttachmentType.APPROVAL_DOCUMENT)
                .file(fileSave)
                .build();
        fileSevices.saveAttachment(code, null,
                (long) ApprovalType.TRANSFER_TRANSFER.getRefType(),
                Status.SYSTEM_FILE, request);
    }
    private void saveFilePdf(String fileName, String contentType, byte[] content, long refId, String code) {
        MultipartFile fileSave = new MockMultipartFile(fileName,
                fileName,
                contentType,
                content);
        AttachmentRequest request = AttachmentRequest.builder()
                .refId(refId)
                .type(AttachmentType.APPROVAL_REQUIRED_DOCUMENT)
                .file(fileSave)
                .build();
        fileSevices.saveAttachment(code, null,
                (long) ApprovalType.TRANSFER_TRANSFER.getRefType(),
                Status.SYSTEM_FILE, request);
    }
    @Override
    @Transactional
    public byte[] exportTransferDetailsToWord(Integer transferOrderId) throws IOException {
        return generateExportWord(transferOrderId);
    }

    //huydq_16_09_25_bg

    private Row cloneRow(Sheet sheet, Row sourceRow, int targetRowIndex) {
        // Dịch chuyển các hàng phía dưới xuống
        sheet.shiftRows(targetRowIndex, sheet.getLastRowNum(), 1);

        // Tạo hàng mới
        Row newRow = sheet.createRow(targetRowIndex);
        newRow.setHeight(sourceRow.getHeight());

        return newRow;
    }

        @Override
    @Transactional
    public byte[] exportTransferDetailsToExcel(Integer transferOrderId) throws IOException {
        log.info("Bắt đầu xuất phôi thẻ ra Excel cho transferOrderId: {}", transferOrderId);

        // Kiểm tra tồn tại của đơn điều chuyển
        TransferTransferOrder transferOrder = transferOrderRequestRepository.findByTransferOrderIdAndDeleted(transferOrderId, 0)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy đơn điều chuyển với ID: " + transferOrderId));

        // Lấy số thứ tự (index) từ query
        LocalDate startOfDay = transferOrder.getCreatedDTG().toLocalDate();
        LocalDate endOfDay = startOfDay.plusDays(1).minusDays(1);
        Integer index = transferOrderRequestRepository.countTransferTransferOrderByCreatedDTG(startOfDay.atStartOfDay(), endOfDay.atStartOfDay().plusSeconds(86399));
        String indexText = "Lần " + (index != null ? index : 1);

        // Định dạng ngày tháng năm hiện tại
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String currentDate = LocalDate.now().format(dateFormatter); // Ngày hiện tại: 15/05/2025

        // Đọc file template Excel
        ClassPathResource resource = new ClassPathResource("template/export/template_export_card.xlsx");
        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            // Lấy sheet đầu tiên
            Sheet sheet = workbook.getSheetAt(0);

            // Thay thế placeholder cho index và ngày tháng
            replacePlaceholder(sheet, 7, 2, "{index}", indexText); // Ô C8
            replacePlaceholder(sheet, 7, 3, "{index}", indexText); // Ô D8

            // ===== CỐ ĐỊNH ĐỘ RỘNG CỘT J =====
            sheet.setColumnWidth(9, 20 * 256); // cột J


            // Tạo font Times New Roman chung
            Font timesNewRomanFont = workbook.createFont();
            timesNewRomanFont.setFontName("Times New Roman");
            timesNewRomanFont.setFontHeightInPoints((short) 12);


            CellStyle baseBorderStyle = workbook.createCellStyle();
            baseBorderStyle.setBorderTop(BorderStyle.THIN);
            baseBorderStyle.setBorderBottom(BorderStyle.THIN);
            baseBorderStyle.setBorderLeft(BorderStyle.THIN);
            baseBorderStyle.setBorderRight(BorderStyle.THIN);
            baseBorderStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            baseBorderStyle.setFont(timesNewRomanFont);


            CellStyle textStyle = workbook.createCellStyle();
            textStyle.cloneStyleFrom(baseBorderStyle);
            textStyle.setAlignment(HorizontalAlignment.LEFT);

            CellStyle dateStyle = workbook.createCellStyle();
            dateStyle.cloneStyleFrom(baseBorderStyle);
            dateStyle.setAlignment(HorizontalAlignment.CENTER);

            Font boldTimesNewRoman = workbook.createFont();
            boldTimesNewRoman.setFontName("Times New Roman");
            boldTimesNewRoman.setFontHeightInPoints((short) 11);
            boldTimesNewRoman.setBold(true);


            CellStyle boldStyle = workbook.createCellStyle();
            boldStyle.cloneStyleFrom(baseBorderStyle);
            boldStyle.setFont(boldTimesNewRoman);


            Row row2 = sheet.getRow(1);
            if (row2 == null) row2 = sheet.createRow(1);
            Cell j2Cell = row2.getCell(9);
            if (j2Cell == null) j2Cell = row2.createCell(9);
            j2Cell.setCellValue("Bảng Kê Ngày:");
            j2Cell.setCellStyle(textStyle);


            Row row3 = sheet.getRow(2);
            if (row3 == null) row3 = sheet.createRow(2);
            Cell j3Cell = row3.getCell(9);
            if (j3Cell == null) j3Cell = row3.createCell(9);
            j3Cell.setCellValue(currentDate);
            j3Cell.setCellStyle(dateStyle);


            Row row4 = sheet.getRow(3);
            if (row4 == null) row4 = sheet.createRow(3);
            Cell j4Cell = row4.getCell(9);
            if (j4Cell == null) j4Cell = row4.createCell(9);
            j4Cell.setCellValue("Giao nhận ngày:");
            j4Cell.setCellStyle(textStyle);


            Row row5 = sheet.getRow(4);
            if (row5 == null) row5 = sheet.createRow(4);
            Cell j5Cell = row5.getCell(9);
            if (j5Cell == null) j5Cell = row5.createCell(9);
            j5Cell.setCellValue(currentDate);
            j5Cell.setCellStyle(dateStyle);

            // Lấy tất cả chi tiết của đơn điều chuyển
            List<TransferTransferDetail> details = transferDetailRepository.findByTransferOrderIdAndDeleted(transferOrderId, 0);
            if (details.isEmpty()) {
                throw new ApplicationException("Không có dữ liệu để xuất");
            }

            // Lấy tất cả mã code từ details
            List<String> codes = details.stream()
                    .map(TransferTransferDetail::getCode)
                    .filter(code -> code != null && !code.isEmpty())
                    .distinct()
                    .toList();

            // Tải trước dữ liệu TransferCommodityTypeCategory
            Map<String, TransferCommodityTypeCategory> categoryMap = transferCommodityTypeCategoryRepository
                    .findByCodeInAndDeleted(codes, GlobalConstant.NOT_DELETE)
                    .stream()
                    .collect(Collectors.toMap(TransferCommodityTypeCategory::getCode, category -> category));

            // Lấy tất cả cardGroup từ TransferCommodityTypeCategory
            Set<String> cardGroups = categoryMap.values().stream()
                    .map(TransferCommodityTypeCategory::getCardGroup)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            // Tải trước dữ liệu TransferCommon
            Map<String, TransferCommon> commonMap = transferCommonRepository
                    .findByCommonCodeIn(cardGroups)
                    .stream()
                    .collect(Collectors.toMap(TransferCommon::getCommonCode, common -> common));

            // Nhóm chi tiết theo nhóm lớn, danh mục chính, loại thẻ và location
            Map<String, Map<String, Map<String, Map<String, Integer>>>> groupedDetails = new HashMap<>();
            for (TransferTransferDetail detail : details) {
                String code = detail.getCode();
                String location = detail.getLocation() != null ? detail.getLocation().toLowerCase() : "";
                Integer quantity = detail.getQuantityOrder();

                // Kiểm tra dữ liệu hợp lệ
                if (code == null || code.isEmpty() || quantity == null || !isValidLocation(location)) {
                    continue;
                }

                // Lấy thông tin từ categoryMap
                TransferCommodityTypeCategory category = categoryMap.get(code);
                String group = "";
                String categoryName = "";
                String cardType = "";
                if (category != null) {
                    categoryName = category.getProductTypeTE66();
                    cardType = category.getNameCardPortal();
                    String cardGroup = category.getCardGroup();
                    if (cardGroup != null) {
                        TransferCommon common = commonMap.get(cardGroup);
                        if (common != null) {
                            group = common.getCommonName();
                        }
                    }
                }

                groupedDetails.computeIfAbsent(group, k -> new HashMap<>())
                        .computeIfAbsent(categoryName, k -> new HashMap<>())
                        .computeIfAbsent(cardType, k -> new HashMap<>())
                        .merge(location, quantity, Integer::sum);
            }


            //  TẠO CÁC STYLE CHO DATA ROWS
//            Font boldFont  = workbook.createFont();
//            boldTimesNewRoman .setBold(true);

            Font normalFont = workbook.createFont();
            normalFont.setFontName("Times New Roman");
            normalFont.setFontHeightInPoints((short) 11);
            normalFont.setBold(false);


            // Style cho nhóm lớn (in đậm, căn giữa)
            CellStyle groupHeaderStyle = workbook.createCellStyle();
            groupHeaderStyle.cloneStyleFrom(baseBorderStyle);
            groupHeaderStyle.setFont(boldTimesNewRoman );
            groupHeaderStyle.setAlignment(HorizontalAlignment.LEFT);


            // Style cho số thứ tự nhóm
            CellStyle groupIndexStyle = workbook.createCellStyle();
            groupIndexStyle.cloneStyleFrom(baseBorderStyle);
            groupIndexStyle.setFont(normalFont );
            groupIndexStyle.setAlignment(HorizontalAlignment.CENTER);

            // Style cho danh mục - text (in đậm, căn trái)
            CellStyle categoryTextStyle = workbook.createCellStyle();
            categoryTextStyle.cloneStyleFrom(baseBorderStyle);
            categoryTextStyle.setFont(boldTimesNewRoman );
            categoryTextStyle.setAlignment(HorizontalAlignment.LEFT);

            // Style cho danh mục - số (in đậm, căn phải)
            CellStyle categoryNumberStyle = workbook.createCellStyle();
            categoryNumberStyle.cloneStyleFrom(baseBorderStyle);
            categoryNumberStyle.setFont(boldTimesNewRoman );
            categoryNumberStyle.setAlignment(HorizontalAlignment.RIGHT);

            // Style cho loại thẻ - text (không in đậm, căn trái)
            CellStyle cardTypeTextStyle = workbook.createCellStyle();
            cardTypeTextStyle.cloneStyleFrom(baseBorderStyle);
            cardTypeTextStyle.setFont(normalFont);
            cardTypeTextStyle.setAlignment(HorizontalAlignment.LEFT);

            // Style cho loại thẻ - số lượng (không in đậm, căn phải)
            CellStyle cardTypeNumberStyle = workbook.createCellStyle();
            cardTypeNumberStyle.cloneStyleFrom(baseBorderStyle);
            cardTypeNumberStyle.setFont(normalFont);
            cardTypeNumberStyle.setAlignment(HorizontalAlignment.RIGHT);

            // Style cho hàng trống
            CellStyle emptyRowStyle = workbook.createCellStyle();
            emptyRowStyle.cloneStyleFrom(baseBorderStyle);

            // Bắt đầu chèn dữ liệu từ hàng 9 (index 8)
            int currentRow = 8; // Hàng 9
            int globalIndex = 1; // Số thứ tự toàn cục

            // Lấy hàng mẫu (hàng 9) để clone
            Row templateRow = sheet.getRow(8);
            if (templateRow == null) {
                throw new ApplicationException("Template không có hàng mẫu để clone tại hàng 9");
            }

            // Tính tổng toàn bộ MB và MK
            int totalMB = 0;
            int totalMK = 0;

            for (Map.Entry<String, Map<String, Map<String, Map<String, Integer>>>> groupEntry : groupedDetails.entrySet()) {
                String group = groupEntry.getKey();
                Map<String, Map<String, Map<String, Integer>>> categories = groupEntry.getValue();

                // Thêm hàng tiêu đề nhóm lớn
                Row groupRow = cloneRow(sheet, templateRow, currentRow++);
                Cell indexCell = groupRow.createCell(0);
                indexCell.setCellValue(globalIndex++);
                indexCell.setCellStyle(groupIndexStyle);

                Cell groupCell = groupRow.createCell(1);
                groupCell.setCellValue("THẺ " + group.toUpperCase());
                groupCell.setCellStyle(groupHeaderStyle);


                // Apply border cho các cell còn lại trong hàng nhóm
                for (int col = 2; col <= 9; col++) {
                    Cell cell = groupRow.createCell(col);
                    cell.setCellStyle(emptyRowStyle);
                }

                for (Map.Entry<String, Map<String, Map<String, Integer>>> categoryEntry : categories.entrySet()) {
                    String category = categoryEntry.getKey();
                    Map<String, Map<String, Integer>> cardTypes = categoryEntry.getValue();

                    //  FIX: KIỂM TRA XEM CÓ CẦN HIỂN THỊ HÀNG CATEGORY KHÔNG
                    boolean skipCategoryRow = category == null || category.trim().isEmpty();

                    int categoryTotalMB = 0;
                    int categoryTotalMK = 0;

                    // Tính tổng cho danh mục
                    for (Map.Entry<String, Map<String, Integer>> cardEntry : cardTypes.entrySet()) {
                        Map<String, Integer> quantities = cardEntry.getValue();
                        categoryTotalMB += quantities.getOrDefault("in ho", 0);
                        categoryTotalMK += quantities.getOrDefault("in outsource", 0);
                    }

                    // Cộng vào tổng toàn bộ
                    totalMB += categoryTotalMB;
                    totalMK += categoryTotalMK;

                    //  CHỈ TẠO HÀNG CATEGORY NẾU KHÔNG SKIP
                    if (!skipCategoryRow) {
                        // Thêm hàng danh mục chính với tổng
                        Row categoryRow = cloneRow(sheet, templateRow, currentRow++);

                        // Tên danh mục - căn trái
                        Cell catCell = categoryRow.createCell(1);
                        catCell.setCellValue(category);
                        catCell.setCellStyle(categoryTextStyle);

                        // Điền tổng vào ô bên cạnh danh mục - căn phải
                        Cell mbCell = categoryRow.createCell(2);
                        mbCell.setCellValue(categoryTotalMB == 0 ? "" : String.valueOf(categoryTotalMB));
                        mbCell.setCellStyle(categoryNumberStyle);

                        Cell mkCell = categoryRow.createCell(3);
                        mkCell.setCellValue(categoryTotalMK == 0 ? "" : String.valueOf(categoryTotalMK));
                        mkCell.setCellStyle(categoryNumberStyle);

                        // Apply border cho các cell còn lại
                        for (int col = 0; col <= 9; col++) {
                            if (col != 1 && col != 2 && col != 3) {
                                Cell cell = categoryRow.createCell(col);
                                cell.setCellStyle(emptyRowStyle);
                            }
                        }
                    }

                    // Thêm các loại thẻ
                    for (Map.Entry<String, Map<String, Integer>> cardEntry : cardTypes.entrySet()) {
                        String cardType = cardEntry.getKey();
                        Map<String, Integer> quantities = cardEntry.getValue();

                        Row row = cloneRow(sheet, templateRow, currentRow++);

                        // Tên loại thẻ - căn trái
                        Cell typeCell = row.createCell(1);
                        typeCell.setCellValue(cardType);
                        typeCell.setCellStyle(cardTypeTextStyle);

                        // Cột C (MB) - căn phải
                        int inHoQuantity = quantities.getOrDefault("in ho", 0);
                        Cell mbDataCell = row.createCell(2);
                        mbDataCell.setCellValue(inHoQuantity == 0 ? "" : String.valueOf(inHoQuantity));
                        mbDataCell.setCellStyle(cardTypeNumberStyle);

                        // Cột D (MK) - căn phải
                        int outsourceQuantity = quantities.getOrDefault("in outsource", 0);
                        Cell mkDataCell = row.createCell(3);
                        mkDataCell.setCellValue(outsourceQuantity == 0 ? "" : String.valueOf(outsourceQuantity));
                        mkDataCell.setCellStyle(cardTypeNumberStyle);

                        // Apply border cho các cell còn lại
                        for (int col = 0; col <= 9; col++) {
                            if (col != 1 && col != 2 && col != 3) {
                                Cell cell = row.createCell(col);
                                cell.setCellStyle(emptyRowStyle);
                            }
                        }
                    }
                }

                // Thêm khoảng cách giữa các nhóm lớn
                Row emptyRow = cloneRow(sheet, templateRow, currentRow++);
                for (int col = 0; col <= 9; col++) {
                    Cell cell = emptyRow.createCell(col);
                    cell.setCellStyle(emptyRowStyle);
                }
            }

            // Tìm và cập nhật hàng "TỔNG"
            boolean totalRowFound = false;
            Row totalRow = null;
            for (int i = currentRow; i <= sheet.getLastRowNum(); i++) {
                totalRow = sheet.getRow(i);
                if (totalRow != null) {
                    Cell cell = totalRow.getCell(1, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    if (cell.getCellType() == CellType.STRING && "TỔNG".equals(cell.getStringCellValue().trim())) {
                        totalRowFound = true;
                        break;
                    }
                }
            }

            if (!totalRowFound) {
                throw new ApplicationException("Không tìm thấy hàng TỔNG trong template");
            }

            // Cập nhật tổng
            totalRow.createCell(2).setCellValue(totalMB); // Cột C
            totalRow.getCell(2).setCellStyle(categoryNumberStyle);
            totalRow.createCell(3).setCellValue(totalMK); // Cột D
            totalRow.getCell(3).setCellStyle(categoryNumberStyle);
            /// Fill thông tin trình ký
            var indexRowChuKy1 = totalRow.getRowNum() + 7;
            var indexRowChuKy2 = totalRow.getRowNum() + 14;

            //  Style base chữ ký
            CellStyle signBaseStyle = workbook.createCellStyle();
            Font signFont = workbook.createFont();
            signFont.setFontName("Times New Roman");
            signFont.setFontHeightInPoints((short) 11);
            signFont.setBold(false);
            signBaseStyle.setFont(signFont);
            signBaseStyle.setAlignment(HorizontalAlignment.CENTER);
            signBaseStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            //  Row chữ ký 
            Row rowChuKy1 = sheet.getRow(indexRowChuKy1);
            if (rowChuKy1 == null) {
                rowChuKy1 = sheet.createRow(indexRowChuKy1);
            }

            //  Row phía trên chữ ký (để clear borderBottom) 
            Row rowTruocChuKy = sheet.getRow(indexRowChuKy1 - 1);

            //  Duyệt A–J: vừa clear row trên, vừa set style row chữ ký 
            for (int col = 0; col <= 9; col++) {

                // 1. CLEAR borderBottom của row phía trên
                if (rowTruocChuKy != null) {
                    Cell cellTruoc = rowTruocChuKy.getCell(col);
                    if (cellTruoc != null) {
                        CellStyle clearStyle = workbook.createCellStyle();
                        clearStyle.cloneStyleFrom(cellTruoc.getCellStyle());
                        clearStyle.setBorderBottom(BorderStyle.NONE);
                        cellTruoc.setCellStyle(clearStyle);
                    }
                }

                //  2. Tạo cell chữ ký 
                Cell cell = rowChuKy1.getCell(col);
                if (cell == null) {
                    cell = rowChuKy1.createCell(col);
                }

                CellStyle style = workbook.createCellStyle();
                style.cloneStyleFrom(signBaseStyle);

                // clear toàn bộ border trước
                style.setBorderTop(BorderStyle.NONE);
                style.setBorderBottom(BorderStyle.NONE);
                style.setBorderLeft(BorderStyle.NONE);
                style.setBorderRight(BorderStyle.NONE);

                // chỉ viền ngoài + viền dưới
                if (col == 0) {
                    style.setBorderLeft(BorderStyle.THIN);
                }
                if (col == 9) {
                    style.setBorderRight(BorderStyle.THIN);
                }
                style.setBorderBottom(BorderStyle.THIN);

                cell.setCellStyle(style);
            }

            //  Fill tên người ký 

            // Đề nghị xuất phôi
            rowChuKy1.getCell(0).setCellValue(
                    Strings.isNotBlank(transferOrder.getRequestForIssuanceUser())
                            ? transferOrder.getRequestForIssuanceUser()
                            : ""
            );

            // Kiểm soát
            rowChuKy1.getCell(2).setCellValue(
                    Strings.isNotBlank(transferOrder.getControlledByUser())
                            ? transferOrder.getControlledByUser()
                            : ""
            );

            // TP/PP VH&HTKH
            rowChuKy1.getCell(4).setCellValue(
                    Strings.isNotBlank(transferOrder.getDeptManagerOperationsSupportUser())
                            ? transferOrder.getDeptManagerOperationsSupportUser()
                            : ""
            );

            // Bên xuất phôi
            rowChuKy1.getCell(6).setCellValue(
                    Strings.isNotBlank(transferOrder.getIssuingPartyUser())
                            ? transferOrder.getIssuingPartyUser()
                            : ""
            );

            // Bên nhận phôi, bàn giao thẻ
            rowChuKy1.getCell(7).setCellValue(
                    Strings.isNotBlank(transferOrder.getReceivingPartyUser())
                            ? transferOrder.getReceivingPartyUser()
                            : ""
            );

            // TP Nền tảng & Merchant
            rowChuKy1.getCell(9).setCellValue(
                    Strings.isNotBlank(transferOrder.getPlatformMerchantManagerUser())
                            ? transferOrder.getPlatformMerchantManagerUser()
                            : ""
            );


            //  ROW BAN LÃNH ĐẠO 
            Row rowChuKy2 = sheet.getRow(indexRowChuKy2);
            if (rowChuKy2 == null) {
                rowChuKy2 = sheet.createRow(indexRowChuKy2);
            }

            //  Row phía trên
            Row rowTruocChuKy2 = sheet.getRow(indexRowChuKy2 - 1);

            //  Duyệt A–J 
            for (int col = 0; col <= 9; col++) {

                //  1. Clear borderBottom row phía trên
                if (rowTruocChuKy2 != null) {
                    Cell cellTruoc = rowTruocChuKy2.getCell(col);
                    if (cellTruoc != null) {
                        CellStyle clearStyle = workbook.createCellStyle();
                        clearStyle.cloneStyleFrom(cellTruoc.getCellStyle());
                        clearStyle.setBorderBottom(BorderStyle.NONE);
                        cellTruoc.setCellStyle(clearStyle);
                    }
                }

                //  2. Cell row ban lãnh đạo 
                Cell cell = rowChuKy2.getCell(col);
                if (cell == null) {
                    cell = rowChuKy2.createCell(col);
                }

                CellStyle style = workbook.createCellStyle();
                style.cloneStyleFrom(signBaseStyle); // CHỈ font + align

                // clear toàn bộ border
                style.setBorderTop(BorderStyle.NONE);
                style.setBorderBottom(BorderStyle.NONE);
                style.setBorderLeft(BorderStyle.NONE);
                style.setBorderRight(BorderStyle.NONE);

                // viền ngoài
                if (col == 0) {
                    style.setBorderLeft(BorderStyle.THIN);
                }
                if (col == 9) {
                    style.setBorderRight(BorderStyle.THIN);
                }

               
//                style.setBorderTop(BorderStyle.THIN);
                style.setBorderBottom(BorderStyle.THIN);

                cell.setCellStyle(style);
            }

            //  BAN LÃNH ĐẠO TTDVNH SỐ & THẺ 
            rowChuKy2.getCell(0).setCellValue(
                    Strings.isNotBlank(transferOrder.getExecutiveBoardDigitalOpsCardCenterUser())
                            ? transferOrder.getExecutiveBoardDigitalOpsCardCenterUser()
                            : ""
            );
            // Lưu workbook ra mảng byte
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            byte[] excelBytes = outputStream.toByteArray();
            //huydq - SSV - 21/05 - begin
            byte[] pdfBytes;
            try (ByteArrayInputStream excelInputStream = new ByteArrayInputStream(excelBytes)) {
                pdfBytes = xlsx2PdfService.convert(excelInputStream);
            }
            // Lưu file
            String fileNamePdf = "Đề nghị xuất phôi " + transferOrder.getCode() + ".pdf";
            saveFilePdf(fileNamePdf, GlobalConstant.CONNTENT_TYPE_PDF, pdfBytes, transferOrderId, transferOrder.getCode());
            log.info("Hoàn thành xuất phôi thẻ ra PDF cho transferOrderId: {}", transferOrderId);

            // Lưu file
            String fileName = "Đề nghị xuất phôi " + transferOrder.getCode() + ".xlsx";
            saveFile(fileName, GlobalConstant.CONNTENT_TYPE_XLSX, excelBytes, transferOrderId, transferOrder.getCode());

            log.info("Hoàn thành xuất phôi thẻ ra Excel cho transferOrderId: {}", transferOrderId);
            return pdfBytes;

        } catch (Exception e) {
            log.error("Lỗi khi xuất phôi thẻ ra Excel: ", e);
            throw new ApplicationException("Lỗi khi xuất dữ liệu: " + e.getMessage());
        }
    }
    //huydq_16_09_25_end
    // Hàm thay thế placeholder
    private void replacePlaceholder(Sheet sheet, int rowIndex, int colIndex, String placeholder, String value) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) row = sheet.createRow(rowIndex);
        Cell cell = row.getCell(colIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
        String cellValue = cell.getStringCellValue();
        if (cellValue.contains(placeholder)) {
            cell.setCellValue(cellValue.replace(placeholder, value));
        }
    }

    // Hàm kiểm tra location hợp lệ
    private boolean isValidLocation(String location) {
        return "in ho".equals(location) || "in outsource".equals(location);
    }

    // Hàm clone hàng với viền và căn giữa
    private Row cloneRowWithBorder(Sheet sheet, Row sourceRow, int targetRowIndex, CellStyle borderStyle) {
        // Dịch chuyển các hàng phía dưới xuống
        sheet.shiftRows(targetRowIndex, sheet.getLastRowNum(), 1);

        // Tạo hàng mới tại targetRowIndex
        Row newRow = sheet.createRow(targetRowIndex);
        newRow.setHeight(sourceRow.getHeight());

        // Sao chép định dạng và giá trị từ hàng mẫu, áp dụng viền và căn giữa
        for (int i = 0; i <= 9; i++) {
            Cell sourceCell = sourceRow.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            Cell newCell = newRow.createCell(i);
            CellStyle newStyle = sheet.getWorkbook().createCellStyle();
            newStyle.cloneStyleFrom(sourceCell.getCellStyle());
            newStyle.cloneStyleFrom(borderStyle); // Áp dụng viền và căn giữa
            newCell.setCellStyle(newStyle);
        }

        return newRow;
    }
    //huydq - SSV - 12/05 - bug mantis 0004409 - end
    private void validateExcelTemplate(MultipartFile file, List<String> expectedHeaders, String sheetName) throws IOException {
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = sheetName != null ? workbook.getSheet(sheetName) : workbook.getSheetAt(0);
            if (sheet == null) {
                throw new ApplicationException("Không tìm thấy sheet '" + sheetName + "' trong file.");
            }

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new ApplicationException("File import không có tiêu đề cột.");
            }

            // Kiểm tra số lượng cột
            if (headerRow.getPhysicalNumberOfCells() != expectedHeaders.size()) {
                throw new ApplicationException("File import không đúng định dạng: Số lượng cột không hợp lệ.");
            }

            // Kiểm tra nội dung tiêu đề cột
            for (int i = 0; i < expectedHeaders.size(); i++) {
                Cell cell = headerRow.getCell(i);
                if (cell == null || !expectedHeaders.get(i).equalsIgnoreCase(cell.getStringCellValue().trim())) {
                    throw new ApplicationException("File import không đúng định dạng: Tiêu đề cột không khớp với mẫu.");
                }
            }
        }
    }
    public void validateExcelData(ImportResult<NormalCardImportDTO> importResult, Map<Integer, List<String>> rowErrorsMap) {
        Map<Integer, List<String>> readErrors = importResult.getRowErrors();
        if (readErrors != null && !readErrors.isEmpty()) {
            rowErrorsMap.putAll(readErrors);
        }

        List<NormalCardImportDTO> dataList = importResult.getResults();
        if (dataList == null || dataList.isEmpty()) {
            rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("File không chứa dữ liệu hợp lệ. Vui lòng kiểm tra lại.");
            return;
        }

        for (NormalCardImportDTO dto : dataList) {
            int rowIndex = dto.getIndex();
            List<String> validationErrors = new ArrayList<>();
            validateNormalCard(dto, rowIndex, validationErrors);
            validateMaxLengthNormalCardImport(dto, rowIndex, validationErrors);
            if (!validationErrors.isEmpty()) {
                rowErrorsMap.computeIfAbsent(rowIndex, k -> new ArrayList<>()).addAll(validationErrors);
            }
        }

    }
    public void validateExcelDataHi(ImportResult<HiCardImportDTO> importResult, Map<Integer, List<String>> rowErrorsMap) {
        Map<Integer, List<String>> readErrors = importResult.getRowErrors();
        if (readErrors != null && !readErrors.isEmpty()) {
            rowErrorsMap.putAll(readErrors);
        }

        List<HiCardImportDTO> dataList = importResult.getResults();
        if (dataList == null || dataList.isEmpty()) {
            rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("File không chứa dữ liệu hợp lệ. Vui lòng kiểm tra lại.");
            return;
        }

        // Validate từng DTO
        for (HiCardImportDTO dto : dataList) {
            int rowIndex = dto.getIndex();
            List<String> validationErrors = new ArrayList<>();
            validateHiCard(dto, rowIndex, validationErrors);
            if (!validationErrors.isEmpty()) {
                rowErrorsMap.computeIfAbsent(rowIndex, k -> new ArrayList<>()).addAll(validationErrors);
            }
        }

    }
    private void validateHiCard(HiCardImportDTO dto, int rowIndex, List<String> errors) {
        if (StringUtils.isEmpty(dto.getBlankType())) {
            errors.add(String.format("Dòng %d: Loại phôi thẻ không được để trống", rowIndex));
        }

        TransferCommodityTypeCategory category = findCommodityTypeByNameCardPortal(dto.getBlankType());
        if (category == null) {
            errors.add(String.format("Dòng %d: Không tìm thấy danh mục hàng hóa với NameCardPortal='%s'", rowIndex, dto.getBlankType()));
        }

        if (StringUtils.isEmpty(dto.getCardId())) {
            errors.add(String.format("Dòng %d: ID thẻ không được để trống", rowIndex));
        } else {
            try {
                long cardId = Long.parseLong(dto.getCardId());
                if (cardId <= 0) {
                    errors.add(String.format("Dòng %d: ID thẻ phải là số nguyên dương", rowIndex));
                }
            } catch (NumberFormatException e) {
                errors.add(String.format("Dòng %d: ID thẻ phải là số nguyên dương", rowIndex));
            }
        }

        if (StringUtils.isEmpty(dto.getPrintLocation())) {
            errors.add(String.format("Dòng %d: Nơi in không được để trống", rowIndex));
            dto.setPrintLocation("In HO");
        }

        if (StringUtils.isEmpty(dto.getCodeReceivingUnits())) {
            errors.add(String.format("Dòng %d: CNYC không được để trống", rowIndex));
        }
    }
    private void validateNormalCard(NormalCardImportDTO dto, int rowIndex, List<String> validationErrors) {
        if (StringUtils.isEmpty(dto.getProductType())) {
            validationErrors.add("Loại sản phẩm không được để trống");
        }
        if (StringUtils.isEmpty(dto.getCardRank())) {
            validationErrors.add("Hạng thẻ không được để trống");
        }
        if (StringUtils.isEmpty(dto.getCardId())) {
            validationErrors.add("ID thẻ không được để trống");
        } else {
            try {
                long cardId = Long.parseLong(dto.getCardId());
                if (cardId <= 0) {
                    validationErrors.add("ID thẻ phải là số nguyên dương");
                }
            } catch (NumberFormatException e) {
                validationErrors.add("ID thẻ phải là số nguyên dương");
            }
        }
        if (StringUtils.isEmpty(dto.getCardBlank())) {
            validationErrors.add("Phôi thẻ không được để trống");
        }
    }

    public void validateExcelDataSMB(ImportResult<SmbCardImportDTO> importResult, Map<Integer, List<String>> rowErrorsMap) {
        Map<Integer, List<String>> readErrors = importResult.getRowErrors();
        if (readErrors != null && !readErrors.isEmpty()) {
            readErrors.forEach((index, errors) -> {
                List<String> existing = rowErrorsMap.computeIfAbsent(index, k -> new ArrayList<>());
                for (String error : errors) {
                    if (!existing.contains(error)) {
                        existing.add(error);
                    }
                }
            });
        }

        List<SmbCardImportDTO> dataList = importResult.getResults();
        if (dataList == null || dataList.isEmpty()) {
            rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("File không chứa dữ liệu hợp lệ. Vui lòng kiểm tra lại.");
            return;
        }

        for (SmbCardImportDTO dto : dataList) {
            int rowIndex = dto.getIndex();
            List<String> validationErrors = new ArrayList<>();
            validateSmbCard(dto, rowIndex, validationErrors);
            if (!validationErrors.isEmpty()) {
                List<String> existing = rowErrorsMap.computeIfAbsent(rowIndex, k -> new ArrayList<>());
                for (String error : validationErrors) {
                    if (!existing.contains(error)) {
                        existing.add(error);
                    }
                }
            }
        }

    }

    private void validateSmbCard(SmbCardImportDTO dto, int rowIndex, List<String> errors) {
        if (StringUtils.isEmpty(dto.getName())) {
            errors.add(String.format("Dòng %d: Tên hàng hóa không được để trống", rowIndex));
        }
        if (dto.getQuantityOrder() == null) {
            errors.add(String.format("Dòng %d: Số lượng không được để trống", rowIndex));
        } else if (dto.getQuantityOrder() <= 0) {
            errors.add(String.format("Dòng %d: Số lượng phải là số nguyên dương", rowIndex));
        }
        TransferCommodityTypeCategoryDTO category = findCommodityTypeByNameSMB(dto.getName());
        if (category == null) {
            errors.add(String.format("Dòng %d: Không tìm thấy danh mục hàng hóa với Tên '%s'", rowIndex, dto.getName()));
        }
    }
    private static final List<String> NORMAL_CARD_HEADERS = Arrays.asList(
            "STT", "Tên KH", "ID Mức P", "Mã KH", "Tên dập nổi", "Số thẻ",
            "Loại sản phẩm", "Hạng thẻ", "Hạn mức", "Hình thức phát hành", "Phí phát hành",
            "Phí thường niên", "Tên CNPH", "Tên CNYC", "Ngày phát hành", "Ngày mã hóa",
            "ID thẻ", "Địa chỉ nhận Thẻ", "Status", "Kênh phát hành", "Chương trình kinh doanh",
            "Trạng thái hồ sơ", "Loại thẻ", "MHV Thẻ liên kết", "NHL Thẻ liên kết",
            "CASE ID", "Phôi thẻ", "Giá bán thẻ gốc", "Giá bán thẻ mới", "Serial thẻ",
            "Loại chất liệu", "Nơi in"
    );


    private static final List<String> HI_CARD_HEADERS_1 = Arrays.asList(
            "ID Thẻ", "Loại Phôi Thẻ", "Hạng Thẻ", "Trạng Thái Cũ", "Trạng Thái Mới",
            "CN Hiện Tại", "CNYC", "Ngày Tạo", "Lý Do", "Trạng Thái Xử Lý", "Mô Tả", "Người Thực Hiện", "Nơi in"
    );

    private static final List<String> HI_CARD_HEADERS_2 = Arrays.asList(
            "ID Thẻ", "Mã Đơn Hàng", "Kênh Bán", "Loại Phôi Thẻ", "Trạng Thái Mới",
            "Ngày Tạo", "Lý Do", "Trạng Thái Xử Lý", "Mô Tả", "Người Thực Hiện", "CNYC", "Nơi in"
    );

    private static final List<String> SMB_CARD_HEADERS = Arrays.asList(
            "STT", "Tên Sản Phẩm", "Số Lượng"
    );
    @Override
    public List<TransferBaseDTO> findAllTransferBaseByCommonType( String commonType){
        return transferCommonRepository.findAllTransferBaseByCommonType(commonType);
    }
    @Override
    public List<String> findAllPrintLocation(String commodityCode) {
        List<String> results = printMaterialCommodityConfigDetailRepository.findAllPrintLocation(commodityCode);
        if (results.isEmpty()) {
            return Arrays.asList("In HO", "In OUTSOURCE", "In Smartbank");
        }
        return results;
    }
    //CR_044 bg
    @Override
    @Transactional
    public byte[] exportCardDetail(Integer transferOrderId, Boolean isView) throws IOException {
        log.info("Bắt đầu xuất phôi thẻ ra Excel cho transferOrderId: {}", transferOrderId);

        // Kiểm tra tồn tại của đơn điều chuyển
        TransferTransferOrder transferOrder = transferOrderRequestRepository.findByTransferOrderIdAndDeleted(transferOrderId, 0)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy đơn điều chuyển với ID: " + transferOrderId));
        byte[] fileExcel = new byte[0];
        if(transferOrder.getTransferCardType().equals("CM008.001"))
        {
            return exportNormalCardDetail(transferOrderId);
        }
        if(transferOrder.getTransferCardType().equals("CM008.002")){
            return  exportHiCardDetail(transferOrderId);

        }
        if(transferOrder.getTransferCardType().equals("CM008.004")){
            return exportSmbCardDetail(transferOrderId, isView);
        }
        return fileExcel;
    }
    @Override
    @Transactional
    public byte[] exportCardTest(Integer transferOrderId) throws IOException {
        log.info("Bắt đầu xuất phôi thẻ ra Excel cho transferOrderId: {}", transferOrderId);
        return exportTest(transferOrderId);
    }

    @Override
    public void exportLogCardImportExcelTransferOrder(String code,
                                                      HttpServletResponse response) {

        Resource resourceTheThuong =
                new ClassPathResource("template/import/import_the_thuong_dieu_chuyen.xlsx");

        try (InputStream inputStream = resourceTheThuong.getInputStream()) {

            // =======================
            // 1️⃣ LOAD TEMPLATE BẰNG XSSF
            // =======================
            XSSFWorkbook xssfWorkbook = new XSSFWorkbook(inputStream);
            Sheet sheet = xssfWorkbook.getSheetAt(0);

            // ⚠️ HEADER LÀ ROW THẬT → DATA BẮT ĐẦU TỪ ROW 1
            int rowIndex = 1;

            String sql = """
                        SELECT id                as id
                              ,customerName      as customerName
                              ,docId             as docId
                              ,customerCode      as customerCode
                              ,embossedName      as embossedName
                              ,cardNumber        as cardNumber
                              ,productType       as productType
                              ,cardRank          as cardRank
                              ,limitAmount       as limitAmount
                              ,issuanceMethod    as issuanceMethod
                              ,issuanceFee       as issuanceFee
                              ,annualFee         as annualFee
                              ,issuingBranchCode as issuingBranchCode
                              ,receivingBranchCode as receivingBranchCode
                              ,issuanceDate      as issuanceDate
                              ,encryptionDate    as encryptionDate
                              ,cardId            as cardId
                              ,cardDeliveryAddress as cardDeliveryAddress
                              ,status            as status
                              ,issuanceChannel   as issuanceChannel
                              ,businessProgram   as businessProgram
                              ,profileStatus     as profileStatus
                              ,cardType          as cardType
                              ,linkedCardMHV     as linkedCardMHV
                              ,linkedCardNHL     as linkedCardNHL
                              ,caseId            as caseId
                              ,cardBlank         as cardBlank
                              ,originalCardPrice as originalCardPrice
                              ,newCardPrice      as newCardPrice
                              ,serialNumber      as serialNumber
                              ,blankType         as blankType
                              ,printLocation     as printLocation
                              ,rowNum			 as rowNum
                              ,logError			 as logError
                          FROM card.CardImportExcelTransferOrder
                         WHERE code = ?
                    """;


            // =======================
            // 2️⃣ STREAM DB → FILL XSSF
            // =======================
            AtomicInteger rowIndexHolder = new AtomicInteger(rowIndex);

            nativeQueryRepository.streamDataCardImportExcelTransferOrder(
                    sql, code, rs -> {

                        Row row = sheet.createRow(rowIndexHolder.getAndIncrement());
                        setString(row, 0, rs, "rowNum");
                        setString(row, 1, rs, "customerName");
                        setString(row, 2, rs, "docId");
                        setString(row, 3, rs, "customerCode");
                        setString(row, 4, rs, "embossedName");
                        setString(row, 5, rs, "cardNumber");
                        setString(row, 6, rs, "productType");
                        setString(row, 7, rs, "cardRank");

                        setDouble(row, 8, rs, "limitAmount");

                        setString(row, 9, rs, "issuanceMethod");
                        setString(row, 10, rs, "issuanceFee");
                        setString(row, 11, rs, "annualFee");
                        setString(row, 12, rs, "issuingBranchCode");
                        setString(row, 13, rs, "receivingBranchCode");

                        setString(row, 14, rs, "issuanceDate");
                        setString(row, 15, rs, "encryptionDate");

                        setString(row, 16, rs, "cardId");
                        setString(row, 17, rs, "cardDeliveryAddress");
                        setString(row, 18, rs, "status");
                        setString(row, 19, rs, "issuanceChannel");
                        setString(row, 20, rs, "businessProgram");
                        setString(row, 21, rs, "profileStatus");
                        setString(row, 22, rs, "cardType");
                        setString(row, 23, rs, "linkedCardMHV");
                        setString(row, 24, rs, "linkedCardNHL");
                        setString(row, 25, rs, "caseId");
                        setString(row, 26, rs, "cardBlank");

                        setDouble(row, 27, rs, "originalCardPrice");
                        setDouble(row, 28, rs, "newCardPrice");

                        setString(row, 29, rs, "serialNumber");
                        setString(row, 30, rs, "blankType");
                        setString(row, 31, rs, "printLocation");
                        setString(row, 32, rs, "logError");
                    });

            // =======================
            // 3️⃣ WRAP SANG SXSSF ĐỂ STREAM OUTPUT
            // =======================
            SXSSFWorkbook sxssfWorkbook = new SXSSFWorkbook(xssfWorkbook, 100);

            sxssfWorkbook.write(response.getOutputStream());
            sxssfWorkbook.dispose(); // ⚠️ BẮT BUỘC

        } catch (Exception e) {
            throw new RuntimeException("Export excel failed", e);
        }
    }

    private byte[] exportTest(Integer transferOrderId) throws IOException {
        ClassPathResource resource = new ClassPathResource("template/export/test.docx");

        try (InputStream inputStream = resource.getInputStream();
             XWPFDocument document = new XWPFDocument(inputStream)) {

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.write(out);
            byte[] wordContent = out.toByteArray();
            byte[] pdfBytes;
            try (ByteArrayInputStream wordInputStream = new ByteArrayInputStream(wordContent)) {
                pdfBytes = docx2PdfService.convertToPdf(wordInputStream);
            } catch (Exception e) {
                throw new ApplicationException(e.getMessage());
            }
            return pdfBytes;
        }
    }
    private String formatBigDecimal(BigDecimal number) {
        if (number == null) return "0";
        DecimalFormat df = number.stripTrailingZeros().scale() <= 0
                ? new DecimalFormat("#,###")
                : new DecimalFormat("#,##0.00");
        return df.format(number);
    }
    private byte[] exportNormalCardDetail(Integer transferOrderId) throws IOException {
        log.info("Bắt đầu xuất phôi thẻ ra Excel cho transferOrderId: {}", transferOrderId);
        List<NormalCardImportDTO> normalCardImportDTOList = transferInfoRepository
                .findNormalDetailsByTransferOrderIdForExcel(transferOrderId);
        if (normalCardImportDTOList.isEmpty()) {
            throw new ApplicationException("Không có dữ liệu hàng hóa");
        }

        // Đọc file template Excel
        ClassPathResource resource = new ClassPathResource("template/export/Chi_Tiet_De_Nghi.xlsx");
        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            // Lấy sheet đầu tiên
            Sheet sheet = workbook.getSheetAt(0);
            // Tạo một CellStyle chung có border cho tất cả ô
            CellStyle borderedCellStyle = workbook.createCellStyle();
            borderedCellStyle.setBorderTop(BorderStyle.THIN);
            borderedCellStyle.setBorderBottom(BorderStyle.THIN);
            borderedCellStyle.setBorderLeft(BorderStyle.THIN);
            borderedCellStyle.setBorderRight(BorderStyle.THIN);

            // Tạo style căn phải + border cho các ô số
            CellStyle rightAlignStyle = workbook.createCellStyle();
            rightAlignStyle.cloneStyleFrom(borderedCellStyle);
            rightAlignStyle.setAlignment(HorizontalAlignment.RIGHT);
            // Điền header ở hàng đầu tiên
            Row headerRow = sheet.createRow(0);
            List<String> headers = ExcelHeaderConstants.NormalCardHeader.getHeaders();
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i, CellType.STRING);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(borderedCellStyle);

            }

            // Điền dữ liệu chi tiết vào các hàng tiếp theo
            int rowNum = 1;
            for (NormalCardImportDTO dto : normalCardImportDTOList) {
                Row row = sheet.createRow(rowNum++);
                int col = 0;

                // STT
                Cell cell0 = row.createCell(col++, CellType.NUMERIC);
                cell0.setCellValue(rowNum - 1);
                cell0.setCellStyle(borderedCellStyle);

                // CustomerName
                Cell cell1 = row.createCell(col++, CellType.STRING);
                cell1.setCellValue(dto.getCustomerName() != null ? dto.getCustomerName() : "");
                cell1.setCellStyle(borderedCellStyle);

                // DocId
                Cell cell2 = row.createCell(col++, CellType.STRING);
                cell2.setCellValue(dto.getDocId() != null ? dto.getDocId() : "");
                cell2.setCellStyle(borderedCellStyle);

                // CustomerCode
                Cell cell3 = row.createCell(col++, CellType.STRING);
                cell3.setCellValue(dto.getCustomerCode() != null ? dto.getCustomerCode() : "");
                cell3.setCellStyle(borderedCellStyle);

                // EmbossedName
                Cell cell4 = row.createCell(col++, CellType.STRING);
                cell4.setCellValue(dto.getEmbossedName() != null ? dto.getEmbossedName() : "");
                cell4.setCellStyle(borderedCellStyle);

                // CardNumber
                Cell cell5 = row.createCell(col++, CellType.STRING);
                cell5.setCellValue(dto.getCardNumber() != null ? dto.getCardNumber() : "");
                cell5.setCellStyle(borderedCellStyle);

                // ProductType
                Cell cell6 = row.createCell(col++, CellType.STRING);
                cell6.setCellValue(dto.getProductType() != null ? dto.getProductType() : "");
                cell6.setCellStyle(borderedCellStyle);

                // CardRank
                Cell cell7 = row.createCell(col++, CellType.STRING);
                cell7.setCellValue(dto.getCardRank() != null ? dto.getCardRank() : "");
                cell7.setCellStyle(borderedCellStyle);

                // LimitAmount
                Cell cell8 = row.createCell(col++, CellType.STRING);
                cell8.setCellValue(dto.getLimitAmount() != null ? formatBigDecimal(dto.getLimitAmount()): "");
                cell8.setCellStyle(rightAlignStyle);

                // IssuanceMethod
                Cell cell9 = row.createCell(col++, CellType.STRING);
                cell9.setCellValue(dto.getIssuanceMethod() != null ? dto.getIssuanceMethod() : "");
                cell9.setCellStyle(borderedCellStyle);

                // IssuanceFee
                Cell cell10 = row.createCell(col++, CellType.STRING);
                cell10.setCellValue(dto.getIssuanceFee() != null ? dto.getIssuanceFee() : "");
                cell10.setCellStyle(borderedCellStyle);

                // AnnualFee
                Cell cell11 = row.createCell(col++, CellType.STRING);
                cell11.setCellValue(dto.getAnnualFee() != null ? dto.getAnnualFee() : "");
                cell11.setCellStyle(borderedCellStyle);

                // IssuingBranch
                Cell cell12 = row.createCell(col++, CellType.STRING);
                cell12.setCellValue(dto.getIssuingBranchCode() != null ? dto.getIssuingBranchCode() : "");
                cell12.setCellStyle(borderedCellStyle);

                // ReceivingBranch
                Cell cell13 = row.createCell(col++, CellType.STRING);
                cell13.setCellValue(dto.getReceivingBranchCode() != null ? dto.getReceivingBranchCode() : "");
                cell13.setCellStyle(borderedCellStyle);

                // IssuanceDate
                Cell cell14 = row.createCell(col++, CellType.STRING);
                cell14.setCellValue(dto.getIssuanceDate() != null ? dto.getIssuanceDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
                cell14.setCellStyle(borderedCellStyle);

                // EncryptionDate
                Cell cell15 = row.createCell(col++, CellType.STRING);
                cell15.setCellValue(dto.getEncryptionDate() != null ? dto.getEncryptionDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
                cell15.setCellStyle(borderedCellStyle);

                // CardId
                Cell cell16 = row.createCell(col++, CellType.STRING);
                cell16.setCellValue(dto.getCardId() != null ? dto.getCardId() : "");
                cell16.setCellStyle(borderedCellStyle);

                // CardDeliveryAddress
                Cell cell17 = row.createCell(col++, CellType.STRING);
                cell17.setCellValue(dto.getCardDeliveryAddress() != null ? dto.getCardDeliveryAddress() : "");
                cell17.setCellStyle(borderedCellStyle);

                // Status
                Cell cell18 = row.createCell(col++, CellType.STRING);
                cell18.setCellValue(dto.getStatus() != null ? dto.getStatus() : "");
                cell18.setCellStyle(borderedCellStyle);

                // IssuanceChannel
                Cell cell19 = row.createCell(col++, CellType.STRING);
                cell19.setCellValue(dto.getIssuanceChannel() != null ? dto.getIssuanceChannel() : "");
                cell19.setCellStyle(borderedCellStyle);

                // BusinessProgram
                Cell cell20 = row.createCell(col++, CellType.STRING);
                cell20.setCellValue(dto.getBusinessProgram() != null ? dto.getBusinessProgram() : "");
                cell20.setCellStyle(borderedCellStyle);

                // ProfileStatus
                Cell cell21 = row.createCell(col++, CellType.STRING);
                cell21.setCellValue(dto.getProfileStatus() != null ? dto.getProfileStatus() : "");
                cell21.setCellStyle(borderedCellStyle);

                // CardType
                Cell cell22 = row.createCell(col++, CellType.STRING);
                cell22.setCellValue(dto.getCardType() != null ? dto.getCardType() : "");
                cell22.setCellStyle(borderedCellStyle);

                // LinkedCardMHV
                Cell cell23 = row.createCell(col++, CellType.STRING);
                cell23.setCellValue(dto.getLinkedCardMHV() != null ? dto.getLinkedCardMHV() : "");
                cell23.setCellStyle(borderedCellStyle);

                // LinkedCardNHL
                Cell cell24 = row.createCell(col++, CellType.STRING);
                cell24.setCellValue(dto.getLinkedCardNHL() != null ? dto.getLinkedCardNHL() : "");
                cell24.setCellStyle(borderedCellStyle);

                // CaseId
                Cell cell25 = row.createCell(col++, CellType.STRING);
                cell25.setCellValue(dto.getCaseId() != null ? dto.getCaseId() : "");
                cell25.setCellStyle(borderedCellStyle);

                // CardBlank
                Cell cell26 = row.createCell(col++, CellType.STRING);
                cell26.setCellValue(dto.getCardBlank() != null ? dto.getCardBlank() : "");
                cell26.setCellStyle(borderedCellStyle);

                // OriginalCardPrice
                Cell cell27 = row.createCell(col++, CellType.STRING);
                cell27.setCellValue(dto.getOriginalCardPrice() != null ? formatBigDecimal(dto.getOriginalCardPrice()) : "");
                cell27.setCellStyle(rightAlignStyle);

                // NewCardPrice
                Cell cell28 = row.createCell(col++, CellType.STRING);
                cell28.setCellValue(dto.getNewCardPrice() != null ? formatBigDecimal(dto.getNewCardPrice()) : "");
                cell28.setCellStyle(rightAlignStyle);

                // SerialNumber
                Cell cell29 = row.createCell(col++, CellType.STRING);
                cell29.setCellValue(dto.getSerialNumber() != null ? dto.getSerialNumber() : "");
                cell29.setCellStyle(borderedCellStyle);

                // PrintLocation
                Cell cell30 = row.createCell(col++, CellType.STRING);
                cell30.setCellValue(dto.getPrintLocation() != null ? dto.getPrintLocation() : "");
                cell30.setCellStyle(borderedCellStyle);

                // BlankType
                Cell cell31 = row.createCell(col++, CellType.STRING);
                cell31.setCellValue(dto.getBlankType() != null ? dto.getBlankType() : "");
                cell31.setCellStyle(borderedCellStyle);

                // NameCardPortal
                Cell cell32 = row.createCell(col++, CellType.STRING);
                cell32.setCellValue(dto.getNameCardPortal() != null ? dto.getNameCardPortal() : "");
                cell32.setCellStyle(borderedCellStyle);
            }

            // Tự động điều chỉnh độ rộng cột
            for (int i = 0; i < headers.size(); i++) {
                sheet.setColumnWidth(i, 35 * 256);
            }

            // Ghi workbook vào ByteArrayOutputStream để trả về mảng byte
            try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                workbook.write(out);
                log.info("Ghi dữ liệu thành công cho transferOrderId: {}", transferOrderId);
                return out.toByteArray();
            }

        } catch (Exception e) {
            log.error("Lỗi khi xuất chi tiết thẻ thường ra Excel: ", e);
            throw new ApplicationException("Lỗi khi xuất dữ liệu: " + e.getMessage());
        }
    }
    private byte[] exportHiCardDetail(Integer transferOrderId) throws IOException {
        log.info("Bắt đầu xuất phôi thẻ ra Excel cho transferOrderId: {}", transferOrderId);
        // Lấy danh sách HiCardImportDTO
        List<HiCardImportDTO> hiCardImportDTOList = transferInfoRepository
                .findHiDetailsByTransferOrderIdForExcel(transferOrderId);
        if (hiCardImportDTOList.isEmpty()) {
            throw new ApplicationException("Không có dữ liệu hàng hóa");
        }

        // Đọc file template Excel
        ClassPathResource resource = new ClassPathResource("template/export/Chi_Tiet_De_Nghi.xlsx");
        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            // Lấy sheet đầu tiên
            Sheet sheet = workbook.getSheetAt(0);

            // Tạo kiểu cho border
            CellStyle borderStyle = workbook.createCellStyle();
            borderStyle.setBorderTop(BorderStyle.THIN);
            borderStyle.setBorderBottom(BorderStyle.THIN);
            borderStyle.setBorderLeft(BorderStyle.THIN);
            borderStyle.setBorderRight(BorderStyle.THIN);

            // Điền header ở hàng đầu tiên
            Row headerRow = sheet.createRow(0);
            List<String> headers = ExcelHeaderConstants.HiCardHeader.getHeaders();
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(borderStyle); // Áp dụng border cho header
            }

            // Điền dữ liệu chi tiết vào các hàng tiếp theo
            int rowNum = 1;
            for (HiCardImportDTO dto : hiCardImportDTOList) {
                Row row = sheet.createRow(rowNum++);

                // STT (numeric)
                Cell cell0 = row.createCell(0, CellType.NUMERIC);
                cell0.setCellValue(rowNum - 1);
                cell0.setCellStyle(borderStyle);

                // CardId (string)
                Cell cell1 = row.createCell(1, CellType.STRING);
                cell1.setCellValue(dto.getCardId() != null ? dto.getCardId() : "");
                cell1.setCellStyle(borderStyle);

                // OrderCode (string)
                Cell cell2 = row.createCell(2, CellType.STRING);
                cell2.setCellValue(dto.getOrderCode() != null ? dto.getOrderCode() : "");
                cell2.setCellStyle(borderStyle);

                // SalesChannel (string)
                Cell cell3 = row.createCell(3, CellType.STRING);
                cell3.setCellValue(dto.getSalesChannel() != null ? dto.getSalesChannel() : "");
                cell3.setCellStyle(borderStyle);

                // BlankType (string)
                Cell cell4 = row.createCell(4, CellType.STRING);
                cell4.setCellValue(dto.getBlankType() != null ? dto.getBlankType() : "");
                cell4.setCellStyle(borderStyle);

                // CardRank (string)
                Cell cell5 = row.createCell(5, CellType.STRING);
                cell5.setCellValue(dto.getCardRank() != null ? dto.getCardRank() : "");
                cell5.setCellStyle(borderStyle);

                // CurrentUnits (string to avoid number format issues)
                Cell cell6 = row.createCell(6, CellType.STRING);
                cell6.setCellValue(dto.getCurrentUnits() != null ? dto.getCurrentUnits() : "");
                cell6.setCellStyle(borderStyle);

                // ReceivingBranch (string)
                Cell cell7 = row.createCell(7, CellType.STRING);
                cell7.setCellValue(dto.getReceivingBranch() != null ? dto.getReceivingBranch() : "");
                cell7.setCellStyle(borderStyle);

                // OldStatus (string)
                Cell cell8 = row.createCell(8, CellType.STRING);
                cell8.setCellValue(dto.getOldStatus() != null ? dto.getOldStatus() : "");
                cell8.setCellStyle(borderStyle);

                // NewStatus (string)
                Cell cell9 = row.createCell(9, CellType.STRING);
                cell9.setCellValue(dto.getNewStatus() != null ? dto.getNewStatus() : "");
                cell9.setCellStyle(borderStyle);

                // CreatedDate (string to avoid date format issues)
                Cell cell10 = row.createCell(10, CellType.STRING);
                cell10.setCellValue(dto.getCreatedDate() != null ?
                        dto.getCreatedDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
                cell10.setCellStyle(borderStyle);

                // Reason (string)
                Cell cell11 = row.createCell(11, CellType.STRING);
                cell11.setCellValue(dto.getReason() != null ? dto.getReason() : "");
                cell11.setCellStyle(borderStyle);

                // ProcessingStatus (string)
                Cell cell12 = row.createCell(12, CellType.STRING);
                cell12.setCellValue(dto.getProcessingStatus() != null ? dto.getProcessingStatus() : "");
                cell12.setCellStyle(borderStyle);

                // Description (string)
                Cell cell13 = row.createCell(13, CellType.STRING);
                cell13.setCellValue(dto.getDescription() != null ? dto.getDescription() : "");
                cell13.setCellStyle(borderStyle);

                // Executor (string)
                Cell cell14 = row.createCell(14, CellType.STRING);
                cell14.setCellValue(dto.getExecutor() != null ? dto.getExecutor() : "");
                cell14.setCellStyle(borderStyle);

                // PrintLocation (string)
                Cell cell15 = row.createCell(15, CellType.STRING);
                cell15.setCellValue(dto.getPrintLocation() != null ? dto.getPrintLocation() : "");
                cell15.setCellStyle(borderStyle);
            }

            // Tự động điều chỉnh độ rộng cột
            for (int i = 0; i < headers.size(); i++) {
                sheet.setColumnWidth(i, 35 * 256);
            }

            // Ghi workbook vào ByteArrayOutputStream để trả về mảng byte
            try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                workbook.write(out);
                return out.toByteArray();
            }

        } catch (Exception e) {
            log.error("Lỗi khi xuất chi tiết thẻ Hi ra Excel: ", e);
            throw new ApplicationException("Lỗi khi xuất dữ liệu: " + e.getMessage());
        }
    }
    private byte[] exportSmbCardDetail(Integer transferOrderId, boolean isView) throws IOException {
        log.info("Bắt đầu xuất phôi thẻ ra Excel cho transferOrderId: {}", transferOrderId);
        // Lấy danh sách SmbCardImportDTO
        List<SmbCardImportDTO> smbCardImportDTOList = transferDetailRepository
                .findSmbDetailsByTransferOrderIdForExcel(transferOrderId);
        if (smbCardImportDTOList.isEmpty()) {
            throw new ApplicationException("Không có dữ liệu hàng hóa");
        }

        // Đọc file template Excel
        ClassPathResource resource = new ClassPathResource("template/export/Chi_Tiet_De_Nghi.xlsx");
        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            // Lấy sheet đầu tiên
            Sheet sheet = workbook.getSheetAt(0);

            // Tạo kiểu cho border
            CellStyle borderStyle = workbook.createCellStyle();
            borderStyle.setBorderTop(BorderStyle.THIN);
            borderStyle.setBorderBottom(BorderStyle.THIN);
            borderStyle.setBorderLeft(BorderStyle.THIN);
            borderStyle.setBorderRight(BorderStyle.THIN);

            // Điền header ở hàng đầu tiên
            Row headerRow = sheet.createRow(0);
            List<String> headers = ExcelHeaderConstants.SmbCardHeader.getHeaders();
            int size = isView ? headers.size() : 5;
            for (int i = 0; i < size; i++) {
                Cell cell = headerRow.createCell(i, CellType.STRING);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(borderStyle);
                sheet.setColumnWidth(i, 35 * 256);            }

            // Điền dữ liệu chi tiết vào các hàng tiếp theo
            int rowNum = 1;
            for (SmbCardImportDTO dto : smbCardImportDTOList) {
                Row row = sheet.createRow(rowNum++);

                // STT (numeric)
                Cell cell0 = row.createCell(0, CellType.NUMERIC);
                cell0.setCellValue(rowNum - 1);
                cell0.setCellStyle(borderStyle);

                // Code (string)
                Cell cell1 = row.createCell(1, CellType.STRING);
                cell1.setCellValue(dto.getCode() != null ? dto.getCode() : "");
                cell1.setCellStyle(borderStyle);

                // Name (string)
                Cell cell2 = row.createCell(2, CellType.STRING);
                cell2.setCellValue(dto.getName() != null ? dto.getName() : "");
                cell2.setCellStyle(borderStyle);

                // NameCardPortal (string)
                Cell cell3 = row.createCell(3, CellType.STRING);
                cell3.setCellValue(dto.getNameCardPortal() != null ? dto.getNameCardPortal() : "");
                cell3.setCellStyle(borderStyle);

                // QuantityOrder (formatted string)
                Cell cell4 = row.createCell(4, CellType.STRING);
                cell4.setCellValue(dto.getQuantityOrder() != null ? formatBigDecimal(BigDecimal.valueOf(dto.getQuantityOrder())) : "");
                cell4.setCellStyle(borderStyle);

                if (isView) {
                    // QuantityTransfer (formatted string)
                    Cell cell5 = row.createCell(5, CellType.STRING);
                    cell5.setCellValue(dto.getQuantityTransfer() != null ? formatBigDecimal(BigDecimal.valueOf(dto.getQuantityTransfer())) : "");
                    cell5.setCellStyle(borderStyle);

                    // RemainingQuantity (formatted string)
                    Cell cell6 = row.createCell(6, CellType.STRING);
                    cell6.setCellValue(dto.getRemainingQuantity() != null ? formatBigDecimal(BigDecimal.valueOf(dto.getRemainingQuantity())) : "");
                    cell6.setCellStyle(borderStyle);
                }
            }

            // Ghi workbook vào ByteArrayOutputStream để trả về mảng byte
            try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                workbook.write(out);
                return out.toByteArray();
            }

        } catch (Exception e) {
            log.error("Lỗi khi xuất chi tiết thẻ Smb ra Excel: ", e);
            throw new ApplicationException("Lỗi khi xuất dữ liệu: " + e.getMessage());
        }
    }
    //CR_044 end
    //CR_008 bg
    private String getGlCodeFromImport(String importCode){
        String glCode = "";
        if(importCode != null){
            String inputCode = importCode.substring(0, 3);
            Optional<TransferWarehouse> transferWarehouse = transferWarehouseRepository.findByInputCode(inputCode);
            if(transferWarehouse.isPresent()){
                glCode = transferWarehouse.get().getGlCode();
            }else{
                glCode = importCode;
            }
        }else{
            glCode = null;
        }
        return glCode;

    }
    //CR_008 end

    /// VALIDATE MAX LENGTHHHHHHHHHHHHHHHHHHHH
    private void validateMaxLength(List<NormalCardImportDTO> dtos) {
        AtomicInteger index = new AtomicInteger(0);

        dtos.forEach(i -> {
            int idx = index.getAndIncrement();
            if(i.getCustomerName() != null && i.getCustomerName().length() > 245) {
                throw new ApplicationException("Tên khách hàng tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }
            if(i.getDocId() != null && i.getDocId().length() > 245) {
                throw new ApplicationException("ID Mức P tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }
            if(i.getCustomerCode() != null && i.getCustomerCode().length() > 245) {
                throw new ApplicationException("Mã KH tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }

            if(i.getEmbossedName() != null && i.getEmbossedName().length() > 245) {
                throw new ApplicationException("Tên dập nổi tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }

            if(i.getCardNumber() != null && i.getCardNumber().length() > 245) {
                throw new ApplicationException("Số thẻ tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }
            if(i.getIssuanceMethod() != null && i.getIssuanceMethod().length() > 245) {
                throw new ApplicationException("Hình thức phát hành tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }
            if(i.getCardDeliveryAddress() != null && i.getCardDeliveryAddress().length() > 245) {
                throw new ApplicationException("Địa chỉ nhận thẻ tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }

            if(i.getStatus() != null && i.getStatus().length() > 245) {
                throw new ApplicationException("Status tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }

            if(i.getIssuanceChannel() != null && i.getIssuanceChannel().length() > 245) {
                throw new ApplicationException("Kênh phát hành tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }

            if(i.getBusinessProgram() != null && i.getBusinessProgram().length() > 245) {
                throw new ApplicationException("Chương trình kinh doanh " +idx + 1 + " không được quá 245 ký tự");
            }

            if(i.getProfileStatus() != null && i.getProfileStatus().length() > 245) {
                throw new ApplicationException("Trạng thái hồ sơ " +idx + 1 + " không được quá 245 ký tự");
            }

            if(i.getCardType() != null && i.getCardType().length() > 245) {
                throw new ApplicationException("Loại thẻ " +idx + 1 + " không được quá 245 ký tự");
            }

            if(i.getLinkedCardMHV() != null && i.getLinkedCardMHV().length() > 245) {
                throw new ApplicationException("MHV thẻ liên kết " +idx + 1 + " không được quá 245 ký tự");
            }

            if(i.getLinkedCardNHL() != null && i.getLinkedCardNHL().length() > 245) {
                throw new ApplicationException("NHL thẻ liên kết " +idx + 1 + " không được quá 245 ký tự");
            }

            if(i.getCaseId() != null && i.getCaseId().length() > 245) {
                throw new ApplicationException("CASE ID " +idx + 1 + " không được quá 245 ký tự");
            }

            if(i.getSerialNumber() != null && i.getSerialNumber().length() > 245) {
                throw new ApplicationException("Serial thẻ " +idx + 1 + " không được quá 245 ký tự");
            }

        });

    }
    /// VALIDATE MAX LENGTHHHHHHHHHHHHHHHHHHHH
    private void validateMaxLengthNormalCardImport(NormalCardImportDTO i, int rowIndex, List<String> errors) {

        if(i.getCustomerName() != null && i.getCustomerName().length() > 245) {
            errors.add("Tên khách hàng tại dòng " +rowIndex + " không được quá 245 ký tự");
        }
        if(i.getDocId() != null && i.getDocId().length() > 245) {
            errors.add("ID Mức P tại dòng " +rowIndex + " không được quá 245 ký tự");
        }
        if(i.getCustomerCode() != null && i.getCustomerCode().length() > 245) {
            errors.add("Mã KH tại dòng " +rowIndex + " không được quá 245 ký tự");
        }

        if(i.getEmbossedName() != null && i.getEmbossedName().length() > 245) {
            errors.add("Tên dập nổi tại dòng " +rowIndex + " không được quá 245 ký tự");
        }

        if(i.getCardNumber() != null && i.getCardNumber().length() > 245) {
            errors.add("Số thẻ tại dòng " +rowIndex + " không được quá 245 ký tự");
        }
        if(i.getIssuanceMethod() != null && i.getIssuanceMethod().length() > 245) {
            errors.add("Hình thức phát hành tại dòng " +rowIndex + " không được quá 245 ký tự");
        }
        if(i.getCardDeliveryAddress() != null && i.getCardDeliveryAddress().length() > 245) {
            errors.add("Địa chỉ nhận thẻ tại dòng " +rowIndex + " không được quá 245 ký tự");
        }

        if(i.getStatus() != null && i.getStatus().length() > 245) {
            errors.add("Status tại dòng " +rowIndex + " không được quá 245 ký tự");
        }

        if(i.getIssuanceChannel() != null && i.getIssuanceChannel().length() > 245) {
            errors.add("Kênh phát hành tại dòng " +rowIndex + " không được quá 245 ký tự");
        }

        if(i.getBusinessProgram() != null && i.getBusinessProgram().length() > 245) {
            errors.add("Chương trình kinh doanh " +rowIndex + " không được quá 245 ký tự");
        }

        if(i.getProfileStatus() != null && i.getProfileStatus().length() > 245) {
            errors.add("Trạng thái hồ sơ " +rowIndex + " không được quá 245 ký tự");
        }

        if(i.getCardType() != null && i.getCardType().length() > 245) {
            errors.add("Loại thẻ " +rowIndex + " không được quá 245 ký tự");
        }

        if(i.getLinkedCardMHV() != null && i.getLinkedCardMHV().length() > 245) {
            errors.add("MHV thẻ liên kết " +rowIndex + " không được quá 245 ký tự");
        }

        if(i.getLinkedCardNHL() != null && i.getLinkedCardNHL().length() > 245) {
            errors.add("NHL thẻ liên kết " +rowIndex + " không được quá 245 ký tự");
        }

        if(i.getCaseId() != null && i.getCaseId().length() > 245) {
            errors.add("CASE ID " +rowIndex + " không được quá 245 ký tự");
        }

        if(i.getSerialNumber() != null && i.getSerialNumber().length() > 245) {
            errors.add("Serial thẻ " +rowIndex + " không được quá 245 ký tự");
        }

    }
    /// VALIDATE MAX LENGTHHHHHHHHHHHHHHHHHHHH
    private void validateMaxLengthHiCard(List<HiCardImportDTO> dtos) {
        AtomicInteger index = new AtomicInteger(0);

        dtos.forEach(i -> {
            int idx = index.getAndIncrement();
            if(i.getOrderCode() != null && i.getOrderCode().length() > 245) {
                throw new ApplicationException("Mã đơn hàng tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }
            if(i.getSalesChannel() != null && i.getSalesChannel().length() > 245) {
                throw new ApplicationException("Kênh bán tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }
            if(i.getOldStatus() != null && i.getOldStatus().length() > 245) {
                throw new ApplicationException("Trạng thái cũ tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }

            if(i.getNewStatus() != null && i.getNewStatus().length() > 245) {
                throw new ApplicationException("Trạng thái mới tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }

            if(i.getReason() != null && i.getReason().length() > 245) {
                throw new ApplicationException("Lý do tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }
            if(i.getProcessingStatus() != null && i.getProcessingStatus().length() > 245) {
                throw new ApplicationException("Trạng thái xử lí tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }
            if(i.getDescription() != null && i.getDescription().length() > 245) {
                throw new ApplicationException("Mô tả nhận thẻ tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }

            if(i.getExecutor() != null && i.getExecutor().length() > 245) {
                throw new ApplicationException("Status tại dòng " +idx + 1 + " không được quá 245 ký tự");
            }

        });

    }
    /// HoanNNT -- SSV - 15/05 getCellBoldNoBorder
    public static CellStyle getCellBoldNoBorder(Workbook workbook) {
        // Tạo CellStyle và gắn Font
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontName("Times New Roman");             // Tên font (tùy chọn)
        font.setFontHeightInPoints((short) 12); // Cỡ chữ 12
        CellStyle cellBoldNoBorderStyle = workbook.createCellStyle();
        // Căn giữa theo chiều ngang
        cellBoldNoBorderStyle.setAlignment(HorizontalAlignment.CENTER);
        // Căn giữa theo chiều dọc
        cellBoldNoBorderStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        cellBoldNoBorderStyle.setFont(font);
        return cellBoldNoBorderStyle;
    }

    private boolean isEmptyRowDnTheThuong(Row row, int[] requiredCol) {
        if (row == null) return true;
        for (var  i : requiredCol) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String cellValue = new DataFormatter().formatCellValue(cell).trim();
                if (!cellValue.isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    public static void setString(Row row,int cellIndex,ResultSet rs,String columnName){
        try {
            String value = rs.getString(columnName);

            if (value == null) {
                row.createCell(cellIndex).setBlank();
                return;
            }

            if (value.length() > 1000) {
                value = value.substring(0, 1000);
            }
            if ("rowNum".equalsIgnoreCase(columnName)) {
                value = "Dòng " + value;
            }

            row.createCell(cellIndex).setCellValue(value);
        } catch (Exception e) {
            row.createCell(cellIndex).setCellValue("");
        }
    }

    public static void setStringError(Row row,int cellIndex,ResultSet rs,String columnName, CellStyle style){
        try {
            String value = rs.getString(columnName);

            if (value == null) {
                row.createCell(cellIndex).setBlank();
                return;
            }

            if (value.length() > 1000) {
                value = value.substring(0, 1000);
            }
            if ("rowNum".equalsIgnoreCase(columnName)) {
                value = "Dòng " + value;
            }

            row.createCell(cellIndex).setCellValue(value);
        } catch (Exception e) {
            row.createCell(cellIndex).setCellValue("");
        }
    }

    public static void setDouble(Row row,int cellIndex,ResultSet rs,String columnName) {
        try {
            double value = rs.getDouble(columnName);
            if (rs.wasNull()) {
                row.createCell(cellIndex).setBlank();
                return;
            }
            value = Math.round(value * 10_000d) / 10_000d;
            row.createCell(cellIndex).setCellValue(value);
        } catch (Exception e) {
            row.createCell(cellIndex).setCellValue("");
        }
    }


}
//boc ca file //huydq 04/06