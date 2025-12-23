package com.pxil.repo.sec;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pxil.entities.sec.AppUser;

/**
 * AppUserRepository
 *
 * Provides CRUD operations for the AppUser entity.
 *
 * Author: Sanjeev Kumar
 * Date  : 2025-12-13
 */

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

	Optional<AppUser> findByUsername(String username);

	@Query(value = """
			SELECT DISTINCT r.role_name
			FROM app_users u
			JOIN app_user_groups ug
			       ON ug.app_user_id = u.id
			      AND ug.active_c = 'Y'
			JOIN app_groups g
			       ON g.id = ug.app_group_id
			      AND g.active_c = 'Y'
			JOIN app_group_roles gr
			       ON gr.app_group_id = g.id
			      AND gr.active_c = 'Y'
			JOIN app_roles r
			       ON r.id = gr.app_role_id
			      AND r.active_c = 'Y'
			WHERE u.username =  :username
			  AND u.active_c = 'Y'
			""", nativeQuery = true)
	List<String> findRoleNamesByUsername(@Param("username") String username);

}
