package entities.utils.communication.payloads.requests;

import entities.utils.communication.payloads.Payload;

// the decision maker is identified by the connection, so there is no user id here
public class DecideProposalRequest extends Payload {
    private static final long serialVersionUID = 1L;

    //fields
    private final int proposalId;
    private final boolean approved; // false means rejected

    //ctor
    public DecideProposalRequest(int proposalId, boolean approved) {
        this.proposalId = proposalId;
        this.approved = approved;
    }

    //getters
    public int getProposalId() {
        return proposalId;
    }

    public boolean isApproved() {
        return approved;
    }
}
