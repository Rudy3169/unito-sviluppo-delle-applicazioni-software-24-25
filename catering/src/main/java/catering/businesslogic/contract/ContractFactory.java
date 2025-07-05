package catering.businesslogic.contract;

import java.sql.SQLException;
import java.time.LocalDate;

import catering.businesslogic.UseCaseLogicException;

public interface ContractFactory {

    public int createOccasionalContract(LocalDate contractStartDate, LocalDate contractEndDate, 
    float hourlyPay, int workingHours) throws UseCaseLogicException;

    public int createPermanentContract(LocalDate contractStartDate, LocalDate contractEndDate, 
    float hourlyPay, int workingHours) throws UseCaseLogicException;

    public ContractContext selectContract(int idContract); 

    public String selectContractType(int idContract); 

    public void modifyContract(ContractContext contract); 

    public void upgradeToPermanent(int idContract) throws UseCaseLogicException;

    public void deleteContract(int idContract) throws UseCaseLogicException;

}
