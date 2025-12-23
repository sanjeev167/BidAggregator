package com.pxil.dtos.sec;

import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

/**
 * AppUserGroupDto
 *
 * Data Transfer Object for the AppUserGroup entity.
 *
 * Purpose:
 * - Encapsulate the association between users and groups.
 * - Facilitate creation and transfer of user-group mappings.
 *
 * Fields:
 * - id: Optional UUID for the mapping (assigned if not provided)
 * - userId: UUID of the AppUser
 * - groupId: UUID of the AppGroup
 *
 * Author: Sanjeev Kumar
 * Date  : 2025-12-13
 */

@Getter
@Setter
public class AppUserGroupDto {

    private UUID id;
    private UUID userId;
    private UUID groupId;
}
