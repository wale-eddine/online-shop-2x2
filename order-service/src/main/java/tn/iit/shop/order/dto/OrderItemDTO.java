package tn.iit.shop.order.dto;

import java.math.BigDecimal;

public record OrderItemDTO(
    Long productId, String productName, BigDecimal unitPrice, int quantity, BigDecimal subtotal) {}
