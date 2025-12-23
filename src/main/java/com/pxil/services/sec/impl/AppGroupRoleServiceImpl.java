package com.pxil.services.sec.impl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pxil.dtos.sec.AppGroupRoleDto;
import com.pxil.entities.sec.AppGroupRole;
import com.pxil.mappers.sec.AppGroupRoleMapper;
import com.pxil.repo.sec.AppGroupRoleRepository;
import com.pxil.services.sec.AppGroupRoleService;

/**
 * Service Implementation: AppGroupRoleServiceImpl
 *
 * Author : Sanjeev Kumar
 * Date   : 2025-12-13
 *
 * Handles CRUD operations for the AppGroupRole entity.
 *
 * Responsibilities:
 * - Assign roles to groups
 * - Retrieve group-role mappings
 * - Convert between DTO and entity using AppGroupRoleMapper
 * - Audit fields are automatically managed via AuditableEntity
 */

@Service
@Transactional
public class AppGroupRoleServiceImpl implements AppGroupRoleService {

	private final AppGroupRoleRepository repository;
	private final AppGroupRoleMapper mapper;

	public AppGroupRoleServiceImpl(AppGroupRoleRepository repository, AppGroupRoleMapper mapper) {
		this.repository = repository;
		this.mapper = mapper;
	}

	@Override
	public AppGroupRoleDto createMapping(AppGroupRoleDto dto) {
		AppGroupRole entity = mapper.toEntity(dto);
		entity.setId(UUID.randomUUID());
		return mapper.toDto(repository.save(entity));
	}

	@Override
	public AppGroupRoleDto updateMapping(UUID id, AppGroupRoleDto dto) {
		AppGroupRole entity = repository.findById(id).orElseThrow(() -> new RuntimeException("Mapping not found"));
		entity.setGroup(mapper.mapGroupById(dto.getGroupId()));
		entity.setRole(mapper.mapRoleById(dto.getRoleId()));
		return mapper.toDto(repository.save(entity));
	}

	@Override
	public AppGroupRoleDto getMappingById(UUID id) {
		return repository.findById(id).map(mapper::toDto).orElseThrow(() -> new RuntimeException("Mapping not found"));
	}

	@Override
	public List<AppGroupRoleDto> getAllMappings() {
		return repository.findAll().stream().map(mapper::toDto).collect(Collectors.toList());
	}

	@Override
	public void deleteMapping(UUID id) {
		repository.deleteById(id);
	}
}
