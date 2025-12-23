package com.pxil.services.sec.impl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pxil.dtos.sec.AppRoleDto;
import com.pxil.entities.sec.AppRole;
import com.pxil.mappers.sec.AppRoleMapper;
import com.pxil.repo.sec.AppRoleRepository;
import com.pxil.services.sec.AppRoleService;

/**
 * Service Implementation: AppRoleServiceImpl
 *
 * Author : Sanjeev Kumar
 * Date   : 2025-12-13
 *
 * Handles CRUD operations for the AppRole entity.
 *
 * Responsibilities:
 * - Create, update, delete, and retrieve AppRole records
 * - Convert between DTO and entity using AppRoleMapper
 * - Audit fields are automatically managed via AuditableEntity
 */

@Service
@Transactional
public class AppRoleServiceImpl implements AppRoleService {

	private final AppRoleRepository roleRepository;
	private final AppRoleMapper roleMapper;

	public AppRoleServiceImpl(AppRoleRepository roleRepository, AppRoleMapper roleMapper) {
		this.roleRepository = roleRepository;
		this.roleMapper = roleMapper;
	}

	@Override
	public AppRoleDto createRole(AppRoleDto roleDto) {
		AppRole role = roleMapper.toEntity(roleDto);
		role.setId(UUID.randomUUID());
		return roleMapper.toDto(roleRepository.save(role));
	}

	@Override
	public AppRoleDto updateRole(UUID id, AppRoleDto roleDto) {
		AppRole role = roleRepository.findById(id).orElseThrow(() -> new RuntimeException("Role not found"));
		role.setRoleName(roleDto.getRoleName());
		return roleMapper.toDto(roleRepository.save(role));
	}

	@Override
	public AppRoleDto getRoleById(UUID id) {
		return roleRepository.findById(id).map(roleMapper::toDto)
				.orElseThrow(() -> new RuntimeException("Role not found"));
	}

	@Override
	public List<AppRoleDto> getAllRoles() {
		return roleRepository.findAll().stream().map(roleMapper::toDto).collect(Collectors.toList());
	}

	@Override
	public void deleteRole(UUID id) {
		roleRepository.deleteById(id);
	}
}
