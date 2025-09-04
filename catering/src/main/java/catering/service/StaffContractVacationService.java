package catering.service;

import java.time.LocalDate;
import java.util.HashSet;

import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.contract.ContractContext;
import catering.businesslogic.contract.ContractFactory;
import catering.businesslogic.contract.ContractType;
import catering.businesslogic.contract.Occasional;
import catering.businesslogic.contract.Permanent;
import catering.businesslogic.staff.BaseStaffMember;
import catering.businesslogic.staff.StaffFactory;
import catering.businesslogic.staff.StaffMember;
import catering.businesslogic.vacation.Vacation;
import catering.businesslogic.vacation.VacationFactory;

public class StaffContractVacationService {

    private VacationFactory vacationManager;
    private ContractFactory contractManager;
    private StaffFactory staffManager;

    private ContractType currentContractType;
    private ContractContext currentContract;
    private Vacation currentVacation;
    private StaffMember currentStaffMember;

    public enum ApprovalType {
        ACCEPTED,
        REJECTED
    }

    public StaffContractVacationService(StaffFactory staffManager, ContractFactory contractManager, VacationFactory vacationManager) {
        this.staffManager = staffManager;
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

    public void createOccasionalContract(
        LocalDate contractStartDate, LocalDate contractEndDate, float hourlyPay, int workingHours, int idStaffMember
    ) throws UseCaseLogicException {
        currentContractType = new Occasional();
        createContract(contractStartDate, contractEndDate, hourlyPay, workingHours, currentContractType, idStaffMember);
    }

    public void createPermanentContract(
        LocalDate contractStartDate, LocalDate contractEndDate, float hourlyPay, int workingHours, int idStaffMember
    ) throws UseCaseLogicException {
        currentContractType = new Permanent();
        createContract(contractStartDate, contractEndDate, hourlyPay, workingHours, currentContractType, idStaffMember);
    }

    private void createContract(
        LocalDate contractStartDate, LocalDate contractEndDate, float hourlyPay, 
        int workingHours, ContractType contractType, int idStaffMember
    ) throws UseCaseLogicException {
        Validation.validateContract(contractStartDate, contractEndDate, hourlyPay, workingHours);
        currentStaffMember = staffManager.selectStaffMember(idStaffMember);
        if ((((BaseStaffMember)currentStaffMember).getAddress() == null) || (((BaseStaffMember)currentStaffMember).getTaxIdCode() == null))
            throw new UseCaseLogicException("Staff member profile must be complete to create a contract");
        contractManager.createContract(contractStartDate, contractEndDate, hourlyPay, workingHours, contractType, idStaffMember);
    }

    public void deleteStaffMember(int idStaffMember, int idContract) throws UseCaseLogicException {
        HashSet<Integer> idVacations = null;
        if (vacationManager.hasVacations(idContract))
            idVacations = vacationManager.selectIdVacationsByIdContract(idContract);
        if (idVacations != null) {
            for (Integer idVacation : idVacations) {
                vacationManager.deleteVacation(idVacation);
            }
        }
        contractManager.deleteContract(idContract);
        staffManager.deleteStaffMember(idStaffMember);
    }

}
