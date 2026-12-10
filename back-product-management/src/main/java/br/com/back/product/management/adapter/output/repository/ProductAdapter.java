package br.com.back.product.management.adapter.output.repository;

import br.com.back.product.management.adapter.output.mapper.ProductRepositoryMapper;
import br.com.back.product.management.core.exception.DuplicateSkuException;
import br.com.back.product.management.core.exception.ProductNotFoundException;
import br.com.back.product.management.core.model.Product;
import br.com.back.product.management.core.model.ProductPage;
import br.com.back.product.management.core.model.ProductStatusUpdate;
import br.com.back.product.management.port.output.LoggerOutputPort;
import br.com.back.product.management.port.output.ProductRepositoryOutputPort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


@Repository
public class ProductAdapter implements ProductRepositoryOutputPort {

    private final ProductRepository productRepository;
    private final ProductRepositoryMapper mapper;
    private final LoggerOutputPort logger;

    public ProductAdapter(ProductRepository productRepository, ProductRepositoryMapper mapper, LoggerOutputPort logger) {
        this.productRepository = productRepository;
        this.mapper = mapper;
        this.logger = logger;
    }

    @Override
    public void save(Product product) {
        try {
            logger.info("Saving product: {} on DB", product.getName());
            var entity = mapper.toEntity(product);
            productRepository.save(entity);
        } catch (DataIntegrityViolationException e) {
            logger.error("SKU [{}] already exists.", product.getSKU(),
                    e.getMessage());
            throw new DuplicateSkuException(product.getSKU());
        }
    }

    @Override
    @Transactional
    public void update(Product product) {
        logger.info("Updating product with SKU {} on DB", product.getSKU());
        var entity = productRepository.findBySku(product.getSKU())
                .orElseThrow(() -> new ProductNotFoundException("The product was not found"));
        entity.setName(product.getName());
        entity.setDescription(product.getDescription());
        entity.setCategory(product.getCategoria());
        entity.setBrand(product.getBrand());
        entity.setBarCode(product.getBarCode());
        entity.setCostPrice(product.getCostPrice());
        entity.setSellPrice(product.getSellPrice());
        entity.setWeight(product.getWeight());
        productRepository.save(entity);
    }

    @Override
    public ProductPage findAll(int page, int size) {
        var result = productRepository.findAll(PageRequest.of(page - 1, size));
        var products = result.getContent().stream().map(mapper::toDomain).toList();
        return new ProductPage(
                products, page, size, result.getTotalElements(), result.getTotalPages());
    }

    @Override
    @Transactional
    public ProductStatusUpdate updateActiveStatus(String sku, boolean isActive) {
        int updatedRows = productRepository.updateActiveStatusIfDifferent(sku, isActive);
        var entity = productRepository.findBySku(sku)
                .orElseThrow(() -> new ProductNotFoundException("The product was not found"));
        return new ProductStatusUpdate(mapper.toDomain(entity), updatedRows == 1);
    }
}
