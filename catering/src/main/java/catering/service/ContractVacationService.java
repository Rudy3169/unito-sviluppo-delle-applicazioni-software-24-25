package catering.service;

import java.sql.SQLException;
import java.time.LocalDate;

import catering.businesslogic.UseCaseLogicException;
import catering.businesslogic.contract.ContractContext;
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

    public void createVacation(int idContract, LocalDate vacationStartDate, LocalDate vacationEndDate) throws UseCaseLogicException {
        // TODO: gestire errori tipo transazioni
        String type = contractManager.selectContractType(idContract);
        if(type == null || type != "PERMANENTE")
            throw new UseCaseLogicException("Il contratto non esiste o può avere ferie pk occasionale");
        vacationManager.createVacation(vacationStartDate, vacationEndDate, idContract);
    }

    public void changeVacationStartDate(int idVacation, LocalDate vacationStartDate) throws UseCaseLogicException {
        changeVacationPeriod(idVacation, vacationStartDate, null);
    }

    public void changeVacationEndDate(int idVacation, LocalDate vacationEndDate) throws UseCaseLogicException {
        changeVacationPeriod(idVacation, null, vacationEndDate);
    }

    public void changeVacationPeriod(int idVacation, LocalDate vacationStartDate, LocalDate vacationEndDate) throws UseCaseLogicException {
        // TODO: vedere prima se ha giorni disponibili
        int vacationDays = vacationManager.changeVacationPeriod(idVacation, vacationStartDate, vacationEndDate);
        // TODO: completare metodo
        //contractManager.changeGiorniRimanenti(idVacation, vacationDays);
    }

}
