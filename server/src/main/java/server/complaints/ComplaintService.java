package server.complaints;

import entities.data.events.Order;
import entities.data.feedback.complaints.Complaint;
import entities.data.feedback.complaints.ComplaintHandlingProposal;
import entities.data.feedback.complaints.resolutions.*;
import entities.data.users.CustomerServiceRep;
import entities.data.users.SystemAdmin;
import entities.data.users.User;
import entities.utils.communication.payloads.requests.DecideProposalRequest;
import entities.utils.communication.payloads.requests.ProposeResolutionRequest;
import entities.utils.communication.payloads.responses.ComplaintInfo;
import entities.utils.communication.payloads.responses.ProposalInfo;
import server.auth.RequestFailedException;
import server.db.DBControl;

import java.util.*;

/**
 * Complaint handling: the customer service rep proposes resolutions, the system admin approves or rejects them.
 */
public class ComplaintService {
    private static final int WARNING_MAX = 1000; // size of the warn_contents column

    private final DBControl db;

    //ctor
    public ComplaintService(DBControl db) {
        this.db = db;
    }

    //funcs
    public List<ComplaintInfo> getComplaints() {
        // the names are loaded together with the complaints, they can't be loaded after the session is closed
        List<Complaint> complaints = db.request(Complaint.class, null,
                List.of("order.event.client", "order.supplier"));
        List<ComplaintInfo> result = new ArrayList<>();
        for (Complaint complaint : complaints) {
            Order order = complaint.getOrder();
            result.add(new ComplaintInfo(complaint.getId(), complaint.getStatus(), complaint.getDescription(),
                    order.getEvent().getClient().getFullName(), order.getSupplier().getFullName(),
                    order.getPrice(), order.getDateTime()));
        }
        return result;
    }

    // saves the proposal, it waits for the approval of the system admin
    public void proposeResolution(User loggedInUser, ProposeResolutionRequest request) throws RequestFailedException {
        if (!(loggedInUser instanceof CustomerServiceRep)) {
            throw new RequestFailedException("Only customer service can propose a resolution");
        }
        if (!request.isIncludeWarning() && !request.isIncludeDiscount()) {
            throw new RequestFailedException("Choose at least one resolution");
        }

        Set<ComplaintResolution> resolutions = new HashSet<>();
        if (request.isIncludeWarning()) {
            String text = request.getWarningText() == null ? "" : request.getWarningText().trim();
            if (text.isEmpty() || text.length() > WARNING_MAX) {
                throw new RequestFailedException("The warning must be 1-" + WARNING_MAX + " characters long");
            }
            resolutions.add(new WarnSupplierResolution(text));
        }
        if (request.isIncludeDiscount()) {
            double percent = request.getDiscountPercent();
            // written this way so that NaN is rejected too
            if (!(percent >= 1 && percent <= 100)) {
                throw new RequestFailedException("The discount must be between 1 and 100 percent");
            }
            resolutions.add(new DiscountResolution(percent / 100)); // 10% is saved as 0.1
        }

        Complaint complaint = db.findById(Complaint.class, request.getComplaintId());
        if (complaint == null) {
            throw new RequestFailedException("The complaint doesn't exist");
        }
        // the ctor sets the proposal's status to PENDING
        if (!db.saveProposal(new ComplaintHandlingProposal(complaint, resolutions, (CustomerServiceRep) loggedInUser))) {
            throw new RequestFailedException("This complaint is already being handled");
        }
    }

    public List<ProposalInfo> getProposals() {
        // everything is loaded together, like in getComplaints
        List<ComplaintHandlingProposal> proposals = db.request(ComplaintHandlingProposal.class, null,
                List.of("complaint.order.event.client", "complaint.order.supplier",
                        "proposer", "decisionMaker", "proposedResolutions"));
        List<ProposalInfo> result = new ArrayList<>();
        for (ComplaintHandlingProposal proposal : proposals) {
            result.add(toInfo(proposal));
        }
        return result;
    }

    // approving closes the complaint, rejecting returns it to the customer service rep
    public void decideProposal(User loggedInUser, DecideProposalRequest request) throws RequestFailedException {
        if (!(loggedInUser instanceof SystemAdmin)) {
            throw new RequestFailedException("Only a system admin can decide on a proposal");
        }
        if (!db.decideProposal(request.getProposalId(), (SystemAdmin) loggedInUser, request.isApproved())) {
            throw new RequestFailedException("This proposal has already been decided");
        }
    }

    //helper funcs
    private ProposalInfo toInfo(ComplaintHandlingProposal proposal) {
        String warningText = null;
        double discountFactor = 0;
        boolean hasWarning = false;
        boolean hasDiscount = false;
        for (ComplaintResolution resolution : proposal.getProposedResolutions()) {
            if (resolution instanceof WarnSupplierResolution) {
                hasWarning = true;
                warningText = ((WarnSupplierResolution) resolution).getContents();
            } else if (resolution instanceof DiscountResolution) {
                hasDiscount = true;
                discountFactor = ((DiscountResolution) resolution).getDiscountFactor();
            }
        }
        Complaint complaint = proposal.getComplaint();
        Order order = complaint.getOrder();
        SystemAdmin decisionMaker = proposal.getDecisionMaker(); // null until decided
        return new ProposalInfo(proposal.getId(), proposal.getStatus(), complaint.getId(), complaint.getDescription(),
                order.getEvent().getClient().getFullName(), order.getSupplier().getFullName(),
                order.getDateTime(), order.getPrice(), proposal.getProposer().getFullName(),
                decisionMaker == null ? null : decisionMaker.getFullName(),
                hasWarning, warningText, hasDiscount, discountFactor);
    }
}
