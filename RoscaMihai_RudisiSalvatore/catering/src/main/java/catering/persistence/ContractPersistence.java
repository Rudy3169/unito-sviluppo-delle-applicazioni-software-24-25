package catering.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.logging.Level;
import java.util.logging.Logger;

import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.contract.ContractContext;
import catering.businesslogic.contract.ContractEventReceiver;
import catering.businesslogic.contract.ContractType;
import catering.businesslogic.contract.Occasional;
import catering.businesslogic.contract.Permanent;
import catering.util.LogManager;

public class ContractPersistence implements ContractEventReceiver {

    private static final Logger LOGGER = LogManager.getLogger(ContractPersistence.class);

    private int id;

    private int affectedRows;

    public void updateContractCreated(ContractContext contract) {
        try {
            String query = "INSERT INTO Contracts (start_date, end_date, hourly_pay, working_hours, type, staff_member_id) VALUES (?, ?, ?, ?, ?, ?);";
            LocalDate startDate = contract.getContractStartDate();
            LocalDate endDate = contract.getContractEndDate();
            float hourlyPay = contract.getHourlyPay();
            int workingHours = contract.getWorkingHours();
            String type = contract.getType();
            int idStaffMember = contract.getIdStaffMember();
            affectedRows = PersistenceManager.executeUpdate(query, startDate, endDate, hourlyPay, workingHours, type, idStaffMember);
            if (affectedRows == 0)
                throw new UseCaseLogicException("Error creating contract (ID: " + id + ")");
            // Get the ID of the newly inserted event
            id = PersistenceManager.getLastId();
            contract.setId(id);
            LOGGER.info("Saved contract (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error saving contract to DB", e);
            throw new PersistenceException("Could not persist contract", e);
        } 
    }

