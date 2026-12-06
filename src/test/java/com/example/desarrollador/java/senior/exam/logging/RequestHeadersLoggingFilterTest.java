package com.example.desarrollador.java.senior.exam.logging;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class RequestHeadersLoggingFilterTest {
    private final RequestHeadersLoggingFilter filter = new RequestHeadersLoggingFilter();
    private final Logger logger = (Logger) LoggerFactory.getLogger(RequestHeadersLoggingFilter.class);
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void attachAppender() {
        appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
    }

    @AfterEach
    void detachAppender() {
        logger.detachAppender(appender);
        MDC.clear();
    }

    @Test
    void logsAllowlistedHeadersAndRedactsAuthorization() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/employees");
        request.addHeader("X-Request-Id", "req-123");
        request.addHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        request.addHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
        request.addHeader(HttpHeaders.USER_AGENT, "JUnit");
        request.addHeader(HttpHeaders.AUTHORIZATION, "Basic dXNlcjpwYXNz");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> requestIdInChain = new AtomicReference<>();

        filter.doFilter(request, response, (req, res) -> requestIdInChain.set(MDC.get("requestId")));

        assertThat(response.getHeader("X-Request-Id")).isEqualTo("req-123");
        assertThat(requestIdInChain.get()).isEqualTo("req-123");
        assertThat(MDC.get("requestId")).isNull();

        String message = appender.list.get(0).getFormattedMessage();
        assertThat(message)
                .contains("requestId=req-123")
                .contains("contentType=application/json")
                .contains("accept=application/json")
                .contains("userAgent=JUnit")
                .contains("authorization=present")
                .doesNotContain("dXNlcjpwYXNz")
                .doesNotContain("Basic");
    }

    @Test
    void generatesRequestIdWhenIncomingValueIsUnsafe() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/employees");
        request.addHeader("X-Request-Id", "bad value");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        String requestId = response.getHeader("X-Request-Id");
        assertThat(requestId).isNotEqualTo("bad value");
        assertThatCode(() -> UUID.fromString(requestId)).doesNotThrowAnyException();
        assertThat(appender.list.get(0).getFormattedMessage())
                .contains("requestId=" + requestId)
                .contains("authorization=absent");
    }
}