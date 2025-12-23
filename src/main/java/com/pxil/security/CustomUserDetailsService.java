package com.pxil.security;

import java.util.List;

import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pxil.entities.sec.AppGroupRole;
import com.pxil.entities.sec.AppUser;
import com.pxil.entities.sec.AppUserGroup;
import com.pxil.repo.sec.AppUserRepository;

/**
 * Loads AppUser data for Spring Security authentication. Converts AppUser into
 * {@link CustomUserPrincipal} without exposing JPA entities.
 *
 * Permissions are derived from: User → Group → Role
 * 
 * @author SanjeevKumar
 * @since 15-12-2025
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

	private final AppUserRepository userRepository;

	/**
	 * Constructor injection of repository.
	 */
	public CustomUserDetailsService(AppUserRepository userRepository) {
		this.userRepository = userRepository;
	}

	/**
	 * Loads a user by username and validates active/enabled status.
	 *
	 * @param username login username
	 * @return UserDetails for Spring Security
	 * @throws UsernameNotFoundException if user does not exist
	 * @throws DisabledException         if user is inactive or disabled
	 */
	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

		AppUser user = userRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

		if (!user.isActive() || !user.isEnabled()) {
			throw new DisabledException("User is disabled or inactive");
		}

		// ✅ RESOLVE EVERYTHING INSIDE TRANSACTION
		List<GrantedAuthority> authorities = findUserPermissions(user);

		return new CustomUserPrincipal(user, authorities);
	}

	private List<GrantedAuthority> findUserPermissions(AppUser user) {
		List<GrantedAuthority> authorities = new java.util.ArrayList<>();
		for (AppUserGroup userGroup : user.getUserGroups()) {
			for (AppGroupRole groupRole : userGroup.getGroup().getGroupRoles()) {
				authorities.add(new SimpleGrantedAuthority(groupRole.getRole().getRoleName()));
			}
		}
		return authorities;
	}
}
