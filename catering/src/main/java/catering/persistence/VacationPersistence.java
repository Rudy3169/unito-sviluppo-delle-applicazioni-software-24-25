package catering.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.vacation.Vacation;
import catering.businesslogic.vacation.VacationEventReceiver;
import catering.util.DateUtils;
import catering.util.LogManager;

public class VacationPersistence implements VacationEventReceiver{

    // TODO: raggruppare tutte le notify

    // TODO: verificare durante eliminazione e creazione come si unisce al resto, se eliminare altro o se aggiungere ferie ad altro

    private static final Logger LOGGER = LogManager.getLogger(VacationPersistence.class);

    private int id;

    private int affectedRows;

    public void updateVacationCreated(Vacation vacation) {
        try {
            String query = "INSERT INTO Vacations (startDate, endDate, days, contract_id) VALUES (?, ?, ?, ?);";
            LocalDate startDate = vacation.getVacationStartDate();
            LocalDate endDate = vacation.getVacationEndDate();
            int days = vacation.getVacationDays();
            int idContract = vacation.getIdContract();
            PersistenceManager.executeUpdate(query, startDate, endDate, days, idContract);
            // Get the ID of the newly inserted event
            id = PersistenceManager.getLastId();
            LOGGER.info("Saved vacation (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error saving vacation to DB", e);
            throw new PersistenceException("Could not persist vacation", e);
        }  
    }

    public void updatePeriodChanged(Vacation vacation) {
        try {
            String query = "UPDATE Vacations SET startDate = ?, endDate = ?, days = ? WHERE id = ?";
            LocalDate startDate = vacation.getVacationStartDate();
            LocalDate endDate = vacation.getVacationEndDate();
            int days = vacation.getVacationDays();
            int id = vacation.getId();
            affectedRows = PersistenceManager.executeUpdate(query, startDate, endDate, days, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Nessuna ferie trovata con id " + id);
            LOGGER.info("Updated vacation's period date ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating vacation's period on DB", e);
            throw new PersistenceException("Could not persist vacation's period", e);
        }
    }

    public void updateStartDateChanged(Vacation vacation) {
        try {
            String query = "UPDATE Vacations SET startDate = ?, days = ? WHERE id = ?";
            LocalDate startDate = vacation.getVacationStartDate();
            int days = vacation.getVacationDays();
            int id = vacation.getId();
            affectedRows = PersistenceManager.executeUpdate(query, startDate, days, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Nessuna ferie trovata con id " + id);
            LOGGER.info("Updated vacation's start date ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating vacation's start date on DB", e);
            throw new PersistenceException("Could not persist vacation's start date", e);
        }
    }

    public void updateEndDateChanged(Vacation vacation) {
        try {
            String query = "UPDATE Vacations SET endDate = ?, days = ? WHERE id = ?";
            LocalDate endDate = vacation.getVacationEndDate();
            int days = vacation.getVacationDays();
            int id = vacation.getId();
            affectedRows = PersistenceManager.executeUpdate(query, endDate, days, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Nessuna ferie trovata con id " + id);
            LOGGER.info("Updated vacation's end date ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating vacation's end date on DB", e);
            throw new PersistenceException("Could not persist vacation's end date", e);
        }
    }

    public void updateVacationDeleted(int idVacation) {
        try {
            String query = "DELETE FROM Vacation WHERE id = ?";
            affectedRows = PersistenceManager.executeUpdate(query, idVacation);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Nessuna ferie trovata con id " + idVacation);
            LOGGER.info("Deleted vacation");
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
                    Date startDateRaw = DateUtils.getDateFromResultSet(rs, "startDate");
                    Date endDateRaw = DateUtils.getDateFromResultSet(rs, "endDate");
                    LocalDate startDate = startDateRaw.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                    LocalDate endDate = endDateRaw.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                    int days = rs.getInt("days");
                    int idContract = rs.getInt("contract_id");
                    Vacation vacation = new Vacation(id, startDate, endDate, days, idContract);
                    vacationHolder[0] = vacation;
                }
            }, id);
            LOGGER.info("Selected vacation");
            if (!vacationFound[0]) 
                return null;
            return vacationHolder[0];
        } catch(Exception e) {
            LOGGER.log(Level.SEVERE, "Error selecting a vacation from DB", e);
            throw new PersistenceException("Could not retrieve vacation", e);
        }
    }

}
