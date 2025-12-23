package com.pxil.services.sec;

import java.util.List;
import java.util.UUID;

import com.pxil.dtos.sec.AppUserDto;

/**
 * Service: AppUserService
 *
 * Author : Sanjeev Kumar
 * Date   : 2025-12-13
 *
 * Provides business operations for the AppUser entity.
 *
 * Responsibilities:
 * - Create, update, and manage users
 * - Handle user-specific queries and lookups
 * - Enforce business rules related to users
 */

public interface AppUserService {

	AppUserDto createUser(AppUserDto userDto);

	AppUserDto updateUser(UUID id, AppUserDto userDto);

	AppUserDto getUserById(UUID id);

	List<AppUserDto> getAllUsers();

	void deleteUser(UUID id);

}
