package server.complaints;

import entities.data.events.Event;
import entities.data.events.Order;
import entities.data.feedback.complaints.Complaint;
import entities.data.feedback.complaints.Complaint.ComplaintStatus;
import entities.data.feedback.complaints.ComplaintHandlingProposal.ProposalStatus;
import entities.data.users.*;
import entities.utils.communication.payloads.requests.DecideProposalRequest;
import entities.utils.communication.payloads.requests.ProposeResolutionRequest;
import entities.utils.communication.payloads.responses.ComplaintInfo;
import entities.utils.communication.payloads.responses.ProposalInfo;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import server.auth.PasswordHasher;
import server.auth.RequestFailedException;
import server.db.DBControl;
import server.db.DemoData;
import server.db.MySqlTestSupport;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class ComplaintServiceTest {
    private static final LocalDateTime DATE = LocalDateTime.of(2027, 6, 1, 19, 0);
    private static final AtomicInteger counter = new AtomicInteger();

    private static Connection jdbc;
    private static DBControl db;
    private static ComplaintService service;
    private static CustomerServiceRep rep;
    private static SystemAdmin admin;

    @BeforeClass
    public static void connect() throws Exception {
        jdbc = MySqlTestSupport.connect();
        db = DBControl.getInstance();
        service = new ComplaintService(db);
        rep = new CustomerServiceRep("complaints_rep", "secret_password", "Rep");
        admin = new SystemAdmin("complaints_admin", "secret_password", "Admin");
        assertTrue(db.create(rep) && db.create(admin));
    }

    @AfterClass
    public static void disconnect() throws SQLException {
        if (jdbc != null) {
            jdbc.close();
        }
    }

    //list
    @Test
    public void getComplaintsReturnsNamesWithoutPasswords() throws Exception {
        int id = savedComplaintId();
        ComplaintInfo info = findInfo(id);
        assertEquals("Dana Client", info.getClientName());
        assertEquals("DJ Supplier", info.getSupplierName());
        assertEquals("Late", info.getDescription());
        assertEquals(ComplaintStatus.PENDING, info.getStatus());
        assertEquals(1000, info.getPrice(), 0);
        assertEquals(DATE, info.getServiceDate());

        assertNoPasswords(service.getComplaints());
    }

    //proposal
    @Test
    public void validProposalIsSavedAndUpdatesComplaint() throws Exception {
        int id = savedComplaintId();
        service.proposeResolution(rep, new ProposeResolutionRequest(id, true, " Be on time ", true, 10));

        assertEquals(ComplaintStatus.IN_PROCESSING, findInfo(id).getStatus());
        assertEquals(1, count("SELECT COUNT(*) FROM handling_proposals WHERE complaint_id = ? AND proposer_id = ?"
                + " AND proposal_status = 'PENDING' AND decision_maker_id IS NULL", id, rep.getId()));
        assertEquals(2, countResolutions(id, "1 = 1"));
        assertEquals(1, countResolutions(id, "r.warn_contents = 'Be on time'"));
        assertEquals(1, countResolutions(id, "ABS(r.discount_factor - 0.1) < 0.0001"));
    }

    @Test
    public void singleResolutionIsEnough() throws Exception {
        int warned = savedComplaintId();
        service.proposeResolution(rep, new ProposeResolutionRequest(warned, true, "a".repeat(1000), false, 0));
        assertEquals(1, countResolutions(warned, "r.resolution_type = 'WARN_SUPPLIER'"));

        int discounted = savedComplaintId();
        service.proposeResolution(rep, new ProposeResolutionRequest(discounted, false, null, true, 100));
        assertEquals(1, countResolutions(discounted, "r.resolution_type = 'DISCOUNT'"));
    }

    @Test
    public void secondProposalIsRejected() throws Exception {
        int id = savedComplaintId();
        ProposeResolutionRequest request = new ProposeResolutionRequest(id, false, null, true, 10);
        service.proposeResolution(rep, request);
        assertFails("This complaint is already being handled", rep, request);
        assertEquals(1, countProposals(id));
    }

    @Test
    public void invalidProposalsAreRejected() throws Exception {
        int id = savedComplaintId();
        assertFails("Choose at least one resolution", rep, new ProposeResolutionRequest(id, false, null, false, 0));

        String discountError = "The discount must be between 1 and 100 percent";
        for (double percent : new double[]{150, 0, -5, Double.NaN}) {
            assertFails(discountError, rep, new ProposeResolutionRequest(id, false, null, true, percent));
        }

        String warningError = "The warning must be 1-1000 characters long";
        for (String text : new String[]{null, "  ", "a".repeat(1001)}) {
            assertFails(warningError, rep, new ProposeResolutionRequest(id, true, text, false, 0));
        }

        assertFails("The complaint doesn't exist", rep, new ProposeResolutionRequest(-1, false, null, true, 10));
        assertFails("Only customer service can propose a resolution", new Client(),
                new ProposeResolutionRequest(id, false, null, true, 10));

        assertEquals(ComplaintStatus.PENDING, findInfo(id).getStatus());
        assertEquals(0, countProposals(id));
    }

    //decision
    @Test
    public void getProposalsReturnsDetailsWithoutPasswords() throws Exception {
        int complaintId = savedComplaintId();
        service.proposeResolution(rep, new ProposeResolutionRequest(complaintId, true, "Be on time", true, 10));

        List<ProposalInfo> proposals = findProposals(complaintId);
        assertEquals(1, proposals.size()); // two resolutions, but only one row
        ProposalInfo info = proposals.get(0);
        assertEquals(ProposalStatus.PENDING, info.getStatus());
        assertEquals("Late", info.getComplaintDescription());
        assertEquals("Dana Client", info.getClientName());
        assertEquals("DJ Supplier", info.getSupplierName());
        assertEquals(DATE, info.getServiceDate());
        assertEquals(1000, info.getPrice(), 0);
        assertEquals("Rep", info.getProposerName());
        assertNull(info.getDecisionMakerName());
        assertTrue(info.isHasWarning());
        assertEquals("Be on time", info.getWarningText());
        assertTrue(info.isHasDiscount());
        assertEquals(0.1, info.getDiscountFactor(), 0.0001);

        assertNoPasswords(service.getProposals());
    }

    @Test
    public void approvingClosesTheComplaint() throws Exception {
        int complaintId = savedComplaintId();
        int proposalId = savedProposalId(complaintId);
        service.decideProposal(admin, new DecideProposalRequest(proposalId, true));

        ProposalInfo info = findProposals(complaintId).get(0);
        assertEquals(ProposalStatus.APPROVED, info.getStatus());
        assertEquals("Admin", info.getDecisionMakerName());
        assertFalse(info.isHasWarning());
        assertNull(info.getWarningText());
        assertEquals(ComplaintStatus.PROCESSED, findInfo(complaintId).getStatus());
    }

    @Test
    public void rejectingAllowsANewProposal() throws Exception {
        int complaintId = savedComplaintId();
        int rejectedId = savedProposalId(complaintId);
        service.decideProposal(admin, new DecideProposalRequest(rejectedId, false));

        ProposalInfo rejected = findProposals(complaintId).get(0);
        assertEquals(ProposalStatus.REJECTED, rejected.getStatus());
        assertEquals("Admin", rejected.getDecisionMakerName());
        assertEquals(ComplaintStatus.PENDING, findInfo(complaintId).getStatus());

        // the rejected proposal is kept next to the new one
        service.proposeResolution(rep, new ProposeResolutionRequest(complaintId, true, "Be on time", false, 0));
        assertEquals(ComplaintStatus.IN_PROCESSING, findInfo(complaintId).getStatus());
        List<ProposalInfo> proposals = findProposals(complaintId);
        assertEquals(2, proposals.size());
        for (ProposalInfo info : proposals) {
            assertEquals(info.getId() == rejectedId ? ProposalStatus.REJECTED : ProposalStatus.PENDING,
                    info.getStatus());
        }
    }

    @Test
    public void invalidDecisionsAreRejected() throws Exception {
        int complaintId = savedComplaintId();
        int proposalId = savedProposalId(complaintId);
        assertDecisionFails("Only a system admin can decide on a proposal", rep, proposalId, true);
        assertEquals(ProposalStatus.PENDING, findProposals(complaintId).get(0).getStatus());

        service.decideProposal(admin, new DecideProposalRequest(proposalId, true));
        assertDecisionFails("This proposal has already been decided", admin, proposalId, false);
        assertDecisionFails("This proposal has already been decided", admin, proposalId, true);
        assertEquals(ProposalStatus.APPROVED, findProposals(complaintId).get(0).getStatus());
        assertEquals(ComplaintStatus.PROCESSED, findInfo(complaintId).getStatus());
    }

    //demo data
    @Test
    public void demoDataIsAddedOnce() throws Exception {
        DemoData.addIfMissing(db);
        DemoData.addIfMissing(db);
        assertEquals(2, count("SELECT COUNT(*) FROM complaints c JOIN orders o ON o.order_id = c.order_id"
                + " JOIN events e ON e.id = o.event_id JOIN users u ON u.id = e.client_id"
                + " WHERE u.username = 'client1' AND c.complaint_status = 'PENDING' AND o.order_status = 'CANCELED'"));
        assertTrue(db.findUserByUsername("admin1") instanceof SystemAdmin);
        User demoRep = db.findUserByUsername("rep1");
        assertTrue(demoRep instanceof CustomerServiceRep);
        assertTrue(PasswordHasher.verify("demo1234", demoRep.getPassword()));
    }

    //helper funcs
    private static int savedComplaintId() {
        int number = counter.incrementAndGet();
        Client client = new Client("complaints_client" + number, "secret_password", "Dana Client", 0);
        Supplier supplier = new Supplier("complaints_supplier" + number, "secret_password", "DJ Supplier",
                "details", null, 0.0, null, null, null, null);
        Event event = new Event(DATE, DATE.plusHours(5), "Haifa", 200, 50000, client);
        Order order = new Order(1000, DATE, 0.1, event, supplier);
        order.setStatus(Order.OrderStatus.CANCELED);
        Complaint complaint = new Complaint("Late", order);
        assertTrue(db.create(client) && db.create(supplier) && db.create(event)
                && db.create(order) && db.create(complaint));
        return complaint.getId();
    }

    private static ComplaintInfo findInfo(int id) {
        for (ComplaintInfo info : service.getComplaints()) {
            if (info.getId() == id) {
                return info;
            }
        }
        throw new AssertionError("Complaint " + id + " isn't in the list");
    }

    private static int savedProposalId(int complaintId) throws RequestFailedException {
        service.proposeResolution(rep, new ProposeResolutionRequest(complaintId, false, null, true, 10));
        return findProposals(complaintId).get(0).getId();
    }

    private static List<ProposalInfo> findProposals(int complaintId) {
        List<ProposalInfo> result = new ArrayList<>();
        for (ProposalInfo info : service.getProposals()) {
            if (info.getComplaintId() == complaintId) {
                result.add(info);
            }
        }
        return result;
    }

    // checks what is really sent to the client
    private static void assertNoPasswords(Object data) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(data);
        }
        assertFalse(bytes.toString("ISO-8859-1").contains("secret_password"));
    }

    private static void assertDecisionFails(String message, User user, int proposalId, boolean approved) {
        assertEquals(message, assertThrows(RequestFailedException.class,
                () -> service.decideProposal(user, new DecideProposalRequest(proposalId, approved))).getMessage());
    }

    private static void assertFails(String message, User user, ProposeResolutionRequest request) {
        assertEquals(message, assertThrows(RequestFailedException.class,
                () -> service.proposeResolution(user, request)).getMessage());
    }

    private static int countProposals(int complaintId) throws SQLException {
        return count("SELECT COUNT(*) FROM handling_proposals WHERE complaint_id = ?", complaintId);
    }

    private static int countResolutions(int complaintId, String condition) throws SQLException {
        return count("SELECT COUNT(*) FROM complaint_resolutions r JOIN handling_proposals p ON p.id = r.proposal_id"
                + " WHERE p.complaint_id = ? AND " + condition, complaintId);
    }

    private static int count(String sql, Object... params) throws SQLException {
        return MySqlTestSupport.count(jdbc, sql, params);
    }
}
