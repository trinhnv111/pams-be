package com.smart.warehouse_return.services.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.client.utils.Utils;
import com.smart.constants.Constant;
import com.smart.common.enums.Status;
import com.smart.common.rest_client.model.response.AdmEmpDTO;
import com.smart.common.utils.UserUtils;
import com.smart.disposal_usage.model.constant.Excel;
import com.smart.warehouse_return.entity.*;
import com.smart.warehouse_return.model.dto.*;
import com.smart.warehouse_return.model.request.ReturnReceiptDetailSearchRequest;
import com.smart.warehouse_return.model.request.ReturnReceiptRequest;
import com.smart.warehouse_return.model.response.ReturnReceiptResponse;
import com.smart.warehouse_return.repository.*;
import com.smart.warehouse_return.repository.custom.RrReturnReceiptDetailRepositoryCustom;
import com.smart.warehouse_return.repository.custom.RrReturnReceiptRepositoryCustom;
import com.smart.warehouse_return.services.RrReturnReceiptService;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RrReturnReceiptServiceImpl implements RrReturnReceiptService {
    final RrReturnReceiptRepository returnReceiptRepository;
    final RrInventoryRepository inventoryRepository;
    final RrCommodityTypeCategoryRepository commodityTypeCategoryRepository;
    final RrAssignmentRepository assignmentRepository;
    final RrGoodsReceiptNoteDetailRepository goodsReceiptNoteDetailRepository;
    final RrCommonRepository rrCommonRepository;
    final RrWarehouseRepository rrWarehouseRepository;
    final RrReturnReceiptDetailRepository rrReturnReceiptDetailRepository;
    final RrReturnReceiptRepositoryCustom returnReceiptRepositoryCustom;
    final RrInventoryRepository rrInventoryRepository;
    final RrReturnReceiptDetailRepositoryCustom rrReturnReceiptDetailRepositoryCustom;
    final RrTransferDetailRepository rrTransferDetailRepository;
    final RrDisposalUsageDetailRepository rrDisposalUsageDetailRepository;
    final RrTransferOrderRepository rrTransferOrderRepository;
    final RrTransferInventoryContractRepository rrTransferInventoryContractRepository;
    final RrReturnReceiptRepository rrReturnReceiptRepository;
    final RrDisposalUsageOrderRepository rrDisposalUsageOrderRepository;
    final RrHistoryRepository rrHistoryRepository;
    final RrInventoryTagRepository rrInventoryTagRepository;
    static final Random RANDOM = new Random();
    final UserUtils userUtils;     //huydq - SSV - 21/05
    static final String DEFAULT_FULL_NAME = "Lỗi Pams-Admin";
    @Override
    public ReturnReceiptSaveDTO findGeneraInformation() {
        ReturnReceiptSaveDTO returnReceiptSaveDTO = new ReturnReceiptSaveDTO();

        List<WarehouseSaveDTO> warehouseSaveList = rrWarehouseRepository.findAll().stream()
                .map(warehouse -> {
                    WarehouseSaveDTO warehouseSaveDTO = new WarehouseSaveDTO();
                    warehouseSaveDTO.setId(warehouse.getWarehouseId());
                    warehouseSaveDTO.setWarehouseCode(warehouse.getCode());
                    warehouseSaveDTO.setWarehouseName(warehouse.getName());
                    return warehouseSaveDTO;
                })
                .toList();

        returnReceiptSaveDTO.setWarehouseSaveList(warehouseSaveList);

        List<CommonSaveDTO> commonSaveList = rrCommonRepository.findAll().stream()
                .map(common -> {
                    CommonSaveDTO commonSaveDTO = new CommonSaveDTO();
                    commonSaveDTO.setId(common.getId());
                    commonSaveDTO.setCommonCode(common.getCommonCode());
                    commonSaveDTO.setCommonName(common.getCommonName());
                    commonSaveDTO.setCommonType(common.getCommonType());
                    return commonSaveDTO;
                })
                .filter(commonSaveDTO -> Objects.equals(commonSaveDTO.getCommonType(), "CM011"))
                .toList();

        returnReceiptSaveDTO.setCommonSaveList(commonSaveList);

        return returnReceiptSaveDTO;
    }


    private ReturnReceiptResponse.CustomErrorResponse formatErrorMessage(String tagReturn, Integer commodityTypeCategoryId) {
        var a = commodityTypeCategoryRepository.findById(commodityTypeCategoryId).orElseThrow(() -> new ApplicationException("NOT_FOUND"));
        var stringErr = String.format("%s - %s - %s chưa được xuất khỏi kho", tagReturn, a.getCode(), a.getName());
        ReturnReceiptResponse.CustomErrorResponse response = new ReturnReceiptResponse.CustomErrorResponse();
        response.setErrorMsg(stringErr);
        return response;
    }

    private ReturnReceiptResponse.CustomErrorResponse formatErrorMessage2(Integer commodityTypeCategoryId) {
        var a = commodityTypeCategoryRepository.findById(commodityTypeCategoryId).orElseThrow(() -> new ApplicationException("NOT_FOUND"));
        var stringErr = String.format("%s - %s chưa được xuất khỏi kho", a.getCode(), a.getName());
        ReturnReceiptResponse.CustomErrorResponse response = new ReturnReceiptResponse.CustomErrorResponse();
        response.setErrorMsg(stringErr);
        return response;
    }

    @Override
    public List<RrCommodityTypeCategory> findAllByLevel(Integer warehouseId) {
        return commodityTypeCategoryRepository.findAllByLevelAndDeleted(3, 0, warehouseId);
    }

    /**
     * Tìm kiếm và tìm kiếm nâng cao
     *
     * @param req
     * @return
     */
    @Override
    public Page<ReturnReceiptDto> search(ReturnReceiptRequest req) {
        Page<ReturnReceiptDto> result = returnReceiptRepositoryCustom.search(req);
        result.forEach(returnReceiptDto -> {
            returnReceiptDto
                    .setStatusName(Status.fromValue(returnReceiptDto.getStatus())
                            .getDescription());
        });
        return result;
    }

    //huydq - SSV - 22/04 - begin
    @Override
    public ReturnReceiptGeneralInformationProjection getGeneralInformationById(Integer id) {
        try {
            Optional<RrReturnReceipt> returnReceipt = returnReceiptRepository.
                    findByIdAndDeleted(id,0);
            if(returnReceipt.isEmpty()){
                throw new ApplicationException("Không tìm thấy phiếu tái nhập");
            }
            return returnReceiptRepository
                    .findReturnReceiptGeneralInformationById(id);
        } catch (Exception e) {
            log.error("Error while getGeneralInformationById : ", e);
            throw new ApplicationException("Không tìm thấy phiếu tái nhập");
        }
    }
    //huydq - SSV - 22/04 - end


    @Override
    public Page<ReturnReceiptDetailDto> searchDetail(ReturnReceiptDetailSearchRequest request) {
        log.info("Begin search GoodsReceiptNoteDetail with request: {}", request);
        try {
            return rrReturnReceiptDetailRepositoryCustom.search(request);
        } catch (Exception e) {
            log.error("Error while searching GoodsReceiptNoteDetail: ", e);
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }

    //huydq - SSV - 22/04 - begin
    //BUG-B0425-0142,BUG-C0425-0244
    @Override
    @Transactional
    public void updateStatus(Long Id, int Status) {
        try {
            RrReturnReceipt returnReceipt = returnReceiptRepository.findByIdAndDeleted(Math.toIntExact(Id),0).orElseThrow(()
                    -> new ApplicationException("Không tìm thấy phiếu tái nhập"));

            if(Status == 13) {
                List<Integer> allowedStatuses = Arrays.asList(1, 3, 5, 7, 11);
                if (!allowedStatuses.contains(returnReceipt.getStatus())) {
                    throw new ApplicationException("Trạng thái phiếu tái nhập không hợp lệ");
                }
                String action = "Hủy đơn tái nhập";
                Integer status =  13;
                createTransferHistory(returnReceipt.getCode(), action,status);
                int updateStatus = returnReceiptRepository.updateStatus(Id, Status);
                if (updateStatus == 0) {
                    throw new ApplicationException("No record updated for ID: " + Id);
                }
            }
            if(Status == 4) {
                String action1 = "Chờ KTV HO xử lý";
                Integer status1 =  4;
                createTransferHistory(returnReceipt.getCode(), action1,status1);
                processAfterSubmitForApproval(Math.toIntExact(Id));
                int updateStatus = returnReceiptRepository.updateStatus(Id, Status);
                if (updateStatus == 0) {
                    throw new ApplicationException("No record updated for ID: " + Id);
                }
            }
//            else {
//                throw new ApplicationException("Trạng thái không hợp lệ");
//
//            }
        } catch (Exception e) {
            log.error("Error updating status for ID: {}", Id, e);
            throw new ApplicationException(e.getMessage());
        }
    }
    protected void processAfterSubmitForApproval(Integer returnReceiptId) {
        // Lấy thông tin phiếu trả kho
        RrReturnReceipt returnReceipt = rrReturnReceiptRepository.findById(returnReceiptId)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu trả kho với ID: " + returnReceiptId));

        // Lấy tất cả chi tiết của phiếu trả kho
        List<RrReturnReceiptDetail> receiptDetails = rrReturnReceiptDetailRepository.findByReturnReceiptIDAndDeleted(
                returnReceiptId,0);
        if(Objects.equals(returnReceipt.getTypeID(), "CM013.001")){
            for (RrReturnReceiptDetail detail : receiptDetails) {
                processWithTagId(detail);
            }
        }
        else {
            for (RrReturnReceiptDetail detail : receiptDetails) {
                processWithoutTagId(detail);
            }
        }
        log.info("Đã xử lý logic sau khi trình phê duyệt cho phiếu trả kho ID: {}", returnReceiptId);
    }

    //Xử lý chi tiết có ID thẻ
    private void processWithTagId(RrReturnReceiptDetail detail) {
        String tagId = detail.getTagReturn();
        Integer warehouseId = rrWarehouseRepository.findWarehouseIdByGlCode(detail.getGlCode());
        // 1. Tạo mới bản ghi inventory
        RrInventory newInventory = new RrInventory();
        newInventory.setCommodityTypeCategoryID(detail.getCommodityTypeCategoryID());
        newInventory.setWareHouseID(warehouseId);
        newInventory.setCommodityCodeL2(detail.getCommodityCode());
        newInventory.setQuantity(1); // Một thẻ tương ứng với 1 sản phẩm
        newInventory.setUnitPrice(detail.getPrice());
        newInventory.setTotalAmount(detail.getPrice());
        newInventory.setActive(0); // Chưa active
        newInventory.setCreatedDTG(LocalDateTime.now());
        newInventory.setExportQuantity(0);
        newInventory = rrInventoryRepository.save(newInventory);
        // Lưu inventoryId vào detail để sử dụng khi phê duyệt
        detail.setInventoryID(newInventory.getInventoryId());
        rrReturnReceiptDetailRepository.save(detail);
        // Kiểm tra xem ID thẻ có tồn tại trong disposal_usage_details không
        Optional<RrDisposalUsageDetail> disposalDetailOpt = rrDisposalUsageDetailRepository
                .findByIdAndDeleted(detail.getDisposalUsageDetailsId(), 0);
        if(disposalDetailOpt.isPresent()){
            Optional<RrDisposalUsageOrder> disposalUsageOrder = rrDisposalUsageOrderRepository.
                    findByCodeAndStatusAndDeleted(disposalDetailOpt.get().getCode(), 12, 0);
            if(disposalUsageOrder.isPresent()){
                // Tìm và cập nhật trạng thái tag trong bảng InventoryTags
                List<RrInventoryTag> tagList = rrInventoryTagRepository.findByTagAndStatusAndDeleted(tagId,"1",0);
                if(!tagList.isEmpty()){
                    RrInventoryTag tagOpt = tagList.getFirst();
                    tagOpt.setStatus("0"); // Status 0  - chưa sẵn sàng sử dụng
                    tagOpt.setUpdatedDTG(LocalDateTime.now());
                    tagOpt.setInventoryID(newInventory.getInventoryId());
                    rrInventoryTagRepository.save(tagOpt);
                    log.info("Đã cập nhật trạng thái thẻ ID {} sang 0", tagId);
                } else {
                    log.warn("Không tìm thấy thẻ {} trong bảng inventory tags", tagId);
                }
            }
        }else {
            // ID thẻ không tồn tại trong disposal_usage_details
            // Tạo mới bản ghi InventoryTags với active=false, status=0
            // 2. Tạo mới bản ghi inventory tag
            RrInventoryTag newTag = new RrInventoryTag();
            newTag.setInventoryID(newInventory.getInventoryId());
            newTag.setTag(tagId);
            newTag.setStatus("0"); // Status 0 - chưa sẵn sàng sử dụng
            newTag.setDeleted(0);
            newTag.setCreatedDTG(LocalDateTime.now());
            rrInventoryTagRepository.save(newTag);
            log.info("Đã tạo mới inventory và tag cho thẻ ID {}", tagId);
        }

    }
    //huydq - SSV - 12/05 - end///////////////////

    //Xử lý chi tiết không có ID thẻ
    private void processWithoutTagId(RrReturnReceiptDetail detail) {

        Optional<RrDisposalUsageDetail> disposalDetailOpt = rrDisposalUsageDetailRepository
                .findByIdAndDeleted(detail.getDisposalUsageDetailsId(), 0);

        if (disposalDetailOpt.isPresent()) {
            RrDisposalUsageDetail disposalDetail = disposalDetailOpt.get();

            // Lấy InventoryID từ disposalDetail
            Integer inventoryId = disposalDetail.getInventoryId();

            // Tạo mới bản ghi inventory dựa trên thông tin từ disposalDetail
            RrInventory newInventory = new RrInventory();
            newInventory.setCommodityTypeCategoryID(detail.getCommodityTypeCategoryID());
            newInventory.setWareHouseID(detail.getWareHouseId());
            newInventory.setCommodityCodeL2(detail.getCommodityCode());
            newInventory.setQuantity(detail.getQuantityReturn()); // Số lượng trả
            newInventory.setUnitPrice(detail.getPrice());
            newInventory.setTotalAmount(detail.getPrice().multiply(new BigDecimal(detail.getQuantityReturn())));
            newInventory.setActive(0); // Chưa active
            newInventory.setInventoryParentId(String.valueOf(inventoryId)); // Lưu ID gốc để tham chiếu
            newInventory.setCreatedDTG(LocalDateTime.now());
            newInventory.setExportQuantity(0);
            newInventory.setDeleted(0);
            newInventory = rrInventoryRepository.save(newInventory);

            // Cập nhật thông tin inventory vào detail
            detail.setInventoryID(newInventory.getInventoryId());
            detail.setDisposalUsageDetailsId(disposalDetail.getId());
            rrReturnReceiptDetailRepository.save(detail);

            log.info("Đã tạo mới inventory cho mặt hàng không có thẻ, với số lượng {}", detail.getQuantityReturn());
        } else {
            throw new ApplicationException("Không tìm thấy thông tin xuất kho tương ứng cho mặt hàng: " + detail.getCommodityCode());
        }
    }
    //huydq - SSV - 22/04 - end
    //BUG-C0425-0245
    //huydq - SSV - 21/05 - begin
    //BUG-C0425-0245
    @Override
    public RrReturnReceipt create(@NotNull ReturnReceiptRequest request) {
        RrReturnReceipt returnReceipt;
        if (request.getId() != null) {
            Optional<RrReturnReceipt> existingReceiptOptional = returnReceiptRepository.findByIdAndDeleted(request.getId(),0);
            if (existingReceiptOptional.isPresent()) {
                returnReceipt = existingReceiptOptional.get();
                List<Integer> allowedStatuses = Arrays.asList(1, 3, 5, 7, 11);
                if (!allowedStatuses.contains(returnReceipt.getStatus())) {
                    throw new ApplicationException("Trạng thái phiếu tái nhập không được phép chỉnh sửa");
                }
                returnReceipt.setReturnReason(request.getReturnReason());
//                returnReceipt.setCreatedFullName(request.getCreatedFullName());
//                returnReceipt.setUpdatedBy(Utils.currentUserId());
                returnReceipt.setUpdatedDTG(LocalDateTime.now());
                returnReceipt.setTypeID(Objects.equals(request.getTypeId(), "1") ? "CM013.001" : "CM013.002");
                returnReceipt.setStatus(1);
//                returnReceipt.setCreatorId(request.getCreatorId());
            } else {
                throw new ApplicationException("Return receipt not found with id: " + request.getId());
            }
        } else {
            String username = Utils.getUserName();
            AdmEmpDTO admEmployeeDetailsDTO = userUtils.getUser(username);
            returnReceipt = new RrReturnReceipt();
            returnReceipt.setReturnReason(request.getReturnReason());
            returnReceipt.setCreatedFullName(admEmployeeDetailsDTO != null && admEmployeeDetailsDTO.getFullName() != null
                    ? admEmployeeDetailsDTO.getFullName() : DEFAULT_FULL_NAME);
            returnReceipt.setCreatedBy(username);
            returnReceipt.setCreatedDTG(LocalDateTime.now());
            returnReceipt.setTypeID(Objects.equals(request.getTypeId(), "1") ? "CM013.001" : "CM013.002");
            returnReceipt.setStatus(1);
            returnReceipt.setSaveDraft(1);
            returnReceipt.setCode(generateReturnOrderCode(request.getCode()));
            returnReceipt.setCreatorId(username);
        }
        returnReceipt.setDeleted(0);
        
        // Lưu thông tin người ký - Đề nghị hạch toán
        returnReceipt.setProposerName(request.getProposerName());
        returnReceipt.setUnitHeadName(request.getUnitHeadName());
        returnReceipt.setDirectorName(request.getDirectorName());
        
        // Lưu thông tin người ký - Bảng kê hoàn phí
        returnReceipt.setFeeCreatorName(request.getFeeCreatorName());
        returnReceipt.setDeputyName(request.getDeputyName());
        
        return returnReceiptRepository.save(returnReceipt);
    }
    //huydq - SSV - 21/05 - end
    @Override
    public RrReturnReceipt updateDeleted(Long id){
        RrReturnReceipt returnReceipt = returnReceiptRepository
                .findById(Math.toIntExact(id)).
                orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu đề nghị"));
        if(returnReceipt.getSaveDraft() == 1){
            String action = "Tạo mới đơn tái nhập";
            Integer status =  1;
            createTransferHistory(returnReceipt.getCode(), action,status);
        }
        returnReceipt.setSaveDraft(0); //MBBBB
        returnReceiptRepository.save(returnReceipt);
        return returnReceipt;
    }
    private void createTransferHistory(String code, String description,Integer status) {
        createTransferHistory(code, description,status, rrHistoryRepository);
    }

    static void createTransferHistory(String code, String description,Integer status, RrHistoryRepository rrHistoryRepository) {
        RrHistory rrHistory = new RrHistory();
        rrHistory.setRecordId(code);
        rrHistory.setChangeBy(Utils.currentUserId());
        rrHistory.setChangeDate(LocalDateTime.now());
        rrHistory.setDescription(description);
        rrHistory.setStatus(status);
        rrHistoryRepository.save(rrHistory);
    }
    private String generateReturnOrderCode(String glCode) {
        LocalDateTime now = LocalDateTime.now();
        String month = String.format("%02d", now.getMonthValue());
        String year = String.valueOf(now.getYear());
        String prefix = "TN." + month + "." + year + "." + glCode + ".";

        Optional<RrReturnReceipt> lastOrder = returnReceiptRepository
                .findFirstByCodeStartingWithOrderByCodeDesc(prefix);
        int sequenceNumber = lastOrder.map(order -> Integer.parseInt(order.getCode().substring(order.getCode().lastIndexOf(".") + 1)) + 1).orElse(1);
        String sequence = String.format("%05d", sequenceNumber);

        return prefix + sequence;
    }
    @Override
    public InputStream importFileExcel(Integer id, boolean idImport, MultipartFile file) throws IOException, ApplicationException {
        if (!isFileSizeValid(file)) {
            throw new ApplicationException("Dung lượng file không quá 3MB");
        }
        if (!isFileFormatValid(file)) {
            throw new ApplicationException("File import không đúng format");
        }
        if (id == null) {
            throw new ApplicationException("ID phiếu nhập kho không được để trống");
        }
        List<ImportFileDTO> listData = readFile(idImport, file);
        validateFileData(idImport, listData);
        listData.forEach(data -> saveReturnReceiptDetail(id, idImport, data));
        return null;
    }

    private void saveReturnReceiptDetail(Integer id, boolean idImport, ImportFileDTO input) {
//        RrReturnReceiptDetail returnReceiptDetail = new RrReturnReceiptDetail();
//        if (idImport) {
//            //returnReceiptDetail.setTagID(createInventoryTags(input.getIdCard()));
//            returnReceiptDetail.setTagReturn(input.getIdCard());
//        }
//        String breadCrumbCode = "51 > 51100 > " + input.getCode();
//        commodityTypeCategoryRepository.findByBreadCrumbCodeAndDeleted(breadCrumbCode, 0)
//                .ifPresent(returnReceiptDetail::setCommodityTypeCategoryID);
//        returnReceiptDetail.setDeleted(0);
//        returnReceiptDetail.setReturnReceiptID(id);
//        returnReceiptDetail.setStatus(1);
//        returnReceiptDetail.setCreatedBy(Utils.currentUserId());
//        returnReceiptDetail.setCreatedDTG(LocalDateTime.now());
//        rrReturnReceiptDetailRepository.save(returnReceiptDetail);

    }

    private List<ImportFileDTO> readFile(boolean idImport, MultipartFile file) {
        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            List<ImportFileDTO> dtoList = new ArrayList<>();

            int physicalRowCount = sheet.getPhysicalNumberOfRows();
            for (int i = 1; i < physicalRowCount; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                Integer stt = getIntegerCellValue(row.getCell(0));
                String code = getStringCellValue(row.getCell(1));
                if (idImport) {
                    Integer idCard = getIntegerCellValue(row.getCell(2));
                    if (idCard == null && stt == null && code == null) {
                        break;
                    }
                    ImportFileDTO dto = new ImportFileDTO(stt, code, idCard);
                    dtoList.add(dto);
                } else {
                    if (stt == null && code == null) {
                        break;
                    }
                    ImportFileDTO dto = new ImportFileDTO(stt, code, null);
                    dtoList.add(dto);
                }
            }

            return dtoList;

        } catch (Exception e) {
            throw new ApplicationException("sai template file excel");
        }
    }

    private void validateFileData(boolean idImport, List<ImportFileDTO> data) {
        Set<Integer> duplicateIds = new HashSet<>();

        for (int i = 0; i < data.size(); i++) {
            ImportFileDTO item = data.get(i);

            if (item.getCode() == null) {
                throw new IllegalArgumentException("Dòng " + (i + 1) + " Mã không được để trống");
            }

            if (idImport) {
                if (item.getIdCard() == null) {
                    throw new IllegalArgumentException("Dòng " + (i + 1) + " ID thẻ không được để trống");
                } else if (!duplicateIds.add(item.getIdCard())) {
                    throw new IllegalArgumentException("Dòng " + (i + 1) + " ID thẻ bị trùng");
                }
            }
        }
    }


    private boolean isFileSizeValid(MultipartFile file) {
        return file.getSize() <= 3 * 1024 * 1024;  // 3MB
    }

    private boolean isFileFormatValid(MultipartFile file) {
        String filename = file.getOriginalFilename();
        return filename != null && (filename.endsWith(".xlsx") || filename.endsWith(".xls"));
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


    @Override
    public void createStep2(List<ReceiptDetailDTO> requests) {
//        List<RrReturnReceiptDetail> returnReceiptDetails = new ArrayList<>();
//
//        List<Integer> requestIds = requests.stream()
//                .map(ReceiptDetailDTO::getId)
//                .filter(Objects::nonNull)
//                .toList();
//
//        Map<Integer, List<ReceiptDetailDTO>> existingDetailsMap = requests.stream()
//                .map(ReceiptDetailDTO::getReturnReceiptId)
//                .filter(Objects::nonNull)
//                .distinct() // Nếu cần loại bỏ trùng lặp các ID
//                .collect(Collectors.groupingBy(
//                        returnReceiptId -> returnReceiptId, // Key là returnReceiptId
//                        Collectors.flatMapping(
//                                id -> rrReturnReceiptDetailRepository.findAllByReturnReceiptID(id).stream(),
//                                Collectors.toList() // Gom nhóm kết quả thành List
//                        )
//                ));
//        for (ReceiptDetailDTO request : requests) {
//            try {
//                RrReturnReceiptDetail returnReceiptDetail;
//
//                if (request.getId() != null) {
//                    RrReturnReceipt returnReceipt = returnReceiptRepository.findById(request.getReturnReceiptId())
//                            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy ReturnReceipt với ID: " + request.getReturnReceiptId()));
//                    returnReceiptDetail = rrReturnReceiptDetailRepository.findById(request.getId())
//                            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy bản ghi với ID: " + request.getId()));
//                    returnReceiptDetail.setCode(request.getOrderCode());
//                    returnReceiptDetail.setAssignmentCode(request.getAssignmentCode());
//                    returnReceiptDetail.setPrice(request.getUnitPrice());
////                    returnReceiptDetail.setTagReturn(request.getTagReturn());
//                    returnReceiptDetail.setQuantity(request.getQuantity());
//                    returnReceiptDetail.setQuantityReturn(request.getQuantityReturn());
//                    returnReceiptDetail.setStatus(request.getStatus());
//                    returnReceiptDetail.setUpdatedBy(Utils.currentUserId());
//                    returnReceiptDetail.setUpdatedDTG(LocalDateTime.now());
//
//                    if (request.getCommodityTypeCategoryId() != null) {
//                        RrCommodityTypeCategory commodityTypeCategory = commodityTypeCategoryRepository.findById(request.getCommodityTypeCategoryId())
//                                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy commodityTypeCategory với ID: " + request.getCommodityTypeCategoryId()));
////                        returnReceiptDetail.setCommodityTypeCategoryID(commodityTypeCategory);
//                    }
//
//                    // Cập nhật Inventory và Tag nếu có tagReturn
//                    String tagReturn = String.valueOf(request.getTagReturn());
//                    Integer commodityTypeCategoryId = request.getCommodityTypeCategoryId();
//                    if (!Objects.equals(tagReturn, "null")) {
//                        Optional<RrInventory> inventoryTransferOpt = inventoryRepository.findValidInventory(tagReturn, commodityTypeCategoryId, returnReceipt.getWarehouseID());
//                        Optional<RrInventory> inventoryTransferOpt2 = inventoryRepository.findValidInventory2(tagReturn, commodityTypeCategoryId, returnReceipt.getWarehouseID());
//                        if (inventoryTransferOpt.isEmpty() && inventoryTransferOpt2.isEmpty()) {
//                            continue;
//                        }
//                        if (inventoryTransferOpt.isPresent()) {
//                            var inventoryTag = inventoryTagRepository.findRrInventoryTagByInventoryID(inventoryTransferOpt.get().getInventoryId());
//                            returnReceiptDetail.setInventoryID(inventoryTransferOpt.get());
//                            returnReceiptDetail.setTagID(inventoryTag);
//                        }
//                        if (inventoryTransferOpt2.isPresent()) {
//                            var inventoryTag2 = inventoryTagRepository.findRrInventoryTagByInventoryID(inventoryTransferOpt2.get().getInventoryId());
//                            returnReceiptDetail.setInventoryID(inventoryTransferOpt2.get());
//                            returnReceiptDetail.setTagID(inventoryTag2);
//                        }
//                    }
//                } else {
//                    returnReceiptDetail = new RrReturnReceiptDetail();
//                    returnReceiptDetail.setCode(request.getOrderCode());
//
//                    // Lấy RrReturnReceipt từ ID trong DTO
//                    RrReturnReceipt returnReceipt = returnReceiptRepository.findById(request.getReturnReceiptId())
//                            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy ReturnReceipt với ID: " + request.getReturnReceiptId()));
//                    String tagReturn = String.valueOf(request.getTagReturn());
//                    Integer commodityTypeCategoryId = request.getCommodityTypeCategoryId();
//                    if (!Objects.equals(tagReturn, "null")) {
//                        Optional<RrInventory> inventoryTransferOpt = inventoryRepository.findValidInventory(tagReturn, commodityTypeCategoryId, returnReceipt.getWarehouseID());
//                        Optional<RrInventory> inventoryTransferOpt2 = inventoryRepository.findValidInventory2(tagReturn, commodityTypeCategoryId, returnReceipt.getWarehouseID());
//                        if (inventoryTransferOpt.isEmpty() && inventoryTransferOpt2.isEmpty()) {
//                            continue;
//                        }
//                        if (inventoryTransferOpt.isPresent()) {
//                            var inventoryTag = inventoryTagRepository.findRrInventoryTagByInventoryID(inventoryTransferOpt.get().getInventoryId());
//                            returnReceiptDetail.setInventoryID(inventoryTransferOpt.get());
//                            returnReceiptDetail.setTagID(inventoryTag);
//                        }
//                        if (inventoryTransferOpt2.isPresent()) {
//                            var inventoryTag2 = inventoryTagRepository.findRrInventoryTagByInventoryID(inventoryTransferOpt2.get().getInventoryId());
//                            returnReceiptDetail.setInventoryID(inventoryTransferOpt2.get());
//                            returnReceiptDetail.setTagID(inventoryTag2);
//                        }
//                    }
//
//                    RrCommodityTypeCategory commodityTypeCategory = commodityTypeCategoryRepository.findById(request.getCommodityTypeCategoryId())
//                            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy commodityTypeCategory với ID: " + request.getCommodityTypeCategoryId()));
//                    returnReceiptDetail.setReturnReceiptID(returnReceipt.getId());
//                    returnReceiptDetail.setAssignmentCode(request.getAssignmentCode());
////                    returnReceiptDetail.setCommodityTypeCategoryID(commodityTypeCategory);
//                    returnReceiptDetail.setPrice(request.getUnitPrice());
////                    returnReceiptDetail.setTagReturn(request.getTagReturn());
//                    returnReceiptDetail.setQuantity(request.getQuantity());
//                    returnReceiptDetail.setQuantityReturn(request.getQuantityReturn());
//                    returnReceiptDetail.setStatus(1);
//                    returnReceiptDetail.setDeleted(0);
//                    returnReceiptDetail.setCreatedBy(Utils.currentUserId());
//                    returnReceiptDetail.setCreatedDTG(LocalDateTime.now());
//                }
//
//                returnReceiptDetails.add(returnReceiptDetail);
//            } catch (Exception e) {
//                // Ghi log lỗi từng bản ghi
//                log.error("Lỗi khi xử lý request: {}", request, e);
//            }
//        }
//
//        // Xóa các bản ghi không được gửi xuống
//        for (Map.Entry<Integer, List<ReceiptDetailDTO>> entry : existingDetailsMap.entrySet()) {
//            List<ReceiptDetailDTO> existingDetails = entry.getValue();
//            for (ReceiptDetailDTO detail : existingDetails) {
//                if (!requestIds.contains(detail.getId())) {
//                    var index = rrReturnReceiptDetailRepository.findById(detail.getId()).orElseThrow(() -> new ApplicationException("Not_found"));
//                    index.setDeleted(1);
//                    rrReturnReceiptDetailRepository.save(index);
//                }
//            }
//        }
//
//        if (!returnReceiptDetails.isEmpty()) {
//            rrReturnReceiptDetailRepository.saveAll(returnReceiptDetails);
//        }
    }

    //huydq - SSV - 22/04 - begin
    //BUG-C0425-0243
    /**
     * Soft delete (isDeleted = true)
     *
     * @param Id
     */
    @Override
    @Transactional
    public void softDelete(Integer Id) {
        try {
            //soft delete
            RrReturnReceipt entityForDelete = returnReceiptRepository
                    .findByIdAndDeleted(Id,0 )
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy phiếu tái nhập"));
            if(entityForDelete.getStatus() != 1){
                throw new ApplicationException("Trạng thái phiếu tái nhập không được phép xóa");
            }
            entityForDelete.setDeleted(Constant.NUMBER_ONE);
            returnReceiptRepository.save(entityForDelete);
        } catch (Exception e) {
            log.error("Error delete for ID: {}", Id, e);
            throw new ApplicationException(e.getMessage());
        }
    }
    //huydq - SSV - 22/04 - end


    @Override
    public ReturnReceiptResponse.TransferOrderQuantity getQuantityByTransferOrder(String orderCode) {
        // Lấy danh sách TransferOrder theo mã orderCode
        ReturnReceiptResponse.TransferOrderQuantity response = new ReturnReceiptResponse.TransferOrderQuantity();
        List<RrTransferOrder> rrTransferOrders = rrTransferOrderRepository.findAllByCodeAndDeleted(orderCode, Constant.NO_DELETE);
        List<RrDisposalUsageDetail> disposalUsageDetails = rrDisposalUsageDetailRepository.findAllByCodeIn(Collections.singleton(orderCode));
        if (!rrTransferOrders.isEmpty()) {
            List<Integer> orderIds = rrTransferOrders.stream().map(RrTransferOrder::getId).toList();
            // Lấy danh sách TransferDetails theo TransferOrderID
            List<RrTransferDetail> transferDetails = rrTransferDetailRepository.findAllByTransferOrderIDIn(orderIds);
            // Lấy danh sách TransferDetailsID
            List<Integer> transferDetailsIds = transferDetails.stream().map(RrTransferDetail::getId).toList();
            // Lấy danh dách TransferInventoryContract theo TransferDetailsID
            List<RrTransferInventoryContract> rrTransferInventoryContracts = rrTransferInventoryContractRepository
                    .findAllByTransferDetailsIDInAndDeleted(transferDetailsIds, Constant.NO_DELETE);
            List<Integer> invetoryId = rrTransferInventoryContracts.stream().map(RrTransferInventoryContract::getInventoryID).toList();
            List<RrInventory> inventories = inventoryRepository.findAllById(invetoryId);
            Integer totalTransferQuantity = rrTransferInventoryContracts.stream()
                    .mapToInt(RrTransferInventoryContract::getTransferQuantity)
                    .sum();
            String unitPrices = inventories.stream()
                    .map(RrInventory::getUnitPrice)
                    .map(BigDecimal::intValue)
                    .map(String::valueOf)
                    .collect(Collectors.joining(" "));
            // Tạo response
            response.setUnitPrice(unitPrices);
            response.setTransferOrderQuantity(totalTransferQuantity);
        } else if (!disposalUsageDetails.isEmpty()) {
            // Bỏ qua phần tử null nếu có
            Integer totalTransferQuantity = disposalUsageDetails.stream()
                    .filter(Objects::nonNull) // Bỏ qua phần tử null nếu có
                    .mapToInt(detail -> detail.getQuantityUsed() != null ? detail.getQuantityUsed() : 0)
                    .sum();

            // Bỏ qua phần tử null nếu có
            String unitPrices = disposalUsageDetails.stream()
                    .filter(Objects::nonNull) // Bỏ qua phần tử null nếu có
                    .map(detail -> detail.getUnitPrice() != null ? detail.getUnitPrice().intValue() : 0)
                    .distinct()
                    .map(String::valueOf)
                    .collect(Collectors.joining("; "));

            // Tạo response
            response.setUnitPrice(unitPrices);
            response.setTransferOrderQuantity(totalTransferQuantity);
        } else {
            throw new ApplicationException("Không tìm thấy mã phiếu điều chuyển: " + orderCode);
        }
        return response;
    }


    /**
     * Xuất excel
     * Export list ReturnReceiptDto
     *
     * @param returnReceiptRequest
     */
    @Override
    public byte[] exportToExcelBinary(ReturnReceiptRequest returnReceiptRequest) {

        var returnReceiptList = returnReceiptRepositoryCustom.searchAll(returnReceiptRequest);
        //Mapping lại trạng thái
        returnReceiptList.forEach(returnReceiptDto -> {
            returnReceiptDto
                    .setStatusName(Status.fromValue(returnReceiptDto.getStatus())
                            .getDescription());
        });
        //Xuất excel
        Workbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            Sheet sheet = workbook.createSheet("Return Receipts");

            // Tạo header row sử dụng enum
            Row headerRow = sheet.createRow(Constant.NUMBER_ZERO);
            for (Excel.ReturnReiceptEnum header : Excel.ReturnReiceptEnum.values()) {
                Cell cell = headerRow.createCell(header.getRowNumber());
                cell.setCellValue(header.getDescription());
                cell.setCellStyle(createHeaderCellStyle(workbook));
            }

            // Điền dữ liệu
            int rowNum = Constant.NUMBER_ONE;
            for (ReturnReceiptDto dto : returnReceiptList) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(Excel.ReturnReiceptEnum.STT.getRowNumber()).setCellValue((double) rowNum - 1); // STT
                row.createCell(Excel.ReturnReiceptEnum.CODE.getRowNumber()).setCellValue(dto.getCode());
                row.createCell(Excel.ReturnReiceptEnum.CREATED_FULL_NAME.getRowNumber()).setCellValue(dto.getCreatedFullName());
                row.createCell(Excel.ReturnReiceptEnum.CREATED_DTG.getRowNumber()).setCellValue(dto.getCreatedDtg());
                row.createCell(Excel.ReturnReiceptEnum.TYPE_ID.getRowNumber()).setCellValue(dto.getTypeID());
                row.createCell(Excel.ReturnReiceptEnum.STATUS_NAME.getRowNumber()).setCellValue(dto.getStatusName());
                // Áp dụng style cho tất cả các ô trong hàng
                for (int i = Constant.NUMBER_ZERO; i < Excel.ReturnReiceptEnum.values().length; i++) {
                    row.getCell(i).setCellStyle(createCellStyle(workbook));
                }
            }

            // Tự động điều chỉnh cột
            for (Excel.ReturnReiceptEnum header : Excel.ReturnReiceptEnum.values()) {
                sheet.autoSizeColumn(header.getRowNumber());
            }

            // Ghi dữ liệu vào ByteArrayOutputStream
            workbook.write(outputStream);
        } catch (IOException e) {
            log.error("Error export for ID:", e);
        } finally {
            try {
                workbook.close();
            } catch (IOException e) {
                log.error("Error export for ID:", e);
            }
        }

        return outputStream.toByteArray();
    }
    //BUG-C0425-0242
    @Override
    public RrReturnReceipt findById(Integer id) {
        return returnReceiptRepository.findByIdAndDeleted(id,0).orElseThrow(() -> new ApplicationException("Không tìm thấy phiếu tái nhập"));
    }
    //huydq - SSV - 22/04 - end


    @Override
    public RrReturnReceipt updateStep1(Integer id, ReturnReceiptRequest request) {
        RrReturnReceipt returnReceipt = returnReceiptRepository.findById(id).orElseThrow(() -> new ApplicationException("NOT_FOUND"));
        returnReceipt.setWarehouseID(request.getIdWarehouse());
        returnReceipt.setReturnReason(request.getReturnReason());
        returnReceipt.setReturnBase(request.getCommonCode());
        returnReceipt.setTypeID(Objects.equals(request.getTypeId(), "1") ? "CM013.001" : "CM013.002");
//        returnReceipt.setCreatorId(request.getCreatorId());
//        String action = "Cập nhật đơn tái nhập" ;
//        createTransferHistory(returnReceipt.getCode(), action,2);

        // Cập nhật thông tin người ký - Đề nghị hạch toán
        if (request.getProposerName() != null) {
            returnReceipt.setProposerName(request.getProposerName());
        }
        if (request.getUnitHeadName() != null) {
            returnReceipt.setUnitHeadName(request.getUnitHeadName());
        }
        if (request.getDirectorName() != null) {
            returnReceipt.setDirectorName(request.getDirectorName());
        }
        
        // Cập nhật thông tin người ký - Bảng kê hoàn phí
        if (request.getFeeCreatorName() != null) {
            returnReceipt.setFeeCreatorName(request.getFeeCreatorName());
        }
        if (request.getDeputyName() != null) {
            returnReceipt.setDeputyName(request.getDeputyName());
        }

        return returnReceiptRepository.save(returnReceipt);
    }

    /**
     * Thực hiện style cho cell
     *
     * @param workbook
     * @return
     */
    private CellStyle createHeaderCellStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        // Thiết lập đường viền
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        //Thiết lập font chữ
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    /**
     * Thực hiện style cho cell
     *
     * @param workbook
     * @return
     */
    private CellStyle createCellStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        // Thiết lập đường viền
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    /**
     * Thực hiện style cho cell
     *
     * @param workbook
     * @return
     */
    private byte[] convertWorkbookToByteArray(Workbook workbook) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } finally {
            outputStream.close();
        }
    }
}
