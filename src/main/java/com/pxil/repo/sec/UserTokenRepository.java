package com.pxil.repo.sec;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.pxil.entities.sec.UserToken;

/**
 * UserTokenRepository
 *
 * Provides CRUD and query operations for {@link UserToken} entity.
 *
 * Responsibilities:
 *  - Retrieve tokens by user ID
 *  - Lookup refresh tokens
 *  - Check existence of refresh token
 *  - Load UserToken with associated {@link com.pxil.entities.sec.AppUser} eagerly
 *
 * Notes:
 *  - Eager fetch is used in `findByIdWithUser` to prevent lazy loading
 *    issues during JWT validation.
 *  - Refresh tokens are stored hashed for security.
 *
 * Author: Sanjeev Kumar
 * Date  : 2025-12-13
 */

@Repository
public interface UserTokenRepository extends JpaRepository<UserToken, UUID> {

    /**
     * Retrieves all tokens associated with a specific user.
     *
     * @param userId UUID of the user
     * @return List of {@link UserToken} objects for the user
     */
    List<UserToken> findByUserId(UUID userId);

    /**
     * Retrieves a token by its hashed refresh token value.
     *
     * @param refreshToken hashed refresh token
     * @return Optional containing the {@link UserToken} if found
     */
    Optional<UserToken> findByRefreshToken(String refreshToken);

    /**
     * Checks if a refresh token exists.
     *
     * @param refreshToken hashed refresh token
     * @return true if exists, false otherwise
     */
    boolean existsByRefreshToken(String refreshToken);

    /**
     * Retrieves a UserToken by its ID and fetches the associated AppUser eagerly.
     *
     * This avoids lazy loading issues during JWT validation where user details are
     * required.
     *
     * @param id UUID of the UserToken (jti)
     * @return Optional containing {@link UserToken} with user eagerly loaded
     */
    @Query("SELECT ut FROM UserToken ut JOIN FETCH ut.user WHERE ut.id = :id")
    Optional<UserToken> findByIdWithUser(@Param("id") UUID id);

}
