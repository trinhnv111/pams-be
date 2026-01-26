package com.smart.transfer.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;
import com.smart.transfer.model.dto.NormalCardImportDTO;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferRequestCompleteDTO {
    private TransferOrderDTO transferOrder; // Thông tin chung
    private List<NormalCardImportDTO> details; // Danh sách chi tiết
    private MultipartFile attachmentFile; // File đính kèm
}
