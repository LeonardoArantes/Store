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


    private final LoggerOutputPort logger;

    public GlobalExceptionHandler(LoggerOutputPort logger) {
        this.logger = logger;
    }

}
