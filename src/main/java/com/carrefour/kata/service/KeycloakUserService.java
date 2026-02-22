package com.carrefour.kata.service;

import com.carrefour.kata.web.rest.errors.IdentityProviderConflictException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class KeycloakUserService {

    private final RestTemplate restTemplate;

    @Value("${keycloak.server-url}")
    private String serverUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.admin.client-id}")
    private String clientId;

    @Value("${keycloak.admin.client-secret}")
    private String clientSecret;

    @Value("${keycloak.action.client-id}")
    private String actionClientId;

    @Value("${keycloak.action.redirect-uri}")
    private String actionRedirectUri;

    private static final Logger LOG = LoggerFactory.getLogger(KeycloakUserService.class);

    public KeycloakUserService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String createUserAndReturnId(
        String username,
        String email,
        String firstName,
        String lastName,
        String planCode
    ) {
        String token = getAdminAccessToken();

        String bearerToken = token.startsWith("Bearer ") ? token.substring("Bearer ".length()) : token;
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        String url = serverUrl + "/admin/realms/" + realm + "/users";

        Map<String, Object> payload = Map.of(
            "username",
            username,
            "email",
            email,
            "firstName",
            firstName,
            "lastName",
            lastName,
            "enabled",
            true,
            "attributes",
            Map.of("planCode", List.of(planCode)),
            // Best practice: force user to set password on first login
            "requiredActions",
            List.of("UPDATE_PASSWORD", "VERIFY_EMAIL")
        );

        try {
            ResponseEntity<Void> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                new HttpEntity<>(payload, headers),
                Void.class
            );
            URI location = response.getHeaders().getLocation();
            if (location == null) throw new RuntimeException("Keycloak did not return Location header");
            String path = location.getPath();
            return path.substring(path.lastIndexOf('/') + 1);
        } catch (HttpStatusCodeException e) {
            if (e.getStatusCode() == HttpStatus.CONFLICT) {
                String body = e.getResponseBodyAsString();
                if (body.contains("email")) {
                    throw new IdentityProviderConflictException("email");
                }
                throw new IdentityProviderConflictException("username");
            }

            LOG.error("Keycloak error: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Keycloak user creation failed", e);
        }
    }

    public void sendRequiredActionsEmail(String userId, List<String> requiredActions) {
        HttpHeaders headers = getHeaders();

        String url = UriComponentsBuilder.fromUriString(
            serverUrl + "/admin/realms/" + realm + "/users/" + userId + "/execute-actions-email"
        )
            .queryParam("client_id", actionClientId)
            .queryParam("redirect_uri", actionRedirectUri)
            .build()
            .toUriString();

        try {
            restTemplate.exchange(url, HttpMethod.PUT, new HttpEntity<>(requiredActions, headers), Void.class);
        } catch (HttpStatusCodeException e) {
            throw new RuntimeException(
                "Keycloak actions email failed: " + e.getStatusCode() + " " + e.getResponseBodyAsString(),
                e
            );
        }
    }

    public void assignRealmRole(String userId, String roleName) {
        HttpHeaders headers = getHeaders();
        String roleUrl = serverUrl + "/admin/realms/" + realm + "/roles/" + roleName;
        String mappingUrl = serverUrl + "/admin/realms/" + realm + "/users/" + userId + "/role-mappings/realm";

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> role = restTemplate
                .exchange(roleUrl, HttpMethod.GET, new HttpEntity<>(headers), Map.class)
                .getBody();
            if (role == null) {
                throw new RuntimeException("Keycloak role not found: " + roleName);
            }
            restTemplate.exchange(mappingUrl, HttpMethod.POST, new HttpEntity<>(List.of(role), headers), Void.class);
        } catch (HttpStatusCodeException e) {
            throw new RuntimeException(
                "Keycloak role assignment failed: " + e.getStatusCode() + " " + e.getResponseBodyAsString(),
                e
            );
        }
    }

    public void deleteUser(String userId) {
        String url = String.format("%s/admin/realms/%s/users/%s", serverUrl, realm, userId);
        try {
            LOG.info("Attempting to delete unverified user from Keycloak. ID: {}", userId);

            restTemplate.exchange(url, HttpMethod.DELETE, new HttpEntity<>(getHeaders()), Void.class);

            LOG.info("Successfully deleted user {} from Keycloak.", userId);
        } catch (HttpStatusCodeException e) {
            // We don't necessarily want to crash the app if a cleanup fails,
            // but you should log it for investigation.
            LOG.error(
                "Failed to delete user {} from Keycloak. Status: {}, Body: {}",
                userId,
                e.getStatusCode(),
                e.getResponseBodyAsString()
            );
        }
    }

    private String getAdminAccessToken() {
        String tokenUrl = serverUrl + "/realms/" + realm + "/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);

        @SuppressWarnings("unchecked")
        Map<String, Object> body = restTemplate.postForObject(tokenUrl, new HttpEntity<>(form, headers), Map.class);

        if (body == null || body.get("access_token") == null) {
            throw new RuntimeException("Failed to obtain Keycloak admin token");
        }
        return body.get("access_token").toString();
    }

    private HttpHeaders getHeaders() {
        String token = getAdminAccessToken();

        String bearerToken = token.startsWith("Bearer ") ? token.substring(7) : token;

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(bearerToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        return headers;
    }
}
