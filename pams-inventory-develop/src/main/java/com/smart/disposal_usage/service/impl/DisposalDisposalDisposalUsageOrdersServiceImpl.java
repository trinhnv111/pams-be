package com.smart.disposal_usage.service.impl;

import com.nimbusds.oauth2.sdk.util.CollectionUtils;
import com.smart.common.approval_process.enums.ApprovalType;
import com.smart.common.enums.AttachmentType;
import com.smart.common.utils.FileSevices;
import com.smart.warehouse.model.request.AttachmentRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.utils.Utils;
import com.smart.constants.Constant;
import com.smart.common.enums.Status;
import com.smart.disposal_usage.model.constant.Excel;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.disposal_usage.model.dto.*;
import com.smart.disposal_usage.model.entity.*;
import com.smart.disposal_usage.model.mapper.DisposalUsageOrdersMapper;
import com.smart.disposal_usage.model.request.DataLiquidationFull;
import com.smart.disposal_usage.model.request.DisposalUsageOrderSearchParam;
import com.smart.disposal_usage.model.response.IMbOption;
import com.smart.disposal_usage.repository.*;
import com.smart.disposal_usage.service.DisposalDisposalUsageOrdersService;
import com.smart.disposal_usage.service.validate.DisposalLiquidationValidate;
import com.smart.disposal_usage.util.DisposalDateUtils;
import com.smart.transfer.entity.TransferDCTransferOrder;
import com.smart.transfer.repository.DcTransferOrderRepository;
import com.smart.warehouse.repository.WarehouseRepository;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;


@Service
@Slf4j
@RequiredArgsConstructor
public class DisposalDisposalDisposalUsageOrdersServiceImpl implements DisposalDisposalUsageOrdersService {

    private final DisposalDisposalUsageOrdersRepository disposalDisposalUsageOrdersRepository;
    private final NativeQueryRepository nativeQueryRepository;
    private final WarehouseRepository warehouseRepository;
    private final DisposalWarehouseRepository disposalWarehouseRepository;
    private final DisposalCommonRepository disposalCommonRepository;
    private final DisposalCommodityTypeCategoryRepository disposalCommodityTypeCategoryRepository;
    private final DisposalInventoryRepository disposalInventoryRepository;
    private final DisposalHistoryRepository disposalHistoryRepository; /// HoanNNT SSV - 19/4
    private final DisposalWhPublicationDetailRepository whPublicationDetailRepository; /// KhaiTM BUG-C0425-0095 25-04
    private final DcTransferOrderRepository dcTransferOrderRepository; ///CR_022
    private final DisposalDisposalUsageDetailsRepository disposalDisposalUsageDetailsRepository;///CR_024
    private final DisposalLiquidationValidate disposalLiquidationValidate;///CR_024
    private final FileSevices fileSevices;




