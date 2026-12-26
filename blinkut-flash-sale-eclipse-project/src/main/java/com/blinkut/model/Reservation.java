package com.blinkut.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="reservations")
public class Reservation {
 @Id public String id;
 @Column(nullable=false) public String storeId;
 @Column(nullable=false) public String productId;
 public int qty;
 @Column(nullable=false) public String status;
 @Column(nullable=false) public Instant expiresAt;
 public String userId;
 protected Reservation(){}
 public Reservation(String id,String s,String p,int q,String u,Instant e){this.id=id;storeId=s;productId=p;qty=q;userId=u;expiresAt=e;status="RESERVED";}
}
