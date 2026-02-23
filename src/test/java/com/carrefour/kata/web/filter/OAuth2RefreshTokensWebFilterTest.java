package com.carrefour.kata.web.filter;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;

class OAuth2RefreshTokensWebFilterTest {

    private OAuth2AuthorizedClientManager clientManager;
    private OAuth2AuthorizedClientRepository authorizedClientRepository;
    private ClientRegistrationRepository clientRegistrationRepository;
    private OAuth2RefreshTokensWebFilter filter;

    @BeforeEach
    void setUp() {
        clientManager = mock(OAuth2AuthorizedClientManager.class);
        authorizedClientRepository = mock(OAuth2AuthorizedClientRepository.class);
        clientRegistrationRepository = mock(ClientRegistrationRepository.class);
        filter = new OAuth2RefreshTokensWebFilter(
            clientManager,
            authorizedClientRepository,
            clientRegistrationRepository
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilter_shouldContinueChain_whenNotAuthenticated() throws ServletException, IOException {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(securityContext);

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        verifyNoInteractions(clientManager);
    }

    @Test
    void doFilter_shouldAuthorizeClient_whenAuthenticated() throws ServletException, IOException {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        OAuth2AuthenticationToken authentication = mock(OAuth2AuthenticationToken.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getAuthorizedClientRegistrationId()).thenReturn("client-id");
        when(authentication.getName()).thenReturn("user");

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        filter.doFilter(request, response, chain);

        verify(clientManager).authorize(any());
        verify(chain).doFilter(request, response);
    }
}
