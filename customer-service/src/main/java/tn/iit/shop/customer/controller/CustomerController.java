package tn.iit.shop.customer.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.shop.customer.dto.CustomerDTO;
import tn.iit.shop.customer.service.CustomerService;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
  private final CustomerService service;

  public CustomerController(CustomerService service) {
    this.service = service;
  }

  @GetMapping
  public List<CustomerDTO> findAll() {
    return service.findAll();
  }

  @GetMapping("/{id}")
  public CustomerDTO findById(@PathVariable Long id) {
    return service.findById(id);
  }

  @PostMapping
  public ResponseEntity<CustomerDTO> create(@Valid @RequestBody CustomerDTO dto) {
    return ResponseEntity.status(201).body(service.create(dto));
  }

  @PutMapping("/{id}")
  public CustomerDTO update(@PathVariable Long id, @Valid @RequestBody CustomerDTO dto) {
    return service.update(id, dto);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}
