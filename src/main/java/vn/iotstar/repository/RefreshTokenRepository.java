
package vn.iotstar.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import vn.iotstar.entity.RefreshToken;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    List<RefreshToken> findAllByUser_IdOrderByCreatedAtDesc(Long userId);

    boolean existsByTokenHashAndRevokedFalseAndExpiryDateAfter(
            String tokenHash,
            LocalDateTime now
    );

    @Modifying
    @Query("""
        UPDATE RefreshToken rt
        SET rt.revoked = true
        WHERE rt.tokenHash = :tokenHash
          AND rt.revoked = false
    """)
    int revokeByTokenHash(
            @Param("tokenHash") String tokenHash
    );

    @Modifying
    @Query("""
        UPDATE RefreshToken rt
        SET rt.revoked = true
        WHERE rt.user.id = :userId
          AND rt.revoked = false
    """)
    int revokeAllByUserId(
            @Param("userId") Long userId
    );

    @Modifying
    @Query("""
        DELETE FROM RefreshToken rt
        WHERE rt.expiryDate < :now
    """)
    int deleteExpiredTokens(
            @Param("now") LocalDateTime now
    );
}
