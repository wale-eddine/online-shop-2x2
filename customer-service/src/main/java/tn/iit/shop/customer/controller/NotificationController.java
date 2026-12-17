package tn.iit.shop.customer.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import tn.iit.shop.customer.messaging.OrderCreatedEvent;
import tn.iit.shop.customer.service.CustomerService;
import tn.iit.shop.customer.service.NotificationService;

@RestController
@RequestMapping("/api/customers/{customerId}/notifications")
public class NotificationController {
  private final CustomerService customers;
  private final NotificationService notifications;

  public NotificationController(CustomerService customers, NotificationService notifications) {
    this.customers = customers;
    this.notifications = notifications;
  }

  @GetMapping
  public List<OrderCreatedEvent> findAll(@PathVariable Long customerId) {
    customers.findById(customerId);
    return notifications.findByCustomer(customerId);
  }
}
