package catering.businesslogic.vacation;

import java.time.LocalDate;

import catering.businesslogic.UseCaseLogicException;

public interface VacationFactory {

    public Vacation createVacation(LocalDate vacationStartDate, LocalDate vacationEndDate) throws UseCaseLogicException;

    public Vacation selectVacation(int id) throws UseCaseLogicException; 

    public Vacation modifyVacation(Vacation vacation); // TODO: fare anche entrambe le date da modificare

    public void changeStartDate(LocalDate starDate) throws UseCaseLogicException;

    public void changeEndDate(LocalDate endDate) throws UseCaseLogicException;

    public void deleteVacation(int id) throws UseCaseLogicException;

}
