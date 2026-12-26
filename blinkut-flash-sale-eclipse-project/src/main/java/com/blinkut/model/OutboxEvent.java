package com.blinkut.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="outbox_events")
public class OutboxEvent {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public String eventType;
 @Column(nullable=false) public String aggregateKey;
 @Column(nullable=false,length=8000) public String payload;
 @Column(nullable=false) public Instant createdAt=Instant.now();
 public Instant publishedAt;
 protected OutboxEvent(){}
 public OutboxEvent(String t,String k,String p){eventType=t;aggregateKey=k;payload=p;}
}
