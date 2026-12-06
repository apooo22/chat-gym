package com.gymchat.bootstrap.observability;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class CorrelationIdFilterTest {

  private final CorrelationIdFilter filter = new CorrelationIdFilter();

  private String run(MockHttpServletRequest request, MockHttpServletResponse response)
      throws Exception {
    AtomicReference<String> duringRequest = new AtomicReference<>();
    filter.doFilter(
        request, response, (req, res) -> duringRequest.set(MDC.get(CorrelationIdFilter.MDC_KEY)));
    assertThat(MDC.get(CorrelationIdFilter.MDC_KEY)).isNull();
    return duringRequest.get();
  }

  @Test
  void reusesAValidIncomingCorrelationId() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader(CorrelationIdFilter.HEADER, "corr-1");
    MockHttpServletResponse response = new MockHttpServletResponse();

    assertThat(run(request, response)).isEqualTo("corr-1");
    assertThat(response.getHeader(CorrelationIdFilter.HEADER)).isEqualTo("corr-1");
  }

  @Test
  void generatesOneWhenMissingOrUnsafe() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader(CorrelationIdFilter.HEADER, "<script>\nalert(1)");
    MockHttpServletResponse response = new MockHttpServletResponse();

    String generated = run(request, response);

    assertThat(generated).hasSize(36).doesNotContain("script");
    assertThat(response.getHeader(CorrelationIdFilter.HEADER)).isEqualTo(generated);
  }
}
