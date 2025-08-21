package catering.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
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
            String name = baseStaffMember.getName();
            String phoneNumber = baseStaffMember.getPhoneNumber();
            String email = baseStaffMember.getEmail();
            String address = baseStaffMember.getAddress();
            String taxIdCode = baseStaffMember.getTaxIdCode();
            affectedRows = PersistenceManager.executeUpdate(query, name, phoneNumber, email, address, taxIdCode);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Errore nel creare staff member con id: " + id);
            // Get the ID of the newly inserted event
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
            LOGGER.info("Selected staff member");
            if (!staffMemberFound[0]) 
                return null;
            return staffMemberHolder[0];
        } catch(Exception e) {
            LOGGER.log(Level.SEVERE, "Error selecting a staff member from DB", e);
            throw new PersistenceException("Could not retrieve staff member", e);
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
            LOGGER.info("Selected staff member roles");
            return roles;
        } catch(Exception e) {
            LOGGER.log(Level.SEVERE, "Error selecting a staff member from DB", e);
            throw new PersistenceException("Could not retrieve staff member", e);
        }
    }

    public void updateStaffMemberCompleted(StaffMember staffMember) {
        try {
            String query = "UPDATE StaffMembers SET name = ? WHERE id = ?";
            String name = ((BaseStaffMember)staffMember).getName();
            int id = ((BaseStaffMember)staffMember).getId();
            affectedRows = PersistenceManager.executeUpdate(query, name, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Nessun contratto trovato con id " + id);
            LOGGER.info("Updated contract's start date ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating contract's start date on DB", e);
            throw new PersistenceException("Could not persist contract's start date", e);
        }
    }

    public void updateNameChanged(StaffMember staffMember) {
        try {
            String query = "UPDATE StaffMembers SET address = ?, tax_id_code WHERE = ? WHERE id = ?";
            String name = ((BaseStaffMember)staffMember).getAddress();
            String taxIdCode = ((BaseStaffMember)staffMember).getTaxIdCode();
            int id = ((BaseStaffMember)staffMember).getId();
            affectedRows = PersistenceManager.executeUpdate(query, name, taxIdCode, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Nessun contratto trovato con id " + id);
            LOGGER.info("Updated contract's start date ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating contract's start date on DB", e);
            throw new PersistenceException("Could not persist contract's start date", e);
        }
    }

    public void updatePhoneNumberChanged(StaffMember staffMember) {
        try {
            String query = "UPDATE StaffMembers SET phone_number = ? WHERE id = ?";
            String phoneNumber = ((BaseStaffMember)staffMember).getPhoneNumber();
            int id = ((BaseStaffMember)staffMember).getId();
            affectedRows = PersistenceManager.executeUpdate(query, phoneNumber, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Nessun contratto trovato con id " + id);
            LOGGER.info("Updated contract's start date ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating contract's start date on DB", e);
            throw new PersistenceException("Could not persist contract's start date", e);
        }
    }

    public void updateEmailChanged(StaffMember staffMember) {
        try {
            String query = "UPDATE StaffMembers SET email = ? WHERE id = ?";
            String email = ((BaseStaffMember)staffMember).getEmail();
            int id = ((BaseStaffMember)staffMember).getId();
            affectedRows = PersistenceManager.executeUpdate(query, email, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Nessun contratto trovato con id " + id);
            LOGGER.info("Updated contract's start date ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating contract's start date on DB", e);
            throw new PersistenceException("Could not persist contract's start date", e);
        }
    }

    public void updateAddressChanged(StaffMember staffMember) {
        try {
            String query = "UPDATE StaffMembers SET address = ? WHERE id = ?";
            String address = ((BaseStaffMember)staffMember).getAddress();
            int id = ((BaseStaffMember)staffMember).getId();
            affectedRows = PersistenceManager.executeUpdate(query, address, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Nessun contratto trovato con id " + id);
            LOGGER.info("Updated contract's start date ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating contract's start date on DB", e);
            throw new PersistenceException("Could not persist contract's start date", e);
        }
    }

    public void updateTaxIdCodeChanged(StaffMember staffMember) {
        try {
            String query = "UPDATE StaffMembers SET tax_id_code = ? WHERE id = ?";
            String taxIdCode = ((BaseStaffMember)staffMember).getTaxIdCode();
            int id = ((BaseStaffMember)staffMember).getId();
            affectedRows = PersistenceManager.executeUpdate(query, taxIdCode, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Nessun contratto trovato con id " + id);
            LOGGER.info("Updated contract's start date ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating contract's start date on DB", e);
            throw new PersistenceException("Could not persist contract's start date", e);
        }
    }

    public void updateStaffMemberDeleted(int idStaffMember) {
        try {
            String query = "DELETE FROM StaffMembers WHERE id = ?";
            affectedRows = PersistenceManager.executeUpdate(query, idStaffMember);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Nessun contratto trovato con id " + idStaffMember);
            LOGGER.info("Deleted vacation");
        } catch(Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting contract from DB", e);
            throw new PersistenceException("Could not delete contract", e);
        }
    }

    public void updateStaffMemberRoleAdded(int idStaffMember, int idRole) {
        try {
            String query = "INSERT INTO UserRoles (user_id, role_id) VALUES (?, ?);";
            affectedRows = PersistenceManager.executeUpdate(query, idStaffMember, idRole);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Errore nel creare staff member con id: " + id);
            // Get the ID of the newly inserted event
            id = PersistenceManager.getLastId();
            //baseStaffMember.setId(id);
            LOGGER.info("Saved staff member (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error saving staff member to DB", e);
            throw new PersistenceException("Could not persist staff member", e);
        } 
    }

    public void updateStaffMemberRoleRemoved(int idStaffMember, int idRole) {
        try {
            String query = "DELETE FROM UserRoles WHERE user_id = ? AND role_id = ?";
            affectedRows = PersistenceManager.executeUpdate(query, idStaffMember, idRole);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Nessun contratto trovato con id " + idStaffMember);
            LOGGER.info("Deleted vacation");
        } catch(Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting contract from DB", e);
            throw new PersistenceException("Could not delete contract", e);
        }
    }

}
