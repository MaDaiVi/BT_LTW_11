package vn.iotstar.services;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import vn.iotstar.dto.JwtLoginDTO;
import vn.iotstar.dto.TokenResponseDTO;
import vn.iotstar.entity.RefreshToken;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RefreshTokenRepository;
import vn.iotstar.repository.UserRepository;
import vn.iotstar.security.CustomUserDetails;

import java.time.Duration;
import java.util.List;

import vn.iotstar.dto.RefreshTokenInfoDTO;

@Service
@RequiredArgsConstructor
public class JwtAuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    @Value("${security.jwt.refresh-expiration-time}")
    private long refreshExpirationTime;

    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public TokenResponseDTO login(JwtLoginDTO request) {

        Authentication authentication =
                authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                        request.getUsernameOrEmail(),
                        request.getPassword()
                    )
                );

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() ->
                    new IllegalArgumentException("Không tìm thấy người dùng."));

        String accessToken =
                jwtService.generateAccessToken(userDetails);

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String refreshToken =
                Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(randomBytes);

        RefreshToken tokenEntity = new RefreshToken();
        tokenEntity.setTokenHash(
                jwtService.hashRefreshToken(refreshToken));
        tokenEntity.setUser(user);
        tokenEntity.setExpiryDate(
                LocalDateTime.now().plus(
                        Duration.ofMillis(refreshExpirationTime)));
        tokenEntity.setRevoked(false);

        refreshTokenRepository.save(tokenEntity);

        return new TokenResponseDTO(
                "Bearer",
                accessToken,
                refreshToken,
                jwtService.getExpirationInSeconds()
        );
    }
    @Transactional
    public TokenResponseDTO refreshToken(String refreshToken) {

        String tokenHash = jwtService.hashRefreshToken(refreshToken);

        RefreshToken oldToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Refresh Token không tồn tại."));

        if (!oldToken.isValid()) {
            throw new IllegalArgumentException(
                    "Refresh Token đã hết hạn hoặc bị thu hồi.");
        }

        oldToken.setRevoked(true);
        refreshTokenRepository.save(oldToken);

        User user = oldToken.getUser();

        CustomUserDetails userDetails = new CustomUserDetails(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPassword(),
                user.getFullName(),
                user.getImages(),
                user.getRole().getName(),
                user.isEnabled()
        );

        String newAccessToken =
                jwtService.generateAccessToken(userDetails);

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String newRefreshToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        RefreshToken newToken = new RefreshToken();

        newToken.setTokenHash(
                jwtService.hashRefreshToken(newRefreshToken));

        newToken.setUser(user);

        newToken.setExpiryDate(
                LocalDateTime.now().plus(
                        Duration.ofMillis(refreshExpirationTime)));

        newToken.setRevoked(false);

        refreshTokenRepository.save(newToken);

        return new TokenResponseDTO(
                "Bearer",
                newAccessToken,
                newRefreshToken,
                jwtService.getExpirationInSeconds()
        );
    }
    @Transactional
    public void revokeToken(String refreshToken) {

        String tokenHash = jwtService.hashRefreshToken(refreshToken);

        RefreshToken token = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Refresh Token không tồn tại."));

        if (!token.isRevoked()) {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
        }
    }
    @Transactional
    public void revokeAllTokens(Long userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
    }
    @Transactional(readOnly = true)
    public List<RefreshTokenInfoDTO> getActiveSessions(Long userId) {

        LocalDateTime now = LocalDateTime.now();

        return refreshTokenRepository
                .findAllByUser_IdOrderByCreatedAtDesc(userId)
                .stream()
                .filter(token -> token.isValid())
                .map(token -> new RefreshTokenInfoDTO(
                        token.getId(),
                        token.getCreatedAt(),
                        token.getExpiryDate()
                ))
                .toList();
    }
    @Transactional
    public int cleanExpiredTokens() {

        return refreshTokenRepository
                .deleteExpiredTokens(LocalDateTime.now());
    }
    
}