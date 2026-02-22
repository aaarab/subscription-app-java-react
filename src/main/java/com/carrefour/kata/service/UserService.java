package com.carrefour.kata.service;

import com.carrefour.kata.repository.UserRepository;
import com.carrefour.kata.security.AuthoritiesConstants;
import com.carrefour.kata.web.rest.errors.AccountPendingActivationException;
import com.carrefour.kata.web.rest.errors.EmailAlreadyUsedException;
import com.carrefour.kata.web.rest.errors.IdentityProviderConflictException;
import com.carrefour.kata.web.rest.errors.UsernameAlreadyUsedException;
import com.carrefour.kata.web.rest.vm.ManagedUserVM;
import java.time.Duration;
import java.util.Collections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private static final Logger LOG = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final KeycloakUserService keycloakUserService;
    private final PlanService planService;
    private final StringRedisTemplate stringRedisTemplate;

    @Value("${application.redis.registration-ttl:PT12H}") // ISO-8601 default (12 hours)
    private Duration registrationTtl;

    UserService(
        UserRepository userRepository,
        KeycloakUserService keycloakUserService,
        PlanService planService,
        StringRedisTemplate stringRedisTemplate
    ) {
        this.userRepository = userRepository;
        this.keycloakUserService = keycloakUserService;
        this.planService = planService;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void register(ManagedUserVM managedUserVM) {
        userRepository
            .findOneByLogin(managedUserVM.getLogin().toLowerCase())
            .ifPresent(existingUser -> {
                throw new UsernameAlreadyUsedException();
            });

        userRepository
            .findOneByEmailIgnoreCase(managedUserVM.getEmail())
            .ifPresent(existingUser -> {
                throw new EmailAlreadyUsedException();
            });

        planService.findOne(managedUserVM.getPlanCode()); // If the plan does not exist then throw EntityNotFountException.

        try {
            // Attempt Keycloak Creation
            String userId = keycloakUserService.createUserAndReturnId(
                managedUserVM.getLogin(),
                managedUserVM.getEmail(),
                managedUserVM.getFirstName(),
                managedUserVM.getLastName(),
                managedUserVM.getPlanCode()
            );

            keycloakUserService.assignRealmRole(userId, AuthoritiesConstants.USER);
            keycloakUserService.sendRequiredActionsEmail(userId, Collections.emptyList());

            // Store userId in Redis with 12h TTL for activation check.
            storeUnverifiedUser(userId, managedUserVM.getEmail());
        } catch (IdentityProviderConflictException e) {
            // Catching the Keycloak Client Exception
            if ("username".contains(e.getField()) || "email".contains(e.getField())) {
                throw new AccountPendingActivationException();
            }

            throw e;
        }
    }

    private void storeUnverifiedUser(String userId, String email) {
        String key = "unverified_user:" + userId;
        stringRedisTemplate.opsForValue().set(key, email, registrationTtl);
        LOG.debug("Stored unverified user in Redis for ID: {} with TTL: {}", userId, registrationTtl);
    }

    private void clearUnverifiedUser(String userId) {
        String key = "unverified_user:" + userId;
        Boolean deleted = stringRedisTemplate.delete(key);
        if (deleted) {
            LOG.debug("Removed unverified user key from Redis for ID: {}", userId);
        }
    }
}
