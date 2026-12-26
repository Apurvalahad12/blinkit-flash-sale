package com.blinkut.api;
import com.blinkut.model.*; import com.blinkut.repo.*; import com.blinkut.service.*;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;
import jakarta.servlet.http.HttpServletRequest; import java.util.*; import javax.crypto.Mac; import javax.crypto.spec.SecretKeySpec; import java.nio.charset.StandardCharsets; import java.time.Instant;
@RestController
public class ApiController {
 private final InventoryService inventory; private final CheckoutService checkout; private final InventoryRepository stocks; private final ReservationRepository reservations; private final OrderRepository orders;
 public ApiController(InventoryService i,CheckoutService c,InventoryRepository s,ReservationRepository r,OrderRepository o){inventory=i;checkout=c;stocks=s;reservations=r;orders=o;}
 @GetMapping("/api/stores/{storeId}/products") public List<Map<String,Object>> products(@PathVariable String storeId){
  return stocks.findAll().stream().filter(x->x.storeId.equals(storeId)).map(x->Map.<String,Object>of("store_id",x.storeId,"product_id",x.productId,"available",x.available)).toList();
 }
 @PostMapping("/api/cart/reserve") public Map<String,String> reserve(@RequestBody Map<String,Object> body,@RequestHeader(value="Authorization",required=false) String auth){
  try{return Map.of("reservation_id",inventory.reserve(str(body,"store_id"),str(body,"product_id"),Integer.parseInt(body.get("qty").toString()),auth==null?"anonymous":auth));}
  catch(InventoryService.SoldOutException e){throw new ResponseStatusException(HttpStatus.CONFLICT,"Sold out");}
 }
 @PostMapping("/api/checkout") public Map<String,Object> checkout(@RequestBody Map<String,String> body,@RequestHeader("Idempotency-Key") String key){
  OrderEntity o=checkout.checkout(body.get("reservation_id"),key); return Map.of("id",o.id,"status",o.status);
 }
 @GetMapping("/api/orders/{id}") public Map<String,String> order(@PathVariable String id){
  OrderEntity o=orders.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND)); return Map.of("id",o.id,"status",o.status);
 }
 @PostMapping("/api/payments/webhook") public ResponseEntity<?> webhook(@RequestHeader("X-Signature") String sig,@RequestBody String raw){
  try {
   String[] parts=sig.split(","); String t=parts[0].substring(2), provided=parts[1].substring(3);
   long ts=Long.parseLong(t); if(Math.abs(Instant.now().getEpochSecond()-ts)>300) return ResponseEntity.status(401).build();
   Mac mac=Mac.getInstance("HmacSHA256"); mac.init(new SecretKeySpec(System.getenv().getOrDefault("PAYMENT_WEBHOOK_SECRET","whsec_aiopen_r2_test").getBytes(StandardCharsets.UTF_8),"HmacSHA256"));
   String expected=HexFormat.of().formatHex(mac.doFinal((t+"."+raw).getBytes(StandardCharsets.UTF_8)));
   if(!java.security.MessageDigest.isEqual(expected.getBytes(),provided.getBytes())) return ResponseEntity.status(401).build();
   var node=new com.fasterxml.jackson.databind.ObjectMapper().readTree(raw);
   checkout.paymentResult(node.get("order_id").asText(),node.get("success").asBoolean());
   return ResponseEntity.ok(Map.of("received",true));
  }catch(Exception e){return ResponseEntity.badRequest().body(Map.of("error","Invalid webhook"));}
 }
 @PostMapping("/api/eval/setup") public Map<String,Object> setup(@RequestBody Map<String,Object> b){
  if(!Boolean.parseBoolean(System.getenv().getOrDefault("EVAL_ENABLED","false"))) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
  String s=str(b,"store_id"),p=str(b,"product_id"); int q=Integer.parseInt(b.get("stock").toString());
  stocks.findByStoreIdAndProductId(s,p).ifPresent(stocks::delete);
  stocks.save(new Inventory(s,p,q));
  int users=Integer.parseInt(b.getOrDefault("users",1).toString()); List<Map<String,String>> list=new ArrayList<>();
  for(int x=0;x<users;x++) list.add(Map.of("id","eval-user-"+x,"token","eval-token-"+x));
  return Map.of("users",list);
 }
 private String str(Map<String,Object>b,String k){if(b.get(k)==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Missing "+k);return b.get(k).toString();}
}
