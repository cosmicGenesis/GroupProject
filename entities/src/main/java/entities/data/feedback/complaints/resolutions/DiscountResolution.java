package entities.data.feedback.complaints.resolutions;

import entities.data.feedback.complaints.ComplaintHandlingProposal;

import javax.persistence.*;

@Entity
@DiscriminatorValue("DISCOUNT")
public class DiscountResolution extends ComplaintResolution {
    private static final long serialVersionUID = 1L;

    // needs to stay nullable due to single table solution
    @Column(name = "discount_factor")
    private Double discountFactor;

    //ctors
    public DiscountResolution() {}
    public DiscountResolution(Double discountFactor) { this.discountFactor = discountFactor; }
    public DiscountResolution(ComplaintHandlingProposal proposal, Double discountFactor) {
        super(proposal);
        this.discountFactor = discountFactor;
    }

    //getters/setters
    public Double getDiscountFactor() { return discountFactor; }
    public void setDiscountFactor(Double discountFactor) { this.discountFactor = discountFactor; }
}