package catering.businesslogic.contract;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.logging.Logger;

import catering.businesslogic.UseCaseLogicException;
import catering.util.LogManager;

import org.sqlite.SQLiteDataSource;

// TODO: controllare in tutto il progetto che le select ritornino un risultato effettivo


public class ContractManager implements ContractFactory { 

    private static final Logger LOGGER = LogManager.getLogger(ContractManager.class);

    private ContractContext currentContract;

    private ArrayList<ContractEventReceiver> eventReceivers;
    
    private SQLiteDataSource dataSource;


    public ContractManager() throws Exception {
        eventReceivers = new ArrayList<>();
        // TODO: verificare path datasource
        dataSource = new SQLiteDataSource();
        dataSource.setUrl("jdbc:sqlite:catering.database.catering.db");
    }

    public int createOccasionalContract(LocalDate contractStartDate, LocalDate contractEndDate, 
    float hourlyPay, int workingHours, String type) throws UseCaseLogicException, SQLException {
        LOGGER.info("Creating new occasional contract");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        validateContractInputs(contractStartDate, contractEndDate, hourlyPay, workingHours, type);
        ContractType contractType = new Occasional();
        currentContract = new ContractContext(contractStartDate, contractEndDate, hourlyPay, workingHours, type, contractType);
        Connection conn = dataSource.getConnection();
        try {
            conn.setAutoCommit(false);
            notifyContractCreated(currentContract);
            notifyOccasionalCreated();
            conn.commit();
        } catch (Exception e) {
            conn.rollback();
            throw new UseCaseLogicException("Errore nella creazione del contratto occasionale", e);
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
        return currentContract.getId();
    }

    public int createPermanentContract(LocalDate contractStartDate, LocalDate contractEndDate, 
    float hourlyPay, int workingHours, String type, int holidayBonusPercentage) throws UseCaseLogicException, SQLException {
        LOGGER.info("Creating new permanent contract");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        validateContractInputs(contractStartDate, contractEndDate, hourlyPay, workingHours, type, holidayBonusPercentage);
        ContractType contractType = new Permanent(holidayBonusPercentage);
        currentContract = new ContractContext(contractStartDate, contractEndDate, hourlyPay, workingHours, type, contractType);
        Connection conn = dataSource.getConnection();
        try {
            conn.setAutoCommit(false);
            notifyContractCreated(currentContract);
            notifyPermanentCreated();
            conn.commit();
        } catch (Exception e) {
            conn.rollback();
            throw new UseCaseLogicException("Errore nella creazione del contratto occasionale", e);
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
        return currentContract.getId();
    }

    public ContractContext selectContract(int id) { 
        LOGGER.info("Selecting a contract");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        if (eventReceivers.isEmpty())
            throw new IllegalStateException("No event receiver configured yet");
        ContractEventReceiver firstReceiver = eventReceivers.get(0);
        return firstReceiver.findContractById(id);
    }

    public Occasional selectOccasional(int id) { 
        LOGGER.info("Selecting an occasional");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        if (eventReceivers.isEmpty())
            throw new IllegalStateException("No event receiver configured yet");
        ContractEventReceiver firstReceiver = eventReceivers.get(0);
        return firstReceiver.findOccasionalById(id);
    }

    public Permanent selectPermanent(int id) { 
        LOGGER.info("Selecting a permanent");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        if (eventReceivers.isEmpty())
            throw new IllegalStateException("No event receiver configured yet");
        ContractEventReceiver firstReceiver = eventReceivers.get(0);
        return firstReceiver.findPermanentById(id);
    }

    public Permanent selectPermanentByVacation(int id) { 
        LOGGER.info("Selecting a permanent");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        if (eventReceivers.isEmpty())
            throw new IllegalStateException("No event receiver configured yet");
        ContractEventReceiver firstReceiver = eventReceivers.get(0);
        return firstReceiver.findPermanentByVacation(id);
    }

    public void modifyContract(ContractContext contract) { // vedere se farlo per ogni singolo attributo

    }

    public void deleteContract(int id) throws UseCaseLogicException, SQLException {
        currentContract = selectContract(id);
        String type = currentContract.getType();
        LOGGER.info("Deleting a contract");
        Connection conn = dataSource.getConnection();
        try {
            conn.setAutoCommit(false);
            switch(type) {
                case "OCCASIONAL" -> notifyOccasionalDeleted();
                case "PERMANENT" -> notifyPermanentDeleted();
            }
            notifyContractDeleted(currentContract);
            conn.commit();
        } catch (Exception e) {
            conn.rollback();
            throw new UseCaseLogicException("Errore nella rimozione del contratto", e);
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }

    public void addVacation(int idContract, int idVacation) throws UseCaseLogicException{
        currentContract = selectContract(idContract);
        if (currentContract.getType() != "PERMANENT")
            throw new UseCaseLogicException("Occasionale non può avere ferie");
        LOGGER.info("Adding a vacation to contract");
        notifyVacationAdded(currentContract.getId());
    } 

    public void removeVacation(int idVacation) { 
        LOGGER.info("Removing a vacation to contract");
        Permanent permanent = new Permanent();
        permanent = selectPermanentByVacation(idVacation);
        notifyVacationRemoved(permanent.getIdContract());
    }

    public void changeContractType(int idContract) {
        notifyContractTypeChanged(idContract);
    }

    // LOGICA DI VALIDAZIONE

    public void validateContractInputs(LocalDate contractStartDate, LocalDate contractEndDate, 
    float hourlyPay, int workingHours, String type) throws UseCaseLogicException {
        validateContractInputs(contractStartDate, contractEndDate, hourlyPay, workingHours, type, 0);
    }

    public void validateContractInputs(LocalDate contractStartDate, LocalDate contractEndDate, 
    float hourlyPay, int workingHours, String type, int holidayBonusPercentage) throws UseCaseLogicException {
        if (contractStartDate == null || contractEndDate == null)
            throw new UseCaseLogicException("Le date di inizio e fine contratto non possono essere nulle.");
        if (contractStartDate.isBefore(LocalDate.now()))
            throw new UseCaseLogicException("La data di inizio del contratto non può essere nel passato.");
        if (contractEndDate.isBefore(contractStartDate)) 
            throw new UseCaseLogicException("La data di fine del contratto non può precedere la data di inizio.");
        long daysBetween = ChronoUnit.DAYS.between(contractStartDate, contractEndDate) + 1;
        if((int) daysBetween < 1) 
            throw new UseCaseLogicException("La durata del contratto non è valida");
        if(hourlyPay < 1)
            throw new UseCaseLogicException("La paga oraria è sbagliata");
        if(workingHours < 1 || workingHours > 160)
            throw new UseCaseLogicException("Le ore lavorative sono sbagliate");
        type = type.toUpperCase();
        if(type != "PERMANENT" || type != "OCCASIONAL")
            throw new UseCaseLogicException("Tipo contratto sbagliato");
    }

    public void addEventReceiver(ContractEventReceiver receiver) {
        eventReceivers.add(receiver);
    }

    public void removeEventReceiver(ContractEventReceiver receiver) {
        eventReceivers.remove(receiver);
    }

    private void notifyContractCreated(ContractContext contract) {
        for (ContractEventReceiver receiver : eventReceivers) {
            receiver.updateContractCreated(contract);
        }
    }

    private void notifyOccasionalCreated() {
        for (ContractEventReceiver receiver : eventReceivers) {
            receiver.updateOccasionalCreated();
        }
    }

    private void notifyPermanentCreated() {
        for (ContractEventReceiver receiver : eventReceivers) {
            receiver.updatePermanentCreated();
        }
    }

    private void notifyContractDeleted(ContractContext contract) {
        for (ContractEventReceiver receiver : eventReceivers) {
            receiver.updateContractDeleted(contract);
        }
    }

    private void notifyOccasionalDeleted() {
        for (ContractEventReceiver receiver : eventReceivers) {
            receiver.updateOccasionalDeleted();
        }
    }

    private void notifyPermanentDeleted() {
        for (ContractEventReceiver receiver : eventReceivers) {
            receiver.updatePermanentDeleted();
        }
    }

    private void notifyVacationAdded(int id) {
        for (ContractEventReceiver receiver : eventReceivers) {
            receiver.updateVacationAdded(id);
        }
    }

    private void notifyVacationRemoved(int id) {
        for (ContractEventReceiver receiver : eventReceivers) {
            receiver.updateVacationAdded(id);
        }
    }

    private void notifyContractTypeChanged(int idContract) {
        for (ContractEventReceiver receiver : eventReceivers) {
            receiver.updateVacationAdded(idContract);
        }
    }

}
