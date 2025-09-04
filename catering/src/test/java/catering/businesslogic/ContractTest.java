package catering.businesslogic;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.logging.Logger;

import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;

import catering.businesslogic.contract.ContractContext;
import catering.businesslogic.contract.ContractManager;
import catering.businesslogic.contract.ContractType;
import catering.businesslogic.contract.Occasional;
import catering.businesslogic.staff.StaffManager;
import catering.businesslogic.staff.StaffManager.StaffMemberRole;
import catering.businesslogic.staff.StaffMember;
import catering.businesslogic.vacation.VacationManager;
import catering.persistence.PersistenceManager;
import catering.util.LogManager;

import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@TestMethodOrder(OrderAnnotation.class)
public class ContractTest {

    private static final Logger LOGGER = LogManager.getLogger(StaffMemberTest.class);

    private static CatERing app;
    private static StaffMember owner;
    private static StaffMember organizer;
    private static StaffMember randomMember;
    private static StaffManager staffManager;
    private static ContractManager contractManager;

    @BeforeAll
    static void init() throws SQLException {
        PersistenceManager.initializeDatabase("database/catering_init_sqlite.sql");
        app = CatERing.getInstance();
        staffManager = (StaffManager)CatERing.getInstance().getStaffFactory();
        contractManager = (ContractManager)CatERing.getInstance().getContractFactory();
    }

    @BeforeEach
    void setup() throws SQLException {
        try {
            owner = staffManager.selectStaffMember(0);
            assertNotNull(owner, "Owner user should be loaded");

            organizer = staffManager.selectStaffMember(7);
            assertNotNull(organizer, "Organizer user should be loaded");

            randomMember = staffManager.selectStaffMember(6);
            assertNotNull(randomMember, "Random user should be loaded");
        } catch (UseCaseLogicException e) {
            LOGGER.severe(e.getMessage());
        }
    }

    @Test
    @Order(1)
    void testOwnerCanCreateContract() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertTrue(owner.whoIs().contains(StaffMemberRole.OWNER), "User should have owner role");

        LOGGER.info("Testing owner access to create contract");
        LocalDate startDate = LocalDate.of(2026, 9, 4);
        LocalDate endDate = LocalDate.of(2026, 9, 30); 
        ContractType type = new Occasional();
        int id = assertDoesNotThrow(() -> {
            return contractManager.createContract(startDate, endDate, (float)10.00, 100, type, 4);
        }, "Owner should have permission to create contract");

        ContractContext contract = assertDoesNotThrow(() -> 
            contractManager.selectContract(id),
            "Contract should be retrievable after creation"
        );
        assertNotNull(contract, "Contract should exist in the database");
        LOGGER.info("Created Contract");

        LOGGER.info("Testing to create an other contract to same staff member (should fail)");
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> contractManager.createContract(startDate, endDate, (float)10.00, 100, type, 4),
            "User should not be able to create an other contract to same staff member"
        );
        assertEquals("Staff member already has a contract", e.getMessage(), "Exception message should indicate lack of permission");
        LOGGER.info("Organizer correctly prevented from creating contract: " + e.getMessage());
    }

    @Test
    @Order(2)
    void testOrganizerCannotCreateContract() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(organizer.getId());
        organizer = app.getUserManager().getCurrentUser();
        assertEquals(organizer.getId(), app.getUserManager().getCurrentUser().getId(), "Organizer should be the user");

        LOGGER.info("Testing organizer access to create contract (should fail)");

        LocalDate startDate = LocalDate.of(2026, 9, 4);
        LocalDate endDate = LocalDate.of(2026, 9, 30); 
        ContractType type = new Occasional();
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> contractManager.createContract(startDate, endDate, (float)10.00, 100, type, 4),
            "Organizer should not have permission to create contract"
        );
        assertEquals("Access allowed only to owner", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Organizer correctly prevented from creating contract: " + e.getMessage());
    }

    

}
