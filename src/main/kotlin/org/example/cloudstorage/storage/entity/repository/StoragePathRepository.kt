package org.example.cloudstorage.storage.entity.repository

import org.example.cloudstorage.storage.dto.NestingLevelDto

interface StoragePathRepository {
    fun findLastParent(objectNames: List<String>, personId: Long): NestingLevelDto?
}