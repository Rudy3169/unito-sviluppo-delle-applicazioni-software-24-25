package catering.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import catering.businesslogic.UseCaseLogicException;

public class Validation {

    public static int validateDates(LocalDate startDate, LocalDate endDate) throws UseCaseLogicException {
        if (startDate == null || endDate == null)
            throw new UseCaseLogicException("Invalid date");
        if (startDate.isBefore(LocalDate.now())) {
            throw new UseCaseLogicException("Start date can't be in the past.");
        }
        if (endDate.isBefore(startDate)) {
            throw new UseCaseLogicException("End date can't precede the start date.");
        }
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        if ((int) daysBetween < 1) 
            throw new UseCaseLogicException("Invalid duration");
        return (int) daysBetween;
    }

    public static void validateVacation(
        LocalDate vacationStartDate, LocalDate vacationEndDate, int totalVacationDays
    ) throws UseCaseLogicException {
        long daysBetween = ChronoUnit.DAYS.between(vacationStartDate, vacationEndDate) + 1;
        if (daysBetween > totalVacationDays)
            throw new UseCaseLogicException("Not enough vacation days available.");
    }

    public static void validateContract(
        LocalDate contractStartDate, LocalDate contractEndDate, float hourlyPay, int workingHours
    ) throws UseCaseLogicException{
        Validation.validateDates(contractStartDate, contractEndDate);
        if (hourlyPay < 1)
            throw new UseCaseLogicException("Invalid hourly rate");
        if (workingHours < 1 || workingHours > 165)
            throw new UseCaseLogicException("Invalid working hours");
    }

}
