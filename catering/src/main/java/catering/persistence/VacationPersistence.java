package catering.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashSet;
import java.util.logging.Level;
import java.util.logging.Logger;

import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.vacation.Vacation;
import catering.businesslogic.vacation.VacationEventReceiver;
import catering.service.StaffContractVacationService.ApprovalType;
import catering.util.DateUtils;
import catering.util.LogManager;

public class VacationPersistence implements VacationEventReceiver{

    private static final Logger LOGGER = LogManager.getLogger(VacationPersistence.class);

    private int id;

    private int affectedRows;

    public void updateVacationCreated(Vacation vacation) {
        try {
            String query = "INSERT INTO Vacations (start_date, end_date, contract_id) VALUES (?, ?, ?);";
            LocalDate startDate = vacation.getVacationStartDate();
            LocalDate endDate = vacation.getVacationEndDate();
            int idContract = vacation.getIdContract();
            affectedRows = PersistenceManager.executeUpdate(query, startDate, endDate, idContract);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Error creating vacation (ID: " + id + ")");
            // Get the ID of the newly inserted event
            id = PersistenceManager.getLastId();
            vacation.setId(id);
            LOGGER.info("Saved vacation (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error saving vacation to DB", e);
            throw new PersistenceException("Could not persist vacation", e);
        }  
    }

    public void updateStartDateChanged(Vacation vacation) {
        try {
            String query = "UPDATE Vacations SET start_date = ? WHERE id = ?";
            LocalDate startDate = vacation.getVacationStartDate();
            int id = vacation.getId();
            affectedRows = PersistenceManager.executeUpdate(query, startDate, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No vacation found (ID: " + id + ")");
            LOGGER.info("Updated vacation's start date (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating vacation's start date on DB", e);
            throw new PersistenceException("Could not persist vacation's start date", e);
        }
    }

    public void updateEndDateChanged(Vacation vacation) {
        try {
            String query = "UPDATE Vacations SET end_date = ? WHERE id = ?";
            LocalDate endDate = vacation.getVacationEndDate();
            int id = vacation.getId();
            affectedRows = PersistenceManager.executeUpdate(query, endDate, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No vacation found (ID: " + id + ")");
            LOGGER.info("Updated vacation's end date (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating vacation's end date on DB", e);
            throw new PersistenceException("Could not persist vacation's end date", e);
        }
    }

    public void updateVacationApproval(int idVacation, ApprovalType approvalType) {
        try {
            String query = "UPDATE Vacations SET state = ? WHERE id = ?";
            String state = approvalType.name();
            affectedRows = PersistenceManager.executeUpdate(query, state, idVacation);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No vacation found (ID: " + idVacation + ")");
            LOGGER.info("Updated vacation's approval (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating vacation's approval on DB", e);
            throw new PersistenceException("Could not persist vacation's approval", e);
        }
    }

    public void updateVacationDeleted(int idVacation) {
        try {
            String query = "DELETE FROM Vacations WHERE id = ?";
            affectedRows = PersistenceManager.executeUpdate(query, idVacation);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No vacation found (ID: " + idVacation + ")");
            LOGGER.info("Deleted vacation (ID: " + idVacation + ")");
        } catch(Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting vacation from DB", e);
            throw new PersistenceException("Could not delete vacation", e);
        }
    }

    public Vacation findVacationById(int id) {
        try{
            String query = "SELECT * FROM Vacations WHERE id = ?";
            final Vacation[] vacationHolder = new Vacation[1];
            final boolean[] vacationFound = new boolean[1];
            PersistenceManager.executeQuery(query, new ResultHandler() {
                @Override
                public void handle(ResultSet rs) throws SQLException {
                    vacationFound[0] = true;
                    int id = rs.getInt("id");
                    Date startDateRaw = DateUtils.getDateFromResultSet(rs, "start_date");
                    Date endDateRaw = DateUtils.getDateFromResultSet(rs, "end_date");
                    LocalDate startDate = startDateRaw.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                    LocalDate endDate = endDateRaw.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                    String state = rs.getString("state");
                    int idContract = rs.getInt("contract_id");
                    Vacation vacation = new Vacation(id, startDate, endDate, state, idContract);
                    vacationHolder[0] = vacation;
                }
            }, id);
            if (!vacationFound[0]) 
                return null;
            LOGGER.info("Selected vacation (ID: " + id + ")");
            return vacationHolder[0];
        } catch(Exception e) {
            LOGGER.log(Level.SEVERE, "Error selecting a vacation from DB", e);
            throw new PersistenceException("Could not retrieve vacation", e);
        }
    }

    public HashSet<Integer> findVacationsByContract(int idContract) {
        HashSet<Integer> idVacations = new HashSet<>();
        try {
            String query = "SELECT id FROM Vacations WHERE contract_id = ?";
            PersistenceManager.executeQuery(query, new ResultHandler() {
                public void handle(ResultSet rs) throws SQLException {
                    Integer idVacation = rs.getInt("id");
                    idVacations.add(idVacation);
                }
            }, idContract);
            LOGGER.info("Selected vacations");
            return idVacations;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error selecting vacations", e);
            throw new PersistenceException("Could not retrieve vacations", e);
        }
    }

    public boolean hasVacations(int idContract) {
        try {
            String query = "SELECT COUNT(*) as count FROM Vacations WHERE contract_id = ? AND state IN ('PENDING', 'ACCEPTED')";
            final boolean[] hasVacation = new boolean[1];

            PersistenceManager.executeQuery(query, new ResultHandler() {
                @Override
                public void handle(ResultSet rs) throws SQLException {
                    int count = rs.getInt("count");
                    hasVacation[0] = count > 0;
                }
            }, idContract);
            LOGGER.info("Checked vacation existence (ID_Contract: " + idContract + ")");
            return hasVacation[0];
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error checking vacation existence", e);
            throw new PersistenceException("Could not check vacation existence", e);
        }
    }

}
