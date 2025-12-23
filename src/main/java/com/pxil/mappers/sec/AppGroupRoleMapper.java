package com.pxil.mappers.sec;

import com.pxil.dtos.sec.AppGroupRoleDto;
import com.pxil.entities.sec.AppGroup;
import com.pxil.entities.sec.AppGroupRole;
import com.pxil.entities.sec.AppRole;

import java.util.UUID;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

/**
 * AppGroupRoleMapper
 *
 * Responsible for mapping between:
 * - AppGroupRole entity
 * - AppGroupRoleDto data transfer object
 *
 * Mapping Strategy:
 * 1. Audit fields (createdBy, createdAt, updatedBy, updatedAt) are ignored.
 * 2. Active flag (activeC) is ignored; it is handled by the entity/service logic.
 * 3. Relationships (AppGroup, AppRole) are mapped via their UUID IDs to avoid
 *    fetching full entities unnecessarily.
 *
 * MapStruct Configuration:
 * - Spring component model
 * - Unmapped target policy: ERROR (compilation fails if any field is not mapped)
 *
 * Author: Sanjeev Kumar
 * Date  : 2025-12-13
 */

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface AppGroupRoleMapper {

    // ===============================================================
    // DTO → ENTITY
    // ===============================================================

    /**
     * Maps AppGroupRoleDto to AppGroupRole entity.
     *
     * Notes:
     * - Associations (group, role) are created using only their UUIDs via helper methods.
     * - Audit and activeC fields are ignored and managed elsewhere.
     *
     * @param dto the DTO to map
     * @return the corresponding AppGroupRole entity
     */
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "activeC", ignore = true)
    @Mapping(source = "groupId", target = "group", qualifiedByName = "mapGroupById")
    @Mapping(source = "roleId", target = "role", qualifiedByName = "mapRoleById")
    AppGroupRole toEntity(AppGroupRoleDto dto);

    // ===============================================================
    // ENTITY → DTO
    // ===============================================================

    /**
     * Maps AppGroupRole entity to AppGroupRoleDto.
     *
     * Associations are mapped using only their IDs.
     *
     * @param entity the entity to map
     * @return the corresponding DTO
     */
    @Mapping(source = "group.id", target = "groupId")
    @Mapping(source = "role.id", target = "roleId")
    AppGroupRoleDto toDto(AppGroupRole entity);

    // ===============================================================
    // 🔹 ID-BASED ASSOCIATION HELPERS
    // ===============================================================

    /**
     * Converts a UUID into an AppGroup entity with only the ID set.
     *
     * @param groupId UUID of the AppGroup
     * @return AppGroup entity with ID set, or null if groupId is null
     */
    @Named("mapGroupById")
    default AppGroup mapGroupById(UUID groupId) {
        if (groupId == null) return null;
        AppGroup group = new AppGroup();
        group.setId(groupId);
        return group;
    }

    /**
     * Converts a UUID into an AppRole entity with only the ID set.
     *
     * @param roleId UUID of the AppRole
     * @return AppRole entity with ID set, or null if roleId is null
     */
    @Named("mapRoleById")
    default AppRole mapRoleById(UUID roleId) {
        if (roleId == null) return null;
        AppRole role = new AppRole();
        role.setId(roleId);
        return role;
    }
}
