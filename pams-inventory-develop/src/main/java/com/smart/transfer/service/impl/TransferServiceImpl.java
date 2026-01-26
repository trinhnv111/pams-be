package com.smart.transfer.service.impl;

import com.smart.common.enums.Status;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.transfer.mapper.TransferOrderMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.collections4.CollectionUtils;
import com.smart.disposal_usage.repository.NativeQueryRepository;
import com.smart.transfer.mapper.TransferOrderRequestMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.client.utils.Utils;
import com.smart.constants.Constant;
import com.smart.transfer.entity.*;
import com.smart.transfer.model.dto.*;
import com.smart.transfer.model.request.TransferDetailSearchRequest;
import com.smart.transfer.model.response.*;
import com.smart.transfer.repository.*;
import com.smart.transfer.repository.custom.TransferDetailRepositoryCustom;
import com.smart.transfer.repository.request.TransferWarehouseRepository;
import com.smart.transfer.service.TransferService;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;





@Slf4j
@Service
@RequiredArgsConstructor
public class TransferServiceImpl implements TransferService {

    private final TransferOrderRepository transferOrderRepository;
    private final TransferTransferDetailRepository transferDetailRepository;
    private final TransferCommodityTypeCategoryRepository typeCategoryRepository;
    private final TransferDetailRepositoryCustom transferDetailRepositoryCustom;
    private final TransferInventoryTagRepository inventoryTagRepository;
    private final TransferWhCommonRepository invCommonRepository;
    private final TransferWarehouseRepository warehouseRepository;
    private final TransferHistoryRepository transferHistoryRepository;
    private final DcTransferOrderRepository dcTransferOrderRepository;
    private final DcTransferDetailRepository dcTransferDetailRepository;
    private static final Random RANDOM = new Random();
    private final NativeQueryRepository nativeQueryRepository;
    private final DCTransferFacadeService dcTransferFacadeService;

    @Override
    public GeneralInfoResponse getGeneralInfo() {
        GeneralInfoResponse generalInfoResponse = new GeneralInfoResponse();

        List<TransferCommon> transferCardType = invCommonRepository.findAllByCommonType("CM008");
        if (CollectionUtils.isNotEmpty(transferCardType)) {
            List<InvCommonDto> lisTransferCardTypeDTO = transferCardType.stream()
                    .map(InvCommonDto::new)
                    .collect(Collectors.toList());
            generalInfoResponse.setTransferCardType(lisTransferCardTypeDTO);
        } else {
            generalInfoResponse.setTransferCardType(Collections.emptyList());
        }
//
//        List<TransferCommon> transferType = invCommonRepository.findAllByCommonType("CM001");
//        if (CollectionUtils.isNotEmpty(transferType)) {
//            List<InvCommonDto> lisTransferTypeDTO = transferType.stream()
//                    .map(InvCommonDto::new)
//                    .collect(Collectors.toList());
//            generalInfoResponse.setTransferType(lisTransferTypeDTO);
//        } else {
//            generalInfoResponse.setTransferType(Collections.emptyList());
//        }

        List<TransferCommon> transferBase = invCommonRepository.findAllByCommonType("CM002");
        if (CollectionUtils.isNotEmpty(transferBase)) {
            List<InvCommonDto> lisTransferBaseDTO = transferBase.stream()
                    .map(InvCommonDto::new)
                    .collect(Collectors.toList());
            generalInfoResponse.setTransferBase(lisTransferBaseDTO);
        } else {
            generalInfoResponse.setTransferBase(Collections.emptyList());
        }

        List<TransferWarehouse> fromWarehouseID = warehouseRepository.findAll();
        if (CollectionUtils.isNotEmpty(fromWarehouseID)) {
            List<InvWarehouseDTO> lisFromWarehouseIDDTO = fromWarehouseID.stream()
                    .map(InvWarehouseDTO::new)
                    .collect(Collectors.toList());
            generalInfoResponse.setWarehouseID(lisFromWarehouseIDDTO);
        } else {
            generalInfoResponse.setWarehouseID(Collections.emptyList());
        }

        return generalInfoResponse;
    }



