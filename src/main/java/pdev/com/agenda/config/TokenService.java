package pdev.com.agenda.config;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import pdev.com.agenda.domain.entity.UserInfo;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Component
public class TokenService {

    private static final Duration TOKEN_LIFETIME = Duration.ofHours(10);

    @Value("${agenda.api.security.token.secret}")
    private String secret;

    public String generateToken(UserInfo user) {
        Algorithm algorithm = Algorithm.HMAC256(secret);

        return JWT.create()
                .withSubject(user.getUserName())
                .withExpiresAt(Date.from(Instant.now().plus(TOKEN_LIFETIME)))
                .withIssuer("agenda-service-api")
                .sign(algorithm);
    }

    public Optional<String> validateToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);

            return Optional.of(JWT.require(algorithm)
                    .withIssuer("agenda-service-api")
                    .build()
                    .verify(token)
                    .getSubject());
        } catch (JWTVerificationException ex) {
            return Optional.empty();
        }
    }

}
