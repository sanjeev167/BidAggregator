package com.pxil.config.jwt;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JwtClaims {

	/** JWT ID (jti) */
	private UUID tokenId;

	/** Authenticated user ID (sub) */
	private UUID userId;
	
   /** Authenticated user name (sub) . Either this userId or username will be used as sub  */
	private String username;

	private Date issuedAt;
	private Date expiration;

	/** Authorization roles */
	private List<String> roles;

	/** UI/menu cache version */
	private String menuVersion;

}
