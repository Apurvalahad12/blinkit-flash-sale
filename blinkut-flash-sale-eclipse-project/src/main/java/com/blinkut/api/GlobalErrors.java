package com.blinkut.api;
import com.blinkut.service.InventoryService; import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class GlobalErrors {
 @ExceptionHandler(InventoryService.SoldOutException.class) public ResponseEntity<?> sold(){return ResponseEntity.status(409).body(java.util.Map.of("error","SOLD_OUT"));}
 @ExceptionHandler(IllegalArgumentException.class) public ResponseEntity<?> bad(Exception e){return ResponseEntity.badRequest().body(java.util.Map.of("error",e.getMessage()));}
 @ExceptionHandler(IllegalStateException.class) public ResponseEntity<?> conflict(Exception e){return ResponseEntity.status(409).body(java.util.Map.of("error",e.getMessage()));}
}
