package tn.iit.shop.order.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.iit.shop.order.dto.*;
import tn.iit.shop.order.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
  private final OrderService service;

  public OrderController(OrderService service) {
    this.service = service;
  }

  @GetMapping
  public List<OrderDTO> findAll() {
    return service.findAll();
  }

  @GetMapping("/{id}")
  public OrderDTO findById(@PathVariable Long id) {
    return service.findById(id);
  }

  @PostMapping
  public ResponseEntity<OrderDTO> create(@Valid @RequestBody OrderRequest request) {
    return ResponseEntity.status(201).body(service.create(request));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.delete(id);
    return ResponseEntity.noContent().build();
  }
}
