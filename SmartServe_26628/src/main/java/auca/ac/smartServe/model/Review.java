package auca.ac.smartServe.model;


import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int rating; // 1-5
    private String comment;

    @Column(nullable = false)
    private LocalDateTime reviewedAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "reviewer_id", nullable = false)
    private User reviewer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "reviewee_id", nullable = false)
    private User reviewee;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "service_id", nullable = false)
    private Service service;
    // Getters and Setters
    public Long getId() {
         return id;
         }
    public void setId(Long id) {
         this.id = id; 
        }

    public int getRating() {
         return rating;
         }
    public void setRating(int rating) { 
        this.rating = rating;
     }

    public String getComment() {
         return comment;
         }
    public void setComment(String comment) {
         this.comment = comment; 
        }

    public LocalDateTime getReviewedAt() {
         return reviewedAt; 
        }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }

    public User getReviewer() {
         return reviewer;
         }
    public void setReviewer(User reviewer) { this.reviewer = reviewer; }

    public User getReviewee() {
         return reviewee;
        }
    public void setReviewee(User reviewee) {
         this.reviewee = reviewee;
         }

    public Service getService() {
         return service; 
        }
    public void setService(Service service) { this.service = service; }
}
