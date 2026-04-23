package org.example.cloudstorage.storage.dto

import org.springframework.http.MediaType
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody

data class DownloadResourceDto(
    val streamBody: StreamingResponseBody,
    val name: String,
    val mediaType: MediaType
)
