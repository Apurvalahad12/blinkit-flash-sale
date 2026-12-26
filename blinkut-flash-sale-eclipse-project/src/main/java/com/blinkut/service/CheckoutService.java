package com.blinkut.service;
import com.blinkut.model.*; import com.blinkut.repo.*;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
@Service
public class CheckoutService {
 private final OrderRepository orders; private final ReservationRepository reservations; private final OutboxRepository outbox; private final InventoryService inventory;
 public CheckoutService(OrderRepository o,ReservationRepository r,OutboxRepository b,InventoryService i){orders=o;reservations=r;outbox=b;inventory=i;}
 @Transactional public OrderEntity checkout(String reservationId,String key){
  if(key==null||key.isBlank()) throw new IllegalArgumentException("Idempotency-Key header is required");
  var existing=orders.findByIdempotencyKey(key); if(existing.isPresent()) return existing.get();
  Reservation r=reservations.findById(reservationId).orElseThrow();
  if(!"RESERVED".equals(r.status)) throw new IllegalStateException("Reservation is not active");
  OrderEntity order=new OrderEntity(UUID.randomUUID().toString(),key,reservationId); orders.save(order);
  outbox.save(new OutboxEvent("PaymentRequested",order.id,"{\"order_id\":\""+order.id+"\",\"reservation_id\":\""+reservationId+"\"}"));
  return order;
 }
 @Transactional public void paymentResult(String orderId,boolean success){
  OrderEntity o=orders.findById(orderId).orElseThrow();
  if("CONFIRMED".equals(o.status)||"FAILED".equals(o.status)) return;
  if(success){inventory.confirm(o.reservationId);o.status="CONFIRMED";outbox.save(new OutboxEvent("OrderConfirmed",o.id,"{\"order_id\":\""+o.id+"\"}"));}
  else {inventory.release(o.reservationId);o.status="FAILED";outbox.save(new OutboxEvent("OrderFailed",o.id,"{\"order_id\":\""+o.id+"\"}"));}
  orders.save(o);
 }
}
