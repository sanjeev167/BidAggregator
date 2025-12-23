package com.pxil.security;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.pxil.entities.sec.AppUser;

/**
 * Represents the authenticated user in Spring Security. Wraps an
 * {@link AppUser} entity and exposes only necessary data.
 *
 * Permissions are derived from: User → Group → Role
 * 
 * @author SanjeevKumar
 * @since 15-12-2025
 */
public class CustomUserPrincipal implements UserDetails {

	private static final long serialVersionUID = 1L;

	private final UUID userId;
	private final String username;
	private final String password;
	private final List<GrantedAuthority> authorities;
	private final boolean active;

	public CustomUserPrincipal(AppUser user, List<GrantedAuthority> authorities) {
		this.userId = user.getId();
		this.username = user.getUsername();
		this.password = user.getPasswordHash();
		this.authorities = authorities;
		this.active = "Y".equalsIgnoreCase(user.getActiveC());
	}

	public UUID getUserId() {
		return userId;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return authorities;
	}

	@Override
	public String getPassword() {
		return password;
	}

	@Override
	public String getUsername() {
		return username;
	}

	@Override
	public boolean isAccountNonExpired() {
		return active;
	}

	@Override
	public boolean isAccountNonLocked() {
		return active;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return active;
	}

	@Override
	public boolean isEnabled() {
		return active;
	}
}
