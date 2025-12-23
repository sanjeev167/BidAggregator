package com.pxil.repo.sec;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pxil.entities.sec.AppRole;

/**
 * AppRoleRepository
 *
 * Provides CRUD operations for the AppRole entity.
 * Supports finding roles by their unique roleName.
 *
 * Author: Sanjeev Kumar
 * Date  : 2025-12-13
 */

@Repository
public interface AppRoleRepository extends JpaRepository<AppRole, UUID> {

    Optional<AppRole> findByRoleName(String roleName);

    boolean existsByRoleName(String roleName);
}
