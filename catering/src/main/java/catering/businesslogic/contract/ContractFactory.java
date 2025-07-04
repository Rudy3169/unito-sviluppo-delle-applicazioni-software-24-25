package catering.businesslogic.contract;

import java.sql.SQLException;
import java.time.LocalDate;

import catering.businesslogic.UseCaseLogicException;

public interface ContractFactory {

    public int createOccasionalContract(LocalDate contractStartDate, LocalDate contractEndDate, 
    float hourlyPay, int workingHours, String type) throws UseCaseLogicException, SQLException;

    public int createPermanentContract(LocalDate contractStartDate, LocalDate contractEndDate, 
    float hourlyPay, int workingHours, String type, int holidayBonusPercentage) throws UseCaseLogicException, SQLException;

    public ContractContext selectContract(int id); 

    public void modifyContract(ContractContext contract); 

    public void deleteContract(int id) throws UseCaseLogicException, SQLException;

    public void addVacation(int idContract, int idVacation) throws UseCaseLogicException;

    public void removeVacation(int idVacation);

    public void changeContractType(int id);

}
