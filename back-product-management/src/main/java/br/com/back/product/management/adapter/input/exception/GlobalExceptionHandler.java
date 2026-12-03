package br.com.back.product.management.adapter.input.exception;

import br.com.back.product.management.adapter.input.controller.dto.response.errorResponse.ErrorResponse;
import br.com.back.product.management.adapter.input.controller.dto.response.errorResponse.Errors;
import br.com.back.product.management.core.exception.DuplicateSkuException;
import br.com.back.product.management.core.exception.ProductNotFoundException;
import br.com.back.product.management.port.output.LoggerOutputPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final LoggerOutputPort logger;

    public GlobalExceptionHandler(LoggerOutputPort logger) {
        this.logger = logger;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException exception) {

        List<Errors> erros = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> new Errors(
                        fieldError.getField(),
                        fieldError.getDefaultMessage()
                ))
                .toList();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(erros));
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
