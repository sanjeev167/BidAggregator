package com.pxil.services.sec.impl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.pxil.dtos.sec.AppUserGroupDto;
import com.pxil.entities.sec.AppUserGroup;
import com.pxil.mappers.sec.AppUserGroupMapper;
import com.pxil.repo.sec.AppUserGroupRepository;
import com.pxil.services.sec.AppUserGroupService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation: AppUserGroupServiceImpl
 *
 * Author : Sanjeev Kumar
 * Date   : 2025-12-13
 *
 * Handles CRUD operations for the AppUserGroup entity.
 *
 * Responsibilities:
 * - Assign users to groups and manage user-group mappings
 * - Convert between DTO and entity using AppUserGroupMapper
 * - Audit fields are automatically managed via AuditableEntity
 */

@Service
@Transactional
public class AppUserGroupServiceImpl implements AppUserGroupService {

    private final AppUserGroupRepository repository;
    private final AppUserGroupMapper mapper;

    public AppUserGroupServiceImpl(AppUserGroupRepository repository, AppUserGroupMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public AppUserGroupDto createMapping(AppUserGroupDto dto) {
        AppUserGroup entity = mapper.toEntity(dto);
        entity.setId(UUID.randomUUID());
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public AppUserGroupDto updateMapping(UUID id, AppUserGroupDto dto) {
        AppUserGroup entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mapping not found"));
        entity.setUser(mapper.mapUserById(dto.getUserId()));
        entity.setGroup(mapper.mapGroupById(dto.getGroupId()));
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public AppUserGroupDto getMappingById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new RuntimeException("Mapping not found"));
    }

    @Override
    public List<AppUserGroupDto> getAllMappings() {
        return repository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteMapping(UUID id) {
        repository.deleteById(id);
    }
}