    @Override
    public Page<DisposalUsageOrdersDto> getListSuggestions(DisposalUsageOrderSearchParam requestParam) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdDTG");
        Pageable pageable = PageRequest.of(requestParam.getPage(), requestParam.getSize(), sort);
        var specification = createSpecification(requestParam);
        var entity = disposalDisposalUsageOrdersRepository.findAll(specification, pageable);
        return entity.map(DisposalUsageOrdersMapper.INSTANCE::toDto);
    }

    @Override
    public List<IMbOption> getOptionDisposalUsageOrders(String optionType) {
        return switch (optionType) {
            case GlobalConstant.OPTION_TYPE_REQUEST_UNIT ->
                    nativeQueryRepository.getOptionRequestUnitFromDisposalUsageOrder();
            case GlobalConstant.OPTION_TYPE_WAREHOUSE_TYPE ->
                    nativeQueryRepository.getOptionWarehouseTypeFromDisposalUsageOrder();
            case GlobalConstant.OPTION_TYPE_RECOMMENDATION_SOURCE ->
                    nativeQueryRepository.getOptionRecommendationSourceFromDisposalUsageOrder();
            case GlobalConstant.OPTION_TYPE_CREATED_USER ->
                    nativeQueryRepository.getOptionCreatedUserFromDisposalUsageOrder();
            default -> new ArrayList<>();
        };
    }

    @Override
    public void deleteByCode(String code) {
        if (Strings.isBlank(code)) {
            throw new ApplicationException("Không nhận diện được mã đề nghị");
        }
        var entity = disposalDisposalUsageOrdersRepository.findByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
        if (Objects.isNull(entity)) {
            throw new ApplicationException("Không tìm thấy mã đề nghị " + code + ", vui lòng kiểm tra lại.");
        } else {
            /// HoanNNT - SSVN - 24/04 - BUG-C0425-0277 - PENTEST - begin
            /// KhaiTM 24/04/2025 BUG-C0425-0263 BEGINNNNNNNNNNN
            if (GlobalConstant.STATUS_TAO_MOI != entity.getStatus()) {
                throw new ApplicationException("Trạng thái phiếu không được xóa");
            }
            /// KhaiTM 24/04/2025 BUG-C0425-0263 ENDDDDDDDDDDDD
            /// HoanNNT - SSVN - 24/04 - BUG-C0425-0277 - PENTEST - end
            entity.setDeleted(GlobalConstant.IS_DELETE);
            entity.setUpdatedDTG(Instant.now());
            disposalDisposalUsageOrdersRepository.save(entity);
        }
    }

    @Override
    public LiquidationDetailDto getDetailDisposalUsageOrder(String disposalUsageOrdersCode) {
        List<IDisposalUsageDetails>  disposalWhDisposalUsageDetailsList =  disposalDisposalUsageOrdersRepository.findListBydisposalUsageOrdersCode(disposalUsageOrdersCode);

        List<IPublicationDetails> publicationDetailList = disposalDisposalUsageOrdersRepository
                .findListPublicationDetailBydisposalUsageOrdersCode(disposalUsageOrdersCode);

        List<PublicationDetailLiquidationDto> publications = new ArrayList<>();
        for(IPublicationDetails publicationDetail:publicationDetailList){
            PublicationDetailLiquidationDto disposalUsageDetailsDto = new PublicationDetailLiquidationDto(publicationDetail);
            publications.add(disposalUsageDetailsDto);
        }


        List<GoodsInventoryDTO> disposalUsageDetailsDtos = new ArrayList<>();
        for (IDisposalUsageDetails iDetails : disposalWhDisposalUsageDetailsList) {
            GoodsInventoryDTO disposalUsageDetailsDto = new GoodsInventoryDTO(iDetails);
            disposalUsageDetailsDtos.add(disposalUsageDetailsDto);
        }

        DisposalWhDisposalUsageOrders orders =   disposalDisposalUsageOrdersRepository.findByCodeAndDeleted(disposalUsageOrdersCode, GlobalConstant.NOT_DELETE);



        LiquidationDetailDto liquidationDetailDto = new LiquidationDetailDto();
        liquidationDetailDto.setDisposalUsageDetail(disposalUsageDetailsDtos);
        liquidationDetailDto.setPublicationDetails(publications);
        liquidationDetailDto.setCode(disposalUsageOrdersCode);
        liquidationDetailDto.setOrderId(orders.getOrderId());
        liquidationDetailDto.setStatus(orders.getStatus());
        liquidationDetailDto.setDirectorDigitalOpsCardCenterUser(orders.getDirectorDigitalOpsCardCenterUser());
        liquidationDetailDto.setFormCreatorUser(orders.getFormCreatorUser());
        liquidationDetailDto.setDigitalOperationCardServiceCenterUser(orders.getDigitalOperationCardServiceCenterUser());
        liquidationDetailDto.setDirectorOperationsDivisionUser(orders.getDirectorOperationsDivisionUser());
        return liquidationDetailDto;
    }

    @Override
    public byte[] exportExcel(DisposalUsageOrderSearchParam requestParam) {

        var specification = createSpecification(requestParam);
        Sort sort = Sort.by(Sort.Order.desc("createdDTG"));
        List<DisposalWhDisposalUsageOrders> list =  disposalDisposalUsageOrdersRepository.findAll(specification,sort);
//        List<DisposalWhDisposalUsageOrders> list = disposalDisposalUsageOrdersRepository.findAllByDeletedOrderByCreatedDTGDesc(GlobalConstant.NOT_DELETE);
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("DisposalUsageOrders");

        Row columnHeaders = sheet.createRow(Constant.NUMBER_ZERO);
        for (Excel.DisposalUsageOrdersEnum header : Excel.DisposalUsageOrdersEnum.values()) {
            Cell cell = columnHeaders.createCell(header.getRowNumber());
            cell.setCellValue(header.getDescription());
            cell.setCellStyle(createHeaderCellStyle(workbook));
        }


        int rowNum = Constant.NUMBER_ONE;
        for (int i = Constant.NUMBER_ONE-1; i < list.size(); i++) {

            Row row = sheet.createRow(rowNum++);
            row.createCell(Excel.DisposalUsageOrdersEnum.STT.getRowNumber()).setCellValue((double) i + 1);
            row.createCell(Excel.DisposalUsageOrdersEnum.CODE.getRowNumber()).setCellValue(list.get(i).getCode());
            row.createCell(Excel.DisposalUsageOrdersEnum.REQUESTING_UNIT.getRowNumber()).setCellValue(list.get(i).getRequestingUnit());
//            row.createCell(Excel.DisposalUsageOrdersEnum.WAREHOUSE_TYPE.getRowNumber()).setCellValue(list.get(i).getWarehouseType());
//            row.createCell(Excel.DisposalUsageOrdersEnum.RECOMMENDATION_SOURCE.getRowNumber()).setCellValue(list.get(i).getRecommendationSource());
            row.createCell(Excel.DisposalUsageOrdersEnum.CREATED_DTG.getRowNumber()).setCellValue(list.get(i).getCreatedDTG() == null ? "" : DateTimeFormatter
                    .ofPattern("dd/MM/yyyy")
                    .withZone(ZoneId.systemDefault())
                    .format(list.get(i).getCreatedDTG()));
            row.createCell(Excel.DisposalUsageOrdersEnum.CREATED_FULLNAME.getRowNumber()).setCellValue(list.get(i).getCreatedFullName());
            row.createCell(Excel.DisposalUsageOrdersEnum.STATUS_NAME.getRowNumber()).setCellValue(list.get(i).getStatus() == null ? "" : GlobalConstant.STATUS_DISAPOSAL_USAGE_MAP.get(list.get(i).getStatus()));

        }


        for (Excel.DisposalUsageOrdersEnum header : Excel.DisposalUsageOrdersEnum.values()) {
            sheet.autoSizeColumn(header.getRowNumber());
        }
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            workbook.write(outputStream);
            workbook.close();
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public DisposalUsageOrdersDto findByCodeAndDeleted(String code, int notDelete) {
        var result = DisposalUsageOrdersMapper.INSTANCE.toDto(disposalDisposalUsageOrdersRepository.findByCodeAndDeleted(code, notDelete));
        ///CR_022 - BEGIN
        if (Objects.nonNull(result) && Strings.isNotBlank(result.getDcTransferOrderID())) {
            List<Integer> dcTransferOrderID = Arrays.stream(result.getDcTransferOrderID().split(GlobalConstant.VIRGULE))
                    .filter(Strings::isNotBlank)
                    .map(Integer::valueOf)
                    .toList();
            var transferOrder = dcTransferOrderRepository.findAllByDcTransferOrderIDIn(dcTransferOrderID);
            if (CollectionUtils.isNotEmpty(transferOrder)) {
                result.setDcTransferOrdersCode(String.join(GlobalConstant.VIRGULE,transferOrder.stream()
                        .filter(Objects::nonNull)
                        .map(TransferDCTransferOrder::getCode)
                        .filter(Strings::isNotBlank)
                        .distinct().toList()));
            }
        }
        ///CR_022 - END
        return result;
    }


    @Override
    public List<DisposalUsageOrdersDto> getListDisposalUsageOrders( String startTime, String endTime) {
        Instant startDate = DisposalDateUtils.roundToStartOfDay(
                DisposalDateUtils.convertStringToDate(startTime, DisposalDateUtils.FORMAT_DATE_DD_MM_YYYY)
        );
        Instant endDate = DisposalDateUtils.roundToEndOfDay(
                DisposalDateUtils.convertStringToDate(endTime, DisposalDateUtils.FORMAT_DATE_DD_MM_YYYY)
        );
        List<DisposalWhDisposalUsageOrders> list = disposalDisposalUsageOrdersRepository
                .findListDisposalUsageOrdersbyDateAndCode(startDate, endDate, GlobalConstant.CODE_XUAT_DUNG);
        return DisposalUsageOrdersMapper.INSTANCE.toListDto(list);

    }

    @Override
    public void destroyByCode(String code) {
        if (Strings.isBlank(code)) {
            throw new ApplicationException("Không nhận diện được mã đề nghị");
        }
        var entity = disposalDisposalUsageOrdersRepository.findByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
        if (Objects.isNull(entity)) {
            throw new ApplicationException("Không tìm thấy mã đề nghị " + code + ", vui lòng kiểm tra lại.");
        } else {
            /// HoanNNT - SSVN - 24/04 - BUG-C0425-0276 - PENTEST - begin
            /// KhaiTM 24/04/2025 BUG-C0425-0263 BEGINNNNNNNNNNN
            if (GlobalConstant.STATUS_TAO_MOI != entity.getStatus()
                    && GlobalConstant.STATUS_DON_VI_TU_CHOI != entity.getStatus()
                    && GlobalConstant.STATUS_TU_CHO_HO_SO != entity.getStatus()) {
                throw new ApplicationException("Trạng thái phiếu không được hủy");
            }
            /// KhaiTM 24/04/2025 BUG-C0425-0263 ENDDDDDDDDDD
            /// HoanNNT - SSVN - 24/04 - BUG-C0425-0276 - PENTEST - end

            entity.setStatus(GlobalConstant.STATUS_HUY);
            entity.setUpdatedDTG(Instant.now());
            disposalDisposalUsageOrdersRepository.save(entity);
            /// log lịch sử
            DisposalHistory historySendApproval = new DisposalHistory();
            historySendApproval.setRecordId(entity.getCode());
            historySendApproval.setChangeDate(LocalDateTime.now());
            historySendApproval.setChangeBy(Utils.getUserName());
            historySendApproval.setStatus(Status.CANCELLED.getValue());
            historySendApproval.setDescription(GlobalConstant.LOG_HISTORY_DESTROY_EXPORT_USING);
            disposalHistoryRepository.save(historySendApproval);
        }
    }

    @Override
    public void submitOrder(String code) {
        DisposalWhDisposalUsageOrders orders =  disposalDisposalUsageOrdersRepository
                .findByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
        if (Objects.nonNull(orders)) {
            /// KhaiTM 24/04/2025 BUG-C0425-0095 BEGINNNNNNNNNNN
            List<IDisposalUsageDetails> disposalWhDisposalUsageDetailsList = disposalDisposalUsageOrdersRepository
                    .findListBydisposalUsageOrdersCode(code);
            var publication = whPublicationDetailRepository.findAllByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
            if (CollectionUtils.isEmpty(disposalWhDisposalUsageDetailsList) && CollectionUtils.isEmpty(publication)) {
                throw new ApplicationException("Cần thêm ít nhất 1 hàng hóa hoặc ấn phẩm vào trong phiếu");
            }
            /// 24/04/2025 BUG-C0425-0095 BEGINNNNNNNNNNN
            /// HoanNNT fix bug anh huong boi pentest 25/04 - xóa if
            orders.setStatus(GlobalConstant.STATUS_TAO_MOI);
            orders.setSaveDraft(GlobalConstant.NOT_SAVE_DRAFT); /// HoanNNT fix bug anh huong boi pentest 25/04 - begin
            orders.setUpdatedDTG(Instant.now());
            disposalDisposalUsageOrdersRepository.save(orders);
        }
    }

    @Override
    public DisposalWhDisposalUsageOrders saveDraft() {
        DisposalWhDisposalUsageOrders orders =  new DisposalWhDisposalUsageOrders();
        var currentUser = Utils.getUserName(); /// HoanNNT - SSVN - 19/05 - BUG-C0425-0275
        orders.setDeleted(GlobalConstant.NOT_DELETE);
        orders.setCode(generateCode(GlobalConstant.CODE_THANH_LY));
        orders.setCreatedDTG(Instant.now());
        orders.setSaveDraft(GlobalConstant.SAVE_DRAFT);
        orders.setStatus(GlobalConstant.STATUS_TAO_MOI);
        orders.setUpdatedDTG(Instant.now());
        orders.setCreatedBy(currentUser);
        orders.setCreatorId(currentUser);
        orders.setCreatedFullName(currentUser);
        /// HoanNNT SSV - 19/4 - begin
        disposalDisposalUsageOrdersRepository.save(orders);
        /// log lịch sử
        DisposalHistory historyCreate = new DisposalHistory();
        historyCreate.setRecordId(orders.getCode());
        historyCreate.setChangeDate(LocalDateTime.now());
        historyCreate.setChangeBy(currentUser);
        historyCreate.setStatus(Status.CREATED.getValue());
        historyCreate.setDescription(GlobalConstant.LOG_HISTORY_CREATE_LIQUIDATION);
        disposalHistoryRepository.save(historyCreate);
        return orders;
        /// HoanNNT SSV - 19/4 - end
    }

    /// CR_024 - BEGIN
    @Override
    public void updateDataLiquidationFull(DataLiquidationFull dataLiquidationFull) {
        log.info("DataLiquidationFull: {}", dataLiquidationFull);
        if (Objects.nonNull(dataLiquidationFull) && Strings.isNotBlank(dataLiquidationFull.getCode())) {
            var order = disposalDisposalUsageOrdersRepository.findByCodeAndDeleted(dataLiquidationFull.getCode(),
                    GlobalConstant.NOT_DELETE);
            if (Objects.nonNull(order)) {
                if (GlobalConstant.STATUS_TAO_MOI != order.getStatus()
                        && GlobalConstant.STATUS_DON_VI_TU_CHOI != order.getStatus()
                        && GlobalConstant.STATUS_TU_CHO_HO_SO != order.getStatus()) {
                    throw new ApplicationException(GlobalConstant.ERROR_STATUS);
                }
            } else {
                throw new ApplicationException(GlobalConstant.ERROR_STATUS);
            }
            if (org.apache.commons.collections4.CollectionUtils.isEmpty(dataLiquidationFull.getDataInventory())
                    && org.apache.commons.collections4.CollectionUtils.isEmpty(dataLiquidationFull.getDataPublications())) {
                throw new ApplicationException(GlobalConstant.ERROR_INVENTORY_IS_EMPTY);
            }

            order.setDirectorDigitalOpsCardCenterUser(dataLiquidationFull.getDirectorDigitalOpsCardCenterUser());
            order.setFormCreatorUser(dataLiquidationFull.getFormCreatorUser());
            order.setDigitalOperationCardServiceCenterUser(dataLiquidationFull.getDigitalOperationCardServiceCenterUser());
            order.setDirectorOperationsDivisionUser(dataLiquidationFull.getDirectorOperationsDivisionUser());
            disposalDisposalUsageOrdersRepository.save(order);
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(dataLiquidationFull.getDataInventory())) {
                /// validate
                var dataSave = disposalLiquidationValidate.validateLiquidationAndMappingData(dataLiquidationFull.getDataInventory());
                log.info("DataInventory: PASS VALIDATE");
                /// save data LiquidationInventory
                disposalDisposalUsageDetailsRepository.saveAll(dataSave);
            }
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(dataLiquidationFull.getDataPublications())) {
                /// validate
                var dataSavePublication = disposalLiquidationValidate.validatePublicationLiquidationAndMappingData(dataLiquidationFull.getDataPublications());
                log.info("DataPublications: PASS VALIDATE");
                whPublicationDetailRepository.saveAll(dataSavePublication);
            }
        } else {
            throw new ApplicationException(GlobalConstant.ERROR_OBJECT_IS_EMPTY);
        }
    }
    /// CR_024 - END

    @Override
    public void uploadFileBoSungHoSo(MultipartFile file, String code) {
        if (Objects.nonNull(file) || Strings.isNotBlank(code)) {
            var order = disposalDisposalUsageOrdersRepository.findByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
            if (Objects.nonNull(order)) {
                if (GlobalConstant.STATUS_BO_SUNG_HO_SO != order.getStatus()
                    && GlobalConstant.STATUS_TAO_MOI != order.getStatus()
                    && GlobalConstant.STATUS_DON_VI_TU_CHOI != order.getStatus()
                    && GlobalConstant.STATUS_TU_CHO_HO_SO != order.getStatus()) {
                    throw new ApplicationException(GlobalConstant.ERROR_STATUS_BO_SUNG_HS);
                } else if (GlobalConstant.STATUS_BO_SUNG_HO_SO == order.getStatus()){
                    Long refType = null;
                    if (code.contains(GlobalConstant.CODE_XUAT_DUNG)) {
                        refType = (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType();
                    } else {
                        refType = (long) ApprovalType.LIQUIDATION.getRefType();
                    }
                    AttachmentRequest request = AttachmentRequest.builder()
                            .refId(Long.valueOf(order.getOrderId()))
                            .file(file)
                            .type(AttachmentType.SUPPLEMENTARY_DOCUMENT)
                            .build();
                    fileSevices.saveAttachment(code,null, refType,
                            Status.SYSTEM_FILE, request);
                } else {
                    Long refType = null;
                    if (code.contains(GlobalConstant.CODE_XUAT_DUNG)) {
                        refType = (long) ApprovalType.DISPOSAL_USAGE_ORDER.getRefType();
                    } else {
                        refType = (long) ApprovalType.LIQUIDATION.getRefType();
                    }
                    AttachmentRequest request = AttachmentRequest.builder()
                            .refId(Long.valueOf(order.getOrderId()))
                            .file(file)
                            .type(AttachmentType.APPROVAL_REQUIRED_DOCUMENT)
                            .build();
                    fileSevices.saveAttachment(code,null, refType,
                            Status.CREATED, request);
                }
            }
        }
    }

    @Override
    public void sendTCKT(String code) {
        if (Strings.isNotBlank(code)) {
            var order = disposalDisposalUsageOrdersRepository.findByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
            if (Objects.nonNull(order)) {
                if (GlobalConstant.STATUS_BO_SUNG_HO_SO != order.getStatus()) {
                    throw new ApplicationException(GlobalConstant.ERROR_STATUS_SEND_TCKT);
                } else {
                    order.setStatus(Status.WAITING_HO_TECHNICIAN.getValue());

                    disposalDisposalUsageOrdersRepository.save(order);
                    /// log lịch sử
                    DisposalHistory historyCreate = new DisposalHistory();
                    historyCreate.setRecordId(order.getCode());
                    historyCreate.setChangeDate(LocalDateTime.now());
//                    historyCreate.setChangeBy(currentUser);
                    historyCreate.setStatus(Status.CREATED.getValue());
                    historyCreate.setDescription(GlobalConstant.LOG_HISTORY_CREATE_EXPORT_USING);
                    disposalHistoryRepository.save(historyCreate);
                }
            }
        }
    }

    @Override
    public DisposalUsageOrdersDto updateDisposalOrder(DisposalUsageOrdersDto data) {
        if (Strings.isNotBlank(data.getCode())) {
            var order = disposalDisposalUsageOrdersRepository
                    .findByCodeAndDeleted(data.getCode(),GlobalConstant.NOT_DELETE);
            if (Objects.nonNull(order)) {
                order.setRequesterUser(data.getRequesterUser());
                order.setUnitInChargeUser(data.getUnitInChargeUser());
                order.setCreateTableUser(data.getCreateTableUser());
                order.setLeaderUser(data.getLeaderUser());
                order.setDeptManagerUser(data.getDeptManagerUser());
                order.setControlledByUser(data.getControlledByUser());
                order.setSynthesizeInformationUser(data.getSynthesizeInformationUser());
                disposalDisposalUsageOrdersRepository.save(order);
                return DisposalUsageOrdersMapper.INSTANCE.toDto(order);
            }
        }
        return null;
    }


    public String generateCode(String code) {
        String warehouseCode = "HO";
        LocalDateTime current = LocalDateTime.now();
        StringBuilder currentCode = new StringBuilder();
        Date date = Date.from(current.atZone(ZoneId.systemDefault()).toInstant());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        var year = String.valueOf(calendar.get(Calendar.YEAR));
        var month = String.format("%03d", calendar.get(Calendar.MONTH) + 1);
        currentCode.append(code);
        currentCode.append(GlobalConstant.DOT);
        currentCode.append(month);
        currentCode.append(GlobalConstant.DOT);
        currentCode.append(year);
        currentCode.append(GlobalConstant.DOT);

        currentCode.append(warehouseCode);

        currentCode.append(GlobalConstant.DOT);
        Integer countServiceRequest = disposalDisposalUsageOrdersRepository.countCodeBySuffCode(currentCode.toString());
        if (countServiceRequest != null) {
            countServiceRequest = countServiceRequest + 1;
        } else {
            countServiceRequest = 1;
        }

        String endString = String.format("%05d", countServiceRequest);
        currentCode.append(endString);
        return currentCode.toString();
    }


    private Specification<DisposalWhDisposalUsageOrders> createSpecification(DisposalUsageOrderSearchParam req) {
        final Specification<DisposalWhDisposalUsageOrders> byDelete =
                (root, query, builder) -> builder.equal(root.get("deleted"), GlobalConstant.NOT_DELETE);
        /// HoanNNT fix bug anh huong boi pentest 25/04 - begin
        final Specification<DisposalWhDisposalUsageOrders> byDraft =
                (root, query, builder) ->
                        builder.notEqual(root.get("saveDraft"), GlobalConstant.SAVE_DRAFT);
        final Specification<DisposalWhDisposalUsageOrders> byDraft2 =
                (root, query, builder) ->
                        builder.isNull(root.get("saveDraft"));
        /// HoanNNT fix bug anh huong boi pentest 25/04 - end
        final Specification<DisposalWhDisposalUsageOrders> byKeyWord1 =
                (root, query, builder) ->
                        Strings.isBlank(req.getKeyword())
                                ? null
                                : builder.like(root.get("code"),
                                GlobalConstant.PERCENT +
                                        req.getKeyword() + GlobalConstant.PERCENT);
        final Specification<DisposalWhDisposalUsageOrders> byCode =
                (root, query, builder) ->
                        Strings.isBlank(req.getCode())
                                ? null
                                : builder.like(root.get("code"),
                                GlobalConstant.PERCENT + req.getCode() + GlobalConstant.PERCENT);
        final Specification<DisposalWhDisposalUsageOrders> byRequestingUnit =
                (root, query, builder) ->
                        Strings.isBlank(req.getRequestingUnit())
                                ? null
                                : builder.equal(root.get("requestingUnit"), req.getRequestingUnit());
        final Specification<DisposalWhDisposalUsageOrders> byWarehouseType =
                (root, query, builder) ->
                        Strings.isBlank(req.getWarehouseType())
                                ? null
                                : builder.equal(root.get("warehouseType"), req.getWarehouseType());
        final Specification<DisposalWhDisposalUsageOrders> byRecommendationSource =
                (root, query, builder) ->
                        Objects.isNull(req.getRecommendationSource())
                                ? null
                                : builder.equal(root.get("recommendationSource"), req.getRecommendationSource());
        final Specification<DisposalWhDisposalUsageOrders> byCreatedDTBetween =
                (root, query, builder) ->
                        Objects.isNull(req.getCreatedDTG())
                                ? null
                                : builder.between(root.get("createdDTG"),
                                DisposalDateUtils.roundToStartOfDay(req.getCreatedDTG()),
                                DisposalDateUtils.roundToEndOfDay(req.getCreatedDTG()));
        final Specification<DisposalWhDisposalUsageOrders> byStatus =
                (root, query, builder) ->
                        Objects.isNull(req.getStatus())
                                ? builder.notEqual(root.get("status"), 0)
                                : builder.and(builder.equal(root.get("status"), req.getStatus()),
                                builder.notEqual(root.get("status"), 0));
        final Specification<DisposalWhDisposalUsageOrders> byCreatedByID =
                (root, query, builder) ->
                        Strings.isBlank(req.getCreatedByID())
                                ? null
                                : builder.equal(root.get("createdByID"), req.getCreatedByID());

        log.debug("createSpec request {}", req);
        return byDelete
                .and(byDraft.or(byDraft2)) /// HoanNNT fix bug anh huong boi pentest 25/04 - begin
                .and(byKeyWord1)
                .and(byCode)
                .and(byRequestingUnit)
                .and(byWarehouseType)
                .and(byRecommendationSource)
                .and(byCreatedDTBetween)
                .and(byCreatedByID)
                .and(byStatus);
    }

    private CellStyle createHeaderCellStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

}