    //done
    @Override
    public void saveInventoryTags(boolean create, List<TransferDetailDTO> input) {
//        if (CollectionUtils.isEmpty(input)) {
//            return;
//        }
//        List<Integer> allIds = input.stream()
//                .filter(ob -> ob.getIdTransferDetailSaveInTag() != null)
//                .flatMap(ob -> parseIds(ob.getIdTransferDetailSaveInTag()).stream())
//                .toList();
//
//        Set<Integer> uniqueIds = new HashSet<>();
//        for (Integer id : allIds) {
//            if (!uniqueIds.add(id)) {
//                throw new ApplicationException("ID thẻ " + id + " chứa giá trị trùng lặp trong danh sách");
//            }
//        }
//
//        input.forEach(ob -> {
//            if (ob.getIdTransferDetailSaveInTag() == null) {
//                return;
//            }
//            List<Integer> numberList = parseIds(ob.getIdTransferDetailSaveInTag());
//            if (CollectionUtils.isEmpty(numberList)) {
//                return;
//            }
//            TransferTransferDetail transferDetail = transferDetailRepository.findById(ob.getId()).orElse(null);
//            if (transferDetail == null) {
//                return;
//            }
//            if (create) {
//                List<TransferTransferDetail> listTransferDetail = transferDetailRepository.findAllByTransferOrderAndDeleted(transferDetail.getTransferOrder(), 0);
//                numberList.forEach(tag -> {
//                    listTransferDetail.forEach(item -> {
//                        if (inventoryTagRepository.existsByTransferDetailsIdAndTag(item, tag)) {
//                            throw new ApplicationException("ID thẻ " + tag + " đã tồn tại");
//                        }
//                    });
//                });
//                createInventoryTags(numberList, transferDetail);
//            } else {
//                updateInventoryTags(numberList, transferDetail);
//            }
//        });
    }

    //done
    private List<Integer> parseIds(String idTransferDetailSaveInTag) {
        try {
            return Arrays.stream(idTransferDetailSaveInTag.split(","))
                    .map(String::trim)
                    .map(Integer::parseInt)
                    .toList();
        } catch (NumberFormatException e) {
            throw new ApplicationException("Trường 'ID thẻ' không đúng định dạng, tất cả các giá trị phải là số nguyên phân cách bằng dấu ','");
        }
    }



    //done
    @Override
    public GeneralInfoDetailResponse getDetailTransferOrder(Integer id) {
        if (id == null) {
            throw new ApplicationException("id không được để trống");
        }
        TransferTransferOrder transferOrder = transferOrderRepository.findById(id).orElse(null);
        if (transferOrder == null) {
            throw new ApplicationException("transfer order không tồn tại");
        } else {
            GeneralInfoDetailResponse generalInfoDetailResponse = new GeneralInfoDetailResponse();
            invCommonRepository.findTransferCommonByCommonCode(transferOrder.getTransferCardType()).ifPresent(item -> {
                generalInfoDetailResponse.setTransferCardTypeId(item.getId());
            });
            invCommonRepository.findTransferCommonByCommonCode(transferOrder.getTransferType()).ifPresent(item -> {
                generalInfoDetailResponse.setTransferTypeId(item.getId());
            });
            invCommonRepository.findTransferCommonByCommonCode(transferOrder.getTransferBase()).ifPresent(item -> {
                generalInfoDetailResponse.setTransferBaseId(item.getId());
            });
            generalInfoDetailResponse.setTransferReason(transferOrder.getTransferReason());
            generalInfoDetailResponse.setFromWarehouseID(transferOrder.getFromWarehouseId());
            generalInfoDetailResponse.setToWarehouseID(transferOrder.getToWarehouseId());
            generalInfoDetailResponse.setOrganizationName(transferOrder.getOrganizationName());
            generalInfoDetailResponse.setCreatedDTG(transferOrder.getCreatedDTG());
            return generalInfoDetailResponse;
        }
    }

    //done
    @Override
    public List<CommodityTypeDTO> findAllCommodityType() {
        List<TransferCommodityTypeCategory> list = typeCategoryRepository.findAllByLevel(3);
        List<CommodityTypeDTO> listResponse = new ArrayList<>();
        if (list != null) {
            listResponse = list.stream()
                    .map(CommodityTypeDTO::new)
                    .collect(Collectors.toList());
        }
        return listResponse;
    }

