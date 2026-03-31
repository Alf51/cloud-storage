package org.example.cloudstorage.storage.entity

import jakarta.persistence.*
import org.example.cloudstorage.persistence.entity.Person
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "storage_objects")
class StorageObject(

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "person_id")
    var person: Person,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_uuid")
    var parent: StorageObject? = null,

    @Column(name = "data_name")
    var dataName: String,

    @Column(name = "size")
    var size: Long? = 0,

    @Column(name = "is_dir")
    var isDir: Boolean,

    @Column(name = "content_type")
    var contentType: String? = null,

    @Column(name = "delete_at")
    var deleteAt: Instant? = null,
) {

    @Id
    @Column(name = "uuid")
    var uuid: UUID = UUID.randomUUID()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is StorageObject) return false
        return uuid == other.uuid
    }

    override fun hashCode(): Int = uuid.hashCode()
}