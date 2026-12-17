package tn.iit.shop.product.service;

import java.util.List;
import org.springframework.stereotype.Service;
import tn.iit.shop.product.dto.ProductDTO;
import tn.iit.shop.product.exception.*;
import tn.iit.shop.product.model.Product;
import tn.iit.shop.product.repository.ProductRepository;

@Service
public class ProductService {
  private final ProductRepository repository;

  public ProductService(ProductRepository repository) {
    this.repository = repository;
  }

  public List<ProductDTO> findAll() {
    return repository.findAll().stream().map(this::toDTO).toList();
  }

  public ProductDTO findById(Long id) {
    return toDTO(findEntity(id));
  }

  public ProductDTO create(ProductDTO dto) {
    if (repository.existsByNameIgnoreCase(dto.name().strip()))
      throw new ConflictException("Product name already exists");
    Product entity = new Product();
    copy(dto, entity);
    return toDTO(repository.save(entity));
  }

  public ProductDTO update(Long id, ProductDTO dto) {
    Product entity = findEntity(id);
    if (repository.existsByNameIgnoreCaseAndIdNot(dto.name().strip(), id))
      throw new ConflictException("Product name already exists");
    copy(dto, entity);
    return toDTO(repository.save(entity));
  }

  public void delete(Long id) {
    repository.delete(findEntity(id));
  }

  private Product findEntity(Long id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Product " + id + " not found"));
  }

  private void copy(ProductDTO dto, Product entity) {
    entity.setName(dto.name().strip());
    entity.setPrice(dto.price());
  }

  private ProductDTO toDTO(Product entity) {
    return new ProductDTO(entity.getId(), entity.getName(), entity.getPrice());
  }
}
