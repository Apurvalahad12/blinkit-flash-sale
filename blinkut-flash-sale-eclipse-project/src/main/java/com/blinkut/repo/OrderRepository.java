package com.blinkut.repo;
import com.blinkut.model.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface OrderRepository extends JpaRepository<OrderEntity,String> { Optional<OrderEntity> findByIdempotencyKey(String key); }
