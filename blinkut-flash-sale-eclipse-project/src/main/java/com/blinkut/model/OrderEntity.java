package com.blinkut.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="orders")
public class OrderEntity {
 @Id public String id;
 @Column(nullable=false,unique=true) public String idempotencyKey;
 @Column(nullable=false) public String reservationId;
 @Column(nullable=false) public String status;
 @Column(nullable=false) public Instant createdAt;
 protected OrderEntity(){}
 public OrderEntity(String id,String key,String reservation){this.id=id;idempotencyKey=key;reservationId=reservation;status="PAYMENT_PENDING";createdAt=Instant.now();}
}
