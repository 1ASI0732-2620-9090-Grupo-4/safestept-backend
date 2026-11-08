package com.safestep.platform.shared.interfaces.rest;

import com.safestep.platform.shared.application.result.ApplicationError;
import com.safestep.platform.shared.interfaces.rest.transform.ErrorResponseAssembler;
import java.text.MessageFormat;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import org.jspecify.annotations.NullMarked;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Global exception handler for REST API. Provides centralized exception handling for the entire
 * application, ensuring all unhandled exceptions are translated to consistent HTTP responses via
 * the shared error assembly pattern.
 */
@RestControllerAdvice
@NullMarked
public class GlobalExceptionHandler {
  private static final String REQUEST_VALIDATION_FAILED = "Request validation failed";
  private static final String REQUEST_VALIDATION_FAILED_KEY = "validation.request.failed";

  private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);
  private static final String MESSAGES_BASENAME = "messages";

  /**
   * Handles validation exceptions from Spring's request body validation. Maps validation failure to
   * a standardized error response.
   *
   * @param ex the validation exception from @Valid binding
   * @return error response with BAD_REQUEST status
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
    var fieldErrors = ex.getBindingResult().getFieldErrors();
    var validationPrefix = resolveMessageOrDefault("validation.field.prefix", "Field");
    var errorDetails =
        fieldErrors.isEmpty()
            ? resolveMessageOrDefault(REQUEST_VALIDATION_FAILED_KEY, REQUEST_VALIDATION_FAILED)
            : fieldErrors.stream()
                .map(
                    error ->
                        "%s %s: %s"
                            .formatted(
                                validationPrefix, error.getField(), error.getDefaultMessage()))
                .reduce((a, b) -> a + "; " + b)
                .orElse(
                    resolveMessageOrDefault(
                        REQUEST_VALIDATION_FAILED_KEY, REQUEST_VALIDATION_FAILED));

    var applicationError = ApplicationError.validationError("request-body", errorDetails);
    return ErrorResponseAssembler.toErrorResponseFromApplicationError(applicationError);
  }

  /**
   * Handles invalid request arguments such as malformed UUID path or payload values.
   *
   * @param ex the illegal argument exception
   * @return error response with BAD_REQUEST status
   */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Object> handleIllegalArgumentException(IllegalArgumentException ex) {
    var applicationError =
        ApplicationError.validationError(
            resolveMessageOrDefault("validation.request.argument", "request-argument"),
            ex.getMessage() != null
                ? ex.getMessage()
                : resolveMessageOrDefault(
                    REQUEST_VALIDATION_FAILED_KEY, REQUEST_VALIDATION_FAILED));
    return ErrorResponseAssembler.toErrorResponseFromApplicationError(applicationError);
  }

  /**
   * Handles request bodies that cannot be read, such as malformed JSON. The parser message is not
   * returned because it can expose internal details.
   *
   * @param ex the unreadable message exception
   * @return error response with BAD_REQUEST status
   */
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
    var applicationError =
        ApplicationError.validationError(
            "request-body",
            resolveMessageOrDefault(
                "validation.request.unreadable", "Malformed or unreadable request body"));
    return ErrorResponseAssembler.toErrorResponseFromApplicationError(applicationError);
  }

  /** Translates the handled exception into an error response. */
  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<Object> handleAccessDeniedException(AccessDeniedException ex) {
    var applicationError =
        ApplicationError.forbidden(
            "resource", ex.getMessage() != null ? ex.getMessage() : "Insufficient permissions");
    return ErrorResponseAssembler.toErrorResponseFromApplicationError(applicationError);
  }

  /**
   * Handles unexpected runtime exceptions not caught by specific handlers. Maps to a generic
   * unexpected error response.
   *
   * @param ex the unhandled runtime exception
   * @return error response with INTERNAL_SERVER_ERROR status
   */
  @ExceptionHandler(RuntimeException.class)
  public ResponseEntity<Object> handleRuntimeException(RuntimeException ex) {
    LOGGER.error("Unexpected runtime exception", ex);
    var applicationError =
        ApplicationError.unexpected(
            resolveMessageOrDefault("error.unexpected.context", "global-exception-handler"),
            ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred");
    return ErrorResponseAssembler.toErrorResponseFromApplicationError(applicationError);
  }

  /**
   * Handles all other exceptions not matched by specific handlers. Provides a final fallback for
   * any unexpected exception type.
   *
   * @param ex the exception
   * @return error response with INTERNAL_SERVER_ERROR status
   */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<Object> handleException(Exception ex) {
    LOGGER.error("Unexpected exception", ex);
    var applicationError =
        ApplicationError.unexpected(
            resolveMessageOrDefault("error.unexpected.context", "global-exception-handler"),
            ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred");
    return ErrorResponseAssembler.toErrorResponseFromApplicationError(applicationError);
  }

  private String resolveMessageOrDefault(String key, String defaultValue, Object... args) {
    try {
      var bundle = ResourceBundle.getBundle(MESSAGES_BASENAME, LocaleContextHolder.getLocale());
      if (!bundle.containsKey(key)) {
        return defaultValue;
      }
      return MessageFormat.format(bundle.getString(key), args);
    } catch (MissingResourceException ex) {
      return defaultValue;
    }
  }
}
