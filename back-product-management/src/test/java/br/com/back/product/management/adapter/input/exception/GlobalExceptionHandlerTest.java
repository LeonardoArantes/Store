package br.com.back.product.management.adapter.input.exception;

import br.com.back.product.management.adapter.input.controller.dto.response.errorResponse.ErrorResponse;
import br.com.back.product.management.adapter.input.controller.dto.response.errorResponse.Errors;
import br.com.back.product.management.core.exception.DuplicateSkuException;
import br.com.back.product.management.core.exception.ProductNotFoundException;
import br.com.back.product.management.port.output.LoggerOutputPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @Mock
    private LoggerOutputPort logger;

    @Mock
    private BindingResult bindingResult;

    @Mock
    private MethodArgumentNotValidException validationException;

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler(logger);
    }

    @Test
    void returnsValidationErrorsWithBadRequest() {
        var fieldError = new FieldError("productRequest", "sku", "SKU is required.");
        given(validationException.getBindingResult()).willReturn(bindingResult);
        given(bindingResult.getFieldErrors()).willReturn(List.of(fieldError));

        var response = handler.handleValidationException(validationException);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(new ErrorResponse(List.of(new Errors("sku", "SKU is required."))), response.getBody());
    }

    @Test
    void returnsConflictForDuplicateSku() {
        var response = handler.handleDuplicateSkuException(new DuplicateSkuException("SKU-001"));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(new Errors("sku", "SKU already exists."), response.getBody());
    }

    @Test
    void returnsNotFoundForMissingProducts() {
        var response = handler.handleProductNotFoundException(new ProductNotFoundException("Products not found."));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(new ErrorResponse(List.of(new Errors("n/a", "Products not found."))), response.getBody());
    }

    @Test
    void logsAndReturnsInternalServerErrorForUnexpectedException() {
        var exception = new IllegalStateException("Database unavailable");

        var response = handler.handleUnexpectedException(exception);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals(new ErrorResponse(List.of(new Errors("n/a", "Error processing the request."))), response.getBody());
        then(logger).should().error("Error processing the request.", exception);
    }
}
