package com.test.rc.repository;

import com.test.rc.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

	List<Order> findByCustomerNameOrderByCreatedAtDesc(String customerName);

	List<Order> findByProductIdOrderByCreatedAtDesc(Long productId);
	
	Optional<Order> findFirstById(Long productId);
}
