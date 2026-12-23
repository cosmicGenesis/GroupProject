package entities.data.feedback.complaints;

import entities.data.feedback.complaints.resolutions.ComplaintResolution;
import entities.data.users.CustomerServiceRep;
import entities.data.users.SystemAdmin;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name="handling_proposals")
public class ComplaintHandlingProposal implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum ProposalStatus{
        PENDING,
        APPROVED,
        REJECTED,
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Enumerated(value = EnumType.STRING)
    @Column(name="proposal_status")
    private ProposalStatus status;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "complaint_id",nullable = false)
    private Complaint complaint;

    @OneToMany(
            mappedBy = "proposal",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private Set<ComplaintResolution> proposedResolutions = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proposer_id",nullable = false)
    private CustomerServiceRep proposer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "decision_maker_id",nullable = true)
    private SystemAdmin decisionMaker;

    //ctors
    public ComplaintHandlingProposal() {
    }

    public ComplaintHandlingProposal(Complaint complaint, Set<ComplaintResolution> proposedResolutions,
                                     CustomerServiceRep proposer) {
        this.complaint = complaint;
        setProposedResolutions(proposedResolutions);
        this.proposer = proposer;
        this.status = ProposalStatus.PENDING;
    }

    //getters/setters
    public ProposalStatus getStatus() {
        return status;
    }

    public void setStatus(ProposalStatus status) {
        this.status = status;
    }

    public Complaint getComplaint() {
        return complaint;
    }

    public void setComplaint(Complaint complaint) {
        this.complaint = complaint;
    }

    public Set<ComplaintResolution> getProposedResolutions() {
        return proposedResolutions;
    }

    public void setProposedResolutions(Set<ComplaintResolution> proposedResolutions) {
        if (this.proposedResolutions == proposedResolutions) {
            return; // prevents wiping the set if someone passes this.getProposedResolutions() back in
        }

        // Clear existing resolutions and break their back-reference safely
        for (ComplaintResolution old : new ArrayList<>(this.proposedResolutions)) {
            removeResolution(old);
        }

        // Add incoming resolutions while syncing the owning site reference
        if (proposedResolutions != null) {
            for (ComplaintResolution res : proposedResolutions) {
                addResolution(res);
            }
        }
    }

    public CustomerServiceRep getProposer() {
        return proposer;
    }

    public void setProposer(CustomerServiceRep proposer) {
        this.proposer = proposer;
    }

    public SystemAdmin getDecisionMaker() {
        return decisionMaker;
    }

    public void setDecisionMaker(SystemAdmin decisionMaker) {
        this.decisionMaker = decisionMaker;
    }

    public int getId() {
        return id;
    }

    //adders/removers
    public void addResolution(ComplaintResolution res) {
        res.setProposal(this);
        this.proposedResolutions.add(res);
    }

    public void removeResolution(ComplaintResolution res) {
        if(this.proposedResolutions.remove(res)) {
            res.setProposal(null);
        }
    }
}
