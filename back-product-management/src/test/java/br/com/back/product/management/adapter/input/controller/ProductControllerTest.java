package br.com.back.product.management.adapter.input.controller;

import br.com.back.product.management.adapter.input.controller.dto.request.ProductRequest;
import br.com.back.product.management.adapter.input.controller.mapper.ProductMapper;
import br.com.back.product.management.core.model.Product;
import br.com.back.product.management.core.model.ProductPage;
import br.com.back.product.management.core.exception.ProductNotFoundException;
import br.com.back.product.management.core.exception.ProductAlreadyInRequestedStateException;
import br.com.back.product.management.port.input.ProductManagementInputPort;
import br.com.back.product.management.port.input.ProductListInputPort;
import br.com.back.product.management.port.input.DeactivateProductInputPort;
import br.com.back.product.management.port.input.UpdateProductInputPort;
import br.com.back.product.management.port.output.LoggerOutputPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.Map;

import static br.com.back.product.management.factory.ProductFactory.createValidProductRequest;
import static br.com.back.product.management.factory.ProductFactory.createValidProductPage;
import static br.com.back.product.management.factory.ProductFactory.createValidProductListResponse;
import static br.com.back.product.management.factory.ProductFactory.toProduct;
import static br.com.back.product.management.factory.ProductFactory.validPaylaod;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willDoNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@ActiveProfiles("test")
@DisplayName("ProductController")
public class ProductControllerTest {

    private static String EXCEED_LIMIT = "000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductMapper productMapper;

    @MockitoBean
    private ProductManagementInputPort productManagementInputPort;

    @MockitoBean
    private ProductListInputPort productListInputPort;

    @MockitoBean
    private DeactivateProductInputPort deactivateProductInputPort;

    @MockitoBean
    private UpdateProductInputPort updateProductInputPort;

    @MockitoBean
    private LoggerOutputPort loggerOutputPort;

    @Autowired
    private ObjectMapper objectMapper;

    @Nested
    @DisplayName("POST /product/create")
    class CreateProduct {
        @Test
        @DisplayName("Should create product and return 201")
        void shouldCreateProductAndReturn201() throws Exception {
            var productRequest = createValidProductRequest();
            var product = toProduct(productRequest);

            given(productMapper.toDomain(any(ProductRequest.class))).willReturn(product);
            willDoNothing().given(productManagementInputPort).createProduct(any(Product.class));

            postProduct(validPaylaod())
                    .andExpect(status().isCreated());
        }

