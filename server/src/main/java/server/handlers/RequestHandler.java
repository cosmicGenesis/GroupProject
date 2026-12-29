package server.handlers;

import entities.data.users.CustomerServiceRep;
import entities.data.users.SystemAdmin;
import entities.data.users.User;
import entities.utils.communication.Request;
import entities.utils.communication.payloads.requests.*;
import entities.utils.communication.payloads.responses.UserInfo;
import server.auth.AuthService;
import server.auth.RequestFailedException;
import server.complaints.ComplaintService;
import server.ocsf.ConnectionToClient;

/**
 * Routes requests by their type and builds the response.
 * The logged-in user is kept on the connection, ids sent by the client are never trusted.
 */
public class RequestHandler {
    private static final String USER_ID = "userId";

    private final AuthService authService;
    private final ComplaintService complaintService;

    //ctor
    public RequestHandler(AuthService authService, ComplaintService complaintService) {
        this.authService = authService;
        this.complaintService = complaintService;
    }

    //funcs

    // always returns a new Request, the original may hold a password
    public Request handle(Request request, ConnectionToClient client) {
        Request response = new Request(null, request.getOperation());
        try {
            response.setData(process(request, client));
            response.setSuccess(true);
        } catch (RequestFailedException e) {
            response.setErrorMessage(e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("Request " + request.getOperation() + " failed");
            e.printStackTrace();
            response.setErrorMessage("Server error, please try again later");
        }
        return response;
    }

    //helper funcs
    private Object process(Request request, ConnectionToClient client) throws RequestFailedException {
        if (request.getOperation() == null) {
            throw new RequestFailedException("Unsupported request");
        }
        switch (request.getOperation()) {
            case REGISTER: {
                requireLoggedOut(client);
                return startSession(client, authService.register(getData(request, RegisterRequest.class)));
            }
            case LOGIN: {
                requireLoggedOut(client);
                return startSession(client, authService.login(getData(request, LoginRequest.class)));
            }
            case LOGOUT:
                client.setInfo(USER_ID, null);
                return null;
            case GET_PROFILE:
                return authService.getProfile(requireUserId(client));
            case UPDATE_PROFILE:
                return authService.updateProfile(requireUserId(client), getData(request, UpdateProfileRequest.class));
            case GET_COMPLAINTS:
                requireRole(client, CustomerServiceRep.class);
                return complaintService.getComplaints();
            case PROPOSE_RESOLUTION: {
                User rep = requireRole(client, CustomerServiceRep.class);
                complaintService.proposeResolution(rep, getData(request, ProposeResolutionRequest.class));
                return null;
            }
            case GET_PROPOSALS:
                requireRole(client, SystemAdmin.class);
                return complaintService.getProposals();
            case DECIDE_PROPOSAL: {
                User admin = requireRole(client, SystemAdmin.class);
                complaintService.decideProposal(admin, getData(request, DecideProposalRequest.class));
                return null;
            }
            default:
                throw new RequestFailedException("Unsupported request");
        }
    }

    private UserInfo startSession(ConnectionToClient client, UserInfo user) {
        client.setInfo(USER_ID, user.getId());
        return user;
    }

    private void requireLoggedOut(ConnectionToClient client) throws RequestFailedException {
        if (client.getInfo(USER_ID) != null) {
            throw new RequestFailedException("Please log out first");
        }
    }

    private int requireUserId(ConnectionToClient client) throws RequestFailedException {
        Object userId = client.getInfo(USER_ID);
        if (userId == null) {
            throw new RequestFailedException("Please log in first");
        }
        return (Integer) userId;
    }

    // returns the logged-in user, fails if it has another role
    private User requireRole(ConnectionToClient client, Class<? extends User> role) throws RequestFailedException {
        User user = authService.findUser(requireUserId(client));
        if (!role.isInstance(user)) {
            throw new RequestFailedException("You are not allowed to do this");
        }
        return user;
    }

    private <T> T getData(Request request, Class<T> type) throws RequestFailedException {
        if (!type.isInstance(request.getData())) {
            throw new RequestFailedException("Invalid request data");
        }
        return type.cast(request.getData());
    }
}
