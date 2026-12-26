package com.blinkut.repo;
import com.blinkut.model.Inventory;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
public interface InventoryRepository extends JpaRepository<Inventory,Long> {
 Optional<Inventory> findByStoreIdAndProductId(String storeId,String productId);
 @Modifying @Query("update Inventory i set i.available=i.available-:q, i.reserved=i.reserved+:q where i.storeId=:s and i.productId=:p and i.available>=:q")
 int reserve(@Param("s") String s,@Param("p") String p,@Param("q") int q);
 @Modifying @Query("update Inventory i set i.available=i.available+:q, i.reserved=i.reserved-:q where i.storeId=:s and i.productId=:p and i.reserved>=:q")
 int release(@Param("s") String s,@Param("p") String p,@Param("q") int q);
 @Modifying @Query("update Inventory i set i.reserved=i.reserved-:q where i.storeId=:s and i.productId=:p and i.reserved>=:q")
 int confirm(@Param("s") String s,@Param("p") String p,@Param("q") int q);
}
