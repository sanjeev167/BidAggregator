package com.pxil.dtos.sec;

import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

/**
 * AppRoleDto
 *
 * Data Transfer Object for the AppRole entity.
 *
 * Responsibilities:
 * - Encapsulate role information for transfer between layers.
 * - Support creation and update of roles in a DTO-driven manner.
 *
 * Fields:
 * - id: Optional UUID for new role creation (assigned by service if not provided)
 * - roleName: Name of the role
 *
 * Author: Sanjeev Kumar
 * Date  : 2025-12-13
 */

@Getter
@Setter
public class AppRoleDto {

    private UUID id;
    private String roleName;
}
