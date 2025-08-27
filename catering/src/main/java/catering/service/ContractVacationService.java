package catering.service;

import java.time.LocalDate;

import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.contract.ContractContext;
import catering.businesslogic.contract.ContractFactory;
import catering.businesslogic.contract.Permanent;
import catering.businesslogic.vacation.Vacation;
import catering.businesslogic.vacation.VacationFactory;

public class ContractVacationService {

    private VacationFactory vacationManager;

    private ContractFactory contractManager;

    private ContractContext currentContract;

    private Vacation currentVacation;

    public enum ApprovalType {
        ACCEPTED,
        REJECTED
    }

    public ContractVacationService(ContractFactory contractManager, VacationFactory vacationManager) {
        this.contractManager = contractManager;
        this.vacationManager = vacationManager;
    }

    public void createVacation(int idContract, LocalDate vacationStartDate, LocalDate vacationEndDate) throws UseCaseLogicException {
        Validation.validateDates(vacationStartDate, vacationEndDate);

        currentContract = contractManager.selectContract(idContract);

        if (currentContract.getContractType() instanceof Permanent) {
            vacationManager.createVacation(vacationStartDate, vacationEndDate, idContract);
        } else 
            throw new IllegalArgumentException("Occasional contracts can't include vacation days.");
    }

    public void acceptVacation(int idVacation, int idContract) throws UseCaseLogicException {
        currentContract = contractManager.selectContract(idContract);
        int totalVacationDays;
        if (currentContract.getContractType() instanceof Permanent permanent) {
            totalVacationDays = permanent.getTotalVacationDays();
        } else 
            throw new IllegalArgumentException("Contract is not permanent.");

        currentVacation = vacationManager.selectVacation(idVacation);
        LocalDate vacationStartDate = currentVacation.getVacationStartDate();
        LocalDate vacationEndDate = currentVacation.getVacationEndDate();
        
        Validation.validateVacation(vacationStartDate, vacationEndDate, totalVacationDays);
        vacationManager.approvalVacation(idVacation, ApprovalType.ACCEPTED);
        contractManager.modifyContractTotalVacationDays(idContract, idVacation);
    }

    public void rejectVacation(int idVacation) throws UseCaseLogicException {
        vacationManager.approvalVacation(idVacation, ApprovalType.REJECTED);
    }

    public boolean hasVacation(int idContract) throws UseCaseLogicException {
        contractManager.selectContract(idContract);
        return vacationManager.hasVacations(idContract);
    }

}
