package catering.businesslogic.vacation;

import java.time.LocalDate;

import catering.businesslogic.UseCaseLogicException;

public interface VacationFactory {

    public int createVacation(LocalDate vacationStartDate, LocalDate vacationEndDate) throws UseCaseLogicException;

    public Vacation selectVacation(int id) throws UseCaseLogicException; 

    public int changeVacationPeriod(int id, LocalDate vacationStartDate, LocalDate vacationEndDate) throws UseCaseLogicException; 

    public void deleteVacation(int id) throws UseCaseLogicException;

}
