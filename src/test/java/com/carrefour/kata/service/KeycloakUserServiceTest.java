package com.carrefour.kata.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.carrefour.kata.web.rest.errors.IdentityProviderConflictException;
import java.net.URI;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.*;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class KeycloakUserServiceTest {

    @Mock
    private RestTemplate restTemplate;

    private KeycloakUserService keycloakUserService;

    private final String serverUrl = "http://localhost:8080";
    private final String realm = "test-realm";
    private final String clientId = "client-id";
    private final String clientSecret = "client-secret";

    @BeforeEach
    void setUp() {
        keycloakUserService = new KeycloakUserService(restTemplate);
        ReflectionTestUtils.setField(keycloakUserService, "serverUrl", serverUrl);
        ReflectionTestUtils.setField(keycloakUserService, "realm", realm);
        ReflectionTestUtils.setField(keycloakUserService, "clientId", clientId);
        ReflectionTestUtils.setField(keycloakUserService, "clientSecret", clientSecret);
        ReflectionTestUtils.setField(keycloakUserService, "actionClientId", "action-client");
        ReflectionTestUtils.setField(keycloakUserService, "actionRedirectUri", "http://redirect");
    }

    private void mockTokenResponse() {
        String tokenUrl = serverUrl + "/realms/" + realm + "/protocol/openid-connect/token";
        Map<String, Object> tokenResponse = Map.of("access_token", "mock-token");
        when(restTemplate.postForObject(eq(tokenUrl), any(HttpEntity.class), eq(Map.class))).thenReturn(tokenResponse);
    }

    @Test
    void createUserAndReturnId_shouldReturnId_whenCreationIsSuccessful() {
        mockTokenResponse();
        String createUserUrl = serverUrl + "/admin/realms/" + realm + "/users";
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(createUserUrl + "/user-123"));
        ResponseEntity<Void> responseEntity = new ResponseEntity<>(headers, HttpStatus.CREATED);

        when(
            restTemplate.exchange(eq(createUserUrl), eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class))
        ).thenReturn(responseEntity);

        String userId = keycloakUserService.createUserAndReturnId("user", "user@example.com", "First", "Last", "PLAN");

        assertThat(userId).isEqualTo("user-123");
    }

    @Test
    void createUserAndReturnId_shouldThrowConflictException_whenUsernameExists() {
        mockTokenResponse();
        String createUserUrl = serverUrl + "/admin/realms/" + realm + "/users";

        HttpClientErrorException conflictException = HttpClientErrorException.create(
            HttpStatus.CONFLICT,
            "Conflict",
            new HttpHeaders(),
            "username exists".getBytes(),
            null
        );

        when(
            restTemplate.exchange(eq(createUserUrl), eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class))
        ).thenThrow(conflictException);

        assertThatThrownBy(() ->
            keycloakUserService.createUserAndReturnId("user", "user@example.com", "First", "Last", "PLAN")
        )
            .isInstanceOf(IdentityProviderConflictException.class)
            .hasMessageContaining("username");
    }

    @Test
    void assignRealmRole_shouldAssignRole_whenRoleExists() {
        mockTokenResponse();
        String userId = "user-123";
        String roleName = "ROLE_USER";
        String roleUrl = serverUrl + "/admin/realms/" + realm + "/roles/" + roleName;
        String mappingUrl = serverUrl + "/admin/realms/" + realm + "/users/" + userId + "/role-mappings/realm";

        Map<String, Object> roleMap = Map.of("id", "role-id", "name", roleName);
        ResponseEntity<Map> roleResponse = new ResponseEntity<>(roleMap, HttpStatus.OK);

        when(restTemplate.exchange(eq(roleUrl), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class))).thenReturn(
            roleResponse
        );

        when(
            restTemplate.exchange(eq(mappingUrl), eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class))
        ).thenReturn(new ResponseEntity<>(HttpStatus.NO_CONTENT));

        keycloakUserService.assignRealmRole(userId, roleName);

        verify(restTemplate).exchange(eq(mappingUrl), eq(HttpMethod.POST), any(HttpEntity.class), eq(Void.class));
    }

    @Test
    void deleteUser_shouldDeleteUser_whenUserExists() {
        mockTokenResponse();
        String userId = "user-123";
        String deleteUrl = serverUrl + "/admin/realms/" + realm + "/users/" + userId;

        when(
            restTemplate.exchange(eq(deleteUrl), eq(HttpMethod.DELETE), any(HttpEntity.class), eq(Void.class))
        ).thenReturn(new ResponseEntity<>(HttpStatus.NO_CONTENT));

        keycloakUserService.deleteUser(userId);

        verify(restTemplate).exchange(eq(deleteUrl), eq(HttpMethod.DELETE), any(HttpEntity.class), eq(Void.class));
    }
}
