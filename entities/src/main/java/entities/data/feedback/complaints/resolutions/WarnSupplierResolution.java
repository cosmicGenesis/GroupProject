package entities.data.feedback.complaints.resolutions;

import entities.data.feedback.complaints.ComplaintHandlingProposal;

import javax.persistence.*;

@Entity
@DiscriminatorValue("WARN_SUPPLIER")
public class WarnSupplierResolution extends ComplaintResolution {
    private static final long serialVersionUID = 1L;

    // needs to stay nullable due to single table solution
    @Column(name = "warn_contents", length = 1000)
    private String contents;

    //ctors
    public WarnSupplierResolution() {}
    public WarnSupplierResolution(String contents) { this.contents = contents; }
    public WarnSupplierResolution(ComplaintHandlingProposal proposal, String contents) {
        super(proposal);
        this.contents = contents;
    }

    //getters/setters
    public String getContents() { return contents; }
    public void setContents(String contents) { this.contents = contents; }
}
