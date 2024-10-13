package br.com.qualyvet.ged.auth;

import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.user.User;
import io.smallrye.jwt.auth.principal.JWTParser;
import io.smallrye.jwt.auth.principal.ParseException;
import io.smallrye.jwt.build.Jwt;
import io.smallrye.jwt.build.JwtClaimsBuilder;
import java.time.Duration;
import java.time.Instant;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.json.Json;
import javax.json.JsonObject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.jwt.JsonWebToken;

@ApplicationScoped
public class TokenIssuer {

    private static final Duration LOGIN_TOKEN_DURATION = Duration.ofHours(12);
    private static final Duration LOGIN_TOKEN_LONG_DURATION = Duration.ofDays(60);
    private static final Duration RESET_PASSWORD_TOKEN_DURATION = Duration.ofHours(24);
    private static final Duration FORM_RESULT_FILL_DURATION = Duration.ofDays(60);

    @Inject
    JWTParser jwtParser;

    @ConfigProperty(name = "mp.jwt.verify.issuer")
    String issuer;

    public String issueForLogin(User usuario, Boolean keepConnected) {
        JwtClaimsBuilder claimsBuilder = baseJwt(usuario.getEmail());
        Duration duration = keepConnected ? LOGIN_TOKEN_LONG_DURATION : LOGIN_TOKEN_DURATION;
        return generateToken(claimsBuilder, duration);
    }

    public String issueForPasswordReset(User usuario) {
        return generateToken(usuario.getEmail(), RESET_PASSWORD_TOKEN_DURATION);
    }

    public String issueForDirectLink(String tipo, String id) {
        return generateToken(tipo + "&" + id, RESET_PASSWORD_TOKEN_DURATION);
    }
    
    public String issueForFormResultFill(User usuario) {
        return generateToken(usuario.getEmail(), FORM_RESULT_FILL_DURATION);
    }

    public String validateAndGetSubjectEmail(String token) {
        try {
            JsonWebToken jwtToken = jwtParser.parse(token);
            return jwtToken.getSubject();
        } catch (ParseException e) {
            throw new BusinessException("Token inválido", e);
        }
    }

    private String generateToken(String subject, Duration duration) {
        return baseJwt(subject)
            .expiresAt(Instant.now().plus(duration))
            .sign();
    }

    private String generateToken(JwtClaimsBuilder builder, Duration duration) {
        return builder
            .expiresAt(Instant.now().plus(duration))
            .sign();
    }

    private JwtClaimsBuilder baseJwt(String subject) {
        JsonObject claims = Json.createObjectBuilder().build();
        return baseJwt(subject, claims);
    }

    private JwtClaimsBuilder baseJwt(String subject, JsonObject claims) {
        return Jwt
            .claims(claims)
            .issuer(issuer)
            .subject(subject)
            .upn(subject)
            .issuedAt(Instant.now());
    }

}
