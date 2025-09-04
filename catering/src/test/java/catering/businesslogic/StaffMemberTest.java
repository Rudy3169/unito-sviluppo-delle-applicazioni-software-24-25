package catering.businesslogic;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Logger;

import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import catering.businesslogic.contract.ContractManager;
import catering.businesslogic.contract.Permanent;
import catering.businesslogic.staff.BaseStaffMember;
import catering.businesslogic.staff.StaffManager;
import catering.businesslogic.staff.StaffManager.StaffMemberRole;
import catering.businesslogic.vacation.VacationManager;
import catering.businesslogic.staff.StaffMember;
import catering.persistence.PersistenceManager;
import catering.persistence.StaffMemberPersistence;
import catering.service.StaffContractVacationService;
import catering.util.LogManager;

@TestMethodOrder(OrderAnnotation.class)
public class StaffMemberTest {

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

    //TEST PER CONTROLLARE SOLO ACCESSI AI METODI

    @Test
    @Order(1)
    void testOwnerCanCreateStaffMember() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertTrue(owner.whoIs().contains(StaffMemberRole.OWNER), "User should have owner role");

        LOGGER.info("Testing owner access to create staff member");

        int id = assertDoesNotThrow(() -> {
            return staffManager.createStaffMember("Pippo", "+39 3333344333", "pippo@gmail.com");
        }, "Owner should have permission to create staff member");

        StaffMember staff = assertDoesNotThrow(() -> 
            staffManager.selectStaffMember(id),
            "Staff member should be retrievable after creation"
        );
        assertNotNull(staff, "Staff member should exist in the database");

