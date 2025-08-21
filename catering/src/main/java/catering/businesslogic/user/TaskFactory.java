package catering.businesslogic.user;

import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.contract.ContractFactory;
import catering.businesslogic.contract.ContractManager;
import catering.businesslogic.staff.StaffFactory;
import catering.businesslogic.staff.StaffManager;
import catering.businesslogic.vacation.VacationFactory;
import catering.businesslogic.vacation.VacationManager;
import catering.service.ContractVacationService;
import catering.service.StaffContractService;

public class TaskFactory {

    //private User2 currentUser;

    private final StaffFactory staffFactory;

    private final ContractFactory contractFactory;

    private final VacationFactory vacationFactory;

    private StaffContractService staffContractService;

    private ContractVacationService contractVacationService;

    //TODO chi richiama la rubrica?

    public TaskFactory() {
        staffFactory = new StaffManager();    
        contractFactory = new ContractManager();
        vacationFactory = new VacationManager();
        staffContractService = new StaffContractService(staffFactory, contractFactory);
        contractVacationService = new ContractVacationService(contractFactory, vacationFactory);
    }

    public StaffFactory createStaffFactory(User2 user) throws UseCaseLogicException{
        if (!user.isOwner())
            throw new UseCaseLogicException("Accesso negato allo staff");
        return staffFactory;
    }

    public ContractFactory createContractFactory() {
        return contractFactory;
    }

    public VacationFactory createVacationFactory() {
        return vacationFactory;
    }

    public ContractVacationService createContractVacationService(User2 user) throws UseCaseLogicException {
        if (!user.isOwner())
            throw new UseCaseLogicException("Accesso negato allo staff");
        return contractVacationService;
    }

    public StaffContractService createStaffContractService() {
        return staffContractService;
    }

}
