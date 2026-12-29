package entities.utils.communication.payloads.responses;

import entities.data.feedback.complaints.ComplaintHandlingProposal.ProposalStatus;
import entities.utils.communication.payloads.Payload;

import java.time.LocalDateTime;

// one row in the proposals list, holds only what the screens show
public class ProposalInfo extends Payload {
    private static final long serialVersionUID = 1L;

    //fields
    private final int id;
    private final ProposalStatus status;
    private final int complaintId;
    private final String complaintDescription;
    private final String clientName;
    private final String supplierName;
    private final LocalDateTime serviceDate;
    private final double price;
    private final String proposerName;
    private final String decisionMakerName; // null if not decided yet
    private final boolean hasWarning;
    private final String warningText; // null if there is no warning
    private final boolean hasDiscount;
    private final double discountFactor; // 0.1 means 10%, 0 if there is no discount

    //ctor
    public ProposalInfo(int id, ProposalStatus status, int complaintId, String complaintDescription,
                        String clientName, String supplierName, LocalDateTime serviceDate, double price,
                        String proposerName, String decisionMakerName, boolean hasWarning, String warningText,
                        boolean hasDiscount, double discountFactor) {
        this.id = id;
        this.status = status;
        this.complaintId = complaintId;
        this.complaintDescription = complaintDescription;
        this.clientName = clientName;
        this.supplierName = supplierName;
        this.serviceDate = serviceDate;
        this.price = price;
        this.proposerName = proposerName;
        this.decisionMakerName = decisionMakerName;
        this.hasWarning = hasWarning;
        this.warningText = warningText;
        this.hasDiscount = hasDiscount;
        this.discountFactor = discountFactor;
    }

    //getters
    public int getId() {
        return id;
    }

    public ProposalStatus getStatus() {
        return status;
    }

    public int getComplaintId() {
        return complaintId;
    }

    public String getComplaintDescription() {
        return complaintDescription;
    }

    public String getClientName() {
        return clientName;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public LocalDateTime getServiceDate() {
        return serviceDate;
    }

    public double getPrice() {
        return price;
    }

    public String getProposerName() {
        return proposerName;
    }

    public String getDecisionMakerName() {
        return decisionMakerName;
    }

    public boolean isHasWarning() {
        return hasWarning;
    }

    public String getWarningText() {
        return warningText;
    }

    public boolean isHasDiscount() {
        return hasDiscount;
    }

    public double getDiscountFactor() {
        return discountFactor;
    }
}