    //done
    @Override
    public List<CommodityTypeDTO> commodityTypeSearch(String breadCrumbCode) {
        List<TransferCommodityTypeCategory> list = typeCategoryRepository.findAllByBreadCrumbCodeContaining(breadCrumbCode);
        List<CommodityTypeDTO> listResponse = new ArrayList<>();
        if (list != null) {
            listResponse = list.stream()
                    .map(CommodityTypeDTO::new)
                    .collect(Collectors.toList());
        }
        return listResponse;
    }

    //done
    @Override
    public TransferTransferDetail saveTransferDetail(boolean importFile, Integer id, List<CommodityTypeDTO> input) {
        TransferTransferOrder transferOrder = transferOrderRepository.findById(id).orElse(null);
        if (transferOrder == null) {
            throw new ApplicationException("transfer Order không tồn tại");
        }
        TransferTransferDetail transferReturn = null;
        if (CollectionUtils.isNotEmpty(input)) {
            for (CommodityTypeDTO item : input) {
                if (item != null) {
                    int value = Integer.parseInt(item.getQuantity());
                    if (value > 0) {
                        TransferCommodityTypeCategory commodityTypeCategoryEntity = typeCategoryRepository
                                .findById(item.getId()).orElse(null);

                        if (commodityTypeCategoryEntity == null) {
                            throw new ApplicationException("commodity type category không tồn tại");
                        }
                        TransferTransferDetail detail = transferDetailRepository.
                                findFirstByTransferOrderAndCommodityTypeCategoryIdAndDeleted(transferOrder.getTransferOrderId(),
                                        commodityTypeCategoryEntity, Constant.NO_DELETE).orElse(null);
                        if (detail != null) {
                            if (importFile) {
                                detail.setQuantityOrder(value + detail.getQuantityOrder());
                            } else {
                                detail.setQuantityOrder(value);
                            }
                            detail.setUpdatedBy(Utils.currentUserId());
                            detail.setUpdatedDTG(LocalDateTime.now());
                            transferReturn = transferDetailRepository.save(detail);
                        } else {
                            TransferTransferDetail transferDetail = TransferTransferDetail
                                    .builder()
//                                    .transferOrder(transferOrder)
//                                    .commodityTypeCategoryId(commodityTypeCategoryEntity)
                                    .quantityOrder(value)
                                    .createdDTG(LocalDateTime.now())
                                    .createdBy(Utils.currentUserId())
                                    .deleted(0)
                                    .status(1)
                                    .build();
                            transferReturn = transferDetailRepository.save(transferDetail);
                        }
                    }
                }
            }
        }
        return transferReturn;
    }

    @Override
    public Page<TransferDetailDTO> getAllTransferDetails(Integer id, Pageable pageable) {
        Page<TransferTransferDetail> results = transferDetailRepository.findAllByCommodityTypeCategoryIdWithPagination(id, pageable);
        List<TransferDetailDTO> list = new ArrayList<>();
        results.forEach(item -> {
            StringBuilder builder = new StringBuilder();
//            List<TransferInventoryTag> listInventory = inventoryTagRepository.findAllByTransferDetailsIdAndDeleted(item, 0);
            List<TransferInventoryTag> listInventory= new ArrayList<>();
            builder.append(listInventory.stream()
                    .map(TransferInventoryTag::getTag)
                    .map(String::valueOf)
                    .collect(Collectors.joining(", ")));
            list.add(new TransferDetailDTO(item, builder.toString()));
        });
        return new PageImpl<>(list, pageable, results.getTotalElements());
    }

    @Override
    public Page<InvHistoryDTO> getListHistory(Long id, Pageable pageable) {
        ///  24/04/2025 BUG-C0425-0248 BEGINNNNN
        var response = transferOrderRepository.findByTransferOrderIdAndDeleted(Math.toIntExact(id), 0);
        if (response.isEmpty()) {
            throw new ApplicationException(I18n.RECORD_NOT_EXITS);
        }
        ///  24/04/2025 BUG-C0425-0248 ENDDDDDDDD

        Page<TransferHistory> findAll = transferHistoryRepository.findAllHistory(id, pageable);
        List<InvHistoryDTO> results = findAll.stream()
                .map(InvHistoryDTO::new)
                .collect(Collectors.toList());

        return new PageImpl<>(results, pageable, findAll.getTotalElements());
    }

