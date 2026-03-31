package org.example.cloudstorage.storage.entity.repository

import org.example.cloudstorage.storage.entity.StorageObject
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface StorageRepository: JpaRepository<StorageObject, UUID>, StoragePathRepository {

    @Query("""
        SELECT * FROM storage_objects
        where person_id=:personId and parent_uuid is not distinct from :parentId and delete_at is null 
    """, nativeQuery = true)
    fun findAllChildren(@Param("parentId") parentId: UUID?, @Param("personId") personId: Long): List<StorageObject>
}