package com.carrefour.kata.web.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class SpaWebFilterTest {

    private SpaWebFilter spaWebFilter;

    @BeforeEach
    void setUp() {
        spaWebFilter = new SpaWebFilter();
    }

    @Test
    void doFilter_shouldForwardToIndexHtml_whenPathIsRoot() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        spaWebFilter.doFilter(request, response, filterChain);

        assertThat(response.getForwardedUrl()).isEqualTo("/index.html");
        verify(filterChain, never()).doFilter(request, response);
    }

    @Test
    void doFilter_shouldForwardToIndexHtml_whenPathIsRoute() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/some/route");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        spaWebFilter.doFilter(request, response, filterChain);

        assertThat(response.getForwardedUrl()).isEqualTo("/index.html");
        verify(filterChain, never()).doFilter(request, response);
    }

    @Test
    void doFilter_shouldChain_whenPathIsApi() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        spaWebFilter.doFilter(request, response, filterChain);

        assertThat(response.getForwardedUrl()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilter_shouldChain_whenPathIsLogin() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/login");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        spaWebFilter.doFilter(request, response, filterChain);

        assertThat(response.getForwardedUrl()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilter_shouldChain_whenPathHasExtension() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/app.js");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        spaWebFilter.doFilter(request, response, filterChain);

        assertThat(response.getForwardedUrl()).isNull();
        verify(filterChain).doFilter(request, response);
    }
}
