package com.pxil.repo.sec;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pxil.entities.sec.AppUserGroup;

/**
 * AppUserGroupRepository
 *
 * Provides CRUD operations for the AppUserGroup entity.
 *
 * Supports:
 *  - Finding mappings by userId and groupId
 *  - Enforcing unique user-to-group assignments
 *
 * Author: Sanjeev Kumar
 * Date  : 2025-12-13
 */

@Repository
public interface AppUserGroupRepository extends JpaRepository<AppUserGroup, UUID> {

    Optional<AppUserGroup> findByUserIdAndGroupId(UUID userId, UUID groupId);

    boolean existsByUserIdAndGroupId(UUID userId, UUID groupId);
}
