package com.gymchat.adapter.in.rest.error;

import com.gymchat.contracts.model.Problem;
import com.gymchat.domain.shared.ConversationNotWritableException;
import com.gymchat.domain.shared.DomainException;
import com.gymchat.domain.shared.ForbiddenException;
import com.gymchat.domain.shared.InvalidAttachmentException;
import com.gymchat.domain.shared.InvalidValueException;
import com.gymchat.domain.shared.NotFoundException;
import com.gymchat.domain.shared.PairNotAllowedException;
import com.gymchat.domain.shared.RateLimitedException;
import com.gymchat.domain.shared.UserBlockedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** T033: traduce los errores a RFC 9457 con los {@code type} de R-18. */
@RestControllerAdvice(basePackages = "com.gymchat.adapter.in.rest")
public class ProblemDetailsAdvice {

  private static final Logger LOG = LoggerFactory.getLogger(ProblemDetailsAdvice.class);
  private static final HttpStatusCode UNPROCESSABLE = HttpStatusCode.valueOf(422);

  @ExceptionHandler(DomainException.class)
  ResponseEntity<Problem> handleDomain(DomainException error, HttpServletRequest request) {
    HttpStatusCode status = statusOf(error);
    return respond(
        ProblemResponses.problem(
            status, error.code(), titleOf(status), error.getMessage(), request));
  }

  @ExceptionHandler({
    MethodArgumentNotValidException.class,
    HandlerMethodValidationException.class,
    ConstraintViolationException.class,
    HttpMessageNotReadableException.class,
    MissingServletRequestParameterException.class,
    MethodArgumentTypeMismatchException.class
  })
  ResponseEntity<Problem> handleInvalidRequest(Exception error, HttpServletRequest request) {
    return respond(
        ProblemResponses.problem(
            HttpStatus.BAD_REQUEST,
            "invalid-value",
            "Petición inválida",
            "La petición no cumple el contrato de la API",
            request));
  }

  @ExceptionHandler(Exception.class)
  ResponseEntity<Problem> handleUnexpected(Exception error, HttpServletRequest request) {
    if (error instanceof ErrorResponse response) {
      HttpStatusCode status = response.getStatusCode();
      String code = status.value() == 404 ? "not-found" : "request-rejected";
      return respond(
          ProblemResponses.problem(
              status, code, titleOf(status), "La petición no puede atenderse", request));
    }
    LOG.error("Error no controlado en {}", request.getRequestURI(), error);
    return respond(
        ProblemResponses.problem(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "internal-error",
            "Error interno",
            "Ocurrió un error inesperado",
            request));
  }

  static HttpStatusCode statusOf(DomainException error) {
    return switch (error) {
      case InvalidValueException _ -> HttpStatus.BAD_REQUEST;
      case ForbiddenException _, UserBlockedException _ -> HttpStatus.FORBIDDEN;
      case NotFoundException _ -> HttpStatus.NOT_FOUND;
      case PairNotAllowedException _, InvalidAttachmentException _ -> UNPROCESSABLE;
      case ConversationNotWritableException _ -> HttpStatus.CONFLICT;
      case RateLimitedException _ -> HttpStatus.TOO_MANY_REQUESTS;
    };
  }

  private static String titleOf(HttpStatusCode status) {
    HttpStatus known = HttpStatus.resolve(status.value());
    return known == null ? "Error" : known.getReasonPhrase();
  }

  private static ResponseEntity<Problem> respond(Problem problem) {
    return ResponseEntity.status(problem.getStatus())
        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
        .body(problem);
  }
}
