package com.pxil.mappers.sec;

import com.pxil.dtos.sec.AppUserGroupDto;
import com.pxil.entities.sec.AppGroup;
import com.pxil.entities.sec.AppUser;
import com.pxil.entities.sec.AppUserGroup;

import java.util.UUID;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

/**
 * AppUserGroupMapper
 *
 * Responsible for mapping between:
 * - AppUserGroup entity
 * - AppUserGroupDto data transfer object
 *
 * Mapping Notes:
 * 1. Audit fields (createdBy, createdAt, updatedBy, updatedAt) are ignored
 *    since they are managed by the persistence layer.
 * 2. Active flag (activeC) is ignored and handled in service/entity logic.
 * 3. Associations (user, group) are mapped using only their IDs for DTO conversion.
 * 4. Unique constraint on (userId, groupId) should be enforced at DB/service level.
 *
 * MapStruct Configuration:
 * - Spring component model
 * - Unmapped target policy: ERROR (forces explicit mapping of all fields)
 *
 * Author: Sanjeev Kumar
 * Date  : 2025-12-13
 */

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface AppUserGroupMapper {

    // ===============================================================
    // DTO → ENTITY
    // ===============================================================

    /**
     * Converts an AppUserGroupDto to an AppUserGroup entity.
     *
     * @param dto the DTO to map
     * @return the corresponding AppUserGroup entity
     */
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "activeC", ignore = true)
    @Mapping(source = "userId", target = "user", qualifiedByName = "mapUserById")
    @Mapping(source = "groupId", target = "group", qualifiedByName = "mapGroupById")
    AppUserGroup toEntity(AppUserGroupDto dto);

    // ===============================================================
    // ENTITY → DTO
    // ===============================================================

    /**
     * Converts an AppUserGroup entity to an AppUserGroupDto.
     *
     * @param entity the entity to map
     * @return the corresponding DTO
     */
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "group.id", target = "groupId")
    AppUserGroupDto toDto(AppUserGroup entity);

    // ===============================================================
    // 🔹 ID-based association helpers
    // ===============================================================

    /**
     * Creates an AppUser instance with only ID set.
     *
     * @param userId the user ID
     * @return AppUser entity with ID
     */
    @Named("mapUserById")
    default AppUser mapUserById(UUID userId) {
        if (userId == null) return null;
        AppUser user = new AppUser();
        user.setId(userId);
        return user;
    }

    /**
     * Creates an AppGroup instance with only ID set.
     *
     * @param groupId the group ID
     * @return AppGroup entity with ID
     */
    @Named("mapGroupById")
    default AppGroup mapGroupById(UUID groupId) {
        if (groupId == null) return null;
        AppGroup group = new AppGroup();
        group.setId(groupId);
        return group;
    }
}
