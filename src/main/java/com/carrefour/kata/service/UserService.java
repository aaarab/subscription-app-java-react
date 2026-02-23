package com.carrefour.kata.service;

import com.carrefour.kata.domain.Authority;
import com.carrefour.kata.domain.Plan;
import com.carrefour.kata.domain.User;
import com.carrefour.kata.domain.enumerations.PlanType;
import com.carrefour.kata.repository.AuthorityRepository;
import com.carrefour.kata.repository.PlanRepository;
import com.carrefour.kata.repository.UserRepository;
import com.carrefour.kata.security.AuthoritiesConstants;
import com.carrefour.kata.security.SecurityUtils;
import com.carrefour.kata.service.dto.UserDTO;
import com.carrefour.kata.web.rest.errors.AccountPendingActivationException;
import com.carrefour.kata.web.rest.errors.EmailAlreadyUsedException;
import com.carrefour.kata.web.rest.errors.EntityNotFoundException;
import com.carrefour.kata.web.rest.errors.IdentityProviderConflictException;
import com.carrefour.kata.web.rest.errors.UsernameAlreadyUsedException;
import com.carrefour.kata.web.rest.vm.ManagedUserVM;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import javax.cache.CacheManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private static final Logger LOG = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final AuthorityRepository authorityRepository;
    private final KeycloakUserService keycloakUserService;
    private final PlanRepository planRepository;
    private final PlanService planService;
    private final SubscriptionService subscriptionService;
    private final StringRedisTemplate stringRedisTemplate;
    private final CacheManager cacheManager;

    @Value("${application.redis.registration-ttl:PT12H}") // ISO-8601 default (12 hours)
    private Duration registrationTtl;

    UserService(
        AuthorityRepository authorityRepository,
        UserRepository userRepository,
        KeycloakUserService keycloakUserService,
        PlanRepository planRepository,
        PlanService planService,
        SubscriptionService subscriptionService,
        StringRedisTemplate stringRedisTemplate,
        CacheManager cacheManager
    ) {
        this.authorityRepository = authorityRepository;
        this.userRepository = userRepository;
        this.keycloakUserService = keycloakUserService;
        this.planRepository = planRepository;
        this.planService = planService;
        this.subscriptionService = subscriptionService;
        this.stringRedisTemplate = stringRedisTemplate;
        this.cacheManager = cacheManager;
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

        planService.findOne(managedUserVM.getPlanCode()); // If the plan does not exist then throw EntityNotFoundException.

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

    /**
     * Returns the user from an OAuth 2.0 login or resource server with JWT.
     * Synchronizes the user in the local repository.
     *
     * @param authToken the authentication token.
     * @return the user from the authentication.
     */
    @Transactional
    public UserDTO getUserFromAuthentication(AbstractAuthenticationToken authToken) {
        Map<String, Object> attributes;
        if (authToken instanceof OAuth2AuthenticationToken) {
            attributes = ((OAuth2AuthenticationToken) authToken).getPrincipal().getAttributes();
        } else if (authToken instanceof JwtAuthenticationToken) {
            attributes = ((JwtAuthenticationToken) authToken).getTokenAttributes();
        } else {
            throw new IllegalArgumentException("AuthenticationToken is not OAuth2 or JWT!");
        }

        String planCode = null;
        if (attributes.get("plan_code") != null) {
            planCode = attributes.get("plan_code").toString();
        } else {
            // should never happen.
            planCode = planRepository
                .findFirstByType(PlanType.MONTHLY)
                .map(Plan::getCode)
                .orElseThrow(() -> new EntityNotFoundException("Plan", "MONTHLY"));
        }

        User user = getUser(attributes);
        user.setAuthorities(
            authToken
                .getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .map(authority -> {
                    Authority auth = new Authority();
                    auth.setName(authority);
                    return auth;
                })
                .collect(Collectors.toSet())
        );

        User syncedUser = syncUserWithIdP(attributes, user);

        subscriptionService.createInitialSubscription(syncedUser, planCode);

        return new UserDTO(syncedUser);
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserWithRolesByLogin(String login) {
        return userRepository.findOneWithAuthoritiesByLogin(login);
    }

    /**
     * Gets a list of all the authorities.
     * @return a list of all the authorities.
     */
    @Transactional(readOnly = true)
    public List<String> getAuthorities() {
        return authorityRepository.findAll().stream().map(Authority::getName).toList();
    }

    /**
     * Update basic information (first name, last name, email, language) for the current user.
     *
     * @param firstName first name of user.
     * @param lastName  last name of user.
     * @param email     email id of user.
     */
    public void updateUser(String firstName, String lastName, String email) {
        SecurityUtils.getCurrentUserLogin()
            .flatMap(userRepository::findOneByLogin)
            .ifPresent(user -> {
                user.setFirstName(firstName);
                user.setLastName(lastName);
                if (email != null) {
                    user.setEmail(email.toLowerCase());
                }
                userRepository.save(user);
                this.clearUserCaches(user);
                LOG.debug("Changed Information for User: {}", user);
            });
    }

    private static User getUser(Map<String, Object> details) {
        User user = new User();
        Boolean activated = Boolean.TRUE;
        String sub = String.valueOf(details.get("sub"));
        String username = null;
        if (details.get("preferred_username") != null) {
            username = ((String) details.get("preferred_username")).toLowerCase();
        }
        // handle resource server JWT, where sub claim is email and uid is ID
        if (details.get("uid") != null) {
            user.setId((String) details.get("uid"));
            user.setLogin(sub);
        } else {
            user.setId(sub);
        }

        if (username != null) {
            user.setLogin(username);
        } else if (user.getLogin() == null) {
            user.setLogin(String.valueOf(user.getId()));
        }

        if (details.get("given_name") != null) {
            user.setFirstName((String) details.get("given_name"));
        } else if (details.get("name") != null) {
            user.setFirstName((String) details.get("name"));
        }
        if (details.get("family_name") != null) {
            user.setLastName((String) details.get("family_name"));
        }
        if (details.get("email_verified") != null) {
            activated = (Boolean) details.get("email_verified");
        }
        if (details.get("email") != null) {
            user.setEmail(((String) details.get("email")).toLowerCase());
        } else {
            user.setEmail(sub);
        }

        user.setActivated(activated);

        return user;
    }

    private User syncUserWithIdP(Map<String, Object> details, User user) {
        // save roles in to sync user roles between IdP and local database
        Collection<String> dbAuthorities = getAuthorities();
        Collection<String> userAuthorities = user.getAuthorities().stream().map(Authority::getName).toList();
        for (String authority : userAuthorities) {
            if (!dbAuthorities.contains(authority)) {
                LOG.debug("Saving Authority '{}' in local database", authority);
                Authority authorityToSave = new Authority();
                authorityToSave.setName(authority);
                authorityRepository.save(authorityToSave);
            }
        }
        // save account in to sync users between IdP and local database
        Optional<User> existingUser = userRepository.findOneByLogin(user.getLogin());
        if (existingUser.isPresent()) {
            User dbUser = userRepository.findById(existingUser.get().getId()).orElse(existingUser.get());
            // if IdP sends last updated information, use it to determine if an update should happen
            if (details.get("updated_at") != null) {
                Instant dbModifiedDate = dbUser.getLastModifiedDate();
                Instant idpModifiedDate;
                if (details.get("updated_at") instanceof Instant) {
                    idpModifiedDate = (Instant) details.get("updated_at");
                } else {
                    idpModifiedDate = Instant.ofEpochSecond((Integer) details.get("updated_at"));
                }
                if (idpModifiedDate.isAfter(dbModifiedDate)) {
                    LOG.debug("Updating user '{}' in local database", user.getLogin());
                    dbUser.setFirstName(user.getFirstName());
                    dbUser.setLastName(user.getLastName());
                    if (user.getEmail() != null) {
                        dbUser.setEmail(user.getEmail());
                    }
                    userRepository.save(dbUser);
                    this.clearUserCaches(dbUser);
                }
            } else {
                LOG.debug("Updating user '{}' in local database", user.getLogin());
                dbUser.setFirstName(user.getFirstName());
                dbUser.setLastName(user.getLastName());
                if (user.getEmail() != null) {
                    dbUser.setEmail(user.getEmail());
                }
                userRepository.save(dbUser);
                this.clearUserCaches(dbUser);
            }
            return dbUser;
        } else {
            LOG.debug("Saving user '{}' in local database", user.getLogin());
            User savedUser = userRepository.save(user);
            this.clearUserCaches(savedUser);
            this.clearUnverifiedUser(savedUser.getId());
            return savedUser;
        }
    }

    private void clearUserCaches(User user) {
        Objects.requireNonNull(cacheManager.getCache(UserRepository.USERS_BY_LOGIN_CACHE)).remove(user.getLogin());
        if (user.getEmail() != null) {
            Objects.requireNonNull(cacheManager.getCache(UserRepository.USERS_BY_EMAIL_CACHE)).remove(user.getEmail());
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
