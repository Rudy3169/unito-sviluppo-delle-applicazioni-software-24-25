package catering.businesslogic.contract;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.logging.Logger;

import catering.businesslogic.UseCaseLogicException;
import catering.service.Validation;
import catering.util.LogManager;

public class ContractManager implements ContractFactory { 

    private static final Logger LOGGER = LogManager.getLogger(ContractManager.class);

    private ContractContext currentContract;

    private ArrayList<ContractEventReceiver> eventReceivers;

    public enum ContractUpdatedField {
        START_DATE,
        END_DATE,
        HOURLY_PAY,
        WORKING_HOURS,
        BONUS, 
        TOTAL_VACATION_DAYS
    }

    public ContractManager() throws Exception {
        eventReceivers = new ArrayList<>();
    }

    public int createContract(
        LocalDate contractStartDate, LocalDate contractEndDate, float hourlyPay, 
        int workingHours, ContractType contracType, int idStaffMember
    ) throws UseCaseLogicException {
        LOGGER.info("Creating new occasional contract");
        // TODO: get current user and check if is owner as the below example
        /*if (!user.isChef()) {
            throw new UseCaseLogicException("message");
        }*/
        currentContract = new ContractContext(contractStartDate, contractEndDate, hourlyPay, workingHours, contracType, idStaffMember);
        notifyContractCreated(currentContract);
        return currentContract.getId();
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
        currentContract = firstReceiver.findContractById(idContract);
        if (currentContract == null)
            throw new IllegalStateException("No contract found");
        return currentContract;
    }

    public void modifyContractStartDate(int idContract, LocalDate contractStartDate) throws UseCaseLogicException {
        modifyContract(idContract, contractStartDate, ContractUpdatedField.START_DATE);
    }

    public void modifyContractEndDate(int idContract, LocalDate contractEndDate) throws UseCaseLogicException {
        modifyContract(idContract, contractEndDate, ContractUpdatedField.END_DATE);
    }

    public void modifyContractHourlyPay(int idContract, float hourlyPay) throws UseCaseLogicException {
        modifyContract(idContract, hourlyPay, ContractUpdatedField.HOURLY_PAY);
    }

    public void modifyContractWorkingHours(int idContract, int workingHours) throws UseCaseLogicException {
        modifyContract(idContract, workingHours, ContractUpdatedField.WORKING_HOURS);
    }

    public void modifyContractBonus(int idContract, int percentageExtra) throws UseCaseLogicException {
        modifyContract(idContract, percentageExtra, ContractUpdatedField.BONUS);
    }

    public void modifyContractTotalVacationDays(int idContract, int totalVacationDays) throws UseCaseLogicException {
        modifyContract(idContract, totalVacationDays, ContractUpdatedField.TOTAL_VACATION_DAYS);
    }

    private void modifyContract(int idContract, Object field, ContractUpdatedField updatedField) throws UseCaseLogicException {
        currentContract = selectContract(idContract);

        switch(updatedField) {
            case START_DATE -> {
                if (field instanceof LocalDate) {
                    LocalDate newDate = (LocalDate) field;
                    LocalDate currentEndDate = currentContract.getContractEndDate();
                    Validation.validateDates(newDate, currentEndDate);
                    currentContract.setContractStartDate(newDate);
                    LOGGER.info("Changing start date contract");
                }
                else 
                    throw new IllegalArgumentException("Expected a LocalDate for START_DATE");
            }
            case END_DATE -> {
                if (field instanceof LocalDate) {
                    LocalDate newDate = (LocalDate) field;
                    LocalDate currentStartDate = currentContract.getContractStartDate();
                    Validation.validateDates(currentStartDate, newDate);
                    currentContract.setContractEndDate(newDate);
                    LOGGER.info("Changing end date contract");
                }
                else 
                    throw new IllegalArgumentException("Expected a LocalDate for END_DATE");
            }
            case HOURLY_PAY -> {
                if (field instanceof Float) {
                    Float newHourlyPay = (Float) field;
                    if (newHourlyPay == null || newHourlyPay < 1)
                        throw new UseCaseLogicException("Tariffa oraria sbagliata");
                    currentContract.setHourlyPay(newHourlyPay);
                    LOGGER.info("Changing hourly pay contract");
                }
                else 
                    throw new IllegalArgumentException("Expected a Float for HOURLY_PAY");
            }
            case WORKING_HOURS -> {
                if (field instanceof Integer) {
                    Integer newWorkingHours = (Integer) field;
                    if (newWorkingHours == null || newWorkingHours < 1 || newWorkingHours > 165)
                        throw new UseCaseLogicException("Ore lavorative sbagliate");
                    currentContract.setWorkingHours(newWorkingHours);
                    LOGGER.info("Changing working hours contract");
                }
                else 
                    throw new IllegalArgumentException("Expected a Integer for HOURLY_PAY");
            }
            case BONUS -> {
                if (field instanceof Integer) {
                    Integer newBonusPercentage = (Integer) field;
                    if (newBonusPercentage == null || newBonusPercentage < 1 || newBonusPercentage > 100)
                        throw new UseCaseLogicException("Percentuale bonus sbagliata");
                    float salary = currentContract.calculateSalary();
                    currentContract.calculateBonus(newBonusPercentage, salary);
                    LOGGER.info("Changing bonus contract");
                }
            }
            case TOTAL_VACATION_DAYS -> {
                if (field instanceof Integer) {
                    Integer newTotalVacationDays = (Integer) field;
                    if (newTotalVacationDays == null || newTotalVacationDays < 1)
                        throw new UseCaseLogicException("Giorni totali ferie sbagliati");

                    if (currentContract.getContractType() instanceof Permanent permanent) {
                        permanent.setTotalVacationDays(newTotalVacationDays);
                    } else 
                        throw new IllegalArgumentException("Il contratto non è permanente");

                    LOGGER.info("Changing total vacation days contract");
                }
            }
        }
        notifyContractUpdated(currentContract, updatedField);
    } 

    public void upgradeToPermanent(int idContract) {
        currentContract = selectContract(idContract);
        if (currentContract.getContractType() instanceof Permanent) {
            ContractType contractType = new Permanent();
            currentContract.setContractType(contractType);
            LOGGER.info("Upgrading a contract to permanent"); 
            notifyContractUpgraded(currentContract);
        } else 
            throw new IllegalArgumentException("Il contratto è già permanente");
    }

    public void deleteContract(int idContract) throws UseCaseLogicException {
        LOGGER.info("Deleting a contract"); 
        notifyContractDeleted(idContract);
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

    private void notifyContractUpdated(ContractContext contract, ContractUpdatedField updatedField) {
        for (ContractEventReceiver receiver : eventReceivers) {
            switch(updatedField) {
                case START_DATE -> receiver.updateStartDateChanged(contract);
                case END_DATE -> receiver.updateEndDateChanged(contract);
                case HOURLY_PAY -> receiver.updateHourlyPayChanged(contract);
                case WORKING_HOURS -> receiver.updateWorkingHoursChanged(contract);
                case BONUS -> receiver.updateBonusChanged(contract);
                case TOTAL_VACATION_DAYS -> receiver.updateTotalVacationDaysChanged(contract);
            }
        }
    }

    private void notifyContractUpgraded(ContractContext contract) {
        for (ContractEventReceiver receiver : eventReceivers) {
            receiver.updateContractUpgraded(contract);
        }
    }

    private void notifyContractDeleted(int idContract) {
        for (ContractEventReceiver receiver : eventReceivers) {
            receiver.updateContractDeleted(idContract);
        }
    }

}
