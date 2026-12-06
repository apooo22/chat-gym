package com.gymchat.adapter.in.rest.error;

import com.gymchat.contracts.model.Problem;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.MDC;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import tools.jackson.databind.json.JsonMapper;

/** Construcción de respuestas RFC 9457 con el esquema {@code Problem} del contrato (R-18). */
public final class ProblemResponses {

  public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
  static final String CORRELATION_ID_KEY = "correlationId";
  private static final String TYPE_PREFIX = "/problems/";
  private static final Pattern SAFE_CORRELATION_ID = Pattern.compile("[A-Za-z0-9._-]{1,64}");

  private ProblemResponses() {}

  /** Problema con el {@code type} {@code /problems/<code>}. */
  public static Problem problem(
      HttpStatusCode status, String code, String title, String detail, HttpServletRequest request) {
    return new Problem(TYPE_PREFIX + code, title, status.value())
        .detail(detail)
        .instance(request.getRequestURI())
        .correlationId(correlationId(request));
  }

  /** Escribe el problema directamente (filtros de seguridad, fuera de Spring MVC). */
  public static void write(HttpServletResponse response, Problem problem, JsonMapper jsonMapper)
      throws IOException {
    response.setStatus(problem.getStatus());
    response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
    response.setCharacterEncoding("UTF-8");
    jsonMapper.writeValue(response.getOutputStream(), problem);
  }

  /** Identificador de correlación vigente: MDC, cabecera válida o uno nuevo. */
  static String correlationId(HttpServletRequest request) {
    String fromMdc = MDC.get(CORRELATION_ID_KEY);
    if (fromMdc != null) {
      return fromMdc;
    }
    String fromHeader = request.getHeader(CORRELATION_ID_HEADER);
    if (fromHeader != null && SAFE_CORRELATION_ID.matcher(fromHeader).matches()) {
      return fromHeader;
    }
    return UUID.randomUUID().toString();
  }
}
