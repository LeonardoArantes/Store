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

}
