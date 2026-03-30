package org.example.cloudstorage.storage.entity.repository.impl

import org.example.cloudstorage.storage.dto.NestingLevelDto
import org.example.cloudstorage.storage.entity.repository.StoragePathRepository
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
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


    companion object {
        const val FIND_LAST_PARENT_SQL = """
                WITH RECURSIVE storage_objects_name AS (select * from unnest(:objectNames) with ordinality as tp(step_name, step_index)),
                    found_deep_nesting_objected AS
                   (
                       select first_parent.step_index, stor.parent_uuid,stor.uuid, stor.data_name from storage_objects_name as first_parent
                                join storage_objects as stor on first_parent.step_name=stor.data_name
                                where step_index=1 and parent_uuid is null and stor.person_id = :personId and stor.delete_at is null

                        union all

                        select tp.step_index, stor_child.parent_uuid, stor_child.uuid, stor_child.data_name from found_deep_nesting_objected as parent_step
                                 join storage_objects_name as tp on tp.step_index = parent_step.step_index + 1
                                 join storage_objects as stor_child on stor_child.parent_uuid=parent_step.uuid and stor_child.data_name=tp.step_name
                                 where stor_child.delete_at is null

                   )
                select uuid, data_name, CAST(step_index as INTEGER) as nesting_level from found_deep_nesting_objected
                ORDER BY step_index DESC
                limit 1;
    """
    }
}