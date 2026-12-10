package br.com.back.product.management.config;

import br.com.back.product.management.core.usecase.ProductManagementUsecase;
import br.com.back.product.management.core.usecase.ProductListUsecase;
import br.com.back.product.management.core.usecase.DeactivateProductUsecase;
import br.com.back.product.management.core.usecase.UpdateProductUsecase;
import br.com.back.product.management.port.input.DeactivateProductInputPort;
import br.com.back.product.management.port.input.ProductManagementInputPort;
import br.com.back.product.management.port.input.ProductListInputPort;
import br.com.back.product.management.port.input.UpdateProductInputPort;
import br.com.back.product.management.port.output.LoggerOutputPort;
import br.com.back.product.management.port.output.ProductRepositoryOutputPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public ProductManagementInputPort productManagementinputPort(
            ProductRepositoryOutputPort repository,
            LoggerOutputPort logger
    ) {
        return new ProductManagementUsecase(repository, logger);
    }

    @Bean
    public ProductListInputPort productListInputPort(
            ProductRepositoryOutputPort repository,
            LoggerOutputPort logger
    ) {
        return new ProductListUsecase(repository, logger);
    }

    @Bean
    public DeactivateProductInputPort deactivateProductInputPort(
            ProductRepositoryOutputPort repository,
            LoggerOutputPort logger
    ) {
        return new DeactivateProductUsecase(repository, logger);
    }

    @Bean
    public UpdateProductInputPort updateProductInputPort(
            ProductRepositoryOutputPort repository,
            LoggerOutputPort logger
    ) {
        return new UpdateProductUsecase(repository, logger);
    }
}
