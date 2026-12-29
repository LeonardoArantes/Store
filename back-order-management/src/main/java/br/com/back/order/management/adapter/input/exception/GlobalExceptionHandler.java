package br.com.back.order.management.adapter.input.exception;

import br.com.back.order.management.core.exception.ErrorCode;
import br.com.back.order.management.core.exception.InvalidOrderEventException;
import br.com.back.order.management.core.exception.InvalidOrderTransitionException;
import br.com.back.order.management.core.exception.OrderManagementException;
import br.com.back.order.management.core.exception.OrderNotFoundException;
import br.com.back.order.management.core.exception.ReceivedItemsMismatchException;
import br.com.back.order.management.core.exception.StockMessagePublicationException;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        List<ErrorDetail> errors = exception.getBindingResult().getFieldErrors().stream()
                .sorted(Comparator.comparing(FieldError::getField))
                .map(error -> new ErrorDetail(error.getField(), error.getDefaultMessage()))
                .toList();
        return ResponseEntity.badRequest().body(new ErrorResponse(errors));
    }

    @ExceptionHandler(InvalidOrderEventException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(InvalidOrderEventException exception) {
        return response(HttpStatus.BAD_REQUEST, "request", exception);
    }

    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<ErrorResponse> handleUnreadableRequest(RuntimeException exception) {
        return response(HttpStatus.BAD_REQUEST, "request", ErrorCode.INVALID_REQUEST_BODY);
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(OrderNotFoundException exception) {
        return response(HttpStatus.NOT_FOUND, "orderId", exception);
    }

    @ExceptionHandler(InvalidOrderTransitionException.class)
    public ResponseEntity<ErrorResponse> handleConflict(InvalidOrderTransitionException exception) {
        return response(HttpStatus.CONFLICT, "eventType", exception);
    }

    @ExceptionHandler(ReceivedItemsMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMismatch(ReceivedItemsMismatchException exception) {
        return response(HttpStatus.UNPROCESSABLE_ENTITY, "items", exception);
    }

    @ExceptionHandler(StockMessagePublicationException.class)
    public ResponseEntity<ErrorResponse> handlePublishFailure(StockMessagePublicationException exception) {
        return response(HttpStatus.SERVICE_UNAVAILABLE, "eventType", exception);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataConflict(RuntimeException exception) {
        if (hasMissingProductSkuConstraint(exception)) {
            return response(HttpStatus.NOT_FOUND, "items.sku", ErrorCode.SKU_NOT_FOUND);
        }
        return response(HttpStatus.CONFLICT, "order", ErrorCode.DATABASE_CONSTRAINT_VIOLATION);
    }

    private boolean hasMissingProductSkuConstraint(Throwable exception) {
        Throwable current = exception;
        while (current != null) {
            if (current instanceof SQLException sqlException
                    && "23503".equals(sqlException.getSQLState())
                    && sqlException.getMessage() != null
                    && sqlException.getMessage().contains("fk_order_items_product_sku")) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private ResponseEntity<ErrorResponse> response(HttpStatus status, String field, OrderManagementException exception) {
        return response(status, field, exception.getCode(), exception.getArguments());
    }

    private ResponseEntity<ErrorResponse> response(HttpStatus status, String field, String code, Object... arguments) {
        String message = messageSource.getMessage(code, arguments, Locale.ENGLISH);
        return ResponseEntity.status(status).body(new ErrorResponse(List.of(new ErrorDetail(field, message))));
    }

    public record ErrorResponse(List<ErrorDetail> errors) { }
    public record ErrorDetail(String field, String message) { }
}
