package com.smart.warehouse.repository.custom.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import com.smart.common.approval_process.model.request.BaseRequest;
import com.smart.common.utils.CardSchemaBaseRepository;
import com.smart.warehouse.model.dto.AttachmentDTO;
import com.smart.warehouse.repository.custom.AttachmentRepositoryCustom;

import java.util.HashMap;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class AttachmentRepositoryCustomImpl extends CardSchemaBaseRepository implements AttachmentRepositoryCustom {

    //huydq - SSV - 22/04 - begin
    //BUG-C0425-0242
    @Override
    public Page<AttachmentDTO> findAttachments(Integer type, Integer refId, Pageable pageable) {
        StringBuilder query = new StringBuilder();
        Map<String, Object> params = new HashMap<>();

        query.append(" SELECT DISTINCT a.AttachmentID as attachmentId, ")
                .append(" a.Adm_AttachmentID as admAttachmentId, ")
                .append(" a.RefID as refId, ")
                .append(" a.Type as type, ")
                .append(" a.FileName as fileName, ")
                .append(" a.FileNameECM as fileNameECM, ")
                .append(" a.MimeType as mimeType, ")
                .append(" a.Status as status, ")
                .append(" a.CreatedBy as createdBy, ")
                .append(" a.CreatedDTGUTC as createdDTGUTC, ")
                .append(" a.UpdatedDTGUTC as updatedDTGUTC, ")
                .append(" a.FullName as fullName, ")
                .append(" a.ApproverBy as approverBy, ")
                .append(" a.ApproverFullName as approverFullName ");
        query.append(" FROM card.wh_Attachment a ");
        if (type == 1) {
            query.append(" JOIN card.wh_GoodsReceiptNote xxx ON a.RefID = xxx.GoodsReceiptNoteID ");
            query.append(" AND a.Code LIKE 'NK%' ");
        } else if (type == 2) {
            query.append(" JOIN card.wh_TransferOrders xxx ON a.RefID = xxx.TransferOrderID ");
            query.append(" AND a.Code LIKE 'DN%' ");
        }else if (type == 3) {
            query.append(" JOIN card.wh_DCTransferOrders xxx ON a.RefID = xxx.DCTransferOrderID ");
            query.append(" AND a.Code LIKE 'DC%' ");
        } else if (type == 4) {
            query.append(" JOIN card.wh_ReturnReceipt xxx ON a.RefID = xxx.ReturnReceiptID ");
            query.append(" AND a.Code LIKE 'TN%' ");
        } else if (type == 5) {
            query.append(" JOIN wh_CommodityTypeCategory xxx ON a.RefID = xxx.CommodityTypeCategoryID ");
            query.append(" AND a.Code LIKE 'HHDV%' ");
        }
        query.append(" WHERE a.RefID = :refId ");
        ///  26/04/2025 mkhai BEGINNNNNNN
        if (type == 3) {
            query.append(" AND a.Deleted = 0 AND ((xxx.Deleted = 0 and xxx.Status <> 0) or (xxx.Deleted = 1 and xxx.Status = 0))");

        } else {
            query.append(" AND a.Deleted = 0 AND xxx.Deleted = 0");
        }
        ///  26/04/2025 mkhai ENDDDDDDDDDDDDDDDDD
        params.put("refId", refId);
        return getListPagination(
                query.toString(),
                params,
                BaseRequest.builder()
                        .page(pageable.getPageNumber())
                        .size(pageable.getPageSize())
                        .build(),
                AttachmentDTO.class,
                "createdDTGUTC DESC"
        );
    }

    //huydq - SSV - 22/04 - end


}
