package catering.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import catering.businesslogic.UseCaseLogicException;

public class Validation {

    public static int validateDates(LocalDate startDate, LocalDate endDate) throws UseCaseLogicException {
        if (startDate == null || endDate == null)
            throw new UseCaseLogicException("Date non possono essere null");
        if (startDate.isBefore(LocalDate.now())) {
            throw new UseCaseLogicException("La data di inizio della vacanza non può essere nel passato.");
        }
        if (endDate.isBefore(startDate)) {
            throw new UseCaseLogicException("La data di fine della vacanza non può precedere la data di inizio.");
        }
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        if ((int) daysBetween < 1) 
            throw new UseCaseLogicException("La durata non è valida");
        return (int) daysBetween;
    }

    public static void validateVacation(
        LocalDate vacationStartDate, LocalDate vacationEndDate, int totalVacationDays
    ) throws UseCaseLogicException {
        long daysBetween = ChronoUnit.DAYS.between(vacationStartDate, vacationEndDate) + 1;
        if (daysBetween > totalVacationDays)
            throw new UseCaseLogicException("Non hai abbastanza giorni di ferie accumulati");
    }

    public static void validateContract(
        LocalDate contractStartDate, LocalDate contractEndDate, float hourlyPay, int workingHours
    ) throws UseCaseLogicException{
        Validation.validateDates(contractStartDate, contractEndDate);
        if (hourlyPay < 1)
            throw new UseCaseLogicException("Tariffa oraria sbagliata");
        if (workingHours < 1 || workingHours > 165)
            throw new UseCaseLogicException("Ore lavorative sbagliate");
    }

    public static void validateStaffMember() {
        
    }

}
