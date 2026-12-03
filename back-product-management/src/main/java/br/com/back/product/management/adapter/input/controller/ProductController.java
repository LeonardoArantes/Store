package br.com.back.product.management.adapter.input.controller;

import br.com.back.product.management.adapter.input.controller.swagger.ProductSwagger;
import br.com.back.product.management.adapter.input.controller.dto.request.ProductRequest;
import br.com.back.product.management.adapter.input.controller.dto.response.ProductResponse;
import br.com.back.product.management.adapter.input.controller.dto.response.ProductListResponse;
import br.com.back.product.management.adapter.input.controller.mapper.ProductMapper;
import br.com.back.product.management.port.input.ProductManagementInputPort;
import br.com.back.product.management.port.input.ProductListInputPort;
import br.com.back.product.management.port.output.LoggerOutputPort;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductController implements ProductSwagger {

    private final ProductMapper productMapper;
    private final ProductManagementInputPort productManagementInputPort;
    private final ObjectProvider<ProductListInputPort> productListInputPort;
    private final LoggerOutputPort logger;

    public ProductController(ProductMapper productMapper, ProductManagementInputPort productManagementInputPort,
                             ObjectProvider<ProductListInputPort> productListInputPort, LoggerOutputPort logger) {
        this.productMapper = productMapper;
        this.productManagementInputPort = productManagementInputPort;
        this.productListInputPort = productListInputPort;
        this.logger = logger;
    }

    @Override
    public ResponseEntity<ProductResponse> createProduct(ProductRequest request) {
        logger.info("Received request to create product");
        productManagementInputPort.createProduct(productMapper.toDomain(request));
        ProductResponse response = new ProductResponse("0001", "Product Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    public ResponseEntity<ProductListResponse> listProducts(int page, int size) {
        logger.info("Received request to list products");
        var products = productListInputPort.getObject().listProducts(page, size);
        return ResponseEntity.ok(productMapper.toListResponse(products));
    }
}
