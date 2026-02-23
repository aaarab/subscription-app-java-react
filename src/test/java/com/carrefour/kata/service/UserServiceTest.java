package com.carrefour.kata.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.carrefour.kata.domain.User;
import com.carrefour.kata.repository.AuthorityRepository;
import com.carrefour.kata.repository.PlanRepository;
import com.carrefour.kata.repository.UserRepository;
import com.carrefour.kata.service.dto.UserDTO;
import com.carrefour.kata.web.rest.errors.EmailAlreadyUsedException;
import com.carrefour.kata.web.rest.errors.UsernameAlreadyUsedException;
import com.carrefour.kata.web.rest.vm.ManagedUserVM;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.cache.Cache;
import javax.cache.CacheManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuthorityRepository authorityRepository;

    @Mock
    private KeycloakUserService keycloakUserService;

    @Mock
    private PlanRepository planRepository;

    @Mock
    private PlanService planService;

    @Mock
    private SubscriptionService subscriptionService;

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private CacheManager cacheManager;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Mock
    private Cache<Object, Object> cache;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(
            authorityRepository,
            userRepository,
            keycloakUserService,
            planRepository,
            planService,
            subscriptionService,
            stringRedisTemplate,
            cacheManager
        );
        ReflectionTestUtils.setField(userService, "registrationTtl", Duration.ofHours(12));
    }

    @Test
    void register_shouldRegisterUser_whenValid() {
        ManagedUserVM userVM = new ManagedUserVM();
        userVM.setLogin("user");
        userVM.setEmail("user@example.com");
        userVM.setPlanCode("MONTHLY");

        when(userRepository.findOneByLogin(anyString())).thenReturn(Optional.empty());
        when(userRepository.findOneByEmailIgnoreCase(anyString())).thenReturn(Optional.empty());
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(keycloakUserService.createUserAndReturnId(any(), any(), any(), any(), any())).thenReturn("user-id");

        userService.register(userVM);

        verify(keycloakUserService).createUserAndReturnId(any(), any(), any(), any(), any());
        verify(keycloakUserService).assignRealmRole(eq("user-id"), anyString());
        verify(valueOperations).set(eq("unverified_user:user-id"), eq("user@example.com"), any(Duration.class));
    }

    @Test
    void register_shouldThrowException_whenLoginAlreadyUsed() {
        ManagedUserVM userVM = new ManagedUserVM();
        userVM.setLogin("existing");

        when(userRepository.findOneByLogin("existing")).thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> userService.register(userVM)).isInstanceOf(UsernameAlreadyUsedException.class);
    }

    @Test
    void register_shouldThrowException_whenEmailAlreadyUsed() {
        ManagedUserVM userVM = new ManagedUserVM();
        userVM.setLogin("newuser");
        userVM.setEmail("existing@example.com");

        when(userRepository.findOneByLogin("newuser")).thenReturn(Optional.empty());
        when(userRepository.findOneByEmailIgnoreCase("existing@example.com")).thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> userService.register(userVM)).isInstanceOf(EmailAlreadyUsedException.class);
    }

    @Test
    void getUserFromAuthentication_shouldSyncUserAndCreateSubscription() {
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("sub", "user1");
        attributes.put("preferred_username", "user1");
        attributes.put("email", "user1@example.com");
        attributes.put("plan_code", "MONTHLY");

        OidcIdToken idToken = new OidcIdToken("tokenValue", Instant.now(), Instant.now().plusSeconds(60), attributes);
        OidcUser oidcUser = new DefaultOidcUser(Collections.emptyList(), idToken);
        OAuth2AuthenticationToken authToken = new OAuth2AuthenticationToken(oidcUser, Collections.emptyList(), "oidc");

        User user = new User();
        user.setId("user1");
        user.setLogin("user1");

        when(userRepository.findOneByLogin("user1")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(cacheManager.getCache(anyString())).thenReturn(cache);

        UserDTO result = userService.getUserFromAuthentication(authToken);

        verify(subscriptionService).createInitialSubscription(any(User.class), eq("MONTHLY"));
        assertThat(result.getLogin()).isEqualTo("user1");
    }
}