    public void updateStartDateChanged(ContractContext contract) {
        try {
            String query = "UPDATE Contracts SET start_date = ? WHERE id = ?";
            LocalDate startDate = contract.getContractStartDate();
            int id = contract.getId();
            affectedRows = PersistenceManager.executeUpdate(query, startDate, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No contract found (ID: " + id + ")");
            LOGGER.info("Updated contract's start date (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating contract's start date on DB", e);
            throw new PersistenceException("Could not persist contract's start date", e);
        }
    }

    public void updateEndDateChanged(ContractContext contract) {
        try {
            String query = "UPDATE Contracts SET end_date = ? WHERE id = ?";
            LocalDate endDate = contract.getContractEndDate();
            int id = contract.getId();
            affectedRows = PersistenceManager.executeUpdate(query, endDate, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No contract found (ID: " + id + ")");
            LOGGER.info("Updated contract's end date (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating contract's end date on DB", e);
            throw new PersistenceException("Could not persist contract's end date", e);
        }
    }

    public void updateHourlyPayChanged(ContractContext contract) {
        try {
            String query = "UPDATE Contracts SET hourly_pay = ? WHERE id = ?";
            float hourly_pay = contract.getHourlyPay();
            int id = contract.getId();
            affectedRows = PersistenceManager.executeUpdate(query, hourly_pay, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No contract found (ID: " + id + ")");
            LOGGER.info("Updated contract's hourly pay (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating contract's hourly pay on DB", e);
            throw new PersistenceException("Could not persist contract's hourly pay", e);
        }
    }

    public void updateWorkingHoursChanged(ContractContext contract) {
        try {
            String query = "UPDATE Contracts SET working_hours = ? WHERE id = ?";
            int working_hours = contract.getWorkingHours();
            int id = contract.getId();
            affectedRows = PersistenceManager.executeUpdate(query, working_hours, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No contract found (ID: " + id + ")");
            LOGGER.info("Updated contract's working hours (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating contract's working hours on DB", e);
            throw new PersistenceException("Could not persist contract's working hours", e);
        }
    }

    public void updateBonusChanged(ContractContext contract) {
        try {
            String query = "UPDATE Contracts SET bonus = ? WHERE id = ?";
            float bonus = contract.getBonus();
            int id = contract.getId();
            affectedRows = PersistenceManager.executeUpdate(query, bonus, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No contract found (ID: " + id + ")");
            LOGGER.info("Updated contract's bonus ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating contract's bonus on DB", e);
            throw new PersistenceException("Could not persist contract's bonus", e);
        }
    }

    public void updateTotalVacationDaysChanged(ContractContext contract) {
        try {
            String query = "UPDATE Contracts SET total_vacation_days = ? WHERE id = ?";
            int totalVacationDays = ((Permanent)contract.getContractType()).getTotalVacationDays();
            int id = contract.getId();
            affectedRows = PersistenceManager.executeUpdate(query, totalVacationDays, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No contract found (ID: " + id + ")");
            LOGGER.info("Updated contract's total vacation days (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating contract's total vacation days on DB", e);
            throw new PersistenceException("Could not persist contract's total vacation days", e);
        }
    }

    public void updateContractUpgraded(ContractContext contract) {
        try {
            String query = "UPDATE Contracts SET type = ? WHERE id = ?";
            String type = contract.getType();
            int id = contract.getId();
            affectedRows = PersistenceManager.executeUpdate(query, type, id);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No contract found (ID: " + id + ")");
            LOGGER.info("Upgraded contract (ID: " + id + ")");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error upgrading contract on DB", e);
            throw new PersistenceException("Could not upgrade contract", e);
        }
    }

    public void updateContractDeleted(int idContract) {
        try {
            String query = "DELETE FROM Contracts WHERE id = ?";
            affectedRows = PersistenceManager.executeUpdate(query, idContract);
            if (affectedRows == 0)
                throw new UseCaseLogicException("No contract found (ID: " + idContract + ")");
            LOGGER.info("Deleted contract (ID: " + idContract + ")");
        } catch(Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting contract from DB", e);
            throw new PersistenceException("Could not delete contract", e);
        }
    }

    public ContractContext findContractById(int idContract) {
        try{
            String query = "SELECT * FROM Contracts WHERE id = ?";
            final ContractContext[] contractHolder = new ContractContext[1];
            final boolean[] contractFound = new boolean[1];
            PersistenceManager.executeQuery(query, new ResultHandler() {
                @Override
                public void handle(ResultSet rs) throws SQLException {
                    contractFound[0] = true;
                    int id = rs.getInt("id");
                    String startDateStr = rs.getString("start_date");
                    String endDateStr = rs.getString("end_date");
                    LocalDate startDate = (startDateStr != null && !startDateStr.isEmpty()) ? LocalDate.parse(startDateStr) : null;
                    LocalDate endDate = (endDateStr != null && !endDateStr.isEmpty()) ? LocalDate.parse(endDateStr) : null;
                    float hourlyPay = rs.getFloat("hourly_pay");
                    int workingHours = rs.getInt("working_hours");
                    int bonus = rs.getInt("bonus");
                    String type = rs.getString("type");
                    int totalVacationDays = rs.getInt("total_vacation_days");
                    ContractType contractType = null;
                    switch (type) {
                        case "OCCASIONAL" -> contractType = new Occasional();
                        case "PERMANENT" -> contractType = new Permanent(totalVacationDays);
                    }
                    int idStaffMember = rs.getInt("staff_member_id");
                    ContractContext contract = new ContractContext(
                        id, startDate, endDate, hourlyPay, workingHours, bonus, contractType, idStaffMember
                    );
                    contractHolder[0] = contract;
                }
            }, id);
            if (!contractFound[0]) 
                return null;
            LOGGER.info("Selected contract (ID: " + idContract + ")");
            return contractHolder[0];
        } catch(Exception e) {
            LOGGER.log(Level.SEVERE, "Error selecting contract from DB", e);
            throw new PersistenceException("Could not retrieve contract", e);
        }
    }

    public boolean hasContract(int idStaffMember) {
        try {
            String query = "SELECT id FROM Contracts WHERE staff_member_id = ?";
            final boolean[] hasContract = new boolean[1];

            PersistenceManager.executeQuery(query, new ResultHandler() {
                @Override
                public void handle(ResultSet rs) throws SQLException {
                    int id = rs.getInt("id");
                    hasContract[0] = id >= 0;
                }
            }, idStaffMember);
            LOGGER.info("Checked contract existence (ID_StaffMember: " + idStaffMember + ")");
            return hasContract[0];
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error checking contract existence", e);
            throw new PersistenceException("Could not check contract existence", e);
        }
    }

}
