package com.blinkut.service;
import com.blinkut.repo.OutboxRepository; import org.springframework.scheduling.annotation.Scheduled; import org.springframework.stereotype.Component; import org.springframework.transaction.annotation.Transactional; import java.time.Instant;
@Component
public class OutboxPublisher {
 private final OutboxRepository repo;
 public OutboxPublisher(OutboxRepository r){repo=r;}
 @Scheduled(fixedDelay=1000) @Transactional public void publish(){
  for(var e:repo.findTop100ByPublishedAtIsNullOrderByIdAsc()){
   // Durable outbox polling. Replace this log publisher with Rabbit/Kafka binding for production.
   System.out.println("{\"event\":\""+e.eventType+"\",\"key\":\""+e.aggregateKey+"\",\"payload\":"+e.payload+"}");
   e.publishedAt=Instant.now(); repo.save(e);
  }
 }
}
