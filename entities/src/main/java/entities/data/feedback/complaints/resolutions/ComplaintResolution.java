package entities.data.feedback.complaints.resolutions;

import entities.data.feedback.complaints.ComplaintHandlingProposal;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name="complaint_resolutions")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name="resolution_type",discriminatorType = DiscriminatorType.STRING)
public abstract class ComplaintResolution implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proposal_id", nullable = false)
    private ComplaintHandlingProposal proposal;

    //ctors
    public ComplaintResolution() {
    }

    public ComplaintResolution(ComplaintHandlingProposal proposal) {
        this.proposal = proposal;
    }

    //getters/setters
    public ComplaintHandlingProposal getProposal() {
        return proposal;
    }

    public void setProposal(ComplaintHandlingProposal proposal) {
        this.proposal = proposal;
    }

    public int getId() {
        return id;
    }

    //funcs
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComplaintResolution)) return false;
        ComplaintResolution that = (ComplaintResolution) o;
        return id != 0 && id == that.id;
    }

    @Override
    public int hashCode() {
        return ComplaintResolution.class.hashCode();
    }
}
