package com.blinkut.repo;
import com.blinkut.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant; import java.util.List;
public interface ReservationRepository extends JpaRepository<Reservation,String> { List<Reservation> findByStatusAndExpiresAtBefore(String status,Instant now); }
