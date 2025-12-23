package com.pxil.mappers.sec;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.pxil.dtos.sec.AppGroupDto;
import com.pxil.entities.sec.AppGroup;

/**
 * AppGroupMapper
 *
 * Responsible for mapping between:
 * - AppGroup entity
 * - AppGroupDto data transfer object
 *
 * This mapper uses MapStruct to automatically generate implementations for
 * converting between entity and DTO. Audit fields, relationships, and derived
 * fields are handled carefully.
 *
 * Configuration:
 * - Spring component model
 * - Unmapped target policy: ERROR (fails compilation if mappings are missing)
 *
 * Author: Sanjeev Kumar
 * Date  : 2025-12-14
 */

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AppGroupMapper {

	// ===============================================================
	// DTO → ENTITY
	// ===============================================================

	/**
	 * Converts an AppGroupDto into an AppGroup entity.
	 * <p>
	 * Notes: - Audit fields (createdBy, createdAt, updatedBy, updatedAt) are
	 * ignored; these are managed by the entity lifecycle. - Active flag (activeC)
	 * is ignored and defaults to 'Y' in the entity. - Relationships (userGroups,
	 * groupRoles) are ignored; they are managed separately via service logic. -
	 * Derived fields (roleNames) are ignored because they are computed in the
	 * entity.
	 *
	 * @param dto the AppGroupDto to convert
	 * @return the mapped AppGroup entity
	 */
	@Mapping(target = "createdBy", ignore = true)
	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedBy", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	@Mapping(target = "activeC", ignore = true)
	@Mapping(target = "groupRoles", ignore = true)
	@Mapping(target = "userGroups", ignore = true)

	AppGroup toEntity(AppGroupDto dto);

	// ===============================================================
	// ENTITY → DTO
	// ===============================================================

	/**
	 * Converts an AppGroup entity into an AppGroupDto.
	 * <p>
	 * Notes: - Derived field roleNames is ignored here because it is computed in
	 * the entity and can be set manually if needed.
	 *
	 * @param entity the AppGroup entity to convert
	 * @return the mapped AppGroupDto
	 */
	@Mapping(target = "roleNames", ignore = true)
	AppGroupDto toDto(AppGroup entity);
}
