package tn.iit.shop.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service")
public interface ProductClient {
  @GetMapping("/api/products/{id}")
  ProductInfo findById(@PathVariable("id") Long id);
}
