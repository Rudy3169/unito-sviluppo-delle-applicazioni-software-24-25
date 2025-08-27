package catering.businesslogic.user;

import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.contract.ContractFactory;
import catering.businesslogic.contract.ContractManager;
import catering.businesslogic.staff.StaffFactory;
import catering.businesslogic.staff.StaffManager;
import catering.businesslogic.staff.StaffMember;
import catering.businesslogic.vacation.VacationFactory;
import catering.businesslogic.vacation.VacationManager;
import catering.service.ContractVacationService;
import catering.service.StaffContractService;

public class TaskFactory {

    //TODO chi richiama la rubrica? forse staffManager

    public TaskFactory() {
    }

    public StaffFactory createStaffFactory(StaffMember user) throws UseCaseLogicException{
        return new StaffManager(user);
    }

    public ContractFactory createContractFactory(StaffMember user) throws UseCaseLogicException {
        return new ContractManager(user);
    }

    public VacationFactory createVacationFactory(StaffMember user) throws UseCaseLogicException {
        return new VacationManager(user);
    }

    public ContractVacationService createContractVacationService(StaffMember user) throws UseCaseLogicException {
        return new ContractVacationService(new ContractManager(user), new VacationManager(user));
    }

    public StaffContractService createStaffContractService(StaffMember user) throws UseCaseLogicException {
        return new StaffContractService(new StaffManager(user), new ContractManager(user));
    }

}
