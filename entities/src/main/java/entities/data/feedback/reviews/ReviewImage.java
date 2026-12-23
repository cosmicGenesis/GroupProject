package entities.data.feedback.reviews;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name="review_images")
public class ReviewImage implements Serializable {
    private static final long serialVersionUID = 1L;

    //fields
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Lob
    @Column(name="image_data",columnDefinition = "MEDIUMBLOB",nullable = false)
    private byte[] data;

    @Column(name="file_name")
    private String fileName;

    @Column(name="content_type")
    private String contentType; //eg "image/png", "image/jpeg"

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="review_id",nullable = false)
    private Review review;

    //ctors
    public ReviewImage() {
    }

    public ReviewImage(byte[] data, String fileName, String contentType, Review review) {
        this.data = data;
        this.fileName = fileName;
        this.contentType = contentType;
        this.review = review;
    }

    //getters/setters
    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public Review getReview() {
        return review;
    }

    public void setReview(Review review) {
        this.review = review;
    }

    public int getId() {
        return id;
    }

    //funcs

    @Override
    public boolean equals(Object o) {
        if(this==o) {return true;}
        if (!(o instanceof ReviewImage)) return false;
        ReviewImage that = (ReviewImage) o;
        return id != 0 && id == that.id;
    }

    @Override
    public int hashCode() {
        return ReviewImage.class.hashCode();
    }
}
