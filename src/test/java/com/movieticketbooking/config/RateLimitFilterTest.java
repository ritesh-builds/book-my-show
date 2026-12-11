package com.movieticketbooking.config;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RateLimitFilterTest {

    @Test
    @SuppressWarnings("unchecked")
    void enforcesAuthRateLimitAndReturns429WithHeaders() throws Exception {
        ObjectProvider<StringRedisTemplate> emptyProvider = mock(ObjectProvider.class);
        when(emptyProvider.getIfAvailable()).thenReturn(null);

        RateLimitFilter filter = new RateLimitFilter(emptyProvider, true, 2, 5, 10);
        FilterChain chain = mock(FilterChain.class);

        for (int i = 0; i < 2; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/v1/auth/login");
            req.setRemoteAddr("10.0.0.42");
            MockHttpServletResponse res = new MockHttpServletResponse();
            filter.doFilter(req, res, chain);
            assertEquals(200, res.getStatus());
            assertEquals("2", res.getHeader("X-RateLimit-Limit"));
        }

        // 3rd request from same IP in same minute window must receive HTTP 429
        MockHttpServletRequest blockedReq = new MockHttpServletRequest("POST", "/api/v1/auth/login");
        blockedReq.setRemoteAddr("10.0.0.42");
        MockHttpServletResponse blockedRes = new MockHttpServletResponse();
        filter.doFilter(blockedReq, blockedRes, chain);

        assertEquals(429, blockedRes.getStatus());
        assertEquals("0", blockedRes.getHeader("X-RateLimit-Remaining"));
        assertNotNull(blockedRes.getHeader("Retry-After"));
        assertTrue(blockedRes.getContentAsString().contains("RATE_LIMIT_EXCEEDED"));
        verify(chain, times(2)).doFilter(any(), any());
    }

    @Test
    @SuppressWarnings("unchecked")
    void ignoresSpoofedXForwardedForByDefaultAndUsesRightmostHopWhenTrusted() throws Exception {
        ObjectProvider<StringRedisTemplate> emptyProvider = mock(ObjectProvider.class);
        when(emptyProvider.getIfAvailable()).thenReturn(null);

        // When trustProxyHeaders=false, changing X-Forwarded-For must NOT bypass remoteAddr limit
        RateLimitFilter strictFilter = new RateLimitFilter(emptyProvider, true, 1, 5, 10, false, 1);
        FilterChain chain = mock(FilterChain.class);

        MockHttpServletRequest r1 = new MockHttpServletRequest("POST", "/api/v1/auth/login");
        r1.setRemoteAddr("192.168.1.50");
        r1.addHeader("X-Forwarded-For", "1.1.1.1");
        MockHttpServletResponse res1 = new MockHttpServletResponse();
        strictFilter.doFilter(r1, res1, chain);
        assertEquals(200, res1.getStatus());

        MockHttpServletRequest r2 = new MockHttpServletRequest("POST", "/api/v1/auth/login");
        r2.setRemoteAddr("192.168.1.50");
        r2.addHeader("X-Forwarded-For", "2.2.2.2");
        MockHttpServletResponse res2 = new MockHttpServletResponse();
        strictFilter.doFilter(r2, res2, chain);
        assertEquals(429, res2.getStatus());

        // When trustProxyHeaders=true, rightmost proxy hop (203.0.113.9) is tracked even if leftmost changes
        RateLimitFilter proxyFilter = new RateLimitFilter(emptyProvider, true, 1, 5, 10, true, 1);
        MockHttpServletRequest p1 = new MockHttpServletRequest("POST", "/api/v1/auth/login");
        p1.addHeader("X-Forwarded-For", "9.9.9.9, 203.0.113.9");
        MockHttpServletResponse pres1 = new MockHttpServletResponse();
        proxyFilter.doFilter(p1, pres1, chain);
        assertEquals(200, pres1.getStatus());

        MockHttpServletRequest p2 = new MockHttpServletRequest("POST", "/api/v1/auth/login");
        p2.addHeader("X-Forwarded-For", "8.8.8.8, 203.0.113.9");
        MockHttpServletResponse pres2 = new MockHttpServletResponse();
        proxyFilter.doFilter(p2, pres2, chain);
        assertEquals(429, pres2.getStatus());
    }
}
