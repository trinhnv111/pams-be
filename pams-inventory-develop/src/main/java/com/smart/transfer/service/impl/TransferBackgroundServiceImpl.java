package com.smart.transfer.service.impl;

import com.microsoft.sqlserver.jdbc.SQLServerException;
import com.monitorjbl.xlsx.StreamingReader;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.Const;
import com.smart.client.utils.Utils;
import com.smart.common.approval_process.enums.ApprovalType;
import com.smart.common.enums.AttachmentType;
import com.smart.common.enums.Status;
import com.smart.common.print_material.entity.PrintMaterialCommodityConfigDetail;
import com.smart.common.print_material.repository.PrintMaterialCommodityConfigDetailRepository;
import com.smart.common.utils.FileSevices;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.entity.DisposalCommodityTypeCategory;
import com.smart.disposal_usage.repository.DisposalCommodityTypeCategoryRepository;
import com.smart.disposal_usage.repository.NativeQueryRepository;
import com.smart.transfer.entity.*;
import com.smart.transfer.mapper.TransferOrderMapper;
import com.smart.transfer.model.dto.ImportResult;
import com.smart.transfer.model.dto.NormalCardImportDTO;
import com.smart.transfer.model.request.FindTE66Request;
import com.smart.transfer.model.response.WhCommodityTypeCategoryProjection;
import com.smart.transfer.repository.TransferCommodityTypeCategoryRepository;
import com.smart.transfer.repository.TransferHistoryRepository;
import com.smart.transfer.repository.TransferInventoryRepository;
import com.smart.transfer.repository.request.TransferDetailRepository;
import com.smart.transfer.repository.request.TransferInfoRepository;
import com.smart.transfer.repository.request.TransferOrderRequestRepository;
import com.smart.transfer.repository.request.TransferWarehouseRepository;
import com.smart.transfer.service.TransferBackgroundService;
import com.smart.warehouse.model.request.AttachmentRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.MDC;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransferBackgroundServiceImpl implements TransferBackgroundService {

    private final TransferOrderRequestRepository transferOrderRequestRepository;
    private final DisposalCommodityTypeCategoryRepository disposalCommodityTypeCategoryRepository;
    private final TransferCommodityTypeCategoryRepository transferCommodityTypeCategoryRepository;
    private final PrintMaterialCommodityConfigDetailRepository printMaterialCommodityConfigDetailRepository;
    private final TransferWarehouseRepository transferWarehouseRepository;
    private final NativeQueryRepository nativeQueryRepository;
    private final TransferDetailRepository transferDetailRepository;
    private final TransferInventoryRepository transferInventoryRepository;
    private final TransferInfoRepository transferInfoRepository;
    private final FileSevices fileSevices;
    final TransferHistoryRepository transferHistoryRepository;



    ///Global Param
    private static final List<String> NORMAL_CARD_HEADERS = Arrays.asList(
            "STT", "Tên KH", "ID Mức P", "Mã KH", "Tên dập nổi", "Số thẻ",
            "Loại sản phẩm", "Hạng thẻ", "Hạn mức", "Hình thức phát hành", "Phí phát hành",
            "Phí thường niên", "Tên CNPH", "Tên CNYC", "Ngày phát hành", "Ngày mã hóa",
            "ID thẻ", "Địa chỉ nhận Thẻ", "Status", "Kênh phát hành", "Chương trình kinh doanh",
            "Trạng thái hồ sơ", "Loại thẻ", "MHV Thẻ liên kết", "NHL Thẻ liên kết",
            "CASE ID", "Phôi thẻ", "Giá bán thẻ gốc", "Giá bán thẻ mới", "Serial thẻ",
            "Loại chất liệu", "Nơi in"
    );
    private static final Map<String, String> PRINT_LOCATION_MAP = new HashMap<>();
    static {
        PRINT_LOCATION_MAP.put("In HO", "CM019.001");
        PRINT_LOCATION_MAP.put("In OUTSOURCE", "CM019.002");
        PRINT_LOCATION_MAP.put("In Smartbank", "CM019.003");
    }

    @Override
    public void importNormalCard(byte[] file, Integer transferOrderId,
                                 String currentUser, String fileName,
                                 String token , String resourceCode, String resourceId,
                                 String clientMessageId) {
        Map<Integer, List<String>> rowErrorsMap = new HashMap<>();
        TransferTransferOrder order = null;
        MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
        log.info("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                +" Bắt đầu đọc file");
        Utils.logMemory("TransferBackgroundServiceImpl-Chưa đọc file",clientMessageId);
        try {
            order = transferOrderRequestRepository
                    .findByTransferOrderId(transferOrderId)
                    .orElse(null);
            if(Objects.isNull(order)){
                log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                        +" Lỗi không tìm thấy lệnh");
                return;
            }
            ImportResult<NormalCardImportDTO> importResult = readExcelFileForNormalCard(file, clientMessageId, transferOrderId);
            log.info("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                    +" Đã đọc xong file");
            Utils.logMemory("TransferBackgroundServiceImpl-Đã đọc xong file",clientMessageId);
            if (!rowErrorsMap.isEmpty()) {
                log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                        +" Có file lỗi");
                var byteFileError = generateErrorFile(file, rowErrorsMap, clientMessageId);
                if (byteFileError != null) {
                    MultipartFile fileSave = new MockMultipartFile(fileName,
                            GlobalConstant.FILE_ERROR_IMPORT_USING,
                            GlobalConstant.CONNTENT_TYPE_XLSX,
                            byteFileError);
                    AttachmentRequest request = AttachmentRequest.builder()
                            .refId(Long.valueOf(order.getTransferOrderId()))
                            .type(AttachmentType.FILE_ATTACHMENT_SUPPORT)
                            .file(fileSave)
                            .build();
                    fileSevices.saveAttachmentError(order.getCode(), null,
                            (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType(),
                            Status.CREATED, request, token, resourceCode, resourceId, clientMessageId, currentUser);
                    order = transferOrderRequestRepository
                            .findByTransferOrderId(transferOrderId)
                            .orElse(null);
                    order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_FILE_ERROR);
                    order.setLogError(null);
                    transferOrderRequestRepository.saveAndFlush(order);
                    log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                            +" Đã xử lý file theo lỗi thành công");
                } else {
                    log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                            +" Lỗi khi generate file lỗi");
                    order = transferOrderRequestRepository
                            .findByTransferOrderId(transferOrderId)
                            .orElse(null);
                    order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_FILE_ERROR);
                    order.setLogError("Xử lý file gặp lỗi không mong muốn, lên hệ addmin check Log theo key: "
                            + "ID lệnh Đề nghị: " + transferOrderId);
                    transferOrderRequestRepository.saveAndFlush(order);
                }
                return;
            }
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
            if (order.getStatus() != 1 && order.getStatus() != 3) {
                log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                        +" Lỗi trạng thái bản ghi không được import");
                order = transferOrderRequestRepository
                        .findByTransferOrderId(transferOrderId)
                        .orElse(null);
                order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_FILE_ERROR);
                order.setLogError("Trạng thái bản ghi không được import");
                transferOrderRequestRepository.saveAndFlush(order);
                return;
            } else if (!rowErrorsMap.isEmpty()) {
                log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                        +" Có file lỗi");
                var byteFileError = generateErrorFile(file, rowErrorsMap, clientMessageId);
                if (byteFileError != null) {
                    MultipartFile fileSave = new MockMultipartFile(fileName,
                            GlobalConstant.FILE_ERROR_IMPORT_USING,
                            GlobalConstant.CONNTENT_TYPE_XLSX,
                            byteFileError);
                    AttachmentRequest request = AttachmentRequest.builder()
                            .refId(Long.valueOf(order.getTransferOrderId()))
                            .type(AttachmentType.FILE_ATTACHMENT_SUPPORT)
                            .file(fileSave)
                            .build();
                    fileSevices.saveAttachmentError(order.getCode(), null,
                            (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType(),
                            Status.CREATED, request, token, resourceCode, resourceId, clientMessageId, currentUser);
                    order = transferOrderRequestRepository
                            .findByTransferOrderId(transferOrderId)
                            .orElse(null);
                    order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_FILE_ERROR);
                    order.setLogError(null);
                    transferOrderRequestRepository.saveAndFlush(order);
                    log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                            +" Đã xử lý file theo lỗi thành công");
                } else {
                    log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                            +" Lỗi khi generate file lỗi");
                    order = transferOrderRequestRepository
                            .findByTransferOrderId(transferOrderId)
                            .orElse(null);
                    order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_FILE_ERROR);
                    order.setLogError("Xử lý file gặp lỗi không mong muốn, lên hệ addmin check Log theo key: "
                            + "ID lệnh Đề nghị: " + transferOrderId);
                    transferOrderRequestRepository.saveAndFlush(order);
                }
                return;
            }
            log.info("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                    +" Bắt đầu xử lý và lưu thông tin file vào lệnh");
            String result = saveTransferRequestForNormalCard(normalCardImportDTOS, transferOrderId, rowErrorsMap,
                    finalCodeTiepQuy, clientMessageId);
            Utils.logMemory("TransferBackgroundServiceImpl-Đã xử lý và lưu thông tin file vào" +
                    " lệnh xong - clear normalCardImportDTOS",clientMessageId);
            log.info("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                    +" Đã xử lý và lưu thông tin file vào lệnh xong");
            if (!rowErrorsMap.isEmpty()) {
                log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                        +" Có file lỗi sau khi xử lý và lưu thông tin file");
                var byteFileError = generateErrorFile(file, rowErrorsMap, clientMessageId);
                if (byteFileError != null) {
                    MultipartFile fileSave = new MockMultipartFile(fileName,
                            GlobalConstant.FILE_ERROR_IMPORT_USING,
                            GlobalConstant.CONNTENT_TYPE_XLSX,
                            byteFileError);
                    AttachmentRequest request = AttachmentRequest.builder()
                            .refId(Long.valueOf(order.getTransferOrderId()))
                            .type(AttachmentType.FILE_ATTACHMENT_SUPPORT)
                            .file(fileSave)
                            .build();
                    fileSevices.saveAttachmentError(order.getCode(), null,
                            (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType(),
                            Status.CREATED, request, token, resourceCode, resourceId, clientMessageId, currentUser);
                    order = transferOrderRequestRepository
                            .findByTransferOrderId(transferOrderId)
                            .orElse(null);
                    order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_FILE_ERROR);
                    order.setLogError(null);
                    transferOrderRequestRepository.saveAndFlush(order);
                    log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                            +" Đã xử lý file theo lỗi sau khi xử lý và lưu thông tin file thành công");
                } else {
                    log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                            +" Lỗi khi generate file lỗi");
                    order = transferOrderRequestRepository
                            .findByTransferOrderId(transferOrderId)
                            .orElse(null);
                    order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_FILE_ERROR);
                    order.setLogError("Xử lý file gặp lỗi không mong muốn, lên hệ addmin check Log theo key: "
                            + "ID lệnh Đề nghị: " + transferOrderId);
                    transferOrderRequestRepository.saveAndFlush(order);
                }
            } else {
                log.info("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                    +" File OK => set lại status lệnh");
                order = transferOrderRequestRepository
                        .findByTransferOrderId(transferOrderId)
                        .orElse(null);
                order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_DONE);
                order.setSaveDraft(GlobalConstant.NOT_SAVE_DRAFT);
                order.setLogError(null);
                transferOrderRequestRepository.saveAndFlush(order);
                log.info("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                        +" Set lại status lệnh OK : DONE");
                TransferHistory transferHistory = new TransferHistory();
                transferHistory.setRecordId(order.getCode());
                transferHistory.setChangeBy(currentUser);
                transferHistory.setChangeDate(LocalDateTime.now());
                transferHistory.setDescription("Tạo mới đơn đề nghị");
                transferHistory.setStatus(1);
                transferHistoryRepository.saveAndFlush(transferHistory);
                log.info("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                        +" Cập nhật lịch sử : DONE");
            }
        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
            log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                    +" Lỗi không mong muốn " + e.getMessage());
            log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                    +" Chi tiết lỗi không mong muốn: " + e);
            rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>()).add("Lỗi hệ thống: " + e.getMessage());
            // Lưu file và roll back lỗi
            if (Objects.nonNull(order)) {
                log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                        +" Trả thông tin ra lệnh cho người dùng ");
                order.setImportFileStatus(GlobalConstant.STATUS_IMPORT_FILE_FILE_ERROR);
                order.setLogError("Xử lý file gặp lỗi không mong muốn, lên hệ addmin check Log theo key: "
                + "ID lệnh Đề nghị: " + transferOrderId);
                transferOrderRequestRepository.saveAndFlush(order);
                log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + transferOrderId
                        +" Thông báo lỗi cho người dùng OK : DONE");
            }
        }
    }

    private ImportResult<NormalCardImportDTO> readExcelFileForNormalCard(
            byte[] file,
            String clientMessageId, Integer transferOrderId) {

        List<NormalCardImportDTO> results = new ArrayList<>();
        Map<Integer, List<String>> rowErrorsMap = new HashMap<>();

        MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);

        try (InputStream is = new ByteArrayInputStream(file);
             Workbook workbook = StreamingReader
                     .builder()
                     .rowCacheSize(100)
                     .bufferSize(4112)
                     .open(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();

            // ========= LOAD WAREHOUSE CACHE =========
            List<TransferWarehouse> warehouses =
                    transferWarehouseRepository.findAllByDeleted(GlobalConstant.NOT_DELETE);

            Map<String, TransferWarehouse> whMap =
                    warehouses.stream()
                            .filter(Objects::nonNull)
                            .filter(w -> Strings.isNotBlank(w.getGlCode()))
                            .collect(Collectors.toMap(
                                    TransferWarehouse::getGlCode,
                                    w -> w,
                                    (a, b) -> a));

            Map<String, TransferWarehouse> whPrefixMap =
                    warehouses.stream()
                            .filter(Objects::nonNull)
                            .filter(w -> Strings.isNotBlank(w.getGlCode()) && w.getGlCode().length() >= 3)
                            .collect(Collectors.toMap(
                                    w -> w.getGlCode()
                                            .substring(w.getGlCode().length() - 3),
                                    w -> w,
                                    (a, b) -> a));

            Set<String> te66KeySet = new HashSet<>();
            List<FindTE66Request> te66Requests = new ArrayList<>();

            int[] rowRequired = {6, 7, 12, 13, 16, 26, 31};

            // ========= ITERATE STREAMING =========
            for (Row row : sheet) {

                int rowNum = row.getRowNum();

                if (rowNum == 0) continue; // header

                if (isEmptyRowDnTheThuong(row, rowRequired)) {
                    continue;
                }

                List<String> rowErrors = new ArrayList<>();

                if (!validateRequiredFieldsForNormalCard(row, formatter, rowNum, rowErrors)) {
                    rowErrorsMap.put(rowNum, rowErrors);
                    continue;
                }

                // ========= READ CELLS =========
                String customerName = getCellValueAsString(row.getCell(1));
                String docId = getCellValueAsString(row.getCell(2));
                String customerCode = getCellValueAsString(row.getCell(3));
                String embossedName = getCellValueAsString(row.getCell(4));
                String cardNumber = getCellValueAsString(row.getCell(5));
                String productType = getCellValueAsString(row.getCell(6));
                String cardRank = getCellValueAsString(row.getCell(7));
                BigDecimal limitAmount = getCellValueAsBigDecimal(row.getCell(8));
                String issuanceMethod = getCellValueAsString(row.getCell(9));
                String issuanceFee = getCellValueAsString(row.getCell(10));
                String annualFee = getCellValueAsString(row.getCell(11));
                String issuingBranchCode = getCellValueAsString(row.getCell(12));
                String receivingBranchCode = getCellValueAsString(row.getCell(13));
                LocalDateTime issuanceDate =
                        getCellValueAsLocalDateTime(row.getCell(14), clientMessageId);
                LocalDateTime encryptionDate =
                        getCellValueAsLocalDateTime(row.getCell(15), clientMessageId);
                String cardId = getCellValueAsString(row.getCell(16));
                String cardDeliveryAddress = getCellValueAsString(row.getCell(17));
                String status = getCellValueAsString(row.getCell(18));
                String issuanceChannel = getCellValueAsString(row.getCell(19));
                String businessProgram = getCellValueAsString(row.getCell(20));
                String profileStatus = getCellValueAsString(row.getCell(21));
                String cardType = getCellValueAsString(row.getCell(22));
                String linkedCardMHV = getCellValueAsString(row.getCell(23));
                String linkedCardNHL = getCellValueAsString(row.getCell(24));
                String caseId = getCellValueAsString(row.getCell(25));
                String cardBlank = getCellValueAsString(row.getCell(26));
                BigDecimal originalCardPrice = getCellValueAsBigDecimal(row.getCell(27));
                BigDecimal newCardPrice = getCellValueAsBigDecimal(row.getCell(28));
                String serialNumber = getCellValueAsString(row.getCell(29));
                String blankType = getCellValueAsString(row.getCell(30));
                String printLocation = getCellValueAsString(row.getCell(31));

                // ========= VALIDATE =========
                if (StringUtils.isBlank(cardId) || !StringUtils.isNumeric(cardId)) {
                    rowErrors.add("ID thẻ phải là số");
                }

                issuingBranchCode = validateWarehouse(issuingBranchCode, "CNPH", whMap, whPrefixMap, rowErrors);

                receivingBranchCode = validateWarehouse(receivingBranchCode, "CNYC", whMap, whPrefixMap, rowErrors);

                if (StringUtils.isBlank(printLocation)) {
                    printLocation = "In HO";
                }

                String te66Key = productType + cardRank + cardBlank + blankType;
                if (te66KeySet.add(te66Key)) {
                    te66Requests.add(
                            FindTE66Request.builder()
                                    .productType(productType)
                                    .cardRank(cardRank)
                                    .cardBlank(cardBlank)
                                    .blankType(blankType)
                                    .build());
                }

                if (!rowErrors.isEmpty()) {
                    rowErrorsMap.put(rowNum, rowErrors);
                    continue;
                }

                // ========= BUILD DTO =========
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
                        .transferOrderId(transferOrderId)
                        .build();

                results.add(dto);
            }


            if (CollectionUtils.isEmpty(results)) {
                rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>())
                        .add("File không chứa dữ liệu.");
                return new ImportResult<>(Collections.emptyList(), rowErrorsMap);
            }

            // ========= TE66 VALIDATION =========
            Map<String, WhCommodityTypeCategoryProjection> te66Map =
                    findByTE66Batch(te66Requests);

            Map<String, Set<String>> validPrintLocationMap =
                    buildPrintLocationMap(new ArrayList<>(te66Map.values()));

            List<NormalCardImportDTO> validList = new ArrayList<>();

            for (NormalCardImportDTO dto : results) {

                List<String> errors = new ArrayList<>();

                String key = dto.getProductType()
                        + dto.getCardRank()
                        + dto.getCardBlank()
                        + dto.getBlankType();

                WhCommodityTypeCategoryProjection p = te66Map.get(key);

                if (p == null) {
                    errors.add("Không tìm thấy danh mục hàng hóa TE66");
                } else {
                    String printCode = PRINT_LOCATION_MAP.get(dto.getPrintLocation());
                    if (!validPrintLocationMap
                            .getOrDefault(p.getCode(), Set.of())
                            .contains(printCode)) {
                        errors.add("Nơi in không hợp lệ");
                    }
                }
                dto.setLogError(String.join("; ", errors));
                validList.add(dto);
                if (CollectionUtils.isNotEmpty(errors)) {
                    rowErrorsMap.put(dto.getIndex(), errors);
                }
            }

            return new ImportResult<>(validList, rowErrorsMap);

        } catch (Exception e) {
            log.error("Lỗi đọc file Excel", e);
            rowErrorsMap.computeIfAbsent(0, k -> new ArrayList<>())
                    .add("Đã có lỗi xảy ra khi đọc file: " + e.getMessage());
            return new ImportResult<>(List.of(), rowErrorsMap);
        }
