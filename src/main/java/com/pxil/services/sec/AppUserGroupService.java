package com.pxil.services.sec;

import java.util.List;
import java.util.UUID;

import com.pxil.dtos.sec.AppUserGroupDto;

/**
 * Service: AppUserGroupService
 *
 * Author : Sanjeev Kumar
 * Date   : 2025-12-13
 *
 * Provides business operations for the AppUserGroup entity.
 *
 * Responsibilities:
 * - Assign users to groups
 * - Retrieve user-to-group mappings
 * - Ensure unique user-group assignments
 */

public interface AppUserGroupService {

    AppUserGroupDto createMapping(AppUserGroupDto dto);

    AppUserGroupDto updateMapping(UUID id, AppUserGroupDto dto);

    AppUserGroupDto getMappingById(UUID id);

    List<AppUserGroupDto> getAllMappings();

    void deleteMapping(UUID id);
}
