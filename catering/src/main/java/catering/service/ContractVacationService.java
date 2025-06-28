package catering.service;

import catering.businesslogic.contract.ContractManager;
import catering.businesslogic.vacation.Vacation;
import catering.businesslogic.vacation.VacationManager;

public class ContractVacationService {

    private VacationManager vacationManager;

    private ContractManager contractManager;

    public void createAndAddVacation() {
        // gestire errori tipo transazioni
        Vacation vacation = vacationManager.createVacation(null);
        contractManager.addVacation(vacation);
    }

    public void deleteAndRemoveVacation() {
        // gestire errori tipo transazioni
        vacationManager.deleteVacation(null);
        contractManager.removeVacation();
    }

    public void modifyTotalVacationDays() {
        
    }

}
