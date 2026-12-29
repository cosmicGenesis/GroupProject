package server.auth;

import entities.data.users.*;
import entities.utils.communication.payloads.requests.*;
import entities.utils.communication.payloads.responses.UserInfo;
import entities.utils.communication.payloads.responses.UserInfo.UserRole;
import entities.utils.validation.RegistrationValidator;
import server.db.DBControl;

/**
 * Registration, login and profile logic, independent of the network layer.
 * Expected failures throw RequestFailedException, DB failures throw a RuntimeException.
 */
public class AuthService {
    private final DBControl db;

    //ctor
    public AuthService(DBControl db) {
        this.db = db;
    }

    //funcs
    public UserInfo register(RegisterRequest request) throws RequestFailedException {
        failIfInvalid(RegistrationValidator.validate(request));
        String username = RegistrationValidator.normalize(request.getUsername());
        if (db.findUserByUsername(username) != null) {
            throw usernameTaken();
        }

        User user = buildUser(request, username);
        if (!db.create(user)) {
            // the username may have been taken after the check above
            if (db.findUserByUsername(username) != null) {
                throw usernameTaken();
            }
            throw new RequestFailedException("Registration failed, please try again later");
        }
        return toUserInfo(user);
    }

    public UserInfo login(LoginRequest request) throws RequestFailedException {
        User user = db.findUserByUsername(RegistrationValidator.normalize(request.getUsername()));
        // same message in both cases, doesn't reveal which usernames exist
        if (user == null || !PasswordHasher.verify(request.getPassword(), user.getPassword())) {
            throw new RequestFailedException("Wrong username or password");
        }
        // checked only after the password, doesn't reveal that the account exists.
        // A supplier with SupplierStatus.BLOCKED may still log in
        if (user.getStatus() == User.UserStatus.BLOCKED) {
            throw new RequestFailedException("This account is blocked");
        }
        return toUserInfo(user);
    }

    public UserInfo getProfile(int userId) throws RequestFailedException {
        return toUserInfo(findUser(userId));
    }

    // changes only the name and details, never the supplier's status
    public UserInfo updateProfile(int userId, UpdateProfileRequest request) throws RequestFailedException {
        User user = findUser(userId);
        if (!(user instanceof Supplier)) {
            throw new RequestFailedException("Only suppliers have an editable profile");
        }
        failIfInvalid(RegistrationValidator.validate(request));

        Supplier supplier = (Supplier) user;
        supplier.setFullName(RegistrationValidator.normalize(request.getFullName()));
        supplier.setDetails(RegistrationValidator.normalize(request.getDetails()));
        if (!db.update(supplier)) {
            throw new RequestFailedException("Saving the profile failed, please try again later");
        }
        return toUserInfo(supplier);
    }

    //helper funcs
    private User buildUser(RegisterRequest request, String username) throws RequestFailedException {
        String fullName = RegistrationValidator.normalize(request.getFullName());
        if (request instanceof RegisterClientRequest) {
            return new Client(username, PasswordHasher.hash(request.getPassword()), fullName, 0);
        }
        if (request instanceof RegisterSupplierRequest) {
            String details = RegistrationValidator.normalize(((RegisterSupplierRequest) request).getDetails());
            // this ctor sets the status to PENDING
            return new Supplier(username, PasswordHasher.hash(request.getPassword()), fullName,
                    details, null, 0.0, null, null, null, null);
        }
        throw new RequestFailedException("Unsupported account type");
    }

    private User findUser(int userId) throws RequestFailedException {
        User user = db.findById(User.class, userId);
        if (user == null) {
            throw new RequestFailedException("The account no longer exists");
        }
        return user;
    }

    private UserInfo toUserInfo(User user) {
        if (user instanceof Supplier) {
            Supplier supplier = (Supplier) user;
            return new UserInfo(supplier.getId(), supplier.getUsername(), supplier.getFullName(),
                    supplier.getSupplierStatus(), supplier.getDetails());
        }
        UserRole role;
        if (user instanceof Client) {
            role = UserRole.CLIENT;
        } else if (user instanceof CustomerServiceRep) {
            role = UserRole.CUSTOMER_SERVICE_REP;
        } else if (user instanceof SystemAdmin) {
            role = UserRole.SYSTEM_ADMIN;
        } else {
            throw new IllegalStateException("User " + user.getId() + " has no role");
        }
        return new UserInfo(user.getId(), user.getUsername(), user.getFullName(), role);
    }

    private void failIfInvalid(String validationError) throws RequestFailedException {
        if (validationError != null) {
            throw new RequestFailedException(validationError);
        }
    }

    private RequestFailedException usernameTaken() {
        return new RequestFailedException("Username is already taken");
    }
}
