package tn.iit.shop.customer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.shop.customer.model.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
  boolean existsByEmailIgnoreCase(String value);

  boolean existsByEmailIgnoreCaseAndIdNot(String value, Long id);
}
