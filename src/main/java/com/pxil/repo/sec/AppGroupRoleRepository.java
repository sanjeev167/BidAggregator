package com.pxil.repo.sec;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pxil.entities.sec.AppGroupRole;

/**
 * AppGroupRoleRepository
 *
 * Provides CRUD operations for the AppGroupRole entity.
 * Supports:
 *   - Finding mappings by groupId and roleId
 *   - Ensuring unique role assignments for each group
 *
 * Author: Sanjeev Kumar
 * Date  : 2025-12-13
 */

@Repository
public interface AppGroupRoleRepository extends JpaRepository<AppGroupRole, UUID> {

    Optional<AppGroupRole> findByGroupIdAndRoleId(UUID groupId, UUID roleId);

    boolean existsByGroupIdAndRoleId(UUID groupId, UUID roleId);
}
