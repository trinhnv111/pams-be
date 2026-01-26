package com.smart.manage_warehouse.service.impl;

import com.smart.client.utils.Const;
import com.smart.common.rest_client.PamsInventoryCommonClient;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.manage_warehouse.model.dto.*;
import com.smart.warehouse.model.dto.AttachmentDTO;
import com.smart.warehouse.services.AttachmentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.common.enums.ApprovalStatus;
import com.smart.common.enums.Status;
import com.smart.manage_warehouse.entity.CatCommodityTypeCategory;
import com.smart.manage_warehouse.entity.CatCommon;
import com.smart.manage_warehouse.model.mapper.CatCommodityTypeCategoryMapper;
import com.smart.manage_warehouse.model.request.CatCommodityTypeCategorySearchRequest;
import com.smart.manage_warehouse.repository.CatCommodityTypeCategoryRepository;
import com.smart.manage_warehouse.repository.CatCommonRepository;
import com.smart.manage_warehouse.service.CatCommodityTypeCategoryService;
import com.smart.warehouse.repository.AttachmentRepository;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class CatCommodityTypeCategoryServiceImpl implements CatCommodityTypeCategoryService {

    private final CatCommodityTypeCategoryRepository catCommodityTypeCategoryRepository;
    private final AttachmentRepository attachmentRepository;



    private final CatCommonRepository catCommonRepository;

    private final CatCommodityTypeCategoryMapper mapper = CatCommodityTypeCategoryMapper.INSTANCE;
    private final PamsInventoryCommonClient pamsInventoryCommonClient;
    private final AttachmentService attachmentService;


//    public Page<CatCommodityTypeCategoryListDTO> search(CatCommodityTypeCategorySearchRequest filter, Pageable pageable) {
//        Page<CatCommodityTypeCategoryListDTO> result = null;
//        result = catCommodityTypeCategoryRepository.findLevel3WithParentAndGrandparent(filter, pageable);
//        if (Objects.nonNull(result)) {
//            try {
//                CatCommodityTypeCategorySearchRequest request = new CatCommodityTypeCategorySearchRequest();
//                request.setType(1);
//                request.setNameLevel2(filter.getNameLevel2());
//                var lstHhLevel1 = pamsInventoryCommonClient.getCommodityTypeCategoryV2(request).getData();
//                var mapLstHhLevel1 = lstHhLevel1.stream()
//                                .filter(Objects::nonNull)
//                                .filter(el->Objects.nonNull(el.getParentID()))
//                                .filter(el -> {
//                                    String nameLevel2 = filter.getNameLevel2();
//                                    return nameLevel2 == null || el.getName().toLowerCase().contains(nameLevel2.toLowerCase());
//                                })
//                                .collect(Collectors.toMap(CatCommodityTypeCategoryAPI::getCommodityTypeCategoryID,
//                                        e->e,(e1,e2)->e1));
//                result.forEach(el->{
//                    if (Objects.nonNull(el.getParentID()) ) {
//                        var hhLevel1 = mapLstHhLevel1.get(el.getParentID());
//                        if (Objects.nonNull(hhLevel1)) {
//                            el.setNameLevel2(hhLevel1.getName());
//                        }
//                    }
//
//                });
//            } catch (Exception e) {
//                throw new ApplicationException("Lô khi kết nối đến hệ thống PAMS_INVENTORY_COMMON : " + e.getMessage());
//            }
//        }
//        return result;
//    }



    public Page<CatCommodityTypeCategoryListDTO> search(CatCommodityTypeCategorySearchRequest filter, Pageable pageable) {
        Page<CatCommodityTypeCategoryListDTO> result = null;

        try {
                CatCommodityTypeCategorySearchRequest request = new CatCommodityTypeCategorySearchRequest();
                request.setType(1);
                request.setNameLevel2(filter.getNameLevel2());
                var lstHhLevel1 = pamsInventoryCommonClient.getCommodityTypeCategoryV2(request).getData();
                var mapLstHhLevel1 = lstHhLevel1.stream()
                        .filter(Objects::nonNull)
                        .filter(el->Objects.nonNull(el.getCommodityTypeCategoryID()))
                        .filter(el -> {
                            String nameLevel2 = filter.getNameLevel2();
                            return nameLevel2 == null || el.getName().toLowerCase().contains(nameLevel2.toLowerCase());
                        })
                        .collect(Collectors.toMap(CatCommodityTypeCategoryAPI::getCommodityTypeCategoryID,
                                e->e,(e1,e2)->e1));

                List<Integer> listParentId = lstHhLevel1.stream()
                        .filter(Objects::nonNull)
                        .filter(el->Objects.nonNull(el.getCommodityTypeCategoryID()))
                        .filter(el -> {
                            String nameLevel2 = filter.getNameLevel2();
                            return nameLevel2 == null || el.getName().toLowerCase().contains(nameLevel2.toLowerCase());
                        })
                        .map(CatCommodityTypeCategoryAPI::getCommodityTypeCategoryID)
                        .filter(Objects::nonNull)
                        .distinct().toList();

                if(listParentId.isEmpty() || filter.getNameLevel2() == null || Objects.equals(filter.getNameLevel2(), "".trim())) {
                    listParentId = null;
                }
                result = catCommodityTypeCategoryRepository.findLevel3WithParentAndGrandparentV2(filter, listParentId, pageable);


                result.forEach(el->{
                    if (Objects.nonNull(el.getParentID()) ) {
                        var hhLevel1 = mapLstHhLevel1.get(el.getParentID());
                        if (Objects.nonNull(hhLevel1)) {
                            el.setNameLevel2(hhLevel1.getName());
                        }
                    }

                });
            } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory_Common Error");
            log.error("Pams_Inventory_Common Error: {}", e.getMessage());
            throw new ApplicationException("Lỗi khi kết nối đến hệ thống PAMS_INVENTORY_COMMON : " + e.getMessage());
            }
        return result;
    }

    public byte[] exportExcel(CatCommodityTypeCategorySearchRequest request) {
        log.info("Begin export excel CommodityTypeCategory list with search criteria: {}", request);
        System.setProperty("java.awt.headless", "true");
        Map<Integer, CatCommodityTypeCategoryAPI> mapLstHhLevel1 = new HashMap<>();
        try {
            var lstHhLevel1 = pamsInventoryCommonClient.getCommodityTypeCategoryV2(request).getData();
            mapLstHhLevel1 = lstHhLevel1.stream()
                    .filter(Objects::nonNull)
                    .filter(el->Objects.nonNull(el.getCommodityTypeCategoryID()))
                    .collect(Collectors.toMap(CatCommodityTypeCategoryAPI::getCommodityTypeCategoryID,
                            e->e,(e1,e2)->e1));
        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory_Common Error");
            log.error("Lỗi kết nối tới hệ thống PAMS_INVENTORY_COMMON : " + e.getMessage());
        }
        try (Workbook workbook = new XSSFWorkbook()) {
            Pageable pageable = Pageable.unpaged();
            List<CatCommodityTypeCategoryListDTO> responses = catCommodityTypeCategoryRepository.findLevel3WithParentAndGrandparent(request, pageable).getContent();
            Map<Integer, CatCommodityTypeCategoryAPI> finalMapLstHhLevel = mapLstHhLevel1;
            responses.forEach(el->{
                if (Objects.nonNull(el.getParentID()) ) {
                    var hhLevel1 = finalMapLstHhLevel.get(el.getParentID());
                    if (Objects.nonNull(hhLevel1)) {
                        el.setNameLevel2(hhLevel1.getName());
                    }
                }

            });
            Sheet sheet = workbook.createSheet("DANH SÁCH DANH MỤC HÀNG HÓA");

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
            String[] headers = {
                    "STT",
                    "Mã hàng hóa cấp 2",
                    "Tên HHVT cấp 2",
                    "Tên card portal",
                    "Tên HHVT cấp 1",
                    "Loại sản phẩm",
                    "Tổ chức phát hành thẻ",
                    "Loại thẻ quốc tế/nội địa",
                    "Hạng thẻ",
                    "Khối",
                    "Trạng thái hàng hóa",
                    "Trạng thái phê duyệt",
            };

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
            dataStyle.setAlignment(HorizontalAlignment.LEFT);
            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            dataStyle.setWrapText(true);

            int rowNum = 1;
            for (CatCommodityTypeCategoryListDTO detail : responses) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue((double) rowNum - 1);
                row.createCell(1).setCellValue(detail.getCode() != null ? detail.getCode() : "");
                row.createCell(2).setCellValue(detail.getNameLevel3() != null ? detail.getNameLevel3() : "");
                row.createCell(3).setCellValue(detail.getNameCardPortal() != null ? detail.getNameCardPortal() : "");
                row.createCell(4).setCellValue(detail.getNameLevel2() != null ? detail.getNameLevel2() : "");
                row.createCell(5).setCellValue(detail.getCardGroup() != null ? detail.getCardGroup() : "");
                row.createCell(6).setCellValue(detail.getCardIssuer() != null ? detail.getCardIssuer() : "");
                row.createCell(7).setCellValue(detail.getProductLine() != null ? detail.getProductLine() : "");
                row.createCell(8).setCellValue(detail.getCardRank() != null ? detail.getCardRank() : "");
                row.createCell(9).setCellValue(detail.getDepartment() != null ? detail.getDepartment() : "");
                row.createCell(10).setCellValue(detail.getStatus() != null ? detail.getStatus().getDescription() : "");
                row.createCell(11).setCellValue(detail.getApprovalStatus() != null ? detail.getApprovalStatus().getDescription() : "");

                for (int i = 0; i < headers.length; i++) {
                    row.getCell(i).setCellStyle(dataStyle);
                }
                row.setHeight((short) -1);
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                int maxWidth = 30 * 256;
                if (sheet.getColumnWidth(i) > maxWidth) {
                    sheet.setColumnWidth(i, maxWidth);
                }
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
    public void importExcel(MultipartFile file) {
        log.info("Begin import excel for CommodityTypeCategory");

        List<CatCommodityTypeCategoryImportDTO> importDTOs = new ArrayList<>();

        CatCommodityTypeCategorySearchRequest request = new CatCommodityTypeCategorySearchRequest();
        request.setType(1);
        Map<String,CatCommodityTypeCategoryAPI> mapHHDVc1;
        try {
            var lstHhLevel1 = pamsInventoryCommonClient.getCommodityTypeCategoryV2(request).getData();
            if (CollectionUtils.isNotEmpty(lstHhLevel1)) {
                mapHHDVc1 = lstHhLevel1.stream()
                        .filter(Objects::nonNull)
                        .filter(e-> Objects.nonNull(e.getCode()))
                        .collect(Collectors.toMap(CatCommodityTypeCategoryAPI::getCode,e->e,(e1,e2)->e1));
            } else {
                throw new ApplicationException("Không lấy được thông tin HHDV cấp 2 từ PAMS_INVENTORY_COMMON, vui lòng kiểm tra lại!");
            }
        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory_Common Error");
            log.error("Lỗi kết nối tới hệ thống PAMS_INVENTORY_COMMON : " + e.getMessage());
            throw new ApplicationException("Lỗi khi kết nối đến hệ thống PAMS_INVENTORY_COMMON : " + e.getMessage());
        }

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                throw new ApplicationException("File Excel không có sheet nào!");
            }

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new ApplicationException("File Excel không có header!");
            }

            int expectedColumns = 16;
            if (headerRow.getLastCellNum() < expectedColumns) {
                throw new ApplicationException("File Excel không đủ cột, yêu cầu 16 cột!");
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String code = getCellValueAsString(row.getCell(0));
                String nameLevel3 = getCellValueAsString(row.getCell(1));
                String shortCommodityName = getCellValueAsString(row.getCell(3));
                String level2CardHintCode = getCellValueAsString(row.getCell(4));
                String codeLevel2 = getCellValueAsString(row.getCell(5));
                String cardGroup = getCellValueAsString(row.getCell(6));
                String cardIssuer = getCellValueAsString(row.getCell(7));
                String cardRank = getCellValueAsString(row.getCell(8));
                String productLine = getCellValueAsString(row.getCell(10));
                String feeCode = getCellValueAsString(row.getCell(11));
                if (Strings.isBlank(code) || Strings.isBlank(nameLevel3)
                        || Strings.isBlank(shortCommodityName) || Strings.isBlank(level2CardHintCode)
                        || Strings.isBlank(codeLevel2)) {
                    continue;
                }

                List<String> values = new ArrayList<>();
                if(code.startsWith(GlobalConstant.CODE_PHOI_THE)){
                    values = Arrays.asList(code, nameLevel3, codeLevel2, cardGroup, cardIssuer, cardRank, productLine, feeCode);
                } else {
                    values = Arrays.asList(code, nameLevel3, codeLevel2);
                }

                if (values.stream().allMatch(StringUtils::isEmpty)) {
                    continue;
                }

                checkRequiredFields(i, values);

                CatCommodityTypeCategoryImportDTO dto = new CatCommodityTypeCategoryImportDTO();
                dto.setCode(code);                                                     // Mã hàng hóa cấp 2
                dto.setNameLevel3(nameLevel3);                                          // Tên HHVT cấp 2
                dto.setNameCardPortal(getCellValueAsString(row.getCell(2)));          // Tên card portal
                dto.setShortCommodityName(shortCommodityName);                          // Tên hàng hóa rút gọn
                dto.setLevel2CardHintCode(level2CardHintCode);                          // Tên gợi nhớ cho thẻ C2
                dto.setCodeLevel2(codeLevel2);                                          // Mã HHVT cấp 1
                dto.setCardGroup(cardGroup);                                             // Loại sản phẩm
                dto.setCardIssuer(cardIssuer);                                          // Tổ chức phát hành thẻ
                dto.setCardRank(cardRank);                                              // Hạng thẻ
                dto.setDepartment(getCellValueAsString(row.getCell(9)));              // Khối
                dto.setProductLine(productLine);                                         // Loại ghi nợ/ghi có
                dto.setFeeCode(feeCode);                                                 // Mã phí
                dto.setProductTypeTE66(getCellValueAsString(row.getCell(12)));        // Loại sản phẩm - TE66
                dto.setCardRankTE66(getCellValueAsString(row.getCell(13)));           // Hạng thẻ - TE66
                dto.setCardBlankTE66(getCellValueAsString(row.getCell(14)));          // Phôi thẻ - TE66
                dto.setBlankTypeTE66(getCellValueAsString(row.getCell(15)));         // Loại phôi - TE66
                dto.setRowNum((long) (i+1));

                importDTOs.add(dto);
            }

        } catch (Exception e) {
            log.error("Error while reading Excel file: ", e);
            throw new ApplicationException("Lỗi khi đọc file Excel: " + e.getMessage());
        }

        List<CatCommodityTypeCategory> entities = new ArrayList<>();
        Collections.reverse(importDTOs);
        List<String> errors = new ArrayList<>();
        for (int i = 0; i < importDTOs.size(); i++) {
            CatCommodityTypeCategoryImportDTO dto = importDTOs.get(i);
            List<CatCommodityTypeCategory> codeCheck = catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(dto.getCode(),ApprovalStatus.APPROVED, 0);
            List<CatCommodityTypeCategory> codeCheck1 = catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(dto.getCode(),ApprovalStatus.PENDING, 0);
            if (CollectionUtils.isNotEmpty(codeCheck) || CollectionUtils.isNotEmpty(codeCheck1)) {
                throw new ApplicationException("Mã hàng hóa " + dto.getCode() + " đã tồn tại!");
            }
            List<String> errorEmpty = new ArrayList<>();
            List<String> errorLength = new ArrayList<>();
            /// Validate HoanNNT-SSV-19-8
            if (StringUtils.isBlank(dto.getCode())) {
                errorEmpty.add("Mã HHVT cấp 2");
            } else if (dto.getCode().length() > 30) {
                errorLength.add("Mã HHVT cấp 2 không được quá 30 ký tự ");
            } else {
                if (StringUtils.isBlank(dto.getCodeLevel2())) {
                    errorEmpty.add("Tên HHVT cấp 1");
                } else if (dto.getCodeLevel2().length() > 250) {
                    errorLength.add("Tên HHVT cấp 1 không được quá 250 ký tự ");
                }
                if (StringUtils.isBlank(dto.getNameLevel3())) {
                    errorEmpty.add("Tên HHVT cấp 2");
                } else if (dto.getNameLevel3().length() > 250) {
                    errorLength.add("Tên HHVT cấp 2 không được quá 250 ký tự ");
                }
                if(dto.getCode().startsWith(GlobalConstant.CODE_PHOI_THE) || dto.getCode().startsWith(GlobalConstant.CODE_PHOI_THE_53)){
                    if (StringUtils.isBlank(dto.getShortCommodityName())) {
                        errorEmpty.add("Tên hàng hóa rút gọn");
                    } else if (dto.getShortCommodityName().length() > 250) {
                        errorLength.add("Tên hàng hóa rút gọn không được quá 250 ký tự ");
                    }
                    if (StringUtils.isBlank(dto.getLevel2CardHintCode())) {
                        errorEmpty.add("Mã gợi nhớ cho thẻ cấp 2");
                    } else if (dto.getLevel2CardHintCode().length() > 45) {
                        errorLength.add("Mã gợi nhớ cho thẻ cấp 2 không được quá 45 ký tự ");
                    }
                    if (StringUtils.isBlank(dto.getFeeCode())) {
                        errorEmpty.add("Mã phí");
                    } else if (dto.getFeeCode().length() > 250) {
                        errorLength.add("Mã phí không được quá 250 ký tự ");
                    }
                    if (StringUtils.isBlank(dto.getCardGroup())) {
                        errorEmpty.add("Loại sản phẩm");
                    } else if (dto.getCardGroup().length() > 50) {
                        errorLength.add("Loại sản phẩm không được quá 50 ký tự");
                    }
                }
                if(dto.getCode().startsWith(GlobalConstant.CODE_PHOI_THE)){
                    if (StringUtils.isBlank(dto.getNameCardPortal())) {
                        errorEmpty.add("Tên trên card portal");
                    } else if (dto.getNameCardPortal().length() > 250) {
                        errorLength.add("Tên trên card portal không được quá 250 ký tự ");
                    }
                    if (StringUtils.isBlank(dto.getProductLine())) {
                        errorEmpty.add("Loại thẻ quốc tế/nội địa");
                    } else if (dto.getProductLine().length() > 50) {
                        errorLength.add("Loại thẻ quốc tế/nội địa không được quá 50 ký tự");
                    }
                    if (StringUtils.isBlank(dto.getCardIssuer())) {
                        errorEmpty.add("Tổ chức phát hành thẻ");
                    } else if (dto.getCardIssuer().length() > 50) {
                        errorLength.add("Tổ chức phát hành thẻ không được quá 50 ký tự");
                    }
                    if (StringUtils.isBlank(dto.getCardRank())) {
                        errorEmpty.add("Hạng thẻ");
                    } else if (dto.getCardRank().length()  > 50) {
                        errorLength.add("Hạng thẻ không được quá 50 ký tự ");
                    }
                    if (StringUtils.isBlank(dto.getDepartment())) {
                        errorEmpty.add("Khối");
                    } else if (dto.getDepartment().length()  > 250) {
                        errorLength.add("Khối không được quá 250 ký tự ");
                    }
                }
            }
            StringBuilder errorText = new StringBuilder();
            if (CollectionUtils.isNotEmpty(errorEmpty)) {
                errorText.append("Dòng ").append(dto.getRowNum()).append(": ");
                var error = String.join(", ", errorEmpty);
                errorText.append(error).append(" không được để trống");
            }
            if (CollectionUtils.isNotEmpty(errorLength)) {
                if (Strings.isBlank(errorText.toString())) {
                    errorText.append("Dòng ").append(dto.getRowNum()).append(": ");
                }
                var error = String.join(", ", errorLength);
                errorText.append(", ").append(error);
            }
            if (Strings.isNotBlank(errorText.toString())) {
                errors.add(errorText.toString());
            }
            /// Pass validate HoanNNT-SSV-19-8 END


            CatCommodityTypeCategory entity = new CatCommodityTypeCategory();

            entity.setCode(Strings.isNotBlank(dto.getCode().trim()) ? dto.getCode().trim() : null);
            entity.setName(Strings.isNotBlank(dto.getNameLevel3().trim()) ? dto.getNameLevel3().trim() : null);
            entity.setNameCardPortal(Strings.isNotBlank(dto.getNameCardPortal()) ? dto.getNameCardPortal().trim() : null);
            entity.setLevel(3);
//            entity.setStatus(Status.CREATED);
//            entity.setStatus(Status.WAITING_APPROVAL);
            entity.setStatus(null);
            entity.setApprovalStatus(ApprovalStatus.PENDING);
            entity.setDeleted(0); // Mặc định chưa xóa
            entity.setProductTypeTE66(dto.getProductTypeTE66());
            entity.setCardRankTE66(dto.getCardRankTE66());
            entity.setCardBlankTE66(dto.getCardBlankTE66());
            entity.setBlankTypeTE66(dto.getBlankTypeTE66());
            entity.setFeeCode(dto.getFeeCode());
            entity.setShortCommodityName(dto.getShortCommodityName());
            /// Bỏ không lưu HHDV cấp 1 nữa

            if (dto.getCardGroup() != null && !dto.getCardGroup().isEmpty()) {
                Optional<CatCommon> cardGroupOpt = catCommonRepository.findByCommonNameAndCommonType(dto.getCardGroup(),
                        GlobalConstant.COMMON_TYPE_CARD_GROUP);
                if (cardGroupOpt.isPresent()) {
                    entity.setCardGroup(cardGroupOpt.get().getCommonCode());
                } else {
                    throw new ApplicationException("Loại sản phẩm " + dto.getCardGroup() + " không tồn tại!");
                }
            }

            if (dto.getCardIssuer() != null && !dto.getCardIssuer().isEmpty()) {
                Optional<CatCommon> cardIssuerOpt = catCommonRepository.findByCommonNameAndCommonType(dto.getCardIssuer(),
                        GlobalConstant.COMMON_TYPE_CARD_ISSUER);
                if (cardIssuerOpt.isPresent()) {
                    entity.setCardIssuer(cardIssuerOpt.get().getCommonCode());
                } else {
                    throw new ApplicationException("Tổ chức phát hành thẻ " + dto.getCardIssuer() + " không tồn tại!");
                }
            }

            if (dto.getProductLine() != null && !dto.getProductLine().isEmpty()) {
                Optional<CatCommon> productLineOpt = catCommonRepository.findByCommonNameAndCommonType(dto.getProductLine(),
                        GlobalConstant.COMMON_TYPE_PRODUCT_LINE);
                if (productLineOpt.isPresent()) {
                    entity.setProductLine(productLineOpt.get().getCommonCode());
                } else {
                    throw new ApplicationException("Dòng sản phẩm " + dto.getProductLine() + " không tồn tại!");
                }
            }

            if (dto.getCardRank() != null && !dto.getCardRank().isEmpty()) {
                Optional<CatCommon> cardRankOpt = catCommonRepository.findByCommonNameAndCommonType(dto.getCardRank(),
                        GlobalConstant.COMMON_TYPE_CARD_RANK);
                if (cardRankOpt.isPresent()) {
                    entity.setCardRank(cardRankOpt.get().getCommonCode());
                } else {
                    throw new ApplicationException("Hạng thẻ " + dto.getCardRank() + " không tồn tại!");
                }
            }

//            if (dto.getCardLine() != null && !dto.getCardLine().isEmpty()) {
//                Optional<CatCommon> cardLineOpt = catCommonRepository.findByCommonNameAndCommonType(dto.getCardLine());
//                if (cardLineOpt.isPresent()) {
//                    entity.setCardLine(cardLineOpt.get().getCommonCode());
//                } else {
//                    throw new ApplicationException("Dòng thẻ " + dto.getCardLine() + " không tồn tại!");
//                }
//            }

            if (dto.getDepartment() != null && !dto.getDepartment().isEmpty()) {
                Optional<CatCommon> departmentOpt = catCommonRepository.findByCommonNameAndCommonType(dto.getDepartment(),
                        GlobalConstant.COMMON_TYPE_DEPARTME);
                if (departmentOpt.isPresent()) {
                    entity.setDepartment(departmentOpt.get().getCommonCode());
                } else {
                    throw new ApplicationException("Khối " + dto.getDepartment() + " không tồn tại!");
                }
            }

//            if (dto.getPersonalizedPrintingLocation() != null && !dto.getPersonalizedPrintingLocation().isEmpty()) {
//                Optional<CatCommon> locationOpt = catCommonRepository.findByCommonNameAndCommonType(dto.getPersonalizedPrintingLocation());
//                if (locationOpt.isPresent()) {
//                    entity.setPersonalizedPrintingLocation(locationOpt.get().getCommonCode());
//                } else {
//                    throw new ApplicationException("Nơi cá thể hóa " + dto.getPersonalizedPrintingLocation() + " không tồn tại!");
//                }
//            }

//            if (dto.getPersonalizedPrintingMethod() != null && !dto.getPersonalizedPrintingMethod().isEmpty()) {
//                Optional<CatCommon> methodOpt = catCommonRepository.findByCommonNameAndCommonType(dto.getPersonalizedPrintingMethod());
//                if (methodOpt.isPresent()) {
//                    entity.setPersonalizedPrintingMethod(methodOpt.get().getCommonCode());
//                } else {
//                    throw new ApplicationException("Hình thức cá thể hóa " + dto.getPersonalizedPrintingMethod() + " không tồn tại!");
//                }
//            }

            if(StringUtils.isNotBlank(dto.getLevel2CardHintCode())) {
                List<CatCommodityTypeCategory> existingLevel2CardHintCode = catCommodityTypeCategoryRepository.
                        findByLevel2CardHintCodeAndDeletedAndApprovalStatus(dto.getLevel2CardHintCode(), 0, ApprovalStatus.APPROVED);
                List<CatCommodityTypeCategory> existingLevel2CardHintCode1 = catCommodityTypeCategoryRepository.
                        findByLevel2CardHintCodeAndDeletedAndApprovalStatus(dto.getLevel2CardHintCode(), 0, ApprovalStatus.PENDING);
                if (CollectionUtils.isNotEmpty(existingLevel2CardHintCode)
                || CollectionUtils.isNotEmpty(existingLevel2CardHintCode1)) {
                    throw new ApplicationException("Mã gợi nhớ cho thẻ " + dto.getLevel2CardHintCode() + " đã tồn tại!");
                } else {
                    entity.setLevel2CardHintCode(dto.getLevel2CardHintCode().trim());
                }
            }
            if (Strings.isNotBlank(dto.getCodeLevel2())) {
                var parent = mapHHDVc1.get(dto.getCodeLevel2());
                if (Objects.isNull(parent) || Objects.isNull(parent.getCommodityTypeCategoryID())) {
                    throw new ApplicationException("Mã HHVT cấp 1 " + dto.getCodeLevel2() + " không có trong hệ thống, vui lòng kiểm tra lại!");
                } else {
                    entity.setParentID(parent.getCommodityTypeCategoryID());
                }
            }
            entities.add(entity);
        }
        /// Check trùng trong file HoanNNT-SSV-19-8
        Map<String, List<CatCommodityTypeCategoryImportDTO>> groupCode = importDTOs.stream()
                .collect(Collectors.groupingBy(CatCommodityTypeCategoryImportDTO::getCode));
        groupCode.forEach((key, value) -> {
            if (value.size() > 1) {
                errors.add("Trùng thông tin Mã hàng hóa cấp 2 " + key + " trong file ");
            }
        });
        Map<String, List<CatCommodityTypeCategoryImportDTO>> groupHintCode = importDTOs.stream()
                .collect(Collectors.groupingBy(CatCommodityTypeCategoryImportDTO::getLevel2CardHintCode));
        groupHintCode.forEach((key, value) -> {
            if (value.size() > 1) {
                errors.add("Trùng thông tin Tên gợi nhớ " + key + " trong file ");
            }
        });
        if (CollectionUtils.isNotEmpty(errors)) {
            var error = String.join("; \n", errors);
            throw new ApplicationException(error);
        }

        try {
            catCommodityTypeCategoryRepository.saveAll(entities);
            log.info("Successfully imported {} CommodityTypeCategory records", entities.size());
        } catch (Exception e) {
            log.error("Error while saving CommodityTypeCategory records: ", e);
            throw new ApplicationException("Lỗi khi lưu dữ liệu vào database: " + e.getMessage());
        }
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return null;
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                BigDecimal bd = new BigDecimal(Double.toString(cell.getNumericCellValue()));
                return bd.setScale(0, BigDecimal.ROUND_DOWN).toPlainString();
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return null;
        }
    }

    @Override
    public CatCommodityTypeCategoryDTO getDetailById(Integer id) {
        Optional<CatCommodityTypeCategoryDTO> result = catCommodityTypeCategoryRepository.findDetailById(id);


        if (!result.isPresent()) {
            throw new ApplicationException("Bản ghi với ID " + id + " không tồn tại!");
        }
        CatCommodityTypeCategorySearchRequest request = new CatCommodityTypeCategorySearchRequest();
        request.setType(1);
        try {
            var lstHhLevel1 = pamsInventoryCommonClient.getCommodityTypeCategoryV2(request).getData();
            if (Objects.nonNull(result.get().getParentID()) ) {
                var hhLevel1 = lstHhLevel1.stream()
                        .filter(Objects::nonNull)
                        .filter(e-> Objects.nonNull(e.getCommodityTypeCategoryID()) &&
                                e.getCommodityTypeCategoryID().equals(result.get().getParentID()))
                        .findFirst().orElse(null);
                if (Objects.nonNull(hhLevel1)) {
                    result.get().setCodeLevel2(hhLevel1.getCode());
                }
            }

        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Inventory_Common Error");
            log.error("Lỗi kết nối tới hệ thống PAMS_INVENTORY_COMMON : " + e.getMessage());
            throw new ApplicationException("Lỗi khi kết nối đến hệ thống PAMS_INVENTORY_COMMON : " + e.getMessage());
        }
//        List<WhAttachmentEntity> files = attachmentRepository.findAllByRefIdAndDeleted(Long.valueOf(id), 0);
        List<FileDTO> lst = new ArrayList<>();
//        files.forEach(t -> {
//            FileDTO f = new FileDTO();
//            f.setFileName(t.getFileName());
//            f.setCreatedDate(t.getCreatedDTGUTC());
//            f.setUserCreated(t.getCreatedBy());
//            f.setId(Long.valueOf(t.getAttachmentId()));
//            lst.add(f);
//        });
        Page<AttachmentDTO> files = attachmentService.getAttachmentByRefId(5, Math.toIntExact(Long.valueOf(id)), 0, 100);
        if(files != null && !files.isEmpty()) {
            files.forEach(t -> {
                FileDTO f = new FileDTO();
                f.setFileName(t.getFileName());
                f.setCreatedDate(t.getCreatedDTGUTC());
                f.setUserCreated(t.getCreatedBy());
                f.setId(Long.valueOf(t.getAttachmentId()));
                lst.add(f);
            });
        }

        result.get().setListFiles(lst);

        return result.get();
    }

    @Override
    public CatCommodityTypeCategoryDTO save(CatCommodityTypeCategoryDTO dto) {
        /// Validate HoanNNT-SSV-19-8
        List<String> errorEmpty = new ArrayList<>();
        List<String> errorLength = new ArrayList<>();
        if(dto.getCode() !=null){
            dto.setCode(dto.getCode().trim());
        }

        if (StringUtils.isBlank(dto.getCode())) {
            errorEmpty.add("Mã HHVT cấp 2");
        } else if (dto.getCode().length() > 30) {
            errorLength.add("Mã HHVT cấp 2 không được quá 30 ký tự ");
        } else {
            if (StringUtils.isBlank(dto.getCodeLevel2())) {
                errorEmpty.add("Tên HHVT cấp 1");
            } else if (dto.getCodeLevel2().length() > 250) {
                errorLength.add("Tên HHVT cấp 1 không được quá 250 ký tự ");
            }
            if (StringUtils.isBlank(dto.getNameLevel3())) {
                errorEmpty.add("Tên HHVT cấp 2");
            } else if (dto.getNameLevel3().length() > 250) {
                errorLength.add("Tên HHVT cấp 2 không được quá 250 ký tự ");
            }
            if(dto.getCode().startsWith(GlobalConstant.CODE_PHOI_THE) || dto.getCode().startsWith(GlobalConstant.CODE_PHOI_THE_53)){
                if (StringUtils.isBlank(dto.getShortCommodityName())) {
                    errorEmpty.add("Tên hàng hóa rút gọn");
                } else if (dto.getShortCommodityName().length() > 250) {
                    errorLength.add("Tên hàng hóa rút gọn không được quá 250 ký tự ");
                }
                if (StringUtils.isBlank(dto.getLevel2CardHintCode())) {
                    errorEmpty.add("Mã gợi nhớ cho thẻ cấp 2");
                } else if (dto.getLevel2CardHintCode().length() > 45) {
                    errorLength.add("Mã gợi nhớ cho thẻ cấp 2 không được quá 45 ký tự ");
                }
                if (StringUtils.isBlank(dto.getFeeCode())) {
                    errorEmpty.add("Mã phí");
                } else if (dto.getFeeCode().length() > 250) {
                    errorLength.add("Mã phí không được quá 250 ký tự ");
                }
                if (StringUtils.isBlank(dto.getCardGroup())) {
                    errorEmpty.add("Loại sản phẩm");
                } else if (dto.getCardGroup().length() > 50) {
                    errorLength.add("Loại sản phẩm không được quá 50 ký tự");
                }
            }
            if(dto.getCode().startsWith(GlobalConstant.CODE_PHOI_THE)){
                if (StringUtils.isBlank(dto.getNameCardPortal())) {
                    errorEmpty.add("Tên trên card portal");
                } else if (dto.getNameCardPortal().length() > 250) {
                    errorLength.add("Tên trên card portal không được quá 250 ký tự ");
                }
                if (StringUtils.isBlank(dto.getProductLine())) {
                    errorEmpty.add("Loại thẻ quốc tế/nội địa");
                } else if (dto.getProductLine().length() > 50) {
                    errorLength.add("Loại thẻ quốc tế/nội địa không được quá 50 ký tự");
                }
                if (StringUtils.isBlank(dto.getCardIssuer())) {
                    errorEmpty.add("Tổ chức phát hành thẻ");
                } else if (dto.getCardIssuer().length() > 50) {
                    errorLength.add("Tổ chức phát hành thẻ không được quá 50 ký tự");
                }
                if (StringUtils.isBlank(dto.getCardRank())) {
                    errorEmpty.add("Hạng thẻ");
                } else if (dto.getCardRank().length()  > 50) {
                    errorLength.add("Hạng thẻ không được quá 50 ký tự ");
                }
                if (StringUtils.isBlank(dto.getDepartment())) {
                    errorEmpty.add("Khối");
                } else if (dto.getDepartment().length()  > 250) {
                    errorLength.add("Khối không được quá 250 ký tự ");
                }
            }
        }

        if (CollectionUtils.isNotEmpty(errorEmpty)) {
            var error = String.join(", ", errorEmpty);
            throw new ApplicationException(error + " không được để trống !");
        } else if (CollectionUtils.isNotEmpty(errorLength)) {
            var error = String.join(", ", errorLength);
            throw new ApplicationException(error);
        }
        /// Pass validate HoanNNT-SSV-19-8 END

        CatCommodityTypeCategory entity;
        if (dto.getCommodityTypeCategoryId() != null) {
            // Update: Nếu DTO có commodityTypeCategoryId, tìm entity
            entity = catCommodityTypeCategoryRepository.findByCommodityTypeCategoryIdAndDeleted(dto.getCommodityTypeCategoryId(), 0)
                    .orElseThrow(() -> new ApplicationException("Bản ghi với ID " + dto.getCommodityTypeCategoryId() + " không tồn tại!"));
            if (Objects.isNull(entity)) {
                throw new ApplicationException("Không tìm thấy danh mục hàng hóa này trong hệ thống");
            }
            if(Objects.nonNull(dto.getIsSuspend()) && dto.getIsSuspend()) {
                if (!entity.getStatus().equals(Status.IS_ACTIVE)) {
                    throw new ApplicationException("Danh mục hàng hóa đang ở trạng thái không hoạt động");
                }
                entity.setStatus(Status.IN_ACTIVE);
            } else if(Objects.nonNull(dto.getBackEdit()) && dto.getBackEdit()) {
                if (!entity.getApprovalStatus().equals(ApprovalStatus.REJECTED)) {
                    throw new ApplicationException("Chỉ được chuyển chỉnh sửa danh mục bị từ chối");
                }
                entity.setApprovalStatus(ApprovalStatus.PENDING);
                entity.setStatus(null);
            } else {
                /// cập nhật
                if (!entity.getCode().equals(dto.getCode())) {
                    List<CatCommodityTypeCategory> codeCheck = catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(dto.getCode(), ApprovalStatus.APPROVED, 0);
                    List<CatCommodityTypeCategory> codeCheck1 = catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(dto.getCode(), ApprovalStatus.PENDING, 0);
                    if (CollectionUtils.isNotEmpty(codeCheck) || CollectionUtils.isNotEmpty(codeCheck1)) {
                        throw new ApplicationException("Mã hàng hóa " + dto.getCode() + " đã tồn tại!");
                    }
                }
                if (!entity.getLevel2CardHintCode().equals(dto.getLevel2CardHintCode())) {
                    List<CatCommodityTypeCategory> existingLevel2CardHintCode = catCommodityTypeCategoryRepository.
                            findByLevel2CardHintCodeAndDeletedAndApprovalStatus(dto.getLevel2CardHintCode(), 0, ApprovalStatus.APPROVED);
                    List<CatCommodityTypeCategory> existingLevel2CardHintCode1 = catCommodityTypeCategoryRepository.
                            findByLevel2CardHintCodeAndDeletedAndApprovalStatus(dto.getLevel2CardHintCode(), 0, ApprovalStatus.PENDING);
                    if (CollectionUtils.isNotEmpty(existingLevel2CardHintCode)
                            || CollectionUtils.isNotEmpty(existingLevel2CardHintCode1)) {
                        throw new ApplicationException("Mã gợi nhớ cho thẻ " + dto.getLevel2CardHintCode() + " đã tồn tại!");
                    }
                }

                // Cập nhật entity từ DTO
                mapper.updateEntityFromDTO(dto, entity);

                if (dto.getApprovalStatus() != null) {
                    if (dto.getApprovalStatus() == ApprovalStatus.APPROVED) {
                        entity.setStatus(Status.IS_ACTIVE);
//                    entity.setApprovalStatus(ApprovalStatus.APPROVED);
                        entity.setApprovalStatus(ApprovalStatus.APPROVED);
                    } else if (dto.getApprovalStatus() == ApprovalStatus.REJECTED) {
//                    entity.setStatus(Status.UNIT_REJECTED);
                        entity.setStatus(null);
                        entity.setApprovalStatus(ApprovalStatus.REJECTED);
//                    entity.setApprovalStatus(ApprovalStatus.REJECTED);
                    } else {
                        entity.setStatus(null);
                    }
                } else {
//                entity.setStatus(Status.WAITING_APPROVAL);
                }
            }
            entity.setDeleted(0);
        } else {
            List<CatCommodityTypeCategory> codeCheck = catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(dto.getCode(),ApprovalStatus.APPROVED, 0);
            List<CatCommodityTypeCategory> codeCheck1 = catCommodityTypeCategoryRepository.findByCodeAndApprovalStatusAndDeleted(dto.getCode(),ApprovalStatus.PENDING, 0);
            if (CollectionUtils.isNotEmpty(codeCheck) || CollectionUtils.isNotEmpty(codeCheck1)) {
                throw new ApplicationException("Mã hàng hóa " + dto.getCode() + " đã tồn tại!");
            }
            List<CatCommodityTypeCategory> existingLevel2CardHintCode = catCommodityTypeCategoryRepository.
                    findByLevel2CardHintCodeAndDeletedAndApprovalStatus(dto.getLevel2CardHintCode(), 0, ApprovalStatus.APPROVED);
            List<CatCommodityTypeCategory> existingLevel2CardHintCode1 = catCommodityTypeCategoryRepository.
                    findByLevel2CardHintCodeAndDeletedAndApprovalStatus(dto.getLevel2CardHintCode(), 0, ApprovalStatus.PENDING);
            if (CollectionUtils.isNotEmpty(existingLevel2CardHintCode)
            || CollectionUtils.isNotEmpty(existingLevel2CardHintCode1)) {
                throw new ApplicationException("Mã gợi nhớ cho thẻ " + dto.getLevel2CardHintCode() + " đã tồn tại!");
            }


            entity = mapper.toEntity(dto);

            entity.setLevel(3);
            entity.setApprovalStatus(ApprovalStatus.PENDING);
            entity.setStatus(null);
//            entity.setStatus(Status.WAITING_APPROVAL);
            entity.setDeleted(0);
            entity.setCreatedDTG(LocalDateTime.now());
            entity.setCreatedBy("SYSTEM_USER");
        }


        entity = catCommodityTypeCategoryRepository.save(entity);

        CatCommodityTypeCategoryDTO result = mapper.toDTO(entity);
        result.setNameLevel2(dto.getNameLevel2());

        return result;
    }


    @Override
    public List<String> getNamesByLevel(Integer level) {
        return catCommodityTypeCategoryRepository.findNamesByLevel(level);
    }

    @Override
    public Boolean delete(Integer id) {
        var catCommodityTypeCategory = catCommodityTypeCategoryRepository.findById(id).orElseThrow(() ->new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR));
        if (catCommodityTypeCategory.getDeleted() == 1){
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
        if (catCommodityTypeCategory.getApprovalStatus() != ApprovalStatus.PENDING
                && catCommodityTypeCategory.getStatus() != Status.WAITING_APPROVAL
                && catCommodityTypeCategory.getApprovalStatus() != ApprovalStatus.REJECTED){
            throw new ApplicationException("Chỉ có thể xóa bản ghi khi trạng thái là chờ phê duyệt hoặc từ chối");
        }
        catCommodityTypeCategory.setDeleted(1);
        catCommodityTypeCategoryRepository.save(catCommodityTypeCategory);
        return true;
    }

    private void checkRequiredFields(int rowIndex, List<String> values) {
        for (int colIndex = 0; colIndex < values.size(); colIndex++) {
            if (StringUtils.isEmpty(values.get(colIndex))) {
                throw new RuntimeException("Thiếu dữ liệu tại dòng số " + rowIndex);
            }
        }
    }

}

