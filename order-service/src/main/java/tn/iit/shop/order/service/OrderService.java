package tn.iit.shop.order.service;

import feign.FeignException;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import tn.iit.shop.order.messaging.OrderCreatedEvent;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.shop.order.client.*;
import tn.iit.shop.order.dto.*;
import tn.iit.shop.order.exception.*;
import tn.iit.shop.order.model.*;
import tn.iit.shop.order.repository.OrderRepository;

@Service
@Transactional
public class OrderService {
  private final OrderRepository repository;
  private final CustomerClient customers;
  private final ProductClient products;
  private final ApplicationEventPublisher events;

  public OrderService(
      OrderRepository repository, CustomerClient customers, ProductClient products, ApplicationEventPublisher events) {
    this.repository = repository;
    this.customers = customers;
    this.products = products;
    this.events = events;
  }

  @Transactional(readOnly = true)
  public List<OrderDTO> findAll() {
    return repository.findAll().stream().map(this::toDTO).toList();
  }

  @Transactional(readOnly = true)
  public OrderDTO findById(Long id) {
    return toDTO(findEntity(id));
  }

  public OrderDTO create(OrderRequest request) {
    CustomerInfo customer = findCustomer(request.customerId());
    ShopOrder order = new ShopOrder();
    order.setCustomerId(customer.id());
    order.setCustomerName(customer.name());
    BigDecimal total = BigDecimal.ZERO;
    HashSet<Long> seen = new HashSet<>();
    for (OrderItemRequest line : request.items()) {
      if (!seen.add(line.productId()))
        throw new ConflictException("A product may appear only once in an order; use quantity");
      ProductInfo product = findProduct(line.productId());
      OrderItem item = new OrderItem();
      item.setProductId(product.id());
      item.setProductName(product.name());
      item.setUnitPrice(product.price());
      item.setQuantity(line.quantity());
      item.setSubtotal(product.price().multiply(BigDecimal.valueOf(line.quantity())));
      total = total.add(item.getSubtotal());
      order.addItem(item);
    }
    order.setTotal(total);
    ShopOrder saved = repository.save(order);
    events.publishEvent(new OrderCreatedEvent(saved.getId(), saved.getCustomerId(), saved.getCustomerName(), saved.getTotal()));
    return toDTO(saved);
  }

  public void delete(Long id) {
    repository.delete(findEntity(id));
  }

  private ShopOrder findEntity(Long id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Order " + id + " not found"));
  }

  private CustomerInfo findCustomer(Long id) {
    try {
      return customers.findById(id);
    } catch (FeignException.NotFound ex) {
      throw new ResourceNotFoundException("Customer " + id + " not found");
    }
  }

  private ProductInfo findProduct(Long id) {
    try {
      return products.findById(id);
    } catch (FeignException.NotFound ex) {
      throw new ResourceNotFoundException("Product " + id + " not found");
    }
  }

  private OrderDTO toDTO(ShopOrder order) {
    List<OrderItemDTO> items =
        order.getItems().stream()
            .map(
                i ->
                    new OrderItemDTO(
                        i.getProductId(),
                        i.getProductName(),
                        i.getUnitPrice(),
                        i.getQuantity(),
                        i.getSubtotal()))
            .toList();
    return new OrderDTO(
        order.getId(), order.getCustomerId(), order.getCustomerName(), items, order.getTotal());
  }
}
