package com.pxil.mappers.sec;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.pxil.dtos.sec.AppUserDto;
import com.pxil.entities.sec.AppUser;

/**
 * AppUserMapper
 *
 * Responsible for mapping between:
 * - AppUser entity
 * - AppUserDto data transfer object
 *
 * Mapping Notes:
 * 1. Audit fields (createdBy, createdAt, updatedBy, updatedAt) are ignored because they are automatically managed by the persistence layer.
 * 2. Active flag (activeC) is ignored; soft deletion handled elsewhere.
 * 3. Associations (userGroups) and derived permissions are ignored during mapping.
 * 4. Passwords:
 *    - `passwordHash` in entity is ignored during DTO → Entity mapping (handled in service layer for hashing)
 *    - `password` in DTO is ignored during Entity → DTO mapping.
 * 5. MapStruct configuration enforces explicit mapping for all non-ignored fields.
 *
 * Author: Sanjeev Kumar
 * Date  : 2025-12-13
 */

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AppUserMapper {

	// ===============================================================
	// DTO → ENTITY
	// ===============================================================

	/**
	 * Converts an AppUserDto to an AppUser entity.
	 *
	 * @param dto the DTO to map
	 * @return the corresponding AppUser entity
	 */
	@Mapping(target = "passwordHash", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "createdBy", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	@Mapping(target = "updatedBy", ignore = true)
	@Mapping(target = "activeC", ignore = true)
	@Mapping(target = "userGroups", ignore = true)
	@Mapping(target = "userTokens", ignore = true)
	AppUser toEntity(AppUserDto dto);

	// ===============================================================
	// ENTITY → DTO
	// ===============================================================

	/**
	 * Converts an AppUser entity to an AppUserDto.
	 *
	 * @param entity the entity to map
	 * @return the corresponding DTO
	 */
	@Mapping(target = "password", ignore = true)
	AppUserDto toDto(AppUser entity);
}
