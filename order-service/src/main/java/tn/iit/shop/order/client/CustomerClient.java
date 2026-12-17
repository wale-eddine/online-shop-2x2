package tn.iit.shop.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customer-service")
public interface CustomerClient {
  @GetMapping("/api/customers/{id}")
  CustomerInfo findById(@PathVariable("id") Long id);
}