    @Override
    public Page<InvHistoryDTO> getListHistoryForDc(Long id, Pageable pageable) {
        Page<TransferHistory> findAll = transferHistoryRepository.findAllHistoryForDc(id, pageable);
        List<InvHistoryDTO> results = findAll.stream()
                .map(InvHistoryDTO::new)
                .collect(Collectors.toList());

        return new PageImpl<>(results, pageable, findAll.getTotalElements());
    }

    @Override
    public void deleteTransfer(Integer id) {
        TransferTransferDetail transferDetail = transferDetailRepository.findById(id).orElse(null);
        if (transferDetail != null) {
            transferDetail.setDeleted(1);
            transferDetailRepository.save(transferDetail);
        }
    }

    private List<ImportFileDTO> readFile(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            List<ImportFileDTO> dtoList = new ArrayList<>();

            int physicalRowCount = sheet.getPhysicalNumberOfRows();
            for (int i = 1; i < physicalRowCount; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                Integer stt = getIntegerCellValue(row.getCell(0));
                String tenHHVTCap2 = getStringCellValue(row.getCell(1));
                Integer soLuongDeNghi = getIntegerCellValue(row.getCell(2));
                String idTheString = getStringCellValue(row.getCell(3));

                if (stt == null && tenHHVTCap2 == null && soLuongDeNghi == null && idTheString == null) {
                    break;
                }

                ImportFileDTO dto = new ImportFileDTO(tenHHVTCap2, soLuongDeNghi, idTheString);
                dtoList.add(dto);
            }

            return dtoList;

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Có lỗi xảy ra khi đọc file Excel: " + e.getMessage());
        }
    }

    private Integer getIntegerCellValue(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return null;
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return (int) cell.getNumericCellValue();
        }
        return null;
    }

    private String getStringCellValue(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return null;
        }
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue();
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return String.valueOf((int) cell.getNumericCellValue());
        }
        return null;
    }
    //huydq_16_04_25
//    @Override
//    public InputStream importFileExcel(Integer id, MultipartFile file) throws IOException {
//        TransferTransferOrder transferOrder = transferOrderRepository.findById(id).orElse(null);
//        if (Objects.isNull(transferOrder)) {
//            throw new ApplicationException("Không tìm thấy thông tin phiếu nhập kho, vui lòng thao tác lại");
//        }
//        if (!isFileSizeValid(file)) {
//            throw new ApplicationException("Dung lượng file không quá 3MB");
//        }
//        if (!isFileFormatValid(file)) {
//            throw new ApplicationException("File import không đúng format");
//        }
//        List<ImportFileDTO> readFile = readFile(file);
//        validateFileData(readFile);
//        boolean checkCreate = true;
//        List<TransferDetailDTO> input = new ArrayList<>();
//        for (ImportFileDTO item : readFile) {
//            String breadCrumbCode = "51 > 51100 > " + item.getTenHHVTCap2();
//            TransferCommodityTypeCategory commodityType = typeCategoryRepository.findByBreadCrumbCode(breadCrumbCode);
//            if (commodityType == null) {
//                throw new ApplicationException("Không tìm thấy loại hàng với mã: " + item.getTenHHVTCap2());
//            } else {
//                TransferTransferDetail transferDetail = transferDetailRepository
//                        .findFirstByTransferOrderAndCommodityTypeCategoryIdAndDeleted(transferOrder.getTransferOrderId(), commodityType, Constant.NO_DELETE).orElse(null);
//                if (transferDetail != null) {
//                    boolean check = transferDetail.getQuantityOrder().equals(item.getSoLuongDeNghi());
//                    if (!check) {
//                        updateTransferDetail(transferDetail, item.getSoLuongDeNghi());
//                        if (item.getIdThe() != null) {
//                            TransferDetailDTO detailDTO = new TransferDetailDTO(transferDetail, item.getIdThe());
//                            input.add(detailDTO);
//                        }
//                    } else {
//                        if (item.getIdThe() != null) {
//                            TransferDetailDTO detailDTO = new TransferDetailDTO(transferDetail, item.getIdThe());
//                            input.add(detailDTO);
//                            checkCreate = false;
//                        }
//                    }
//                } else {
//                    CommodityTypeDTO detailDTO = new CommodityTypeDTO(commodityType, item.getSoLuongDeNghi());
//                    TransferTransferDetail detail = saveTransferDetail(true, id, List.of(detailDTO));
//                    TransferDetailDTO dto = new TransferDetailDTO(detail, item.getIdThe());
//                    input.add(dto);
//                }
//            }
//        }
//        if (CollectionUtils.isNotEmpty(input)) {
//            saveInventoryTags(checkCreate, input);
//        }
//        return null;
//    }

