package com.carrefour.kata.web.rest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.carrefour.kata.domain.Subscription;
import com.carrefour.kata.domain.User;
import com.carrefour.kata.domain.enumerations.SubscriptionStatus;
import com.carrefour.kata.repository.SubscriptionRepository;
import com.carrefour.kata.repository.UserRepository;
import com.carrefour.kata.service.SubscriptionService;
import com.carrefour.kata.service.dto.SubscriptionDTO;
import com.carrefour.kata.service.mapper.SubscriptionMapper;
import com.carrefour.kata.web.rest.errors.ExceptionTranslator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class SubscriptionResourceTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private SubscriptionMapper subscriptionMapper;

    @Mock
    private SubscriptionService subscriptionService;

    @Mock
    private UserRepository userRepository;

    private MockMvc restSubscriptionMockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @BeforeEach
    public void setup() {
        SubscriptionResource subscriptionResource = new SubscriptionResource(
            subscriptionRepository,
            subscriptionMapper,
            subscriptionService,
            userRepository
        );
        this.restSubscriptionMockMvc = MockMvcBuilders.standaloneSetup(subscriptionResource)
            .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
            .setControllerAdvice(new ExceptionTranslator())
            .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
            .build();

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("user", "password")
        );
    }

    @Test
    void createSubscription_shouldCreateSubscription() throws Exception {
        SubscriptionDTO subscriptionDTO = new SubscriptionDTO();
        subscriptionDTO.setPlanCode("MONTHLY");

        SubscriptionDTO resultDTO = new SubscriptionDTO();
        resultDTO.setId(1L);
        resultDTO.setPlanCode("MONTHLY");

        when(subscriptionService.createSubscription(any(SubscriptionDTO.class), anyString())).thenReturn(resultDTO);

        restSubscriptionMockMvc
            .perform(
                post("/api/subscriptions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(subscriptionDTO))
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.planCode").value("MONTHLY"));
    }

    @Test
    void createSubscription_shouldFail_whenIdIsPresent() throws Exception {
        SubscriptionDTO subscriptionDTO = new SubscriptionDTO();
        subscriptionDTO.setId(1L);
        subscriptionDTO.setPlanCode("MONTHLY");

        restSubscriptionMockMvc
            .perform(
                post("/api/subscriptions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(subscriptionDTO))
            )
            .andExpect(status().isBadRequest());
    }

    @Test
    void getAllSubscriptions_shouldReturnList() throws Exception {
        Subscription subscription = new Subscription();
        subscription.setId(1L);
        SubscriptionDTO subscriptionDTO = new SubscriptionDTO();
        subscriptionDTO.setId(1L);

        when(subscriptionRepository.findAll(any(Pageable.class))).thenReturn(
            new PageImpl<>(Collections.singletonList(subscription))
        );
        when(subscriptionMapper.toDto(any(Subscription.class))).thenReturn(subscriptionDTO);

        restSubscriptionMockMvc
            .perform(get("/api/subscriptions"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.[*].id").value(1));
    }

    @Test
    void changePlan_shouldCallService() throws Exception {
        SubscriptionResource.ChangePlanRequest request = new SubscriptionResource.ChangePlanRequest();
        request.setPlanCode("ANNUAL");

        User user = new User();
        user.setLogin("user");

        when(userRepository.findOneByLogin("user")).thenReturn(Optional.of(user));

        restSubscriptionMockMvc
            .perform(
                post("/api/subscriptions/change-plan")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsBytes(request))
            )
            .andExpect(status().isOk());

        verify(subscriptionService).changePlan(user, "ANNUAL");
    }

    @Test
    void cancelSubscription_shouldCallService() throws Exception {
        User user = new User();
        user.setLogin("user");
        when(userRepository.findOneByLogin("user")).thenReturn(Optional.of(user));

        restSubscriptionMockMvc.perform(post("/api/subscriptions/cancel")).andExpect(status().isOk());

        verify(subscriptionService).cancelSubscription(user);
    }
}
