package tn.iit.shop.product.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.shop.product.dto.ProductDTO;
import tn.iit.shop.product.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {
  private final ProductService service;

  public ProductController(ProductService service) {
    this.service = service;
  }

  @GetMapping
  public List<ProductDTO> findAll() {
    return service.findAll();
  }

  @GetMapping("/{id}")
  public ProductDTO findById(@PathVariable Long id) {
    return service.findById(id);
  }

  @PostMapping
  public ResponseEntity<ProductDTO> create(@Valid @RequestBody ProductDTO dto) {
    return ResponseEntity.status(201).body(service.create(dto));
  }

  @PutMapping("/{id}")
  public ProductDTO update(@PathVariable Long id, @Valid @RequestBody ProductDTO dto) {
    return service.update(id, dto);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}
