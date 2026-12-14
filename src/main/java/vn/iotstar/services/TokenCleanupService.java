package vn.iotstar.services;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TokenCleanupService {

    private final JwtAuthService jwtAuthService;
    @Scheduled(cron = "0 0 3 * * *")
    public void cleanupExpiredTokens() {

        int deleted =
                jwtAuthService.cleanExpiredTokens();

        System.out.println(
                "Đã xóa " + deleted +
                " Refresh Token hết hạn."
        );
    }
}