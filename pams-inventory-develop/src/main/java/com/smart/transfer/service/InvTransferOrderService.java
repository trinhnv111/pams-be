package com.smart.transfer.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import com.smart.transfer.entity.TransferTransferOrder;
import com.smart.transfer.model.dto.ImportHiCardDTO;
import com.smart.transfer.model.dto.InvTransferOrderDTO;
import com.smart.transfer.model.response.ITransferReportResponse;

import java.io.IOException;
import java.util.List;

public interface InvTransferOrderService {

    Page<InvTransferOrderDTO> search(InvTransferOrderDTO.Request request, Pageable pageable);
    Page<InvTransferOrderDTO> searchForDcTransfer(InvTransferOrderDTO.Request request, Pageable pageable);
    Page<InvTransferOrderDTO> searchForDcTransferV2(InvTransferOrderDTO.Request request, Pageable pageable);

    byte[] exportExcelTransferSuggestion(InvTransferOrderDTO.Request request) throws IOException;

    TransferTransferOrder delete(Long id);

    InvTransferOrderDTO findById(Integer id);

    List<ITransferReportResponse> report(String fromDate, String toDate);

    byte[] reportTransfer(String fromDate, String toDate) throws IOException;

    byte[] downloadHiCardTemplate(Integer warehouseId) throws IOException;

    ImportHiCardDTO.ImportHiCardDTOResult importFileExcelHiCard(MultipartFile file);
}
