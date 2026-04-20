package org.example.cloudstorage.storage.entity.repository

import org.example.cloudstorage.storage.entity.StorageObject
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface StorageRepository : JpaRepository<StorageObject, UUID>, StoragePathRepository {

    @Query(
        """
        SELECT * FROM storage_objects
        WHERE person_id=:personId
         AND parent_uuid is not distinct from :parentId
         AND (:isDeleted = (delete_at IS NOT NULL))
    """, nativeQuery = true
    )
    fun findAllChildren(
        @Param("parentId") parentId: UUID?,
        @Param("personId") personId: Long,
        @Param("isDeleted") isDeleted: Boolean
    ): List<StorageObject>

    @Modifying
    @Query("DELETE FROM StorageObject s WHERE s.uuid = :uuid")
    fun deleteByUuidHard(@Param("uuid") uuid: UUID)

    @Query(
        """
        SELECT uuid FROM storage_objects
        WHERE is_dir = false
    """, nativeQuery = true
    )
    fun findAllUuidFiles(
    ): Set<UUID>
}