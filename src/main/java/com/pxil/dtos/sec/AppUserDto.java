package com.pxil.dtos.sec;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

/**
 * AppUserDto
 *
 * Data Transfer Object for the AppUser entity.
 *
 * Purpose: - Encapsulate user data for service and controller layers. -
 * Facilitate creation, update, and transfer of user information.
 *
 * Fields: - id: Optional UUID for new user creation (assigned by service if not
 * provided) - username: User login - password: Plain-text password (hashed
 * before persistence) - displayName: Full name for display purposes - email:
 * User email address - contactPhone: User phone number - enabled: Boolean flag
 * indicating if the user is active
 *
 * Author: Sanjeev Kumar Date : 2025-12-13
 */
@Getter
@Setter
public class AppUserDto {

	private UUID id;
	private String username;
	private String password;
	private String displayName;
	private String email;
	private String contactPhone;
	private boolean enabled = true;
}
