package br.com.back.product.management.port.output;

import br.com.back.product.management.core.model.Product;
import br.com.back.product.management.core.model.ProductPage;
import br.com.back.product.management.core.model.ProductStatusUpdate;


public interface ProductRepositoryOutputPort {

    void save(Product product);

    void update(Product product);

    ProductPage findAll(int page, int size);

    ProductStatusUpdate updateActiveStatus(String sku, boolean isActive);
}
