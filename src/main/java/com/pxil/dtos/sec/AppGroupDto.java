package com.pxil.dtos.sec;

import java.util.Set;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

/**
 * AppGroupDto
 *
 * Data Transfer Object for the AppGroup entity.
 *
 * Responsibilities: - Transfer AppGroup data between client and service layers.
 * - Encapsulate group properties in a safe, serializable format.
 *
 * Fields: - id: Optional; used for existing groups or assigned during creation.
 * - groupName: Name of the application group.
 *
 * Author: Sanjeev Kumar Date : 2025-12-13
 */

@Getter
@Setter
public class AppGroupDto {
	private UUID id;
	private String groupName;
	private Set<String> roleNames; // read-only
}
