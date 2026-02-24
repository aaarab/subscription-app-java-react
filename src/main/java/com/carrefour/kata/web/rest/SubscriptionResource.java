package com.carrefour.kata.web.rest;

import com.carrefour.kata.domain.Subscription;
import com.carrefour.kata.domain.User;
import com.carrefour.kata.repository.SubscriptionRepository;
import com.carrefour.kata.repository.UserRepository;
import com.carrefour.kata.security.SecurityUtils;
import com.carrefour.kata.service.SubscriptionService;
import com.carrefour.kata.service.dto.SubscriptionDTO;
import com.carrefour.kata.service.mapper.SubscriptionMapper;
import com.carrefour.kata.web.rest.errors.EntityNotFoundException;
import jakarta.validation.Valid;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class SubscriptionResource {

    private final Logger log = LoggerFactory.getLogger(SubscriptionResource.class);

    private final SubscriptionRepository subscriptionRepository;

    private final SubscriptionMapper subscriptionMapper;

    private final SubscriptionService subscriptionService;

    private final UserRepository userRepository;

    public SubscriptionResource(
        SubscriptionRepository subscriptionRepository,
        SubscriptionMapper subscriptionMapper,
        SubscriptionService subscriptionService,
        UserRepository userRepository
    ) {
        this.subscriptionRepository = subscriptionRepository;
        this.subscriptionMapper = subscriptionMapper;
        this.subscriptionService = subscriptionService;
        this.userRepository = userRepository;
    }

    @PostMapping("/subscriptions")
    public ResponseEntity<SubscriptionDTO> createSubscription(@Valid @RequestBody SubscriptionDTO subscriptionDTO)
        throws URISyntaxException {
        log.debug("REST request to save Subscription : {}", subscriptionDTO);
        if (subscriptionDTO.getId() != null) {
            throw new IllegalArgumentException("A new subscription cannot already have an ID");
        }
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
            new RuntimeException("Current user login not found")
        );
        SubscriptionDTO result = subscriptionService.createSubscription(subscriptionDTO, login);

        return ResponseEntity.created(new URI("/api/subscriptions/" + result.getId())).body(result);
    }

    @GetMapping("/subscriptions")
    public ResponseEntity<List<SubscriptionDTO>> getAllSubscriptions(Pageable pageable) {
        log.debug("REST request to get a page of Subscriptions");
        Page<Subscription> page = subscriptionRepository.findAll(pageable);
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Total-Count", Long.toString(page.getTotalElements()));
        return ResponseEntity.ok().headers(headers).body(page.map(subscriptionMapper::toDto).getContent());
    }

    @PostMapping("/subscriptions/change-plan")
    public ResponseEntity<Void> changePlan(@RequestBody ChangePlanRequest changePlanRequest) {
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
            new RuntimeException("Current user login not found")
        );
        User user = userRepository.findOneByLogin(login).orElseThrow(() -> new EntityNotFoundException("User", login));
        subscriptionService.changePlan(user, changePlanRequest.getPlanCode());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/subscriptions/cancel")
    public ResponseEntity<Void> cancelSubscription() {
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow(() ->
            new RuntimeException("Current user login not found")
        );
        User user = userRepository.findOneByLogin(login).orElseThrow(() -> new EntityNotFoundException("User", login));
        subscriptionService.cancelSubscription(user);
        return ResponseEntity.ok().build();
    }

    public static class ChangePlanRequest {

        private String planCode;

        public String getPlanCode() {
            return planCode;
        }

        public void setPlanCode(String planCode) {
            this.planCode = planCode;
        }
    }
}
