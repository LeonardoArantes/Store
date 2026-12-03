package br.com.back.product.management.port.input;

import br.com.back.product.management.core.model.ProductPage;

public interface ProductListInputPort {

    ProductPage listProducts(int page, int size);
}
