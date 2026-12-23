package entities.data.feedback.reviews;

import entities.data.events.Order;
import entities.data.users.Supplier;
import org.hibernate.annotations.Check;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name="reviews")
@Check(constraints = "rating BETWEEN 1 AND 5")
public class Review implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum ReviewStatus {
        PENDING,
        CONFIRMED,
        REJECTED
    }

    //fields
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name="contents")
    private String contents;

    @Column(name="rating",nullable = false)
    private int rating;

    @Column(name="submit_date",nullable = false)
    private LocalDateTime date;

    @Enumerated(value = EnumType.STRING)
    @Column(name="status",nullable = false)
    private ReviewStatus status;

    //add images
    @OneToMany(
            mappedBy = "review",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private Set<ReviewImage> images = new HashSet<>();

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="order_id",nullable = false,unique = true)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="supplier_id",nullable = false)
    private Supplier supplier;

    //ctor
    public Review() {
    }

    public Review(String contents, int rating, LocalDateTime date, ReviewStatus status,
                  Set<ReviewImage> images, Order order, Supplier supplier) {
        this.contents = contents;
        setRating(rating);
        this.date = date;
        this.status = status;
        setImages(images);
        this.order = order;
        this.supplier = supplier;
    }

    //getters/setters
    public String getContents() {
        return contents;
    }

    public void setContents(String contents) {
        this.contents = contents;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        this.rating = rating;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public ReviewStatus getStatus() {
        return status;
    }

    public void setStatus(ReviewStatus status) {
        this.status = status;
    }

    public Set<ReviewImage> getImages() {
        return images;
    }

    public void setImages(Set<ReviewImage> images) {
        if (this.images == images) {
            return; // prevents wiping the set if someone passes review.getImages() back in
        }

        // Clear existing images and break their back-reference safely
        for (ReviewImage old : new ArrayList<>(this.images)) {
            removeImage(old);
        }

        // Add incoming images while syncing the owning site reference
        if (images != null) {
            for (ReviewImage img : images) {
                addImage(img);
            }
        }
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public int getId() {
        return id;
    }

    //adders/removers
    public void addImage(ReviewImage img) {
        img.setReview(this);
        this.images.add(img);
    }

    public void removeImage(ReviewImage img) {
        if(this.images.remove(img)){
            img.setReview(null);
        }
    }

    //funcs

    @Override
    public boolean equals(Object o) {
        if(this==o) {return true;}
        if (!(o instanceof Review)) return false;
        Review review = (Review) o;
        return id != 0 && id == review.id;
    }

    @Override
    public int hashCode() {
        return Review.class.hashCode();
    }
}
