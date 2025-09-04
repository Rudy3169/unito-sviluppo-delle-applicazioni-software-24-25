package catering.businesslogic.contract;

import java.time.LocalDate;

import catering.businesslogic.UseCaseLogicException;

public interface ContractFactory {

    public int createContract(
        LocalDate contractStartDate, LocalDate contractEndDate, float hourlyPay, 
        int workingHours, ContractType contractType, int idStaffMember
    ) throws UseCaseLogicException;

    public ContractContext selectContract(int idContract) throws UseCaseLogicException; 

    public void modifyContractStartDate(int idContract, LocalDate contractStartDate) throws UseCaseLogicException;

    public void modifyContractEndDate(int idContract, LocalDate contractEndDate) throws UseCaseLogicException;

    public void modifyContractHourlyPay(int idContract, float hourlyPay) throws UseCaseLogicException;

    public void modifyContractWorkingHours(int idContract, int workingHours) throws UseCaseLogicException;

    public void modifyContractBonus(int idContract, int percentageExtra) throws UseCaseLogicException;

    public void modifyContractTotalVacationDays(int idContract, int totalVacationDays) throws UseCaseLogicException;

    public void upgradeToPermanent(int idContract) throws UseCaseLogicException;

    public void deleteContract(int idContract) throws UseCaseLogicException;

    public boolean hasContract(int idStaffMember) throws UseCaseLogicException;

}
