package pe.edu.upeu.bomerp.config;

import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

@Configuration
@ConditionalOnProperty(name = "bomerp.movil.origen")
public class MobileJwtConfig {
    @Bean
    JwtDecoder jwtDecoder(@Value("${bomerp.movil.origen}") String origen) {
        var decoder = NimbusJwtDecoder.withJwkSetUri("http://localhost:38080/realms/bomerp/protocol/openid-connect/certs").build();
        var emisores = Set.of("http://localhost:38080/realms/bomerp", origen + "/auth/realms/bomerp");
        OAuth2TokenValidator<Jwt> emisor = jwt -> jwt.getIssuer() != null && emisores.contains(jwt.getIssuer().toString())
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Emisor no autorizado", null));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefault(), emisor));
        return decoder;
    }
}