        LOGGER.info("Created staff member");
    }

    @Test
    @Order(2)
    void testOrganizerCannotCreateStaffMember() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(organizer.getId());
        organizer = app.getUserManager().getCurrentUser();
        assertEquals(organizer.getId(), app.getUserManager().getCurrentUser().getId(), "Organizer should be the user");

        LOGGER.info("Testing organizer access to create staff member (should fail)");

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.createStaffMember("Pluto", "+39 3456700101", "pluto@gmail.com"),
            "Organizer should not have permission to create staff member"
        );
        assertEquals("Access allowed only to owner", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Organizer correctly prevented from creating staff member: " + e.getMessage());
    }

    @Test
    @Order(3)
    void testRandomMemberCannotCreateStaffMember() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(randomMember.getId());
        randomMember = app.getUserManager().getCurrentUser();
        assertTrue(randomMember.whoIs().contains(StaffMemberRole.COOKER), "Should have COOKER role");
        assertTrue(randomMember.whoIs().contains(StaffMemberRole.CHEF), "Should have CHEF role"); 
        assertTrue(randomMember.whoIs().contains(StaffMemberRole.SERVICE_STAFF), "Should have SERVICE_STAFF role");

        LOGGER.info("Testing random member access to create staff member (should fail)");

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.createStaffMember("Alfa", "+39 3987004321", "alfa@gmail.com"),
            "Random member should not have permission to create staff member"
        );
        assertEquals("Access allowed only to owner", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Random member correctly prevented from creating staff member: " + e.getMessage());
    }

    @Test
    @Order(4)
    void testOwnerCanCompleteStaffMember() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LOGGER.info("Testing owner access to complete profile");

        int staffId = 9;
        String newAddress = "Via Pessinetto 34, Torino";
        String newCf = "SLVSLV90A01F205X";

        LOGGER.info(StaffMemberPersistence.findAllStaffMembers().toString());
        LOGGER.info("");
        LOGGER.info("");
        
        assertDoesNotThrow(() -> {
            staffManager.completeStaffMember(staffId, newAddress, newCf);
        }, "Owner should have permission to complete staff member profile");

        StaffMember updated = staffManager.selectStaffMember(staffId);
        assertNotNull(updated, "Staff member should exist after completion");
        assertEquals(newAddress, ((BaseStaffMember)updated).getAddress(), "Address should be updated");
        assertEquals(newCf, ((BaseStaffMember)updated).getTaxIdCode(), "Tax id code should be updated");

        LOGGER.info("Completed staff member profile and verified updates");
    }

    @Test
    @Order(5)
    void testOrganizerCannotCompleteStaffMember() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(organizer.getId());
        organizer = app.getUserManager().getCurrentUser();
        assertEquals(organizer.getId(), app.getUserManager().getCurrentUser().getId(), "Organizer should be the user");

        LOGGER.info("Testing organizer access to complete staff member profile (should fail)");

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.completeStaffMember(10, "Corso Grosseto 234, Torino", "SLVSLV90A01F205X"),
            "Organizer should not have permission to complete staff member profile"
        );
        assertEquals("Access allowed only to owner", e.getMessage(), "Exception message should indicate lack of permission");

        LOGGER.info("Organizer correctly prevented from completing staff member profile: " + e.getMessage());
    }

    @Test
    @Order(6)
    void testRandomMemberCannotCompleteStaffMember() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(randomMember.getId());
        randomMember = app.getUserManager().getCurrentUser();
        assertEquals(randomMember.getId(), app.getUserManager().getCurrentUser().getId(), "Random member should be the user");

        LOGGER.info("Testing random member access to complete staff member profile (should fail)");

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.completeStaffMember(10, "Corso Grosseto 234, Torino", "SLVSLV90A01F205X"),
            "Random member should not have permission to complete staff member profile"
        );
        assertEquals("Access allowed only to owner", e.getMessage());

        LOGGER.info("Random member correctly prevented: " + e.getMessage());
    }

    @Test
    @Order(7)
    void testOwnerCanModifyStaffMember() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LOGGER.info("Testing owner access to modify staff member");

        int staffId = 5;
        String newName = "Antonia";

        assertDoesNotThrow(() -> staffManager.modifyStaffMemberName(staffId, newName),
        "Owner should have permission to modify staff member profile");

        StaffMember updated = staffManager.selectStaffMember(staffId);
        assertNotNull(updated, "Staff member should exist after completion");
        assertEquals(newName, ((BaseStaffMember)updated).getName(), "Name should be updated");

        LOGGER.info("Owner successfully modified staff member profile");
    }

    @Test
    @Order(8)
    void testOrganizerCanModifyStaffMember() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(organizer.getId());
        organizer = app.getUserManager().getCurrentUser();
        assertEquals(organizer.getId(), app.getUserManager().getCurrentUser().getId(), "Organizer should be the user");

        LOGGER.info("Testing organizer access to modify staff member");

        int staffId = 5;
        String newPhoneNumber = "+39 3789247645";

        assertDoesNotThrow(() -> staffManager.modifyStaffMemberPhoneNumber(staffId, newPhoneNumber),
         "Organizer should have permission to modify staff member profile");

        StaffMember updated = staffManager.selectStaffMember(staffId);
        assertNotNull(updated, "Staff member should exist after completion");
        assertEquals(newPhoneNumber, ((BaseStaffMember)updated).getPhoneNumber(), "Phone number should be updated");

        LOGGER.info("Organizer successfully modified staff member profile");
    }

    @Test
    @Order(9)
    void testRandomMemberCannotModifyStaffMember() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(randomMember.getId());
        randomMember = app.getUserManager().getCurrentUser();
        assertEquals(randomMember.getId(), app.getUserManager().getCurrentUser().getId(), "Random member should be the user");

        LOGGER.info("Testing random member access to modify staff member profile (should fail)");

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.modifyStaffMembertaxIdCode(5, "SLVSLV90A01F205X")
        );
        assertEquals("Access allowed only to owner and organizers", e.getMessage());

        LOGGER.info("Random member correctly prevented: " + e.getMessage());
    }

    // rimozione staff member senza contratto e ferie
    @Test
    @Order(16)
    void testOwnerCanDeleteStaffMember() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LOGGER.info("Testing owner access to delete staff member");

        assertDoesNotThrow(() -> staffManager.deleteStaffMember(11),
            "Owner should have permission to delete staff member");

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.selectStaffMember(11),
            "Staff member not exist after deletion"
        );

        LOGGER.info("Owner successfully deleted staff member");
    }

    // rimozione staff member con contratto e ferie
    @Test
    @Order(17)
    void testOrganizerCanDeleteStaffMember() throws UseCaseLogicException {
        // owner fa queste operazioni solo per il test
        LOGGER.info("Testing organizer access to delete staff member, contract and vacations");

        int idStaff = staffManager.createStaffMember("Mirco", "+39 3933933939", "Mirco@gmail.com", "Via Sansovino 1, Torino", "MRCMRC90A01HH05X");
        int idContract = contractManager.createContract(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), 10, 180, new Permanent(), idStaff);
        int idVacation1 = vacationManager.createVacation(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 15), idContract);
        int idVacation2 = vacationManager.createVacation(LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 15), idContract);

        app.getUserManager().fakeLogin(organizer.getId());
        organizer = app.getUserManager().getCurrentUser();
        assertEquals(organizer.getId(), app.getUserManager().getCurrentUser().getId(), "Organizer should be the user");
        service.deleteStaffMember(idStaff, idContract);

        HashSet<Integer> idVacations = vacationManager.selectIdVacationsByIdContract(idContract);
        assertTrue(idVacations.isEmpty(), "Vacations should be deleted");

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> contractManager.selectContract(idContract),
            "Contract should not exist after deletion"
        );

        UseCaseLogicException e2 = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.selectStaffMember(idStaff),
            "Staff member not exist after deletion"
        );

        LOGGER.info("Organizer successfully deleted staff member, contract and vacations");
    }

    @Test
    @Order(18)
    void testRandomMemberCannotDeleteStaffMember() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(randomMember.getId());
        randomMember = app.getUserManager().getCurrentUser();
        assertEquals(randomMember.getId(), app.getUserManager().getCurrentUser().getId(), "Random member should be the user");

        LOGGER.info("Testing random member access to delete staff member (should fail)");

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.deleteStaffMember(9)
        );
        assertEquals("Access allowed only to owner and organizers", e.getMessage());

        LOGGER.info("Random member correctly prevented: " + e.getMessage());
    }

    @Test
    @Order(19)
    void testOwnerCanAddRole() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LOGGER.info("Testing owner access to add role");
        assertDoesNotThrow(() -> staffManager.addStaffMemberRole(4, "CHEF"),
            "Owner should have permission to add role");
        Set<Integer> roles = staffManager.selectStaffMemberRoles(4);
        assertTrue(roles.contains(2), "Role 'CHEF' should be added to staff member roles");
        LOGGER.info("Owner successfully added role");

        LOGGER.info("Testing to add an existing role");
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.addStaffMemberRole(4, "CHEF"),
            "Should not add a role that already exists"
        );
        LOGGER.info("Couldn't add role as expected");

        LOGGER.info("Testing to add organizer role");
        UseCaseLogicException e2 = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.addStaffMemberRole(4, "ORGANIZER"),
            "Should not add organizer role to someone who already has a role"
        );
        LOGGER.info("Couldn't add role as expected");

        LOGGER.info("Testing to add a role to owner");
        UseCaseLogicException e3 = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.addStaffMemberRole(0, "COOKER"),
            "Should not add a role to owner"
        );
        LOGGER.info("Couldn't add role as expected");

        LOGGER.info("Testing to add a role to organizer");
        UseCaseLogicException e4 = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.addStaffMemberRole(7, "COOKER"),
            "Should not add a role to organizer"
        );
        LOGGER.info("Couldn't add role as expected");

        LOGGER.info("Testing to add an invalid role");
        UseCaseLogicException e5 = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.addStaffMemberRole(7, "PIPPO"),
            "Should not add invalid role"
        );
        LOGGER.info("Couldn't add role as expected");
    }

    @Test
    @Order(20)
    void testOrganizerCanAddRole() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(organizer.getId());
        organizer = app.getUserManager().getCurrentUser();
        assertEquals(organizer.getId(), app.getUserManager().getCurrentUser().getId(), "Organizer should be the user");

        LOGGER.info("Testing organizer access to add role");

        assertDoesNotThrow(() -> staffManager.addStaffMemberRole(3, "CHEF"),
            "Organizer should have permission to add role");

        Set<Integer> roles = staffManager.selectStaffMemberRoles(3);
        assertTrue(roles.contains(2), "Role 'CHEF' should be added to staff member roles");

        LOGGER.info("Organizer successfully added role");
    }

    @Test
    @Order(21)
    void testRandomMemberCannotAddRole() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(randomMember.getId());
        randomMember = app.getUserManager().getCurrentUser();
        assertEquals(randomMember.getId(), app.getUserManager().getCurrentUser().getId(), "Random member should be the user");

        LOGGER.info("Testing random member access to add role (should fail)");

        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.addStaffMemberRole(3, "CHEF")
        );
        assertEquals("Access allowed only to owner and organizers", e.getMessage());

        LOGGER.info("Random member correctly prevented: " + e.getMessage());
    }

    @Test
    @Order(22)
    void testOwnerCanRemoveRole() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LOGGER.info("Testing owner access to remove role");
        assertDoesNotThrow(() -> staffManager.removeStaffMemberRole(1, "SERVICE_STAFF"),
            "Owner should have permission to remove role");
        Set<Integer> roles = staffManager.selectStaffMemberRoles(1);
        assertFalse(roles.contains(4), "Role 'SERVICE_STAFF' should be removed from staff member roles");
        LOGGER.info("Owner successfully removed role");

        LOGGER.info("Testing to remove an invalid role");
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.removeStaffMemberRole(7, "PIPPO"),
            "Should not remove invalid role"
        );
        LOGGER.info("Couldn't remove role as expected");

        LOGGER.info("Testing to remove a non existing role");
        UseCaseLogicException e2 = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.removeStaffMemberRole(1, "CHEF"),
            "Should not remove a non existing role"
        );
        LOGGER.info("Couldn't remove role as expected");

        LOGGER.info("Testing to remove role to owner");
        UseCaseLogicException e3 = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.removeStaffMemberRole(0, "OWNER"),
            "Should not remove role to owner"
        );
        LOGGER.info("Couldn't remove role as expected");
    }

    @Test
    @Order(23)
    void testOrganizerCanRemoveRole() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(organizer.getId());
        organizer = app.getUserManager().getCurrentUser();
        assertEquals(organizer.getId(), app.getUserManager().getCurrentUser().getId(), "Organizer should be the user");

        LOGGER.info("Testing organizer access to remove role");

        assertDoesNotThrow(() -> staffManager.removeStaffMemberRole(6, "SERVICE_STAFF"),
            "Organizer should have permission to remove role");
        Set<Integer> roles = staffManager.selectStaffMemberRoles(6);
        assertFalse(roles.contains(4), "Role 'SERVICE_STAFF' should be removed from staff member roles");

        LOGGER.info("Organizer successfully removed role");
    }

    @Test
    @Order(24)
    void testRandomMemberCannotRemoveRole() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(randomMember.getId());
        randomMember = app.getUserManager().getCurrentUser();
        assertEquals(randomMember.getId(), app.getUserManager().getCurrentUser().getId(), "Random member should be the user");

        LOGGER.info("Testing random member access to remove role (should fail)");
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.removeStaffMemberRole(1, "SERVICE_STAFF")
        );
        assertEquals("Access allowed only to owner and organizers", e.getMessage());
        LOGGER.info("Random member correctly prevented: " + e.getMessage());
    }

    //TEST VALIDAZIONE CAMPI

    @Test
    @Order(25)
    void testCreationStaffMemberInvalidName() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LOGGER.info("Testing creation staff member with invalid data");
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.createStaffMember(
                null, "+39 3245678877", "pippo@gmail.com"
            )
        );
        assertEquals("Invalid name", e.getMessage());
        LOGGER.info("Creation failed as expected due to invalid name");
    }

    @Test
    @Order(26)
    void testCreationStaffMemberInvalidPhoneNumber() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LOGGER.info("Testing creation staff member with invalid phone number");
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.createStaffMember(
                "Pippo", null, "pippo@gmail.com"
            )
        );
        assertEquals("Invalid phone number", e.getMessage());
        LOGGER.info("Creation failed as expected due to invalid phone number");
    }

    @Test
    @Order(27)
    void testCreationStaffMemberDuplicatePhone() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LOGGER.info("Testing creation staff member with duplicate phone number");
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.createStaffMember(
                "Luigi", "+39 3201234567", "luigi@gmail.com"
            )
        );
        assertEquals("Invalid phone number", e.getMessage());
        LOGGER.info("Creation failed as expected due to duplicate phone number");
    }

    @Test
    @Order(28)
    void testCreationStaffMemberInvalidEmail() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LOGGER.info("Testing creation staff member with invalid email");
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.createStaffMember(
                "Pippo", "+39 3245678877", null
            )
        );
        assertEquals("Invalid email", e.getMessage());
        LOGGER.info("Creation failed as expected due to invalid email");
    }

    @Test
    @Order(29)
    void testCreationStaffMemberDuplicateEmail() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LOGGER.info("Testing creation staff member with duplicate email");
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.createStaffMember(
                "Elena", "+39 355667788", "mihai@gmail.com"
            )
        );
        assertEquals("Invalid email", e.getMessage());
        LOGGER.info("Creation failed as expected due to duplicate email");
    }

    @Test
    @Order(30)
    void testCreationStaffMemberDuplicateTaxId() throws UseCaseLogicException {
        app.getUserManager().fakeLogin(owner.getId());
        owner = app.getUserManager().getCurrentUser();
        assertEquals(owner.getId(), app.getUserManager().getCurrentUser().getId(), "Owner should be the user");

        LOGGER.info("Testing creation staff member with duplicate tax_id_code");
        UseCaseLogicException e = assertThrows(
            UseCaseLogicException.class,
            () -> staffManager.createStaffMember(
                "Lucia", "+39 377889900", "lucia@gmail.com", null, "MHIMHI90A01F205X"
            )
        );
        assertEquals("Invalid tax id", e.getMessage());
        LOGGER.info("Creation failed as expected due to duplicate tax id code");
    }

    

}



