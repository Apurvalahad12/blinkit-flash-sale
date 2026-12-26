package com.blinkut.model;
import jakarta.persistence.*;
@Entity @Table(name="inventory", uniqueConstraints=@UniqueConstraint(columnNames={"store_id","product_id"}))
public class Inventory {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(name="store_id",nullable=false) public String storeId;
 @Column(name="product_id",nullable=false) public String productId;
 @Column(nullable=false) public int available;
 @Column(nullable=false) public int reserved;
 @Version public long version;
 protected Inventory(){}
 public Inventory(String s,String p,int q){storeId=s;productId=p;available=q;reserved=0;}
}
