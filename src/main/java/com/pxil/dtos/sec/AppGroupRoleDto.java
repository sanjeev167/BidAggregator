package com.pxil.dtos.sec;

import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

/**
 * AppGroupRoleDto
 *
 * Data Transfer Object for the AppGroupRole entity.
 *
 * Responsibilities:
 * - Encapsulate the relationship between AppGroup and AppRole.
 * - Facilitate assignment of roles to groups in a safe, DTO-driven manner.
 *
 * Fields:
 * - id: Optional UUID of the mapping (assigned by service if not provided)
 * - groupId: UUID of the associated AppGroup
 * - roleId: UUID of the associated AppRole
 *
 * Author: Sanjeev Kumar
 * Date  : 2025-12-13
 */

@Getter
@Setter
public class AppGroupRoleDto {

    private UUID id;
    private UUID groupId;
    private UUID roleId;
}
