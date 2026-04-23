package org.example.cloudstorage.storage.entity.repository.impl

import org.example.cloudstorage.storage.dto.ResourceRelativePathDto
import org.example.cloudstorage.storage.dto.TrashResourcesDto
import org.example.cloudstorage.storage.dto.NestingResourceLevelDto
import org.example.cloudstorage.storage.dto.ResourceSuccessUploadedDto
import org.example.cloudstorage.storage.dto.StorageResourceType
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

    override fun findLastParent(objectNames: List<String>, personId: Long): NestingResourceLevelDto? {
        val param = MapSqlParameterSource()
            .addValue("objectNames", objectNames.toTypedArray())
            .addValue("personId", personId)

        return jdbcTemplate.query(FIND_LAST_PARENT_SQL, param, mapToNestingResourceLevelDto).firstOrNull()
    }

    override fun updateDeletedTime(uuid: UUID, personId: Long, deleteAt: Instant?): Int {
        val deleteTimestamp = if (deleteAt == null) null else Timestamp.from(deleteAt)

        val param = MapSqlParameterSource()
            .addValue("uuid", uuid)
            .addValue("deleteTime", deleteTimestamp)
            .addValue("personId", personId)

        return jdbcTemplate.update(UPDATE_DELETED_SQL, param)
    }

    override fun findTrash(personId: Long): List<TrashResourcesDto> {
        val param = MapSqlParameterSource()
            .addValue("personId", personId)
        return jdbcTemplate.query(FIND_TRASH_ROOT_SQL, param, mapToTrashResourcesDto)
    }

    override fun findAllResourceWithRelativePath(
        personId: Long,
        parentUuid: UUID,
        prefixPath: String
    ): List<ResourceRelativePathDto> {
        val param = MapSqlParameterSource()
            .addValue("personId", personId)
            .addValue("parentUuid", parentUuid)
            .addValue("prefixPath", prefixPath)

        return jdbcTemplate.query(FIND_ALL_WITH_ROOT_PATH_SQL, param, mapToResourceRelativePathDto)
    }

    override fun searchResource(personId: Long, prefixName: String): List<ResourceSuccessUploadedDto> {
        val param = MapSqlParameterSource()
            .addValue("personId", personId)
            .addValue("prefixName", prefixName)

        return jdbcTemplate.query(SEARCH_BY_PREFIX_NAME_SQL, param, mapToResourceSuccessUploadedDto)
    }

    private val mapToResourceSuccessUploadedDto = RowMapper { rs, _ ->
        ResourceSuccessUploadedDto(
            path = rs.getString("path"),
            name = rs.getString("data_name"),
            size = rs.getLong("size"),
            type = if (rs.getBoolean("is_dir")) StorageResourceType.DIRECTORY else StorageResourceType.FILE
        )
    }

    private val mapToResourceRelativePathDto = RowMapper { rs, _ ->
        ResourceRelativePathDto(
            uuid = rs.getObject("uuid", UUID::class.java),
            fullName = rs.getString("relative_path"),
            isDir = rs.getBoolean("is_dir"),
        )
    }

    private val mapToTrashResourcesDto = RowMapper { rs, _ ->
        TrashResourcesDto(
            uuid = rs.getObject("uuid", UUID::class.java),
            dataName = rs.getString("data_name"),
            deleteAt = rs.getTimestamp("delete_at").toInstant(),
            type = if (rs.getBoolean("is_dir")) StorageResourceType.DIRECTORY else StorageResourceType.FILE,
            size = rs.getLong("size"),
        )
    }

    private val mapToNestingResourceLevelDto = RowMapper { rs, _ ->
        NestingResourceLevelDto(
            uuid = rs.getObject("uuid", UUID::class.java),
            dataName = rs.getString("data_name"),
            nestingLevel = rs.getInt("nesting_level"),
        )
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

        val UPDATE_DELETED_SQL = """
                WITH RECURSIVE descendants AS (
                SELECT uuid FROM storage_objects
                WHERE uuid = :uuid and person_id=:personId
                
                UNION ALL 
                SELECT child.uuid FROM storage_objects child
                JOIN descendants ON child.parent_uuid=descendants.uuid)
                
                UPDATE storage_objects
                SET delete_at = :deleteTime
                WHERE uuid IN (SELECT uuid FROM descendants)                
    """.trimIndent()

        val FIND_TRASH_ROOT_SQL = """
                SELECT child.* FROM storage_objects as child
                LEFT JOIN storage_objects parent on parent.uuid = child.parent_uuid
                WHERE child.person_id = :personId
                AND child.delete_at IS NOT NULL
                AND (
                    child.parent_uuid IS NULL
                    OR
                    parent.delete_at IS NULL
                    );
    """.trimIndent()

        val FIND_ALL_WITH_ROOT_PATH_SQL = """
        WITH RECURSIVE file_tree AS (
            SELECT
                uuid,
                is_dir,
                CAST((:prefixPath || data_name) AS TEXT) AS relative_path
            FROM storage_objects as parent
            WHERE parent_uuid = :parentUuid and person_id = :personId
              AND delete_at IS NULL

            UNION ALL

            SELECT
                child.uuid,
                child.is_dir,
                CAST((relative_path || child.data_name) AS TEXT) AS relative_path
            FROM storage_objects child
                     JOIN file_tree parent_tree ON child.parent_uuid = parent_tree.uuid
            WHERE child.delete_at IS NULL
        )
        SELECT uuid, relative_path, is_dir FROM file_tree;
    """.trimIndent()

        val SEARCH_BY_PREFIX_NAME_SQL = """
            WITH RECURSIVE search_tree AS (SELECT target.data_name,
                                                  target.size,
                                                  target.is_dir,
                                                  target.uuid,
                                                  target.parent_uuid,
                                                  CAST('' AS TEXT) AS relative_path
                                           FROM storage_objects AS target
                                           WHERE person_id = :personId
                                             AND data_name ILIKE (:prefixName || '%')

                                           UNION ALL
                                           SELECT current_step.data_name,
                                                  current_step.size,
                                                  current_step.is_dir,
                                                  current_step.uuid,
                                                  parent.parent_uuid,
                                                  CAST((parent.data_name || relative_path) AS TEXT) AS relative_path
                                           FROM storage_objects AS parent
                                                    JOIN search_tree AS current_step ON parent.uuid = current_step.parent_uuid)
            SELECT search_tree.data_name,
                   search_tree.size,
                   search_tree.is_dir,
                   CASE
                       WHEN search_tree.relative_path = '' THEN '/'
                       ELSE search_tree.relative_path
                       END AS path

            FROM search_tree
            WHERE parent_uuid IS NULL;
        """.trimIndent()

    }
}