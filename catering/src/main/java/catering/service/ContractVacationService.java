package catering.service;

import java.time.LocalDate;

import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.contract.ContractFactory;
import catering.businesslogic.vacation.VacationFactory;

public class ContractVacationService {

    private VacationFactory vacationManager;

    private ContractFactory contractManager;

    // TODO: gestire eccezioni nel metodo che chiama questi (test)
    /*
     *  try {
            vacationManager.createVacation(LocalDate.now(), LocalDate.now().plusDays(5));
            System.out.println("Vacation created successfully.");
        } catch (UseCaseLogicException e) {
            System.err.println("Business rule violation: " + e.getMessage());
        } catch (PersistenceException e) {
            System.err.println("Database error while saving vacation: " + e.getMessage());
        }
     */

    public void createAndAddVacation(int idContract, LocalDate vacationStartDate, LocalDate vacationEndDate) throws UseCaseLogicException {
        // TODO: gestire errori tipo transazioni
        int idVacation = vacationManager.createVacation(vacationStartDate, vacationEndDate);
        // TODO: completare metodo
        //contractManager.addVacation(idContract, idVacation);
    }

    public void changeVacationPeriod(int idContract, int idVacation, LocalDate vacationStartDate, LocalDate vacationEndDate) throws UseCaseLogicException {
        int vacationDays = vacationManager.changeVacationPeriod(idVacation, vacationStartDate, vacationEndDate);
        // TODO: completare metodo
        //contractManager.changeGiorniRimanenti(idContract, idVacation);
    }

    public void deleteAndRemoveVacation(int id) throws UseCaseLogicException {
        // gestire errori tipo transazioni
        vacationManager.deleteVacation(id);
        // TODO: completare metodo
        contractManager.removeVacation();
    }

}
