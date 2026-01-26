package com.smart.common.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.smart.client.exceptions.ApplicationException;
import com.smart.client.exceptions.ThirdPartyServiceException;
import com.smart.client.i18n.I18n;
import com.smart.client.utils.ResponseData;
import com.smart.client.utils.Utils;
import com.smart.common.approval_process.enums.ApprovalType;
import com.smart.common.approval_process.model.dto.AdmAttachment;
import com.smart.common.rest_client.ECMClient;
import com.smart.constants.Constant;
import com.smart.warehouse.model.dto.UploadFileToECMRequestDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.smart.common.enums.AttachmentType;
import com.smart.common.enums.Status;
import com.smart.disposal_usage.model.constant.GlobalConstant;
import com.smart.warehouse.entity.WhAttachmentEntity;
import com.smart.warehouse.mapper.AttachmentMapper;
import com.smart.warehouse.model.dto.AttachmentDTO;
import com.smart.warehouse.model.request.AttachmentRequest;
import com.smart.warehouse.repository.AttachmentRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileSevices {

    private final AttachmentRepository attachmentRepository;
    private final ECMClient ecmClient;
    private final AttachmentMapper attachmentMapper;
    private static final String USER_ID = "not_found";

    @Transactional
    public AttachmentDTO saveAttachment(
                                        String code,
                                        String ecmAttachmentType,
                                        Long refType,
                                        Status refStatus,
                                        AttachmentRequest request) {
        log.info("Save attachment for refId: {}", request.getRefId());
        if (Objects.isNull(request.getFile())) {
            throw new ApplicationException("File is required");
        }
        try {
            var currentUser = Utils.getUserName(); /// HoanNNT - SSVN - 19/05 - BUG-C0425-0275
            UploadFileToECMRequestDTO uploadFileToECMRequest = new UploadFileToECMRequestDTO();
            uploadFileToECMRequest.setRefId(request.getRefId());
            uploadFileToECMRequest.setRefType(refType);
            uploadFileToECMRequest.setAttachmentType(Strings.isNotBlank(ecmAttachmentType) ? ecmAttachmentType
                    : GlobalConstant.ATTACHMENT_TYPE_OTHER);
            var responseEcm = sendFileToECM(request.getFile(), uploadFileToECMRequest);
            var responseData = responseEcm.getData();
            if (CollectionUtils.isNotEmpty(responseData)) {
                var admAttachment = responseData.getFirst();
                WhAttachmentEntity attachment = new WhAttachmentEntity();
                attachment.setCode(code);
                attachment.setRefId(request.getRefId().intValue());
                attachment.setType(request.getType());
                attachment.setFileNameECM(admAttachment.getDisplayName());
                attachment.setFileName(request.getFile().getOriginalFilename());
                attachment.setMimeType(request.getFile().getContentType());
                attachment.setCreatedBy(currentUser);
                attachment.setFullName(currentUser);
                if (Objects.nonNull(admAttachment.getAttachmentId())) {
                    attachment.setAdmAttachmentId(admAttachment.getAttachmentId().intValue());
                }
                attachment.setEcmItemId(admAttachment.getEcmItemId());
                attachment.setDeleted(0);
                attachment.setCreatedDTGUTC(LocalDateTime.now());
                attachment.setStatus(refStatus.getValue());
                attachment.setCreatorId(currentUser);
                attachment.setFileApproval(1);
                attachment.setFileError(0);
                if (ApprovalType.INVENTORY.getRefType() != refType.intValue()) {
                    var fileCheck = attachmentRepository.findAllByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
                    if (CollectionUtils.isNotEmpty(fileCheck)) {
                        var fileDelete = fileCheck.stream()
                                .filter(Objects::nonNull)
                                .filter(f -> f.getType() != AttachmentType.HANDOVER_RECORD)
                                .filter(f -> f.getFileName().trim().equalsIgnoreCase(attachment.getFileName().trim()))
                                .toList();
                        if (CollectionUtils.isNotEmpty(fileDelete)) {
                            fileDelete.forEach(f -> {
                                f.setDeleted(GlobalConstant.IS_DELETE);
                            });
                            attachmentRepository.saveAll(fileDelete);
                        }
                    }
                }
                return attachmentMapper.toDto(attachmentRepository.save(attachment));
            }
            log.error("Response Data from ECM is empty");
            throw new ApplicationException(I18n.FILE_UPLOAD_FAILED);
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error saving attachment: {}", e.getMessage());
            throw new ApplicationException(I18n.FILE_UPLOAD_FAILED);
        }
    }

    public byte[] downloadFileEcm(Integer admAttachmentId) {
        try {
            var response = ecmClient.downloadFile(admAttachmentId);
            if (response == null || response.length == 0) {
                throw new ApplicationException("File không tồn tại trên hệ thông ECM");
            }
            return response;
        } catch (Exception e) {
            log.error("Error download file from ECM: {}", e.getMessage());
            throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS_ECM : " + e.getMessage());
        }
    }


    private ResponseData<List<AdmAttachment>> sendFileToECM(MultipartFile file,
                                                            UploadFileToECMRequestDTO uploadFileToECMRequest) {
        Gson gson = new GsonBuilder().setDateFormat(Constant.GSON_DATE_FORMAT_TIME_ZONE_7_PLUS).create();
        try {
            var response = ecmClient.uploadFile(List.of(file),
                    gson.toJson(uploadFileToECMRequest));
            log.error("Response ECM: {}", response);
            if (Objects.isNull(response)) {
                throw new ApplicationException(I18n.FILE_UPLOAD_FAILED);
            }
            return response;
        } catch (ThirdPartyServiceException e) {
            log.error("Error sending file to ECM "+file.getName() +": "+ e.getMessage());
            throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS_ECM : " + e.getMessage());
        } catch (Exception e) {
            log.error("Error sending file to ECM "+file.getName() +": "+ e.getMessage());
            throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS_ECM : " + e.getMessage());
        }
    }

    public void saveFilePdf(String fileName, String contentType, byte[] content, long refId, String code,
                Long refType) {
        MultipartFile fileSave = new MockMultipartFile(fileName,
                fileName,
                contentType,
                content);
        AttachmentRequest request = AttachmentRequest.builder()
                .refId(refId)
                .type(AttachmentType.APPROVAL_REQUIRED_DOCUMENT)
                .file(fileSave)
                .build();
        saveAttachment(code, null,
                refType,
                Status.SYSTEM_FILE, request);
    }
    public List<AttachmentDTO> saveAttachmentIntoDatabase(List<WhAttachmentEntity> listAttachment, String code){
        List<WhAttachmentEntity> lstFileCheck = new ArrayList<>();
        for (var attachment : listAttachment) {
            var fileCheck = attachmentRepository.findAllByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
            if (CollectionUtils.isNotEmpty(fileCheck)) {
                var fileDelete = fileCheck.stream()
                        .filter(Objects::nonNull)
                        .filter(f -> f.getFileName().trim().equalsIgnoreCase(attachment.getFileName().trim()))
                        .toList();
                if (CollectionUtils.isNotEmpty(fileDelete)) {
                    fileDelete.forEach(f -> {
                        f.setDeleted(GlobalConstant.IS_DELETE);
                    });
                    lstFileCheck.addAll(fileDelete);
                }
            }
        }
        if (CollectionUtils.isNotEmpty(lstFileCheck)) {
            /// Nếu file đã tồn tại thì đánh delete tránh file trùng tên
            attachmentRepository.saveAll(lstFileCheck);
        }
        return attachmentMapper.toDto(attachmentRepository.saveAll(listAttachment));
    }

    @Transactional
    public AttachmentDTO saveAttachmentError(
            String code,
            String ecmAttachmentType,
            Long refType,
            Status refStatus,
            AttachmentRequest request,
            String token , String resourceCode, String resourceId,
            String clientMessageId, String currentUser) {
        log.info("Save attachment for refId: {}", request.getRefId());
        if (Objects.isNull(request.getFile())) {
            throw new ApplicationException("File is required");
        }
        try {
            var fileCheck = attachmentRepository.findAllByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
            if (CollectionUtils.isNotEmpty(fileCheck)) {
                var fileDelete = fileCheck.stream()
                        .filter(Objects::nonNull)
                        .filter(f -> f.getFileName().trim().equalsIgnoreCase(request.getFile().getOriginalFilename().trim()))
                        .toList();
                if (CollectionUtils.isNotEmpty(fileDelete)) {
                    fileDelete.forEach(f -> {
                        f.setDeleted(GlobalConstant.IS_DELETE);
                    });
                    attachmentRepository.saveAll(fileDelete);
                }
            }
            UploadFileToECMRequestDTO uploadFileToECMRequest = new UploadFileToECMRequestDTO();
            uploadFileToECMRequest.setRefId(request.getRefId());
            uploadFileToECMRequest.setRefType(refType);
            uploadFileToECMRequest.setAttachmentType(Strings.isNotBlank(ecmAttachmentType) ? ecmAttachmentType
                    : GlobalConstant.ATTACHMENT_TYPE_OTHER);
            var responseEcm = sendFileToECMLogError(request.getFile(), uploadFileToECMRequest,
                    token, resourceCode, resourceId, clientMessageId);
            var responseData = responseEcm.getData();
            if (CollectionUtils.isNotEmpty(responseData)) {
                var admAttachment = responseData.getFirst();
                WhAttachmentEntity attachment = new WhAttachmentEntity();
                attachment.setCode(code);
                attachment.setRefId(request.getRefId().intValue());
                attachment.setType(request.getType());
                attachment.setFileNameECM(admAttachment.getDisplayName());
                attachment.setFileName(request.getFile().getOriginalFilename());
                attachment.setMimeType(request.getFile().getContentType());
                attachment.setCreatedBy(currentUser);
                attachment.setFullName(currentUser);
                if (Objects.nonNull(admAttachment.getAttachmentId())) {
                    attachment.setAdmAttachmentId(admAttachment.getAttachmentId().intValue());
                }
                attachment.setEcmItemId(admAttachment.getEcmItemId());
                attachment.setDeleted(0);
                attachment.setCreatedDTGUTC(LocalDateTime.now());
                attachment.setStatus(refStatus.getValue());
                attachment.setCreatorId(currentUser);
                attachment.setFileApproval(0);
                attachment.setFileError(1);
                return attachmentMapper.toDto(attachmentRepository.save(attachment));
            }
            log.error("Response Data from ECM is empty");
            throw new ApplicationException(I18n.FILE_UPLOAD_FAILED);
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error saving attachment: {}", e.getMessage());
            throw new ApplicationException(I18n.FILE_UPLOAD_FAILED);
        }
    }

    private ResponseData<List<AdmAttachment>> sendFileToECMLogError(MultipartFile file,
                                                            UploadFileToECMRequestDTO uploadFileToECMRequest,
                                                            String token , String resourceCode, String resourceId,
                                                            String clientMessageId) {
        Gson gson = new GsonBuilder().setDateFormat(Constant.GSON_DATE_FORMAT_TIME_ZONE_7_PLUS).create();
        try {
            var response = ecmClient.uploadFileLogError(List.of(file),
                    gson.toJson(uploadFileToECMRequest), token, resourceCode, resourceId, clientMessageId);
            log.error("Response ECM: {}", response);
            if (Objects.isNull(response)) {
                throw new ApplicationException(I18n.FILE_UPLOAD_FAILED);
            }
            return response;
        } catch (ThirdPartyServiceException e) {
            log.error("Error sending file to ECM "+file.getName() +": "+ e.getMessage());
            throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS_ECM : " + e.getMessage());
        } catch (Exception e) {
            log.error("Error sending file to ECM "+file.getName() +": "+ e.getMessage());
            throw new ApplicationException("Lỗi khi gọi đến hệ thống PAMS_ECM : " + e.getMessage());
        }
    }

    @Transactional
    public void saveAttachmentWhenAsync(
            String code,
            String ecmAttachmentType,
            Long refType,
            Status refStatus,
            AttachmentRequest request,
            String token , String resourceCode, String resourceId,
            String clientMessageId, String currentUser) {
        log.info("Save attachment for refId: {}", request.getRefId());
        if (Objects.isNull(request.getFile())) {
            throw new ApplicationException("File is required");
        }
        try {
            var fileCheck = attachmentRepository.findAllByCodeAndDeleted(code, GlobalConstant.NOT_DELETE);
            if (CollectionUtils.isNotEmpty(fileCheck)) {
                var fileDelete = fileCheck.stream()
                        .filter(Objects::nonNull)
                        .filter(f -> f.getFileName().trim().equalsIgnoreCase(request.getFile().getOriginalFilename().trim()))
                        .toList();
                if (CollectionUtils.isNotEmpty(fileDelete)) {
                    fileDelete.forEach(f -> {
                        f.setDeleted(GlobalConstant.IS_DELETE);
                    });
                    attachmentRepository.saveAll(fileDelete);
                }
            }
            UploadFileToECMRequestDTO uploadFileToECMRequest = new UploadFileToECMRequestDTO();
            uploadFileToECMRequest.setRefId(request.getRefId());
            uploadFileToECMRequest.setRefType(refType);
            uploadFileToECMRequest.setAttachmentType(Strings.isNotBlank(ecmAttachmentType) ? ecmAttachmentType
                    : GlobalConstant.ATTACHMENT_TYPE_OTHER);
            var responseEcm = sendFileToECMLogError(request.getFile(), uploadFileToECMRequest,
                    token, resourceCode, resourceId, clientMessageId);
            var responseData = responseEcm.getData();
            if (CollectionUtils.isNotEmpty(responseData)) {
                var admAttachment = responseData.getFirst();
                WhAttachmentEntity attachment = new WhAttachmentEntity();
                attachment.setCode(code);
                attachment.setRefId(request.getRefId().intValue());
                attachment.setType(request.getType());
                attachment.setFileNameECM(admAttachment.getDisplayName());
                attachment.setFileName(request.getFile().getOriginalFilename());
                attachment.setMimeType(request.getFile().getContentType());
                attachment.setCreatedBy(currentUser);
                attachment.setFullName(currentUser);
                if (Objects.nonNull(admAttachment.getAttachmentId())) {
                    attachment.setAdmAttachmentId(admAttachment.getAttachmentId().intValue());
                }
                attachment.setEcmItemId(admAttachment.getEcmItemId());
                attachment.setDeleted(0);
                attachment.setCreatedDTGUTC(LocalDateTime.now());
                attachment.setStatus(refStatus.getValue());
                attachment.setCreatorId(currentUser);
                attachment.setFileApproval(0);
                attachment.setFileError(0);
                attachmentRepository.save(attachment);
            } else {
                log.error("Response Data from ECM is empty");
                throw new ApplicationException(I18n.FILE_UPLOAD_FAILED);
            }
        } catch (ApplicationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error saving attachment: {}", e.getMessage());
            throw new ApplicationException(I18n.FILE_UPLOAD_FAILED);
        }
    }

}
