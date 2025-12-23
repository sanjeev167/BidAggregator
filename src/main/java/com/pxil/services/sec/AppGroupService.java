package com.pxil.services.sec;

import java.util.List;
import java.util.UUID;

import com.pxil.dtos.sec.AppGroupDto;

/**
 * Service: AppGroupService
 *
 * Author : Sanjeev Kumar
 * Date   : 2025-12-13
 *
 * Provides business operations for the AppGroup entity.
 *
 * Responsibilities:
 * - Create, update, and manage groups
 * - Retrieve group details and associated users/roles
 * - Ensure group name uniqueness and integrity
 */

public interface AppGroupService {

    AppGroupDto createGroup(AppGroupDto groupDto);

    AppGroupDto updateGroup(UUID id, AppGroupDto groupDto);

    AppGroupDto getGroupById(UUID id);

    List<AppGroupDto> getAllGroups();

    void deleteGroup(UUID id);
}
