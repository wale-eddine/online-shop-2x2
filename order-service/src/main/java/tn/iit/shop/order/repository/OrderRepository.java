package tn.iit.shop.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.shop.order.model.ShopOrder;

public interface OrderRepository extends JpaRepository<ShopOrder, Long> {}
