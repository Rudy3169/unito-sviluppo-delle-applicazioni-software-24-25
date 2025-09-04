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
import catering.businesslogic.vacation.VacationManager;

public class StaffContractService {

    private StaffFactory staffManager;

    private ContractFactory contractManager;

    private ContractType currentContractType;

    public StaffContractService(StaffFactory staffManager, ContractFactory contractManager) {
        this.staffManager = staffManager;
        this.contractManager = contractManager;
    }

    

}
