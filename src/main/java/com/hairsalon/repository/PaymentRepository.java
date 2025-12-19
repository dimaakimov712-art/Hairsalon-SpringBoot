package com.hairsalon.repository;

import com.hairsalon.model.Payment;
import com.hairsalon.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByUser(User user);
    List<Payment> findByStatus(String status);
}

