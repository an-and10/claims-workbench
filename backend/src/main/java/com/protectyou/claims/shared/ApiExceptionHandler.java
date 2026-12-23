package com.protectyou.claims.shared;

import com.protectyou.claims.shared.ApiError.Code;
import com.protectyou.claims.shared.ApiError.InvalidField;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.tomcat.util.http.InvalidParameterException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Turns every failure into an {@link ApiError}. The parent class recognises Spring's own exceptions. */
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String INVALID_VALUES = "Some values are not valid. Correct them and try again.";
    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<InvalidField> fieldErrors = exception.getFieldErrors().stream()
                .map(error -> new InvalidField(error.getField(), messageFor(error)))
                .toList();
        ApiError body = new ApiError(Code.INVALID_INPUT, INVALID_VALUES, fieldErrors);
        return handleExceptionInternal(exception, body, headers, status, request);
    }

    /** Every exception the parent class handles ends here, without an ApiError unless we made one above. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (status.is5xxServerError()) {
            return handleUnexpected(exception);
        }
        Object error = body instanceof ApiError ? body : errorFor(status);
        return super.handleExceptionInternal(exception, error, headers, status, request);
    }

    /** Always JSON, even if the caller asks for HTML. Otherwise the server's own error page and logging take over. */
    @Override
    protected ResponseEntity<Object> createResponseEntity(
            Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return ResponseEntity.status(status).headers(headers).contentType(MediaType.APPLICATION_JSON).body(body);
    }

    @ExceptionHandler
    ResponseEntity<Object> handleNotFound(NotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_JSON).body(
                new ApiError(Code.NOT_FOUND, exception.getMessage(), List.of()));
    }

    @ExceptionHandler
    ResponseEntity<Object> handleInvalidInput(InvalidInputException exception) {
        InvalidField fieldError = new InvalidField(exception.getField(), exception.getMessage());
        return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(
                new ApiError(Code.INVALID_INPUT, INVALID_VALUES, List.of(fieldError)));
    }

    @ExceptionHandler
    ResponseEntity<Object> handleMoveNotAllowed(MoveNotAllowedException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON).body(
                new ApiError(Code.MOVE_NOT_ALLOWED, exception.getMessage(), List.of()));
    }

    /** The second exception is how the database layer reports two changes at the same moment. */
    @ExceptionHandler({ClaimChangedException.class, OptimisticLockingFailureException.class})
    ResponseEntity<Object> handleClaimChanged() {
        return ResponseEntity.status(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON).body(
                new ApiError(Code.CLAIM_CHANGED, "This claim has changed since you opened it. "
                        + "Check the latest details, then decide again.", List.of()));
    }

    /** The address is badly encoded, such as "search=100%". Not logged: it may contain a claimant's name. */
    @ExceptionHandler
    ResponseEntity<Object> handleUnreadableAddress(InvalidParameterException exception) {
        return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(errorFor(HttpStatus.BAD_REQUEST));
    }

    @ExceptionHandler
    ResponseEntity<Object> handleUnexpected(Exception exception) {
        log.error("Request failed unexpectedly", exception);
        return ResponseEntity.internalServerError().contentType(MediaType.APPLICATION_JSON).body(
                new ApiError(Code.UNEXPECTED, "Something went wrong on our side. Please try again.", List.of()));
    }

    private static ApiError errorFor(HttpStatusCode status) {
        return status.isSameCodeAs(HttpStatus.NOT_FOUND)
                ? new ApiError(Code.NOT_FOUND, "We could not find what you asked for.", List.of())
                : new ApiError(Code.INVALID_INPUT, "We could not understand this request.", List.of());
    }

    private static String messageFor(FieldError error) {
        if (!error.isBindingFailure()) {
            return error.getDefaultMessage();
        }
        Class<?> expectedType = error.unwrap(TypeMismatchException.class).getRequiredType();
        if (expectedType != null && expectedType.isEnum()) {
            return "Use one of: " + Arrays.stream(expectedType.getEnumConstants())
                    .map(Object::toString)
                    .collect(Collectors.joining(", ")) + ".";
        }
        return "Enter a whole number.";
    }
}
