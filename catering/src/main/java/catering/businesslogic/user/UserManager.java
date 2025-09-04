package catering.businesslogic.user;

import java.util.Set;
import java.util.logging.Logger;

import catering.businesslogic.CatERing;
import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.contract.ContractManager;
import catering.businesslogic.staff.Chef;
import catering.businesslogic.staff.Cooker;
import catering.businesslogic.staff.Organizer;
import catering.businesslogic.staff.Owner;
import catering.businesslogic.staff.ServiceStaff;
import catering.businesslogic.staff.StaffManager;
import catering.businesslogic.staff.StaffMember;
import catering.businesslogic.vacation.VacationManager;
import catering.util.LogManager;

public class UserManager {
    private static final Logger LOGGER = LogManager.getLogger(UserManager.class);

    //private User currentUser;
    

    /*public void fakeLogin(int id) throws UseCaseLogicException {
        LOGGER.info("Attempting login for user: " + id);
        if (!currentUser.isUser(id)) {
            LOGGER.warning("Login failed: user not found - " + id);
            throw new UseCaseLogicException("User not found");
        }
        if (roles.isEmpty()) {
            LOGGER.warning("Login failed: user not found - " + id);
            throw new UseCaseLogicException("User not found");
        }
        LOGGER.info("User successfully logged in: " + id);
    }*/

    /*public User getCurrentUser() {
        return this.currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }*/

    private StaffManager staffManager;
    private ContractManager contractManager;
    private VacationManager vacationManager;
    private StaffMember currentStaffMember;

    public void fakeLogin(int id) throws UseCaseLogicException {
        LOGGER.info("Attempting login for user: " + id);

        staffManager = (StaffManager)CatERing.getInstance().getStaffFactory();
        contractManager = (ContractManager)CatERing.getInstance().getContractFactory();
        vacationManager = (VacationManager)CatERing.getInstance().getVacationFactory();

        // recupera lo StaffMember "base"
        StaffMember staffMember = staffManager.selectStaffMember(id);
        setCurrentUser(staffMember);

        // recupera i ruoli di quello staff
        Set<Integer> roles = staffManager.selectStaffMemberRoles(id);

        if (roles == null || roles.isEmpty()) {
            LOGGER.warning("Login failed: user has no roles - " + id);
            throw new UseCaseLogicException("User has no roles");
        }

        // costruisce il decorator in base ai ruoli
        this.currentStaffMember = decorateWithRoles(staffMember, roles);
        staffManager.setUser();
        contractManager.setUser();
        vacationManager.setUser();
        LOGGER.info("User successfully logged in: " + id);
    }

    public StaffMember getCurrentUser() {
        return currentStaffMember;
    }

    public void setCurrentUser(StaffMember user) {
        currentStaffMember = user;
    }

    private StaffMember decorateWithRoles(StaffMember base, Set<Integer> roles) {
        StaffMember decorated = base;

        for (Integer role : roles) {
            switch (role) {
                case 0 -> decorated = new Owner(decorated);
                case 1 -> decorated = new Cooker(decorated);
                case 2 -> decorated = new Chef(decorated);
                case 3 -> decorated = new Organizer(decorated);
                case 4 -> decorated = new ServiceStaff(decorated);
                default -> LOGGER.warning("Unknown role: " + role);
            }
        }
        return decorated;
    }


}