//    private void updateTransferDetail(TransferTransferDetail transferDetail, Integer quantity) {
//        transferDetail.setQuantityOrder(quantity + transferDetail.getQuantityOrder());
//        transferDetail.setUpdatedBy(Utils.currentUserId());
//        transferDetail.setUpdatedDTG(LocalDateTime.now());
//        transferDetailRepository.save(transferDetail);
//    }
    //huydq_16_04_25

//    public InputStream downloadErrorFile(MultipartFile file, List<String> errors) throws IOException {
//        try (InputStream inputStream = file.getInputStream()) {
//            Workbook workbook = new XSSFWorkbook(inputStream);
//            Sheet sheet = workbook.getSheetAt(0);
//
//
//            int errorIndex = 0;
//            for (int i = 0; i < sheet.getPhysicalNumberOfRows(); i++) {
//                Row row = sheet.getRow(i);
//                if (row != null && errors.size() > errorIndex) {
//                    String errorMessage = errors.get(errorIndex);
//                    Cell errorCell = row.createCell(row.getPhysicalNumberOfCells());
//                    errorCell.setCellValue(errorMessage);
//                    errorIndex++;
//                }
//            }
//
//            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//            workbook.write(byteArrayOutputStream);
//            byteArrayOutputStream.flush();
//
//            return new ByteArrayInputStream(byteArrayOutputStream.toByteArray());
//        }
//    }

    private boolean isFileSizeValid(MultipartFile file) {
        return file.getSize() <= 3 * 1024 * 1024;  // 3MB
    }

    private boolean isFileFormatValid(MultipartFile file) {
        String filename = file.getOriginalFilename();
        return filename != null && (filename.endsWith(".xlsx") || filename.endsWith(".xls"));
    }

    private void validateFileData(List<ImportFileDTO> data) {
        Map<String, Set<Integer>> breadcrumbCodeLines = new HashMap<>();
        Set<Integer> allParsedIds = new HashSet<>();
        Map<Integer, Set<Integer>> idLineMap = new HashMap<>();
        for (int i = 0; i < data.size(); i++) {
            ImportFileDTO item = data.get(i);
            String breadcrumbCode = item.getTenHHVTCap2();

            breadcrumbCodeLines.putIfAbsent(breadcrumbCode, new HashSet<>());
            breadcrumbCodeLines.get(breadcrumbCode).add(i + 1);


            if (item.getSoLuongDeNghi() == null) {
                throw new ApplicationException("Dòng " + (i + 1) + " Số lượng đề nghị không được để trống");
            }
            try {
                String soLuongDeNghiStr = item.getSoLuongDeNghi().toString();
                Integer quantity = Integer.parseInt(soLuongDeNghiStr);
                if (quantity <= 0) {
                    throw new ApplicationException("Dòng " + (i + 1) + " Số lượng đề nghị phải lớn hơn 0");
                }
            } catch (NumberFormatException e) {
                throw new ApplicationException("Trường 'Số lượng đề nghị' không đúng định dạng");
            }

            if (item.getIdThe() != null && !item.getIdThe().isEmpty()) {
                try {
                    List<Integer> parsedIds = parseIds(item.getIdThe());  // Parse the IDs from the string
                    for (Integer id : parsedIds) {
                        if (allParsedIds.contains(id)) {
                            Set<Integer> duplicateLines = idLineMap.get(id);
                            String duplicateLineStr = String.join(", ", duplicateLines.stream().map(String::valueOf).toArray(String[]::new));
                            throw new ApplicationException("ID thẻ " + id + " bị trùng tại các dòng: " + duplicateLineStr + " và dòng " + (i + 1));
                        } else {
                            allParsedIds.add(id);
                            idLineMap.putIfAbsent(id, new HashSet<>());
                            idLineMap.get(id).add(i + 1);
                        }
                    }
                } catch (ApplicationException e) {
                    throw new ApplicationException("Dòng " + (i + 1) + ": " + e.getMessage());
                }
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransferDetailGeneralInformationDTO> search(TransferDetailSearchRequest request) {
        log.info("Begin search GoodsReceiptNoteDetail with request: {}", request);
        try {
            return transferDetailRepositoryCustom.search(request);
        } catch (Exception e) {
            log.error("Error while searching GoodsReceiptNoteDetail: ", e);
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }

    @Override
    public TransferOrderGeneralInformationDTOCustom getGeneralInformationById(Integer id) {
        try {
            var datadb =  transferOrderRepository
                    .findTransferGeneralInformationById(id);
            var result = TransferOrderMapper.INSTANCE.toCustom(datadb);
            return result;
        } catch (Exception e) {
            log.error("Error while getGeneralInformationById : ", e);
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }

    //done
    @Override
    @Transactional(readOnly = true)
    public byte[] exportExcel(Integer transferOrderId, String searchText, Boolean status) {
        log.info("Begin export excel TransferDetail with transferOrderId: {}, searchText: {}", transferOrderId, searchText);
        System.setProperty("java.awt.headless", "true");
        try (Workbook workbook = new XSSFWorkbook()) {
            TransferDetailSearchRequest request = TransferDetailSearchRequest.builder()
                    .transferOrderId(transferOrderId)
                    .searchText(searchText)
                    .build();
            Page<TransferDetailGeneralInformationDTO> details = search(request);
            Sheet sheet = workbook.createSheet("Danh sách điều chuyển");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            Row headerRow = sheet.createRow(0);
            List<String> headersList = new ArrayList<>(Arrays.asList(
                    "STT",
                    "Mã HHVT",
                    "Tên HHVT cấp 2",
                    "Số lượng đề nghị"
            ));

            if (Boolean.TRUE.equals(status)) {
                headersList.add("Số lượng tồn kho");
            }
            headersList.add("ID thẻ (nếu có)");

            String[] headers = headersList.toArray(new String[0]);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            CellStyle wrapStyle = workbook.createCellStyle();
            wrapStyle.cloneStyleFrom(dataStyle);
            wrapStyle.setWrapText(true);

            int rowNum = 1;
            for (TransferDetailGeneralInformationDTO detail : details.getContent()) {
                Row row = sheet.createRow(rowNum++);

                int colIndex = 0;
                row.createCell(colIndex++).setCellValue(rowNum - 1);
                row.createCell(colIndex++).setCellValue(detail.getBreadCrumbCode() != null
                        ? detail.getBreadCrumbCode() : "");
                row.createCell(colIndex++).setCellValue(detail.getName() != null ? detail.getName() : "");
                row.createCell(colIndex++).setCellValue(detail.getQuantityOrder() != null
                        ? detail.getQuantityOrder() : 0);

                if (Boolean.TRUE.equals(status)) {
                    row.createCell(colIndex++).setCellValue(detail.getQuantityInventory() != null
                            ? detail.getQuantityInventory() : 0);
                }

                Cell tagCell = row.createCell(colIndex);
                String tagString = detail.getInventoryTag() != null ?
                        detail.getInventoryTag().stream()
                                .map(String::valueOf)
                                .collect(Collectors.joining(", "))
                        : "";
                tagCell.setCellValue(tagString);
                tagCell.setCellStyle(wrapStyle);

                for (int i = 0; i < colIndex; i++) {
                    row.getCell(i).setCellStyle(dataStyle);
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            int tagColumnIndex = headers.length - 1;
            int tagColumnWidth = sheet.getColumnWidth(tagColumnIndex);
            if (tagColumnWidth > 15000) {
                sheet.setColumnWidth(tagColumnIndex, 15000);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();

        } catch (Exception e) {
            log.error("Error while exporting excel: ", e);
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }

    @Override
    @Transactional
    public void deleteTransferOrder(Integer id) {
        try {
            TransferTransferOrder transferOrder = transferOrderRepository.findById(id)
                    .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS));

            transferOrderRepository.markOrderAsDeleted(id);

            transferDetailRepository.markDetailsAsDeleted(id);


            log.info("Deleted transfer order with ID: {}", id);

        } catch (Exception e) {
            log.error("Error when deleting transfer order: {}", e.getMessage(), e);
            throw new ApplicationException("Error when deleting transfer order");
        }
    }

    @Override
    @Transactional
    public void cancelTransferOrder(Integer id) {
        try {
            TransferTransferOrder transferOrder =  transferOrderRepository.findById(id)
                    .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS));

            ///  15/05/2025 BUG-C0425-0249 BEGINNNNN
            if(
                    !Objects.equals(transferOrder.getStatus(), Constant.TransferStatus.NEW.getId())
                            && !Objects.equals(transferOrder.getStatus(), 3)
            ) {
                throw new ApplicationException("Trạng thái bản ghi không được phép hủy");

            }
            ///  15/05/2025 BUG-C0425-0249 ENDDDD

            transferOrderRepository.markOrderAsStatus(13, id);

            transferDetailRepository.markDetailsAsStatus(13, id);
            String action = "Hủy phiếu đề nghị";
            Integer status =  13;
            createTransferHistory(transferOrder.getCode(), action,status);

            log.info("Cancel transfer order with ID: {}", id);

        } catch (Exception e) {
            log.error("Error when cancelling transfer order: {}", e.getMessage(), e);
            throw new ApplicationException("Error when cancelling transfer order");
        }
    }
    @Override
    @Transactional
    public void sendTCKTTransfer(Integer id) {
        try {
            TransferTransferOrder transferOrder =  transferOrderRepository.findById(id)
                    .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS));

            ///  15/05/2025 BUG-C0425-0249 BEGINNNNN
            if(!Objects.equals(transferOrder.getStatus(), 5)
            ) {
                throw new ApplicationException("Trạng thái bản ghi không hợp lệ");

            }
            ///  15/05/2025 BUG-C0425-0249 ENDDDD

            transferOrderRepository.markOrderAsStatus(4,id);

            transferDetailRepository.markDetailsAsStatus(4, id);
            String action = "Chờ KTV HO xử lí";
            Integer status =  4;
            createTransferHistory(transferOrder.getCode(), action,status);

            log.info("Cancel transfer order with ID: {}", id);

        } catch (Exception e) {
            log.error("Error when cancelling transfer order: {}", e.getMessage(), e);
            throw new ApplicationException("Error when cancelling transfer order");
        }
    }
    @Override
    @Transactional
    public void cancelTransferOrderDc(Integer id) {
        try {
            TransferDCTransferOrder dcTransferOrder =  dcTransferOrderRepository.findById(id)
                    .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS));

            ///  24/04/2025 BUG-C0425-0249 BEGINNNNN
            if(dcTransferOrder.getStatus() != 1
                    && dcTransferOrder.getStatus() != 3) {
                throw new ApplicationException("Trạng thái bản ghi không được hủy");
            }
            ///  24/04/2025 BUG-C0425-0249 ENDDDDDD
            dcTransferOrderRepository.markOrderAsStatus(13, id);

            dcTransferDetailRepository.markDetailsAsStatus(13, id);

            String action = "Hủy phiếu điều chuyển";
            Integer status =  13;
            createTransferHistory(dcTransferOrder.getCode(), action,status);
            log.info("Cancel transfer order with ID: {}", id);

        } catch (Exception e) {
            log.error("Error when cancelling transfer order: {}", e.getMessage(), e);
            throw new ApplicationException("Error when cancelling transfer order");
        }
    }
    @Override
    @Transactional
    public void sendTCKTTransferDC(Integer id) {
        try {
            TransferDCTransferOrder dcTransferOrder =  dcTransferOrderRepository.findById(id)
                    .orElseThrow(() -> new ApplicationException(I18n.RECORD_NOT_EXITS));

            ///  24/04/2025 BUG-C0425-0249 BEGINNNNN
            if(dcTransferOrder.getStatus() !=  5) {
                throw new ApplicationException("Trạng thái bản ghi không hợp lệ");
            }
            ///  24/04/2025 BUG-C0425-0249 ENDDDDDD
            dcTransferOrderRepository.markOrderAsStatus(4, id);

            dcTransferDetailRepository.markDetailsAsStatus(4,id);

            String action = "Chờ KTV HO xử lí";
            Integer status =  4;
            createTransferHistory(dcTransferOrder.getCode(), action,status);
            log.info("Cancel transfer order with ID: {}", id);

        } catch (Exception e) {
            log.error("Error when cancelling transfer order: {}", e.getMessage(), e);
            throw new ApplicationException("Error when cancelling transfer order");
        }
    }

    @Override
    public TransferOrderDTO getTransferOrderDTOById(Integer transferOrderId) {
        if (Objects.isNull(transferOrderId)) {
            return new TransferOrderDTO();
        }
        var entity = transferOrderRepository.findByTransferOrderId(transferOrderId);
        var result = TransferOrderRequestMapper.INSTANCE.toDto(entity);
        return result;
    }

    @Override
    public TransferOrderDTO startLuongDCNgam(Integer transferOrderId, HttpServletRequest httpRequest) {
        TransferTransferOrder transferOrders = transferOrderRepository.findByTransferOrderIdAndDeleted(transferOrderId,
                GlobalConstant.NOT_DELETE).orElseThrow(() -> new ArithmeticException("Không thấy phiếp đề nghị ID "
                + transferOrderId));
        if (!GlobalConstant.COMMON_CODE_DC_TRONG_DON_VI.equalsIgnoreCase(transferOrders.getTransferType())) {
            throw new ApplicationException("Chỉ lệnh điều chuyển trong đơn vị mới được khởi tạo luồng Điều Chuyển Ngầm");
        } else if (GlobalConstant.STATUS_TAO_MOI != transferOrders.getStatus()
                && GlobalConstant.STATUS_DON_VI_TU_CHOI != transferOrders.getStatus()) {
            throw new ApplicationException("Trạng thái phiếu không được khởi tạo luồng Điều Chuyển Ngầm");
        } else if (GlobalConstant.TRANG_THAI_DIEU_CHUYEN_NGAM_DANG_XU_LY
                .equals(transferOrders.getStatusSendApproval())) {
            throw new ApplicationException("Lệnh đang được xử lý khởi tạo luồng Điều Chuyển Ngầm");
        }
        transferOrders.setStatusSendApproval(GlobalConstant.TRANG_THAI_DIEU_CHUYEN_NGAM_DANG_XU_LY);
        transferOrders.setLogErrorCreateDcTransfer(null);
        transferOrderRepository.saveAndFlush(transferOrders);

        log.info("TransferServiceImpl : Bắt đầu tạo lệnh điều chuyển ngầm từ đề nghị -> ID lệnh Đề nghị " + transferOrderId);
        String token = httpRequest.getHeader("Authorization");
        String resourceCode = httpRequest.getHeader("resourceCode");
        String resourceId = httpRequest.getHeader("resourceId");
        String clientMessageId = httpRequest.getHeader("clientMessageId");
        dcTransferFacadeService.startDCTransfer(transferOrderId, token, resourceCode,
                resourceId, clientMessageId, Utils.currentUserId(),
                Status.TAO_DIEU_CHUYEN_NGAM.getValue());

        return TransferOrderRequestMapper.INSTANCE.toDto(transferOrders);
    }

    @Override
    public List<AccessoryDTO> getCommodityAccessories(Integer transferOrderId) {
        log.info("Getting accessories for transfer order ID: {}", transferOrderId);
        try {
            return transferDetailRepository.findAccessoryDetails(transferOrderId);
        } catch (Exception e) {
            log.error("Error while getting accessories: ", e);
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }

    @Override
    public List<InventoryContractDTO> getInventoryContracts(Integer transferDetailId) {
        log.info("Getting accessories for transfer order ID: {}", transferDetailId);
        try {
            return transferDetailRepository.findInventoryContracts(transferDetailId);
        } catch (Exception e) {
            log.error("Error while getting accessories: ", e);
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }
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
}
