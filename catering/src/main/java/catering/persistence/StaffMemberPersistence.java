package catering.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.staff.BaseStaffMember;
import catering.businesslogic.staff.StaffMember;
import catering.businesslogic.staff.StaffMemberEventReceiver;
import catering.util.LogManager;

public class StaffMemberPersistence implements StaffMemberEventReceiver{

    private static final Logger LOGGER = LogManager.getLogger(StaffMemberPersistence.class);

    private int id;

    private int affectedRows;

    public void updateStaffMemberCreated(StaffMember staffMember) {
        try {
            String query = "INSERT INTO StaffMembers (name, phone_number, email, address, tax_id_code) VALUES (?, ?, ?, ?, ?);";
            BaseStaffMember baseStaffMember = (BaseStaffMember) staffMember;
            affectedRows = PersistenceManager.executeUpdate(query,
                baseStaffMember.getName(),
                baseStaffMember.getPhoneNumber(),
                baseStaffMember.getEmail(),
                baseStaffMember.getAddress(),
                baseStaffMember.getTaxIdCode()
            );
            if (affectedRows == 0)
                throw new UseCaseLogicException("Error creating staff member (ID: " + id + ")");
            id = PersistenceManager.getLastId();
            baseStaffMember.setId(id);
            LOGGER.info("Saved staff member (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error saving staff member to DB", e);
            throw new PersistenceException("Could not persist staff member", e);
        } 
    }

    public StaffMember findStaffMemberById(int idStaffMember) {
        try{
            String query = "SELECT * FROM StaffMembers WHERE id = ?";
            final StaffMember[] staffMemberHolder = new StaffMember[1];
            final boolean[] staffMemberFound = new boolean[1];
            PersistenceManager.executeQuery(query, new ResultHandler() {
                @Override
                public void handle(ResultSet rs) throws SQLException {
                    staffMemberFound[0] = true;
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String phoneNumber = rs.getString("phone_number");
                    String email = rs.getString("email");
                    String address = rs.getString("address");
                    String taxIdCode = rs.getString("tax_id_code");
                    StaffMember staffMember = new BaseStaffMember(id, name, phoneNumber, email, address, taxIdCode);
                    staffMemberHolder[0] = staffMember;
                }
            }, idStaffMember);
            if (!staffMemberFound[0]) 
                return null;
            LOGGER.info("Selected staff member (ID: " + idStaffMember + ")");
            return staffMemberHolder[0];
        } catch(Exception e) {
            LOGGER.log(Level.SEVERE, "Error selecting staff member from DB", e);
            throw new PersistenceException("Could not retrieve staff member", e);
        }
    } 

    //TODO: solo per test, togliere
    public static ArrayList<StaffMember> findAllStaffMembers() {
        try{
            Set<Integer> roles = new HashSet<>();
            String query = "SELECT * FROM StaffMembers";
            ArrayList<StaffMember> all = new ArrayList<>();
            PersistenceManager.executeQuery(query, new ResultHandler() {
                @Override
                public void handle(ResultSet rs) throws SQLException {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String phoneNumber = rs.getString("phone_number");
                    String email = rs.getString("email");
                    String address = rs.getString("address");
                    String taxIdCode = rs.getString("tax_id_code");
                    StaffMember staffMember = new BaseStaffMember(id, name, phoneNumber, email, address, taxIdCode);
                    all.add(staffMember);
                }
            });
            return all;
        } catch(Exception e) {
            LOGGER.log(Level.SEVERE, "Error selecting staff member roles from DB", e);
            throw new PersistenceException("Could not retrieve staff member roles", e);
        }
    }

    public Set<Integer> findStaffMemberRolesById(int idStaffMember) {
        try{
            Set<Integer> roles = new HashSet<>();
            String query = "SELECT * FROM UserRoles WHERE user_id = ?";

            PersistenceManager.executeQuery(query, new ResultHandler() {
                @Override
                public void handle(ResultSet rs) throws SQLException {
                    Integer idRole = rs.getInt("role_id");
                    roles.add(idRole);
                }
            }, idStaffMember);
            LOGGER.info("Selected roles of staff member (ID: " + idStaffMember + ")");
            return roles;
        } catch(Exception e) {
            LOGGER.log(Level.SEVERE, "Error selecting staff member roles from DB", e);
            throw new PersistenceException("Could not retrieve staff member roles", e);
        }
    }


