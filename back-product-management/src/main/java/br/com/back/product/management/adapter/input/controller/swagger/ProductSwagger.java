package br.com.back.product.management.adapter.input.controller.swagger;

import br.com.back.product.management.adapter.input.controller.dto.request.ProductRequest;
import br.com.back.product.management.adapter.input.controller.dto.request.ProductActiveRequest;
import br.com.back.product.management.adapter.input.controller.dto.response.ProductResponse;
import br.com.back.product.management.adapter.input.controller.dto.response.ProductListResponse;
import br.com.back.product.management.adapter.input.controller.dto.response.UpdateProductResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Tag(name = "Product", description = "Operações de gerenciamento de produtos")
public interface ProductSwagger {

    @Operation(summary = "Cria um produto", description = "Cadastra um novo produto pelo SKU")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Dados do produto",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ProductRequest.class),
                    examples = @ExampleObject(name = "Produto válido", value = ProductExamples.CREATE_REQUEST)
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Produto criado",
                    content = @Content(examples = @ExampleObject(value = ProductExamples.CREATE_RESPONSE))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(examples = @ExampleObject(value = ProductExamples.VALIDATION_ERROR))),
            @ApiResponse(responseCode = "409", description = "SKU duplicado",
                    content = @Content(examples = @ExampleObject(value = ProductExamples.DUPLICATE_SKU)))
    })
    @PostMapping("/product/create")
    ResponseEntity<ProductResponse> createProduct(@RequestBody @Valid ProductRequest request);

    @Operation(summary = "Atualiza um produto", description = "Atualiza os dados de um produto pelo SKU")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product updated"),
            @ApiResponse(responseCode = "400", description = "Validation errors"),
            @ApiResponse(responseCode = "404", description = "The product was not found")
    })
    @PutMapping("/product/update")
    ResponseEntity<UpdateProductResponse> updateProduct(@RequestBody @Valid ProductRequest request);

    @Operation(summary = "Lista produtos", description = "Retorna produtos com paginação")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produtos encontrados",
                    content = @Content(schema = @Schema(implementation = ProductListResponse.class))),
            @ApiResponse(responseCode = "404", description = "Products not found."),
            @ApiResponse(responseCode = "500", description = "Error processing the request.")
    })
    @GetMapping("/product/list")
    ResponseEntity<ProductListResponse> listProducts(
            @io.swagger.v3.oas.annotations.Parameter(description = "Número da página, iniciado em 1", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @io.swagger.v3.oas.annotations.Parameter(description = "Quantidade de produtos por página", example = "10")
            @RequestParam(defaultValue = "10") int size
    );

    @Operation(summary = "Altera o estado ativo do produto", description = "Ativa ou descontinua um produto pelo SKU")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado do produto atualizado",
                    content = @Content(examples = {
                            @ExampleObject(name = "Produto descontinuado", value = ProductExamples.DISCONTINUED_RESPONSE),
                            @ExampleObject(name = "Produto ativo", value = ProductExamples.ACTIVE_RESPONSE)
                    })),
            @ApiResponse(responseCode = "400", description = "SKU ou isActive obrigatório"),
            @ApiResponse(responseCode = "404", description = "The product was not found"),
            @ApiResponse(responseCode = "409", description = "O produto já está no estado solicitado")
    })
    @PatchMapping("/product/{sku}")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Estado ativo desejado para o produto",
            required = true,
            content = @Content(schema = @Schema(implementation = ProductActiveRequest.class),
                    examples = @ExampleObject(value = ProductExamples.ACTIVE_STATUS_REQUEST))
    )
    ResponseEntity<ProductResponse> deactivateProduct(
            @io.swagger.v3.oas.annotations.Parameter(description = "SKU do produto", required = true)
            @PathVariable("sku") @NotBlank(message = "{0025}") String sku,
            @RequestBody @Valid ProductActiveRequest request
    );
}
