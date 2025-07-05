package catering.businesslogic.vacation;

import java.time.LocalDate;

import catering.businesslogic.UseCaseLogicException;

public interface VacationFactory {

    public int createVacation(LocalDate vacationStartDate, LocalDate vacationEndDate, int idContract) throws UseCaseLogicException;

    public Vacation selectVacation(int idVacation) throws UseCaseLogicException; 

    public int changeVacationPeriod(int idVacation, LocalDate vacationStartDate, LocalDate vacationEndDate) throws UseCaseLogicException; 

    public void deleteVacation(int idVacation) throws UseCaseLogicException;

}
