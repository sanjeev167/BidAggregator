package com.pxil.services.sec;

import java.util.List;
import java.util.UUID;

import com.pxil.dtos.sec.AppGroupRoleDto;

/**
 * Service: AppGroupRoleService
 *
 * Author : Sanjeev Kumar
 * Date   : 2025-12-13
 *
 * Provides business operations for the AppGroupRole entity.
 *
 * Responsibilities:
 * - Assign roles to groups
 * - Retrieve group-role mappings
 * - Ensure uniqueness and consistency of role assignments
 */

public interface AppGroupRoleService {

    AppGroupRoleDto createMapping(AppGroupRoleDto dto);

    AppGroupRoleDto updateMapping(UUID id, AppGroupRoleDto dto);

    AppGroupRoleDto getMappingById(UUID id);

    List<AppGroupRoleDto> getAllMappings();

    void deleteMapping(UUID id);
}
