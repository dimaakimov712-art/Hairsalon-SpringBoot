package com.hairsalon.service;

import com.hairsalon.model.Review;
import com.hairsalon.model.User;
import com.hairsalon.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;

    public Review save(Review review) {
        return reviewRepository.save(review);
    }

    public List<Review> findByMaster(User master) {
        return reviewRepository.findByMaster(master);
    }

    public List<Review> findAll() {
        return reviewRepository.findAll();
    }

    public Optional<Review> findById(Long id) {
        return reviewRepository.findById(id);
    }

    public void delete(Long id) {
        reviewRepository.deleteById(id);
    }

    public Double getAverageRating(User master) {
        return reviewRepository.getAverageRatingByMaster(master);
    }
}

