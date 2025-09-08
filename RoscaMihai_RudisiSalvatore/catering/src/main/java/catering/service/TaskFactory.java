package catering.service;

import catering.businesslogic.contract.ContractFactory;
import catering.businesslogic.contract.ContractManager;
import catering.businesslogic.staff.StaffFactory;
import catering.businesslogic.staff.StaffManager;
import catering.businesslogic.vacation.VacationFactory;
import catering.businesslogic.vacation.VacationManager;

public abstract class TaskFactory {

    public TaskFactory() {
    }

    public static StaffFactory createStaffFactory() {
        return new StaffManager();
    }

    public static ContractFactory createContractFactory() {
        return new ContractManager();
    }

    public static VacationFactory createVacationFactory() {
        return new VacationManager();
    }

    public static StaffContractVacationService createStaffContractVacationService(StaffFactory staffFactory, ContractFactory contractFactory, VacationFactory vacationFactory) {
        return new StaffContractVacationService(staffFactory, contractFactory, vacationFactory);
    }

}
