package com.smart.transfer.service.impl;

import com.alibaba.excel.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.smart.client.exceptions.ApplicationException;
import com.smart.transfer.entity.TransferInventory;
import com.smart.transfer.entity.TransferTransferDetail;
import com.smart.transfer.entity.TransferTransferInventoryContract;
import com.smart.transfer.entity.TransferTransferOrder;
import com.smart.transfer.model.request.TransferDetailRequest;
import com.smart.transfer.model.request.TransferInventoryRequest;
import com.smart.transfer.model.request.TransferSaveRequest;
import com.smart.transfer.repository.TransferInventoryContractRepository;
import com.smart.transfer.repository.TransferInventoryRepository;
import com.smart.transfer.repository.TransferOrderRepository;
import com.smart.transfer.repository.TransferTransferDetailRepository;
import com.smart.transfer.service.ReceivingTransfersService;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReceivingTransfersServiceImpl implements ReceivingTransfersService {

    private final TransferOrderRepository transferOrderRepository;
    private final TransferTransferDetailRepository transferDetailRepository;
    private final TransferInventoryRepository inventoryRepository;
    private final TransferInventoryContractRepository transferInventoryContractRepository;

    @Override
    @Transactional
    public void saveReceivingTransfers(TransferSaveRequest request) {
        TransferTransferOrder transferOrder = validateTransferOrder(request.getTransferOrderId());

        for (TransferDetailRequest detail : request.getDetails()) {
            processTransferDetail(detail, transferOrder);
        }
    }

    private TransferTransferOrder validateTransferOrder(Integer transferOrderId) {
        TransferTransferOrder transferOrder = transferOrderRepository.findById(transferOrderId)
                .orElseThrow(() -> new ApplicationException("Transfer order not found"));

        if (transferOrder.getDeleted() != 0) {
            throw new ApplicationException("Transfer order has been deleted");
        }
        return transferOrder;
    }

    private void processTransferDetail(TransferDetailRequest detail, TransferTransferOrder transferOrder) {
        TransferTransferDetail transferDetail = validateTransferDetail(detail);
        validateTotalTransferQuantity(detail, transferDetail);

        for (TransferInventoryRequest transfer : detail.getInventoryTransfers()) {
            if (transfer.getTransferQuantity() > 0) {
                TransferTransferInventoryContract contract = transferInventoryContractRepository
                        .findExistingContract(
                                detail.getTransferDetailsId(),
                                transfer.getInventoryId(),
                                transfer.getContractNo(),
                                transfer.getAssignmentCode()
                        )
                        .orElseThrow(() -> new ApplicationException("Contract not found"));

                int quantityDifference = transfer.getTransferQuantity() - contract.getTransferQuantity();

                if (quantityDifference != 0) {
                    TransferInventory sourceInventory = updateInventoryQuantity(
                            transfer.getInventoryId(),
                            quantityDifference,
                            transferOrder.getFromWarehouseId()
                    );

                    if (detail.isIncludePrintedMaterials()) {
                        updatePrintedMaterialsQuantity(
                                transfer.getInventoryId(),
                                quantityDifference,
                                transferOrder.getFromWarehouseId()
                        );
                        createOrUpdateDestinationPrintedMaterials(
                                transfer.getInventoryId(),
                                transfer.getTransferQuantity(),
                                transferOrder.getToWarehouseId(),
                                detail.getTransferDetailsId(),
                                contract
                        );
                    } else {
                        createOrUpdateDestinationInventory(
                                sourceInventory,
                                transfer.getTransferQuantity(),
                                transferOrder.getToWarehouseId(),
                                null,
                                detail.getTransferDetailsId(),
                                contract
                        );
                    }
                }

                contract.setTransferQuantity(transfer.getTransferQuantity());
                transferInventoryContractRepository.save(contract);
            }
        }
    }

    private TransferTransferDetail validateTransferDetail(TransferDetailRequest detail) {
        TransferTransferDetail transferDetail = transferDetailRepository.findById(detail.getTransferDetailsId())
                .orElseThrow(() -> new ApplicationException("Transfer detail not found"));

        if (transferDetail.getDeleted() != 0) {
            throw new ApplicationException("Transfer detail has been deleted");
        }
        return transferDetail;
    }

    private void validateTotalTransferQuantity(TransferDetailRequest detail, TransferTransferDetail transferDetail) {
        int totalTransferQuantity = detail.getInventoryTransfers().stream()
                .mapToInt(TransferInventoryRequest::getTransferQuantity)
                .sum();

        if (totalTransferQuantity > transferDetail.getQuantityOrder()) {
            throw new ApplicationException(
                    String.format("Total transfer quantity (%d) exceeds order quantity (%d)",
                            totalTransferQuantity, transferDetail.getQuantityOrder())
            );
        }
    }

    private TransferInventory updateInventoryQuantity(Integer inventoryId, int quantityDifference, Integer warehouseId) {
        TransferInventory inventory = inventoryRepository.findById(inventoryId)
                .filter(inv -> inv.getDeleted() == 0)
                .filter(inv -> inv.getWareHouseID().equals(warehouseId))
                .orElseThrow(() -> new ApplicationException("Inventory not found or invalid"));

        if (inventory.getQuantity() < quantityDifference) {
            throw new ApplicationException(
                    String.format("Not enough inventory quantity (%d < %d)",
                            inventory.getQuantity(), quantityDifference)
            );
        }

        inventory.setQuantity(inventory.getQuantity() - quantityDifference);
        return inventoryRepository.save(inventory);
    }

    private TransferInventory createOrUpdateDestinationInventory(
            TransferInventory sourceInventory,
            int transferQuantity,
            Integer destinationWarehouseId,
            List<String> newParentIds,
            Integer transferDetailId,
            TransferTransferInventoryContract contract
    ) {
        TransferInventory destinationInventory = inventoryRepository
                .findByCommodityAndWarehouseAndGRN(
                        sourceInventory.getCommodityTypeCategoryID(),
                        destinationWarehouseId,
                        sourceInventory.getGoodsReceiptNoteDetailID()
                )
                .orElse(null);

        if (destinationInventory == null) {
            destinationInventory = new TransferInventory();
            BeanUtils.copyProperties(sourceInventory, destinationInventory,
                    "inventoryId", "quantity", "wareHouseID", "inventoryParentId");

            destinationInventory.setWareHouseID(destinationWarehouseId);
            destinationInventory.setQuantity(transferQuantity);
            destinationInventory.setDeleted(0);
            destinationInventory.setVersion(1);
        } else {
            // Tính toán số lượng mới = số lượng hiện tại - số lượng chuyển cũ + số lượng chuyển mới
            int currentQty = destinationInventory.getQuantity();
            int oldTransferQty = contract.getTransferQuantity();
            int newQty = currentQty - oldTransferQty + transferQuantity;

            destinationInventory.setQuantity(newQty);
            destinationInventory.setVersion(destinationInventory.getVersion() + 1);
        }

        if (newParentIds != null && !newParentIds.isEmpty()) {
            destinationInventory.setInventoryParentId(String.join(",", newParentIds));
        }

        return inventoryRepository.save(destinationInventory);
    }

    private void createOrUpdateDestinationPrintedMaterials(
            Integer sourceInventoryId,
            int transferQuantity,
            Integer destinationWarehouseId,
            Integer transferDetailId,
            TransferTransferInventoryContract contract
    ) {
        TransferInventory sourceInventory = inventoryRepository.findById(sourceInventoryId)
                .orElseThrow(() -> new ApplicationException("Main inventory not found"));

        if (StringUtils.isBlank(sourceInventory.getInventoryParentId())) {
            return;
        }

        List<String> newPrintedMaterialIds = new ArrayList<>();
        String[] printedMaterialIds = sourceInventory.getInventoryParentId().split(",");

        for (String printedMaterialId : printedMaterialIds) {
            Integer materialId = Integer.valueOf(printedMaterialId.trim());
            TransferInventory sourcePrintedMaterial = inventoryRepository.findById(materialId)
                    .orElseThrow(() -> new ApplicationException("Printed material not found: " + materialId));

            TransferInventory newPrintedMaterial = createOrUpdateDestinationInventory(
                    sourcePrintedMaterial,
                    transferQuantity,
                    destinationWarehouseId,
                    null,
                    transferDetailId,
                    contract
            );

            newPrintedMaterialIds.add(String.valueOf(newPrintedMaterial.getInventoryId()));
        }

        createOrUpdateDestinationInventory(
                sourceInventory,
                transferQuantity,
                destinationWarehouseId,
                newPrintedMaterialIds,
                transferDetailId,
                contract
        );
    }

    private void updatePrintedMaterialsQuantity(Integer mainInventoryId, int quantityDifference, Integer warehouseId) {
        TransferInventory mainInventory = inventoryRepository.findById(mainInventoryId)
                .orElseThrow(() -> new ApplicationException("Main inventory not found"));

        if (StringUtils.isBlank(mainInventory.getInventoryParentId())) {
            return;
        }

        String[] printedMaterialIds = mainInventory.getInventoryParentId().split(",");
        for (String printedMaterialId : printedMaterialIds) {
            updateInventoryQuantity(
                    Integer.valueOf(printedMaterialId.trim()),
                    quantityDifference,
                    warehouseId
            );
        }
    }

    @Override
    @Transactional
    public void saveTransferInventoryContract(Integer transferOrderId) {
        TransferTransferOrder transferOrder = validateTransferOrder(transferOrderId);
        transferOrderRepository.updateStatus(transferOrder.getTransferOrderId().longValue(), 15);
        List<Integer> transferDetailIds = transferDetailRepository.findTransferDetailIdsByTransferOrderId(transferOrderId);

        for (Integer transferDetailId : transferDetailIds) {
            insertTransferInventoryContracts(transferDetailId);
        }
    }

    private void insertTransferInventoryContracts(Integer transferDetailId) {
        List<Object[]> inventoryData = transferInventoryContractRepository.findTransferInventoryContractData(transferDetailId);

        if (inventoryData.isEmpty()) {
            return;
        }

        List<TransferTransferInventoryContract> contractsToSave = inventoryData.stream().map(data -> {
            TransferTransferInventoryContract contract = new TransferTransferInventoryContract();
            contract.setTransferDetailsId(((Number) data[0]).intValue());
            contract.setInventoryId(((Number) data[1]).intValue());
            contract.setContractNo((String) data[2]);
            contract.setAssignmentCode((String) data[3]);
            contract.setTransferQuantity(0);
            contract.setDeleted(0);
            contract.setVersion(1);
            return contract;
        }).collect(Collectors.toList());

        transferInventoryContractRepository.saveAll(contractsToSave);
    }
}