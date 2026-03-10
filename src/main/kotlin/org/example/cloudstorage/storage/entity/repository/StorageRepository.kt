package org.example.cloudstorage.storage.entity.repository

import org.example.cloudstorage.storage.entity.StorageObject
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface StorageRepository: JpaRepository<StorageObject, UUID>, StoragePathRepository {
}