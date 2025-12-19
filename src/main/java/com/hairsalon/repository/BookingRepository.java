package com.hairsalon.repository;

import com.hairsalon.model.Booking;
import com.hairsalon.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByClient(User client);
    List<Booking> findByMaster(User master);
    List<Booking> findByStatus(String status);
    List<Booking> findByMasterAndStatus(User master, String status);
}

