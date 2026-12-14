package vn.iotstar.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import vn.iotstar.dto.JwtLoginDTO;
import vn.iotstar.dto.RefreshTokenDTO;
import vn.iotstar.dto.TokenResponseDTO;
import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.services.JwtAuthService;

import java.util.List;
import vn.iotstar.dto.RefreshTokenInfoDTO;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class JwtAuthController {

    private final JwtAuthService jwtAuthService;

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(
            @Valid @RequestBody JwtLoginDTO request) {

        TokenResponseDTO response =
                jwtAuthService.login(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponseDTO> refreshToken(
            @Valid @RequestBody RefreshTokenDTO request) {

        TokenResponseDTO response =
                jwtAuthService.refreshToken(
                        request.getRefreshToken());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            @Valid @RequestBody RefreshTokenDTO request) {

        jwtAuthService.revokeToken(
                request.getRefreshToken());

        return ResponseEntity.ok(
                Map.of("message", "Đăng xuất thành công."));
    }

    @PostMapping("/logout-all")
    public ResponseEntity<Map<String, String>> logoutAll(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        jwtAuthService.revokeAllTokens(userDetails.getId());

        return ResponseEntity.ok(
                Map.of("message",
                        "Đã đăng xuất khỏi tất cả thiết bị."));
    }
    @GetMapping("/sessions")
    public ResponseEntity<List<RefreshTokenInfoDTO>> getSessions(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        List<RefreshTokenInfoDTO> sessions =
                jwtAuthService.getActiveSessions(userDetails.getId());

        return ResponseEntity.ok(sessions);
    }
}