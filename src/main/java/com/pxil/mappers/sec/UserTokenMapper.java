package com.pxil.mappers.sec;

import com.pxil.dtos.sec.UserTokenDto;
import com.pxil.entities.sec.AppUser;
import com.pxil.entities.sec.UserToken;

import java.util.UUID;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

/**
 * UserTokenMapper
 *
 * Responsible for mapping between:
 * - UserToken entity
 * - UserTokenDto data transfer object
 *
 * Mapping Notes:
 * 1. AppUser is mapped via UUID reference:
 *    - userId in DTO → user in entity
 *    - user.id in entity → userId in DTO
 * 2. Audit fields (createdAt, updatedAt) are ignored; managed automatically.
 * 3. All other fields are mapped directly.
 *
 * Author: Sanjeev Kumar
 * Date  : 2025-12-13
 */

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface UserTokenMapper {

    // ===============================================================
    // DTO → ENTITY
    // ===============================================================

    /**
     * Converts a UserTokenDto to a UserToken entity.
     *
     * @param dto the DTO to map
     * @return the corresponding UserToken entity
     */
    @Mapping(source = "userId", target = "user", qualifiedByName = "mapUserById")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    UserToken toEntity(UserTokenDto dto);

    // ===============================================================
    // ENTITY → DTO
    // ===============================================================

    /**
     * Converts a UserToken entity to a UserTokenDto.
     *
     * @param entity the entity to map
     * @return the corresponding DTO
     */
    @Mapping(source = "user.id", target = "userId")
    UserTokenDto toDto(UserToken entity);

    // ===============================================================
    // Helper mapper
    // ===============================================================

    /**
     * Maps a UUID to an AppUser reference.
     *
     * @param userId the UUID of the user
     * @return AppUser instance with the given ID or null if input is null
     */
    @Named("mapUserById")
    default AppUser mapUserById(UUID userId) {
        if (userId == null) return null;
        AppUser user = new AppUser();
        user.setId(userId);
        return user;
    }
}
