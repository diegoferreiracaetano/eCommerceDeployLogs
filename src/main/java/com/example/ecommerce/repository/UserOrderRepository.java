package com.example.ecommerce.repository;

import com.example.ecommerce.model.User;
import com.example.ecommerce.model.UserOrder;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserOrderRepository extends JpaRepository<UserOrder, Long> {
	List<UserOrder> findByUserOrderByCreatedAtDesc(User user);
}
