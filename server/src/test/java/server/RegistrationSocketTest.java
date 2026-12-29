package server;

import entities.data.users.Supplier.SupplierStatus;
import entities.data.users.CustomerServiceRep;
import entities.data.users.SystemAdmin;
import entities.utils.communication.Request;
import entities.utils.communication.Request.RequestType;
import entities.utils.communication.payloads.requests.*;
import entities.utils.communication.payloads.responses.UserInfo;
import entities.utils.notifs.Warning;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import server.auth.PasswordHasher;
import server.db.DBControl;
import server.db.MySqlTestSupport;

import java.io.*;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Talks to a real SimpleServer over TCP, the way the client does.
 */
public class RegistrationSocketTest {
    private static final String PASSWORD = "password1";

    private static Connection jdbc;
    private static SimpleServer server;
    private static int port;

    @BeforeClass
    public static void startServer() throws Exception {
        jdbc = MySqlTestSupport.connect();
        try (ServerSocket free = new ServerSocket(0)) {
            port = free.getLocalPort();
        }
        server = new SimpleServer(port);
        server.listen();
    }

    @AfterClass
    public static void stopServer() throws Exception {
        if (server != null) {
            server.close();
        }
        if (jdbc != null) {
            jdbc.close();
        }
    }

    @Test
    public void supplierRegistersEditsAndLogsBackIn() throws Exception {
        try (TestClient client = new TestClient()) {
            UserInfo registered = client.succeed(RequestType.REGISTER,
                    new RegisterSupplierRequest("sock_dj", PASSWORD, "DJ", "old"));
            assertEquals(SupplierStatus.PENDING, registered.getSupplierStatus());
            // registering also logs in
            assertEquals("old", client.<UserInfo>succeed(RequestType.GET_PROFILE, null).getDetails());
            client.succeed(RequestType.UPDATE_PROFILE, new UpdateProfileRequest("DJ", "new"));
            client.succeed(RequestType.LOGOUT, null);
            client.fail(RequestType.GET_PROFILE, null, "Please log in first");
        }
        try (TestClient client = new TestClient()) {
            UserInfo loggedIn = client.succeed(RequestType.LOGIN, new LoginRequest("sock_dj", PASSWORD));
            assertEquals("new", loggedIn.getDetails());
            assertEquals(SupplierStatus.PENDING, loggedIn.getSupplierStatus());
        }
    }

    @Test
    public void sameUsernameFromTwoClientsIsSavedOnce() throws Exception {
        try (TestClient first = new TestClient(); TestClient second = new TestClient()) {
            Request request = new Request(new RegisterClientRequest("sock_same", PASSWORD, "Dana"), RequestType.REGISTER);
            first.send(request);
            second.send(request);
            boolean firstSaved = first.<Request>receive().isSuccess();
            boolean secondSaved = second.<Request>receive().isSuccess();
            assertTrue(firstSaved ^ secondSaved);
        }
        assertEquals(1, MySqlTestSupport.count(jdbc, "SELECT COUNT(*) FROM users WHERE username = 'sock_same'"));
    }

    @Test
    public void sessionsBelongToTheirConnection() throws Exception {
        try (TestClient first = new TestClient(); TestClient second = new TestClient()) {
            first.succeed(RequestType.REGISTER, new RegisterClientRequest("sock_first", PASSWORD, "Dana"));
            second.fail(RequestType.GET_PROFILE, null, "Please log in first");
            second.fail(RequestType.UPDATE_PROFILE, new UpdateProfileRequest("X", "Y"), "Please log in first");
            first.fail(RequestType.REGISTER, new RegisterClientRequest("sock_other", PASSWORD, "Dana"),
                    "Please log out first");
            first.fail(RequestType.LOGIN, new LoginRequest("sock_first", PASSWORD), "Please log out first");
        }
    }

    @Test
    public void invalidRequestsAreAnsweredAndKeepTheConnection() throws Exception {
        try (TestClient client = new TestClient()) {
            client.fail(RequestType.REGISTER, null, "Invalid request data");
            // an entity can't be used to create a privileged account
            SystemAdmin admin = new SystemAdmin("sock_admin", PASSWORD, "Admin");
            client.fail(RequestType.REGISTER, admin, "Invalid request data");
            client.fail(RequestType.CREATE, admin, "Unsupported request");
            client.fail(RequestType.LOGIN, "text", "Invalid request data");
            client.fail(null, null, "Unsupported request");
            assertEquals(0, MySqlTestSupport.count(jdbc, "SELECT COUNT(*) FROM users WHERE username = 'sock_admin'"));

            client.send("#warning");
            assertEquals("Warning from server!", client.<Warning>receive().getMessage());
        }
    }

