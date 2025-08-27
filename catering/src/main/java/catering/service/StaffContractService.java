package catering.service;

import java.time.LocalDate;

import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.contract.ContractFactory;
import catering.businesslogic.contract.ContractType;
import catering.businesslogic.contract.Occasional;
import catering.businesslogic.contract.Permanent;
import catering.businesslogic.staff.BaseStaffMember;
import catering.businesslogic.staff.StaffFactory;
import catering.businesslogic.staff.StaffMember;

public class StaffContractService {

    private StaffFactory staffManager;

    private ContractFactory contractManager;

    private ContractType currentContractType;

    public StaffContractService(StaffFactory staffManager, ContractFactory contractManager) {
        this.staffManager = staffManager;
        this.contractManager = contractManager;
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
        StaffMember staffMember = staffManager.selectStaffMember(idStaffMember);
        if ((((BaseStaffMember)staffMember).getAddress() == null) || (((BaseStaffMember)staffMember).getTaxIdCode() == null))
            throw new UseCaseLogicException("Staff member profile must be complete to create a contract");
        contractManager.createContract(contractStartDate, contractEndDate, hourlyPay, workingHours, contractType, idStaffMember);
    }

}
