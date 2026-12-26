package com.blinkut.service;
import com.blinkut.model.*; import com.blinkut.repo.*;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.time.Instant; import java.util.UUID;
@Service
public class InventoryService {
 private final InventoryRepository inventory; private final ReservationRepository reservations; private final OutboxRepository outbox;
 public InventoryService(InventoryRepository i,ReservationRepository r,OutboxRepository o){inventory=i;reservations=r;outbox=o;}
 @Transactional
 public String reserve(String store,String product,int qty,String user){
  if(qty<1 || qty>20) throw new IllegalArgumentException("qty must be between 1 and 20");
  int changed=inventory.reserve(store,product,qty);
  if(changed==0) throw new SoldOutException();
  String id=UUID.randomUUID().toString(); Reservation r=new Reservation(id,store,product,qty,user,Instant.now().plusSeconds(120));
  reservations.save(r); outbox.save(new OutboxEvent("InventoryReserved",product,"{\"reservation_id\":\""+id+"\",\"store_id\":\""+store+"\",\"product_id\":\""+product+"\",\"qty\":"+qty+"}"));
  return id;
 }
 @Transactional public void confirm(String id){
  Reservation r=reservations.findById(id).orElseThrow();
  if("CONFIRMED".equals(r.status)) return;
  if(!"RESERVED".equals(r.status)||r.expiresAt.isBefore(Instant.now())) throw new IllegalStateException("Reservation is not active");
  if(inventory.confirm(r.storeId,r.productId,r.qty)==0) throw new IllegalStateException("Unable to confirm inventory");
  r.status="CONFIRMED"; reservations.save(r);
  outbox.save(new OutboxEvent("InventoryConfirmed",r.productId,"{\"reservation_id\":\""+id+"\",\"product_id\":\""+r.productId+"\"}"));
 }
 @Transactional public void release(String id){
  Reservation r=reservations.findById(id).orElse(null); if(r==null||!"RESERVED".equals(r.status)) return;
  inventory.release(r.storeId,r.productId,r.qty); r.status="RELEASED"; reservations.save(r);
  outbox.save(new OutboxEvent("InventoryReleased",r.productId,"{\"reservation_id\":\""+id+"\",\"product_id\":\""+r.productId+"\"}"));
 }
 @Transactional public void expireReservations(){
  for(Reservation r:reservations.findByStatusAndExpiresAtBefore("RESERVED",Instant.now())) release(r.id);
 }
 public static class SoldOutException extends RuntimeException{}
}
