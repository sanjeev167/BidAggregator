package com.pxil.services.sec.impl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pxil.dtos.sec.AppUserDto;
import com.pxil.entities.sec.AppUser;
import com.pxil.mappers.sec.AppUserMapper;
import com.pxil.repo.sec.AppUserRepository;
import com.pxil.services.sec.AppUserService;

/**
 * Service Implementation: AppUserServiceImpl
 *
 * Author : Sanjeev Kumar
 * Date   : 2025-12-13
 *
 * Handles CRUD operations for AppUser entity.
 *
 * Responsibilities:
 * - Convert between AppUserDto and AppUser entity using AppUserMapper
 * - Hash passwords before saving to the database
 * - Manage user details including creation, update, and deletion
 * - Audit fields are automatically handled via AuditableEntity
 */

@Service
@Transactional
public class AppUserServiceImpl implements AppUserService {

	private final AppUserRepository userRepository;
	private final AppUserMapper userMapper;
	private final PasswordEncoder passwordEncoder;

	public AppUserServiceImpl(AppUserRepository userRepository, AppUserMapper userMapper,
			PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.userMapper = userMapper;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public AppUserDto createUser(AppUserDto userDto) {
		AppUser user = userMapper.toEntity(userDto);
		// Hash the password

		user.setId(UUID.randomUUID());
		user.setPasswordHash(passwordEncoder.encode(userDto.getPassword()));
		return userMapper.toDto(userRepository.save(user));
	}

	@Override
	public AppUserDto updateUser(UUID id, AppUserDto userDto) {
		AppUser user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
		user.setUsername(userDto.getUsername());
		user.setDisplayName(userDto.getDisplayName());
		user.setEmail(userDto.getEmail());
		user.setContactPhone(userDto.getContactPhone());
		user.setEnabled(userDto.isEnabled());
		if (userDto.getPassword() != null && !userDto.getPassword().isEmpty()) {
			user.setPasswordHash(passwordEncoder.encode(userDto.getPassword()));
		}
		return userMapper.toDto(userRepository.save(user));
	}

	@Override
	public AppUserDto getUserById(UUID id) {
		return userRepository.findById(id).map(userMapper::toDto)
				.orElseThrow(() -> new RuntimeException("User not found"));
	}

	@Override
	public List<AppUserDto> getAllUsers() {
		return userRepository.findAll().stream().map(userMapper::toDto).collect(Collectors.toList());
	}

	@Override
	public void deleteUser(UUID id) {
		userRepository.deleteById(id);
	}

}
