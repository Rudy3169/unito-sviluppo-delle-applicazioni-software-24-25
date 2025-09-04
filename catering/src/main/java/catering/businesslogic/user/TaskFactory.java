package catering.businesslogic.user;

import catering.businesslogic.contract.ContractFactory;
import catering.businesslogic.contract.ContractManager;
import catering.businesslogic.staff.StaffFactory;
import catering.businesslogic.staff.StaffManager;
import catering.businesslogic.vacation.VacationFactory;
import catering.businesslogic.vacation.VacationManager;
import catering.service.StaffContractVacationService;

public class TaskFactory {

    //TODO chi richiama la rubrica? forse staffManager

    //TODO: sfruttare Catering per user e non passarlo come parametro

    public TaskFactory() {
    }

    public StaffFactory createStaffFactory() {
        return new StaffManager();
    }

    public ContractFactory createContractFactory() {
        return new ContractManager();
    }

    public VacationFactory createVacationFactory() {
        return new VacationManager();
    }

    public StaffContractVacationService createStaffContractVacationService(StaffFactory staffFactory, ContractFactory contractFactory, VacationFactory vacationFactory) {
        return new StaffContractVacationService(staffFactory, contractFactory, vacationFactory);
    }

}
