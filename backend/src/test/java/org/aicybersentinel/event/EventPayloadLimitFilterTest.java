package org.aicybersentinel.event;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class EventPayloadLimitFilterTest {
    private final EventPayloadLimitFilter filter = new EventPayloadLimitFilter();

    @Test
    void acceptsAnEventBodyAtTheConfiguredLimit() throws Exception {
        byte[] body = new byte[EventPayloadLimitFilter.MAX_SIGNED_REQUEST_BYTES];
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/events");
        request.setContent(body);
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(chain.getRequest()).isNotNull();
        assertThat(chain.getRequest().getInputStream().readAllBytes()).hasSize(body.length);
    }

    @Test
    void rejectsAnOversizedEventBodyBeforePassingItToMvc() throws Exception {
        byte[] body = new byte[EventPayloadLimitFilter.MAX_SIGNED_REQUEST_BYTES + 1];
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/events");
        request.setContent(body);
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(413);
        assertThat(response.getContentAsString(StandardCharsets.UTF_8)).contains("16 KiB");
        assertThat(chain.getRequest()).isNull();
    }

    @Test
    void rejectsOversizedChunkedBodyWithoutContentLength() throws Exception {
        byte[] body = new byte[EventPayloadLimitFilter.MAX_SIGNED_REQUEST_BYTES + 1];
        MockHttpServletRequest original = new MockHttpServletRequest("POST", "/api/v1/events");
        original.setContent(body);
        HttpServletRequest request = new HttpServletRequestWrapper(original) {
            @Override public int getContentLength() { return -1; }
            @Override public long getContentLengthLong() { return -1; }
        };
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(413);
        assertThat(chain.getRequest()).isNull();
    }

    @Test
    void appliesTheSameLimitToToolAuthorizationRequests() throws Exception {
        byte[] body = new byte[EventPayloadLimitFilter.MAX_SIGNED_REQUEST_BYTES + 1];
        MockHttpServletRequest request = new MockHttpServletRequest(
                "POST", "/api/v1/agents/123e4567-e89b-12d3-a456-426614174000/authorize");
        request.setContent(body);
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(413);
        assertThat(chain.getRequest()).isNull();
    }

    @Test
    void appliesTheAuthorizationLimitEvenWhenTheUnknownAgentPathSegmentIsLong() throws Exception {
        byte[] body = new byte[EventPayloadLimitFilter.MAX_SIGNED_REQUEST_BYTES + 1];
        String longAgentId = "x".repeat(65);
        MockHttpServletRequest request = new MockHttpServletRequest(
                "POST", "/api/v1/agents/" + longAgentId + "/authorize");
        request.setContent(body);
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(413);
        assertThat(chain.getRequest()).isNull();
    }

    @Test
    void doesNotApplyTheSignedRequestLimitToRegistrationEndpoint() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/agents");
        request.setContent("registration".getBytes(StandardCharsets.UTF_8));
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(chain.getRequest()).isSameAs(request);
    }
}
