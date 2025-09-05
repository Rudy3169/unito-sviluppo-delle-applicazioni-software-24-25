package catering.businesslogic;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.logging.Logger;

import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;

import catering.businesslogic.contract.ContractContext;
import catering.businesslogic.contract.ContractManager;
import catering.businesslogic.contract.Permanent;
import catering.businesslogic.staff.StaffManager;
import catering.businesslogic.staff.StaffManager.StaffMemberRole;
import catering.businesslogic.staff.StaffMember;
import catering.businesslogic.vacation.VacationManager;
import catering.persistence.PersistenceManager;
import catering.service.StaffContractVacationService;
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
    void testOwnerCanCreateContract() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertTrue(owner.whoIs().contains(StaffMemberRole.OWNER), "User should have owner role");

        LOGGER.info("Testing owner access to create contract");
        LocalDate startDate = LocalDate.of(2026, 9, 4);
        LocalDate endDate = LocalDate.of(2026, 9, 30); 
        int id = assertDoesNotThrow(() -> {
            return service.createOccasionalContract(startDate, endDate, (float)10.00, 100, 4);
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
            () -> service.createPermanentContract(startDate, endDate, (float)10.00, 100, 4),
            "User should not be able to create an other contract to same staff member"
        );
        assertEquals("Staff member already has a contract", e.getMessage(), "Exception message should indicate lack of permission");
        LOGGER.info("Owner correctly prevented from creating contract: " + e.getMessage());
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
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> service.createOccasionalContract(startDate, endDate, (float)10.00, 100, 4),
            "Organizer should not have permission to create contract"
        );
        assertEquals("Access allowed only to owner", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Organizer correctly prevented from creating contract: " + e.getMessage());
    }

    @Test
    @Order(3)
    void testRandomMemberCannotCreateContract() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(randomMember.getId());
        randomMember = app.getUserManager().getCurrentUser();
        assertEquals(randomMember.getId(), app.getUserManager().getCurrentUser().getId(), "Random member should be the user");

        LOGGER.info("Testing random member access to create contract (should fail)");

        LocalDate startDate = LocalDate.of(2026, 9, 4);
        LocalDate endDate = LocalDate.of(2026, 9, 30); 
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> service.createOccasionalContract(startDate, endDate, (float)10.00, 100, 4),
            "Random member should not have permission to create contract"
        );
        assertEquals("Access allowed only to owner", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Random member correctly prevented from creating contract: " + e.getMessage());
    }

    @Test
    @Order(4)
    void testOwnerCanModifyContract() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LOGGER.info("Testing owner access to modify contract");

        int contractId = 2;
        LocalDate newEndDate = LocalDate.of(2030, 9, 1);

        assertDoesNotThrow(() -> contractManager.modifyContractEndDate(contractId, newEndDate),
        "Owner should have permission to modify contract");

        ContractContext updated = contractManager.selectContract(2);
        assertNotNull(updated, "Contract should exist after completion");
        assertEquals(newEndDate, updated.getContractEndDate(), "End date should be updated");

        LOGGER.info("Owner successfully modified contract");
    }

    @Test
    @Order(5)
    void testOrganizerCannotModifyContract() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(organizer.getId());
        organizer = app.getUserManager().getCurrentUser();
        assertEquals(organizer.getId(), app.getUserManager().getCurrentUser().getId(), "Organizer should be the user");

        LOGGER.info("Testing organizer access to modify contract (should fail)");

        int contractId = 2;
        LocalDate startDate = LocalDate.of(2026, 9, 4);
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> contractManager.modifyContractStartDate(contractId, startDate),
            "Organizer should not have permission to create contract"
        );
        assertEquals("Access allowed only to owner", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Organizer correctly prevented from modifying contract: " + e.getMessage());
    }

    @Test
    @Order(6)
    void testRandomMemberCannotModifyContract() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(randomMember.getId());
        randomMember = app.getUserManager().getCurrentUser();
        assertEquals(randomMember.getId(), app.getUserManager().getCurrentUser().getId(), "Random member should be the user");

        LOGGER.info("Testing random member access to modify contract (should fail)");

        int contractId = 2;
        LocalDate startDate = LocalDate.of(2026, 9, 4);
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> contractManager.modifyContractStartDate(contractId, startDate),
            "Random member should not have permission to create contract"
        );
        assertEquals("Access allowed only to owner", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Random member correctly prevented from modifying contract: " + e.getMessage());
    }

    @Test
    @Order(7)
    void testOwnerCanUpgradeContract() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LOGGER.info("Testing owner access to upgrade contract");
        assertDoesNotThrow(() -> contractManager.upgradeToPermanent(6),
        "Owner should have permission to upgrade contract");
        ContractContext updated = contractManager.selectContract(6);
        assertNotNull(updated, "Contract should exist after completion");
        assertEquals(Permanent.class, updated.getContractType().getClass(), "Contract type should be updated");
        LOGGER.info("Owner successfully upgraded contract");

        LOGGER.info("Testing owner access to upgrade permanent contract (should fail)");
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> contractManager.upgradeToPermanent(2)
        );
        assertEquals("The contract is already permanent", e.getMessage());
        LOGGER.info("Owner correctly prevented from upgrading contract: " + e.getMessage());
    }

    @Test
    @Order(8)
    void testOrganizerCannotUpgradeContract() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(organizer.getId());
        organizer = app.getUserManager().getCurrentUser();
        assertEquals(organizer.getId(), app.getUserManager().getCurrentUser().getId(), "Organizer should be the user");

        LOGGER.info("Testing organizer access to upgrade contract (should fail)");

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> contractManager.upgradeToPermanent(3),
            "Organizer should not have permission to upgrade contract"
        );
        assertEquals("Access allowed only to owner", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Organizer correctly prevented from upgrading contract: " + e.getMessage());
    }

    @Test
    @Order(9)
    void testRandomMemberCannotUpgradeContract() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(randomMember.getId());
        randomMember = app.getUserManager().getCurrentUser();
        assertEquals(randomMember.getId(), app.getUserManager().getCurrentUser().getId(), "Random member should be the user");

        LOGGER.info("Testing random member access to upgrade contract (should fail)");

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> contractManager.upgradeToPermanent(3),
            "Random member should not have permission to upgrade contract"
        );
        assertEquals("Access allowed only to owner", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Random member correctly prevented from upgrading contract: " + e.getMessage());
    }

    @Test
    @Order(10)
    void testOwnerCanDeleteContract() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LOGGER.info("Testing owner access to delete contract and vacations");

        int idStaff = staffManager.createStaffMember("Mirco", "+39 3933933939", "Mirco@gmail.com", "Via Sansovino 1, Torino", "MRCMRC90A01HH05X");
        int idContract = contractManager.createContract(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), 10, 100, new Permanent(), idStaff);
        int idVacation1 = vacationManager.createVacation(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 15), idContract);
        int idVacation2 = vacationManager.createVacation(LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 15), idContract);

        service.deleteContract(idContract);

        HashSet<Integer> idVacations = vacationManager.selectIdVacationsByIdContract(idContract);
        assertTrue(idVacations.isEmpty(), "Vacations should be deleted");

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> contractManager.selectContract(idContract),
            "Contract should not exist after deletion"
        );

        LOGGER.info("Owner successfully deleted contract");
    }

    @Test
    @Order(11)
    void testOrganizerCanDeleteContract() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(organizer.getId());
        organizer = app.getUserManager().getCurrentUser();
        assertEquals(organizer.getId(), app.getUserManager().getCurrentUser().getId(), "Organizer should be the user");

        LOGGER.info("Testing organizer access to delete only contract");
        
        service.deleteContract(6);
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> contractManager.selectContract(6),
            "Contract should not exist after deletion"
        );

        LOGGER.info("Organizer successfully deleted contract");
    }

    @Test
    @Order(12)
    void testRandomMemberCannotDeleteContract() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(randomMember.getId());
        randomMember = app.getUserManager().getCurrentUser();
        assertEquals(randomMember.getId(), app.getUserManager().getCurrentUser().getId(), "Random member should be the user");

        LOGGER.info("Testing random member access to delete contract (should fail)");

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> service.deleteContract(5),
            "Random member should not have permission to delete contract"
        );
        assertEquals("Access allowed only to owner and organizer", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Random member correctly prevented from deleting contract: " + e.getMessage());
    }

    @Test
    @Order(13)
    void testModifyContractInvalidStartDate() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        int idStaff = staffManager.createStaffMember("Mirco", "+39 3944933939", "Mirce@gmail.com", "Via Sansovino 1, Torino", "MRCMRC91A01HH05X");
        int idContract = contractManager.createContract(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), 10, 100, new Permanent(), idStaff);
        
        LOGGER.info("Testing modifying contract with invalid start date");
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> contractManager.modifyContractStartDate(idContract, null)
        );
        assertEquals("Invalid date", e.getMessage());
        LOGGER.info("Failed as expected due to invalid start date");
    }

    @Test
    @Order(14)
    void testModifyContractInvalidEndDate() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        int idStaff = staffManager.createStaffMember("Mirco", "+39 3933933938", "Mircd@gmail.com", "Via Sansovino 1, Torino", "MRCMRC90A01HH06X");
        int idContract = contractManager.createContract(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), 10, 100, new Permanent(), idStaff);

        LOGGER.info("Testing modifying contract with invalid end date");
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> contractManager.modifyContractEndDate(idContract, null)
        );
        assertEquals("Invalid date", e.getMessage());
        LOGGER.info("Failed as expected due to invalid end date");
    }

    @Test
    @Order(15)
    void testModifyContractNegativeHourlyPay() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        int idStaff = staffManager.createStaffMember("Mirco", "+39 3933933937", "Mircc@gmail.com", "Via Sansovino 1, Torino", "MRCMRC90A01HH07X");
        int idContract = contractManager.createContract(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), 10, 100, new Permanent(), idStaff);

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> contractManager.modifyContractHourlyPay(idContract, (float)-5.00)
        );
        assertEquals("Invalid hourly pay", e.getMessage());
    }

    @Test
    @Order(16)
    void testModifyContractInvalidWorkingHours() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        int idStaff = staffManager.createStaffMember("Mirco", "+39 3933933936", "Mircb@gmail.com", "Via Sansovino 1, Torino", "MRCMRC90A01HH08X");
        int idContract = contractManager.createContract(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), 10, 100, new Permanent(), idStaff);

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> contractManager.modifyContractWorkingHours(idContract, -5)
        );
        assertEquals("Invalid working hours", e.getMessage());
    }

    @Test
    @Order(17)
    void testModifyContractInvalidBonus() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        int idStaff = staffManager.createStaffMember("Mirco", "+39 3933933935", "Mirca@gmail.com", "Via Sansovino 1, Torino", "MRCMRC90A01HH09X");
        int idContract = contractManager.createContract(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), 10, 100, new Permanent(), idStaff);

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> contractManager.modifyContractBonus(idContract, 200)
        );
        assertEquals("Invalid bonus percentage", e.getMessage());
    }

    @Test
    @Order(18)
    void testModifyContractInvalidVacationDaysForOccasional() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        int idStaff = staffManager.createStaffMember("Mirco", "+39 3933933934", "Mircz@gmail.com", "Via Sansovino 1, Torino", "MRCMRC90A01HH01X");
        int idContract = contractManager.createContract(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), 10, 100, new Permanent(), idStaff);

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> contractManager.modifyContractTotalVacationDays(idContract, -5)
        );
        assertEquals("Invalid total vacation days", e.getMessage());
    }

}
