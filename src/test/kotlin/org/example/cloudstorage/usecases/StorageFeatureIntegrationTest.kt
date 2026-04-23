package org.example.cloudstorage.usecases

import io.minio.ListObjectsArgs
import io.minio.MinioClient
import io.minio.RemoveObjectsArgs
import io.minio.StatObjectArgs
import io.minio.messages.DeleteObject
import org.assertj.core.api.Assertions.assertThat
import org.example.cloudstorage.config.BaseConfigIntegrationTest
import org.example.cloudstorage.persistence.entity.Person
import org.example.cloudstorage.persistence.entity.Role
import org.example.cloudstorage.persistence.entity.repository.PersonRepository
import org.example.cloudstorage.storage.api.FileMetaDataService
import org.example.cloudstorage.storage.api.FileStorageFacade
import org.example.cloudstorage.storage.dto.ResourceMetaDataDto
import org.example.cloudstorage.storage.dto.ResourceUploadDto
import org.example.cloudstorage.storage.dto.StorageResourceType
import org.example.cloudstorage.storage.exceptions.ResourceNotFoundException
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.test.context.support.TestExecutionEvent
import org.springframework.security.test.context.support.WithUserDetails
import org.springframework.test.context.TestConstructor
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultMatchers

@SpringBootTest
@AutoConfigureMockMvc
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class StorageFeatureIntegrationTest(
    val mockMvc: MockMvc,
    val passwordEncoder: PasswordEncoder,
    val personRepository: PersonRepository,
    val fileMetaDataService: FileMetaDataService,
    val facadeStorage: FileStorageFacade,
    val minioClient: MinioClient,
) : BaseConfigIntegrationTest() {

    private val testUserLogin = "horus"
    var personId: Long = 0

    @BeforeEach
    fun setup() {
        val person = Person().apply {
            login = testUserLogin
            name = "луперкаль"
            password = passwordEncoder.encode("1234")
            roles = setOf(Role.USER)
        }
        personId = personRepository.save(person).id!!
    }

    @AfterEach
    fun cleanup() {
        personRepository.deleteAll()
        cleanStore()
    }

    @Test
    @WithUserDetails(value = "horus", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    fun `should upload file`() {
        val curentPersonId = this.personId
        val path = "documents/"
        val fileName = "test-codex.txt"

        val mockFile = MockMultipartFile(
            "file",
            fileName,
            MediaType.TEXT_PLAIN_VALUE,
            "Horus! For the Emperor?".toByteArray(),
        )

        mockMvc.perform(
            MockMvcRequestBuilders
                .multipart("/api/resource")
                .file(mockFile)
                .param("path", path)
        ).andExpect(MockMvcResultMatchers.status().isCreated)

        val metaDataDto = ResourceMetaDataDto(curentPersonId, "$path$fileName")
        val storageInfo = fileMetaDataService.getStorageObjectInfo(metaDataDto)
        val fileUuid = storageInfo.uuid

        assertThat(fileUuid).isNotNull()

        val objectKey = "user-${curentPersonId}-files/$fileUuid"

        val storageFile = minioClient.statObject(
            StatObjectArgs.builder()
                .bucket(bucketName)
                .`object`(objectKey)
                .build()
        )

        assertThat(storageFile.size()).isEqualTo(mockFile.size)
        assertThat(storageInfo.name).isEqualTo(fileName)
    }

    @Test
    @WithUserDetails(value = "horus", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    fun `should create directory`() {
        val currentPersonId = personId
        val dirName = "documents/"

        mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/directory")
                .param("path", dirName)
        ).andExpect(MockMvcResultMatchers.status().isCreated)

        val metaDataDto = ResourceMetaDataDto(currentPersonId, dirName)
        val metaDataInfo = fileMetaDataService.getStorageObjectInfo(metaDataDto)

        assertThat(metaDataInfo.name).isEqualTo(dirName)
    }

    @Test
    @WithUserDetails(value = "horus", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    fun `should conflict when directory exists`() {
        val dirName = "documents/"

        mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/directory")
                .param("path", dirName)
        ).andExpect(MockMvcResultMatchers.status().isCreated)

        mockMvc.perform(
            MockMvcRequestBuilders
                .post("/api/directory")
                .param("path", dirName)
        ).andExpect(MockMvcResultMatchers.status().isConflict)
    }

    @Test
    @WithUserDetails(value = "horus", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    fun `should deleted directory`() {
        val currentPersonId = personId
        val dirName = "documents/"
        fileMetaDataService.createDirectory(dirName, currentPersonId)
        val metaDataDto = ResourceMetaDataDto(currentPersonId, dirName)

        val metaDataInfo = fileMetaDataService.getStorageObjectInfo(metaDataDto)
        assertThat(metaDataInfo.name).isEqualTo(dirName)
        assertThat(metaDataInfo.type).isEqualTo(StorageResourceType.DIRECTORY)

        mockMvc.perform(
            MockMvcRequestBuilders
                .delete("/api/resource")
                .param("path", dirName)
        ).andExpect(MockMvcResultMatchers.status().isNoContent)

        assertThrows<ResourceNotFoundException> {
            fileMetaDataService.getStorageObjectInfo(metaDataDto)
        }
    }

    @Test
    @WithUserDetails(value = "horus", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    fun `should deleted file`() {
        val currentPersonId = personId
        val path = "documents/"
        val fileName = "test-codex.txt"
        val fileContentByte = "hello".toByteArray()

        val dto = ResourceUploadDto(
            currentPersonId,
            path,
            streamProvider = { fileContentByte.inputStream() },
            fileName,
            fileContentByte.size.toLong()
        )

        //when
        facadeStorage.uploadList(listOf(dto))
        val metaDataDto = ResourceMetaDataDto(currentPersonId, "$path$fileName")
        val storageInfo = fileMetaDataService.getStorageObjectInfo(metaDataDto)

        assertThat(storageInfo.name).isEqualTo(fileName)
        assertThat(storageInfo.size).isEqualTo(fileContentByte.size.toLong())

        //then
        mockMvc.perform(
            MockMvcRequestBuilders
                .delete("/api/resource")
                .param("path", "$path$fileName")
        ).andExpect(MockMvcResultMatchers.status().isNoContent)

        assertThrows<ResourceNotFoundException> {
            fileMetaDataService.getStorageObjectInfo(metaDataDto)
        }
    }

    private fun cleanStore() {
        val objectResults = minioClient.listObjects(
            ListObjectsArgs.builder()
                .bucket(bucketName)
                .recursive(true)
                .build()
        )

        val objectsToDelete = objectResults.map { itemResult ->
            DeleteObject(itemResult.get().objectName())
        }

        val deleteErrors = minioClient.removeObjects(
            RemoveObjectsArgs.builder()
                .bucket(bucketName)
                .objects(objectsToDelete)
                .build()
        )

        for (errorResult in deleteErrors) {
            val error = errorResult.get()
            throw RuntimeException("Ошибка очистки MinIO: ${error.objectName()} - ${error.message()}")
        }
    }
}