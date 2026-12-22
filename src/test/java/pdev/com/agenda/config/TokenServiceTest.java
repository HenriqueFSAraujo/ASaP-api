package pdev.com.agenda.config;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import pdev.com.agenda.domain.entity.UserInfo;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TokenServiceTest {

    private static final String SECRET = "test-secret-for-token-expiration";
    private static final Duration EXPECTED_LIFETIME = Duration.ofHours(10);

    @Test
    void generatedTokenExpiresTenHoursAfterIssuance() {
        TokenService tokenService = new TokenService();
        ReflectionTestUtils.setField(tokenService, "secret", SECRET);
        UserInfo user = new UserInfo();
        user.setUserName("student");

        Instant beforeGeneration = Instant.now();
        String token = tokenService.generateToken(user);
        Instant afterGeneration = Instant.now();

        Date expiresAtDate = JWT.require(Algorithm.HMAC256(SECRET))
                .withIssuer("agenda-service-api")
                .build()
                .verify(token)
                .getExpiresAt();

        assertNotNull(expiresAtDate);
        Instant expiresAt = expiresAtDate.toInstant();
        assertTrue(
                !expiresAt.isBefore(beforeGeneration.plus(EXPECTED_LIFETIME).minusSeconds(1))
                        && !expiresAt.isAfter(afterGeneration.plus(EXPECTED_LIFETIME).plusSeconds(1)),
                "JWT expiration should be approximately 10 hours after generation"
        );
    }
}
