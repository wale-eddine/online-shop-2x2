package tn.iit.shop.order.messaging;

import java.math.BigDecimal;

public record OrderCreatedEvent(Long orderId, Long customerId, String customerName, BigDecimal total) {}
