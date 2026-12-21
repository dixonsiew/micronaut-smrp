package org.smrp.filters;

import io.micronaut.context.annotation.Value;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.cookie.Cookie;
import io.micronaut.security.authentication.Authentication;
import io.micronaut.security.filters.AuthenticationFetcher;

import jakarta.inject.Singleton;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.reactivestreams.Publisher;


// @Singleton
public class KeycloakAuthenticationFetcher implements AuthenticationFetcher<HttpRequest<?>> {
    
    private final KeycloakIntrospectClient keycloakClient;
    private final String basicAuthHeader;
    
    public KeycloakAuthenticationFetcher(
        KeycloakIntrospectClient keycloakClient,
        @Value("${keycloak.client-id}") String clientId,
        @Value("${keycloak.client-secret}") String clientSecret
    ) {
        this.keycloakClient = keycloakClient;
        String credentials = String.format("%s:%s", clientId, clientSecret);
        this.basicAuthHeader = "Basic " + Base64.getEncoder()
            .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Publisher<Authentication> fetchAuthentication(HttpRequest<?> request) {
        String token = request.getHeaders().get("Authorization");
        if (token == null || token.isEmpty()) {
            Cookie cookieToken = request.getCookies().get("token");
            if (cookieToken == null) {
                return Mono.empty();
            }

            token = cookieToken.getValue();
            if (token.isEmpty()) {
                return Mono.empty();
            }
        }

        if (token.startsWith("Bearer")) {
            token = token.replace("Bearer ", "").replace("Bearer", "");
            if (token.isEmpty()) {
                Cookie cookieToken = request.getCookies().get("token");
                if (cookieToken == null) {
                    return Mono.empty();
                }
                
                token = cookieToken.getValue();
                if (token.isEmpty()) {
                    return Mono.empty();
                }
            }
        }

        String tokenStr = token.trim();
        return validateWithKeycloak(tokenStr);
    }

    private Mono<Authentication> validateWithKeycloak(String token) {
        return keycloakClient.introspect("myrealm", basicAuthHeader, Map.of("token", token))
            .filter(KeycloakIntrospectClient.IntrospectionResponse::active)
            .map(res -> {
                List<String> roles = (res.realm_access() != null && res.realm_access().containsKey("roles"))
                    ? res.realm_access().get("roles")
                    : Collections.emptyList();

                String username = res.preferred_username() != null ? res.preferred_username() : res.sub();

                return Authentication.build(
                    username,
                    roles,
                    Map.of("sub", res.sub())
                );
            })
            .onErrorResume(e -> Mono.empty()); // Return empty on error so Micronaut treats as unauthenticated (401)
    }
}
