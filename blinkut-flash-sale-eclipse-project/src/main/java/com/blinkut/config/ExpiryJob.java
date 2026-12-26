package com.blinkut.config;
import com.blinkut.service.InventoryService; import org.springframework.scheduling.annotation.Scheduled; import org.springframework.stereotype.Component;
@Component public class ExpiryJob { private final InventoryService s; public ExpiryJob(InventoryService s){this.s=s;} @Scheduled(fixedDelay=5000) public void expire(){s.expireReservations();} }
