package tn.iit.shop.order.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import tn.iit.shop.order.config.RabbitConfig;

@Component
public class OrderEventPublisher {
  private static final Logger log = LoggerFactory.getLogger(OrderEventPublisher.class);
  private final RabbitTemplate rabbitTemplate;

  public OrderEventPublisher(RabbitTemplate rabbitTemplate) { this.rabbitTemplate = rabbitTemplate; }

  // Default phase is AFTER_COMMIT: failed/rolled-back orders never notify customers.
  @TransactionalEventListener
  public void orderCreated(OrderCreatedEvent event) {
    try {
      rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, event);
    } catch (AmqpException ex) {
      // Session 7 behavior: the order remains saved if the broker is unavailable.
      log.warn("Order {} saved, but its notification could not be sent: {}", event.orderId(), ex.getMessage());
    }
  }
}
