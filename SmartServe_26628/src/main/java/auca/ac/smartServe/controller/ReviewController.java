package auca.ac.smartServe.controller;


import auca.ac.smartServe.model.Review;
import auca.ac.smartServe.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
//import java.util.Optional;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping
    public Review create(@RequestBody Review review) {
        review.setReviewedAt(LocalDateTime.now());
        return reviewService.save(review);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Review> getById(@PathVariable Long id) {
        return reviewService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/provider/{providerId}")
    public Page<Review> getByProvider(@PathVariable Long providerId, Pageable pageable) {
        return reviewService.findByProvider(providerId, pageable);
    }

    @GetMapping("/provider/{providerId}/rating")
    public ResponseEntity<Double> getAverageRating(@PathVariable Long providerId) {
        Double avg = reviewService.getAverageRating(providerId);
        return avg != null ? ResponseEntity.ok(avg) : ResponseEntity.ok(0.0);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Review> update(@PathVariable Long id, @RequestBody Review review) {
        return reviewService.findById(id)
                .map(existing -> {
                    review.setId(id);
                    review.setReviewedAt(existing.getReviewedAt());
                    return ResponseEntity.ok(reviewService.save(review));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Review> partialUpdate(@PathVariable Long id, @RequestBody java.util.Map<String, Object> updates) {
        return reviewService.findById(id)
                .map(existing -> {
                    if (updates.containsKey("rating")) existing.setRating((Integer) updates.get("rating"));
                    if (updates.containsKey("comment")) existing.setComment((String) updates.get("comment"));
                    return ResponseEntity.ok(reviewService.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (reviewService.findById(id).isPresent()) {
            reviewService.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
