package catering.businesslogic;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.logging.Logger;

import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;

import catering.businesslogic.contract.ContractManager;
import catering.businesslogic.contract.Occasional;
import catering.businesslogic.contract.Permanent;
import catering.businesslogic.staff.StaffManager;
import catering.businesslogic.staff.StaffManager.StaffMemberRole;
import catering.businesslogic.staff.StaffMember;
import catering.businesslogic.vacation.Vacation;
import catering.businesslogic.vacation.VacationManager;
import catering.persistence.PersistenceManager;
import catering.service.StaffContractVacationService;
import catering.util.LogManager;

import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@TestMethodOrder(OrderAnnotation.class)
public class VacationTest {

    private static final Logger LOGGER = LogManager.getLogger(StaffMemberTest.class);

    private static CatERing app;
    private static StaffMember owner;
    private static StaffMember organizer;
    private static StaffMember randomMember;
    private static StaffManager staffManager;
    private static ContractManager contractManager;
    private static VacationManager vacationManager;
    private static StaffContractVacationService service;

    @BeforeAll
    static void init() throws SQLException {
        PersistenceManager.initializeDatabase("database/catering_init_sqlite.sql");
        app = CatERing.getInstance();
        staffManager = (StaffManager)CatERing.getInstance().getStaffFactory();
        contractManager = (ContractManager)CatERing.getInstance().getContractFactory();
        vacationManager = (VacationManager)CatERing.getInstance().getVacationFactory();
        service = CatERing.getInstance().getStaffContractVacationService();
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
    void testOwnerCanCreateVacation() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertTrue(owner.whoIs().contains(StaffMemberRole.OWNER), "User should have owner role");

        LOGGER.info("Testing owner access to create vacation");
        int idStaff = staffManager.createStaffMember("Carlos", "+39 3953933939", "Carl@gmail.com", "Via Sansovino 1, Torino", "CRLCRL90A01HH05X");
        int idContract = contractManager.createContract(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), 10, 100, new Permanent(), idStaff);
        LocalDate startDate = LocalDate.of(2026, 9, 4);
        LocalDate endDate = LocalDate.of(2026, 9, 30); 
        int id = assertDoesNotThrow(() -> {
            return service.createVacation(idContract, startDate, endDate);
        }, "Owner should have permission to create vacation");

        Vacation vacation = assertDoesNotThrow(() -> 
            vacationManager.selectVacation(id),
            "Vacation should be retrievable after creation"
        );
        assertNotNull(vacation, "Contract should exist in the database");
        LOGGER.info("Created vacation");