    public void updateStaffMemberCompleted(StaffMember staffMember) {
        try {
            String query = "UPDATE StaffMembers SET address = ?, tax_id_code = ? WHERE id = ?";
            String name = ((BaseStaffMember)staffMember).getAddress();
            String taxIdCode = ((BaseStaffMember)staffMember).getTaxIdCode();
            int id = staffMember.getId();
            affectedRows = PersistenceManager.executeUpdate(query, name, taxIdCode, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No staff member found (ID: " + id + ")");
            LOGGER.info("Updated staff member profile (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating staff member profile on DB", e);
            throw new PersistenceException("Could not persist staff member data", e);
        }
    }

    public void updateNameChanged(StaffMember staffMember) {
        try {
            String query = "UPDATE StaffMembers SET name = ? WHERE id = ?";
            String name = ((BaseStaffMember)staffMember).getName();
            int id = staffMember.getId();
            affectedRows = PersistenceManager.executeUpdate(query, name, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No staff member found (ID: " + id + ")");
            LOGGER.info("Updated staff member name (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating staff member name on DB", e);
            throw new PersistenceException("Could not persist staff member name", e);
        }
    }

    public void updatePhoneNumberChanged(StaffMember staffMember) {
        try {
            String query = "UPDATE StaffMembers SET phone_number = ? WHERE id = ?";
            String phoneNumber = ((BaseStaffMember)staffMember).getPhoneNumber();
            int id = staffMember.getId();
            affectedRows = PersistenceManager.executeUpdate(query, phoneNumber, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No staff member found (ID: " + id + ")");
            LOGGER.info("Updated staff member phone number (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating staff member phone number on DB", e);
            throw new PersistenceException("Could not persist staff member phone number", e);
        }
    }

    public void updateEmailChanged(StaffMember staffMember) {
        try {
            String query = "UPDATE StaffMembers SET email = ? WHERE id = ?";
            String email = ((BaseStaffMember)staffMember).getEmail();
            int id = staffMember.getId();
            affectedRows = PersistenceManager.executeUpdate(query, email, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No staff member found (ID: " + id + ")");
            LOGGER.info("Updated staff member email (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating staff member email on DB", e);
            throw new PersistenceException("Could not persist staff member email", e);
        }
    }

    public void updateAddressChanged(StaffMember staffMember) {
        try {
            String query = "UPDATE StaffMembers SET address = ? WHERE id = ?";
            String address = ((BaseStaffMember)staffMember).getAddress();
            int id = staffMember.getId();
            affectedRows = PersistenceManager.executeUpdate(query, address, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No staff member found (ID: " + id + ")");
            LOGGER.info("Updated staff member address (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating staff member address on DB", e);
            throw new PersistenceException("Could not persist staff member address", e);
        }
    }

    public void updateTaxIdCodeChanged(StaffMember staffMember) {
        try {
            String query = "UPDATE StaffMembers SET tax_id_code = ? WHERE id = ?";
            String taxIdCode = ((BaseStaffMember)staffMember).getTaxIdCode();
            int id = staffMember.getId();
            affectedRows = PersistenceManager.executeUpdate(query, taxIdCode, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No staff member found (ID: " + id + ")");
            LOGGER.info("Updated staff member tax id code (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating staff member tax id code on DB", e);
            throw new PersistenceException("Could not persist staff member tax id code", e);
        }
    }

    public void updateStaffMemberDeleted(int idStaffMember) {
        try {
            String query = "DELETE FROM StaffMembers WHERE id = ?";
            affectedRows = PersistenceManager.executeUpdate(query, idStaffMember);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No staff member found (ID: " + idStaffMember + ")");
            LOGGER.info("Deleted staff member (ID: " + idStaffMember + ")");
        } catch(Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting staff member from DB", e);
            throw new PersistenceException("Could not delete staff member", e);
        }
    }

    public void updateStaffMemberRoleAdded(int idStaffMember, int idRole) {
        try {
            String query = "INSERT INTO UserRoles (user_id, role_id) VALUES (?, ?);";
            affectedRows = PersistenceManager.executeUpdate(query, idStaffMember, idRole);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Error adding role to staff member (ID: " + idStaffMember + ")");
            // Get the ID of the newly inserted event
            id = PersistenceManager.getLastId();
            //baseStaffMember.setId(id);
            LOGGER.info("Added role to staff member (ID: " + idStaffMember + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error adding role to staff member", e);
            throw new PersistenceException("Could not persist role", e);
        } 
    }

    public void updateStaffMemberRoleRemoved(int idStaffMember, int idRole) {
        try {
            String query = "DELETE FROM UserRoles WHERE user_id = ? AND role_id = ?";
            affectedRows = PersistenceManager.executeUpdate(query, idStaffMember, idRole);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No staff member found (ID: " + idStaffMember + ")");
            LOGGER.info("Deleted role to staff member (ID: " + idStaffMember + ")");
        } catch(Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting role from DB", e);
            throw new PersistenceException("Could not delete role", e);
        }
    }

}
