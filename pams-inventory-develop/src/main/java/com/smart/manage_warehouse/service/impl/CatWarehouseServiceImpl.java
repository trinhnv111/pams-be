package com.smart.manage_warehouse.service.impl;

import com.smart.client.utils.Const;
import com.smart.common.rest_client.MsPamsAdminClient;
import com.smart.common.rest_client.model.response.OrganizationAdminResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.i18n.I18n;
import com.smart.constants.Constant;
import com.smart.common.enums.ApprovalStatus;
import com.smart.common.enums.Status;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.manage_warehouse.entity.CatWarehouse;
import com.smart.manage_warehouse.model.dto.CatWarehouseDTO;
import com.smart.manage_warehouse.model.mapper.CatWarehouseMapper;
import com.smart.manage_warehouse.model.request.WarehouseSearchRequest;
import com.smart.manage_warehouse.repository.CatWarehouseRepository;
import com.smart.manage_warehouse.service.CatWarehouseService;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class CatWarehouseServiceImpl implements CatWarehouseService {

    final CatWarehouseRepository catWarehouseRepository;
    private final MsPamsAdminClient msPamsAdminClient;

    @Override
    public Page<CatWarehouseDTO> search(WarehouseSearchRequest request, Pageable pageable) {
        int adjustedPage = Math.max(0, pageable.getPageNumber() - 1);
        Pageable adjustedPageable = PageRequest.of(adjustedPage, pageable.getPageSize(), pageable.getSort());
        Page<CatWarehouseDTO> response = catWarehouseRepository.search(request, adjustedPageable);
        return response;
    }

    @Override
    public List<CatWarehouseDTO> findGeneralInfo() {
        return catWarehouseRepository.findAllByDeleted(GlobalConstant.FALSE).stream().map(warehouse -> {
            CatWarehouseDTO warehouseSaveDTO = new CatWarehouseDTO();
            warehouseSaveDTO.setWarehouseId(warehouse.getWarehouseId());
            warehouseSaveDTO.setWarehouseCode(warehouse.getWarehouseCode());
            warehouseSaveDTO.setWarehouseName(warehouse.getWarehouseName());
            warehouseSaveDTO.setWarehouseType(warehouse.getWarehouseType());
            warehouseSaveDTO.setCreatedBy(warehouse.getCreatedBy());
            return warehouseSaveDTO;
        }).toList();
    }

    @Override
    public byte[] exportExcel(WarehouseSearchRequest request) {
        log.info("Begin export excel TransferOrder list with searchText: {}", request.getTextSearch());
        System.setProperty("java.awt.headless", "true");
        try (Workbook workbook = new XSSFWorkbook()) {
            Pageable pageable = Pageable.unpaged();
            List<CatWarehouseDTO> responses = catWarehouseRepository.search(request, pageable).getContent();
            Sheet sheet = workbook.createSheet("DANH SÁCH KHO");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setWrapText(true);


            Row headerRow = sheet.createRow(0);
            String[] headers = {"STT", "Mã kho", "Tên kho", "Địa chỉ kho", "Người phụ trách", "Ngày tạo", "Người tạo", "Trạng thái phê duyệt"};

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
            for (CatWarehouseDTO detail : responses) {
                Row row = sheet.createRow(rowNum++);

                String date = "";
                if (detail.getCreatedDTG() != null) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    date = detail.getCreatedDTG().format(formatter);
                }



                row.createCell(0).setCellValue((double) rowNum - 1);
                row.createCell(1).setCellValue(detail.getWarehouseCode() != null ? detail.getWarehouseCode() : "");
                row.createCell(2).setCellValue(detail.getWarehouseName() != null ? detail.getWarehouseName() : "");
//                row.createCell(3).setCellValue(detail.getApprovalStatus() != null ? detail.getApprovalStatus().name() : "");
                row.createCell(3).setCellValue(detail.getLocation() != null ? detail.getLocation() : "");
                row.createCell(4).setCellValue(detail.getWarehouseManagerName() != null ? detail.getWarehouseManagerName() : "");
                row.createCell(5).setCellValue(detail.getCreatedDTG() != null ? date : "");
                row.createCell(6).setCellValue(detail.getCreatedBy() != null ? detail.getCreatedBy() : "");
                row.createCell(7).setCellValue(detail.getApprovalStatus() != null ? detail.getApprovalStatus().getDescription() : "");
                // Apply style
                for (int i = 0; i < headers.length; i++) {
                    row.getCell(i).setCellStyle(dataStyle);
                }
                row.setHeight((short) -1);
            }

            // Auto size columns
            for (int i = 0; i < headers.length; i++) {
                if(i >= 4) {
                    sheet.setColumnWidth(i, 20*256);
                    continue;
                }
                sheet.autoSizeColumn(i);
                int maxWidth = 50 * 256;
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
    public CatWarehouse findById(Integer id) {
        List<OrganizationAdminResponse> lstOrganization = new ArrayList<>();
        try {
            var organizationResponse = msPamsAdminClient.getOrganization();
            if (Objects.nonNull(organizationResponse) && Objects.nonNull(organizationResponse.getData())) {
                lstOrganization = organizationResponse.getData().getContent();
            }
        } catch (Exception e) {
            MDC.put(Const.HttpMonitoringInterceptor.KEYWORD, "Pams_Admin Error");
            log.error("Pams_Admin Error: {}", e.getMessage());
            lstOrganization = new ArrayList<>();
        }

        var response = catWarehouseRepository.findById(id).orElseThrow(() -> new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR));
        if(Objects.nonNull(response.getOrganizationId()) && CollectionUtils.isNotEmpty(lstOrganization)) {
            var organization = lstOrganization.stream().filter(Objects::nonNull)
                            .filter(el->response.getOrganizationId().equals(el.getOrganizationId()))
                                    .findFirst().orElse(null);
            if (Objects.nonNull(organization)) {
                response.setOrganizationName(organization.getName());
            }
        }
        return response;
    }

    @Override
    public CatWarehouse delete(Integer id) {
        var catWarehouse = catWarehouseRepository.findById(id).orElseThrow(() -> new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR));
        if (catWarehouse.getDeleted() == 1) {
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
        if (!(catWarehouse.getApprovalStatus() == ApprovalStatus.PENDING
                || catWarehouse.getStatus() == Status.WAITING_APPROVAL)){
            throw new ApplicationException("Chỉ có thể xóa bản ghi khi trạng thái phê duyệt là chờ phê duyệt");
        }

        catWarehouse.setDeleted(1);
        return catWarehouseRepository.save(catWarehouse);
    }

    @Override
    public CatWarehouse create(CatWarehouseDTO dto) {
        /// VALIDATE MAX LENGTHHHHHHHHHHHHHHHHHHHH
        validateMaxLength(dto);
        CatWarehouse catWarehouse;
        if (dto.getWarehouseId() != null) {
            catWarehouse = catWarehouseRepository.findById(dto.getWarehouseId())
                    .orElseThrow(() -> new RuntimeException("CatWarehouse not found"));

            if(catWarehouse.getApprovalStatus() != null && catWarehouse.getApprovalStatus() == ApprovalStatus.APPROVED) {
                throw new ApplicationException("Kho đã duyệt không thể chỉnh sửa");
            }
            boolean isExistWarehouseCode = catWarehouseRepository.existsByWarehouseCode(dto.getWarehouseCode(), dto.getWarehouseId());
            if (isExistWarehouseCode) {
                throw new ApplicationException(dto.getWarehouseCode() + " mã kho đã tồn tại");
            }


            CatWarehouse found = catWarehouseRepository.findByInputCodeAndDeleted(dto.getInputCode(), GlobalConstant.FALSE);
            if (found!= null && !Objects.equals(found.getWarehouseId(), dto.getWarehouseId())) {
                throw new ApplicationException("Mã ánh xạ: " + dto.getInputCode() + " đã tồn tại");
            }


            CatWarehouseMapper.INSTANCE.updateEntityFromDTO(dto, catWarehouse);
            if (dto.getApprovalStatus() != null) {
                if (dto.getApprovalStatus() == ApprovalStatus.APPROVED) {
                    catWarehouse.setStatus(Status.IS_ACTIVE);
                    catWarehouse.setApprovalStatus(ApprovalStatus.APPROVED);
                } else if (dto.getApprovalStatus() == ApprovalStatus.REJECTED) {
//                    catWarehouse.setStatus(Status.UNIT_REJECTED);
                    catWarehouse.setApprovalStatus(ApprovalStatus.REJECTED);
                } else {
                    catWarehouse.setStatus(Status.CREATED);
                }
            } else {
                catWarehouse.setStatus(Status.CREATED);
            }
            if(dto.getIsSuspend() != null) catWarehouse.setStatus(Status.IN_ACTIVE);
            if(dto.getInputCode().length() > 3){
                throw new ApplicationException("Mã ánh xạ không đưc vượt quá 3 kí tự");
            }
            catWarehouse.setInputCode(dto.getInputCode());
            catWarehouse.setDeleted(Constant.NO_DELETE);
        } else {
            boolean isExistWarehouseCode = catWarehouseRepository.existsByWarehouseCode(dto.getWarehouseCode());
            if (isExistWarehouseCode) {
                throw new ApplicationException(dto.getWarehouseCode() + " mã kho đã tồn tại");
            }

            catWarehouse = CatWarehouseMapper.INSTANCE.toEntity(dto);
            String inputCode = catWarehouse.getGlCode().substring(Math.max(0, catWarehouse.getGlCode().length() - 3));
            CatWarehouse found = catWarehouseRepository.findByInputCodeAndDeleted(inputCode, GlobalConstant.FALSE);

            if (found!= null && !Objects.equals(found.getWarehouseId(), dto.getWarehouseId())) {
                throw new ApplicationException("Mã ánh xạ: " + inputCode + " đã tồn tại");
            }

            catWarehouse.setStatus(Status.CREATED);
            catWarehouse.setDeleted(Constant.NO_DELETE);
            catWarehouse.setInputCode(inputCode);
            catWarehouse.setCreatedDTG(LocalDateTime.now());
            if (catWarehouse.getApprovalStatus() == null) {
                catWarehouse.setApprovalStatus(ApprovalStatus.PENDING);
                catWarehouse.setStatus(Status.WAITING_APPROVAL);
            }
        }
//        return catWarehouseRepository.save(catWarehouse);
        try {
            return catWarehouseRepository.save(catWarehouse);
        } catch (Exception e) {
            log.error("Error while saving data: ", e);
            throw new ApplicationException(I18n.COMMON_ERROR_SERVER_ERROR);
        }
    }

    @Override
    public CatWarehouse updateStatus(CatWarehouseDTO dto) {
        CatWarehouse catWarehouse = catWarehouseRepository.findById(dto.getWarehouseId())
                .orElseThrow(() -> new RuntimeException("CatWarehouse not found"));
        catWarehouse.setStatus(dto.getIsSuspend() ? Status.IN_ACTIVE : Status.IS_ACTIVE);
        return catWarehouseRepository.save(catWarehouse);
    }


    /// VALIDATE MAX LENGTHHHHHHHHHHHHHHHHHHHH
    private void validateMaxLength(CatWarehouseDTO dto) {
        if(dto.getWarehouseCode() != null && dto.getWarehouseCode().length() > 45) {
            throw new ApplicationException("Mã kho không đươợc quá 45 ký tự");
        }
        if(dto.getWarehouseName() != null && dto.getWarehouseName().length() > 195) {
            throw new ApplicationException("Tên kho không đươợc quá 195 ký tự");
        }
        if(dto.getGlCode() != null && dto.getGlCode().length() > 45) {
            throw new ApplicationException("Mã GL của đơn vị quản lý kho không đươợc quá 45 ký tự");
        }
        if(dto.getLocation() != null && dto.getLocation().length() > 495) {
            throw new ApplicationException("Địa chỉ kho không đươợc quá 495 ký tự");
        }
    }

}


