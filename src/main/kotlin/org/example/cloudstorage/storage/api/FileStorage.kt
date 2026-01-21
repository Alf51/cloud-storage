package org.example.cloudstorage.storage.api

import org.springframework.stereotype.Service

@Service
interface FileStorage {
    fun createFile()
}