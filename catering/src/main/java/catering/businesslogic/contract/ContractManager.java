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

public class ContractManager implements ContractFactory { 

    private static final Logger LOGGER = LogManager.getLogger(ContractManager.class);

    private ContractContext currentContract;

    private ContractType currentContractType;

    private ArrayList<ContractEventReceiver> eventReceivers;

    public enum Type {
        OCCASIONAL,
        PERMANENT
    }

    public ContractManager() throws Exception {
        eventReceivers = new ArrayList<>();
    }

    public int createContract(LocalDate contractStartDate, LocalDate contractEndDate, 
    float hourlyPay, int workingHours, Type type) throws UseCaseLogicException {
        LOGGER.info("Creating new occasional contract");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        validateOccasionalInputs(contractStartDate, contractEndDate, hourlyPay, workingHours);
        switch (type) {
            case OCCASIONAL -> currentContractType = new Occasional();
            case PERMANENT -> currentContractType = new Permanent();
        }
        currentContract = new ContractContext(contractStartDate, contractEndDate, hourlyPay, workingHours, currentContractType);
        notifyContractCreated(currentContract);
        return currentContract.getId();
    }

    public int createOccasionalContract(LocalDate contractStartDate, LocalDate contractEndDate, 
    float hourlyPay, int workingHours) throws UseCaseLogicException {
        return createContract(contractStartDate, contractEndDate, hourlyPay, workingHours, Type.OCCASIONAL);
    }

    public int createPermanentContract(LocalDate contractStartDate, LocalDate contractEndDate, 
    float hourlyPay, int workingHours) throws UseCaseLogicException {
        return createContract(contractStartDate, contractEndDate, hourlyPay, workingHours, Type.PERMANENT);
    }

    public ContractContext selectContract(int idContract) { 
        LOGGER.info("Selecting a contract");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        if (eventReceivers.isEmpty())
            throw new IllegalStateException("No event receiver configured yet");
        ContractEventReceiver firstReceiver = eventReceivers.get(0);
        return firstReceiver.findContractById(idContract);
    }

    public String selectContractType(int idContract) { 
        LOGGER.info("Selecting a contract type");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        if (eventReceivers.isEmpty())
            throw new IllegalStateException("No event receiver configured yet");
        ContractEventReceiver firstReceiver = eventReceivers.get(0);
        return firstReceiver.findContractTypeById(idContract);
    }

    public void modifyContract(ContractContext contract) { // vedere se farlo per ogni singolo attributo

    }

    public void deleteContract(int idContract) throws UseCaseLogicException {
        LOGGER.info("Deleting a contract"); 
        notifyContractDeleted(idContract);
    }

    public void upgradeToPermanent(int idContract) throws UseCaseLogicException{
        LOGGER.info("Upgrading a contract to permanent"); 
        String type = selectContractType(idContract);
        switch (type) {
            case "OCCASIONAL" -> notifyContractUpgraded(idContract);
            case "PERMANENT" -> throw new UseCaseLogicException("Il contratto è già permanente");
        }
    }

    // LOGICA DI VALIDAZIONE

    public void validateOccasionalInputs(LocalDate contractStartDate, LocalDate contractEndDate, 
    float hourlyPay, int workingHours) throws UseCaseLogicException {
        if (contractStartDate == null || contractEndDate == null)
            throw new UseCaseLogicException("Le date di inizio e fine contratto non possono essere nulle.");
        if (contractStartDate.isBefore(LocalDate.now()))
            throw new UseCaseLogicException("La data di inizio del contratto non può essere nel passato.");
        if (contractEndDate.isBefore(contractStartDate)) 
            throw new UseCaseLogicException("La data di fine del contratto non può precedere la data di inizio.");
        long daysBetween = ChronoUnit.DAYS.between(contractStartDate, contractEndDate) + 1;
        if((int) daysBetween < 1) 
            throw new UseCaseLogicException("La durata del contratto non è valida");
        validateContractInputs(hourlyPay, workingHours);
    }

    public void validatePermanentInputs(LocalDate contractStartDate, float hourlyPay, int workingHours) throws UseCaseLogicException {
        if (contractStartDate == null)
            throw new UseCaseLogicException("La date di inizio contratto non può essere nulla.");
        if (contractStartDate.isBefore(LocalDate.now()))
            throw new UseCaseLogicException("La data di inizio del contratto non può essere nel passato.");
        validateContractInputs(hourlyPay, workingHours);
    }

    public void validateContractInputs(float hourlyPay, int workingHours) throws UseCaseLogicException {
        if(hourlyPay < 1)
            throw new UseCaseLogicException("La paga oraria è sbagliata");
        if(workingHours < 1 || workingHours > 160)
            throw new UseCaseLogicException("Le ore lavorative sono sbagliate");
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

    private void notifyContractUpgraded(int idContract) {
        for (ContractEventReceiver receiver : eventReceivers) {
            receiver.updateContractUpgraded(idContract);
        }
    }

    private void notifyContractDeleted(int idContract) {
        for (ContractEventReceiver receiver : eventReceivers) {
            receiver.updateContractDeleted(idContract);
        }
    }

}
