package com.carrefour.kata.service.util;

import com.carrefour.kata.service.KeycloakUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.RedisKeyExpiredEvent;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

@Component
public class UserActivationTimeoutListener extends KeyExpirationEventMessageListener {

    private final KeycloakUserService keycloakUserService;

    private static final Logger LOG = LoggerFactory.getLogger(UserActivationTimeoutListener.class);

    public UserActivationTimeoutListener(
        RedisMessageListenerContainer listenerContainer,
        KeycloakUserService keycloakUserService
    ) {
        super(listenerContainer);
        this.keycloakUserService = keycloakUserService;
    }

    @EventListener
    public void handleRedisKeyExpiredEvent(RedisKeyExpiredEvent<byte[]> event) {
        try {
            String key = new String(event.getSource());
            if (key.startsWith("unverified_user:")) {
                String userId = key.split(":")[1];
                LOG.info(
                    "Activation time expired for user ID: {}. Deleting unverified account from Keycloak...",
                    userId
                );
                keycloakUserService.deleteUser(userId);
            }
        } catch (Exception e) {
            LOG.error("Error processing Redis key expiration for user cleanup", e);
        }
    }
}
