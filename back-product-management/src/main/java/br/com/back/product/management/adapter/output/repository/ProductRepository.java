package br.com.back.product.management.adapter.output.repository;

import br.com.back.product.management.adapter.output.repository.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {
    Optional<ProductEntity> findBySku(String sku);

    @Modifying
    @Transactional
    @Query("update ProductEntity p set p.isActive = :isActive where p.sku = :sku and p.isActive <> :isActive")
    int updateActiveStatusIfDifferent(@Param("sku") String sku, @Param("isActive") boolean isActive);

}
