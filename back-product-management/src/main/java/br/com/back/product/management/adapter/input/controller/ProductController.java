package br.com.back.product.management.adapter.input.controller;

import br.com.back.product.management.adapter.input.controller.dto.request.ProductActiveRequest;
import br.com.back.product.management.adapter.input.controller.dto.request.ProductRequest;
import br.com.back.product.management.adapter.input.controller.dto.response.ProductListResponse;
import br.com.back.product.management.adapter.input.controller.dto.response.ProductResponse;
import br.com.back.product.management.adapter.input.controller.dto.response.UpdateProductResponse;
import br.com.back.product.management.adapter.input.controller.mapper.ProductMapper;
import br.com.back.product.management.adapter.input.controller.swagger.ProductSwagger;
import br.com.back.product.management.core.model.Product;
import br.com.back.product.management.port.input.DeactivateProductInputPort;
import br.com.back.product.management.port.input.ProductListInputPort;
import br.com.back.product.management.port.input.ProductManagementInputPort;
import br.com.back.product.management.port.input.UpdateProductInputPort;
import br.com.back.product.management.port.output.LoggerOutputPort;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
public class ProductController implements ProductSwagger {

    private static final String SKU = "sku";
    private static final String ACTIVE = "is active";
    private static final String DISCONTINUED = "is discontinued";
    private static final String PRODUCT_DISCONTINUED = "The product %s %s";

    private final ProductMapper productMapper;
    private final ProductManagementInputPort productManagementInputPort;
    private final ObjectProvider<ProductListInputPort> productListInputPort;
    private final LoggerOutputPort logger;
    private final DeactivateProductInputPort deactivateProductInputPort;
    private final UpdateProductInputPort updateProductInputPort;

    public ProductController(ProductMapper productMapper,
                             ProductManagementInputPort productManagementInputPort,
                             ObjectProvider<ProductListInputPort> productListInputPort,
                             LoggerOutputPort logger,
                             DeactivateProductInputPort deactivateProductInputPort,
                             UpdateProductInputPort updateProductInputPort) {
        this.productMapper = productMapper;
        this.productManagementInputPort = productManagementInputPort;
        this.productListInputPort = productListInputPort;
        this.logger = logger;
        this.deactivateProductInputPort = deactivateProductInputPort;
        this.updateProductInputPort = updateProductInputPort;
    }

    @Override
    public ResponseEntity<ProductResponse> createProduct(ProductRequest request) {
        logger.info("Received request to create product");
        productManagementInputPort.createProduct(productMapper.toDomain(request));
        ProductResponse response = new ProductResponse("0001", "Product Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    public ResponseEntity<UpdateProductResponse> updateProduct(ProductRequest request) {
        logger.info("Received request to update product with SKU {}", request.sku());
        updateProductInputPort.updateProduct(productMapper.toDomain(request));
        return ResponseEntity.ok(new UpdateProductResponse("product updated"));
    }

    @Override
    public ResponseEntity<ProductListResponse> listProducts(int page, int size) {
        logger.info("Received request to list products");
        var products = productListInputPort.getObject().listProducts(page, size);
        return ResponseEntity.ok(productMapper.toListResponse(products));
    }

    @Override
    public ResponseEntity<ProductResponse> deactivateProduct(
            @PathVariable(SKU) String sku,
            ProductActiveRequest request
    ) {
        logger.info("Received request to update active status for product {}", sku);
        var product = deactivateProductInputPort.deactivateProduct(sku, request.isActive());
        String stateMessage = productStatus(product.isActive());
        return ResponseEntity.ok(productResponse(product, stateMessage));
    }

    private String productStatus(boolean isActive) {
        return isActive ? ACTIVE : DISCONTINUED;
    }

    private ProductResponse productResponse(Product product, String  stateMessage) {
        return new ProductResponse("0001",
                String.format(PRODUCT_DISCONTINUED,
                        product.getName(), stateMessage));
    }
}
