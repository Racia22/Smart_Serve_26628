package auca.ac.smartServe.service;


import auca.ac.smartServe.model.Review;
import auca.ac.smartServe.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    public Review save(Review review) {
        return reviewRepository.save(review);
    }

    public Optional<Review> findById(Long id) {
        return reviewRepository.findById(id);
    }

    public Page<Review> findByProvider(Long providerId, Pageable pageable) {
        return reviewRepository.findByRevieweeId(providerId, pageable);
    }

    public Double getAverageRating(Long providerId) {
        return reviewRepository.getAverageRatingForProvider(providerId);
    }

    public void deleteById(Long id) {
        reviewRepository.deleteById(id);
    }
}