        @Test
        @DisplayName("Should return SKU is required")
        void ShouldReturnSKUIsRequired() throws Exception {
            var productRequest = validPaylaod();
            productRequest.put("sku", "");

            postProduct(productRequest)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field == 'sku')].message")
                    .value("SKU is required."));

            then(productManagementInputPort).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("Should return Product name is required")
        void ShouldReturnProductNameIsRequired() throws Exception {
            var productRequest = validPaylaod();
            productRequest.put("name", "");

            postProduct(productRequest)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field == 'name')].message")
                            .value("Product name is required."));

            then(productManagementInputPort).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("Should return Cost price is required")
        void ShouldReturnCostpriceIsRequired() throws Exception {
            var productRequest = validPaylaod();
            productRequest.put("costPrice", "");

            postProduct(productRequest)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field == 'costPrice')].message")
                            .value("Cost price is required."));

            then(productManagementInputPort).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("Should return Sell price is required")
        void ShouldReturnSellPriceIsRequired() throws Exception {
            var productRequest = validPaylaod();
            productRequest.put("sellPrice", "");

            postProduct(productRequest)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field == 'sellPrice')].message")
                            .value("Sell price is required."));

            then(productManagementInputPort).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("Should return Product weight is required.")
        void ShouldReturnproductWeightIsRequired() throws Exception {
            var productRequest = validPaylaod();
            productRequest.put("weight", "");

            postProduct(productRequest)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field == 'weight')].message")
                            .value("Product weight is required."));

            then(productManagementInputPort).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("Should return Product weight must be greater than zero")
        void ShouldReturnproductWeightMustBeGreaterThanZero() throws Exception {
            var productRequest = validPaylaod();
            productRequest.put("weight", "-1.000");

            postProduct(productRequest)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field == 'weight')].message")
                    .value("Product weight must be greater than zero."));

            then(productManagementInputPort).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("Should return must not exceed x characters")
        void ShouldReturnproductMustNotExceedxChar() throws Exception {
            var productRequest = validPaylaod();
            productRequest.put("sku", EXCEED_LIMIT);
            productRequest.put("name", EXCEED_LIMIT);
            productRequest.put("category",EXCEED_LIMIT);
            productRequest.put("brand", EXCEED_LIMIT);
            productRequest.put("barCode", EXCEED_LIMIT);

            postProduct(productRequest)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[?(@.field == 'sku')].message")
                    .value("SKU must not exceed 50 characters."))
                .andExpect(jsonPath("$.errors[?(@.field == 'category')].message")
                    .value("Category must not exceed 100 characters"))
                .andExpect(jsonPath("$.errors[?(@.field == 'brand')].message")
                    .value("Brand must not exceed 100 characters"))
                .andExpect(jsonPath("$.errors[?(@.field == 'barCode')].message")
                    .value("Barcode must not exceed 50 characters."))
                .andExpect(jsonPath("$.errors[?(@.field == 'name')].message")
                        .value("Product name must not exceed 150 characters."));

            then(productManagementInputPort).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("The provided value has an invalid precision.")
        void ShouldReturnInvalidPrecision() throws Exception {
            var productRequest = validPaylaod();
            productRequest.put("costPrice", new BigDecimal("1.000"));
            productRequest.put("sellPrice", new BigDecimal("1.000"));
            productRequest.put("weight", new BigDecimal("1.00000"));

            postProduct(productRequest)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[?(@.field == 'costPrice')].message")
                    .value("The provided value has an invalid precision."))
                .andExpect(jsonPath("$.errors[?(@.field == 'sellPrice')].message")
                    .value("The provided value has an invalid precision."))
                .andExpect(jsonPath("$.errors[?(@.field == 'weight')].message")
                    .value("The provided value has an invalid precision."));

            then(productManagementInputPort).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("Should return Sell price cannot be lower than cost price")
        void ShouldReturnSellPriceCannotbeLower() throws Exception {
            var productRequest = validPaylaod();
            productRequest.put("costPrice", new BigDecimal("1000"));
            productRequest.put("sellPrice", new BigDecimal("500"));

            postProduct(productRequest)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[?(@.field == 'costPrice')].message")
                    .value("Sell price cannot be lower than cost price."));

            then(productManagementInputPort).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("Should return Only numbers are accepted in this field")
        void ShouldReturnOnlyNumbersAreAccepted() throws Exception {
            var productRequest = validPaylaod();
            productRequest.put("costPrice", "asd");

            postProduct(productRequest)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field == 'costPrice')].message")
                            .value("Only numbers are accepted in this field."));

            then(productManagementInputPort).shouldHaveNoInteractions();
        }
    }

    @Test
    @DisplayName("GET /products/list returns the requested page")
    void shouldListProducts() throws Exception {
        given(productListInputPort.listProducts(1, 10))
                .willReturn(createValidProductPage());
        given(productMapper.toListResponse(any(ProductPage.class)))
                .willReturn(createValidProductListResponse());

        mockMvc.perform(get("/product/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].sku").value("PROD-0002"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));

        then(productListInputPort).should().listProducts(1, 10);
    }

    @Test
    @DisplayName("PATCH /product/{sku} discontinues product")
    void shouldDiscontinueProduct() throws Exception {
        var product = toProduct(createValidProductRequest());
        product.setActive(false);
        given(deactivateProductInputPort.deactivateProduct(product.getSKU(), false)).willReturn(product);

        mockMvc.perform(patch("/product/{sku}", product.getSKU())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("isActive", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("0001"))
                .andExpect(jsonPath("$.message").value("The product " + product.getName() + " is discontinued"));

        then(deactivateProductInputPort).should().deactivateProduct(product.getSKU(), false);
    }

    @Test
    @DisplayName("PATCH /product/{sku} reactivates product")
    void shouldReactivateProduct() throws Exception {
        var product = toProduct(createValidProductRequest());
        given(deactivateProductInputPort.deactivateProduct(product.getSKU(), true)).willReturn(product);

        mockMvc.perform(patch("/product/{sku}", product.getSKU())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("isActive", true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("The product " + product.getName() + " is active"));

        then(deactivateProductInputPort).should().deactivateProduct(product.getSKU(), true);
    }

    @Test
    @DisplayName("PATCH /product/{sku} requires isActive")
    void shouldRequireIsActive() throws Exception {
        mockMvc.perform(patch("/product/{sku}", "sku-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("isActive"))
                .andExpect(jsonPath("$.errors[0].message").value("the isActive field is required"));

        then(deactivateProductInputPort).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("PATCH /product/{sku} requires a nonblank SKU")
    void shouldRequireSku() throws Exception {
        mockMvc.perform(patch("/product/{sku}", " ")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isActive\":false}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("sku"))
                .andExpect(jsonPath("$.errors[0].message").value("the sku parameter is required"));

        then(deactivateProductInputPort).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("PATCH /product/{sku} returns 404 when product does not exist")
    void shouldReturnNotFoundForUnknownSku() throws Exception {
        given(deactivateProductInputPort.deactivateProduct("missing", false))
                .willThrow(new ProductNotFoundException("The product was not found"));

        mockMvc.perform(patch("/product/{sku}", "missing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isActive\":false}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errors[0].message").value("The product was not found"));
    }

    @Test
    @DisplayName("PATCH /product/{sku} returns 409 when product is already discontinued")
    void shouldReturnConflictForRepeatedDiscontinuation() throws Exception {
        given(deactivateProductInputPort.deactivateProduct("sku-1", false))
                .willThrow(new ProductAlreadyInRequestedStateException(false));

        mockMvc.perform(patch("/product/{sku}", "sku-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isActive\":false}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].message").value("The product is already discontinued"));
    }

    private ResultActions postProduct(Map<String, Object> payload) throws Exception {
        return mockMvc.perform(post("/product/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payload)));
    }

    @Test
    @DisplayName("PUT /product/update updates a product and returns message only")
    void shouldUpdateProduct() throws Exception {
        var product = toProduct(createValidProductRequest());
        given(productMapper.toDomain(any(ProductRequest.class))).willReturn(product);

        mockMvc.perform(put("/product/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validPaylaod())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("product updated"))
                .andExpect(jsonPath("$.code").doesNotExist());

        then(updateProductInputPort).should().updateProduct(product);
    }

    @Test
    @DisplayName("PUT /product/update validates using ProductRequest")
    void shouldValidateUpdateRequest() throws Exception {
        var payload = validPaylaod();
        payload.put("sku", "");

        mockMvc.perform(put("/product/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[?(@.field == 'sku')].message")
                        .value("SKU is required."));

        then(updateProductInputPort).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("PUT /product/update returns 404 when product does not exist")
    void shouldReturnNotFoundWhenUpdatingMissingProduct() throws Exception {
        var product = toProduct(createValidProductRequest());
        given(productMapper.toDomain(any(ProductRequest.class))).willReturn(product);
        org.mockito.BDDMockito.willThrow(new ProductNotFoundException("The product was not found"))
                .given(updateProductInputPort).updateProduct(product);

        mockMvc.perform(put("/product/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validPaylaod())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errors[0].message").value("The product was not found"));
    }
}
