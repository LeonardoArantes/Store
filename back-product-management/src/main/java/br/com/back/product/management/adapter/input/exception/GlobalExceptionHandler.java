package br.com.back.product.management.adapter.input.exception;

import br.com.back.product.management.adapter.input.controller.dto.response.errorResponse.ErrorResponse;
import br.com.back.product.management.adapter.input.controller.dto.response.errorResponse.Errors;
import br.com.back.product.management.core.exception.DuplicateSkuException;
import br.com.back.product.management.core.exception.ProductNotFoundException;
import br.com.back.product.management.core.exception.ProductAlreadyInRequestedStateException;
import br.com.back.product.management.port.output.LoggerOutputPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.context.MessageSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tools.jackson.databind.exc.InvalidFormatException;

import java.util.List;
import java.math.BigDecimal;
import java.util.Locale;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String ONLY_NUMBERS_ALLOWED = "0026";
    private static final String INVALID_REQUEST_BODY = "0027";
    private static final String NOT_APPLICABLE = "n/a";

    private final MessageSource messageSource;

    private final LoggerOutputPort logger;

    @Autowired
    public GlobalExceptionHandler(LoggerOutputPort logger, MessageSource messageSource) {
        this.logger = logger;
        this.messageSource = messageSource;
    }

    public GlobalExceptionHandler(LoggerOutputPort logger) {
        this(logger, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException exception) {

        List<Errors> erros = listingErrors(exception);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(erros));
    }

    private List<Errors> listingErrors(MethodArgumentNotValidException exception) {
        return exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> new Errors(
                        fieldError.getField(),
                        fieldError.getDefaultMessage().replace("{}", fieldError.getField())
                ))
                .toList();
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException exception) {
        InvalidFormatException invalidFormatException = findInvalidBigDecimalFormat(exception);
        if (isInvalidFormatException(invalidFormatException)) {
            return determineError(
                    NOT_APPLICABLE,
                    INVALID_REQUEST_BODY);
        }
        return determineError(
                getField(invalidFormatException),
                ONLY_NUMBERS_ALLOWED);
    }

    private boolean isInvalidFormatException(InvalidFormatException invalidFormatException){
        return invalidFormatException == null || invalidFormatException.getPath().isEmpty();
    }

    private ResponseEntity<ErrorResponse> determineError(String field, String code) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(List.of(new Errors(
                        field,
                        messageSource.getMessage(code, null, Locale.ENGLISH)
                ))));
    }

    private String getField(InvalidFormatException exception) {
        return exception.getPath()
                .getLast()
                .getPropertyName();
    }

    private InvalidFormatException findInvalidBigDecimalFormat(Throwable exception) {
        Throwable cause = exception;
        while (cause != null) {
            InvalidFormatException invalidFormat = checkInvalidFormatException(cause);
            if ( invalidFormat != null) {
                return invalidFormat;
            }
            cause = cause.getCause();
        }
        return null;
    }

    private InvalidFormatException checkInvalidFormatException(Throwable cause){
        if(cause instanceof InvalidFormatException invalidFormatException
                && BigDecimal.class.equals(invalidFormatException.getTargetType())) {
            return invalidFormatException;
        }
        return null;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(ConstraintViolationException exception) {
        List<Errors> errors = exception.getConstraintViolations().stream()
                .map(violation -> {
                    String path = violation.getPropertyPath().toString();
                    String field = path.substring(path.lastIndexOf('.') + 1);
                    return new Errors(field, violation.getMessage().replace("{}", field));
                })
                .toList();
        return ResponseEntity.badRequest().body(new ErrorResponse(errors));
    }

    @ExceptionHandler(ProductAlreadyInRequestedStateException.class)
    public ResponseEntity<ErrorResponse> handleProductAlreadyInRequestedState(
            ProductAlreadyInRequestedStateException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(List.of(new Errors("n/a", exception.getMessage()))));
    }

    @ExceptionHandler(DuplicateSkuException.class)
    public ResponseEntity<Errors> handleDuplicateSkuException(DuplicateSkuException exception) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new Errors("sku", "SKU already exists."));
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleProductNotFoundException(ProductNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(List.of(new Errors("n/a", exception.getMessage()))));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(Exception exception) {
        logger.error("Error processing the request.", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(List.of(new Errors("n/a", "Error processing the request."))));
    }
}