//        finally {
//            try {
//                Files.deleteIfExists(filePath);
//            } catch (IOException e) {
//                log.warn("Cannot delete temp file "+ filePath.getFileName() + e);
//            }
//        }
    }

    private void validateExcelData(ImportResult<NormalCardImportDTO> importResult, Map<Integer, List<String>> rowErrorsMap) {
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
            //validateNormalCard(dto, rowIndex, validationErrors); =>BEGIN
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
            //validateNormalCard(dto, rowIndex, validationErrors); =>END


            //validateMaxLengthNormalCardImport(dto, rowIndex, validationErrors); =>BEGIN
            if(dto.getCustomerName() != null && dto.getCustomerName().length() > 245) {
                validationErrors.add("Tên khách hàng tại dòng " +rowIndex + " không được quá 245 ký tự");
            }
            if(dto.getDocId() != null && dto.getDocId().length() > 245) {
                validationErrors.add("ID Mức P tại dòng " +rowIndex + " không được quá 245 ký tự");
            }
            if(dto.getCustomerCode() != null && dto.getCustomerCode().length() > 245) {
                validationErrors.add("Mã KH tại dòng " +rowIndex + " không được quá 245 ký tự");
            }

            if(dto.getEmbossedName() != null && dto.getEmbossedName().length() > 245) {
                validationErrors.add("Tên dập nổi tại dòng " +rowIndex + " không được quá 245 ký tự");
            }

            if(dto.getCardNumber() != null && dto.getCardNumber().length() > 245) {
                validationErrors.add("Số thẻ tại dòng " +rowIndex + " không được quá 245 ký tự");
            }
            if(dto.getIssuanceMethod() != null && dto.getIssuanceMethod().length() > 245) {
                validationErrors.add("Hình thức phát hành tại dòng " +rowIndex + " không được quá 245 ký tự");
            }
            if(dto.getCardDeliveryAddress() != null && dto.getCardDeliveryAddress().length() > 245) {
                validationErrors.add("Địa chỉ nhận thẻ tại dòng " +rowIndex + " không được quá 245 ký tự");
            }

            if(dto.getStatus() != null && dto.getStatus().length() > 245) {
                validationErrors.add("Status tại dòng " +rowIndex + " không được quá 245 ký tự");
            }

            if(dto.getIssuanceChannel() != null && dto.getIssuanceChannel().length() > 245) {
                validationErrors.add("Kênh phát hành tại dòng " +rowIndex + " không được quá 245 ký tự");
            }

            if(dto.getBusinessProgram() != null && dto.getBusinessProgram().length() > 245) {
                validationErrors.add("Chương trình kinh doanh " +rowIndex + " không được quá 245 ký tự");
            }

            if(dto.getProfileStatus() != null && dto.getProfileStatus().length() > 245) {
                validationErrors.add("Trạng thái hồ sơ " +rowIndex + " không được quá 245 ký tự");
            }

            if(dto.getCardType() != null && dto.getCardType().length() > 245) {
                validationErrors.add("Loại thẻ " +rowIndex + " không được quá 245 ký tự");
            }

            if(dto.getLinkedCardMHV() != null && dto.getLinkedCardMHV().length() > 245) {
                validationErrors.add("MHV thẻ liên kết " +rowIndex + " không được quá 245 ký tự");
            }

            if(dto.getLinkedCardNHL() != null && dto.getLinkedCardNHL().length() > 245) {
                validationErrors.add("NHL thẻ liên kết " +rowIndex + " không được quá 245 ký tự");
            }

            if(dto.getCaseId() != null && dto.getCaseId().length() > 245) {
                validationErrors.add("CASE ID " +rowIndex + " không được quá 245 ký tự");
            }

            if(dto.getSerialNumber() != null && dto.getSerialNumber().length() > 245) {
                validationErrors.add("Serial thẻ " +rowIndex + " không được quá 245 ký tự");
            }
            //validateMaxLengthNormalCardImport(dto, rowIndex, validationErrors); =>END

            if (!validationErrors.isEmpty()) {
                rowErrorsMap.computeIfAbsent(rowIndex, k -> new ArrayList<>()).addAll(validationErrors);
            }
        }

    }

    private byte[] generateErrorFile(byte[] file, Map<Integer, List<String>> rowErrorsMap, String clientMessageId) {
        MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
        try (InputStream inputStream = new ByteArrayInputStream(file);
                Workbook workbook = WorkbookFactory.create(inputStream)) {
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

//            int maxRowNum = sheet.getLastRowNum();
            int[] rowRequired = {6,7, 12,13,16,26,31};
            for (Map.Entry<Integer, List<String>> entry : rowErrorsMap.entrySet()) {
                Integer key = entry.getKey();
                List<String> rowErrors = entry.getValue();
                if (Objects.nonNull(key) && CollectionUtils.isNotEmpty(rowErrors)) {
                    Row row = sheet.getRow(key);
                    if (row == null || isEmptyRowDnTheThuong(row,rowRequired)) continue;
                    Cell errorCell = row.createCell(errorColumnIndex);
                    errorCell.setCellValue(String.join("; ", rowErrors));
                    errorCell.setCellStyle(errorCellStyle);
                }
            }
//            for (int rowNum = 0; rowNum <= maxRowNum; rowNum++) {
//                Row row = sheet.getRow(rowNum);
//                if (row == null || isEmptyRowDnTheThuong(row,rowRequired)) continue;
//                Cell errorCell = row.createCell(errorColumnIndex);
//                List<String> rowErrors = rowErrorsMap.getOrDefault(rowNum , Collections.emptyList());
//                if (!rowErrors.isEmpty()) {
//                    errorCell.setCellValue(String.join("; ", rowErrors));
//                    errorCell.setCellStyle(errorCellStyle);
//                }
//            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            log.error("Lỗi ghi file Excel", e);
            return null;
        }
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

    private LocalDateTime getCellValueAsLocalDateTime(Cell cell, String clientMessageId) {
        MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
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

    private Map<String, WhCommodityTypeCategoryProjection> findByTE66Batch(List<FindTE66Request> requests) {
        if (CollectionUtils.isEmpty(requests)) {
            return Collections.emptyMap();
        }
        Map<String, WhCommodityTypeCategoryProjection> te66CacheMap = new HashMap<>();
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
            Map<String, WhCommodityTypeCategoryProjection> finalTe66CacheMap = te66CacheMap;
            Map<String, WhCommodityTypeCategoryProjection> result = requests.stream()
                    .filter(Objects::nonNull)
                    .distinct()
                    .filter(req -> finalTe66CacheMap.containsKey(buildTE66Key(req)))
                    .collect(Collectors.toMap(
                            this::buildTE66Key,
                            req -> finalTe66CacheMap.get(buildTE66Key(req)),
                            (e1, e2) -> e1,
                            HashMap::new
                    ));
            return result;
        }catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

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

    private String buildTE66Key(FindTE66Request req) {
        return req.getProductType()+req.getCardRank()+req.getCardBlank()+req.getBlankType();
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
            String value = switch (cell.getCellType()) {
                case STRING -> cell.getStringCellValue().trim();
                case NUMERIC -> {
                    if (DateUtil.isCellDateFormatted(cell)) {
                        yield cell.getLocalDateTimeCellValue().toString();
                    }
                    yield BigDecimal.valueOf(cell.getNumericCellValue())
                            .stripTrailingZeros()
                            .toPlainString();
                }
                default -> "";
            };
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

//    private void validateExcelTemplate(byte[] file, List<String> expectedHeaders, String sheetName) throws IOException {
//        try (InputStream inputStream = new ByteArrayInputStream(file);
//             Workbook workbook = WorkbookFactory.create(inputStream)) {
//            Sheet sheet = sheetName != null ? workbook.getSheet(sheetName) : workbook.getSheetAt(0);
//            if (sheet == null) {
//                throw new ApplicationException("Không tìm thấy sheet '" + sheetName + "' trong file.");
//            }
//
//            Row headerRow = sheet.getRow(0);
//            if (headerRow == null) {
//                throw new ApplicationException("File import không có tiêu đề cột.");
//            }
//
//            // Kiểm tra số lượng cột
//            if (headerRow.getPhysicalNumberOfCells() != expectedHeaders.size()) {
//                throw new ApplicationException("File import không đúng định dạng: Số lượng cột không hợp lệ.");
//            }
//
//            // Kiểm tra nội dung tiêu đề cột
//            for (int i = 0; i < expectedHeaders.size(); i++) {
//                Cell cell = headerRow.getCell(i);
//                if (cell == null || !expectedHeaders.get(i).equalsIgnoreCase(cell.getStringCellValue().trim())) {
//                    throw new ApplicationException("File import không đúng định dạng: Tiêu đề cột không khớp với mẫu.");
//                }
//            }
//        }
//    }

    public String saveTransferRequestForNormalCard(List<NormalCardImportDTO> dtoList, Integer transferOrderId,
                                                   Map<Integer, List<String>> rowErrorsMap, List<String> codeTiepQuy,
                                                   String clientMessageId) {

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
        Map<String, List<TransferTransferDetail>> existingDetailsByCardId = getExistingDetailsByTempTagBatch(allCardIds, codeTiepQuy, clientMessageId);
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
                dto.setLogError(String.join("; ", rowErrors));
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
                log.warn("Skipping print material check for groupKey: {}", groupKey);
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
            TransferTransferDetail detail = null;
            TransferInfo info = null;

            if (dto.getTransferDetailId() != null) {
                detail = existingDetailsById.get(dto.getTransferDetailId());
                if (detail == null) continue;

                updateDetailFromDto(detail, dto, projection);

                info = transferInfoRepository.findByTransferDetailsID(dto.getTransferDetailId()).orElse(null);
                if (info == null) continue;

                updateInfoFromDto(info, dto);
            } else {
                try {
                    detail = createDetailFromDto(dto, transferOrderId, projection);
                } catch (Exception e) {
                    rowErrorsMap.computeIfAbsent(dto.getIndex(), k -> new ArrayList<>())
                            .add(e.getMessage());
                }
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
            }
        }

        return "Import thành công " + successCount + " bản ghi.";
    }

    private Map<String, List<TransferTransferDetail>> getExistingDetailsByTempTagBatch(
            List<String> cardIds, List<String> codeTiepQuy, String clientMessageId) {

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
            details = nativeQueryRepository
                    .getTransferDetailExistTemTag(distinctCardIds);
        } catch (SQLServerException sqlE) {
            MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
            log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: "
                    +"  Call PROC lỗi: {}",sqlE.getSQLServerError().getErrorMessage());
            return result;
        }
        details.stream()
                .filter(d -> d.getCode() != null && !codeTiepQuy.contains(d.getCode()))
                .forEach(d -> result.computeIfAbsent(d.getTempTag(), k -> new ArrayList<>()).add(d));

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

    private WhCommodityTypeCategoryProjection findByTE66FromMap(FindTE66Request req,
                                                                Map<String, WhCommodityTypeCategoryProjection> te66Map) {
        if (te66Map == null || te66Map.isEmpty()) {
            return null;
        }
        String key = buildTE66Key(req);
        return te66Map.get(key);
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

    private FindTE66Request convertDtoToRequest(NormalCardImportDTO dto){
        FindTE66Request findTE66Request = new FindTE66Request();
        findTE66Request.setProductType(dto.getProductType());
        findTE66Request.setCardRank(dto.getCardRank());
        findTE66Request.setCardBlank(dto.getCardBlank());
        findTE66Request.setBlankType(dto.getBlankType());
        return findTE66Request;
    }

    private void addErrorToAffectedRows(List<Integer> rows, String message, Map<Integer, List<String>> errorMap) {
        for (Integer row : rows) {
            errorMap.computeIfAbsent(row, k -> new ArrayList<>()).add(message);
        }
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

    private String validateWarehouse(
            String inputCode,
            String label,
            Map<String, TransferWarehouse> fullMap,
            Map<String, TransferWarehouse> prefixMap,
            List<String> errors
    ) {
        if (StringUtils.isBlank(inputCode)) {
            errors.add(label + " là trường bắt buộc");
            return null;
        }

        if (fullMap.containsKey(inputCode)) {
            return inputCode;
        }

        String prefix = inputCode.length() >= 3
                ? inputCode.substring(0, 3)
                : inputCode;

        if (prefixMap.containsKey(prefix)) {
            return prefixMap.get(prefix).getGlCode();
        }

        errors.add(label + " '" + inputCode + "' không tồn tại");
        return null;
    }

//    private int saveListError(List<NormalCardImportDTO> normalCardImportDTOS, TransferTransferOrder order,
//                              String clientMessageId){
//        MDC.put(Const.HttpMonitoringInterceptor.CLIENT_MESSAGE_ID, clientMessageId);
//        /// delete lỗi trong db
//        if (Objects.isNull(order)) {
//            return 0;
//        }
//        var resultDeleted = nativeQueryRepository.deleteCardImportExcelTransferOrder(order.getTransferOrderId(),order.getCode());
//        log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + order.getCode()
//                +" Đã xóa " + resultDeleted+ " dòng log lỗi cũ");
//        if (CollectionUtils.isEmpty(normalCardImportDTOS)) {
//            return 0;
//        }
//        var lstError = normalCardImportDTOS.stream()
//                .filter(Objects::nonNull)
//                .filter(e-> Strings.isNotBlank(e.getLogError()))
//                .map(e -> {
//                    String log = e.getLogError();
//                    if (log.length() > 1000) {
//                        e.setLogError(log.substring(0, 1000));
//                    }
//                    e.setTransferOrderId(order.getTransferOrderId());
//                    e.setCode(order.getCode());
//                    return e;
//                })
//                .toList();
//        var listEntity = TransferOrderMapper.INSTANCE.toListEntity(lstError);
//        log.error("TransferBackgroundServiceImpl : Chạy Import file ngầm với ID lệnh Đề nghị: " + order.getCode()
//                +" Có " + resultDeleted+ " dòng log lỗi trong file trước khi lưu log");
//        return nativeQueryRepository.insertCardImportExcelTransferOrder(listEntity);
//    }


}
