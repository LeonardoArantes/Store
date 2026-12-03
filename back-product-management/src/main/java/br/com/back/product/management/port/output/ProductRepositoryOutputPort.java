package br.com.back.product.management.port.output;

import br.com.back.product.management.core.model.Product;
import br.com.back.product.management.core.model.ProductPage;

public interface ProductRepositoryOutputPort {

    void save(Product product);

    ProductPage findAll(int page, int size);
}