    @Test
    public void onlyServiceRepsCanHandleComplaints() throws Exception {
        ProposeResolutionRequest proposal = new ProposeResolutionRequest(1, false, null, true, 10);
        String notAllowed = "You are not allowed to do this";
        try (TestClient client = new TestClient()) {
            client.fail(RequestType.GET_COMPLAINTS, null, "Please log in first");
            client.fail(RequestType.PROPOSE_RESOLUTION, proposal, "Please log in first");

            client.succeed(RequestType.REGISTER, new RegisterClientRequest("sock_client", PASSWORD, "Dana"));
            client.fail(RequestType.GET_COMPLAINTS, null, notAllowed);
            client.fail(RequestType.PROPOSE_RESOLUTION, proposal, notAllowed);
            client.succeed(RequestType.LOGOUT, null);

            client.succeed(RequestType.REGISTER, new RegisterSupplierRequest("sock_supplier", PASSWORD, "DJ", "details"));
            client.fail(RequestType.GET_COMPLAINTS, null, notAllowed);
            client.fail(RequestType.PROPOSE_RESOLUTION, proposal, notAllowed);
            client.succeed(RequestType.LOGOUT, null);

            assertTrue(DBControl.getInstance().create(
                    new CustomerServiceRep("sock_rep", PasswordHasher.hash(PASSWORD), "Rep")));
            client.succeed(RequestType.LOGIN, new LoginRequest("sock_rep", PASSWORD));
            assertNotNull(client.<List<?>>succeed(RequestType.GET_COMPLAINTS, null));
            client.fail(RequestType.PROPOSE_RESOLUTION, null, "Invalid request data");
        }
    }

    @Test
    public void onlyAdminsCanDecideProposals() throws Exception {
        assertTrue(DBControl.getInstance().create(
                new CustomerServiceRep("sock_rep2", PasswordHasher.hash(PASSWORD), "Rep")));
        assertTrue(DBControl.getInstance().create(
                new SystemAdmin("sock_admin2", PasswordHasher.hash(PASSWORD), "Admin")));
        try (TestClient client = new TestClient()) {
            assertCantDecide(client, "Please log in first");

            client.succeed(RequestType.REGISTER, new RegisterClientRequest("sock_client2", PASSWORD, "Dana"));
            assertCantDecide(client, "You are not allowed to do this");
            client.succeed(RequestType.LOGOUT, null);

            client.succeed(RequestType.REGISTER, new RegisterSupplierRequest("sock_supplier2", PASSWORD, "DJ", "details"));
            assertCantDecide(client, "You are not allowed to do this");
            client.succeed(RequestType.LOGOUT, null);

            client.succeed(RequestType.LOGIN, new LoginRequest("sock_rep2", PASSWORD));
            assertCantDecide(client, "You are not allowed to do this");
            client.succeed(RequestType.LOGOUT, null);

            client.succeed(RequestType.LOGIN, new LoginRequest("sock_admin2", PASSWORD));
            assertNotNull(client.<List<?>>succeed(RequestType.GET_PROPOSALS, null));
            client.fail(RequestType.DECIDE_PROPOSAL, null, "Invalid request data");
        }
    }

    private static void assertCantDecide(TestClient client, String error) throws Exception {
        client.fail(RequestType.GET_PROPOSALS, null, error);
        client.fail(RequestType.DECIDE_PROPOSAL, new DecideProposalRequest(1, true), error);
    }

    // minimal client, opens the streams in the same order as AbstractClient
    private static class TestClient implements Closeable {
        private final Socket socket;
        private final ObjectOutputStream output;
        private final ObjectInputStream input;

        TestClient() throws IOException {
            socket = new Socket(InetAddress.getLoopbackAddress(), port);
            socket.setSoTimeout(15000); // a missing response fails the test instead of blocking it
            output = new ObjectOutputStream(socket.getOutputStream());
            input = new ObjectInputStream(socket.getInputStream());
        }

        void send(Object message) throws IOException {
            output.writeObject(message);
            output.flush();
        }

        @SuppressWarnings("unchecked")
        <T> T receive() throws IOException, ClassNotFoundException {
            return (T) input.readObject();
        }

        @SuppressWarnings("unchecked")
        <T> T succeed(RequestType operation, Object data) throws IOException, ClassNotFoundException {
            Request response = exchange(operation, data);
            assertTrue(response.getErrorMessage(), response.isSuccess());
            return (T) response.getData();
        }

        void fail(RequestType operation, Object data, String error) throws IOException, ClassNotFoundException {
            Request response = exchange(operation, data);
            assertFalse(response.isSuccess());
            assertEquals(error, response.getErrorMessage());
            assertNull(response.getData());
        }

        private Request exchange(RequestType operation, Object data) throws IOException, ClassNotFoundException {
            send(new Request(data, operation));
            Request response = receive();
            assertEquals(operation, response.getOperation());
            return response;
        }

        @Override
        public void close() throws IOException {
            socket.close();
        }
    }
}
