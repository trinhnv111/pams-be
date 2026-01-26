package com.smart.disposal_usage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.smart.disposal_usage.model.dto.*;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageDetails;
import com.smart.disposal_usage.model.entity.DisposalWhDisposalUsageOrders;
import com.smart.disposal_usage.model.entity.DisposalWhPublicationDetail;

import java.time.Instant;
import java.util.List;
import java.util.Optional;


@Repository
public interface DisposalDisposalUsageOrdersRepository extends JpaRepository<DisposalWhDisposalUsageOrders, Long>,
        JpaSpecificationExecutor<DisposalWhDisposalUsageOrders> {

    @Query(value = "SELECT MAX(CAST(REPLACE(Code, :suffCode, '') AS INT)) AS MAX_LOAN_NUMBER " +
            "   FROM card.wh_DisposalUsageOrders " +
            "   WHERE Code LIKE :suffCode + '%'", nativeQuery = true)
    Integer countCodeBySuffCode(String suffCode);

    DisposalWhDisposalUsageOrders findByCodeAndDeleted(String code, Integer deleted);

    @Query(value = "Select d from DisposalWhDisposalUsageDetails d " +
            "where   d.code=:code and d.deleted = 0 order by d.createdDTG desc ")
    List<DisposalWhDisposalUsageDetails> findBydisposalUsageOrdersCode(String code);

    @Query(value = "Select d from DisposalWhPublicationDetail d " +
            "where   d.code=:code and d.deleted = 0 order by d.createdDTG desc ")
    List<DisposalWhPublicationDetail> findPublicationDetailBydisposalUsageOrdersCode(String code);


    /// HoanNNT SSV - 17/05 - update code
    @Query(value = """
            Select
            	d.PublicationDetailsID,
                d.InventoryID as inventoryId,      	
            	d.code,
            	d.QuantityUsed,
            	d.CostReceivingUnitCode,
            	d.ReceivingUnit,
            	d.CommodityCodeL2,
            	ct.Name CommodityNameL2,
                d.ParentCommodityCodeL2,
                ctp.Name ParentCommodityNameL2,
            	i.Quantity,
            	i.exportquantity,
            	i.UnitPrice,
            	d.warehouseId,
            	h.Name warehouseName,
            	h.code warehouseCode
            from
            	wh_PublicationDetails d
            left join card.wh_CommodityTypeCategory ct on
            	d.CommodityCodeL2 = ct.Code
            left join card.wh_CommodityTypeCategory ctp on
            	d.ParentCommodityCodeL2 = ctp.Code
            left join card.wh_Inventory i on
            	d.InventoryID = i.inventoryId
            left join card.wh_Warehouse h on
            	d.warehouseId = h.WarehouseID
            where
            	d.code =:code
            	and
            	 d.deleted = 0
            order by
            	d.createdDTG desc
            """,nativeQuery = true)
    List<IPublicationDetails> findListPublicationDetailBydisposalUsageOrdersCode(String code);

    List<DisposalWhDisposalUsageOrders> findAllByDeletedOrderByCreatedDTGDesc(int deleted);

    @Query(value = "select o from DisposalWhDisposalUsageOrders o where o.deleted <> 1 and ( :startDate is null or :endDate is null or o.createdDTG between :startDate and :endDate) and o.code like :code% " +
            " and o.status = 12")
    List< DisposalWhDisposalUsageOrders> findListDisposalUsageOrdersbyDateAndCode( Instant startDate, Instant endDate, String code);

    DisposalWhDisposalUsageOrders findAllByOrderId(Long orderId);

    DisposalWhDisposalUsageOrders findFirstByCode(String code);

    /// HoanNNT SSV - 17/05 - update code
    @Query(value = """
        Select
            d.OrderID,
            d.Code,
        	d.inventoryId,
        	d.WarehouseID ,
        	d.CommodityTypeCategoryID,
        	d.CommodityCodeL2,
        	d.CommodityNameL2,
        	ww.code WarehouseCode,
        	ww.name WarehouseName,
        	i.Quantity ,
        	ISNULL(i.exportquantity, 0) exportquantity,
        	d.tag,
        	d.DisposalQuantity,
        	i.UnitPrice,
        	d.Content,
        	d.CostReceivingUnitCode,
        	d.ReceivingUnit ,
            ISNULL(d.WithPublication, 0) WithPublication,
        	p.parentName,
        	p.publicationPrice,
        	c1.CommonName CardGroup,
        	c2.commonName CardIssuer
        from
        	card.wh_DisposalUsageDetails d
        left join card.wh_Inventory i on
        	d.inventoryId = i.inventoryId
        left join card.wh_Warehouse ww on
        	d.WarehouseID = ww.WarehouseID
        left join card.wh_CommodityTypeCategory ct on i.commodityTypeCategoryID=ct.commodityTypeCategoryID
        left join card.wh_Common_Card c1 on ct.CardGroup = c1.CommonCode	    
        left join card.wh_Common_Card c2 on ct.CardIssuer = c2.CommonCode	
            left join (SELECT
                  gr.CommondityConfigCode,
                  SUM(gr.publicationPrice) as publicationPrice,
                  STRING_AGG(gr.parentName, ', ') as parentName
                  FROM (
                       SELECT
                        b.CommondityConfigCode,
                        SUM(c.UnitPrice) as publicationPrice,
                        STRING_AGG(c.CommodityNameL2, ', ') as parentName
                        FROM  card.wh_CommodityConfigDetail b
                        LEFT JOIN (
                            SELECT d.CommodityCodeL2, d.UnitPrice, d.wareHouseID, d.CommodityNameL2,
                                    ROW_NUMBER() OVER (PARTITION BY d.CommodityCodeL2 ORDER BY d.CreatedDTG DESC) AS rn
                               FROM card.wh_Inventory d
                               WHERE d.Active = 1 AND d.Deleted = 0 
                        ) c ON b.CommodityCode52 = c.CommodityCodeL2 AND c.rn = 1
                        GROUP BY b.CommondityConfigCode, b.CommodityCode52, c.wareHouseID
                     ) gr GROUP BY gr.CommondityConfigCode
                   ) p on i.InventoryParentId = p.CommondityConfigCode
        where
        	d.deleted = 0
            and d.Code = :disposalUsageOrdersCode
        order by
        	d.createdDTG desc
""", nativeQuery = true)
    List<IDisposalUsageDetails> findListBydisposalUsageOrdersCode(String disposalUsageOrdersCode);
    Optional<DisposalWhDisposalUsageOrders> findByOrderIdAndDeleted(Integer orderId, Integer deleted);
    @Query(value = """
            SELECT * FROM card.wh_DisposalUsageOrders 
            WHERE OrderID = :orderId 
            AND (Deleted IS NULL OR Deleted = 0)
            """, nativeQuery = true)
    Optional<DisposalWhDisposalUsageOrders> findByIdAndNotDeleted(@Param("orderId") Integer orderId);

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE card.wh_DisposalUsageOrders SET Status = :status WHERE OrderID = :orderId""", nativeQuery = true)
    void updateStatus(@Param("orderId") Long orderId, @Param("status") Integer status);
}