        LOGGER.info("Testing to create a vacation with occasional contract (should fail)");
        int idStaff2 = staffManager.createStaffMember("Carlos", "+39 3953944939", "Carlo@gmail.com", "Via Sansovino 1, Torino", "CRLCRL91A01HH05X");
        int idContract2 = contractManager.createContract(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), 10, 100, new Occasional(), idStaff2);
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> service.createVacation(idContract2, startDate, endDate),
            "User should not be able to create a vacation for an occasional contract"
        );
        assertEquals("This contract can't include vacation", e.getMessage(), "Exception message should indicate lack of permission");
        LOGGER.info("Owner correctly prevented from creating contract: " + e.getMessage());
    }

    @Test
    @Order(2)
    void testOrganizerCannotCreateVacation() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(organizer.getId());
        organizer = app.getUserManager().getCurrentUser();
        assertEquals(organizer.getId(), app.getUserManager().getCurrentUser().getId(), "Organizer should be the user");

        LOGGER.info("Testing organizer access to create vacation (should fail)");
 
        LocalDate startDate = LocalDate.of(2026, 9, 4);
        LocalDate endDate = LocalDate.of(2026, 9, 30);
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> service.createVacation(1, startDate, endDate),
            "Organizer should not have permission to create vacation"
        );
        assertEquals("Access allowed only to owner", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Organizer correctly prevented from creating vacation: " + e.getMessage());
    }

    @Test
    @Order(3)
    void testRandomMemberCannotCreateVacation() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(randomMember.getId());
        randomMember = app.getUserManager().getCurrentUser();
        assertEquals(randomMember.getId(), app.getUserManager().getCurrentUser().getId(), "Random member should be the user");

        LOGGER.info("Testing random member access to create vacation (should fail)");
 
        LocalDate startDate = LocalDate.of(2026, 9, 4);
        LocalDate endDate = LocalDate.of(2026, 9, 30);
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> service.createVacation(1, startDate, endDate),
            "Random member should not have permission to create vacation"
        );
        assertEquals("Access allowed only to owner", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Random member correctly prevented from creating vacation: " + e.getMessage());
    }

    @Test
    @Order(4)
    void testOwnerCanApproveVacation() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LocalDate startDate = LocalDate.of(2026, 9, 4);
        LocalDate endDate = LocalDate.of(2026, 9, 30);
        int idStaff = staffManager.createStaffMember("Carlos", "+39 3253944939", "Carlos@gmail.com", "Via Sansovino 1, Torino", "CRLCRL94A01HH05X");
        int idContract = contractManager.createContract(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), 10, 100, new Permanent(), idStaff);
        contractManager.modifyContractTotalVacationDays(idContract, 100);
        int idVacation = vacationManager.createVacation(startDate, endDate, idContract);

        LOGGER.info("Testing owner access to approve vacation");
        assertDoesNotThrow(() -> {
            service.acceptVacation(idVacation, idContract);
        }, "Owner should have permission to approve vacation");

        Vacation vacation = vacationManager.selectVacation(idVacation);
        assertEquals("ACCEPTED", vacation.getState(), "Vacation should be approved");  
        LOGGER.info("Approved vacation");
    }

    @Test
    @Order(5)
    void testOrganizerCannotApproveVacation() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(organizer.getId());
        organizer = app.getUserManager().getCurrentUser();
        assertEquals(organizer.getId(), app.getUserManager().getCurrentUser().getId(), "Organizer should be the user");

        LOGGER.info("Testing organizer access to approve vacation (should fail)");
 
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> service.acceptVacation(1, 2),
            "Organizer should not have permission to approve vacation"
        );
        assertEquals("Access allowed only to owner", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Organizer correctly prevented from approving vacation: " + e.getMessage());
    }

    @Test
    @Order(6)
    void testRandomMemberCannotApproveVacation() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(randomMember.getId());
        randomMember = app.getUserManager().getCurrentUser();
        assertEquals(randomMember.getId(), app.getUserManager().getCurrentUser().getId(), "Random member should be the user");

        LOGGER.info("Testing random member access to approve vacation (should fail)");
 
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> service.acceptVacation(1, 2),
            "Random member should not have permission to approve vacation"
        );
        assertEquals("Access allowed only to owner", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Random member correctly prevented from approving vacation: " + e.getMessage());
    }

    @Test
    @Order(7)
    void testOwnerCanModifyVacation() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LOGGER.info("Testing owner access to modify vacation");

        LocalDate newEndDate = LocalDate.of(2030, 9, 1);

        assertDoesNotThrow(() -> vacationManager.modifyVacationEndDate(1, newEndDate),
        "Owner should have permission to modify vacation");

        Vacation updated = vacationManager.selectVacation(1);
        assertNotNull(updated, "Vacation should exist after completion");
        assertEquals(newEndDate, updated.getVacationEndDate(), "End date should be updated");

        LOGGER.info("Owner successfully modified vacation");
    }

    @Test
    @Order(8)
    void testOrganizerCannotModifyVacation() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(organizer.getId());
        organizer = app.getUserManager().getCurrentUser();
        assertEquals(organizer.getId(), app.getUserManager().getCurrentUser().getId(), "Organizer should be the user");

        LOGGER.info("Testing organizer access to modify vacation (should fail)");

        LocalDate startDate = LocalDate.of(2026, 9, 4);
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> vacationManager.modifyVacationStartDate(1, startDate),
            "Organizer should not have permission to modify vacation"
        );
        assertEquals("Access allowed only to owner", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Organizer correctly prevented from modifying vacation: " + e.getMessage());
    }

    @Test
    @Order(9)
    void testRandomMemberCannotModifyVacation() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(randomMember.getId());
        randomMember = app.getUserManager().getCurrentUser();
        assertEquals(randomMember.getId(), app.getUserManager().getCurrentUser().getId(), "Random member should be the user");

        LOGGER.info("Testing random member access to modify vacation (should fail)");

        LocalDate startDate = LocalDate.of(2026, 9, 4);
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> vacationManager.modifyVacationStartDate(1, startDate),
            "Random member should not have permission to modify vacation"
        );
        assertEquals("Access allowed only to owner", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Random member correctly prevented from modifying vacation: " + e.getMessage());
    }

    @Test
    @Order(10)
    void testOwnerCanDeleteContract() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LOGGER.info("Testing owner access to delete only vacation");
        
        vacationManager.deleteVacation(3);
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> vacationManager.selectVacation(3),
            "Vacation should not exist after deletion"
        );

        LOGGER.info("Owner successfully deleted vacation");
    }

    @Test
    @Order(11)
    void testOrganizerCanDeleteContract() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(organizer.getId());
        organizer = app.getUserManager().getCurrentUser();
        assertEquals(organizer.getId(), app.getUserManager().getCurrentUser().getId(), "Organizer should be the user");

        LOGGER.info("Testing Organizer access to delete only vacation");
        
        vacationManager.deleteVacation(2);
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> vacationManager.selectVacation(2),
            "Vacation should not exist after deletion"
        );

        LOGGER.info("Organizer successfully deleted vacation");
    }

    @Test
    @Order(12)
    void testRandomMemberCannotDeleteVacation() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(randomMember.getId());
        randomMember = app.getUserManager().getCurrentUser();
        assertEquals(randomMember.getId(), app.getUserManager().getCurrentUser().getId(), "Random member should be the user");

        LOGGER.info("Testing random member access to delete vacation (should fail)");

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> vacationManager.deleteVacation(1),
            "Random member should not have permission to delete vacation"
        );
        assertEquals("Access allowed only to owner and organizer", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Random member correctly prevented from deleting vacation: " + e.getMessage());
    }

    @Test
    @Order(13)
    void testCreateVacationInvalidStartDate() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        int idStaff = staffManager.createStaffMember("Luca", "+39 3331112233", "lucas@gmail.com", "Via Roma 10, Torino", "LCTLCU90A01HH01X");
        int idContract = contractManager.createContract(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), 10, 100, new Permanent(30), idStaff);
        LocalDate date = LocalDate.of(2026, 9, 4);

        LOGGER.info("Testing vacation with invalid start date");
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> vacationManager.createVacation(null, date, idContract)
        );
        assertEquals("Invalid date", e.getMessage());
    }

    @Test
    @Order(14)
    void testCreateVacationInvalidEndDate() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        int idStaff = staffManager.createStaffMember("Paolo", "+39 3331112234", "paolotest@gmail.com", "Via Milano 20, Torino", "PLLPLA90A01HH02X");
        int idContract = contractManager.createContract(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), 10, 100, new Permanent(30), idStaff);
        LocalDate date = LocalDate.of(2026, 9, 4);

        LOGGER.info("Testing vacation with invalid end date");
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> vacationManager.createVacation(date, null, idContract)
        );
        assertEquals("Invalid date", e.getMessage());
    }

}