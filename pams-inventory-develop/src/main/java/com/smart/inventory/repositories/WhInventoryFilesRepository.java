package com.smart.inventory.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import com.smart.inventory.entity.WhInventoryFiles;
import com.smart.inventory.repositories.custom.WhInventoryFilesRepositoryCustom;

public interface WhInventoryFilesRepository extends JpaRepository<WhInventoryFiles, Integer>, WhInventoryFilesRepositoryCustom {
    @Transactional
    @Modifying(clearAutomatically = true)
    @Query(value = """
    UPDATE g SET g.Status = :status
        FROM card.wh_Attachment g
        WHERE g.AttachmentID = :id
    """, nativeQuery = true)
    int updateStatusForInventoryFile(@Param("id") Long id,
                                        @Param("status") Integer status);
}
