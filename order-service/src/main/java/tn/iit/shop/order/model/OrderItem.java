package tn.iit.shop.order.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class OrderItem {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "order_id")
  private ShopOrder order;

  private Long productId;
  private String productName;

  @Column(precision = 19, scale = 2)
  private BigDecimal unitPrice;

  private int quantity;

  @Column(precision = 19, scale = 2)
  private BigDecimal subtotal;

  public OrderItem() {}

  public void setOrder(ShopOrder value) {
    order = value;
  }

  public Long getProductId() {
    return productId;
  }

  public void setProductId(Long value) {
    productId = value;
  }

  public String getProductName() {
    return productName;
  }

  public void setProductName(String value) {
    productName = value;
  }

  public BigDecimal getUnitPrice() {
    return unitPrice;
  }

  public void setUnitPrice(BigDecimal value) {
    unitPrice = value;
  }

  public int getQuantity() {
    return quantity;
  }

  public void setQuantity(int value) {
    quantity = value;
  }

  public BigDecimal getSubtotal() {
    return subtotal;
  }

  public void setSubtotal(BigDecimal value) {
    subtotal = value;
  }
}
