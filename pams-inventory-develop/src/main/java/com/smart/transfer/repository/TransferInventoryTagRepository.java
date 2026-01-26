package com.smart.transfer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import com.smart.transfer.entity.TransferInventoryTag;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TransferInventoryTagRepository extends JpaRepository<TransferInventoryTag, Integer> {

    Optional<TransferInventoryTag> findByTagAndDeleted(String tag, Integer deleted);
    Optional<TransferInventoryTag> findFirstByTagAndDeleted(String tag, Integer deleted);

    List<TransferInventoryTag> findAllByTagAndDeleted(String tag, Integer deleted);

    @Query("select count(t) > 0 from TransferInventoryTag t,TransferInventory i where t.inventoryId = i.inventoryId and t.tag=:tag and i.wareHouseID= :fromWarehouseID and t.deleted = 0")
    boolean checkExistTagWarehouse(String tag, Integer fromWarehouseID);

    @Transactional
    @Modifying
    @Query("delete from TransferInventoryTag i where i.inventoryId=:inventoryId and i.status = 0 and i.updatedDTG is null")
    void deleteTagNew(Integer inventoryId);

    @Query(value = "select Quantity - exportquantity- (select count(1) from card.wh_InventoryTags wit where InventoryID  = :inventoryId and Status = 1) from card.wh_Inventory wi where InventoryID  = :inventoryId",nativeQuery = true)
    int countQuantityCardBlank(Integer inventoryId);

    @Query(value = "select count(1) from card.wh_InventoryTags wit where InventoryID  = :inventoryId and Status =1",nativeQuery = true)
    int countQuantityCard(Integer inventoryId);

    @Transactional
    @Modifying
    @Query("update TransferInventoryTag i set i.inventoryId = :inventoryIdOld, i.status = 1  where i.inventoryId=:inventoryNew and i.status = 0 and i.updatedDTG is not null")
    void updateTagToInventoryOld(Integer inventoryNew, Integer inventoryIdOld);

    Optional<TransferInventoryTag> findByTagAndStatusAndDeleted(String idCard, int statusTagActive, int notDelete);


    List<TransferInventoryTag> findAllByInventoryIdInAndDeleted(List<Integer> inventoryId, Integer deleted);


}
