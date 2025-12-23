package com.pxil.mappers.sec;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.pxil.dtos.sec.AppRoleDto;
import com.pxil.entities.sec.AppRole;

/**
 * AppRoleMapper
 *
 * Responsible for converting between:
 * - AppRole entity
 * - AppRoleDto data transfer object
 *
 * Mapping Notes:
 * 1. Audit fields (createdBy, createdAt, updatedBy, updatedAt) are ignored as they
 *    are managed by the persistence layer.
 * 2. Active flag (activeC) is ignored and handled in service/entity logic.
 * 3. Relationships (groupRoles) are ignored because they are managed via
 *    AppGroupRole mappings.
 *
 * MapStruct Configuration:
 * - Spring component model
 * - Unmapped target policy: ERROR (forces explicit mapping of all fields)
 *
 * Author: Sanjeev Kumar
 * Date  : 2025-12-13
 */

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AppRoleMapper {

	// ===============================================================
	// DTO → ENTITY
	// ===============================================================

	/**
	 * Converts an AppRoleDto to an AppRole entity.
	 *
	 * Audit fields and relationships are ignored.
	 *
	 * @param dto the DTO to map
	 * @return the corresponding AppRole entity
	 */
	@Mapping(target = "createdBy", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedBy", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	@Mapping(target = "activeC", ignore = true)

	AppRole toEntity(AppRoleDto dto);

	// ===============================================================
	// ENTITY → DTO
	// ===============================================================

	/**
	 * Converts an AppRole entity to an AppRoleDto.
	 *
	 * Relationships and audit fields are excluded from the DTO.
	 *
	 * @param entity the AppRole entity
	 * @return the corresponding AppRoleDto
	 */
	AppRoleDto toDto(AppRole entity);
}
