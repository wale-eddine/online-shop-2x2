package tn.iit.shop.customer.service;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import tn.iit.shop.customer.messaging.OrderCreatedEvent;

@Service
public class NotificationService {
  private final List<OrderCreatedEvent> notifications = new ArrayList<>();

  public synchronized void add(OrderCreatedEvent event) { notifications.add(event); }

  public synchronized List<OrderCreatedEvent> findByCustomer(Long customerId) {
    return notifications.stream().filter(n -> n.customerId().equals(customerId)).toList();
  }
}
