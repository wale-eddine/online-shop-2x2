package tn.iit.shop.order.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderDTO(
    Long id, Long customerId, String customerName, List<OrderItemDTO> items, BigDecimal total) {}
