package tn.iit.shop.customer.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tn.iit.shop.customer.config.RabbitConfig;
import tn.iit.shop.customer.service.NotificationService;

@Component
public class OrderEventListener {
  private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);
  private final NotificationService notifications;

  public OrderEventListener(NotificationService notifications) { this.notifications = notifications; }

  @RabbitListener(queues = RabbitConfig.QUEUE)
  public void onOrderCreated(OrderCreatedEvent event) {
    notifications.add(event);
    log.info("Order {} notification received for customer {}", event.orderId(), event.customerId());
  }
}
