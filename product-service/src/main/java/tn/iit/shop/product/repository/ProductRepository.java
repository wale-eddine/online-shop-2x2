package tn.iit.shop.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.shop.product.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
  boolean existsByNameIgnoreCase(String value);

  boolean existsByNameIgnoreCaseAndIdNot(String value, Long id);
}
