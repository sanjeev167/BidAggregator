package com.pxil.services.sec.impl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pxil.dtos.sec.AppGroupDto;
import com.pxil.entities.sec.AppGroup;
import com.pxil.mappers.sec.AppGroupMapper;
import com.pxil.repo.sec.AppGroupRepository;
import com.pxil.services.sec.AppGroupService;

/**
 * Service Implementation: AppGroupServiceImpl
 *
 * Author : Sanjeev Kumar
 * Date   : 2025-12-13
 *
 * Handles CRUD operations for the AppGroup entity.
 *
 * Responsibilities:
 * - Create, update, delete, and retrieve AppGroup records
 * - Convert between DTO and entity using AppGroupMapper
 * - Audit fields are automatically managed via AuditableEntity
 */

@Service
@Transactional
public class AppGroupServiceImpl implements AppGroupService {

	private final AppGroupRepository groupRepository;
	private final AppGroupMapper groupMapper;

	public AppGroupServiceImpl(AppGroupRepository groupRepository, AppGroupMapper groupMapper) {
		this.groupRepository = groupRepository;
		this.groupMapper = groupMapper;
	}

	@Override
	public AppGroupDto createGroup(AppGroupDto groupDto) {
		AppGroup group = groupMapper.toEntity(groupDto);
		group.setId(UUID.randomUUID());
		return groupMapper.toDto(groupRepository.save(group));
	}

	@Override
	public AppGroupDto updateGroup(UUID id, AppGroupDto groupDto) {
		AppGroup group = groupRepository.findById(id).orElseThrow(() -> new RuntimeException("Group not found"));
		group.setGroupName(groupDto.getGroupName());
		return groupMapper.toDto(groupRepository.save(group));
	}

	@Override
	public AppGroupDto getGroupById(UUID id) {
		return groupRepository.findById(id).map(groupMapper::toDto)
				.orElseThrow(() -> new RuntimeException("Group not found"));
	}

	@Override
	public List<AppGroupDto> getAllGroups() {
		return groupRepository.findAll().stream().map(groupMapper::toDto).collect(Collectors.toList());
	}

	@Override
	public void deleteGroup(UUID id) {
		groupRepository.deleteById(id);
	}
}
