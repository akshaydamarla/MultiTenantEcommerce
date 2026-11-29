package soa.config;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import io.jsonwebtoken.Claims;
import soa.security.JWTService;

@Configuration
public class SecurityConfig {

    private final JWTService JWT;

    public SecurityConfig(JWTService JWT) {
        this.JWT = JWT;
    }

    @Bean
    SecurityFilterChain sfc(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

            		//
            		.requestMatchers("/api/health").permitAll()
            	    // Vendor can access their own profile
            	    .requestMatchers("/vendors/me")
            	    .hasRole("VENDOR")

            	    // Only ADMIN can view all vendors or another vendor by ID
            	    .requestMatchers(HttpMethod.GET, "/vendors")
            	    .hasRole("ADMIN")

            	    .requestMatchers(HttpMethod.GET, "/vendors/*")
            	    .hasRole("ADMIN")

            	    // Vendors can register their profiles
            	    .requestMatchers(HttpMethod.POST, "/vendors")
            	    .hasRole("VENDOR")

            	    // Vendors and admins can attempt updates and deletions
            	    .requestMatchers(HttpMethod.PUT, "/vendors/*")
            	    .hasAnyRole("VENDOR", "ADMIN")

            	    .requestMatchers(HttpMethod.DELETE, "/vendors/*")
            	    .hasAnyRole("VENDOR", "ADMIN")

            	    .anyRequest().authenticated()
            	)

            .oauth2ResourceServer(oauth -> oauth
                .jwt(jwt -> jwt
                    .decoder(jwtDecoder())
                    .jwtAuthenticationConverter(
                        jwtAuthenticationConverter()
                    )
                )
            );

        return http.build();
    }

    @Bean
    JwtDecoder jwtDecoder() {

        return token -> {

            Claims claims = JWT.validateToken(token);

            return new Jwt(
                token,
                claims.getIssuedAt().toInstant(),
                claims.getExpiration().toInstant(),
                Map.of("alg", "HS384"),
                claims
            );
        };
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setPrincipalClaimName("sub");

        converter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return converter;
    }
}