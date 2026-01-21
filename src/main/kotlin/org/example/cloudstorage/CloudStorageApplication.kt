package org.example.cloudstorage

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class CloudStorageApplication

fun main(args: Array<String>) {
    runApplication<CloudStorageApplication>(*args)
}
