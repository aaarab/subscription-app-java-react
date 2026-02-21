package com.carrefour.kata.security;

import com.carrefour.kata.config.Constants;
import java.util.Optional;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

@Component
public class SpringSecurityAuditorAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        // TODO: use the authenticated login instead.
        return Optional.of(Constants.SYSTEM);
    }
}
