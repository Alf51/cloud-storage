package org.example.cloudstorage.storage.entity.repository.impl

import org.example.cloudstorage.storage.dto.NestingLevelDto
import org.example.cloudstorage.storage.entity.repository.StoragePathRepository
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.Timestamp
import java.time.Instant
import java.util.UUID

@Repository
class StoragePathRepositoryImpl(
    private val jdbcTemplate: NamedParameterJdbcTemplate
) : StoragePathRepository {

    override fun findLastParent(objectNames: List<String>, personId: Long): NestingLevelDto? {
        val param = MapSqlParameterSource()
            .addValue("objectNames", objectNames.toTypedArray())
            .addValue("personId", personId)

        return jdbcTemplate.query(FIND_LAST_PARENT_SQL, param, mapToNestingLevelDto).firstOrNull()
    }

    private val mapToNestingLevelDto = RowMapper { rs, _ ->
        NestingLevelDto(
            uuid = rs.getObject("uuid", UUID::class.java),
            dataName = rs.getString("data_name"),
            nestingLevel = rs.getInt("nesting_level"),
        )
    }

    override fun markAsDeleted(uuid: UUID, deleteAt: Instant): Int {
        val param = MapSqlParameterSource()
            .addValue("uuid", uuid)
            .addValue("deleteTime", Timestamp.from(deleteAt))

        return jdbcTemplate.update(MARK_DELETED_SQL, param)
    }

    companion object {
        val FIND_LAST_PARENT_SQL = """
                WITH RECURSIVE storage_objects_name AS (SELECT * FROM unnest(:objectNames) WITH ORDINALITY AS tp(step_name, step_index)),
                    found_deep_nesting_objected as
                   (
                       SELECT first_parent.step_index, stor.parent_uuid,stor.uuid, stor.data_name FROM storage_objects_name AS first_parent
                                JOIN storage_objects AS stor ON first_parent.step_name=stor.data_name
                                WHERE step_index=1 and parent_uuid IS NULL AND stor.person_id = :personId and stor.delete_at IS NULL

                        UNION ALL

                        SELECT tp.step_index, stor_child.parent_uuid, stor_child.uuid, stor_child.data_name FROM found_deep_nesting_objected AS parent_step
                                 JOIN storage_objects_name AS tp ON tp.step_index = parent_step.step_index + 1
                                 JOIN storage_objects AS stor_child ON stor_child.parent_uuid=parent_step.uuid AND stor_child.data_name=tp.step_name
                                 WHERE stor_child.delete_at IS NULL

                   )
                SELECT uuid, data_name, CAST(step_index AS INTEGER) AS nesting_level FROM found_deep_nesting_objected
                ORDER BY step_index DESC
                LIMIT 1;
    """.trimIndent()

        val MARK_DELETED_SQL = """
                WITH RECURSIVE descendants AS (
                SELECT uuid FROM storage_objects
                WHERE uuid = :uuid
                
                UNION ALL 
                SELECT child.uuid FROM storage_objects child
                JOIN descendants ON child.parent_uuid=descendants.uuid)
                
                UPDATE storage_objects
                SET delete_at = :deleteTime
                WHERE uuid IN (SELECT uuid FROM descendants)                
    """.trimIndent()
    }
}