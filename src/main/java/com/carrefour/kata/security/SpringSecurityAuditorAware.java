package com.carrefour.kata.security;

import com.carrefour.kata.config.Constants;
import java.util.Optional;
import java.util.Optional;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Component;

@Component
public class SpringSecurityAuditorAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        return Optional.of(SecurityUtils.getCurrentUserLogin().orElse(Constants.SYSTEM));
    }
}
