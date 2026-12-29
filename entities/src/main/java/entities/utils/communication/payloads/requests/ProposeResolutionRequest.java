package entities.utils.communication.payloads.requests;

import entities.utils.communication.payloads.Payload;

// the proposer is identified by the connection, so there is no user id here
public class ProposeResolutionRequest extends Payload {
    private static final long serialVersionUID = 1L;

    //fields
    private final int complaintId;
    private final boolean includeWarning;
    private final String warningText;
    private final boolean includeDiscount;
    private final double discountPercent; // 1-100

    //ctor
    public ProposeResolutionRequest(int complaintId, boolean includeWarning, String warningText,
                                    boolean includeDiscount, double discountPercent) {
        this.complaintId = complaintId;
        this.includeWarning = includeWarning;
        this.warningText = warningText;
        this.includeDiscount = includeDiscount;
        this.discountPercent = discountPercent;
    }

    //getters
    public int getComplaintId() {
        return complaintId;
    }

    public boolean isIncludeWarning() {
        return includeWarning;
    }

    public String getWarningText() {
        return warningText;
    }

    public boolean isIncludeDiscount() {
        return includeDiscount;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }
}
