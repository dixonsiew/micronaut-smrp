package org.smrp.filters;

import java.util.List;
import java.util.Map;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Header;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.client.annotation.Client;

import reactor.core.publisher.Mono;


@Client("http://localhost:8080")
public interface KeycloakIntrospectClient {
    
    @Post(value = "/realms/myrealm/protocol/openid-connect/token/introspect",
          produces = MediaType.APPLICATION_FORM_URLENCODED)
    Mono<IntrospectionResponse> introspect(
        String realm,
        @Header("Authorization") String basicAuth,
        @Body Map<String, String> form
    );

    @Introspected
    record IntrospectionResponse(
        boolean active,
        String sub,
        String preferred_username,
        Map<String, List<String>> realm_access
    ) {}
}
