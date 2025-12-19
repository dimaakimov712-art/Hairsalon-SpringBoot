package com.hairsalon.repository;

import com.hairsalon.model.Review;
import com.hairsalon.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByMaster(User master);
    List<Review> findByClient(User client);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.master = ?1")
    Double getAverageRatingByMaster(User master);
}

