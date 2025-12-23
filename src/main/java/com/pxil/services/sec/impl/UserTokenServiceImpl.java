package com.pxil.services.sec.impl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.pxil.dtos.sec.UserTokenDto;
import com.pxil.entities.sec.UserToken;
import com.pxil.mappers.sec.UserTokenMapper;
import com.pxil.repo.sec.UserTokenRepository;
import com.pxil.services.sec.UserTokenService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation: UserTokenServiceImpl
 *
 * Author : Sanjeev Kumar
 * Date   : 2025-12-13
 *
 * Handles CRUD operations for UserToken entity.
 *
 * Responsibilities:
 * - Convert between UserTokenDto and UserToken entity using UserTokenMapper
 * - Create, update, revoke, and delete tokens
 * - Retrieve tokens by user or by refresh token
 * - Audit fields and timestamps are automatically managed by entity callbacks
 */

@Service
@Transactional
public class UserTokenServiceImpl implements UserTokenService {

    private final UserTokenRepository repository;
    private final UserTokenMapper mapper;

    public UserTokenServiceImpl(UserTokenRepository repository, UserTokenMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public UserTokenDto createToken(UserTokenDto dto) {
        UserToken entity = mapper.toEntity(dto);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public UserTokenDto updateToken(UUID id, UserTokenDto dto) {
        UserToken entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Token not found"));
        entity.setUser(mapper.mapUserById(dto.getUserId()));
        entity.setAccessToken(dto.getAccessToken());
        entity.setRefreshToken(dto.getRefreshToken());
        entity.setIssuedAt(dto.getIssuedAt());
        entity.setExpiresAt(dto.getExpiresAt());
        entity.setRevoked(dto.isRevoked());
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public UserTokenDto getTokenById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new RuntimeException("Token not found"));
    }

    @Override
    public List<UserTokenDto> getTokensByUserId(UUID userId) {
        return repository.findByUserId(userId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public UserTokenDto getTokenByRefreshToken(String refreshToken) {
        return repository.findByRefreshToken(refreshToken)
                .map(mapper::toDto)
                .orElseThrow(() -> new RuntimeException("Token not found"));
    }

    @Override
    public void deleteToken(UUID id) {
        repository.deleteById(id);
    }

    @Override
    public void revokeToken(UUID id) {
        UserToken token = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Token not found"));
        token.setRevoked(true);
        repository.save(token);
    }
}
