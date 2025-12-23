package com.pxil.services.sec;

import java.util.List;
import java.util.UUID;

import com.pxil.dtos.sec.AppRoleDto;

/**
 * Service: AppRoleService
 *
 * Author : Sanjeev Kumar
 * Date   : 2025-12-13
 *
 * Provides business operations for the AppRole entity.
 *
 * Responsibilities:
 * - Create, update, and manage roles
 * - Retrieve role details
 * - Ensure role name uniqueness and integrity
 */

public interface AppRoleService {

    AppRoleDto createRole(AppRoleDto roleDto);

    AppRoleDto updateRole(UUID id, AppRoleDto roleDto);

    AppRoleDto getRoleById(UUID id);

    List<AppRoleDto> getAllRoles();

    void deleteRole(UUID id);
}
