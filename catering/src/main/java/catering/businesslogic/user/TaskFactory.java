package catering.businesslogic.user;

import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.contract.ContractFactory;
import catering.businesslogic.contract.ContractManager;
import catering.businesslogic.staff.BaseStaffMember;
import catering.businesslogic.staff.StaffFactory;
import catering.businesslogic.staff.StaffManager;
import catering.businesslogic.staff.StaffMember;
import catering.businesslogic.staff.StaffManager.StaffMemberRole;
import catering.businesslogic.vacation.VacationFactory;
import catering.businesslogic.vacation.VacationManager;
import catering.service.ContractVacationService;
import catering.service.StaffContractService;

public class TaskFactory {

    private final StaffFactory staffFactory;

    private final ContractFactory contractFactory;

    private final VacationFactory vacationFactory;

    private StaffContractService staffContractService;

    private ContractVacationService contractVacationService;

    //TODO chi richiama la rubrica? forse staffManager

    public TaskFactory() {
        staffFactory = new StaffManager();    
        contractFactory = new ContractManager();
        vacationFactory = new VacationManager();
        staffContractService = new StaffContractService(staffFactory, contractFactory);
        contractVacationService = new ContractVacationService(contractFactory, vacationFactory);
    }

    public StaffFactory createStaffFactory(StaffMember staffMember) throws UseCaseLogicException{
        if (!((BaseStaffMember)staffMember).whoIs().contains(StaffMemberRole.OWNER))
            throw new UseCaseLogicException("Accesso negato allo staff");
        return staffFactory;
    }

    public ContractFactory createContractFactory() {
        return contractFactory;
    }

    public VacationFactory createVacationFactory() {
        return vacationFactory;
    }

    public ContractVacationService createContractVacationService(StaffMember staffMember) throws UseCaseLogicException {
        if (!((BaseStaffMember)staffMember).whoIs().contains(StaffMemberRole.OWNER))
            throw new UseCaseLogicException("Accesso negato allo staff");
        return contractVacationService;
    }

    public StaffContractService createStaffContractService() {
        return staffContractService;
    }

}
