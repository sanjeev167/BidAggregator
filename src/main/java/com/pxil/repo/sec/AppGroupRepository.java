package com.pxil.repo.sec;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pxil.entities.sec.AppGroup;

/**
 * AppGroupRepository
 *
 * Provides CRUD operations for the AppGroup entity.
 * Includes additional query methods for finding groups by name.
 *
 * Author: Sanjeev Kumar
 * Date  : 2025-12-13
 */

@Repository
public interface AppGroupRepository extends JpaRepository<AppGroup, UUID> {

    Optional<AppGroup> findByGroupName(String groupName);

    boolean existsByGroupName(String groupName);
}
