
package vn.iotstar.services;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import vn.iotstar.security.CustomUserDetails;

@Service
public class JwtService {

    private final byte[] secretKey;
    private final String issuer;
    private final long expirationTime;

    public JwtService(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.issuer}") String issuer,
            @Value("${security.jwt.expiration-time}") long expirationTime
    ) {
        this.secretKey = Base64.getDecoder().decode(secret);
        this.issuer = issuer;
        this.expirationTime = expirationTime;

        if (secretKey.length < 32) {
            throw new IllegalArgumentException(
                "JWT secret key phải có ít nhất 32 bytes."
            );
        }
    }

    public String generateAccessToken(CustomUserDetails user) {

        try {
            Instant now = Instant.now();

            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .issuer(issuer)
                    .subject(user.getUsername())
                    .issueTime(Date.from(now))
                    .expirationTime(
                        Date.from(now.plusMillis(expirationTime))
                    )
                    .claim("userId", user.getId())
                    .claim("email", user.getEmail())
                    .claim("role", user.getRole())
                    .build();

            SignedJWT signedJWT = new SignedJWT(
                    new JWSHeader(JWSAlgorithm.HS256),
                    claims
            );

            signedJWT.sign(new MACSigner(secretKey));

            return signedJWT.serialize();

        } catch (Exception e) {
            throw new IllegalStateException(
                "Không thể tạo Access Token.", e
            );
        }
    }

    public boolean validateAccessToken(String token) {

        try {
            SignedJWT signedJWT = SignedJWT.parse(token);

            if (!signedJWT.verify(new MACVerifier(secretKey))) {
                return false;
            }

            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();

            Date expiration = claims.getExpirationTime();

            return issuer.equals(claims.getIssuer())
                    && expiration != null
                    && expiration.after(new Date())
                    && claims.getSubject() != null;

        } catch (Exception e) {
            return false;
        }
    }

    public JWTClaimsSet getClaims(String token) {

        try {
            SignedJWT signedJWT = SignedJWT.parse(token);

            if (!signedJWT.verify(new MACVerifier(secretKey))) {
                throw new IllegalArgumentException(
                    "JWT không hợp lệ."
                );
            }

            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();

            if (!issuer.equals(claims.getIssuer())
                    || claims.getExpirationTime() == null
                    || !claims.getExpirationTime().after(new Date())) {

                throw new IllegalArgumentException(
                    "JWT đã hết hạn hoặc không hợp lệ."
                );
            }

            return claims;

        } catch (Exception e) {
            throw new IllegalArgumentException(
                "Không thể xác minh JWT.", e
            );
        }
    }

    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    public long getExpirationInSeconds() {
        return expirationTime / 1000;
    }

    public String hashRefreshToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                "Không thể hash Refresh Token.", e
            );
        }
    }
}
