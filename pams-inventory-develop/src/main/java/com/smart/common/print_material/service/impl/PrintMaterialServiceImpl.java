package com.smart.common.print_material.service.impl;

import com.smart.common.print_material.model.dto.PrintMaterialExcel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.exceptions.ApplicationException;
import com.smart.common.print_material.entity.PrintMaterialCommodityConfigDetail;
import com.smart.common.print_material.model.dto.PMCommodityConfigDetailDto;
import com.smart.common.print_material.model.dto.PMCommodityTypeCategoryDto;
import com.smart.common.print_material.model.dto.PMCommonDto;
import com.smart.common.print_material.repository.PrintMaterialCommodityConfigDetailRepository;
import com.smart.common.print_material.repository.PrintMaterialCommodityTypeCategoryRepository;
import com.smart.common.print_material.repository.PrintMaterialCommonRepository;
import com.smart.common.print_material.service.PrintMaterialService;
import com.smart.disposal_usage.model.dto.IResponseCommodityConfigDc;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrintMaterialServiceImpl implements PrintMaterialService {
    private final PrintMaterialCommodityTypeCategoryRepository printMaterialCommodityTypeCategoryRepository;
    private final PrintMaterialCommodityConfigDetailRepository printMaterialCommodityConfigDetailRepository;
    private final PrintMaterialCommonRepository printMaterialCommonRepository;

    @Override
    public List<PMCommodityTypeCategoryDto> findCommodityTypeCategoryWithLevel3(String searchText) {
        return printMaterialCommodityTypeCategoryRepository.findCommodityTypeCategoryWithLevel3(searchText);
    }

    @Override
    public List<PMCommodityConfigDetailDto> findByCommodityCode(String commodityCode, String printLocation) {
        return printMaterialCommodityConfigDetailRepository.findByCommodityCode(commodityCode, printLocation);
    }

    @Override
    public List<PMCommodityTypeCategoryDto> findPrintMaterial(String searchText) {
        return printMaterialCommodityTypeCategoryRepository.findPrintMaterial(searchText);
    }

    @Override
    public void saveCommodityConfigDetails(String commodityCode, String printLocation, List<PMCommodityConfigDetailDto> details) throws Exception {
        if (details == null || details.isEmpty()) {
            throw new ApplicationException("Danh sách chi tiết không được rỗng");
        }

        String commodityName = findNameByCode(commodityCode, printLocation);
        if (commodityName != null) {
            throw new ApplicationException("Đã có cấu hình cho hàng hóa " +commodityName +
                    " tại nơi in " + findByCommonCode(printLocation));
        }
        checkDuplicateCommodityCode52(details);
        String commondityConfigCode = generateCommondityConfigCode();

        details.forEach(dto -> {
            if (dto.getCommonGroupCode() == null) {
                throw new ApplicationException("CommonGroupCode không được rỗng");
            }
            dto.setCommondityConfigCode(commondityConfigCode);
        });

        createDetail(details);
    }

    @Override
    public void updateCommodityConfigDetails(String commodityCode, String printLocation, List<PMCommodityConfigDetailDto> details) throws Exception {
        if (details == null || details.isEmpty()) {
            throw new ApplicationException("Danh sách chi tiết không được rỗng");
        }

        // Lấy danh sách bản ghi hiện có theo commodityCode
        List<PrintMaterialCommodityConfigDetail> existingEntities = printMaterialCommodityConfigDetailRepository
                .findByCommodityCode(commodityCode, printLocation)
                .stream()
                .map(dto -> {
                    PrintMaterialCommodityConfigDetail entity = new PrintMaterialCommodityConfigDetail();
                    entity.setId(dto.getId());
                    entity.setCommodityCode(dto.getCommodityCode());
                    entity.setCommodityCode52(dto.getCommodityCode52());
                    entity.setRatio(dto.getRatio());
                    entity.setRatioNumerator(dto.getRatioNumerator());
                    entity.setRatioDenominator(dto.getRatioDenominator());
                    BigDecimal ratio = BigDecimal.valueOf(entity.getRatioNumerator())
                            .divide(BigDecimal.valueOf(entity.getRatioDenominator()), 7, RoundingMode.HALF_UP);
                    entity.setRatio(ratio);
                    entity.setCommondityConfigCode(dto.getCommondityConfigCode());
                    entity.setCommonGroupCode(dto.getCommonGroupCode());
                    entity.setPrintLocation(dto.getPrintLocation());
                    entity.setPersonalizedPrintingMethod(dto.getPersonalizedPrintingMethod());
                    return entity;
                })
                .toList();

        if (existingEntities.isEmpty()) {
            throw new ApplicationException("Không tìm thấy cấu hình để cập nhật cho hàng hóa với mã " + commodityCode);
        }

        // Lấy CommondityConfigCode hiện có
        String commondityConfigCode = existingEntities.getFirst().getCommondityConfigCode();

        // Danh sách các id từ details
        List<Integer> detailIds = details.stream()
                .map(PMCommodityConfigDetailDto::getId)
                .filter(Objects::nonNull)
                .toList();

        // Xóa các bản ghi không còn trong details
        List<PrintMaterialCommodityConfigDetail> entitiesToDelete = existingEntities.stream()
                .filter(entity -> !detailIds.contains(entity.getId()))
                .collect(Collectors.toList());
        printMaterialCommodityConfigDetailRepository.deleteAll(entitiesToDelete);
        checkDuplicateCommodityCode52(details);

        // Cập nhật hoặc tạo mới các bản ghi với validation
        List<PrintMaterialCommodityConfigDetail> entitiesToSave = details.stream().map(dto -> {
            PrintMaterialCommodityConfigDetail entity;
            if (dto.getId() != null) {
                // Cập nhật bản ghi hiện có
                entity = existingEntities.stream()
                        .filter(e -> e.getId().equals(dto.getId()))
                        .findFirst()
                        .orElseThrow(() -> new ApplicationException("Không tìm thấy bản ghi với id " + dto.getId()));
            } else {
                // Tạo mới bản ghi
                entity = new PrintMaterialCommodityConfigDetail();
            }
            entity.setCommodityCode(dto.getCommodityCode());
            entity.setCommodityCode52(dto.getCommodityCode52());
            entity.setCommondityConfigCode(commondityConfigCode);
            entity.setCommonGroupCode(dto.getCommonGroupCode());
            entity.setPrintLocation(dto.getPrintLocation());
            entity.setPersonalizedPrintingMethod(dto.getPersonalizedPrintingMethod());

            // Validate and set ratio
            Integer ratioNumerator = dto.getRatioNumerator();
            Integer ratioDenominator = dto.getRatioDenominator();

            if (ratioNumerator != null && ratioDenominator != null) {
                // Kiểm tra số âm
                if (ratioNumerator < 0) {
                    throw new ApplicationException("Tỷ lệ cấu hình không hợp lệ: Tử số không được là số âm");
                }
                if (ratioDenominator < 0) {
                    throw new ApplicationException("Tỷ lệ cấu hình không hợp lệ: Mẫu số không được là số âm");
                }
                if (ratioDenominator == 0) {
                    throw new ApplicationException("Tỷ lệ cấu hình không hợp lệ: Mẫu số không thể bằng 0");
                }

                // Tính toán ratio
                BigDecimal ratio = BigDecimal.valueOf(ratioNumerator)
                        .divide(BigDecimal.valueOf(ratioDenominator), 7, RoundingMode.HALF_UP);
                if (ratio.compareTo(BigDecimal.ZERO) < 0) {
                    throw new ApplicationException("Tỷ lệ cấu hình không hợp lệ: Tỷ lệ không được âm");
                }
                entity.setRatio(ratio);
                entity.setRatioNumerator(ratioNumerator);
                entity.setRatioDenominator(ratioDenominator);
            } else {
                entity.setRatio(null);
                entity.setRatioNumerator(null);
                entity.setRatioDenominator(null);
            }

            return entity;
        }).collect(Collectors.toList());

        printMaterialCommodityConfigDetailRepository.saveAll(entitiesToSave);
    }
    private void checkDuplicateCommodityCode52(List<PMCommodityConfigDetailDto> details) throws ApplicationException {
        // Kiểm tra nếu details rỗng hoặc null
        if (details == null || details.isEmpty()) {
            return; // Không cần kiểm tra nếu danh sách rỗng
        }

        // Tạo một Set để lưu các commodityCode52 đã xuất hiện
        Set<String> commodityCode52Set = new HashSet<>();

        // Duyệt qua danh sách details
        for (PMCommodityConfigDetailDto dto : details) {
            String commodityCode52 = dto.getCommodityCode52();
            if (commodityCode52 == null) {
                continue; // Bỏ qua nếu commodityCode52 là null
            }

            // Nếu commodityCode52 đã tồn tại trong Set, ném ngoại lệ
            if (!commodityCode52Set.add(commodityCode52)) {
                throw new ApplicationException("Đang có 2 ấn phẩm được cấu hình trong chi tiết: " + commodityCode52);
            }
        }
    }
    @Override
    public void deleteCommodityConfigDetail(Long id) throws Exception {
        if (id == null) {
            throw new ApplicationException("ID không được rỗng");
        }

        PrintMaterialCommodityConfigDetail entity = printMaterialCommodityConfigDetailRepository.findById(id)
                .orElseThrow(() -> new ApplicationException("Không tìm thấy bản ghi với id " + id));

        printMaterialCommodityConfigDetailRepository.delete(entity);
    }

    @Override
    public List<PMCommodityConfigDetailDto> findByCommodityCodeForDc(String commodityCode, String printLocation) {
        return printMaterialCommodityConfigDetailRepository.findByCommodityCodeForDcV2(commodityCode, printLocation);

    }

    private void createDetail(List<PMCommodityConfigDetailDto> details) {
        log.info("Starting createDetail with {} DTOs", details.size());

        List<PrintMaterialCommodityConfigDetail> entities = details.stream().map(dto -> {
            log.info("Processing DTO: commodityCode={}, printLocation={}, commonGroupCode={}",
                    dto.getCommodityCode(), dto.getPrintLocation(), dto.getCommonGroupCode());

            PrintMaterialCommodityConfigDetail entity = printMaterialCommodityConfigDetailRepository
                    .findByCommodityCodeAndPrintLocationAndCommonGroupCode(
                            dto.getCommodityCode(), dto.getPrintLocation(), dto.getCommonGroupCode());

            if (entity == null) {
                log.info("No existing entity found, creating new entity for commodityCode={}",
                        dto.getCommodityCode());
                entity = new PrintMaterialCommodityConfigDetail();
                entity.setCommondityConfigCode(dto.getCommondityConfigCode());
                entity.setCommodityCode(dto.getCommodityCode());
                entity.setPrintLocation(dto.getPrintLocation());
                entity.setCommonGroupCode(dto.getCommonGroupCode());
            } else {
                log.info("Found existing entity with ID={}", entity.getId());
            }

            entity.setCommodityCode52(dto.getCommodityCode52());
            entity.setUpdatedAt(LocalDateTime.now());
            entity.setRatioNumerator(dto.getRatioNumerator());
            entity.setRatioDenominator(dto.getRatioDenominator());

            // Validate ratio
            if (dto.getRatioNumerator() != null && dto.getRatioDenominator() != null) {
                if (dto.getRatioNumerator() < 0) {
                    throw new ApplicationException("Tỷ lệ cấu hình không hợp lệ: Tử số không được là số âm");
                }
                if (dto.getRatioDenominator() < 0) {
                    throw new ApplicationException("Tỷ lệ cấu hình không hợp lệ: Mẫu số không được là số âm");
                }
                if (dto.getRatioDenominator() == 0) {
                    throw new ApplicationException("Tỷ lệ cấu hình không hợp lệ: Mẫu số không thể bằng 0");
                }

                // Tính lại ratio
                BigDecimal ratio = BigDecimal.valueOf(dto.getRatioNumerator())
                        .divide(BigDecimal.valueOf(dto.getRatioDenominator()), 7, RoundingMode.HALF_UP);
                if (ratio.compareTo(BigDecimal.ZERO) < 0) {
                    throw new ApplicationException("Tỷ lệ cấu hình không hợp lệ: Tỷ lệ không được âm");
                }
                entity.setRatio(ratio);
            } else {
                entity.setRatio(null); // Nếu không có tỷ lệ, đặt null
            }

            entity.setPersonalizedPrintingMethod(dto.getPersonalizedPrintingMethod());

            log.info("Entity prepared: commodityCode52={}, ratio={}",
                    entity.getCommodityCode52(), entity.getRatio());
            return entity;
        }).collect(Collectors.toList());

        log.info("Saving {} entities to repository", entities.size());
        try {
            printMaterialCommodityConfigDetailRepository.saveAll(entities);
            log.info("Successfully saved {} entities", entities.size());
        } catch (Exception e) {
            log.error("Failed to save entities: ", e);
            throw new ApplicationException("Lỗi khi lưu dữ liệu vào cơ sở dữ liệu: " + e.getMessage());
        }
    }

    private String generateCommondityConfigCode() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "CONF" + datePart;

//        List<PrintMaterialCommodityConfigDetail> lastRecords = printMaterialCommodityConfigDetailRepository
//                .findTopByCommondityConfigCodeStartingWithOrderByCommondityConfigCodeDesc(prefix);
//
//        int sequence = 1;
//        if (!lastRecords.isEmpty()) {
//            String lastCode = lastRecords.getFirst().getCommondityConfigCode();
//            String sequenceStr = lastCode.substring(8);
//            sequence = Integer.parseInt(sequenceStr) + 1;
//        }

        int randomNumber = new Random().nextInt(10_000_000);
        String sequenceStr = String.valueOf(randomNumber);
        if (sequenceStr.length() > 5) {
            sequenceStr = sequenceStr.substring(0, 5);
        } else {
            sequenceStr = String.format("%05d", randomNumber);
        }
        return prefix + sequenceStr;
    }

    private String findNameByCode(String code, String printLocation) {
        List<String> result = printMaterialCommodityTypeCategoryRepository
                .findNameByCode(code, printLocation);
        return result.isEmpty() ? null : result.getFirst();
    }
    private String findByCommonCode(String commonCode) {
        return printMaterialCommonRepository
                .findByCommonCode(commonCode);
    }
    private String splitAndGetPart(String input, String delimiter, int index) {
        if (input == null || input.isEmpty()) {
            return "";
        }

        String[] parts = input.split(delimiter);
        if (index >= 0 && index < parts.length) {
            return parts[index].trim();
        } else {
            return "";
        }
    }
    @Override
    public Page<PMCommodityTypeCategoryDto> search(String searchText, Pageable pageable) {
        Page<PMCommodityTypeCategoryDto> pmCommodityTypeCategoryDtos = printMaterialCommodityConfigDetailRepository.search(searchText, pageable);
        pmCommodityTypeCategoryDtos.forEach(dto -> {
            String code = splitAndGetPart(dto.getLevel2CardHintCode()," > " , 1);
            String name = printMaterialCommodityTypeCategoryRepository.findNameByCode(code);
            dto.setLevel2CardHintCode(name);
        });
    return pmCommodityTypeCategoryDtos;
    }

    @Override
    public List<PMCommonDto> findByCommonType(String commonType) {
        return printMaterialCommonRepository.findByCommonType(commonType);
    }


    @Override
    public List<IResponseCommodityConfigDc.Response> findByListCommodityCodeForDc(List<IResponseCommodityConfigDc.Request> req) {
        String inOutsource = "CM019.002";
        String inHO = "CM019.001";
        List<String> inOutsourceList = req.stream()
                .filter(r -> inOutsource.equals(r.getPrintLocationCode()))
                .map(IResponseCommodityConfigDc.Request::getCode)
                .toList();

        List<String> inHOList = req.stream()
                .filter(r -> inHO.equals(r.getPrintLocationCode()))
                .map(IResponseCommodityConfigDc.Request::getCode)
                .toList();



        List<PMCommodityConfigDetailDto> list1 = printMaterialCommodityConfigDetailRepository.findByListCommodityCodeForDc(inOutsourceList, inOutsource);
        List<PMCommodityConfigDetailDto> list2 = printMaterialCommodityConfigDetailRepository.findByListCommodityCodeForDc(inHOList, inHO);

        IResponseCommodityConfigDc.Response data1 = new IResponseCommodityConfigDc.Response();
        data1.setPrintLocationCode(inOutsource);
        data1.setPrintLocationName("In Outsource");
        data1.setList(list1);

        IResponseCommodityConfigDc.Response data2 = new IResponseCommodityConfigDc.Response();
        data2.setPrintLocationCode(inHO);
        data2.setPrintLocationName("In HO");
        data2.setList(list2);

        List<IResponseCommodityConfigDc.Response> res = new ArrayList<>();
        res.add(data1);
        res.add(data2);

        return res;
    }
    private String getColumnLetter(int columnIndex) {
        return String.valueOf((char) ('A' + columnIndex));
    }
    @Override
    public ByteArrayOutputStream importExcel(MultipartFile file) {
        log.info("Begin import excel for PrintMaterial");

        List<PMCommodityConfigDetailDto> importDTOs = new ArrayList<>();
        ByteArrayOutputStream errorOutputStream = new ByteArrayOutputStream();
        boolean hasError = false;
        boolean hasData = false;

        Sheet sheet = null;
        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            sheet = workbook.getSheetAt(0);
            if (sheet == null) {
                log.error("Excel file has no sheets");
                throw new ApplicationException("File Excel không có sheet nào!");
            }
            log.info("Processing sheet: {}", sheet.getSheetName());

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                log.error("Excel file has no header row");
                throw new ApplicationException("File Excel không có header!");
            }

            int expectedColumns = 19;
            Map<Integer, String> expectedHeaders = new HashMap<>();
            expectedHeaders.put(0, "TT"); // A1
            expectedHeaders.put(1, "Mã cấp 2 *"); // B1
            expectedHeaders.put(2, "Tên hàng hóa cấp 2 đầy đủ"); // C1
            expectedHeaders.put(3, "Nơi in *"); // D1
            expectedHeaders.put(4, "Hình thức in"); // E1
            expectedHeaders.put(5, "HDSD"); // F1
            expectedHeaders.put(7, "Phong bì"); // H1
            expectedHeaders.put(9, "Cuộn mực in thẻ"); // J1
            expectedHeaders.put(11, "Ruy băng CVV"); // L1
            expectedHeaders.put(13, "Tem bảo mật số CVV"); // N1
            expectedHeaders.put(15, "Tem niêm phong"); // P1
            expectedHeaders.put(17, "Hộp đóng gói"); // R1

            // Get actual headers with null handling
            boolean headerMismatch = false;
            for (Map.Entry<Integer, String> entry : expectedHeaders.entrySet()) {
                int colIndex = entry.getKey();
                String expectedHeader = entry.getValue();
                Cell cell = headerRow.getCell(colIndex);
                String actualHeader = getCellValueAsString(cell);
                if (actualHeader == null || !actualHeader.trim().equals(expectedHeader)) {
                    log.error("Header mismatch at column {}: Expected '{}', Actual '{}'",
                            getColumnLetter(colIndex), expectedHeader, actualHeader);
                    headerMismatch = true;
                }
            }

            if (headerMismatch) {
                throw new ApplicationException("File Excel không khớp với mẫu header!");
            }

            log.info("Fetching print locations and personalized printing methods");
            List<PMCommonDto> printLocations = printMaterialCommonRepository.findByCommonType("CM019");
            Map<String, String> printLocationMap = printLocations.stream()
                    .collect(Collectors.toMap(
                            item -> item.getCommonName() != null ? item.getCommonName().toUpperCase() : "",
                            PMCommonDto::getCommonCode
                    ));
            log.info("Print location map size: {}", printLocationMap.size());

            List<PMCommonDto> personalizedPrintingMethods = printMaterialCommonRepository.findByCommonType("CM018");
            Map<String, String> personalizedPrintingMethodMap = personalizedPrintingMethods.stream()
                    .collect(Collectors.toMap(
                            item -> item.getCommonName() != null ? item.getCommonName().toUpperCase() : "",
                            PMCommonDto::getCommonCode
                    ));
            log.info("Personalized printing method map size: {}", personalizedPrintingMethodMap.size());

            List<String> validCommodityCodes = printMaterialCommodityTypeCategoryRepository.findAllCodeCategory();
            log.info("Valid commodity codes count: {}", validCommodityCodes.size());

            Set<String> codePrintLocationSet = new HashSet<>();
            Set<String> commodityPrintLocationKeySet = new HashSet<>();

            for (int i = 2; i <= sheet.getLastRowNum(); i++) {
                StringBuilder errorMsg = new StringBuilder();
                boolean rowHasError = false;
                Row row = sheet.getRow(i);
                if (row == null) {
                    log.debug("Row {} is empty, skipping", i);
                    continue;
                }

                String commodityCode = getCellValueAsString(row.getCell(1));
                String printLocationName = getCellValueAsString(row.getCell(3));
                String personalizedPrintingMethodName = getCellValueAsString(row.getCell(4));
                log.info("Processing row {}: commodityCode={}, printLocationName={}, personalizedPrintingMethodName={}",
                        i, commodityCode, printLocationName, personalizedPrintingMethodName);

                if (StringUtils.isNotEmpty(commodityCode) || StringUtils.isNotEmpty(printLocationName)) {
                    hasData = true;
                    log.info("Row {} contains data", i);
                } else {
                    log.debug("Row {} has all empty required fields, skipping", i);
                    continue;
                }

                if (commodityCode != null && commodityCode.length() > 15) {
                    rowHasError = true;
                    errorMsg.append("Cột 2: Mã hàng hóa cấp 2 vượt quá 15 ký tự | ");
                }
                if (printLocationName != null && printLocationName.length() > 15) {
                    rowHasError = true;
                    errorMsg.append("Cột 4: Nơi in vượt quá 15 ký tự | ");
                }
                if (personalizedPrintingMethodName != null && personalizedPrintingMethodName.length() > 15) {
                    rowHasError = true;
                    errorMsg.append("Cột 5: Hình thức in vượt quá 15 ký tự | ");
                }

                if (StringUtils.isEmpty(printLocationName) && StringUtils.isNotEmpty(commodityCode)) {
                    rowHasError = true;
                    errorMsg.append("Cột 4: Nơi in không được để trống khi có mã hàng hóa | ");
                }

                if (StringUtils.isNotEmpty(commodityCode) && StringUtils.isNotEmpty(printLocationName)) {
                    String commodityPrintLocationKey = commodityCode + "|" + printLocationName;
                    if (!commodityPrintLocationKeySet.add(commodityPrintLocationKey)) {
                        rowHasError = true;
                        errorMsg.append("Mã hàng hóa ").append(commodityCode)
                                .append(" và nơi in ").append(printLocationName)
                                .append(" bị trùng lặp trong file | ");
                    }
                }

                if (StringUtils.isNotEmpty(commodityCode) && !validCommodityCodes.contains(commodityCode)) {
                    rowHasError = true;
                    errorMsg.append("Cột 2: Mã hàng hóa ").append(commodityCode).append(" không tồn tại trong danh mục | ");
                }

                if (StringUtils.isNotEmpty(personalizedPrintingMethodName) &&
                        !personalizedPrintingMethodMap.containsKey(personalizedPrintingMethodName.toUpperCase())) {
                    rowHasError = true;
                    errorMsg.append("Cột 5: Hình thức in ").append(personalizedPrintingMethodName)
                            .append(" không tồn tại trong danh mục | ");
                }

                String printLocation = printLocationName != null ? printLocationMap.get(printLocationName.toUpperCase()) : null;
                log.info("Mapped printLocationName={} to printLocation={}", printLocationName, printLocation);

                if (StringUtils.isNotEmpty(commodityCode) && StringUtils.isEmpty(printLocation)) {
                    rowHasError = true;
                    errorMsg.append(printLocationName != null ? printLocationName : "null")
                            .append(": Không tìm thấy mã nơi in tương ứng | ");
                }

                String personalizedPrintingMethod = personalizedPrintingMethodName != null ?
                        personalizedPrintingMethodMap.get(personalizedPrintingMethodName.toUpperCase()) : null;
                log.info("Mapped personalizedPrintingMethodName={} to personalizedPrintingMethod={}",
                        personalizedPrintingMethodName, personalizedPrintingMethod);

                // Xóa toàn bộ cấu hình cũ nếu tồn tại
                if (StringUtils.isNotEmpty(commodityCode) && StringUtils.isNotEmpty(printLocation) && !rowHasError) {
                    List<PrintMaterialCommodityConfigDetail> existingDetails = printMaterialCommodityConfigDetailRepository
                            .findByCommodityCodeAndPrintLocation(commodityCode, printLocation);
                    if (!existingDetails.isEmpty()) {
                        log.info("Deleting {} existing config details for commodityCode={} and printLocation={}",
                                existingDetails.size(), commodityCode, printLocation);
                        printMaterialCommodityConfigDetailRepository.deleteAll(existingDetails);
                    }
                }

                List<String> groupPrintMaterialCode = Arrays.asList("CM020.001", "CM020.002", "CM020.003",
                        "CM020.004", "CM020.005", "CM020.006", "CM020.007");
                int startColIndex = 5;
                boolean hasValidConfig = false; // Theo dõi xem hàng có ít nhất một config hợp lệ không

                for (String groupCode : groupPrintMaterialCode) {
                    String commodityCode52 = getCellValueAsString(row.getCell(startColIndex));
                    if (StringUtils.isEmpty(commodityCode52)) {
                        startColIndex += 2;
                        continue; // Bỏ qua config nếu mã HHVT rỗng
                    }

                    log.info("Processing groupCode={} with commodityCode52={}", groupCode, commodityCode52);

                    if (!validCommodityCodes.contains(commodityCode52)) {
                        rowHasError = true;
                        errorMsg.append("Cột ").append(startColIndex + 1)
                                .append(": Mã HHVT ").append(commodityCode52)
                                .append(" không tồn tại trong danh mục | ");
                    }

                    if (commodityCode52.length() > 15) {
                        rowHasError = true;
                        errorMsg.append("Cột ").append(startColIndex + 1)
                                .append(": Mã HHVT vượt quá 15 ký tự | ");
                    }

                    String codePrintKey = commodityCode + "|" + printLocation + "|" + commodityCode52;
                    if (!codePrintLocationSet.add(codePrintKey)) {
                        rowHasError = true;
                        errorMsg.append(commodityCode52).append(": Mã HHVT bị trùng trong file | ");
                    }

                    Integer currentColIndex = startColIndex + 1;
                    String ratioStr = getCellValueAsString(row.getCell(currentColIndex));
                    if (StringUtils.isEmpty(ratioStr)) {
                        log.warn("Skipping groupCode={} for row {} because ratio is empty", groupCode, i);
                        startColIndex += 2;
                        continue; // Bỏ qua config nếu tỷ lệ rỗng
                    }

                    log.info("Processing ratioStr={} for column {}", ratioStr, currentColIndex + 1);
                    if (ratioStr.length() > 15) {
                        rowHasError = true;
                        errorMsg.append("Cột số ").append(currentColIndex + 1)
                                .append(": Tỷ lệ cấu hình vượt quá 15 ký tự | ");
                    }

                    if (ratioStr.contains(".")) {
                        rowHasError = true;
                        errorMsg.append("Cột số ").append(currentColIndex + 1)
                                .append(": Tỷ lệ cấu hình không được chứa số thập phân | ");
                    } else {
                        String[] ratioParts = ratioStr.split("/");
                        Integer numerator = null, denominator = null;

                        if (ratioParts.length == 1) {
                            numerator = checkNumberIsInteger(ratioParts[0].trim());
                            /// MAX LENGTH VALIDATEEEEEEE
                            if(numerator > 999999999) {
                                hasError = true;
                                errorMsg.append("Cột số ").append(currentColIndex).append(": Tử số tối đa 9 chữ số | ");
                            }
                            if (numerator == null) {
                                rowHasError = true;
                                errorMsg.append("Cột số ").append(currentColIndex + 1)
                                        .append(": Tỷ lệ cấu hình không hợp lệ | ");
                            } else if (numerator < 0) {
                                rowHasError = true;
                                errorMsg.append("Cột số ").append(currentColIndex + 1)
                                        .append(": Tử số không được là số âm | ");
                            }
                            denominator = 1;
                        } else if (ratioParts.length == 2) {
                            numerator = checkNumberIsInteger(ratioParts[0].trim());
                            denominator = checkNumberIsInteger(ratioParts[1].trim());

                            if (numerator == null || denominator == null) {
                                rowHasError = true;
                                errorMsg.append("Cột số ").append(currentColIndex + 1)
                                        .append(": Tỷ lệ cấu hình không hợp lệ | ");
                            } else if (numerator < 0) {
                                rowHasError = true;
                                errorMsg.append("Cột số ").append(currentColIndex + 1)
                                        .append(": Tử số không được là số âm | ");
                            } else if (denominator < 0) {
                                rowHasError = true;
                                errorMsg.append("Cột số ").append(currentColIndex + 1)
                                        .append(": Mẫu số không được là số âm | ");
                            }

                            if (Objects.nonNull(denominator) && denominator == 0) {
                                rowHasError = true;
                                errorMsg.append("Cột số ").append(currentColIndex + 1)
                                        .append(": Mẫu số không thể bằng 0 | ");
                            }
                            /// MAX LENGTH VALIDATEEEEEEE
                            if(Objects.nonNull(numerator) && numerator > 999999999) {
                                hasError = true;
                                errorMsg.append("Cột số ").append(currentColIndex).append(": Tử số tối đa 9 chữ số | ");
                            }
                            if(Objects.nonNull(denominator) && denominator > 999999999) {
                                hasError = true;
                                errorMsg.append("Cột số ").append(currentColIndex).append(": Mẫu số tối đa 9 chữ số | ");
                            }
                        } else {
                            rowHasError = true;
                            errorMsg.append("Cột số ").append(currentColIndex + 1)
                                    .append(": Tỷ lệ không đúng định dạng (dạng đúng: 1 hoặc 1/3)");
                        }

                        if (numerator != null && denominator != null && denominator != 0 && !rowHasError) {
                            BigDecimal ratio = BigDecimal.valueOf(numerator)
                                    .divide(BigDecimal.valueOf(denominator), 7, RoundingMode.HALF_UP);
                            if (ratio.compareTo(BigDecimal.ZERO) < 0) {
                                rowHasError = true;
                                errorMsg.append("Cột số ").append(currentColIndex + 1)
                                        .append(": Tỷ lệ cấu hình không được âm | ");
                            }

                            if (!rowHasError) {
                                PMCommodityConfigDetailDto dto = new PMCommodityConfigDetailDto();
                                dto.setCommodityCode(commodityCode);
                                dto.setPrintLocation(printLocation);
                                dto.setCommonGroupCode(groupCode);
                                dto.setCommodityCode52(commodityCode52);
                                dto.setRatioNumerator(numerator);
                                dto.setCommondityConfigCode(generateCommondityConfigCode());
                                dto.setRatioDenominator(denominator);
                                dto.setRatio(ratio);
                                dto.setPersonalizedPrintingMethod(personalizedPrintingMethod);

                                log.info("Created DTO: commodityCode52={}, ratio={}", commodityCode52, ratio);
                                importDTOs.add(dto);
                                hasValidConfig = true; // Đánh dấu hàng có ít nhất một config hợp lệ
                            }
                        }
                    }
                    startColIndex += 2;
                }

                // Sau khi lặp hết config, kiểm tra nếu hàng có config hợp lệ
                if (!rowHasError && !hasValidConfig) {
                    rowHasError = true;
                    errorMsg.append("Hàng hóa không có cấu hình nào hợp lệ | ");
                }

                Cell errorCell = row.getCell(expectedColumns);
                if (errorCell == null) {
                    errorCell = row.createCell(expectedColumns);
                }
                if (!errorMsg.isEmpty()) {
                    log.warn("Row {} has errors: {}", i, errorMsg.toString());
                    errorCell.setCellValue(errorMsg.toString().trim());
                    Font redFont = workbook.createFont();
                    redFont.setColor(IndexedColors.RED.getIndex());
                    CellStyle errorStyle = workbook.createCellStyle();
                    errorStyle.setFont(redFont);
                    errorCell.setCellStyle(errorStyle);
                    hasError = true;
                } else if (rowHasError) {
                    log.warn("Row {} marked as error but no error message recorded", i);
                    errorCell.setCellValue("Lỗi không xác định");
                    Font redFont = workbook.createFont();
                    redFont.setColor(IndexedColors.RED.getIndex());
                    CellStyle errorStyle = workbook.createCellStyle();
                    errorStyle.setFont(redFont);
                    errorCell.setCellStyle(errorStyle);
                    hasError = true;
                }
            }

            log.info("Finished processing rows. hasError: {}, hasData: {}, importDTOs size: {}",
                    hasError, hasData, importDTOs.size());

            if (!hasData) {
                hasError = true;
                log.warn("No valid data found in Excel file");
                Row errorRow = sheet.createRow(sheet.getLastRowNum() + 1);
                Cell errorCell = errorRow.createCell(0);
                errorCell.setCellValue("File Excel không chứa dữ liệu hợp lệ!");
                Font redFont = workbook.createFont();
                redFont.setColor(IndexedColors.RED.getIndex());
                CellStyle errorStyle = workbook.createCellStyle();
                errorStyle.setFont(redFont);
                errorCell.setCellStyle(errorStyle);
            }

            if (!hasError && !importDTOs.isEmpty()) {
                log.info("Calling createDetail with {} DTOs", importDTOs.size());
                try {
                    createDetail(importDTOs);
                    log.info("Successfully saved new data");
                    return null;
                } catch (Exception e) {
                    log.error("Error in createDetail: ", e);
                    hasError = true;
                    Row errorRow = sheet.createRow(sheet.getLastRowNum() + 1);
                    Cell errorCell = errorRow.createCell(0);
                    errorCell.setCellValue("Lỗi khi lưu dữ liệu: " + e.getMessage());
                    Font redFont = workbook.createFont();
                    redFont.setColor(IndexedColors.RED.getIndex());
                    CellStyle errorStyle = workbook.createCellStyle();
                    errorStyle.setFont(redFont);
                    errorCell.setCellStyle(errorStyle);
                }
            } else if (!hasError && importDTOs.isEmpty()) {
                log.warn("No valid DTOs to save");
                hasError = true;
                Row errorRow = sheet.createRow(sheet.getLastRowNum() + 1);
                Cell errorCell = errorRow.createCell(0);
                errorCell.setCellValue("Không có dữ liệu hợp lệ để lưu!");
                Font redFont = workbook.createFont();
                redFont.setColor(IndexedColors.RED.getIndex());
                CellStyle errorStyle = workbook.createCellStyle();
                errorStyle.setFont(redFont);
                errorCell.setCellStyle(errorStyle);
            }

            log.info("Writing errors to output stream");
            workbook.write(errorOutputStream);
            log.info("Returning errorOutputStream with size: {} bytes", errorOutputStream.size());
            return errorOutputStream;

        } catch (Exception e) {
            log.error("Error while reading Excel file: ", e);
            log.info("Returning errorOutputStream after exception with size: {} bytes", errorOutputStream.size());
            throw new ApplicationException("Lỗi: " + e.getMessage());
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
                double numericValue = cell.getNumericCellValue();
                // Kiểm tra xem giá trị có phải là số nguyên không
                if (numericValue == Math.floor(numericValue)) {
                    // Nếu là số nguyên, chuyển thành chuỗi không có phần thập phân
                    return String.valueOf((long) numericValue);
                } else {
                    // Nếu là số thập phân, giữ nguyên giá trị
                    return String.valueOf(numericValue);
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return null;
        }
    }

    private Integer checkNumberIsInteger(String number) {
        try {
            return Integer.parseInt(number);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    @Override
   public byte[] exportPrintMaterial() {
        List<PrintMaterialExcel> printMaterialExcels = printMaterialCommodityConfigDetailRepository.getDataForExcel();
        ClassPathResource resource = new ClassPathResource("template/export/export_an_pham.xlsx");

        try (InputStream inputStream = resource.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.getSheetAt(0);

            // Tạo style ô mặc định
            CellStyle normalStyle = workbook.createCellStyle();
            normalStyle.setBorderTop(BorderStyle.THIN);
            normalStyle.setBorderBottom(BorderStyle.THIN);
            normalStyle.setBorderLeft(BorderStyle.THIN);
            normalStyle.setBorderRight(BorderStyle.THIN);
            normalStyle.setWrapText(true);
            normalStyle.setAlignment(HorizontalAlignment.LEFT);
            normalStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            Font font = workbook.createFont();
            font.setFontHeightInPoints((short) 10);
            normalStyle.setFont(font);

            // Tạo style ô mặc định
            CellStyle normalStyle1 = workbook.createCellStyle();
            normalStyle1.setBorderTop(BorderStyle.THIN);
            normalStyle1.setBorderBottom(BorderStyle.THIN);
            normalStyle1.setBorderLeft(BorderStyle.THIN);
            normalStyle1.setBorderRight(BorderStyle.THIN);
            normalStyle1.setWrapText(true);
            normalStyle1.setAlignment(HorizontalAlignment.CENTER);
            normalStyle1.setVerticalAlignment(VerticalAlignment.CENTER);
            normalStyle1.setFont(font);
            int currentRow = 2;

            for (int i = 0; i < printMaterialExcels.size(); i++) {
                PrintMaterialExcel dto = printMaterialExcels.get(i);

                Row row = sheet.getRow(currentRow);
                if (row == null) {
                    row = sheet.createRow(currentRow);
                }

                // STT
                Cell cellSTT = row.createCell(0);
                cellSTT.setCellValue(i + 1); // Số thứ tự bắt đầu từ 1
                cellSTT.setCellStyle(normalStyle1);

                // Mã cấp 2 *
                Cell cellCommodityCode = row.createCell(1);
                cellCommodityCode.setCellValue(dto.getCommodityCode());
                cellCommodityCode.setCellStyle(normalStyle1);

                // Tên hàng hóa cấp 2 đầy đủ
                Cell cellName = row.createCell(2);
                cellName.setCellValue(dto.getName());
                cellName.setCellStyle(normalStyle);

                // Nơi in *
                Cell cellPrintLocation = row.createCell(3);
                cellPrintLocation.setCellValue(dto.getPrintLocation());
                cellPrintLocation.setCellStyle(normalStyle);
                // Loại sản phẩm
                Cell cellCardGroup = row.createCell(4);
                cellCardGroup.setCellValue(dto.getCardGroup());
                cellCardGroup.setCellStyle(normalStyle);
                // Tổ chức PH thẻ
                Cell cellCardIssuer = row.createCell(5);
                cellCardIssuer.setCellValue(dto.getCardIssuer());
                cellCardIssuer.setCellStyle(normalStyle);
                // Chất liệu
                Cell cellLevel2CardHintCode = row.createCell(6);
                cellLevel2CardHintCode.setCellValue(splitAndGetPart(dto.getLevel2CardHintCode()," > ",1 ));
                cellLevel2CardHintCode.setCellStyle(normalStyle);

                // PersonalizedPrintingMethod
                Cell cellPersonalizedPrintingMethod = row.createCell(7);
                cellPersonalizedPrintingMethod.setCellValue(dto.getPersonalizedPrintingMethod() != null ? dto.getPersonalizedPrintingMethod() : "");
                cellPersonalizedPrintingMethod.setCellStyle(normalStyle);

                // HDSD
                Cell cellHDSDCommodityCode52 = row.createCell(8);
                cellHDSDCommodityCode52.setCellValue(dto.getHDSD_CommodityCode52() != null ? dto.getHDSD_CommodityCode52() : "");
                cellHDSDCommodityCode52.setCellStyle(normalStyle1);

                Cell cellHDSDRatio = row.createCell(9);
                String hdsdRatioStr = (dto.getHDSD_Ratio() != null && dto.getHDSD_RatioDenominator() != null)
                        ?dto.getHDSD_Ratio().setScale(0, RoundingMode.HALF_UP) + " / "
                        + dto.getHDSD_RatioDenominator().setScale(0, RoundingMode.HALF_UP)
                        : "";
                cellHDSDRatio.setCellValue(hdsdRatioStr);
                cellHDSDRatio.setCellStyle(normalStyle);

// Phong bì
                Cell cellPhongBiCommodityCode52 = row.createCell(10);
                cellPhongBiCommodityCode52.setCellValue(dto.getPhongBi_CommodityCode52() != null ? dto.getPhongBi_CommodityCode52() : "");
                cellPhongBiCommodityCode52.setCellStyle(normalStyle1);

                Cell cellPhongBiRatio = row.createCell(11);
                String phongBiRatioStr = (dto.getPhongBi_Ratio() != null && dto.getPhongBi_RatioDenominator() != null)
                        ? dto.getPhongBi_Ratio().setScale(0, RoundingMode.HALF_UP) + " / " +  dto.getPhongBi_RatioDenominator().setScale(0, RoundingMode.HALF_UP)
                        : "";
                cellPhongBiRatio.setCellValue(phongBiRatioStr);
                cellPhongBiRatio.setCellStyle(normalStyle);

// Cuộn mực in thẻ
                Cell cellCuonMucInTheCommodityCode52 = row.createCell(12);
                cellCuonMucInTheCommodityCode52.setCellValue(dto.getCuonMucInThe_CommodityCode52() != null ? dto.getCuonMucInThe_CommodityCode52() : "");
                cellCuonMucInTheCommodityCode52.setCellStyle(normalStyle1);

                Cell cellCuonMucInTheRatio = row.createCell(13);
                String cuonMucInTheRatioStr = (dto.getCuonMucInThe_Ratio() != null && dto.getCuonMucInThe_RatioDenominator() != null)
                        ?  dto.getCuonMucInThe_Ratio().setScale(0, RoundingMode.HALF_UP)+ " / " + dto.getCuonMucInThe_RatioDenominator().setScale(0, RoundingMode.HALF_UP)
                        : "";
                cellCuonMucInTheRatio.setCellValue(cuonMucInTheRatioStr);
                cellCuonMucInTheRatio.setCellStyle(normalStyle);

// Ruy băng CVV
                Cell cellRuyBangCVVCommodityCode52 = row.createCell(14);
                cellRuyBangCVVCommodityCode52.setCellValue(dto.getRuyBangCVV_CommodityCode52() != null ? dto.getRuyBangCVV_CommodityCode52() : "");
                cellRuyBangCVVCommodityCode52.setCellStyle(normalStyle1);

                Cell cellRuyBangCVVRatio = row.createCell(15);
                String ruyBangCVVRatioStr = (dto.getRuyBangCVV_Ratio() != null && dto.getRuyBangCVV_RatioDenominator() != null)
                        ?dto.getRuyBangCVV_Ratio().setScale(0, RoundingMode.HALF_UP) + " / " +
                        dto.getRuyBangCVV_RatioDenominator().setScale(0, RoundingMode.HALF_UP)
                        : "";
                cellRuyBangCVVRatio.setCellValue(ruyBangCVVRatioStr);
                cellRuyBangCVVRatio.setCellStyle(normalStyle);

// Tem bảo mật số CVV
                Cell cellTemBaoMatSoCVVCommodityCode52 = row.createCell(16);
                cellTemBaoMatSoCVVCommodityCode52.setCellValue(dto.getTemBaoMatSoCVV_CommodityCode52() != null ? dto.getTemBaoMatSoCVV_CommodityCode52() : "");
                cellTemBaoMatSoCVVCommodityCode52.setCellStyle(normalStyle1);

                Cell cellTemBaoMatSoCVVRatio = row.createCell(17);
                String temBaoMatSoCVVRatioStr = (dto.getTemBaoMatSoCVV_Ratio() != null && dto.getTemBaoMatSoCVV_RatioDenominator() != null)
                        ?dto.getTemBaoMatSoCVV_Ratio().setScale(0, RoundingMode.HALF_UP)+ " / "
                        + dto.getTemBaoMatSoCVV_RatioDenominator().setScale(0, RoundingMode.HALF_UP)
                        : "";
                cellTemBaoMatSoCVVRatio.setCellValue(temBaoMatSoCVVRatioStr);
                cellTemBaoMatSoCVVRatio.setCellStyle(normalStyle);

// Tem niêm phong
                Cell cellTemNiemPhongCommodityCode52 = row.createCell(18);
                cellTemNiemPhongCommodityCode52.setCellValue(dto.getTemNiemPhong_CommodityCode52() != null ? dto.getTemNiemPhong_CommodityCode52() : "");
                cellTemNiemPhongCommodityCode52.setCellStyle(normalStyle1);

                Cell cellTemNiemPhongRatio = row.createCell(19);
                String temNiemPhongRatioStr = (dto.getTemNiemPhong_Ratio() != null && dto.getTemNiemPhong_RatioDenominator() != null)
                        ?  dto.getTemNiemPhong_Ratio().setScale(0, RoundingMode.HALF_UP) + " / " +
                        dto.getTemNiemPhong_RatioDenominator().setScale(0, RoundingMode.HALF_UP)
                        : "";
                cellTemNiemPhongRatio.setCellValue(temNiemPhongRatioStr);
                cellTemNiemPhongRatio.setCellStyle(normalStyle);

// Hộp đóng gói
                Cell cellHopDongGoiCommodityCode52 = row.createCell(20);
                cellHopDongGoiCommodityCode52.setCellValue(dto.getHopDongGoi_CommodityCode52() != null ? dto.getHopDongGoi_CommodityCode52() : "");
                cellHopDongGoiCommodityCode52.setCellStyle(normalStyle1);

                Cell cellHopDongGoiRatio = row.createCell(21);
                String hopDongGoiRatioStr = (dto.getHopDongGoi_Ratio() != null && dto.getHopDongGoi_RatioDenominator() != null)
                        ?dto.getHopDongGoi_Ratio().setScale(0, RoundingMode.HALF_UP) + " / "
                        + dto.getHopDongGoi_RatioDenominator().setScale(0, RoundingMode.HALF_UP)
                        : "";
                cellHopDongGoiRatio.setCellValue(hopDongGoiRatioStr);
                cellHopDongGoiRatio.setCellStyle(normalStyle);

                currentRow++;
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("Error while exporting print material Excel", e);
        }
    }


}
