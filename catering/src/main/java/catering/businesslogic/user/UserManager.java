package catering.businesslogic.user;

import java.util.logging.Logger;
import catering.businesslogic.UseCaseLogicException;
import catering.util.LogManager;

public class UserManager {
    private static final Logger LOGGER = LogManager.getLogger(UserManager.class);

    private User2 currentUser2;

    public void fakeLogin(int id) throws UseCaseLogicException {
        LOGGER.info("Attempting login for user: " + id);
        if (!currentUser2.isUser(id)) {
            LOGGER.warning("Login failed: user not found - " + id);
            throw new UseCaseLogicException("User not found");
        }
        LOGGER.info("User successfully logged in: " + id);
    }

    public User2 getCurrentUser() {
        return this.currentUser2;
    }

    public void setCurrentUser(User2 user) {
        this.currentUser2 = user;
    }
}
